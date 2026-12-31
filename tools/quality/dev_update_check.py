"""Check a candidate against DEV 4.0 (#239) or explicitly selected QA 4.6 (#249)."""
import argparse
import os
from pathlib import Path
import re
import subprocess

PACKAGE = "cz.banger.fit.next.dev"
VERSION = 1
CERT = "7e292845b6ecf9d4d30731330fe5ed0a26a86578d07d5775f2d722da8b3f5abc"
QA_CERT = "ad5965867283ffbcd5bfc347eb085ff5ab5b8299c94dfda999f4c96bc9019119"
BASELINES = {
    "dev": (PACKAGE, VERSION, CERT, "DEV 4.0"),
    "qa": ("cz.banger.fit.next.qa", 1, QA_CERT, "QA 4.6"),
}


def check(badging, signature, *, baseline="dev"):
    if baseline not in BASELINES:
        raise ValueError("Unknown update baseline")
    package, version, cert, label = BASELINES[baseline]
    packages = re.findall(r"^package: name='([^']+)' versionCode='([0-9]+)'", badging, re.M)
    if len(packages) != 1 or packages[0][0] != package:
        raise ValueError(f"Unexpected or missing package for {label}")
    if int(packages[0][1]) < version:
        raise ValueError(f"Older than {label}")
    if re.findall(r"^Number of signers: (.*)$", signature, re.M) != ["1"]:
        raise ValueError("Expected one signer")
    if baseline == "qa":
        verified = re.findall(r"^Verified using v2 scheme \(APK Signature Scheme v2\): (.*)$", signature, re.M)
        if verified != ["true"]:
            raise ValueError("QA requires a verified APK v2 signature")
    digests = re.findall(r"^.+ certificate SHA-256 digest: (.*)$", signature, re.M)
    if not digests or any(d.lower() != cert for d in digests):
        raise ValueError(f"Different or unknown certificate: do not offer as a {label} update")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("--baseline", choices=BASELINES, default="dev")
    args = parser.parse_args()
    apk = str(args.apk.resolve(strict=True))
    opts = dict(text=True, env={**os.environ, "LC_ALL": "C"})
    signature = subprocess.check_output(
        ["apksigner", "verify", "--verbose", "--print-certs", apk], **opts
    )
    badging = subprocess.check_output(["aapt", "dump", "badging", apk], **opts)
    try:
        check(badging, signature, baseline=args.baseline)
    except ValueError as error:
        raise SystemExit(str(error)) from error
    label = BASELINES[args.baseline][3]
    print(f"{label} identity checks passed. Device update test still required.")


if __name__ == "__main__":
    main()
