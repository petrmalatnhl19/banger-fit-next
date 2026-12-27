"""Verify the two public F5.08C Android vectors from the named test's captured log."""
import base64
import hashlib
from pathlib import Path
import re
import sys

from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from backup_envelope_study import HEADER, WRAPPED_SIZE, TAG, MAGIC, VERSION, SUITE, _wrapping_key

ROW = b"BNGRROW1|00000000-0000-4000-8000-000000000001|OTHER|2026-01-01"
PUBLIC = hashlib.sha256(b"PUBLIC 07D7 INTEROP FIXTURE").digest()


def read_public_vector(blob):
    split = HEADER.size + WRAPPED_SIZE
    if len(blob) != split + len(ROW) + TAG:
        raise ValueError("Unexpected public vector size")
    header = blob[:HEADER.size]
    magic, version, suite, identifier, salt, wrap_nonce, data_nonce, size = HEADER.unpack(header)
    if (magic, version, suite, size) != (MAGIC, VERSION, SUITE, len(ROW)):
        raise ValueError("Unexpected public vector header")
    key = _wrapping_key(PUBLIC, salt, identifier)
    dek = AESGCM(key).decrypt(wrap_nonce, blob[HEADER.size:split], header)
    if AESGCM(dek).decrypt(data_nonce, blob[split:], blob[:split]) != ROW:
        raise ValueError("Incorrect synthetic row")
    return identifier, salt, wrap_nonce, data_nonce, dek


def verify(lines):
    pattern = re.compile(r"\bI BangerPublicVector\s*:\s*([A-Za-z0-9+/=]+)\s*$")
    vectors = [base64.b64decode(match[1], validate=True) for line in lines if (match := pattern.search(line))]
    if len(vectors) != 2:
        raise ValueError("Expected exactly two public Android vectors")
    first, second = map(read_public_vector, vectors)
    if any(left == right for left, right in zip(first, second)):
        raise ValueError("Repeated export material")


if __name__ == "__main__":
    with Path(sys.argv[1]).open(encoding="utf-8", errors="replace") as stream:
        verify(stream)
    print("PASS: two distinct Android exports authenticated and matched the synthetic row")
