#!/usr/bin/env bash
# Synthetic emulator only: retain two screenshots, never retain an APK.
set -euo pipefail

apk="$1"
output="$2"
package='cz.banger.fit.next.dev'
activity="$package/cz.banger.fit.next.MainActivity"
window='/sdcard/banger-preview-window.xml'

test -s "$apk"
mkdir -p "$output"
adb install -r "$apk"

capture() {
    local mode="$1" name="$2" ready=0
    adb shell cmd uimode night "$mode"
    adb shell am force-stop "$package"
    adb shell am start -W -n "$activity"
    for attempt in 1 2 3 4 5; do
        if adb shell uiautomator dump "$window" >/dev/null 2>&1 &&
           adb shell cat "$window" | grep -Eq 'Welcome to BANGER FIT|Vítej v BANGER FIT'; then
            ready=1
            break
        fi
        sleep 2
    done
    test "$ready" -eq 1
    adb exec-out screencap -p > "$output/$name.png"
}
capture no home-light
capture yes home-dark
adb shell cmd uimode night auto
adb shell rm -f "$window"
python3 - "$output" <<'PYTHON'
import hashlib
import pathlib
import struct
import sys
import zlib

root = pathlib.Path(sys.argv[1])
digests = set()
for name in ('home-light.png', 'home-dark.png'):
    data = (root / name).read_bytes()
    if data[:8] != b'\x89PNG\r\n\x1a\n':
        raise ValueError(f'{name}: invalid PNG signature')
    offset = 8
    width = height = 0
    ended = False
    while offset + 12 <= len(data):
        length, kind = struct.unpack_from('>I4s', data, offset)
        end = offset + 12 + length
        if end > len(data):
            raise ValueError(f'{name}: truncated PNG chunk')
        payload = data[offset + 8:end - 4]
        crc, = struct.unpack_from('>I', data, end - 4)
        if zlib.crc32(kind + payload) != crc:
            raise ValueError(f'{name}: invalid PNG CRC')
        if kind == b'IHDR':
            width, height = struct.unpack_from('>II', payload)
        offset = end
        if kind == b'IEND':
            ended = True
            break
    if not ended or offset != len(data) or min(width, height) < 200:
        raise ValueError(f'{name}: incomplete or undersized image')
    digests.add(hashlib.sha256(data).hexdigest())
    print(f'{name}: {width}x{height}, {len(data)} bytes')
if len(digests) != 2:
    raise ValueError('Light and dark screenshots are identical')
PYTHON
