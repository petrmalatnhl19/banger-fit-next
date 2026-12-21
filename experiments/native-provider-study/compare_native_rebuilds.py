"""Compare verified independent diagnostic native builds; no APK/release claim."""
from __future__ import annotations

import argparse
import hashlib
from pathlib import Path
import sys

from verify_native_study import verify

ARTIFACTS = (
    "openssl-3.5.10/libcrypto.a",
    "core/sqlite3.c",
    "core/sqlite3.h",
    "out/libs/x86_64/libsqlcipher.so",
)


def sha(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def compare(first: Path, second: Path) -> None:
    if first.resolve() == second.resolve():
        raise ValueError("Two distinct build directories required")
    verify(first)
    verify(second)
    mismatches = []
    for path in ARTIFACTS:
        left, right = sha(first / path), sha(second / path)
        print(f"{path}: {left} / {right}")
        if left != right:
            mismatches.append(path)
    if mismatches:
        raise ValueError("Different artifact bytes: " + ", ".join(mismatches))
    print("PASS: native archive, amalgamation and stripped x86_64 SO are byte-identical across two builds")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("first", type=Path)
    parser.add_argument("second", type=Path)
    args = parser.parse_args()
    try:
        compare(args.first, args.second)
    except (OSError, ValueError, IndexError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
