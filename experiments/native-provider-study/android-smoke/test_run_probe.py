import hashlib
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from run_probe import run, checked_adb, PACKAGE
from subprocess import CompletedProcess
from test_verify_runtime_result import GOOD


class RunnerTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.apk = Path(self.temp.name) / "probe.apk"
        self.apk.write_bytes(b"synthetic fake APK for mock runner test")
        self.digest = hashlib.sha256(self.apk.read_bytes()).hexdigest()
        self.out = Path(self.temp.name) / "result.txt"
        self.results = ["1", "1", "x86_64", "16384", "false", "true", "", "Success", f"package:{PACKAGE}", GOOD, "Success"]

    def invoke(self, *, serial="emulator-5554", digest=None):
        run("adb", serial, self.apk, digest or self.digest, self.out)

    def test_correct_calls_and_cleanup(self):
        with patch("run_probe.checked_adb", side_effect=self.results) as adb:
            self.invoke()
            self.assertEqual(adb.call_args_list[-1].args[2:], ("uninstall", PACKAGE))
            self.assertEqual(self.out.read_text(), GOOD + "\n")

    def test_streamed_install_success(self):
        results = self.results.copy()
        results[7] = "Performing Streamed Install\nSuccess"
        with patch("run_probe.checked_adb", side_effect=results):
            self.invoke()
        self.assertEqual(self.out.read_text(), GOOD + "\n")

    def test_ambiguous_install_output_fails(self):
        for message in ("Performing Streamed Install\nFailure", "Not Success", "Success\nFailure"):
            with self.subTest(message=message):
                results = self.results.copy()
                results[7] = message
                with patch("run_probe.checked_adb", side_effect=results) as adb, self.assertRaises(ValueError):
                    self.invoke()
                self.assertEqual(adb.call_count, 8)

    def test_package_manager_confirmation_required(self):
        results = self.results.copy()
        results[8] = f"package:{PACKAGE}.different"
        with patch("run_probe.checked_adb", side_effect=results[:9]) as adb, self.assertRaisesRegex(ValueError, "Package manager"):
            self.invoke()
        self.assertEqual(adb.call_count, 9)

    def test_nonzero_adb_exit_reports_output(self):
        failed = CompletedProcess([], 1, stdout="Failure", stderr="synthetic install error")
        with patch("run_probe.subprocess.run", return_value=failed), self.assertRaisesRegex(ValueError, "synthetic install error"):
            checked_adb("adb", "emulator-5554", "install", "probe.apk")

    def test_refuse_physical_device(self):
        with patch("run_probe.checked_adb") as adb, self.assertRaises(ValueError):
            self.invoke(serial="physical123")
        adb.assert_not_called()

    def test_digest_mismatch(self):
        with patch("run_probe.checked_adb") as adb, self.assertRaises(ValueError):
            self.invoke(digest="0" * 64)
        adb.assert_not_called()

    def test_block_each_failed_runtime_preflight(self):
        for index in range(6):
            with self.subTest(index=index):
                bad = self.results.copy()
                bad[index] = "unexpected"
                with patch("run_probe.checked_adb", side_effect=bad) as adb, self.assertRaises(ValueError):
                    self.invoke()
                self.assertEqual(adb.call_count, index + 1)

    def test_existing_package(self):
        with patch("run_probe.checked_adb", side_effect=self.results[:6] + [f"package:{PACKAGE}"]) as adb, self.assertRaises(ValueError):
            self.invoke()
        self.assertEqual(adb.call_count, 7)

    def test_probe_failure_still_uninstalls(self):
        bad = self.results.copy()
        bad[9] = GOOD.replace("result=PASS", "result=FAIL")
        with patch("run_probe.checked_adb", side_effect=bad) as adb, self.assertRaises(ValueError):
            self.invoke()
        self.assertEqual(adb.call_args_list[-1].args[2:], ("uninstall", PACKAGE))

    def test_failed_install_no_uninstall(self):
        bad = self.results.copy()
        bad[7] = "Failure"
        with patch("run_probe.checked_adb", side_effect=bad) as adb, self.assertRaises(ValueError):
            self.invoke()
        self.assertEqual(adb.call_count, 8)

    def test_cleanup_failure_blocks_pass(self):
        bad = self.results.copy()
        bad[10] = "Failure"
        with patch("run_probe.checked_adb", side_effect=bad), self.assertRaises(ValueError):
            self.invoke()


if __name__ == "__main__":
    unittest.main()
