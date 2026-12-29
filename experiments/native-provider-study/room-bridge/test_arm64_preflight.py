import unittest
from unittest.mock import patch
import arm64_preflight as check


class PreflightTests(unittest.TestCase):
    def setUp(self):
        apk = "/data/app/~~synthetic/fixture==/base.apk"
        self.path = ("pm", "path", check.PACKAGE)
        self.sha = ("sha256sum", apk)
        self.data = {self.path: "package:" + apk, self.sha: check.DIGEST + "  " + apk,
                     ("getprop", "ro.product.cpu.abi"): "arm64-v8a",
                     ("getconf", "PAGE_SIZE"): "16384", ("getprop", "ro.build.version.sdk"): "35",
                     ("getprop", "ro.kernel.qemu"): "", ("getprop", "ro.boot.qemu"): "0"}

    def test_preflight_is_not_attestation(self):
        result = check.inspect(lambda *args: self.data[args])
        self.assertEqual(result["physical_device"], "UNVERIFIED")
        self.assertEqual(result["instrumentation"], "NOT_RUN")
        self.assertNotIn("synthetic", str(result))

    def test_mismatch(self):
        for key, value in [(self.path, ""), (self.path, self.data[self.path] + "\npackage:/split.apk"),
                           (self.sha, self.data[self.sha].replace(check.DIGEST, "0" * 64)),
                           (("getprop", "ro.product.cpu.abi"), "x86_64"),
                           (("getconf", "PAGE_SIZE"), "4096"), (("getprop", "ro.boot.qemu"), "1"),
                           (("getprop", "ro.kernel.qemu"), "unknown"),
                           (("getprop", "ro.build.version.sdk"), "")]:
            with self.subTest(key=key), self.assertRaises(ValueError):
                check.inspect(lambda *args: value if args == key else self.data[args])

    def test_package_replaced(self):
        def read(*args):
            value = self.data[args]
            self.data[self.path] = ""
            return value
        with self.assertRaisesRegex(ValueError, "changed"):
            check.inspect(read)

    def test_single_transport(self):
        with patch("sys.argv", ["probe", "--transport", "7"]), patch("builtins.print"), \
                patch.object(check.subprocess, "run") as run:
            def execute(cmd, **kwargs):
                self.assertEqual(cmd[:4], ["adb", "-t", "7", "shell"])
                self.assertTrue(kwargs["check"])
                return check.subprocess.CompletedProcess(cmd, 0, self.data[tuple(cmd[4:])])
            run.side_effect = execute
            check.main()
            self.assertEqual(run.call_count, 8)
