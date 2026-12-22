"""Build a private, disposable Gradle metadata repository for a single-ABI Room study."""
import argparse
import copy
import hashlib
import json
from pathlib import Path
import sys

from stage_provider import ABIS, AAR_NAME, VENDOR_SHA, digest, stage

MODULE_SHA = "7634ae62e88890e7d1050c32f8b696e13138981414900c32141efe471d13d8d7"
GROUP = "local.synthetic"
MODULE = "sqlcipher-openssl-room-study"
VERSION = "4.22.0-study.1"
COORDINATE = f"{GROUP}:{MODULE}:{VERSION}"
STEM = f"{MODULE}-{VERSION}"


def replacement_module(raw, aar):
    if digest(raw) != MODULE_SHA:
        raise ValueError("Vendor Gradle metadata identity mismatch")
    original = json.loads(raw)
    if original["formatVersion"] != "1.1":
        raise ValueError("Unexpected metadata format")
    component = original["component"]
    if (component["group"], component["module"], component["version"]) != (
        "net.zetetic", "sqlcipher-android", "4.22.0"
    ):
        raise ValueError("Unexpected vendor coordinate")
    variants = [v for v in original["variants"] if v["attributes"]["org.gradle.category"] == "library"]
    if {v["attributes"]["org.gradle.usage"] for v in variants} != {"java-api", "java-runtime"} or len(variants) != 2:
        raise ValueError("Expected exactly two library variants")
    result = copy.deepcopy(original)
    result.pop("createdBy", None)  # Do not attribute generated metadata to the vendor toolchain.
    result["component"].update(group=GROUP, module=MODULE, version=VERSION)
    result["variants"] = copy.deepcopy(variants)
    for variant in result["variants"]:
        files = variant["files"]
        if len(files) != 1 or files[0]["sha256"] != VENDOR_SHA:
            raise ValueError("Vendor library variant points at an unexpected artifact")
        variant["files"] = [{"name": STEM + ".aar", "url": STEM + ".aar", "size": len(aar),
                             "sha256": digest(aar), "sha512": hashlib.sha512(aar).hexdigest()}]
    # Gradle requires formatVersion to be the first top-level property.
    ordered = {"formatVersion": result.pop("formatVersion"), **result}
    return (json.dumps(ordered, indent=2) + "\n").encode()


def build_repository(vendor, vendor_module, native, output, *, abi="x86_64"):
    if abi not in ABIS:
        raise ValueError("Unexpected native ABI selection")
    raw = vendor_module.read_bytes()
    if digest(raw) != MODULE_SHA:
        raise ValueError("Vendor Gradle metadata identity mismatch")
    output.mkdir(mode=0o700, parents=False, exist_ok=False)
    staged = output / "staged"
    stage(vendor, staged, {abi: native})
    aar = (staged / AAR_NAME).read_bytes()
    module = replacement_module(raw, aar)
    repo = output / "maven" / GROUP.replace(".", "/") / MODULE / VERSION
    repo.mkdir(parents=True, exist_ok=False)
    (repo / (STEM + ".aar")).write_bytes(aar)
    (repo / (STEM + ".module")).write_bytes(module)
    pins = {STEM + ".aar": digest(aar), STEM + ".module": digest(module)}
    evidence = {"coordinate": COORDINATE, "scope": "synthetic-test-only", "abi": abi,
                "vendor_module_sha256": MODULE_SHA, "pins": pins}
    (output / "repository-evidence.json").write_text(json.dumps(evidence, sort_keys=True, indent=2) + "\n")
    print(json.dumps(evidence, sort_keys=True))


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    for name in ("vendor", "vendor-module", "output"):
        p.add_argument("--" + name, type=Path, required=True)
    native = p.add_mutually_exclusive_group(required=True)
    native.add_argument("--x86", type=Path)
    native.add_argument("--arm64", type=Path)
    args = p.parse_args()
    try:
        build_repository(args.vendor, args.vendor_module, args.arm64 or args.x86, args.output,
                         abi="arm64-v8a" if args.arm64 else "x86_64")
    except (OSError, ValueError, KeyError) as error:
        sys.exit(f"BLOCKED: {error}")
