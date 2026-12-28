import hashlib
import json
from pathlib import Path
import tempfile
import unittest

from collect_native_notices import INVENTORY, SOURCES, collect


class NativeNoticeTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.output = self.root / "study.zip"
        self.inventory = self.root / "inventory.json"
        data = json.loads(INVENTORY.read_text())
        for item in data["entries"]:
            path = self.root / SOURCES[item["path"]]
            path.parent.mkdir(exist_ok=True)
            payload = ("Synthetic " + item["path"]).encode()
            path.write_bytes(payload)
            item["sha256"] = hashlib.sha256(payload).hexdigest()
        self.inventory.write_text(json.dumps(data))

    def test_exact_inputs(self):
        digest = collect(self.root, self.output, self.inventory)
        self.assertEqual(digest, hashlib.sha256(self.output.read_bytes()).hexdigest())

    def test_modified_input(self):
        (self.root / "core/LICENSE.md").write_bytes(b"modified")
        with self.assertRaises(ValueError):
            collect(self.root, self.output, self.inventory)
        self.assertFalse(self.output.exists())

    def test_missing_input(self):
        (self.root / "android-ndk-r30/NOTICE").unlink()
        with self.assertRaises(FileNotFoundError):
            collect(self.root, self.output, self.inventory)
        self.assertFalse(self.output.exists())

    def test_symlink_input(self):
        path = self.root / "android/LICENSE"
        path.rename(self.root / "other")
        path.symlink_to(self.root / "other")
        with self.assertRaises(ValueError):
            collect(self.root, self.output, self.inventory)
        self.assertFalse(self.output.exists())
