"""Reconcile 06C declarations and the data-only Google Maven POMs."""
import csv
import hashlib
import json
from pathlib import Path
import re
import urllib.request
import xml.etree.ElementTree as ET

HERE = Path(__file__).resolve().parent
BASE = "https://dl.google.com/dl/android/maven2/"
NS = "{http://maven.apache.org/POM/4.0.0}"
NAMES = {"Apache-2.0", "The Apache License, Version 2.0", "The Apache Software License, Version 2.0"}


def location(key):
    group, artifact, version = key
    if not (re.fullmatch(r"androidx\.(annotation|room|sqlite)", group)
            and re.fullmatch(r"[a-z0-9-]+", artifact)
            and re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", version)):
        raise ValueError("Unexpected data coordinate")
    return BASE + f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.pom"


def parse(key, raw):
    project = ET.fromstring(raw)
    for tag, value in zip(("groupId", "artifactId", "version"), key):
        if [x.text for x in project.findall(NS + tag)] != [value]:
            raise ValueError("POM identity mismatch")
    licenses = project.findall(NS + "licenses/" + NS + "license")
    if len(licenses) != 1:
        raise ValueError("Review license count")
    return dict(module=":".join(key[:2]), version=key[2], pom_url=location(key),
                pom_sha256=hashlib.sha256(raw).hexdigest(),
                declared_license_names=licenses[0].findtext(NS + "name"),
                declared_license_urls=licenses[0].findtext(NS + "url"))


def fetch(key):
    url = location(key)
    with urllib.request.urlopen(url, timeout=15) as response:
        raw = response.read(524289)
        if response.url != url or len(raw) > 524288:
            raise ValueError("Unexpected publisher response")
    return parse(key, raw)


def coordinates():
    data = json.loads((HERE / "run116-release-candidates.json").read_text())
    scope = {}
    for item in data["candidates"]:
        key = (*item["name"].split(":"), item["version"])
        if key in scope or not (item["app_release"] or item["data_release"]):
            raise ValueError("Invalid candidate")
        scope[key] = (item["app_release"], item["data_release"])
    return scope


def reconcile(scope, historical, additional):
    seen = set()
    for app, rows in ((True, historical), (False, additional)):
        for row in rows:
            key = (*row["module"].split(":"), row["version"])
            if key in seen or key not in scope or scope[key][0] != app:
                raise ValueError(f"Duplicate, extra or misplaced coordinate: {key}")
            if row["declared_license_names"] not in NAMES or not re.fullmatch(
                    r"https?://www\.apache\.org/licenses/LICENSE-2\.0\.txt", row["declared_license_urls"]):
                raise ValueError(f"Review license declaration: {key}")
            if not re.fullmatch("[0-9a-f]{64}", row["pom_sha256"]):
                raise ValueError("Invalid POM digest")
            if not app and row["pom_url"] != location(key):
                raise ValueError("Unexpected data POM URL")
            seen.add(key)
    if seen != set(scope):
        raise ValueError("Missing license declarations")
    return len(seen)


def main():
    import sys
    scope = coordinates()
    with (HERE.parents[1] / "docs/audits/06c/release-license-inventory.tsv").open() as stream:
        prior = list(csv.DictReader(stream, delimiter="\t"))
    additional = json.loads((HERE / "data-pom-declarations.json").read_text())["declarations"]
    count = reconcile(scope, prior, additional)
    if sys.argv[1:] == ["--refresh-check"]:
        if [fetch(key) for key in scope if not scope[key][0]] != additional:
            raise ValueError("Publisher evidence changed")
    elif sys.argv[1:]:
        raise ValueError("Unexpected option")
    print(f"PASS: {count} Apache-2.0 declarations, {len(additional)} data-only. RELEASE_HOLD")


if __name__ == "__main__":
    main()
