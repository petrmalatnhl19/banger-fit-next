"""Read-only pre-build guard for the pinned SQLCipher Android provider study."""
from __future__ import annotations

import argparse
import hashlib
from pathlib import Path
import re
import sys

SOURCE_SHA256 = "f081199ea297c67b30661c3bcacdc95f277b262da34af0b2611c7fbd2f994fec"
DEFAULT_PROVIDER = "-DSQLCIPHER_CRYPTO_LIBTOMCRYPT"
TARGET_PROVIDER = "-DSQLCIPHER_CRYPTO_OPENSSL"
DEFINE = re.compile(r"-D([A-Za-z_][A-Za-z0-9_]*)(?:=[A-Za-z0-9_]+)?\Z")


def checked_defines(tokens: list[str]) -> list[str]:
    names = set()
    for token in tokens:
        match = DEFINE.fullmatch(token)
        if not match:
            raise ValueError(f"Unexpected compiler flag: {token!r}")
        name = match.group(1)
        if name in names:
            raise ValueError(f"Duplicate compiler define: {name}")
        names.add(name)
    return tokens


def derive_flags(source: bytes) -> list[str]:
    if hashlib.sha256(source).hexdigest() != SOURCE_SHA256:
        raise ValueError("Pinned vendor Android.mk SHA-256 mismatch; stop for review")
    text = source.decode("utf-8")
    match = re.search(
        r'(?m)^else\n\$\(info "Using default internal CFLAGS"\)\n'
        r'LOCAL_CFLAGS \+= ([\s\S]*?)\nendif$',
        text,
    )
    if not match:
        raise ValueError("Vendor default compiler flag block missing")
    defaults = checked_defines(match.group(1).replace("\\\n", " ").split())
    providers = [x for x in defaults if x.startswith("-DSQLCIPHER_CRYPTO_")]
    if len(defaults) != 30 or providers != [DEFAULT_PROVIDER]:
        raise ValueError("Unexpected baseline or crypto provider selection")
    return [TARGET_PROVIDER if x == DEFAULT_PROVIDER else x for x in defaults]


def verify_candidate(source: bytes, candidate: str) -> list[str]:
    expected = derive_flags(source)
    actual = checked_defines(candidate.split())
    if actual != expected:
        # Exact ordering, values and full flag set are preserved; never silently repair.
        raise ValueError("Candidate flags differ from the exact provider-only substitution")
    return actual


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("vendor_makefile", type=Path)
    parser.add_argument("--candidate-file", type=Path, help="Verify actual proposed flag text")
    args = parser.parse_args()
    try:
        source = args.vendor_makefile.read_bytes()
        if args.candidate_file:
            verify_candidate(source, args.candidate_file.read_text(encoding="utf-8"))
            print("PASS: verified all 30 defines; exactly one provider substitution")
        else:
            print(" ".join(derive_flags(source)))
    except (OSError, UnicodeError, ValueError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
