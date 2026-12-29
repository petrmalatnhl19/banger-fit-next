"""Fail closed unless decoded APK manifest and backup resources match policy."""
import argparse
import re
from pathlib import Path
import xml.etree.ElementTree as ET

A = "{http://schemas.android.com/apk/res/android}"
DOMAINS = {
    "root", "file", "database", "sharedpref", "external",
    "device_root", "device_file", "device_database", "device_sharedpref",
}


def exclusions(node):
    return (
        not node.attrib
        and len(node) == len(DOMAINS)
        and {child.get("domain") for child in node} == DOMAINS
        and all(child.tag == "exclude" and len(child) == 0 and child.get("path") == "."
                and set(child.attrib) == {"domain", "path"} for child in node)
    )


def reference_matches(value, name, table):
    # apkanalyzer emits numeric resource references in compiled manifests.
    if value == "@xml/" + name:
        return True
    match = re.fullmatch(r"@ref/(0x[0-9a-fA-F]+)", value or "")
    if not match:
        return False
    ids = re.findall(r"(?m)^\s*resource\s+(0x[0-9a-fA-F]+)\s+(?:[\w.]+:)?xml/" + re.escape(name) + r"(?=\s|$)", table)
    return len(ids) == 1 and int(ids[0], 16) == int(match[1], 16)


def resource_path(table, name):
    blocks = re.split(r"(?m)^\s*resource\s+", table)
    matches = [block for block in blocks if re.match(
        r"0x[0-9a-fA-F]+\s+(?:[\w.]+:)?xml/" + re.escape(name) + r"(?=\s|$)", block)]
    if len(matches) != 1:
        raise ValueError("Missing or ambiguous XML resource: " + name)
    # Only the default configuration is decoded by the current APK workflow.
    if len(re.findall(r"(?m)^[ \t]*\(", matches[0])) != 1:
        raise ValueError("Unexpected XML configuration: " + name)
    paths = re.findall(r"(?m)^\s*\(\)\s+\(file\)\s+(res/[\w./-]+)\s+type=XML\s*$", matches[0])
    if (len(paths) != 1 or not paths[0].endswith(".xml")
            or any(part in {"", ".", ".."} for part in paths[0].split("/"))):
        raise ValueError("Missing or ambiguous XML path: " + name)
    return "/" + paths[0]


def validate(manifest, legacy, modern, table):
    app = manifest.find("application")
    return (
        app is not None
        and app.get(A + "allowBackup") == "false"
        and reference_matches(app.get(A + "fullBackupContent"), "backup_rules", table)
        and reference_matches(app.get(A + "dataExtractionRules"), "data_extraction_rules", table)
        and legacy.tag == "full-backup-content"
        and exclusions(legacy)
        and modern.tag == "data-extraction-rules"
        and not modern.attrib
        and [child.tag for child in modern] == ["cloud-backup", "device-transfer"]
        and all(exclusions(child) for child in modern)
    )


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--resolve", choices=["backup_rules", "data_extraction_rules"])
    parser.add_argument("files", nargs="*", type=Path)
    args = parser.parse_args()
    if args.resolve:
        if len(args.files) != 1:
            parser.error("--resolve requires one resource table")
        print(resource_path(args.files[0].read_text(), args.resolve))
        return 0
    if len(args.files) != 4:
        parser.error("Expected manifest, legacy XML, modern XML and resource table")
    passed = validate(*(ET.parse(path).getroot() for path in args.files[:3]), args.files[3].read_text())
    print("Packaged backup policy: " + ("PASS" if passed else "FAIL"))
    return int(not passed)


if __name__ == "__main__":
    raise SystemExit(main())
