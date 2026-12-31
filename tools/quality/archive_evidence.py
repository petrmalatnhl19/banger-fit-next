"""Inventory exact runtime archives and APK sizes without extracting or publishing binaries."""
import argparse
import hashlib
from io import BytesIO
import json
from pathlib import Path, PurePosixPath
import re
import zipfile

NOTICE = re.compile(r"(?:licen[cs]e|notice|copyright|third[-_ ]?party|copying)", re.I)
MAX_ENTRY = 64 * 1024 * 1024
MAX_NESTED = 128 * 1024 * 1024


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def inspect_archive(source, depth=0):
    """Report entry names and notice hashes; nested JARs are inspected one level."""
    report = {"notice_entries": [], "nested_archives": [], "uninspected": []}
    with zipfile.ZipFile(source) as archive:
        seen = set()
        nested_bytes = 0
        for entry in archive.infolist():
            if entry.is_dir():
                continue
            if entry.filename in seen:
                raise ValueError(f"Duplicate archive entry: {entry.filename}")
            seen.add(entry.filename)
            name = PurePosixPath(entry.filename).name
            if NOTICE.search(name) and not name.lower().endswith((".class", ".dex")):
                if entry.file_size > MAX_ENTRY:
                    report["uninspected"].append(entry.filename)
                else:
                    report["notice_entries"].append({
                        "path": entry.filename, "bytes": entry.file_size,
                        "sha256": hashlib.sha256(archive.read(entry)).hexdigest(),
                    })
            if name.lower().endswith((".jar", ".aar", ".zip")):
                nested_bytes += entry.file_size
                if depth or entry.file_size > MAX_ENTRY or nested_bytes > MAX_NESTED:
                    report["uninspected"].append(entry.filename)
                else:
                    child = inspect_archive(BytesIO(archive.read(entry)), depth + 1)
                    report["nested_archives"].append({"path": entry.filename, **child})
    return report


def collect(cache, inventory, audit, apk_root):
    runtime = {(p["name"], p["version"]) for p in inventory["packages"]
               if ":app:releaseRuntimeClasspath" in p["scopes"]}
    if not runtime or inventory["unresolved"] or audit["status"] != "no_known_findings":
        raise ValueError("Missing or unresolved verified graph")
    reviewed = set()
    archives = []
    for row in audit["binary_artifacts"]:
        coord = (row["group"] + ":" + row["module"], row["version"])
        if coord not in runtime:
            continue
        parts = [row[k] for k in ("group", "module", "version", "artifact")]
        if any(not p or p in (".", "..") or "/" in p or "\\" in p for p in parts):
            raise ValueError("Invalid cache coordinate")
        group, module, version, artifact = parts
        directory = cache / group / module / version
        matches = [p for p in directory.glob("*/" + artifact)
                   if p.is_file() and digest(p) == row["sha256"]]
        if len(matches) != 1:
            raise ValueError(f"Missing or ambiguous verified archive: {artifact}")
        path = matches[0]
        if not path.name.lower().endswith((".jar", ".aar", ".zip")):
            raise ValueError(f"Unsupported runtime binary: {artifact}")
        archives.append({"coordinate": ":".join(coord), "artifact": artifact,
                         "sha256": row["sha256"], "bytes": path.stat().st_size,
                         **inspect_archive(path)})
        reviewed.add(coord)
    if not archives:
        raise ValueError("No matching runtime archives")
    apks = []
    for variant in ("debug", "qa", "release"):
        paths = list((apk_root / variant).glob("*.apk"))
        if len(paths) != 1:
            raise ValueError(f"Expected exactly one {variant} APK")
        path = paths[0]
        apks.append({"variant": variant, "bytes": path.stat().st_size,
                     "sha256": digest(path), **inspect_archive(path)})
    return {"schema": 1, "status": "inventory_only_manual_review_required",
            "runtime_coordinates": len(runtime), "runtime_archives": archives,
            "coordinates_without_matching_cache_binary": [":".join(c) for c in sorted(runtime - reviewed)],
            "apks": apks}


EMOJI_TERMS = {
    "assets/licenses/emoji2/LICENSE-Apache-2.0.txt": "809fa1ed21450f59827d1e9aec720bbc4b687434fa22283c6cb5dd82a47ab9c0",
    "assets/licenses/emoji2/NOTICE-FlatBuffers.txt": "46f3993719e8279ad52ea984b168268ed8b24b4feee069da50fe2a0505b9d9d5",
}


def check_emoji_terms(apk):
    for path, expected in EMOJI_TERMS.items():
        matches = [e for e in apk["notice_entries"] if e["path"].casefold() == path.casefold()]
        if len(matches) != 1 or matches[0]["path"] != path or matches[0]["sha256"] != expected:
            raise ValueError(f"Missing, ambiguous or changed Emoji2 terms: {path}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in ("cache", "inventory", "audit", "apk_root", "output"):
        parser.add_argument(name, type=Path)
    args = parser.parse_args()
    result = collect(args.cache, json.loads(args.inventory.read_text()),
                     json.loads(args.audit.read_text()), args.apk_root)
    for apk in result["apks"]:
        check_emoji_terms(apk)
        apk["emoji_terms_verified"] = True
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2) + "\n")


if __name__ == "__main__":
    main()
