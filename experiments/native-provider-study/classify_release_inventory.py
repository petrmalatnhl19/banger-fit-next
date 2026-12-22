#!/usr/bin/env python3
"""Derive candidate runtime inventory from a captured Gradle graph, not an APK SBOM."""
import argparse
import hashlib
import json
from pathlib import Path
import sys
from collections import Counter

APP = ":app:releaseRuntimeClasspath"
DATA = ":core:data:releaseRuntimeClasspath"


def unique_object(pairs):
    obj = {}
    for key, value in pairs:
        if key in obj:
            raise ValueError(f"duplicate JSON key: {key}")
        obj[key] = value
    return obj


def classify(raw):
    source = json.loads(raw, object_pairs_hook=unique_object)
    if not isinstance(source, dict) or type(source.get("schema")) is not int or source["schema"] != 1:
        raise ValueError("unsupported schema")
    if source.get("unresolved") != []:
        raise ValueError("unresolved or absent dependency evidence")
    configs, packages = source.get("configurations"), source.get("packages")
    if not isinstance(configs, list) or not isinstance(packages, list):
        raise ValueError("missing graph")
    declared = {}
    for item in configs:
        if not isinstance(item, dict):
            raise ValueError("invalid configuration")
        scope, modules = item.get("scope"), item.get("modules")
        if (not isinstance(scope, str) or not scope or scope in declared
                or type(modules) is not int or modules < 0):
            raise ValueError("invalid or duplicate configuration")
        declared[scope] = modules
    if not {APP, DATA} <= declared.keys():
        raise ValueError("missing target release configurations")
    observed = Counter()
    seen = set()
    rows = []
    synthetic = []
    for item in packages:
        if not isinstance(item, dict):
            raise ValueError("invalid package")
        name, version, scopes = (item.get(k) for k in ("name", "version", "scopes"))
        if (not isinstance(name, str) or name.count(":") != 1
                or any(not part.strip() for part in name.split(":"))
                or not isinstance(version, str) or not version.strip()
                or not isinstance(scopes, list) or not scopes
                or any(not isinstance(s, str) or s not in declared for s in scopes)
                or len(scopes) != len(set(scopes))):
            raise ValueError("invalid package or scope")
        id_ = (name, version)
        if id_ in seen:
            raise ValueError("duplicate package coordinate")
        seen.add(id_)
        observed.update(scopes)
        in_app, in_data = APP in scopes, DATA in scopes
        if name.startswith("local.synthetic:"):
            if in_app or in_data:
                raise ValueError("synthetic component in release runtime graph")
            synthetic.append({"name": name, "version": version, "scopes": sorted(scopes)})
        if in_app or in_data:
            rows.append({"name": name, "version": version,
                         "app_release": in_app, "data_release": in_data,
                         "license_status": "UNREVIEWED"})
    if any(observed[s] != n for s, n in declared.items()):
        raise ValueError("configuration count does not match package evidence")
    rows.sort(key=lambda r: (r["name"], r["version"]))
    return {
        "schema": 1,
        "scope": "captured-graph-candidates-only",
        "production": "HOLD",
        "source_sha256": hashlib.sha256(raw).hexdigest(),
        "counts": {
            "all_packages": len(packages),
            "app_release": declared[APP],
            "data_release": declared[DATA],
            "overlap": sum(r["app_release"] and r["data_release"] for r in rows),
            "union": len(rows),
            "outside_target_scopes": len(packages) - len(rows)
        },
        "synthetic_outside_release": sorted(synthetic, key=lambda r: (r["name"], r["version"])),
        "candidates": rows
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("inventory", type=Path)
    args = parser.parse_args()
    try:
        result = classify(args.inventory.read_bytes())
    except (OSError, ValueError) as exc:
        parser.exit(1, f"BLOCKED: {exc}\n")
    json.dump(result, sys.stdout, indent=2)
    print()


if __name__ == "__main__":
    main()
