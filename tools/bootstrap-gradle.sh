#!/usr/bin/env bash
set -euo pipefail
version=9.9.4
sha=b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b
cache="${GRADLE_BOOTSTRAP_DIR:-$HOME/.cache/banger-gradle}"
mkdir -p "$cache"
zip="$cache/gradle-$version-bin.zip"
if [[ ! -f "$zip" ]]; then
  curl --fail --location --proto '=https' --tlsv1.2 \
    "https://services.gradle.org/distributions/gradle-$version-bin.zip" -o "$zip.part"
  mv "$zip.part" "$zip"
fi
printf '%s  %s\n' "$sha" "$zip" | sha256sum --check --status
# Re-extract from the verified distribution, never trust an existing extracted cache.
work=$(mktemp -d "$cache/extract.XXXXXX")
trap 'rm -rf "$work"' EXIT
unzip -q "$zip" -d "$work"
"$work/gradle-$version/bin/gradle" --no-daemon "$@"
