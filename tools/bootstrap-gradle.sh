#!/usr/bin/env bash
set -euo pipefail
version=8.13
sha=20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78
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
