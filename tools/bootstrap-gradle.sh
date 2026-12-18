#!/usr/bin/env bash
set -euo pipefail
version=8.14.8
sha=94da89692fc3ca6d2d0ce6bb48548762ea0f1897ba444286f5c7f3759c7af651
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
