"""Reuse reviewed alignment checks, requiring only the study's x86_64 provider."""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "tools/sqlcipher-candidate"))
from check_16kb_apks import check_apk


def main():
    if len(sys.argv) < 3:
        raise SystemExit("Usage: check_bridge_alignment.py ZIPALIGN APK...")
    found = set()
    for path in sys.argv[2:]:
        found.update(check_apk(Path(path), sys.argv[1]))
    if found != {"x86_64"}:
        raise SystemExit(f"Unexpected study SQLCipher ABI set: {found}")
    print("PASS: x86_64 study APK and ELF alignment; ARM64 not evaluated")


if __name__ == "__main__":
    main()
