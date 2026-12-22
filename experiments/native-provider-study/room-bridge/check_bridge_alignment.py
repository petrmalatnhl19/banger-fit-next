"""Reuse reviewed alignment checks, requiring only the study's explicitly selected single-ABI provider."""
import argparse
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "tools/sqlcipher-candidate"))
from check_16kb_apks import check_apk
from stage_provider import ABIS


def verify_alignment(zipalign, apks, *, abi="x86_64"):
    if abi not in ABIS or not apks:
        raise ValueError("Unexpected ABI or empty APK list")
    found = set()
    for path in apks:
        found.update(check_apk(Path(path), zipalign))
    if found != {abi}:
        raise ValueError(f"Unexpected study SQLCipher ABI set: {found}")
    print(f"PASS: {abi} study APK and ELF alignment; runtime evidence is separate")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--abi", choices=ABIS, default="x86_64")
    parser.add_argument("zipalign")
    parser.add_argument("apks", nargs="+", type=Path)
    args = parser.parse_args()
    verify_alignment(args.zipalign, args.apks, abi=args.abi)


if __name__ == "__main__":
    main()
