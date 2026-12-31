"""Linux host-only encrypted fixture + read-only recovery observation study."""
from dataclasses import dataclass
from enum import Enum, auto
import hashlib
import hmac
import os
from pathlib import Path

from cryptography.exceptions import InvalidTag
from cryptography.hazmat.primitives.ciphers.aead import AESGCM

from restore_swap_study import PAYLOADS, fsync_dir, read_regular, write_new

DOMAIN = b"BANGER ENCRYPTED STAGING STUDY v1\0"
MARKER = b"BANGER SYNTHETIC ENCRYPTED STAGE ONLY\n"
BASE = {"STUDY_ONLY", "old.bin", "active.bin"}
TEMPS = {"new.tmp", "intent.tmp", "active.tmp"}
ALLOWED = BASE | TEMPS | {"new.bin", "intent.bin"}
BOUNDARIES = ("before", "partial", "file_synced", "renamed", "dir_synced")
CHECKPOINTS = tuple(f"{name}:{step}" for name in ("new", "intent", "active") for step in BOUNDARIES)


class State(Enum):
    ORIGINAL = auto()
    STAGED = auto()
    REVIEW_OLD = auto()
    REVIEW_NEW = auto()
    BLOCKED = auto()


class Anchor(Enum):
    BEFORE_SWITCH = auto()
    AFTER_SWITCH = auto()


@dataclass(frozen=True, repr=False)
class Fixture:
    transaction: bytes
    old_key: bytes
    new_key: bytes
    metadata_key: bytes
    old_blob: bytes
    new_blob: bytes


def _seal(key, transaction, name):
    nonce = os.urandom(12)
    return nonce + AESGCM(key).encrypt(nonce, PAYLOADS[name], DOMAIN + transaction + name.encode())


def make_fixture():
    transaction = os.urandom(16)
    old_key, new_key, meta = (AESGCM.generate_key(bit_length=256) for _ in range(3))
    return Fixture(transaction, old_key, new_key, meta,
                   _seal(old_key, transaction, "old"), _seal(new_key, transaction, "new"))


def _metadata(fixture, label):
    body = (DOMAIN + fixture.transaction + hashlib.sha256(fixture.old_blob).digest()
            + hashlib.sha256(fixture.new_blob).digest() + label)
    return body + hmac.digest(fixture.metadata_key, body, "sha256")


def _generation(root, fixture, name):
    body = read_regular(root / f"{name}.bin")
    expected = fixture.old_blob if name == "old" else fixture.new_blob
    key = fixture.old_key if name == "old" else fixture.new_key
    if not hmac.compare_digest(body, expected):
        raise ValueError("fixture rejected")
    plaintext = AESGCM(key).decrypt(body[:12], body[12:], DOMAIN + fixture.transaction + name.encode())
    if plaintext != PAYLOADS[name]:
        raise ValueError("fixture rejected")


def _verify_fixture(fixture):
    if (type(fixture) is not Fixture or type(fixture.transaction) is not bytes
            or len(fixture.transaction) != 16):
        raise ValueError("fixture rejected")
    keys = (fixture.old_key, fixture.new_key, fixture.metadata_key)
    if any(type(k) is not bytes or len(k) != 32 for k in keys) or len(set(keys)) != 3:
        raise ValueError("fixture rejected")
    for name, key, blob in (("old", fixture.old_key, fixture.old_blob),
                            ("new", fixture.new_key, fixture.new_blob)):
        if type(blob) is not bytes or len(blob) != 28 + len(PAYLOADS[name]):
            raise ValueError("fixture rejected")
        if AESGCM(key).decrypt(blob[:12], blob[12:],
                               DOMAIN + fixture.transaction + name.encode()) != PAYLOADS[name]:
            raise ValueError("fixture rejected")


def initialize(root, fixture):
    """New directory only; the caller retains keys and expected identities in memory."""
    _verify_fixture(fixture)
    root = Path(root)
    root.mkdir()
    write_new(root / "STUDY_ONLY", MARKER + fixture.transaction)
    write_new(root / "old.bin", fixture.old_blob)
    write_new(root / "active.bin", _metadata(fixture, b"old"))
    fsync_dir(root)


def _observe(root, fixture):
    if root.is_symlink() or read_regular(root / "STUDY_ONLY") != MARKER + fixture.transaction:
        return State.BLOCKED
    names = {p.name for p in root.iterdir()}
    if not BASE <= names or not names <= ALLOWED or names & TEMPS:
        return State.BLOCKED
    _generation(root, fixture, "old")
    active = read_regular(root / "active.bin")
    old = hmac.compare_digest(active, _metadata(fixture, b"old"))
    new = hmac.compare_digest(active, _metadata(fixture, b"new"))
    if not old and not new:
        return State.BLOCKED
    if "new.bin" not in names:
        return State.ORIGINAL if old and "intent.bin" not in names else State.BLOCKED
    _generation(root, fixture, "new")
    if "intent.bin" not in names:
        return State.STAGED if old else State.BLOCKED
    if not hmac.compare_digest(read_regular(root / "intent.bin"), _metadata(fixture, b"intent")):
        return State.BLOCKED
    return State.REVIEW_OLD if old else State.REVIEW_NEW


def inspect(root, fixture, anchor):
    """No mutation, no activation, no automatic recovery; anchor is external test input."""
    if type(anchor) is not Anchor:
        return State.BLOCKED
    try:
        _verify_fixture(fixture)
        state = _observe(Path(root), fixture)
    except (OSError, ValueError, InvalidTag):
        return State.BLOCKED
    if anchor is Anchor.AFTER_SWITCH and state is not State.REVIEW_NEW:
        return State.BLOCKED
    return state


def _write_all(stream, data):
    while data:
        count = stream.write(data)
        if count is None or count <= 0:
            raise OSError("incomplete study write")
        data = data[count:]


def _atomic(root, name, data, checkpoint):
    """Exclusive local synthetic fixture only; temp survives any interruption."""
    checkpoint(f"{name}:before")
    tmp = root / f"{name}.tmp"
    target = root / f"{name}.bin"
    with tmp.open("xb", buffering=0) as stream:
        middle = len(data) // 2
        _write_all(stream, data[:middle])
        checkpoint(f"{name}:partial")
        _write_all(stream, data[middle:])
        os.fsync(stream.fileno())
        checkpoint(f"{name}:file_synced")
    os.replace(tmp, target)
    checkpoint(f"{name}:renamed")
    fsync_dir(root)
    checkpoint(f"{name}:dir_synced")


def stage(root, fixture, anchor, checkpoint=lambda _: None):
    root = Path(root)
    if anchor is not Anchor.BEFORE_SWITCH or inspect(root, fixture, anchor) is not State.ORIGINAL:
        raise ValueError("study stage rejected")
    _atomic(root, "new", fixture.new_blob, checkpoint)
    if inspect(root, fixture, Anchor.BEFORE_SWITCH) is not State.STAGED:
        raise ValueError("study stage rejected")


def switch(root, fixture, anchor, confirmed=False, checkpoint=lambda _: None):
    root = Path(root)
    if (anchor is not Anchor.BEFORE_SWITCH or confirmed is not True
            or inspect(root, fixture, anchor) is not State.STAGED):
        raise ValueError("study switch rejected")
    # A previous process may have observed a rename before directory fsync.
    # Re-establish durability before writing intent (exclusive fixture assumption).
    with (root / "new.bin").open("rb") as stream:
        os.fsync(stream.fileno())
    fsync_dir(root)
    _atomic(root, "intent", _metadata(fixture, b"intent"), checkpoint)
    if inspect(root, fixture, Anchor.BEFORE_SWITCH) is not State.REVIEW_OLD:
        raise ValueError("study switch rejected")
    _atomic(root, "active", _metadata(fixture, b"new"), checkpoint)
    if inspect(root, fixture, Anchor.AFTER_SWITCH) is not State.REVIEW_NEW:
        raise ValueError("study switch rejected")
    # Retain both encrypted generations and intent. Never mark ready or reset policy here.
