"""Read-only F6.02 preflight. No installation, instrumentation or device attestation."""
import argparse
import json
import re
import subprocess

PACKAGE = "cz.banger.fit.data.f602"
# Foundation run 52377167963, APK artifact 18083972672.
DIGEST = "4a3d2d6b87c55b04664bd1d61b5a41d93b5efce4eaf059b2f222db61f33d7736"


def inspect(shell):
    path = shell("pm", "path", PACKAGE)
    match = re.fullmatch(r"package:(/data/app/[A-Za-z0-9._~+=/-]+/base\.apk)", path)
    if not match:
        raise ValueError("Expected one installed F6.02 base APK")
    apk = match[1]
    if shell("sha256sum", apk).split() != [DIGEST, apk]:
        raise ValueError("Installed APK does not match F6.02")
    abi = shell("getprop", "ro.product.cpu.abi")
    page = shell("getconf", "PAGE_SIZE")
    api = shell("getprop", "ro.build.version.sdk")
    if abi != "arm64-v8a" or page != "16384" or not re.fullmatch(r"[1-9][0-9]{1,2}", api):
        raise ValueError("Expected ARM64, 16384-byte pages and a numeric Android API")
    if any(shell("getprop", prop) not in {"", "0"} for prop in ("ro.kernel.qemu", "ro.boot.qemu")):
        raise ValueError("Emulator marker present or unknown")
    if shell("pm", "path", PACKAGE) != path:
        raise ValueError("Package path changed during inspection")
    return {"scope": "F6.02-preflight-only", "package": PACKAGE, "apk_sha256": DIGEST,
            "primary_abi": abi, "page_bytes": int(page), "api": int(api),
            "physical_device": "UNVERIFIED", "instrumentation": "NOT_RUN"}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--transport", required=True, type=int, help="transport_id from adb devices -l")
    args = parser.parse_args()
    if args.transport < 1:
        parser.error("Expected positive transport ID")

    def shell(*command):
        result = subprocess.run(["adb", "-t", str(args.transport), "shell", *command],
                                capture_output=True, text=True, timeout=30, check=True)
        return result.stdout.strip()

    try:
        report = inspect(shell)
    except UnicodeError:
        parser.exit(1, "Unreadable ADB response.\n")
    except ValueError as error:
        parser.exit(1, f"{error}\n")
    except (OSError, subprocess.SubprocessError) as error:
        parser.exit(1, f"Preflight incomplete ({type(error).__name__}). Check ADB and F6.02 requirements.\n")
    print(json.dumps(report, sort_keys=True))


if __name__ == "__main__":
    main()
