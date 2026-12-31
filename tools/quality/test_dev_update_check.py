import unittest
from unittest.mock import patch
import subprocess

import dev_update_check as dev


class UpdateCheckTest(unittest.TestCase):
    badge = "package: name='cz.banger.fit.next.dev' versionCode='1'"
    signature = "Number of signers: 1\nV2 Signer: certificate SHA-256 digest: " + dev.CERT

    def test_baseline_and_newer(self):
        for version in ("1", "2"):
            dev.check(self.badge.replace("1", version), self.signature)

    def test_invalid_packages(self):
        for badge in ("", self.badge.replace(".dev", ".qa"), self.badge.replace("1", "0")):
            with self.subTest(badge=badge), self.assertRaises(ValueError):
                dev.check(badge, self.signature)

    def test_unknown_or_multiple_signers(self):
        for report in ("", self.signature.replace(dev.CERT, "0" * 64),
                       self.signature.replace("signers: 1", "signers: 2")):
            with self.subTest(report=report), self.assertRaises(ValueError):
                dev.check(self.badge, report)

    qa_badge = badge.replace(".dev", ".qa")
    qa_report = ("Verified using v2 scheme (APK Signature Scheme v2): true\n"
                 + signature.replace(dev.CERT, dev.QA_CERT))

    def test_qa_baseline_and_newer(self):
        for version in ("1", "2"):
            dev.check(self.qa_badge.replace("1", version), self.qa_report, baseline="qa")

    def test_qa_requires_explicit_matching_baseline(self):
        with self.assertRaises(ValueError):
            dev.check(self.qa_badge, self.qa_report)
        with self.assertRaises(ValueError):
            dev.check(self.qa_badge, self.qa_report, baseline="unknown")
        for badge in (self.badge, self.qa_badge.replace(".qa", ""),
                      self.qa_badge.replace("1", "0"), self.qa_badge + "\n" + self.qa_badge):
            with self.subTest(badge=badge), self.assertRaises(ValueError):
                dev.check(badge, self.qa_report, baseline="qa")

    def test_qa_rejects_missing_or_inconsistent_signature_evidence(self):
        for report in (self.qa_report.replace("true", "false"),
                       self.qa_report.split("\n", 1)[1],
                       self.qa_report.replace(dev.QA_CERT, dev.CERT),
                       self.qa_report.replace("signers: 1", "signers: 2"),
                       self.qa_report + "\nV3 Signer: certificate SHA-256 digest: " + dev.CERT):
            with self.subTest(report=report), self.assertRaises(ValueError):
                dev.check(self.qa_badge, report, baseline="qa")

    def test_cli_selects_qa_and_stops_on_verifier_error(self):
        argv = ["dev_update_check.py", "--baseline", "qa", __file__]
        with patch("sys.argv", argv), patch("subprocess.check_output") as run:
            run.side_effect = [self.qa_report, self.qa_badge]
            with patch("builtins.print") as output:
                dev.main()
            self.assertIn("QA 4.6", output.call_args.args[0])
            self.assertEqual(run.call_args_list[0].args[0][:2], ["apksigner", "verify"])
            run.reset_mock()
            run.side_effect = subprocess.CalledProcessError(1, ["apksigner"])
            with self.assertRaises(subprocess.CalledProcessError):
                dev.main()
            run.assert_called_once()
