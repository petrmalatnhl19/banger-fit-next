import os
import unittest

from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from backup_envelope_study import (
    FIXTURES, HEADER, MAX_ENVELOPE, MAX_PAYLOAD, WRAPPED_SIZE, Rejected,
    _wrapping_key, seal, unseal,
)


class EnvelopeTest(unittest.TestCase):
    def setUp(self):
        self.secret = os.urandom(32)
        self.blob = seal(FIXTURES[1], self.secret)

    def rejected(self, blob, secret=None):
        with self.assertRaisesRegex(Rejected, "^backup rejected$"):
            unseal(blob, self.secret if secret is None else secret)

    def test_roundtrip_each_fixture(self):
        for payload in FIXTURES:
            self.assertEqual(unseal(seal(payload, self.secret), self.secret), payload)

    def test_randomized_exports(self):
        other = seal(FIXTURES[1], self.secret)
        self.assertNotEqual(self.blob, other)
        self.assertNotEqual(self.blob[:HEADER.size], other[:HEADER.size])
        self.assertNotIn(FIXTURES[1], self.blob)

    def test_wrong_secret(self):
        self.rejected(self.blob, bytes(x ^ 1 for x in self.secret))

    def test_invalid_secret_lengths(self):
        for secret in (b"", b"x" * 31, b"x" * 33, "not bytes"):
            self.rejected(self.blob, secret)
            with self.assertRaises(Rejected):
                seal(FIXTURES[0], secret)

    def test_every_single_byte_tamper(self):
        for i in range(len(self.blob)):
            modified = bytearray(self.blob)
            modified[i] ^= 1
            with self.subTest(offset=i):
                self.rejected(bytes(modified))

    def test_every_truncation(self):
        for i in range(len(self.blob)):
            with self.subTest(length=i):
                self.rejected(self.blob[:i])

    def test_trailing_and_oversized_input(self):
        self.rejected(self.blob + b"\x00")
        self.rejected(b"x" * (MAX_ENVELOPE + 1))

    def test_invalid_length(self):
        for length in (0, MAX_PAYLOAD + 1, 0xffffffff):
            fields = list(HEADER.unpack_from(self.blob))
            fields[-1] = length
            self.rejected(HEADER.pack(*fields) + self.blob[HEADER.size:])

    def test_nonfixture_seal_rejected(self):
        for payload in (b"", b"arbitrary", b"x" * (MAX_PAYLOAD + 1)):
            with self.assertRaises(Rejected):
                seal(payload, self.secret)

    def test_valid_authentication_does_not_skip_payload_validation(self):
        payload = b'{"manifest":99,"records":[]}'
        fields = list(HEADER.unpack_from(self.blob))
        fields[-1] = len(payload)
        header = HEADER.pack(*fields)
        _, _, _, identifier, salt, wn, pn, _ = fields
        dek = os.urandom(32)
        wrapped = AESGCM(_wrapping_key(self.secret, salt, identifier)).encrypt(wn, dek, header)
        encrypted = AESGCM(dek).encrypt(pn, payload, header + wrapped)
        self.rejected(header + wrapped + encrypted)

    def test_swapped_wrapped_key_or_ciphertext(self):
        other = seal(FIXTURES[1], self.secret)
        split = HEADER.size + WRAPPED_SIZE
        self.rejected(self.blob[:HEADER.size] + other[HEADER.size:split] + self.blob[split:])
        self.rejected(self.blob[:split] + other[split:])

    def test_input_immutable(self):
        original = self.blob[:]
        self.rejected(self.blob, bytes(x ^ 1 for x in self.secret))
        self.assertEqual(self.blob, original)


if __name__ == "__main__":
    unittest.main()
