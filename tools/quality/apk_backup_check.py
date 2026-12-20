"""Fail closed unless decoded APK manifest and backup resources match policy."""
import argparse
from pathlib import Path
import xml.etree.ElementTree as ET

A = "{http://schemas.android.com/apk/res/android}"
DOMAINS = {
    "root", "file", "database", "sharedpref", "external",
    "device_root", "device_file", "device_database", "device_sharedpref",
}


def exclusions(node):
    return (
        len(node) == len(DOMAINS)
        and {child.get("domain") for child in node} == DOMAINS
        and all(child.tag == "exclude" and child.get("path") == "."
                and set(child.attrib) == {"domain", "path"} for child in node)
    )


def validate(manifest, legacy, modern):
    app = manifest.find("application")
    return (
        app is not None
        and app.get(A + "allowBackup") == "false"
        and app.get(A + "fullBackupContent") == "@xml/backup_rules"
        and app.get(A + "dataExtractionRules") == "@xml/data_extraction_rules"
        and legacy.tag == "full-backup-content"
        and exclusions(legacy)
        and modern.tag == "data-extraction-rules"
        and [child.tag for child in modern] == ["cloud-backup", "device-transfer"]
        and all(exclusions(child) for child in modern)
    )


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("files", nargs=3, type=Path)
    args = parser.parse_args()
    passed = validate(*(ET.parse(path).getroot() for path in args.files))
    print("Packaged backup policy: " + ("PASS" if passed else "FAIL"))
    return int(not passed)


if __name__ == "__main__":
    raise SystemExit(main())
