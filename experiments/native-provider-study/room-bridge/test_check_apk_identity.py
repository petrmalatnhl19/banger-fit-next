"""Regression tests for the synthetic APK identity guard."""
import hashlib
import json
from pathlib import Path
import tempfile
import unittest
import warnings
import zipfile

from check_apk_identity import MEMBER, verify


class ApkIdentityTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        root = Path(self.temp.name)
        self.apk = root / "test.apk"
        self.native = root / "libsqlcipher.so"
        self.report = root / "report.json"
        self.native.write_bytes(b"synthetic-native")

    def archive(self, entries):
        with zipfile.ZipFile(self.apk, "w") as archive:
            for name, data in entries:
                archive.writestr(name, data)

    def reject(self, entries):
        self.archive(entries)
        with self.assertRaises(ValueError):
            verify(self.apk, self.native, self.report)
        self.assertFalse(self.report.exists())

    def test_exact_identity(self):
        self.archive([(MEMBER, self.native.read_bytes()), ("classes.dex", b"fixture")])
        result = verify(self.apk, self.native, self.report)
        self.assertEqual(result, json.loads(self.report.read_text()))
        self.assertEqual(result["native_sha256"], hashlib.sha256(self.native.read_bytes()).hexdigest())
        self.assertEqual(result["apk_sha256"], hashlib.sha256(self.apk.read_bytes()).hexdigest())

    def test_wrong_digest(self):
        self.reject([(MEMBER, b"wrong")])

    def test_missing_provider(self):
        self.reject([("classes.dex", b"fixture")])

    def test_extra_abi(self):
        self.reject([(MEMBER, self.native.read_bytes()),
                     ("lib/arm64-v8a/libsqlcipher.so", b"other")])

    def test_competing_provider(self):
        self.reject([(MEMBER, self.native.read_bytes()),
                     ("lib/x86_64/libsqlcipher_alt.so", b"other")])

    def test_duplicate_member(self):
        with warnings.catch_warnings():
            warnings.simplefilter("ignore", UserWarning)
            self.reject([(MEMBER, self.native.read_bytes()), (MEMBER, b"duplicate")])

    def test_invalid_archive(self):
        self.apk.write_bytes(b"not a zip")
        with self.assertRaises(zipfile.BadZipFile):
            verify(self.apk, self.native, self.report)
        self.assertFalse(self.report.exists())

    def test_existing_evidence_not_overwritten(self):
        self.archive([(MEMBER, self.native.read_bytes())])
        self.report.write_text("existing")
        with self.assertRaises(FileExistsError):
            verify(self.apk, self.native, self.report)
        self.assertEqual(self.report.read_text(), "existing")


if __name__ == "__main__":
    unittest.main()
