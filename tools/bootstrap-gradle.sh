#!/usr/bin/env bash
set -euo pipefail
version=8.14.9
sha=a74b0d619ee5e00f660528209c00d653b176ff2bdd98f449573c5817c74cb8ff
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
