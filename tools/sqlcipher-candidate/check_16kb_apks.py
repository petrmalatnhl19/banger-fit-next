"""Check actual candidate APK packaging and 64-bit ELF PT_LOAD alignment; never execute native code."""
import hashlib
from pathlib import Path
import subprocess
import sys
import tempfile
import zipfile

PAGE = 16384
ABIS = {"arm64-v8a", "x86_64"}


def check_elf(blob, path):
    with tempfile.TemporaryDirectory() as temporary:
        binary = Path(temporary) / "native.so"
        binary.write_bytes(blob)
        headers = subprocess.check_output(["readelf", "-W", "-l", str(binary)], text=True)
    segments = [line.split() for line in headers.splitlines() if line.strip().startswith("LOAD ")]
    if not segments:
        raise ValueError(f"No PT_LOAD segments: {path}")
    for fields in segments:
        offset, address, alignment = (int(fields[index], 16) for index in (1, 2, -1))
        if alignment < PAGE or alignment & (alignment - 1) or (address - offset) % PAGE:
            raise ValueError(f"Unaligned 64-bit PT_LOAD: {path}")
    print(f"ELF PASS {path} LOAD={len(segments)} sha256={hashlib.sha256(blob).hexdigest()}")


def check_apk(apk, zipalign):
    print(f"APK {apk} sha256={hashlib.sha256(apk.read_bytes()).hexdigest()}", flush=True)
    subprocess.run([zipalign, "-c", "-P", "16", "-v", "4", str(apk)], check=True)
    found = set()
    with zipfile.ZipFile(apk) as archive:
        for entry in archive.infolist():
            parts = entry.filename.split("/")
            if len(parts) != 3 or parts[0] != "lib" or parts[1] not in ABIS or not parts[2].endswith(".so"):
                continue
            check_elf(archive.read(entry), entry.filename)
            if parts[2] == "libsqlcipher.so":
                found.add(parts[1])
    return found


def main():
    if len(sys.argv) < 3:
        raise SystemExit("Usage: check_16kb_apks.py ZIPALIGN APK...")
    found = set()
    for path in sys.argv[2:]:
        found.update(check_apk(Path(path), sys.argv[1]))
    if found != ABIS:
        raise SystemExit(f"Required SQLCipher 64-bit libraries not found: {ABIS - found}")
    print("16KB APK and ELF alignment PASS; runtime evidence is separate.")


if __name__ == "__main__":
    main()
