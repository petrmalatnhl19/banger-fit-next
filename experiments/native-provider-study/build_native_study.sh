#!/usr/bin/env bash
# Isolated x86_64 / arm64-v8a diagnostic build. No publish, credentials, or app changes.
set -euo pipefail
umask 077
here=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
[[ $# -ge 2 && $# -le 4 ]] || { echo "Usage: $0 NEW_BUILD_DIR INPUT_CACHE [x86_64|arm64-v8a] [r25c|r30]" >&2; exit 2; }
abi=${3:-x86_64}
case "$abi" in
  x86_64) openssl_target=android-x86_64 ;;
  arm64-v8a) openssl_target=android-arm64 ;;
  *) echo "Unsupported diagnostic ABI: $abi" >&2; exit 2 ;;
esac
ndk=${4:-r25c}
case "$ndk" in
  r25c)
    ndk_revision=25.2.9519653
    ndk_sha256=769ee342ea75f80619d985c2da990c48b3d8eaf45f48783a2d48870d04b46108
    ndk_sha1=53af80a1cce9144025b81c78c8cd556bff42bd0e
    ;;
  r30)
    ndk_revision=30.0.16248370
    ndk_sha256=753611f410d002cfcd3f3dc2ef49aad532089d3180b436c060a90bf0fcb64df2
    ndk_sha1=5107f898313790e449e87eee2183d9a20602dee9
    ;;
  *) echo "Unsupported diagnostic NDK: $ndk" >&2; exit 2 ;;
esac
mkdir -p -- "$2"
cache=$(cd -- "$2" && pwd)
mkdir -- "$1" # intentionally refuse an existing build directory
work=$(cd -- "$1" && pwd)
jobs="${BANGER_BUILD_JOBS:-4}"
[[ "$jobs" =~ ^[1-8]$ ]] || { echo "Invalid job count" >&2; exit 2; }
export LC_ALL=C TZ=UTC
# Timestamp of VERSION.dat in the signed, hash-pinned OpenSSL 3.5.10 release archive.
export SOURCE_DATE_EPOCH=1796135111
# This is a fixed, reviewed input cache, not a mutable binary dependency store.
fetch() {
  local url="$1" name="$2" hash="$3" temp
  if [[ ! -f "$cache/$name" ]]; then
    temp=$(mktemp "$cache/$name.XXXXXX")
    curl --fail --silent --show-error --location --retry 2 --max-time 240 "$url" -o "$temp"
    printf '%s  %s\n' "$hash" "$temp" | sha256sum --check -
    mv -- "$temp" "$cache/$name"
  fi
  printf '%s  %s\n' "$hash" "$cache/$name" | sha256sum --check -
}
base=https://github.com/openssl/openssl/releases/download/openssl-3.5.10
fetch "$base/openssl-3.5.10.tar.gz" openssl-3.5.10.tar.gz 809c73022dfbda5dc7c6c6908cb838d59cbbace61c02f4e6b5cbf0b3c456ca03
fetch "$base/openssl-3.5.10.tar.gz.asc" openssl-3.5.10.tar.gz.asc 4e5d2a47208b18db1859b1c612bdb09b57a53c2941b643ace215081a0582798d
fetch https://openssl-library.org/source/pubkeys.asc pubkeys.asc 56e106cd1c44bdb117aec24795f6dfbecaa9bfa0a2901b85331f0059aad16d53
python3 "$here/verify_openssl_source.py" "$cache/openssl-3.5.10.tar.gz" "$cache/openssl-3.5.10.tar.gz.asc" "$cache/pubkeys.asc"
ndk_archive="android-ndk-$ndk-linux.zip"
fetch "https://dl.google.com/android/repository/$ndk_archive" "$ndk_archive" "$ndk_sha256"
printf '%s  %s\n' "$ndk_sha1" "$cache/$ndk_archive" | sha1sum -c -
unzip -q "$cache/$ndk_archive" -d "$work"
export ANDROID_NDK_ROOT="$work/android-ndk-$ndk"
bin="$ANDROID_NDK_ROOT/toolchains/llvm/prebuilt/linux-x86_64/bin"
export PATH="$bin:$PATH"
grep -Fx "Pkg.Revision = $ndk_revision" "$ANDROID_NDK_ROOT/source.properties"
python3 - "$ANDROID_NDK_ROOT/meta/platforms.json" <<'PLATFORM_CHECK'
import json
from pathlib import Path
import sys
platforms = json.loads(Path(sys.argv[1]).read_text())
if not platforms["min"] <= 23 <= platforms["max"]:
    raise SystemExit("BLOCKED: NDK lacks required Android API 23")
print("PASS: reviewed NDK supports Android API 23")
PLATFORM_CHECK
"$bin/clang" --version
tar -xzf "$cache/openssl-3.5.10.tar.gz" -C "$work"
ssl="$work/openssl-3.5.10"
(
  cd "$ssl"
  ./Configure "$openssl_target" -D__ANDROID_API__=23 no-shared -Wl,-z,max-page-size=16384 -Wl,-z,common-page-size=16384
  make -j"$jobs" build_generated
  make -j"$jobs" libcrypto.a
) > "$work/openssl.log" 2>&1 || { tail -60 "$work/openssl.log"; exit 1; }
sha256sum "$ssl/libcrypto.a"
# A freshly built archive is a different evidence object; never silently treat it as the old hash.
fetch_git() {
  local url="$1" rev="$2" dest="$3"
  git init -q "$dest"
  git -C "$dest" fetch --no-tags --depth=1 "$url" "$rev"
  git -C "$dest" checkout --detach FETCH_HEAD
  [[ "$(git -C "$dest" rev-parse HEAD)" == "$rev" ]]
  git -C "$dest" fsck --full --no-dangling
}
if [[ -n "${SSL_CERT_FILE:-}" && -f "$SSL_CERT_FILE" && -z "${GIT_SSL_CAINFO:-}" ]]; then
  export GIT_SSL_CAINFO="$SSL_CERT_FILE"
fi
fetch_git https://github.com/sqlcipher/sqlcipher-android.git 3645fc3dd799365fffa611a16132887f479a0631 "$work/android"
fetch_git https://github.com/sqlcipher/sqlcipher.git 9c847bda1c2a24f1fdec634399529253163766fc "$work/core"
[[ "$(git -C "$work/android" ls-tree HEAD sqlcipher/src/main/jni/sqlcipher/src | awk '{print $3}')" == 9c847bda1c2a24f1fdec634399529253163766fc ]]
(
  cd "$work/core"
  ./configure --with-tempstore=yes --disable-tcl
  make -j"$jobs" sqlite3.c
) > "$work/amalgamation.log" 2>&1 || { tail -60 "$work/amalgamation.log"; exit 1; }
vendor="$work/android/sqlcipher/src/main/jni"
cp "$work/core/sqlite3.c" "$work/core/sqlite3.h" "$vendor/sqlcipher/"
mkdir -p "$vendor/sqlcipher/android-libs/$abi" "$vendor/sqlcipher/android-libs/include"
cp "$ssl/libcrypto.a" "$vendor/sqlcipher/android-libs/$abi/"
cp -a "$ssl/include/." "$vendor/sqlcipher/android-libs/include/"
python3 "$here/verify_provider_flags.py" "$vendor/sqlcipher/Android.mk" > "$work/provider-flags.txt"
python3 "$here/verify_provider_flags.py" "$vendor/sqlcipher/Android.mk" --candidate-file "$work/provider-flags.txt"
export SQLCIPHER_CFLAGS="$(cat "$work/provider-flags.txt")"
mkdir "$work/out"
# Keep compiler working directory within the mapped root so DW_AT_comp_dir
# is reproducible across checkout paths. Preserve the linker-generated build ID.
(
  cd "$work"
  "$ANDROID_NDK_ROOT/ndk-build" -j"$jobs" NDK_PROJECT_PATH="$work/out" APP_BUILD_SCRIPT="$vendor/Android.mk" NDK_APPLICATION_MK="$vendor/Application.mk" APP_ABI="$abi" APP_PLATFORM=android-23 APP_OPTIM=release NDK_DEBUG=0 "APP_CFLAGS=-ffile-prefix-map=$work=/banger-native-study" "APP_LDFLAGS=-Wl,--exclude-libs,ALL -Wl,-Map,$work/sqlcipher-link.map" V=1
) > "$work/sqlcipher.log" 2>&1 || { tail -60 "$work/sqlcipher.log"; exit 1; }
so="$work/out/libs/$abi/libsqlcipher.so"
"$bin/llvm-readelf" -h -lW -d "$so" > "$work/elf.txt"
"$bin/llvm-strings" "$so" > "$work/strings.txt"
python3 "$here/verify_native_study.py" "$work" "$abi"
sha256sum "$ssl/libcrypto.a" "$work/core/sqlite3.c" "$work/core/sqlite3.h" "$so" "$work/sqlcipher-link.map" | tee "$work/native-sha256.txt"
echo "PASS: diagnostic native artifact and link evidence; not runtime approval"
