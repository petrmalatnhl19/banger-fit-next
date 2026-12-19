#!/usr/bin/env bash
set -euo pipefail
report=build/reports/source-style
mkdir -p "$report"
work=$(mktemp -d "${RUNNER_TEMP:?}/banger-ktlint.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' --max-time 120 \
  https://github.com/ktlint/ktlint/releases/download/2.0.0/ktlint_linux-x86-64 -o "$work/ktlint"
printf '%s  %s\n' '78c02e7af9127883b76fe691ff6607d140b4d6fcb09f3d19847fa111fe96c4f0' "$work/ktlint" | sha256sum --check
chmod u+x "$work/ktlint"
"$work/ktlint" --version | tee "$report/version.txt"
git ls-files -z -- '*.kt' '*.kts' > "$work/sources"
mapfile -d '' -t sources < "$work/sources"
test "${#sources[@]}" -gt 0
printf '%s\n' "${sources[@]}" > "$report/sources.txt"
printf 'Tracked Kotlin files: %s\n' "${#sources[@]}"
# Explicit list: no generated/build files, no autoformatting, no custom rule plugins.
"$work/ktlint" --reporter=plain "${sources[@]}" 2>&1 | tee "$report/ktlint.txt"
git diff --exit-code -- '*.kt' '*.kts'
