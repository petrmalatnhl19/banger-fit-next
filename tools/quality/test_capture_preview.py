"""Exercise the synthetic emulator capture script without an Android SDK."""

import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name("capture_preview.sh")
FAKE_ADB = r'''
#!/usr/bin/env python3
import os
import pathlib
import struct
import sys
import zlib

root = pathlib.Path(os.environ["MOCK_ROOT"])
state = root / "state"
mode = root / "mode"
window = root / "window.xml"
locale = root / "locale"
args = sys.argv[1:]
cz = locale.read_text() == "cs-CZ" if locale.exists() else os.environ.get("MOCK_CZECH") == "1"
pages = [
    ("Home", "Domů", "My day", "Můj den"),
    ("Activities", "Aktivity", "Choose a sample activity type", "Vyber typ ukázkové aktivity"),
    ("Plan", "Plán", "Monday · Walking", "Pondělí · Chůze"),
    ("Coach", "Trenérka", "What would you like to explore?", "Co si chceš prohlédnout?"),
    ("Overview", "Přehled", "No activity history", "Žádná historie aktivit"),
    ("Settings", "Nastavení", "System default", "Podle systému"),
    ("Walking", "Chůze", "Add sample activity", "Přidat ukázkovou aktivitu"),
    ("Add sample activity", "Přidat ukázkovou aktivitu", "Sample journal", "Ukázkový deník"),
]
scale = root / "scale"
rotation = root / "rotation"
if args[:3] == ["shell", "wm", "user-rotation"]:
    rotation.write_text(args[3])
elif args[:3] == ["shell", "settings", "get"]:
    print(scale.read_text() if scale.exists() else "1.0")
elif args[:3] == ["shell", "settings", "put"]:
    scale.write_text(args[-1])
elif args[:1] == ["install"]:
    pass
elif args[:4] == ["shell", "cmd", "locale", "set-app-locales"]:
    if args[-1] != "cs-CZ" or os.environ.get("MOCK_LOCALE_UNSUPPORTED") != "1":
        locale.write_text(args[-1] if "--locales" in args else "")
elif args[:4] == ["shell", "cmd", "uimode", "night"]:
    mode.write_text(args[-1])
elif args[:3] == ["shell", "am", "start"]:
    state.write_text("0")
elif args[:3] == ["shell", "am", "force-stop"]:
    pass
elif args[:3] == ["shell", "rm", "-f"]:
    window.unlink(missing_ok=True)
elif args[:3] == ["shell", "uiautomator", "dump"]:
    assert not window.exists(), "stale hierarchy not removed"
    idx = int(state.read_text())
    marker = pages[idx][3 if cz else 2]
    if rotation.exists() and rotation.read_text() == "lock" and idx in (4, 5):
        if not (root / f"swipe-{idx}").exists():
            marker = "Below fold"
    if os.environ.get("MOCK_MISSING") == "1":
        marker = "Unexpected screen"
    nodes = [f'<node package="cz.banger.fit.next.dev" text="{marker}" bounds="[0,0][100,40]"/>']
    for i, page in enumerate(pages):
        if (i == 6 and idx != 1) or (i == 7 and idx != 6):
            continue
        y = 10 if i == 5 else 500
        nodes.append(f'<node text="{page[1 if cz else 0]}" bounds="[{i*40},{y}][{i*40+40},{y+40}]"/>')
    # Marker early in a hierarchy larger than a pipe buffer.
    nodes.append('<node text="' + "x" * 150000 + '"/>')
    window.write_text("<hierarchy>" + "".join(nodes) + "</hierarchy>")
elif args[:2] == ["shell", "cat"]:
    sys.stdout.buffer.write(window.read_bytes())
elif args[:3] == ["shell", "input", "swipe"]:
    assert int(args[4]) > int(args[6])
    (root / ("swipe-" + state.read_text())).touch()
elif args[:3] == ["shell", "input", "tap"]:
    state.write_text(str(int(args[3]) // 40))
elif args == ["exec-out", "screencap", "-p"]:
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))
    value = int(state.read_text()) + (20 if mode.read_text() == "yes" else 0)
    if locale.exists() and cz:
        value += 40
    if scale.exists() and scale.read_text() == "1.5":
        value += 80
    if scale.exists() and scale.read_text() == "2.0":
        value += 120
    wide = rotation.exists() and rotation.read_text() == "lock"
    width, height = (400, 200) if wide else (200, 400)
    if wide:
        value += 40
    header = struct.pack(">IIBBBBB", width, height, 8, 0, 0, 0, 0)
    data = zlib.compress((b"\x00" + bytes([value]) * width) * height)
    sys.stdout.buffer.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", data) + chunk(b"IEND", b""))
else:
    raise ValueError(args)
'''.lstrip()


class CapturePreviewTest(unittest.TestCase):
    def run_capture(self, czech=False, missing=False, locale_unsupported=False):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            adb = root / "adb"
            adb.write_text(FAKE_ADB)
            adb.chmod(0o755)
            sleep = root / "sleep"
            sleep.write_text("#!/bin/sh\nexit 0\n")
            sleep.chmod(0o755)
            apk = root / "test.apk"
            apk.write_bytes(b"fixture")
            output = root / "images"
            env = dict(os.environ, PATH=f"{root}:{os.environ['PATH']}", MOCK_ROOT=tmp,
                       MOCK_CZECH=str(int(czech)), MOCK_MISSING=str(int(missing)),
                       MOCK_LOCALE_UNSUPPORTED=str(int(locale_unsupported)))
            result = subprocess.run(
                ["bash", str(SCRIPT), str(apk), str(output)],
                env=env, capture_output=True, text=True, timeout=60, check=False,
            )
            if result.returncode == 0:
                self.assertEqual((root / "rotation").read_text(), "free")
                self.assertEqual((root / "scale").read_text(), "1.0")
            return result, sorted(p.name for p in output.glob("*.png"))

    def test_large_english_hierarchy(self):
        result, names = self.run_capture()
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(len(names), 32)
        self.assertIn('home-cs-standard-wide.png', names)
        self.assertIn('overview-cs-large.png', names)
        self.assertIn('home-cs-dark.png', names)
        self.assertIn('activities-cs-dark.png', names)
        self.assertIn('activities-cs-light.png', names)
        self.assertIn('activities-cs-double.png', names)
        self.assertIn('plan-cs-dark.png', names)
        self.assertIn('plan-cs-light.png', names)
        self.assertIn('plan-cs-double.png', names)
        self.assertIn('coach-cs-dark.png', names)
        self.assertIn('coach-cs-light.png', names)
        self.assertIn('coach-cs-double.png', names)
        self.assertIn('walk-cs-dark.png', names)
        self.assertIn('settings-cs-dark.png', names)
        self.assertIn('settings-cs-light.png', names)
        self.assertIn('home-cs-light.png', names)
        self.assertIn('empty-cs-dark.png', names)
        self.assertIn('journal-cs-dark.png', names)

    def test_czech_navigation(self):
        result, names = self.run_capture(czech=True)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(len(names), 32)
        self.assertIn('home-cs-standard-wide.png', names)
        self.assertIn('overview-cs-large.png', names)
        self.assertIn('home-cs-dark.png', names)
        self.assertIn('activities-cs-dark.png', names)
        self.assertIn('activities-cs-light.png', names)
        self.assertIn('activities-cs-double.png', names)
        self.assertIn('plan-cs-dark.png', names)
        self.assertIn('plan-cs-light.png', names)
        self.assertIn('plan-cs-double.png', names)
        self.assertIn('coach-cs-dark.png', names)
        self.assertIn('coach-cs-light.png', names)
        self.assertIn('coach-cs-double.png', names)
        self.assertIn('walk-cs-dark.png', names)
        self.assertIn('settings-cs-dark.png', names)
        self.assertIn('settings-cs-light.png', names)
        self.assertIn('home-cs-light.png', names)
        self.assertIn('empty-cs-dark.png', names)
        self.assertIn('journal-cs-dark.png', names)

    def test_unavailable_czech_locale_rejected(self):
        result, names = self.run_capture(locale_unsupported=True)
        self.assertNotEqual(result.returncode, 0)
        self.assertEqual(len(names), 7)
        self.assertIn("Preview marker not found", result.stderr)

    def test_wrong_screen_rejected(self):
        result, names = self.run_capture(missing=True)
        self.assertNotEqual(result.returncode, 0)
        self.assertEqual(names, [])
        self.assertIn("Preview marker not found", result.stderr)


if __name__ == "__main__":
    unittest.main()
