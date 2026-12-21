#!/usr/bin/env bash
# Build the diagnostic APK only; no upload, app deployment or release signing.
set -euo pipefail
umask 077
here=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
[[ $# -ge 3 && $# -le 5 ]] || { echo "Usage: $0 NATIVE_BUILD_DIR NEW_PACKAGE_DIR INPUT_CACHE [x86_64|arm64-v8a] [instrumentation|manual]" >&2; exit 2; }
abi=${4:-x86_64}
case "$abi" in
  x86_64|arm64-v8a) ;;
  *) echo "Unsupported diagnostic ABI: $abi" >&2; exit 2 ;;
esac
mode=${5:-instrumentation}
case "$mode" in
  instrumentation) manifest=AndroidManifest.xml; package=cz.banger.providerstudy; apk_name="provider-study-$abi.apk" ;;
  manual)
    [[ "$abi" == arm64-v8a ]] || { echo "Manual diagnostic requires ARM64" >&2; exit 2; }
    manifest=ManualAndroidManifest.xml; package=cz.banger.providerstudy.manual; apk_name="BANGER-FIT-ARM64-DIAGNOSTIC.apk" ;;
  *) echo "Unsupported diagnostic mode: $mode" >&2; exit 2 ;;
esac
native_work=$(cd -- "$1" && pwd)
python3 "$here/../verify_native_study.py" "$native_work" "$abi"
expected_so_sha=$(python3 -I "$here/verify_native_input.py" "$native_work" "$abi")
so="$native_work/out/libs/$abi/libsqlcipher.so"
mkdir -- "$2"
work=$(cd -- "$2" && pwd)
mkdir -p -- "$3"
cache=$(cd -- "$3" && pwd)
export LC_ALL=C TZ=UTC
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
fetch 'https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk_x64_linux_hotspot_17.0.21.1_2.tar.gz' temurin17.tar.gz 0b0ac5eab6db6abaec68c9913bcddb31321e5da411c45073d520d9c125e6f7b4
fetch https://dl.google.com/android/repository/platform-36_r02.zip platform-36.zip 37607369a28c5b640b3a7998868d45898ebcb777565a0e85f9acf36f29631d2e
fetch https://dl.google.com/android/repository/build-tools_r36_linux.zip build-tools-36.zip 5d9ac77fb6ff43d9da518a337b4fcf8f9097113df531d99ccefe80ef7ce8250b
fetch https://repo.maven.apache.org/maven2/net/zetetic/sqlcipher-android/4.22.0/sqlcipher-android-4.22.0.aar vendor-sqlcipher.aar a3e7a7b853436fb00114b27e3e61724b1fe8dc67a03cdc24f62047d235839615
fetch https://dl.google.com/dl/android/maven2/androidx/sqlite/sqlite-android/2.7.0/sqlite-android-2.7.0.aar sqlite-android.aar 61694731fb7108d40e2b9ffbb72af21f8b3de33b4af304130cc62f42fa5e001d
fetch https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/2.1.20/kotlin-stdlib-2.1.20.jar kotlin-stdlib.jar 1bcc74e8ce84e2c25eaafde10f1248349cce3062b6e36978cbeec610db1e930a
fetch https://dl.google.com/dl/android/maven2/androidx/annotation/annotation-jvm/1.9.1/annotation-jvm-1.9.1.jar annotation-jvm.jar 1e343917ebf27ba96fe4dc52b1cad7fd32b738fbc6355bb6cd5b3b305d7212d0
mkdir "$work/jdk" "$work/platform" "$work/build-tools" "$work/classes" "$work/dex"
tar -xzf "$cache/temurin17.tar.gz" -C "$work/jdk" --strip-components=1
unzip -q "$cache/platform-36.zip" -d "$work/platform"
unzip -q "$cache/build-tools-36.zip" -d "$work/build-tools"
export JAVA_HOME="$work/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
bt="$work/build-tools/android-16"
android="$work/platform/android-36/android.jar"
python3 -I - "$cache" "$work" "$so" "$abi" <<'PY'
from pathlib import Path
import sys, zipfile
cache, work, so = map(Path, sys.argv[1:4])
abi = sys.argv[4]
with zipfile.ZipFile(cache/'vendor-sqlcipher.aar') as src, zipfile.ZipFile(work/f'diagnostic-{abi}.aar','w') as dst:
    assert len(set(src.namelist())) == len(src.namelist())
    for item in src.infolist():
        if not item.filename.startswith('jni/'):
            dst.writestr(item, src.read(item))
    dst.writestr(f'jni/{abi}/libsqlcipher.so', so.read_bytes(), compress_type=zipfile.ZIP_DEFLATED)
with zipfile.ZipFile(cache/'vendor-sqlcipher.aar') as src, zipfile.ZipFile(work/f'diagnostic-{abi}.aar') as dst:
    assert all(src.read(n) == dst.read(n) for n in src.namelist() if not n.startswith('jni/'))
    assert [n for n in dst.namelist() if n.startswith('jni/')] == [f'jni/{abi}/libsqlcipher.so']
    assert dst.read(f'jni/{abi}/libsqlcipher.so') == so.read_bytes()
    (work/'sqlcipher-classes.jar').write_bytes(dst.read('classes.jar'))
with zipfile.ZipFile(cache/'sqlite-android.aar') as z:
    (work/'sqlite-classes.jar').write_bytes(z.read('classes.jar'))
PY
javac -encoding UTF-8 --release 8 -cp "$android:$work/sqlcipher-classes.jar:$work/sqlite-classes.jar:$cache/kotlin-stdlib.jar:$cache/annotation-jvm.jar" -d "$work/classes" "$here/ProviderSmoke.java" "$here/SyntheticProviderProbe.java" "$here/ManualProbeActivity.java"
jar cf "$work/probe.jar" -C "$work/classes" .
"$bt/d8" --release --min-api 26 --lib "$android" --output "$work/dex" "$work/probe.jar" "$work/sqlcipher-classes.jar" "$work/sqlite-classes.jar" "$cache/kotlin-stdlib.jar" "$cache/annotation-jvm.jar"
"$bt/aapt2" link -I "$android" --manifest "$here/$manifest" -o "$work/base.apk"
python3 -I - "$work" "$so" "$abi" <<'PY'
from pathlib import Path
import sys, zipfile
work, so = map(Path, sys.argv[1:3])
abi = sys.argv[3]
with zipfile.ZipFile(work/'base.apk') as base, zipfile.ZipFile(work/'unaligned.apk','w') as dst:
    for info in base.infolist(): dst.writestr(info, base.read(info))
    for dex in sorted((work/'dex').glob('classes*.dex')):
        dst.write(dex, dex.name, compress_type=zipfile.ZIP_DEFLATED)
    dst.write(so, f'lib/{abi}/libsqlcipher.so', compress_type=zipfile.ZIP_STORED)
PY
"$bt/zipalign" -P 16 -f 4 "$work/unaligned.apk" "$work/aligned.apk"
# Throwaway local diagnostic signing identity, not a production credential.
keytool -genkeypair -keystore "$work/local-probe-only.p12" -storetype PKCS12 -storepass android -alias localprobe -keyalg RSA -keysize 2048 -validity 365 -dname 'CN=Local Synthetic Provider Study' >/dev/null 2>&1
"$bt/apksigner" sign --ks "$work/local-probe-only.p12" --ks-pass pass:android --key-pass pass:android --ks-key-alias localprobe --out "$work/$apk_name" "$work/aligned.apk"
"$bt/apksigner" verify --verbose "$work/$apk_name"
"$bt/zipalign" -c -P 16 -v 4 "$work/$apk_name"
"$bt/aapt" dump permissions "$work/$apk_name" > "$work/permissions.txt"
grep -Fx "package: $package" "$work/permissions.txt"
! grep -q 'uses-permission' "$work/permissions.txt"
python3 -I - "$work/$apk_name" "$so" "$abi" "$expected_so_sha" <<'PY'
from pathlib import Path
import sys, zipfile
import hashlib
apk, so = map(Path, sys.argv[1:3])
abi, expected_sha = sys.argv[3:]
with zipfile.ZipFile(apk) as z:
    assert z.testzip() is None
    assert len(set(z.namelist())) == len(z.namelist())
    libs = [n for n in z.namelist() if n.startswith('lib/')]
    assert libs == [f'lib/{abi}/libsqlcipher.so']
    assert z.getinfo(libs[0]).compress_type == zipfile.ZIP_STORED
    assert z.read(libs[0]) == so.read_bytes()
    assert hashlib.sha256(z.read(libs[0])).hexdigest() == expected_sha
    assert 'classes.dex' in z.namelist()
PY
sha256sum "$work/$apk_name" | tee "$work/apk-sha256.txt"
echo "PASS: $abi diagnostic APK packaging, exact native digest, not runtime"
