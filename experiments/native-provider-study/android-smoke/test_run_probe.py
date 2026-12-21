import hashlib
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from run_probe import run, PACKAGE
from test_verify_runtime_result import GOOD


class RunnerTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.apk = Path(self.temp.name) / "probe.apk"
        self.apk.write_bytes(b"synthetic fake APK for mock runner test")
        self.digest = hashlib.sha256(self.apk.read_bytes()).hexdigest()
        self.out = Path(self.temp.name) / "result.txt"
        self.results = ["1", "1", "x86_64", "16384", "false", "true", "", "Success", GOOD, "Success"]

    def invoke(self, *, serial="emulator-5554", digest=None):
        run("adb", serial, self.apk, digest or self.digest, self.out)

    def test_correct_calls_and_cleanup(self):
        with patch("run_probe.checked_adb", side_effect=self.results) as adb:
            self.invoke()
            self.assertEqual(adb.call_args_list[-1].args[2:], ("uninstall", PACKAGE))
            self.assertEqual(self.out.read_text(), GOOD + "\n")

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
        bad[8] = GOOD.replace("result=PASS", "result=FAIL")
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
        bad[9] = "Failure"
        with patch("run_probe.checked_adb", side_effect=bad), self.assertRaises(ValueError):
            self.invoke()


if __name__ == "__main__":
    unittest.main()
