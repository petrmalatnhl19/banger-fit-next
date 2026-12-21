"""Offline pre-build integrity check for the exact reviewed OpenSSL release."""
from __future__ import annotations

import argparse
import hashlib
from pathlib import Path
import subprocess
import sys
import tempfile

ARCHIVE_SHA256 = "809c73022dfbda5dc7c6c6908cb838d59cbbace61c02f4e6b5cbf0b3c456ca03"
SIGNATURE_SHA256 = "4e5d2a47208b18db1859b1c612bdb09b57a53c2941b643ace215081a0582798d"
KEY_BUNDLE_SHA256 = "56e106cd1c44bdb117aec24795f6dfbecaa9bfa0a2901b85331f0059aad16d53"
PRIMARY_FINGERPRINT = b"B146647E45A7B33947AB226B2A2C87D161692D40"
SIGNING_FINGERPRINT = b"C46ED3F2CBEFDA1FDAADA44264ED7B1DCCE71CB2"
BAD_STATUSES = {
    b"BADSIG", b"ERRSIG", b"NO_PUBKEY", b"EXPSIG", b"EXPKEYSIG",
    b"REVKEYSIG", b"KEYREVOKED", b"KEYEXPIRED", b"SIGEXPIRED",
    b"FAILURE", b"ERROR",
}


def check_sha256(path: Path, expected: str) -> None:
    with path.open("rb") as stream:
        actual = hashlib.file_digest(stream, "sha256").hexdigest()
    if actual != expected:
        raise ValueError(f"{path.name}: pinned SHA-256 mismatch")


def check_status(raw: bytes) -> None:
    records = [
        line.split() for line in raw.splitlines() if line.startswith(b"[GNUPG:] ")
    ]
    if any(len(row) < 2 or row[1] in BAD_STATUSES for row in records):
        raise ValueError("GnuPG reported invalid or failed signature status")
    valid = [row for row in records if row[1] == b"VALIDSIG"]
    good = [row for row in records if row[1] == b"GOODSIG"]
    if (
        len(valid) != 1
        or len(good) != 1
        or len(valid[0]) != 12
        or valid[0][2] != SIGNING_FINGERPRINT
        or valid[0][-1] != PRIMARY_FINGERPRINT
    ):
        raise ValueError("Expected exact valid signature and both pinned fingerprints")


def verify(archive: Path, signature: Path, keys: Path) -> None:
    archive, signature, keys = (path.resolve(strict=True) for path in (archive, signature, keys))
    check_sha256(archive, ARCHIVE_SHA256)
    check_sha256(signature, SIGNATURE_SHA256)
    check_sha256(keys, KEY_BUNDLE_SHA256)
    # No existing keyring, network key retrieval, trustdb overrides or secret keys.
    with tempfile.TemporaryDirectory(prefix="openssl-source-check-") as home:
        keyring = Path(home) / "official.gpg"
        gpg = ["gpg", "--no-options", "--batch", "--no-autostart", "--homedir", home]
        subprocess.run(
            gpg + ["--dearmor", "--output", str(keyring), str(keys)],
            check=True, capture_output=True, timeout=30,
        )
        result = subprocess.run(
            gpg + ["--no-default-keyring", "--keyring", str(keyring),
                   "--no-auto-key-retrieve", "--status-fd", "1",
                   "--verify", str(signature), str(archive)],
            check=True, capture_output=True, timeout=60,
        )
        check_status(result.stdout)
    # Check again after verification. Reverify before future extraction in the build.
    check_sha256(archive, ARCHIVE_SHA256)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("archive", type=Path)
    parser.add_argument("signature", type=Path)
    parser.add_argument("official_keys", type=Path)
    args = parser.parse_args()
    try:
        verify(args.archive, args.signature, args.official_keys)
    except (OSError, ValueError, subprocess.SubprocessError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        return 1
    print("PASS: OpenSSL 3.5.10 archive digest and exact upstream signature verified")
    return 0


if __name__ == "__main__":
    sys.exit(main())
