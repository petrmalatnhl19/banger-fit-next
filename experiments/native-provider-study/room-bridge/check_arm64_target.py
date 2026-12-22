"""Read-only preflight for an explicitly selected ARM64 16 KiB test target.

Never installs software, changes settings, roots a device, or claims test execution.
"""
import argparse
import json
from pathlib import Path
import re
import subprocess
import sys

CHECKS = (
    ("kernel_arch", ("shell", "uname", "-m"), "aarch64"),
    ("android_abi", ("shell", "getprop", "ro.product.cpu.abi"), "arm64-v8a"),
    ("boot_completed", ("shell", "getprop", "sys.boot_completed"), "1"),
    ("page_size", ("shell", "getconf", "PAGE_SIZE"), "16384"),
    ("linker_compat", ("shell", "getprop", "bionic.linker.16kb.app_compat.enabled"), "false"),
    ("package_compat_disabled", ("shell", "getprop", "pm.16kb.app_compat.disabled"), "true"),
)


def read_adb(adb, serial, command):
    # No shell interpolation, no retries, no implicit device selection.
    result = subprocess.run([adb, "-s", serial, *command], capture_output=True,
                            text=True, timeout=15, check=False)
    if result.returncode:
        # Do not expose serial, host identifiers, or arbitrary device output.
        raise ValueError(f"ADB read failed (exit {result.returncode})")
    return result.stdout.strip()


def verify(adb, serial, evidence):
    if not re.fullmatch(r"[a-zA-Z0-9][a-zA-Z0-9._:-]{0,127}", serial):
        raise ValueError("An explicit valid ADB serial is required")
    if evidence.exists():
        raise FileExistsError("Evidence must be a new file")
    values = {}
    for label, command, expected in CHECKS:
        actual = read_adb(adb, serial, command)
        if actual != expected:
            # Unknown or missing properties never count as compatibility disabled.
            raise ValueError(f"ARM64 preflight blocked: {label} not verified")
        values[label] = actual
    report = {"scope": "synthetic-test-target-preflight-only",
              "runtime_tests": "NOT_RUN", "status": "PASS", **values}
    with evidence.open("x", encoding="utf-8") as output:
        json.dump(report, output, indent=2, sort_keys=True)
        output.write("\n")
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb", default="adb")
    parser.add_argument("--serial", required=True)
    parser.add_argument("--evidence", required=True, type=Path)
    args = parser.parse_args()
    try:
        verify(args.adb, args.serial, args.evidence)
    except (OSError, ValueError, subprocess.SubprocessError) as error:
        # Subprocess timeout text may include the serial; do not print it.
        message = str(error) if isinstance(error, ValueError) else type(error).__name__
        print(f"BLOCKED: {message}", file=sys.stderr)
        return 1
    print("PASS: ARM64 16 KiB target preflight; database tests not executed")
    return 0


if __name__ == "__main__":
    sys.exit(main())
