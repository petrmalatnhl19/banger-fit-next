"""Read-only review of a Gradle-generated SHA-256 candidate, never activate it."""
import argparse
import csv
import json
from pathlib import Path
import re
from urllib.parse import urlparse
import xml.etree.ElementTree as ET

NS = "{https://schema.gradle.org/dependency-verification}"
SHA256 = re.compile(r"[0-9a-f]{64}")


def load_reference(directory):
    expected = {}

    def add(module, version, url, digest):
        group, name = module.split(":", 1)
        artifact = urlparse(url).path.rsplit("/", 1)[-1]
        key = (group, name, version, artifact)
        if not artifact or not SHA256.fullmatch(digest):
            raise ValueError(f"Invalid reference for {key}")
        if key in expected and expected[key] != digest:
            raise ValueError(f"Conflicting reference for {key}")
        expected[key] = digest

    for filename in ("release-license-inventory.tsv", "other-license-inventory.tsv"):
        with (directory / filename).open(encoding="utf-8", newline="") as stream:
            for row in csv.DictReader(stream, delimiter="\t"):
                add(row["module"], row["version"], row["pom_url"], row["pom_sha256"])
    with (directory / "release-publisher-checksums.tsv").open(encoding="utf-8", newline="") as stream:
        for row in csv.DictReader(stream, delimiter="\t"):
            if row["result"] != "verified_publisher_checksum":
                raise ValueError("Unverified reference artifact")
            add(row["module"], row["version"], row["published_artifact_url"], row["download_sha256"])
    if not expected:
        raise ValueError("No reference evidence")
    return expected


def parse_candidate(xml_bytes):
    if len(xml_bytes) > 20_000_000 or b"<!DOCTYPE" in xml_bytes.upper():
        raise ValueError("Unexpected XML size or DOCTYPE")
    root = ET.fromstring(xml_bytes)
    if root.tag != NS + "verification-metadata":
        raise ValueError("Not Gradle verification metadata")
    config = root.find(NS + "configuration")
    components = root.find(NS + "components")
    if config is None or components is None:
        raise ValueError("Missing configuration or components")
    if config.findtext(NS + "verify-metadata") != "true":
        raise ValueError("Metadata verification is not enabled")
    for item in config:
        if item.tag not in {NS + "verify-metadata", NS + "verify-signatures"} and (
                len(item) or (item.text or "").strip() or item.attrib):
            raise ValueError(f"Unexpected verification configuration: {item.tag}")
    observed = {}
    for component in components:
        if component.tag != NS + "component":
            raise ValueError("Unexpected component element")
        coordinate = tuple(component.get(field, "") for field in ("group", "name", "version"))
        if not all(coordinate) or not len(component):
            raise ValueError("Incomplete component")
        for artifact in component:
            name = artifact.get("name", "")
            if artifact.tag != NS + "artifact" or not name or "/" in name or "\\" in name:
                raise ValueError("Invalid artifact name")
            key = (*coordinate, name)
            if key in observed:
                raise ValueError(f"Duplicate candidate artifact: {key}")
            checksums = list(artifact)
            if len(checksums) != 1 or checksums[0].tag != NS + "sha256":
                raise ValueError(f"Expected exactly one SHA-256 for {key}")
            digest = checksums[0].get("value", "").lower()
            if len(checksums[0]) or not SHA256.fullmatch(digest):
                raise ValueError(f"Invalid or alternate SHA-256 for {key}")
            observed[key] = digest
    if not observed:
        raise ValueError("Empty candidate")
    return observed


def compare(observed, expected):
    def row(key, **extra):
        return dict(zip(("group", "module", "version", "artifact"), key), **extra)
    matched, mismatched, unreviewed = [], [], []
    for key, digest in sorted(observed.items()):
        if key not in expected:
            unreviewed.append(row(key, candidate_sha256=digest))
        elif expected[key] != digest:
            mismatched.append(row(key, candidate_sha256=digest, prior_sha256=expected[key]))
        else:
            matched.append(row(key, sha256=digest))
    absent = [row(key, prior_sha256=expected[key]) for key in sorted(expected.keys() - observed.keys())]
    return {
        "status": "blocked" if mismatched or not matched else "candidate_only_review_required",
        "candidate_artifacts": len(observed), "matched": len(matched),
        "mismatched": len(mismatched), "unreviewed": len(unreviewed),
        "reference_not_observed": len(absent), "matches": matched,
        "mismatches": mismatched, "unreviewed_artifacts": unreviewed,
        "references_not_observed": absent,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("candidate", type=Path)
    parser.add_argument("reference_directory", type=Path)
    parser.add_argument("report", type=Path)
    args = parser.parse_args()
    try:
        report = compare(parse_candidate(args.candidate.read_bytes()), load_reference(args.reference_directory))
    except (OSError, ET.ParseError, ValueError, KeyError) as error:
        report = {"status": "blocked", "error": str(error)}
    args.report.parent.mkdir(parents=True, exist_ok=True)
    args.report.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print("Dependency verification candidate:", report["status"],
          {key: report[key] for key in ("candidate_artifacts", "matched", "mismatched", "unreviewed")
           if key in report})
    return 1 if report["status"] == "blocked" else 0


if __name__ == "__main__":
    raise SystemExit(main())
