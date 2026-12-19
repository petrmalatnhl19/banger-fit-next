"""Compare captured Maven artifacts with fresh official Central downloads."""
import argparse
import csv
import hashlib
import json
import re
import urllib.request
from pathlib import Path

BASE = "https://repo.maven.apache.org/maven2/"
TOKEN = re.compile(r"[A-Za-z0-9_][A-Za-z0-9_.+-]*")
LIMIT = 256 * 1024 * 1024


def check(row):
    result = dict(row)
    try:
        parts = [row[k] for k in ("group", "module", "version", "artifact")]
        if not all(TOKEN.fullmatch(p) and ".." not in p for p in parts):
            raise ValueError("Invalid Maven coordinate")
        expected = row["candidate_sha256"]
        if not re.fullmatch(r"[a-f0-9]{64}", expected):
            raise ValueError("Invalid expected SHA256")
        group, module, version, artifact = parts
        url = BASE + "/".join([group.replace(".", "/"), module, version, artifact])
        result["source"] = url
        digest = hashlib.sha256()
        size = 0
        with urllib.request.urlopen(url, timeout=30) as response:
            if response.geturl() != url:
                raise ValueError("Unexpected redirect")
            while chunk := response.read(65536):
                size += len(chunk)
                if size > LIMIT:
                    raise ValueError("Artifact exceeds size limit")
                digest.update(chunk)
        result["publisher_sha256"] = digest.hexdigest()
        result["status"] = "matched" if digest.hexdigest() == expected else "mismatch"
    except (OSError, ValueError, KeyError) as exc:
        result["status"] = "unavailable"
        result["error"] = str(exc)
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("ledger", type=Path)
    parser.add_argument("report", type=Path)
    args = parser.parse_args()
    with args.ledger.open(encoding="utf-8", newline="") as stream:
        rows = list(csv.DictReader(stream, delimiter="\t"))
    keys = [tuple(row[k] for k in ("group", "module", "version", "artifact")) for row in rows]
    if not rows or len(set(keys)) != len(keys):
        parser.error("Empty ledger or duplicate coordinates")
    results = [check(row) for row in rows]
    counts = {s: sum(r["status"] == s for r in results)
              for s in ("matched", "mismatch", "unavailable")}
    args.report.write_text(json.dumps({"counts": counts, "results": results}, indent=2) + "\n",
                           encoding="utf-8")
    print(json.dumps(counts))
    return 0 if counts["matched"] == len(rows) else 1


if __name__ == "__main__":
    raise SystemExit(main())
