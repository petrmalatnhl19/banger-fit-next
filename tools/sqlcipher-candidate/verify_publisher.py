"""Independently fetch candidate bytes; do not approve or execute any library."""
import csv
import hashlib
import json
import re
import sys
import urllib.request
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "quality"))
from dependency_audit import scan

SOURCES = {
    "androidx.sqlite": "https://dl.google.com/dl/android/maven2/",
    "net.zetetic": "https://repo.maven.apache.org/maven2/",
}
TOKEN = re.compile(r"[A-Za-z0-9_][A-Za-z0-9_.+-]*")
LIMIT = 64 * 1024 * 1024


def fetch(url):
    with urllib.request.urlopen(url, timeout=30) as response:
        if response.geturl() != url:
            raise ValueError("Unexpected publisher redirect")
        data = response.read(LIMIT + 1)
    if len(data) > LIMIT:
        raise ValueError("Artifact exceeds size limit")
    return data


def main():
    ledger, delta_path, output = map(Path, sys.argv[1:])
    with ledger.open(encoding="utf-8", newline="") as stream:
        rows = list(csv.DictReader(stream, delimiter="\t"))
    fields = ("group", "module", "version", "artifact")
    expected = {tuple(row[k] for k in fields): row["candidate_sha256"] for row in rows}
    delta = json.loads(delta_path.read_text())
    actual = {tuple(row[k] for k in fields): row["sha256"] for row in delta}
    if len(rows) != 8 or len(expected) != 8 or len(delta) != 8 or actual != {
        key: [digest] for key, digest in expected.items()
    }:
        raise ValueError("Candidate delta differs from run 71 ledger")
    report = {"status": "incomplete", "artifacts": [], "findings": []}
    modules = {}
    try:
        # Metadata first; binary URLs are taken only from hash-matched metadata.
        for coordinate, digest in sorted(expected.items(),
            key=lambda item: (not item[0][3].endswith(".module"), item[0])):
            group, module, version, artifact = coordinate
            if (group not in SOURCES or not all(TOKEN.fullmatch(p) and ".." not in p for p in coordinate)
                    or not re.fullmatch(r"[a-f0-9]{64}", digest)):
                raise ValueError("Invalid coordinate or checksum")
            base = SOURCES[group] + "/".join([group.replace(".", "/"), module, version]) + "/"
            if artifact.endswith(".module"):
                filename = artifact
            else:
                metadata = modules[coordinate[:3]]
                names = {f["url"] for v in metadata["variants"] for f in v.get("files", [])
                         if f["name"] == artifact}
                if len(names) != 1:
                    raise ValueError(f"No unique binary URL for {coordinate}")
                filename = names.pop()
                if not TOKEN.fullmatch(filename) or ".." in filename:
                    raise ValueError("Unexpected binary URL")
            data = fetch(base + filename)
            got = hashlib.sha256(data).hexdigest()
            report["artifacts"].append({"coordinate": list(coordinate), "url": base + filename,
                                         "sha256": got, "matched": got == digest})
            if got != digest:
                raise ValueError(f"Publisher checksum mismatch: {coordinate}")
            if artifact.endswith(".module"):
                modules[coordinate[:3]] = json.loads(data)
        packages = sorted({(f"{group}:{module}", version) for group, module, version, _ in expected})
        report["packages_scanned"] = len(packages)
        report["findings"] = scan(packages)
        report["status"] = "findings" if report["findings"] else "no_known_findings"
        print(f"Publisher matches: {len(report['artifacts'])}; OSV packages: {len(packages)}; findings: {len(report['findings'])}")
        return 1 if report["findings"] else 0
    finally:
        output.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    sys.exit(main())
