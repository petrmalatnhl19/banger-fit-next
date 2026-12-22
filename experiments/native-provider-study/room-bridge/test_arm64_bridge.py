"""Exercise explicit ABI selection without claiming an Android runtime result."""
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import zipfile

import check_apk_identity as identity
import check_bridge_alignment as alignment
import prepare_room_bridge as prepare
import stage_test_repository as repository


class Arm64BridgeTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.root = Path(temporary.name)
        self.native = self.root / "native"
        self.native.write_bytes(b"synthetic-arm64")
        self.apk = self.root / "test.apk"
        self.evidence = self.root / "evidence.json"

    def archive(self, members):
        with zipfile.ZipFile(self.apk, "w") as archive:
            for name in members:
                archive.writestr(name, self.native.read_bytes())

    def test_explicit_arm64_identity(self):
        self.archive(["lib/arm64-v8a/libsqlcipher.so"])
        result = identity.verify(self.apk, self.native, self.evidence, abi="arm64-v8a")
        self.assertEqual(result["member"], "lib/arm64-v8a/libsqlcipher.so")
        self.assertEqual(result, json.loads(self.evidence.read_text()))

    def test_arm64_not_accepted_by_default_x86_guard(self):
        self.archive(["lib/arm64-v8a/libsqlcipher.so"])
        with self.assertRaises(ValueError):
            identity.verify(self.apk, self.native, self.evidence)
        self.assertFalse(self.evidence.exists())

    def test_arm64_rejects_mixed_provider_inventory(self):
        self.archive(["lib/arm64-v8a/libsqlcipher.so", "lib/x86_64/libsqlcipher.so"])
        with self.assertRaises(ValueError):
            identity.verify(self.apk, self.native, self.evidence, abi="arm64-v8a")

    def test_arm64_rejects_mismatched_bytes(self):
        self.archive(["lib/arm64-v8a/libsqlcipher.so"])
        self.native.write_bytes(b"wrong")
        with self.assertRaises(ValueError):
            identity.verify(self.apk, self.native, self.evidence, abi="arm64-v8a")

    def test_alignment_requires_exact_selected_abi(self):
        for found in ({"x86_64"}, {"arm64-v8a", "x86_64"}, set()):
            with patch.object(alignment, "check_apk", return_value=found):
                with self.assertRaises(ValueError):
                    alignment.verify_alignment("zipalign", [self.apk], abi="arm64-v8a")
        with patch.object(alignment, "check_apk", return_value={"arm64-v8a"}) as check:
            alignment.verify_alignment("zipalign", [self.apk], abi="arm64-v8a")
            check.assert_called_once_with(self.apk, "zipalign")

    def test_unsupported_abi_rejected_before_io(self):
        invalid = self.root / "missing"
        for abi in ("arm64", "armeabi-v7a", "../arm64-v8a"):
            with self.assertRaises(ValueError):
                identity.verify(invalid, invalid, self.evidence, abi=abi)
            with self.assertRaises(ValueError):
                alignment.verify_alignment("zipalign", [invalid], abi=abi)
            with self.assertRaises(ValueError):
                repository.build_repository(invalid, invalid, invalid, invalid, abi=abi)
            with self.assertRaises(ValueError):
                prepare.prepare(invalid, invalid, invalid, invalid, invalid, abi=abi)

    def test_repository_passes_only_selected_abi_to_reviewed_staging(self):
        source = self.root / "vendor.module"
        source.write_bytes(b"metadata")
        out = self.root / "repo"
        def mock_stage(vendor, directory, builds):
            self.assertEqual(builds, {"arm64-v8a": self.native})
            directory.mkdir()
            (directory / repository.AAR_NAME).write_bytes(b"test-aar")
        with patch.object(repository, "MODULE_SHA", repository.digest(source.read_bytes())), \
                patch.object(repository, "stage", side_effect=mock_stage), \
                patch.object(repository, "replacement_module", return_value=b"generated-metadata"):
            repository.build_repository(self.apk, source, self.native, out, abi="arm64-v8a")
        evidence = json.loads((out / "repository-evidence.json").read_text())
        self.assertEqual(evidence["scope"], "synthetic-test-only")
        self.assertEqual(evidence["abi"], "arm64-v8a")
        self.assertEqual(evidence["pins"][repository.STEM + ".aar"], repository.digest(b"test-aar"))

    def test_prepare_passes_arm64_to_repository_and_stops_before_mutation_on_failure(self):
        with patch.object(prepare, "check_baseline"), \
                patch.object(prepare, "build_repository", side_effect=ValueError("blocked")) as build:
            with self.assertRaisesRegex(ValueError, "blocked"):
                prepare.prepare(self.root, self.apk, self.apk, self.native,
                                self.evidence, abi="arm64-v8a")
            build.assert_called_once_with(self.apk, self.apk, self.native,
                                          self.root / prepare.LOCAL_DIR, abi="arm64-v8a")
        self.assertFalse(self.evidence.exists())
