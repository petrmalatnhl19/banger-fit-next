"""Audit downloaded Maven binaries from a fresh normal Gradle build (not bootstrap)."""
import argparse
import csv
import hashlib
import json
from pathlib import Path
import re
import sys

from dependency_audit import load_inventory, scan

BINARY_SUFFIXES = {".jar", ".aar", ".zip", ".klib", ".so", ".dll", ".exe", ".wasm"}
COORDINATE = re.compile(r"[A-Za-z0-9_.-]+")
VERSION = re.compile(r"[A-Za-z0-9_.+~-]+")
SHA256 = re.compile(r"[0-9a-f]{64}")


def digest_file(path):
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def validate_coordinate(group, module, version):
    if (not COORDINATE.fullmatch(group) or not COORDINATE.fullmatch(module)
            or not VERSION.fullmatch(version) or version.endswith("-SNAPSHOT")):
        raise ValueError("Invalid cached Maven coordinate")


def cache_inventory(cache):
    if not cache.is_dir():
        raise ValueError("Missing Maven artifact cache")
    rows = []
    for path in sorted(cache.rglob("*")):
        if path.is_symlink():
            raise ValueError("Unexpected symlink in Maven artifact cache")
        if not path.is_file() or path.suffix.lower() not in BINARY_SUFFIXES:
            continue
        relative = path.relative_to(cache).parts
        if len(relative) != 5:
            raise ValueError("Unexpected Maven cache binary layout")
        group, module, version, _, artifact = relative
        validate_coordinate(group, module, version)
        rows.append({"group": group, "module": module, "version": version,
                     "artifact": artifact, "sha256": digest_file(path)})
    if not rows:
        raise ValueError("No cached Maven binary artifacts")
    return rows


def capture_inventory(path):
    captured = {}
    with path.open(encoding="utf-8", newline="") as stream:
        for row in csv.DictReader(stream, delimiter="\t"):
            key = (row["group"], row["module"], row["version"])
            validate_coordinate(*key)
            if not SHA256.fullmatch(row["sha256"]):
                raise ValueError("Invalid capture hash")
            if Path(row["artifact"]).suffix.lower() not in BINARY_SUFFIXES:
                continue
            captured.setdefault(key, set()).add(row["sha256"])
    if not captured:
        raise ValueError("Empty capture comparison inventory")
    return captured


def compare_cache(rows, captured, inventory):
    normal_coordinates = {(row["group"], row["module"], row["version"]) for row in rows}
    previous = set(inventory)
    matches, not_captured, different = [], [], []
    for row in rows:
        key = (row["group"], row["module"], row["version"])
        if key not in captured:
            not_captured.append(row)
        elif row["sha256"] not in captured[key]:
            different.append(row)
        else:
            matches.append(row)
    extras = sorted({(f"{g}:{m}", v) for g, m, v in normal_coordinates} - previous)
    capture_only = sorted(set(captured) - normal_coordinates)
    return {"cached_binary_files": len(rows), "cached_binary_coordinates": len(normal_coordinates),
            "hash_matches_to_capture": len(matches), "binary_hash_not_in_capture": different,
            "binary_coordinate_not_in_capture": not_captured,
            "extra_coordinates_over_preflight": [{"name": n, "version": v} for n, v in extras],
            "capture_binary_coordinates_not_downloaded": [
                {"name": f"{g}:{m}", "version": v} for g, m, v in capture_only],
            "binary_artifacts": rows}, sorted(previous | {(f"{g}:{m}", v) for g, m, v in normal_coordinates})


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("cache", type=Path)
    parser.add_argument("inventory", type=Path)
    parser.add_argument("capture", type=Path)
    parser.add_argument("report", type=Path)
    args = parser.parse_args()
    report = {"schema": 1, "status": "incomplete"}
    try:
        inventory = load_inventory(json.loads(args.inventory.read_text()))
        report.update(compare_cache(cache_inventory(args.cache),
                                    capture_inventory(args.capture), inventory)[0])
        packages = sorted(set(inventory) | {
            (row["group"] + ":" + row["module"], row["version"]) for row in report["binary_artifacts"]})
        findings = scan(packages)
        report.update(packages_scanned=len(packages), findings=findings,
                      status="findings" if findings else "no_known_findings")
        if report["binary_hash_not_in_capture"] or report["binary_coordinate_not_in_capture"]:
            report["status"] = "review_required" if not findings else "findings"
        print("Normal build cache audit:", report["status"], "packages", len(packages),
              "affected", len(findings), "extra", len(report["extra_coordinates_over_preflight"]))
        return 0 if report["status"] == "no_known_findings" else 1
    except (OSError, ValueError, KeyError, TypeError) as error:
        report["error_type"] = type(error).__name__
        print(f"Normal build cache audit incomplete: {type(error).__name__}", file=sys.stderr)
        return 2
    finally:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    raise SystemExit(main())
