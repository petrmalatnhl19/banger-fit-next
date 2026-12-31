import hashlib
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import zipfile

from build_notice_study import build, make_bundle, verify_study_bundle
from verify_notice_inventory import PREFIX, load_manifest

PAYLOAD = b"Synthetic fixture, not a license\n"


class BuildNoticeStudyTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.sources = self.root / "sources"
        self.sources.mkdir()
        self.source = self.sources / "example" / "LICENSE"
        self.source.parent.mkdir()
        self.source.write_bytes(PAYLOAD)
        self.inventory = self.root / "inventory.json"
        self.inventory.write_text(json.dumps({
            "schema": 1, "state": "partial-study-only", "archive_prefix": PREFIX,
            "entries": [{"path": "example/LICENSE", "origin": "synthetic",
                         "sha256": hashlib.sha256(PAYLOAD).hexdigest()}],
            "open_gates": ["legal-review"]
        }))
        self.output = self.root / "notice.zip"

    def test_exact_and_marked(self):
        build(self.sources, self.inventory, self.output)
        with zipfile.ZipFile(self.output) as z:
            self.assertEqual(z.read(PREFIX + "example/LICENSE"), PAYLOAD)
            self.assertIn(b"RELEASE_HOLD", z.read("STUDY_ONLY.txt"))
            self.assertNotIn("AndroidManifest.xml", z.namelist())

    def test_extra_member_rejected(self):
        build(self.sources, self.inventory, self.output)
        with zipfile.ZipFile(self.output, "a") as z:
            z.writestr("extra.txt", b"unreviewed")
        with self.assertRaisesRegex(ValueError, "unexpected study ZIP contents"):
            verify_study_bundle(self.output, load_manifest(self.inventory))

    def test_changed_marker_rejected(self):
        with patch("build_notice_study.MARKER", b"Synthetic changed marker"):
            self.output.write_bytes(make_bundle(self.sources, load_manifest(self.inventory)))
        with self.assertRaisesRegex(ValueError, "invalid study marker"):
            verify_study_bundle(self.output, load_manifest(self.inventory))

    def test_deterministic(self):
        expected = load_manifest(self.inventory)
        a = make_bundle(self.sources, expected)
        self.source.touch()
        self.assertEqual(a, make_bundle(self.sources, expected))

    def test_missing(self):
        self.source.unlink()
        with self.assertRaises(OSError):
            build(self.sources, self.inventory, self.output)
        self.assertFalse(self.output.exists())

    def test_tampered(self):
        self.source.write_bytes(PAYLOAD + b"x")
        with self.assertRaises(ValueError):
            build(self.sources, self.inventory, self.output)
        self.assertFalse(self.output.exists())

    def test_no_overwrite(self):
        self.output.write_bytes(b"existing")
        with self.assertRaises(FileExistsError):
            build(self.sources, self.inventory, self.output)
        self.assertEqual(self.output.read_bytes(), b"existing")

    def test_no_apk(self):
        with self.assertRaises(ValueError):
            build(self.sources, self.inventory, self.root / "study.apk")

    def test_symlink_source(self):
        original = self.root / "copy"
        original.write_bytes(PAYLOAD)
        self.source.unlink()
        self.source.symlink_to(original)
        with self.assertRaises(ValueError):
            build(self.sources, self.inventory, self.output)

    def test_directory_source(self):
        self.source.unlink()
        self.source.mkdir()
        with self.assertRaises(ValueError):
            build(self.sources, self.inventory, self.output)


if __name__ == "__main__":
    unittest.main()
