"""Fail-closed identity check for the isolated single-ABI Room instrumentation APK."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import zipfile

from stage_provider import ABIS

MEMBER = "lib/x86_64/libsqlcipher.so"


def verify(apk, native, evidence, *, abi="x86_64"):
    if abi not in ABIS:
        raise ValueError("Unexpected native ABI selection")
    member = f"lib/{abi}/libsqlcipher.so"
    expected = hashlib.sha256(native.read_bytes()).hexdigest()
    with zipfile.ZipFile(apk) as archive:
        names = archive.namelist()
        if len(names) != len(set(names)) or archive.testzip() is not None:
            raise ValueError("Invalid or duplicate APK members")
        providers = [n for n in names if re.search(r"(^|/)libsqlcipher[^/]*\.so$", n, re.I)]
        if providers != [member]:
            raise ValueError("Unexpected SQLCipher native inventory")
        actual = hashlib.sha256(archive.read(member)).hexdigest()
        if actual != expected:
            raise ValueError("Packaged native provider digest mismatch")
    report = {"scope": "synthetic-test-only", "member": member,
              "native_sha256": actual, "apk_sha256": hashlib.sha256(apk.read_bytes()).hexdigest()}
    with evidence.open("x", encoding="utf-8") as output:
        json.dump(report, output, indent=2, sort_keys=True)
        output.write("\n")
    return report


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for name in ("apk", "native", "evidence"):
        parser.add_argument("--" + name, required=True, type=Path)
    parser.add_argument("--abi", choices=ABIS, default="x86_64")
    args = parser.parse_args()
    print(json.dumps(verify(args.apk, args.native, args.evidence, abi=args.abi), sort_keys=True))
