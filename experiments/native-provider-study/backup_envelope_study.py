"""Host-only in-memory AEAD study. Deliberately incompatible with release files."""
import os
import struct

from cryptography.exceptions import InvalidTag
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.hazmat.primitives.kdf.hkdf import HKDF

MAGIC = b"BNGRTEST"
VERSION = 1
SUITE = 1
# magic, version, suite, backup ID, salt, wrapping nonce, payload nonce, length
HEADER = struct.Struct(">8sBB16s32s12s12sI")
WRAPPED_SIZE = 48
TAG = 16
MAX_PAYLOAD = 4096
MAX_ENVELOPE = HEADER.size + WRAPPED_SIZE + MAX_PAYLOAD + TAG
CONTEXT = b"BANGER BACKUP STUDY v1/wrap"
FIXTURES = (
    b'{"manifest":1,"records":[]}',
    b'{"manifest":1,"records":[{"id":"synthetic-1","value":"fixture"}]}',
)


class Rejected(ValueError):
    """Uniform study rejection; never includes input bytes."""


def _check_secret(secret):
    if type(secret) is not bytes or len(secret) != 32:
        raise Rejected("backup rejected")


def _wrapping_key(secret, salt, identifier):
    return HKDF(algorithm=hashes.SHA256(), length=32, salt=salt,
                info=CONTEXT + identifier).derive(secret)


def seal(payload: bytes, secret: bytes) -> bytes:
    _check_secret(secret)
    if type(payload) is not bytes or payload not in FIXTURES:
        raise Rejected("backup rejected")
    identifier, salt = os.urandom(16), os.urandom(32)
    wrap_nonce, data_nonce = os.urandom(12), os.urandom(12)
    dek = os.urandom(32)
    header = HEADER.pack(MAGIC, VERSION, SUITE, identifier, salt,
                         wrap_nonce, data_nonce, len(payload))
    wrapped = AESGCM(_wrapping_key(secret, salt, identifier)).encrypt(
        wrap_nonce, dek, header)
    encrypted = AESGCM(dek).encrypt(data_nonce, payload, header + wrapped)
    return header + wrapped + encrypted


def _parse(blob):
    if type(blob) is not bytes or not HEADER.size + WRAPPED_SIZE + TAG <= len(blob) <= MAX_ENVELOPE:
        raise Rejected("backup rejected")
    header = blob[:HEADER.size]
    magic, version, suite, identifier, salt, wrap_nonce, data_nonce, length = HEADER.unpack(header)
    if (magic, version, suite) != (MAGIC, VERSION, SUITE):
        raise Rejected("backup rejected")
    if not 0 < length <= MAX_PAYLOAD or len(blob) != HEADER.size + WRAPPED_SIZE + length + TAG:
        raise Rejected("backup rejected")
    return header, identifier, salt, wrap_nonce, data_nonce


def unseal(blob: bytes, secret: bytes) -> bytes:
    _check_secret(secret)
    header, identifier, salt, wrap_nonce, data_nonce = _parse(blob)
    split = HEADER.size + WRAPPED_SIZE
    wrapped = blob[HEADER.size:split]
    try:
        dek = AESGCM(_wrapping_key(secret, salt, identifier)).decrypt(
            wrap_nonce, wrapped, header)
        payload = AESGCM(dek).decrypt(data_nonce, blob[split:], header + wrapped)
    except InvalidTag:
        raise Rejected("backup rejected") from None
    if payload not in FIXTURES:
        raise Rejected("backup rejected")
    return payload
