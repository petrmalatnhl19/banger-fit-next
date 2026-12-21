import hashlib
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import warnings
import zipfile

import stage_provider as stage


class StageTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.vendor = self.root / "vendor.aar"
        with zipfile.ZipFile(self.vendor, "w") as z:
            z.writestr("classes.jar", b"wrapper")
            z.writestr("AndroidManifest.xml", b"manifest")
            z.writestr("jni/x86_64/libsqlcipher.so", b"old-x86")
            z.writestr("jni/arm64-v8a/libsqlcipher.so", b"old-arm")
        self.native = {"x86_64": b"new-x86", "arm64-v8a": b"new-arm"}

    def test_exact_members_and_deterministic_bytes(self):
        first, second = self.root / "first.aar", self.root / "second.aar"
        stage.write_archive(self.vendor, first, self.native)
        stage.write_archive(self.vendor, second, self.native)
        self.assertEqual(first.read_bytes(), second.read_bytes())
        with zipfile.ZipFile(first) as z:
            self.assertEqual(z.read("classes.jar"), b"wrapper")
            self.assertEqual(z.read("jni/arm64-v8a/libsqlcipher.so"), b"new-arm")

    def test_single_abi_has_no_vendor_arm64(self):
        out = self.root / "single.aar"
        stage.write_archive(self.vendor, out, {"x86_64": b"new"})
        with zipfile.ZipFile(out) as z:
            self.assertNotIn("jni/arm64-v8a/libsqlcipher.so", z.namelist())

    def test_wrong_vendor_rejected_before_output(self):
        out = self.root / "out"
        with self.assertRaisesRegex(ValueError, "Vendor AAR identity"):
            stage.stage(self.vendor, out, {"x86_64": self.root})
        self.assertFalse(out.exists())

    def test_unsupported_abi(self):
        for native in ({}, {"x86": b"bad"}):
            with self.assertRaisesRegex(ValueError, "ABI selection"):
                stage.write_archive(self.vendor, self.root / "out.aar", native)

    def test_duplicate_member_rejected(self):
        with warnings.catch_warnings():
            warnings.simplefilter("ignore", UserWarning)
            with zipfile.ZipFile(self.vendor, "a") as z:
                z.writestr("classes.jar", b"duplicate")
        with self.assertRaisesRegex(ValueError, "duplicate"):
            stage.write_archive(self.vendor, self.root / "out.aar", self.native)

    def test_altered_native_or_wrapper_rejected(self):
        out = self.root / "tamper.aar"
        for name in ("classes.jar", "jni/x86_64/libsqlcipher.so"):
            with zipfile.ZipFile(out, "w") as z:
                for path, data in {"classes.jar": b"wrapper", "AndroidManifest.xml": b"manifest",
                                   "jni/x86_64/libsqlcipher.so": b"new-x86"}.items():
                    z.writestr(path, b"tampered" if path == name else data)
            with self.assertRaisesRegex(ValueError, "member mismatch"):
                stage.validate_archive(self.vendor, out, {"x86_64": b"new-x86"})

    def test_existing_directory_never_overwritten(self):
        vendor_hash = hashlib.sha256(self.vendor.read_bytes()).hexdigest()
        with patch.object(stage, "VENDOR_SHA", vendor_hash), patch.object(stage, "verified_native", return_value=b"new"):
            with self.assertRaises(FileExistsError):
                stage.stage(self.vendor, self.root, {"x86_64": self.root})
        self.assertFalse((self.root / stage.AAR_NAME).exists())


if __name__ == "__main__":
    unittest.main()
