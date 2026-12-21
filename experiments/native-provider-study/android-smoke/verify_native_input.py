"""Bind a diagnostic APK input to its recorded native-build digest and ABI."""
import hashlib
from pathlib import Path
import re
import struct
import sys

MACHINES = {"x86_64": 62, "arm64-v8a": 183}


def verify_native_input(work: Path, abi: str) -> str:
    if abi not in MACHINES:
        raise ValueError("Unsupported diagnostic ABI")
    work = work.resolve()
    so = work / "out" / "libs" / abi / "libsqlcipher.so"
    if not so.is_file() or so.is_symlink() or so.resolve() != so:
        raise ValueError("Expected regular native artifact inside the build directory")
    records = [line.split("  ", 1) for line in (work / "native-sha256.txt").read_text().splitlines()]
    matches = [record[0] for record in records if len(record) == 2 and record[1] == str(so)]
    if len(matches) != 1 or not re.fullmatch(r"[0-9a-f]{64}", matches[0]):
        raise ValueError("Expected exactly one native artifact digest")
    data = so.read_bytes()
    if len(data) < 64 or data[:7] != b"\x7fELF\x02\x01\x01":
        raise ValueError("Expected little-endian ELF64")
    if struct.unpack_from("<HH", data, 16) != (3, MACHINES[abi]):
        raise ValueError("Native binary is not a shared object for the selected ABI")
    digest = hashlib.sha256(data).hexdigest()
    if digest != matches[0]:
        raise ValueError("Native artifact digest mismatch")
    return digest


if __name__ == "__main__":
    try:
        if len(sys.argv) != 3:
            raise ValueError("Usage: verify_native_input.py BUILD_DIR ABI")
        print(verify_native_input(Path(sys.argv[1]), sys.argv[2]))
    except (OSError, ValueError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        sys.exit(1)
