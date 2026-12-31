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
original_scale=""
rotated=false
cleanup() {
    if $rotated; then
        adb shell wm user-rotation free || true
    fi
    if [[ "$original_scale" == null ]]; then
        adb shell settings delete system font_scale
    elif [[ -n "$original_scale" ]]; then
        adb shell settings put system font_scale "$original_scale"
    fi
    adb shell cmd uimode night auto || true
    adb shell cmd locale set-app-locales "$package" --user 0 || true
    adb shell rm -f "$window" || true
    rm -f "$local_xml"
}
trap cleanup EXIT
adb install -r "$apk"

# Read a complete fresh hierarchy before matching. A quiet grep on an adb
# pipeline can close the pipe early and fail under pipefail for larger screens.
refresh_hierarchy() {
    rm -f "$local_xml"
    adb shell rm -f "$window" &&
        adb shell uiautomator dump "$window" >/dev/null 2>&1 &&
        adb shell cat "$window" > "$local_xml" &&
        test -s "$local_xml"
}

wait_for_marker() {
    local marker="$1" attempt
    for attempt in 1 2 3 4 5 6 7 8; do
        if refresh_hierarchy && grep -Eq "$marker" "$local_xml"; then
            return 0
        fi
        sleep 2
    done
    printf 'Preview marker not found after retries: %s\n' "$marker" >&2
    # The fresh synthetic emulator may show a system screen instead of the app.
    # Report only app-owned text, not the complete system hierarchy.
    python3 - "$local_xml" "$package" <<'PYTHON' || true
import pathlib
import sys
import xml.etree.ElementTree as ET

path, package = sys.argv[1:]
if not pathlib.Path(path).is_file():
    print("No hierarchy captured.")
else:
    try:
        for node in ET.parse(path).iter("node"):
            if node.get("package") == package and node.get("text"):
                print("App text:", node.get("text"))
    except ET.ParseError:
        print("Incomplete hierarchy captured.")
PYTHON
    return 1
}

capture() {
    local mode="$1" name="$2" marker="${3:-My day|Můj den}"
    adb shell cmd uimode night "$mode"
    adb shell am force-stop "$package"
    adb shell am start -W -n "$activity"
    wait_for_marker "$marker"
    adb exec-out screencap -p > "$output/$name.png"
}
reveal_wide_marker() {
    local marker="$1" attempt center start end
    read -r center start end < <(python3 - "$output/home-cs-wide.png" <<'PYTHON'
import struct
import sys
with open(sys.argv[1], 'rb') as image:
    width, height = struct.unpack('>II', image.read(24)[16:24])
print(width // 2, height * 2 // 3, height // 3)
PYTHON
    )
    for attempt in 1 2 3 4 5; do
        refresh_hierarchy
        if grep -Eq "$marker" "$local_xml"; then
            return 0
        fi
        adb shell input swipe "$center" "$start" "$center" "$end" 450
    done
}

capture_section() {
    local name="$1" labels="$2" marker="$3" placement="$4" coords
    refresh_hierarchy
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
    if [[ "$name" == *-wide ]]; then
        reveal_wide_marker "$marker"
    fi
    wait_for_marker "$marker"
    adb exec-out screencap -p > "$output/$name.png"
}
adb shell cmd locale set-app-locales "$package" --user 0 --locales en-US
capture no home-light 'My day'
capture yes home-dark 'My day'
capture_section activities-dark 'Activities|Aktivity' 'Choose a sample activity type|Vyber typ ukázkové aktivity' bottom
capture_section plan-dark 'Plan|Plán' 'Monday · Walking|Pondělí · Chůze' bottom
capture_section coach-dark 'Coach|Trenérka' 'What would you like to explore[?]|Co si chceš prohlédnout[?]' bottom
capture_section overview-dark 'Overview|Přehled' 'No activity history|Žádná historie aktivit' bottom
capture_section settings-dark 'Settings|Nastavení' 'System default|Podle systému' top
# API 35 synthetic emulator: switch this app only, verify Czech-specific markers, then reset in cleanup.
adb shell cmd locale set-app-locales "$package" --user 0 --locales cs-CZ
capture yes home-cs-dark 'Můj den'
capture_section empty-cs-dark 'Přehled' 'Žádná historie aktivit' bottom
capture_section activities-cs-dark 'Aktivity' 'Vyber typ ukázkové aktivity' bottom
capture_section walk-cs-dark 'Chůze' 'Přidat ukázkovou aktivitu' top
capture_section journal-cs-dark 'Přidat ukázkovou aktivitu' 'Ukázkový deník' bottom
capture_section plan-cs-dark 'Plán' 'Pondělí · Chůze' bottom
capture_section coach-cs-dark 'Trenérka' 'Co si chceš prohlédnout[?]' bottom
capture_section settings-cs-dark 'Nastavení' 'Podle systému' top
capture no home-cs-light 'Můj den'
capture_section activities-cs-light 'Aktivity' 'Vyber typ ukázkové aktivity' bottom
capture_section plan-cs-light 'Plán' 'Pondělí · Chůze' bottom
capture_section coach-cs-light 'Trenérka' 'Co si chceš prohlédnout[?]' bottom
capture_section settings-cs-light 'Nastavení' 'Podle systému' top
original_scale=$(adb shell settings get system font_scale | tr -d '\r')
test -n "$original_scale"
adb shell settings put system font_scale 1.5
test "$(adb shell settings get system font_scale | tr -d '\r')" = 1.5
capture no home-cs-large 'Můj den'
capture_section overview-cs-large 'Přehled' 'Žádná historie aktivit' bottom
capture_section settings-cs-large 'Nastavení' 'Podle systému' top
adb shell settings put system font_scale 2.0
test "$(adb shell settings get system font_scale | tr -d '\r')" = 2.0
capture no home-cs-double 'Můj den'
capture_section activities-cs-double 'Aktivity' 'Vyber typ ukázkové aktivity' bottom
capture_section plan-cs-double 'Plán' 'Pondělí · Chůze|Vyber den v ukázkovém týdnu' bottom
capture_section coach-cs-double 'Trenérka' 'Co si chceš prohlédnout[?]' bottom
capture_section overview-cs-double 'Přehled' 'Žádná historie aktivit' bottom
rotated=true
adb shell wm user-rotation lock 1
capture no home-cs-wide 'Můj den'
capture_section overview-cs-wide 'Přehled' 'Žádná historie aktivit' bottom
capture_section settings-cs-wide 'Nastavení' 'Podle systému' top
adb shell settings put system font_scale 1.0
test "$(adb shell settings get system font_scale | tr -d '\r')" = 1.0
capture no home-cs-standard-wide 'Můj den'
python3 - "$output" <<'PYTHON'
import hashlib
import pathlib
import struct
import sys
import zlib

root = pathlib.Path(sys.argv[1])
digests = set()
names = (
    'plan-cs-light', 'plan-cs-double',
    'coach-cs-light', 'coach-cs-double', 'home-cs-double', 'activities-cs-double', 'overview-cs-double', 'home-cs-standard-wide', 'home-cs-wide', 'overview-cs-wide', 'settings-cs-wide',
    'home-cs-large', 'overview-cs-large', 'settings-cs-large',
    'home-light', 'home-dark', 'activities-dark', 'plan-dark', 'coach-dark',
    'settings-cs-dark', 'home-cs-light', 'activities-cs-light', 'settings-cs-light',
    'empty-cs-dark', 'journal-cs-dark',
    'overview-dark', 'settings-dark', 'home-cs-dark', 'activities-cs-dark', 'walk-cs-dark', 'plan-cs-dark', 'coach-cs-dark',
)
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
    if screen.endswith('-wide') and width <= height:
        raise ValueError(f'{name}: expected landscape')
    if screen.endswith('-double') and height <= width:
        raise ValueError(f'{name}: expected portrait')
    digests.add(hashlib.sha256(data).hexdigest())
    print(f'{name}: {width}x{height}, {len(data)} bytes')
if len(digests) != len(names):
    raise ValueError('Duplicate preview screenshots')
PYTHON
