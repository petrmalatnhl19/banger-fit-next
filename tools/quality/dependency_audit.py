"""Fail closed on known OSV advisories and incomplete dependency scan.

Only public Maven package names and exact versions are sent to OSV.
No source, repository name, tokens, paths or user data are submitted.
"""
import json
from pathlib import Path
import re
import sys
import urllib.request

URL = "https://api.osv.dev/v1/querybatch"
REPORT = Path("build/reports/dependency-audit")
BATCH_SIZE = 50
REQUIRED = {
    ":app:debugRuntimeClasspath", ":app:qaRuntimeClasspath",
    ":app:releaseRuntimeClasspath", ":app:debugAndroidTestRuntimeClasspath",
    ":core:domain:testRuntimeClasspath", "::buildscript:classpath",
    "::detekt",
}


def load_inventory(document):
    if document.get("schema") != 1 or document.get("unresolved") != []:
        raise ValueError("Unresolved dependencies or unsupported inventory")
    present = {row["scope"] for row in document["configurations"] if row["modules"] > 0}
    if not REQUIRED <= present:
        raise ValueError("Missing required dependency configurations")
    packages = set()
    for row in document["packages"]:
        name, version = row["name"], row["version"]
        if not re.fullmatch(r"[A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+", name):
            raise ValueError("Invalid Maven coordinate")
        if not re.fullmatch(r"[A-Za-z0-9_.+~-]+", version) or version.endswith("-SNAPSHOT"):
            raise ValueError("Non-exact or snapshot dependency version")
        packages.add((name, version))
    if not packages:
        raise ValueError("Empty Maven inventory")
    return sorted(packages)


def request_batch(queries):
    data = json.dumps({"queries": queries}).encode()
    request = urllib.request.Request(URL, data=data, headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.load(response)


def scan(packages, query=request_batch):
    findings = {}
    for start in range(0, len(packages), BATCH_SIZE):
        pending = [
            {"package": {"ecosystem": "Maven", "name": name}, "version": version}
            for name, version in packages[start:start + BATCH_SIZE]
        ]
        for _ in range(10):
            if not pending:
                break
            results = query(pending).get("results")
            if not isinstance(results, list) or len(results) != len(pending):
                raise ValueError("OSV incomplete batch response")
            next_pending = []
            for item, result in zip(pending, results):
                if not isinstance(result, dict):
                    raise ValueError("OSV invalid package result")
                advisories = result.get("vulns", [])
                if not isinstance(advisories, list):
                    raise ValueError("OSV invalid advisory list")
                key = (item["package"]["name"], item["version"])
                for advisory in advisories:
                    identifier = advisory.get("id")
                    if not isinstance(identifier, str) or not identifier:
                        raise ValueError("OSV invalid advisory ID")
                    findings.setdefault(key, set()).add(identifier)
                if result.get("next_page_token"):
                    next_pending.append({**item, "page_token": result["next_page_token"]})
            pending = next_pending
        if pending:
            raise ValueError("OSV pagination guard exceeded; scan incomplete")
    return [
        {"name": name, "version": version, "advisories": sorted(ids)}
        for (name, version), ids in sorted(findings.items())
    ]


def main():
    report = {"schema": 1, "status": "incomplete", "packages_scanned": 0}
    REPORT.mkdir(parents=True, exist_ok=True)
    try:
        inventory = json.loads((REPORT / "inventory.json").read_text())
        packages = load_inventory(inventory)
        findings = scan(packages)
        report.update(status="findings" if findings else "no_known_findings",
                      packages_scanned=len(packages), findings=findings)
        print(f"OSV: {len(packages)} Maven versions, {len(findings)} affected versions")
        return 1 if findings else 0
    except (OSError, ValueError, KeyError, TypeError) as error:
        report["error_type"] = type(error).__name__
        print(f"Dependency scan incomplete: {type(error).__name__}", file=sys.stderr)
        return 2
    finally:
        (REPORT / "osv-report.json").write_text(json.dumps(report, indent=2) + "\n")


if __name__ == "__main__":
    sys.exit(main())
