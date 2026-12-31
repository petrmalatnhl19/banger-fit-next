import unittest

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
