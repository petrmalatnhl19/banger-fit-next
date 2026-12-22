import hashlib
import json
from pathlib import Path
import stat
import tempfile
import unittest
import warnings
import zipfile

from verify_notice_inventory import PREFIX, load_manifest, verify_archive

PAYLOAD = b"Synthetic notice fixture\n"
DIGEST = hashlib.sha256(PAYLOAD).hexdigest()


class NoticeInventoryTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.manifest = self.root / "inventory.json"
        self.archive = self.root / "test.zip"
        self.name = PREFIX + "sample/LICENSE"
        self.data = {"schema": 1, "state": "partial-study-only",
                     "archive_prefix": PREFIX,
                     "entries": [{"path": "sample/LICENSE", "origin": "fixture",
                                  "sha256": DIGEST}],
                     "open_gates": ["legal-review"]}

    def expected(self):
        self.manifest.write_text(json.dumps(self.data), encoding="utf-8")
        return load_manifest(self.manifest)

    def archive_with(self, entries):
        with warnings.catch_warnings():
            warnings.simplefilter("ignore", UserWarning)
            with zipfile.ZipFile(self.archive, "w") as archive:
                for name, payload in entries:
                    archive.writestr(name, payload)

    def check_rejected(self, entries):
        self.archive_with(entries)
        with self.assertRaises(ValueError):
            verify_archive(self.archive, self.expected())

    def test_exact(self):
        self.archive_with([("classes.dex", b"fixture"), (self.name, PAYLOAD)])
        verify_archive(self.archive, self.expected())

    def test_missing(self):
        self.check_rejected([("classes.dex", b"fixture")])

    def test_modified(self):
        self.check_rejected([(self.name, PAYLOAD + b"x")])

    def test_duplicate(self):
        self.check_rejected([(self.name, PAYLOAD), (self.name, PAYLOAD)])

    def test_case_collision(self):
        self.check_rejected([(self.name, PAYLOAD), (self.name.lower(), PAYLOAD)])

    def test_unreviewed(self):
        self.check_rejected([(self.name, PAYLOAD), (PREFIX + "extra", PAYLOAD)])

    def test_symlink(self):
        info = zipfile.ZipInfo(self.name)
        info.create_system = 3
        info.external_attr = (stat.S_IFLNK | 0o777) << 16
        self.check_rejected([(info, PAYLOAD)])

    def test_traversal_manifest(self):
        self.data["entries"][0]["path"] = "../LICENSE"
        with self.assertRaises(ValueError):
            self.expected()

    def test_missing_open_gates(self):
        self.data["open_gates"] = []
        with self.assertRaises(ValueError):
            self.expected()

    def test_duplicate_manifest_key(self):
        self.manifest.write_text('{"schema":1,"schema":1}', encoding="utf-8")
        with self.assertRaises(ValueError):
            load_manifest(self.manifest)

    def test_release_state_rejected(self):
        self.data["state"] = "release-approved"
        with self.assertRaises(ValueError):
            self.expected()

    def test_oversized(self):
        self.check_rejected([(self.name, b"x" * (4 * 1024 * 1024 + 1))])


if __name__ == "__main__":
    unittest.main()
