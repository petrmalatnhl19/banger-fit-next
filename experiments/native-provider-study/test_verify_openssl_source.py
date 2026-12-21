"""Offline regression tests using the reviewed source archive and detached signature."""
import os
from pathlib import Path
import tempfile
import unittest

from verify_openssl_source import verify, check_status, PRIMARY_FINGERPRINT, SIGNING_FINGERPRINT


class SourceGuardTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        base = Path(os.environ["BANGER_OPENSSL_FIXTURES"])
        cls.files = [base / name for name in (
            "openssl-3.5.10.tar.gz", "openssl-3.5.10.tar.gz.asc", "pubkeys.asc"
        )]

    def test_real_upstream_signature(self):
        verify(*self.files)

    def test_each_modified_input_is_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            for index, original in enumerate(self.files):
                with self.subTest(input=original.name):
                    modified = Path(tmp) / original.name
                    modified.write_bytes(b"not the verified input")
                    files = self.files.copy()
                    files[index] = modified
                    with self.assertRaises(ValueError):
                        verify(*files)

    def test_missing_signature_fails(self):
        with tempfile.TemporaryDirectory() as tmp:
            with self.assertRaises(OSError):
                verify(self.files[0], Path(tmp) / "missing", self.files[2])

    def status(self, primary=PRIMARY_FINGERPRINT, signer=SIGNING_FINGERPRINT):
        return (
            b"[GNUPG:] GOODSIG 64ED7B1DCCE71CB2 OpenSSL\n"
            b"[GNUPG:] VALIDSIG " + signer +
            b" 2026-12-01 1796135136 0 4 0 1 10 00 " + primary + b"\n"
        )

    def test_exact_status(self):
        check_status(self.status())

    def test_wrong_primary_or_signer(self):
        with self.assertRaises(ValueError):
            check_status(self.status(primary=b"0" * 40))
        with self.assertRaises(ValueError):
            check_status(self.status(signer=b"0" * 40))

    def test_invalid_status(self):
        for status in (b"BADSIG", b"ERRSIG", b"REVKEYSIG", b"EXPKEYSIG", b"EXPSIG", b"NO_PUBKEY"):
            with self.subTest(status=status), self.assertRaises(ValueError):
                check_status(self.status() + b"[GNUPG:] " + status + b"\n")

    def test_missing_or_multiple_signature_records(self):
        for status in (b"", self.status() * 2, self.status().splitlines()[0]):
            with self.subTest(status=status), self.assertRaises(ValueError):
                check_status(status)


if __name__ == "__main__":
    unittest.main()
