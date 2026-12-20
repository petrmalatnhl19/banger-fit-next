"""Report new candidate metadata without modifying or approving the existing baseline."""
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

NS = "{https://schema.gradle.org/dependency-verification}"
SHA256 = re.compile(r"[a-f0-9]{64}")


def hashes(path):
    root = ET.parse(path).getroot()
    result = {}
    for component in root.findall(f"{NS}components/{NS}component"):
        coordinate = tuple(component.attrib[k] for k in ("group", "name", "version"))
        for artifact in component.findall(f"{NS}artifact"):
            key = (*coordinate, artifact.attrib["name"])
            values = {n.attrib["value"] for n in artifact.findall(f"{NS}sha256")}
            if not values or any(not SHA256.fullmatch(value) for value in values):
                raise ValueError(f"Missing or invalid checksum: {key}")
            if key in result:
                raise ValueError(f"Duplicate metadata: {key}")
            result[key] = values
    return result


def compare(baseline, candidate):
    old, new = hashes(baseline), hashes(candidate)
    changed = [key for key, values in old.items() if new.get(key) != values]
    if changed:
        raise ValueError(f"Candidate changed approved baseline: {changed[:10]}")
    return [
        {"group": key[0], "module": key[1], "version": key[2], "artifact": key[3],
         "sha256": sorted(values), "status": "UNREVIEWED"}
        for key, values in sorted(new.items()) if key not in old
    ]


if __name__ == "__main__":
    delta = compare(Path(sys.argv[1]), Path(sys.argv[2]))
    if not delta:
        raise ValueError("No candidate additions found")
    Path(sys.argv[3]).write_text(json.dumps(delta, indent=2) + "\n", encoding="utf-8")
    print(f"{len(delta)} new artifacts requiring review")
