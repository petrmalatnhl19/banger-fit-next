"""Require a recorded direct parent and root path for every observed target."""
import argparse
import json
from pathlib import Path
import sys

TARGETS = {
    "com.google.guava:guava:33.4.0-jre",
    "org.apache.commons:commons-lang3:3.16.0",
    "org.apache.httpcomponents:httpclient:4.5.6",
    "org.bouncycastle:bcpkix-jdk18on:1.80.2",
    "org.bouncycastle:bcprov-jdk18on:1.80.2",
}
PHASES = {"build-environment", "inventory", "assemble-lint-domain-detekt", "connected-test"}


def summarize(report, rows):
    if report.get("schema") != 1 or report.get("status") not in {"findings", "no_known_findings", "review_required"}:
        raise ValueError("Cache report missing or incomplete")
    actual = {
        f"{row['group']}:{row['module']}:{row['version']}"
        for row in report["binary_artifacts"]
    } & TARGETS
    valid = set()
    errors = 0
    for row in rows:
        if row.get("schema") != 1 or row.get("phase") not in PHASES or row.get("error"):
            errors += 1
            continue
        chain = row.get("chain")
        target = row.get("target")
        if (target not in TARGETS or not isinstance(row.get("scope"), str) or not row["scope"]
                or not isinstance(chain, list) or len(chain) < 2
                or chain[-1] != target or chain[-2] != row.get("parent")
                or not all(isinstance(part, str) and part for part in chain)):
            errors += 1
            continue
        valid.add(target)
    return {"observed_targets": sorted(actual), "traced_targets": sorted(valid),
            "missing_targets": sorted(actual - valid), "invalid_or_error_rows": errors}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("cache_report", type=Path)
    parser.add_argument("trace", type=Path)
    args = parser.parse_args()
    try:
        report = json.loads(args.cache_report.read_text(encoding="utf-8"))
        rows = [json.loads(line) for line in args.trace.read_text(encoding="utf-8").splitlines()] if args.trace.exists() else []
        summary = summarize(report, rows)
        print(json.dumps(summary, indent=2))
        return 1 if summary["missing_targets"] or summary["invalid_or_error_rows"] else 0
    except (OSError, ValueError, KeyError, TypeError) as error:
        print(f"Resolution trace incomplete: {type(error).__name__}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
