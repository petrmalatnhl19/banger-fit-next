#!/usr/bin/env bash
set -euo pipefail
report=build/reports/source-style
mkdir -p "$report"
work=$(mktemp -d "${RUNNER_TEMP:?}/banger-ktlint.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' --max-time 120 \
  https://github.com/ktlint/ktlint/releases/download/2.0.0/ktlint -o "$work/ktlint.jar"
printf '%s  %s\n' '863fb449dff3d682a28eef9d00efec86e7da80228a413a11d235eda7472478e5' "$work/ktlint.jar" | sha256sum --check
java_bin="${JAVA_HOME_17_X64:?}/bin/java"
test -x "$java_bin"
"$java_bin" -jar "$work/ktlint.jar" --version | tee "$report/version.txt"
git ls-files -z -- '*.kt' '*.kts' > "$work/sources"
mapfile -d '' -t sources < "$work/sources"
test "${#sources[@]}" -gt 0
printf '%s\n' "${sources[@]}" > "$report/sources.txt"
printf 'Tracked Kotlin files: %s\n' "${#sources[@]}"
# Explicit list: no generated/build files, no autoformatting, no custom rule plugins.
"$java_bin" -jar "$work/ktlint.jar" --reporter=plain "${sources[@]}" 2>&1 | tee "$report/ktlint.txt"
git diff --exit-code -- '*.kt' '*.kts'
