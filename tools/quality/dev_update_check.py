"""Conservative DEV-only preflight against Visual Alpha 4.0, Foundation #239."""
import argparse
import os
from pathlib import Path
import re
import subprocess

PACKAGE = "cz.banger.fit.next.dev"
VERSION = 1
CERT = "7e292845b6ecf9d4d30731330fe5ed0a26a86578d07d5775f2d722da8b3f5abc"


def check(badging, signature):
    packages = re.findall(r"^package: name='([^']+)' versionCode='([0-9]+)'", badging, re.M)
    if len(packages) != 1 or packages[0][0] != PACKAGE:
        raise ValueError("Unexpected or missing DEV package")
    if int(packages[0][1]) < VERSION:
        raise ValueError("Older than Visual Alpha 4.0")
    if re.findall(r"^Number of signers: (.*)$", signature, re.M) != ["1"]:
        raise ValueError("Expected one signer")
    digests = re.findall(r"^.+ certificate SHA-256 digest: (.*)$", signature, re.M)
    if not digests or any(d.lower() != CERT for d in digests):
        raise ValueError("Different or unknown certificate: do not offer as a 4.0 update")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    apk = str(parser.parse_args().apk.resolve(strict=True))
    opts = dict(text=True, env={**os.environ, "LC_ALL": "C"})
    signature = subprocess.check_output(
        ["apksigner", "verify", "--verbose", "--print-certs", apk], **opts
    )
    badging = subprocess.check_output(["aapt", "dump", "badging", apk], **opts)
    try:
        check(badging, signature)
    except ValueError as error:
        raise SystemExit(str(error)) from error
    print("DEV 4.0 identity checks passed. Device update test still required.")


if __name__ == "__main__":
    main()
