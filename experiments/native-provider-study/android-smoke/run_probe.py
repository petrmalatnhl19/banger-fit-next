"""Install and execute the diagnostic APK only on a ready disposable 16 KiB emulator."""
from __future__ import annotations

import argparse
import hashlib
from pathlib import Path
import re
import subprocess
import sys

from verify_runtime_result import verify

PACKAGE = "cz.banger.providerstudy"


def checked_adb(adb: str, serial: str, *args: str, timeout: int = 30) -> str:
    result = subprocess.run(
        [adb, "-s", serial, *args],
        capture_output=True, text=True, timeout=timeout, check=False,
    )
    if result.returncode:
        # Only synthetic diagnostic commands; bound output to aid triage.
        raise ValueError(f"ADB {args[0]} exited {result.returncode}: "
                         f"stdout={result.stdout[-1000:]!r} stderr={result.stderr[-1000:]!r}")
    return result.stdout.strip()


def run(adb: str, serial: str, apk: Path, expected_digest: str, output: Path) -> None:
    if not re.fullmatch(r"emulator-[0-9]+", serial):
        raise ValueError("Only an isolated emulator serial is allowed")
    if not re.fullmatch(r"[a-f0-9]{64}", expected_digest):
        raise ValueError("An exact reviewed SHA-256 is required")
    with apk.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != expected_digest:
            raise ValueError("APK digest mismatch")

    checks = [
        (("shell", "getprop", "ro.kernel.qemu"), "1"),
        (("shell", "getprop", "sys.boot_completed"), "1"),
        (("shell", "getprop", "ro.product.cpu.abi"), "x86_64"),
        (("shell", "getconf", "PAGE_SIZE"), "16384"),
        (("shell", "getprop", "bionic.linker.16kb.app_compat.enabled"), "false"),
        (("shell", "getprop", "pm.16kb.app_compat.disabled"), "true"),
    ]
    for command, expected in checks:
        actual = checked_adb(adb, serial, *command)
        if actual != expected:
            raise ValueError(f"Emulator preflight failed: {' '.join(command)} => {actual!r}")
    print("PASS: verified isolated x86_64 emulator, 16384-byte pages, compatibility mode off", flush=True)
    if f"package:{PACKAGE}" in checked_adb(adb, serial, "shell", "pm", "list", "packages", PACKAGE).splitlines():
        raise ValueError("Probe package already exists; refuse to overwrite")
    install_output = checked_adb(adb, serial, "install", str(apk.resolve()), timeout=90)
    if install_output.splitlines() not in (["Success"], ["Performing Streamed Install", "Success"]):
        raise ValueError(f"Diagnostic APK installation not confirmed: {install_output[-1000:]!r}")
    packages = checked_adb(adb, serial, "shell", "pm", "list", "packages", PACKAGE)
    if f"package:{PACKAGE}" not in packages.splitlines():
        raise ValueError("Package manager did not confirm the diagnostic package")
    try:
        transcript = checked_adb(adb, serial, "shell", "am", "instrument", "-w",
                                 f"{PACKAGE}/.ProviderSmoke", timeout=120)
        output.write_text(transcript + "\n", encoding="utf-8")
        verify(transcript)
    finally:
        if checked_adb(adb, serial, "uninstall", PACKAGE, timeout=45) != "Success":
            raise ValueError("Failed to remove diagnostic package from disposable emulator")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb", default="adb")
    parser.add_argument("--serial", required=True)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--expected-sha256", required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    try:
        run(args.adb, args.serial, args.apk, args.expected_sha256, args.output)
    except (OSError, ValueError, subprocess.SubprocessError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        return 1
    print("PASS: probe runtime verified and diagnostic package removed")
    return 0


if __name__ == "__main__":
    sys.exit(main())
