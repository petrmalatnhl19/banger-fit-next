import unittest
from verify_runtime_result import verify

GOOD = """INSTRUMENTATION_RESULT: result=PASS
INSTRUMENTATION_RESULT: page_size=16384
INSTRUMENTATION_RESULT: provider=openssl
INSTRUMENTATION_RESULT: provider_version=OpenSSL 3.5.10 1 Dec 2026
INSTRUMENTATION_RESULT: cipher_version=4.22.0 community
INSTRUMENTATION_CODE: -1
"""


class ResultTests(unittest.TestCase):
    def test_pass(self):
        self.assertEqual(verify(GOOD)["provider"], "openssl")

    def test_incomplete(self):
        for line in GOOD.splitlines():
            with self.subTest(line=line), self.assertRaises(ValueError):
                verify(GOOD.replace(line + "\n", ""))

    def test_4kb(self):
        with self.assertRaises(ValueError):
            verify(GOOD.replace("16384", "4096"))

    def test_old_provider(self):
        with self.assertRaises(ValueError):
            verify(GOOD.replace("provider=openssl", "provider=libtomcrypt"))

    def test_wrong_version(self):
        for old, new in (("3.5.10", "3.5.1"), ("4.22.0", "4.22.1")):
            with self.subTest(old=old), self.assertRaises(ValueError):
                verify(GOOD.replace(old, new))

    def test_failed_probe(self):
        with self.assertRaises(ValueError):
            verify(GOOD.replace("result=PASS", "result=FAIL"))

    def test_bad_final_code(self):
        with self.assertRaises(ValueError):
            verify(GOOD.replace("CODE: -1", "CODE: 0"))

    def test_duplicate(self):
        for line in GOOD.splitlines():
            with self.subTest(line=line), self.assertRaises(ValueError):
                verify(GOOD + line + "\n")

    def test_failure_markers(self):
        for line in ("INSTRUMENTATION_FAILED: crash", "INSTRUMENTATION_ABORTED: process died",
                     "INSTRUMENTATION_RESULT: error_class=AssertionError", "INSTRUMENTATION_RESULT: stage=preservation"):
            with self.subTest(line=line), self.assertRaises(ValueError):
                verify(GOOD + line + "\n")

    def test_no_fake_pass(self):
        with self.assertRaises(ValueError):
            verify("PASS\nINSTRUMENTATION_CODE: -1\n")


if __name__ == "__main__":
    unittest.main()
