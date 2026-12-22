"""Linux-host synthetic generation-pointer study; NOT an Android restore implementation."""
import hashlib
import json
import os
from pathlib import Path
import stat

MARKER = b"BANGER SYNTHETIC SWAP STUDY ONLY\n"
PAYLOADS = {"old": b"SYNTHETIC OLD GENERATION\n", "new": b"SYNTHETIC NEW GENERATION\n"}
CHECKPOINTS = (
    "before_intent", "intent_tmp_synced", "intent_renamed", "intent_dir_synced",
    "pointer_tmp_synced", "pointer_renamed", "pointer_dir_synced",
)


def canonical(obj):
    return json.dumps(obj, sort_keys=True, separators=(",", ":")).encode() + b"\n"


def pointer(generation):
    return {"generation": generation, "sha256": hashlib.sha256(PAYLOADS[generation]).hexdigest()}


INTENT = canonical({"schema": 1, "old": pointer("old"), "new": pointer("new")})


def read_regular(path):
    if path.is_symlink() or not stat.S_ISREG(path.stat().st_mode):
        raise ValueError(f"not a regular study file: {path.name}")
    with path.open("rb") as stream:
        result = stream.read(4097)
    if len(result) > 4096:
        raise ValueError("study file too large")
    return result


def fsync_dir(root):
    fd = os.open(root, os.O_RDONLY | os.O_DIRECTORY)
    try:
        os.fsync(fd)
    finally:
        os.close(fd)


def write_new(path, payload):
    with path.open("xb") as stream:
        stream.write(payload)
        stream.flush()
        os.fsync(stream.fileno())


def initialize(root):
    """Create only an entirely new synthetic directory, never accept existing data."""
    root = Path(root)
    root.mkdir()
    write_new(root / "STUDY_ONLY", MARKER)
    for name, body in PAYLOADS.items():
        write_new(root / f"{name}.bin", body)
    write_new(root / "active.json", canonical(pointer("old")))
    fsync_dir(root)


def validate_fixture(root):
    if root.is_symlink() or read_regular(root / "STUDY_ONLY") != MARKER:
        raise ValueError("not a synthetic study fixture")
    for name, body in PAYLOADS.items():
        if read_regular(root / f"{name}.bin") != body:
            raise ValueError(f"synthetic generation mismatch: {name}")


def present(path):
    return path.exists() or path.is_symlink()


def inspect(root):
    """Read-only classification. No automatic replay, rollback, cleanup or deletion."""
    root = Path(root)
    try:
        validate_fixture(root)
        active = read_regular(root / "active.json")
        if active == canonical(pointer("old")):
            generation = "old"
        elif active == canonical(pointer("new")):
            generation = "new"
        else:
            return "BLOCKED_UNKNOWN_POINTER"
        intent = root / "intent.json"
        if present(intent):
            if read_regular(intent) != INTENT:
                return "BLOCKED_INVALID_INTENT"
            return "REVIEW_REQUIRED_" + generation.upper() + "_ACTIVE"
        if present(root / "intent.tmp") or present(root / "active.tmp"):
            return "BLOCKED_INCOMPLETE_INTENT"
        if generation != "old":
            return "BLOCKED_MISSING_INTENT"
        return "ORIGINAL_ACTIVE"
    except (OSError, ValueError):
        return "BLOCKED_INVALID_FIXTURE"


def swap(root, checkpoint=lambda _: None):
    """Proposed single-pointer commit; assumes exclusive control of synthetic fixture."""
    root = Path(root)
    if inspect(root) != "ORIGINAL_ACTIVE":
        raise ValueError("fixture not eligible for initial synthetic swap")
    checkpoint("before_intent")
    write_new(root / "intent.tmp", INTENT)
    checkpoint("intent_tmp_synced")
    os.replace(root / "intent.tmp", root / "intent.json")
    checkpoint("intent_renamed")
    fsync_dir(root)
    checkpoint("intent_dir_synced")
    write_new(root / "active.tmp", canonical(pointer("new")))
    checkpoint("pointer_tmp_synced")
    os.replace(root / "active.tmp", root / "active.json")
    checkpoint("pointer_renamed")
    fsync_dir(root)
    checkpoint("pointer_dir_synced")
    if inspect(root) != "REVIEW_REQUIRED_NEW_ACTIVE":
        raise ValueError("post-commit state not classifiable")
    # Retain original, staged generation and durable intent even on success.
