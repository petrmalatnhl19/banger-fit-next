"""Validate actual Gradle inventory and create a public-only advisory scan input."""
import argparse
import copy
import json
from pathlib import Path

from stage_test_repository import GROUP, MODULE, VERSION

NAME = f"{GROUP}:{MODULE}"
VENDOR = "net.zetetic:sqlcipher-android"
COMPILE = ":core:data:debugAndroidTestCompileClasspath"
RUNTIME = ":core:data:debugAndroidTestRuntimeClasspath"


def check(document):
    if document.get("schema") != 1 or document.get("unresolved") != []:
        raise ValueError("Invalid or unresolved Gradle inventory")
    rows = document["packages"]
    if any(row["name"] == VENDOR for row in rows):
        raise ValueError("Original vendor provider still resolves")
    candidates = [row for row in rows if row["name"].startswith(GROUP + ":")]
    if len(candidates) != 1 or candidates[0]["name"] != NAME or candidates[0]["version"] != VERSION:
        raise ValueError("Unexpected or absent study provider")
    if set(candidates[0]["scopes"]) != {COMPILE, RUNTIME}:
        raise ValueError("Study provider is not isolated to debug Android tests")
    sqlite = {row["version"] for row in rows if row["name"] == "androidx.sqlite:sqlite-android"
              and RUNTIME in row["scopes"]}
    if sqlite != {"2.7.0"}:
        raise ValueError("Unexpected SQLite runtime dependency")
    # Retain exact resolved public components. Include upstream Java wrapper origin in advisory review.
    public = copy.deepcopy(document)
    for row in public["packages"]:
        if row["name"] == NAME:
            row.update(name=VENDOR, version="4.22.0")
    return public


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("inventory", type=Path)
    parser.add_argument("public_scan_input", type=Path)
    args = parser.parse_args()
    public = check(json.loads(args.inventory.read_text()))
    with args.public_scan_input.open("x", encoding="utf-8") as stream:
        json.dump(public, stream, indent=2)
        stream.write("\n")
    print("PASS: test-only provider, vendor absent, SQLite 2.7.0; public scan input includes upstream wrapper origin")
