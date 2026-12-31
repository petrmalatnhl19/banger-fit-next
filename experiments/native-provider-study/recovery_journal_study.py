"""Authenticated in-memory journal records, fixed synthetic generations only."""
from enum import IntEnum
import hashlib
import hmac
import struct

from restore_swap_study import PAYLOADS

MAGIC = b"BNGRJNLT"
BODY = struct.Struct(">8sB16sB32s32s")
DOMAIN = b"BANGER RECOVERY JOURNAL STUDY v1\x00"
TAG = 32
OLD = hashlib.sha256(PAYLOADS["old"]).digest()
NEW = hashlib.sha256(PAYLOADS["new"]).digest()


class Phase(IntEnum):
    INTENT = 1
    SWITCHED = 2
    NEW_VERIFIED = 3
    POLICY_RESET = 4


class JournalRejected(ValueError):
    pass


def _reject():
    raise JournalRejected("journal rejected")


def _validate(key, transaction, phase):
    if (type(key) is not bytes or len(key) != 32
            or type(transaction) is not bytes or len(transaction) != 16
            or type(phase) is not Phase):
        _reject()


def _mac(key, body):
    return hmac.digest(key, DOMAIN + body, "sha256")


def record(key, transaction, phase):
    """Encode an observation; does not execute or assert a durable operation."""
    _validate(key, transaction, phase)
    body = BODY.pack(MAGIC, 1, transaction, phase, OLD, NEW)
    return body + _mac(key, body)


def verify(blob, key, expected_transaction, expected_phase):
    """Expected transaction/phase must come from independently trusted state."""
    _validate(key, expected_transaction, expected_phase)
    if type(blob) is not bytes or len(blob) != BODY.size + TAG:
        _reject()
    body, signature = blob[:BODY.size], blob[BODY.size:]
    if not hmac.compare_digest(_mac(key, body), signature):
        _reject()
    expected = BODY.pack(MAGIC, 1, expected_transaction, expected_phase, OLD, NEW)
    if not hmac.compare_digest(body, expected):
        _reject()
    return expected_phase


def next_phase(phase):
    """Only proposed sequencing; no file/keystore writes or auto-replay."""
    if type(phase) is not Phase or phase is Phase.POLICY_RESET:
        _reject()
    return Phase(phase + 1)
