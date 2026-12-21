"""Fail closed on mismatched native build/link evidence."""
from pathlib import Path
import re
import sys


MACHINES = {"x86_64": "Advanced Micro Devices X86-64", "arm64-v8a": "AArch64"}


def verify(work: Path, abi: str = "x86_64") -> None:
    if abi not in MACHINES:
        raise ValueError("Unsupported diagnostic ABI")
    log = (work / "sqlcipher.log").read_text()
    flags = (work / "provider-flags.txt").read_text().split()
    if len(flags) != 30 or flags.count("-DSQLCIPHER_CRYPTO_OPENSSL") != 1:
        raise ValueError("Invalid reviewed flag count/provider")
    actual = re.findall(r"^SQLCipher LOCAL_CFLAGS:(.*)$", log, re.M)
    if not actual or any(value.split() != flags + ["-DNDEBUG"] for value in actual):
        raise ValueError("Native build flags differ from reviewed set")
    links = [line for line in log.splitlines() if "clang++" in line and "-shared" in line and "libsqlcipher.so" in line]
    if len(links) != 1 or not all(token in links[0] for token in ("libcrypto.a", "--exclude-libs,ALL", "max-page-size=16384", "common-page-size=16384", "-Map,")):
        raise ValueError("Unexpected final linker invocation")
    link_map = (work / "sqlcipher-link.map").read_text()
    if re.search(r"libtomcrypt|static-libtomcrypt|ltc_ecc_mulmod|ecc_sign_hash", link_map + "\n" + log, re.I):
        raise ValueError("Unexpected old crypto provider evidence")
    if not all(token in link_map for token in ("sqlcipher_openssl_setup", "sqlcipher_openssl_get_provider_name", "libcrypto.a(")):
        raise ValueError("Missing linked OpenSSL evidence")
    elf = (work / "elf.txt").read_text()
    if not re.search(r"Class:\s+ELF64", elf) or not re.search(r"^\s*Machine:\s+" + re.escape(MACHINES[abi]) + r"\s*$", elf, re.M):
        raise ValueError("Unexpected native architecture")
    loads = [line.split() for line in elf.splitlines() if line.strip().startswith("LOAD ")]
    if not loads or any(int(row[-1], 16) < 0x4000 or (int(row[1], 16) - int(row[2], 16)) % 0x4000 for row in loads):
        raise ValueError("Native LOAD alignment failed")
    needed = set(re.findall(r"Shared library: \[([^\]]+)\]", elf))
    if not needed or not needed <= {"libdl.so", "liblog.so", "libc.so", "libm.so"}:
        raise ValueError("Unexpected dynamic dependency")
    strings = (work / "strings.txt").read_text(errors="replace").splitlines()
    if "OpenSSL 3.5.10 1 Dec 2026" not in strings or "openssl" not in strings:
        raise ValueError("Missing exact OpenSSL version/provider strings")
    print(f"PASS: native flags, linker map, {abi} ELF alignment and dependency inventory")


if __name__ == "__main__":
    try:
        if len(sys.argv) not in (2, 3):
            raise ValueError("Usage: verify_native_study.py BUILD_DIR [ABI]")
        verify(Path(sys.argv[1]), sys.argv[2] if len(sys.argv) == 3 else "x86_64")
    except (OSError, ValueError, IndexError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        sys.exit(1)
