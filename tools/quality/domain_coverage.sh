#!/usr/bin/env bash
set -euo pipefail
# Official immutable release asset; checksum from GitHub release metadata.
work=$(mktemp -d "${RUNNER_TEMP:?}/banger-jacoco.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' --max-time 120 \
  https://github.com/jacoco/jacoco/releases/download/v0.8.15/jacoco-0.8.15.zip -o "$work/jacoco.zip"
printf '%s  %s\n' '5b3f6ddb724e761d25c937d68b0189a3a23f3e220e3282575ee0b53359e8110e' "$work/jacoco.zip" | sha256sum --check
unzip -p "$work/jacoco.zip" lib/jacocoagent.jar > "$work/agent.jar"
unzip -p "$work/jacoco.zip" lib/jacococli.jar > "$work/cli.jar"
test -s "$work/agent.jar"
test -s "$work/cli.jar"
export BANGER_JACOCO_AGENT="$work/agent.jar" BANGER_JACOCO_EXEC="$work/domain.exec"
./gradlew --dependency-verification=strict --no-daemon --no-build-cache --no-configuration-cache \
  --rerun-tasks -I tools/quality/domain_coverage.init.gradle :core:domain:test --stacktrace
test -s "$BANGER_JACOCO_EXEC"
report=build/reports/domain-coverage
mkdir -p "$report"
java -jar "$work/cli.jar" report "$BANGER_JACOCO_EXEC" \
  --classfiles core/domain/build/classes/kotlin/main \
  --sourcefiles core/domain/src/main/kotlin \
  --name 'BANGER FIT domain JVM tests' --xml "$report/coverage.xml" --html "$report/html"
python3 tools/quality/domain_coverage_check.py "$report/coverage.xml" core/domain/build/test-results/test > "$report/summary.json"
cat "$report/summary.json"
