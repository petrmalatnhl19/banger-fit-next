"""Mocked checks for the read-only ARM64 target preflight."""
import json
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import check_arm64_target as target


class Arm64TargetTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.evidence = Path(temporary.name) / "preflight.json"
        self.serial = "synthetic-device"
        self.values = {command: expected for _, command, expected in target.CHECKS}

    def response(self, adb, serial, command):
        self.assertEqual(adb, "adb")
        self.assertEqual(serial, self.serial)
        return self.values[command]

    def test_exact_target_and_no_runtime_claim(self):
        with patch.object(target, "read_adb", side_effect=self.response):
            report = target.verify("adb", self.serial, self.evidence)
        self.assertEqual(report["runtime_tests"], "NOT_RUN")
        self.assertEqual(report["page_size"], "16384")
        self.assertNotIn(self.serial, self.evidence.read_text())
        self.assertEqual(report, json.loads(self.evidence.read_text()))

    def test_each_gate_fails_closed(self):
        for label, command, expected in target.CHECKS:
            for wrong in ("", "unexpected"):
                with self.subTest(label=label, wrong=wrong):
                    self.values[command] = wrong
                    with patch.object(target, "read_adb", side_effect=self.response):
                        with self.assertRaisesRegex(ValueError, label):
                            target.verify("adb", self.serial, self.evidence)
                    self.assertFalse(self.evidence.exists())
                    self.values[command] = expected

    def test_4kb_and_x86_are_rejected(self):
        for command, wrong in ((("shell", "getconf", "PAGE_SIZE"), "4096"),
                               (("shell", "uname", "-m"), "x86_64")):
            original = self.values[command]
            self.values[command] = wrong
            with patch.object(target, "read_adb", side_effect=self.response):
                with self.assertRaises(ValueError):
                    target.verify("adb", self.serial, self.evidence)
            self.values[command] = original

    def test_existing_evidence_never_overwritten(self):
        self.evidence.write_text("existing")
        with patch.object(target, "read_adb") as read:
            with self.assertRaises(FileExistsError):
                target.verify("adb", self.serial, self.evidence)
            read.assert_not_called()
        self.assertEqual(self.evidence.read_text(), "existing")

    def test_missing_or_invalid_explicit_serial(self):
        for serial in ("", "-d", "two devices", "a;root"):
            with patch.object(target, "read_adb") as read:
                with self.assertRaises(ValueError):
                    target.verify("adb", serial, self.evidence)
                read.assert_not_called()

    def test_adb_reads_are_explicit_and_never_mutate(self):
        result = subprocess.CompletedProcess([], 0, stdout="16384\r\n", stderr="")
        with patch.object(target.subprocess, "run", return_value=result) as run:
            self.assertEqual(target.read_adb("adb", self.serial, ("shell", "getconf", "PAGE_SIZE")), "16384")
            run.assert_called_once_with(["adb", "-s", self.serial, "shell", "getconf", "PAGE_SIZE"],
                                        capture_output=True, text=True, timeout=15, check=False)

    def test_failed_adb_read_does_not_expose_device_output(self):
        result = subprocess.CompletedProcess([], 1, stdout="private", stderr=self.serial)
        with patch.object(target.subprocess, "run", return_value=result):
            with self.assertRaisesRegex(ValueError, "^ADB read failed \\(exit 1\\)$"):
                target.read_adb("adb", self.serial, ("shell", "uname", "-m"))
