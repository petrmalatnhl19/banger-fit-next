#!/usr/bin/env bash
# Synthetic emulator only: retain screenshots of preview sections, never retain an APK.
set -euo pipefail

apk="$1"
output="$2"
package='cz.banger.fit.next.dev'
activity="$package/cz.banger.fit.next.MainActivity"
window='/sdcard/banger-preview-window.xml'

test -s "$apk"
mkdir -p "$output"
local_xml=$(mktemp)
cleanup() {
    adb shell cmd uimode night auto || true
    adb shell rm -f "$window" || true
    rm -f "$local_xml"
}
trap cleanup EXIT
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
capture_section() {
    local name="$1" labels="$2" marker="$3" placement="$4" ready=0 coords
    adb shell uiautomator dump "$window" >/dev/null
    adb shell cat "$window" > "$local_xml"
    coords=$(python3 - "$local_xml" "$labels" "$placement" <<'PYTHON'
import re
import sys
import xml.etree.ElementTree as ET

path, labels, placement = sys.argv[1:]
labels = set(labels.split('|'))
points = []
for node in ET.parse(path).iter('node'):
    if node.get('text') not in labels and node.get('content-desc') not in labels:
        continue
    bounds = re.fullmatch(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', node.get('bounds', ''))
    if bounds:
        x1, y1, x2, y2 = map(int, bounds.groups())
        if x2 > x1 and y2 > y1:
            points.append(((x1 + x2) // 2, (y1 + y2) // 2))
if not points:
    raise ValueError(f'No visible destination: {labels}')
x, y = sorted(points, key=lambda point: point[1], reverse=placement == 'bottom')[0]
print(x, y)
PYTHON
    )
    read -r x y <<< "$coords"
    adb shell input tap "$x" "$y"
    for attempt in 1 2 3 4 5; do
        if adb shell uiautomator dump "$window" >/dev/null 2>&1 &&
           adb shell cat "$window" | grep -Eq "$marker"; then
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
capture_section activities-dark 'Activities|Aktivity' 'Choose an activity type|Vyber typ aktivity' bottom
capture_section plan-dark 'Plan|Plán' 'No plan yet|Zatím bez plánu' bottom
capture_section coach-dark 'Coach|Trenér' 'Coach is not active|Trenér není aktivní' bottom
capture_section overview-dark 'Overview|Přehled' 'No activity history|Žádná historie aktivit' bottom
capture_section settings-dark 'Settings|Nastavení' 'System default|Podle systému' top
python3 - "$output" <<'PYTHON'
import hashlib
import pathlib
import struct
import sys
import zlib

root = pathlib.Path(sys.argv[1])
digests = set()
names = ('home-light', 'home-dark', 'activities-dark', 'plan-dark', 'coach-dark', 'overview-dark', 'settings-dark')
for screen in names:
    name = screen + '.png'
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
if len(digests) != len(names):
    raise ValueError('Duplicate preview screenshots')
PYTHON
