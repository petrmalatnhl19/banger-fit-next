"""Stage a test-only AAR, never publish or replace the vendor Maven artifact."""
import argparse
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
VENDOR_SHA = "a3e7a7b853436fb00114b27e3e61724b1fe8dc67a03cdc24f62047d235839615"
ABIS = ("x86_64", "arm64-v8a")
AAR_NAME = "sqlcipher-openssl-room-study.aar"


def digest(data):
    return hashlib.sha256(data).hexdigest()


def members(archive):
    names = archive.namelist()
    if len(names) != len(set(names)) or archive.testzip() is not None:
        raise ValueError("Invalid or duplicate archive members")
    return names


def validate_archive(vendor, candidate, native):
    with zipfile.ZipFile(vendor) as src, zipfile.ZipFile(candidate) as dst:
        expected = {n for n in members(src) if not n.startswith("jni/")}
        expected |= {f"jni/{abi}/libsqlcipher.so" for abi in native}
        if set(members(dst)) != expected or "classes.jar" not in expected:
            raise ValueError("Unexpected replacement AAR inventory")
        for name in expected:
            if name.startswith("jni/"):
                abi = name.split("/")[1]
                data = native[abi]
            else:
                data = src.read(name)
            if dst.read(name) != data:
                raise ValueError(f"Replacement AAR member mismatch: {name}")


def write_archive(vendor, output, native):
    if not native or not set(native) <= set(ABIS):
        raise ValueError("Unexpected native ABI selection")
    with zipfile.ZipFile(vendor) as src, zipfile.ZipFile(output, "x") as dst:
        members(src)
        for item in src.infolist():
            if not item.filename.startswith("jni/"):
                dst.writestr(item, src.read(item))
        for abi in ABIS:
            if abi in native:
                info = zipfile.ZipInfo(f"jni/{abi}/libsqlcipher.so")
                info.compress_type = zipfile.ZIP_DEFLATED
                info.external_attr = 0o100644 << 16
                dst.writestr(info, native[abi])
    validate_archive(vendor, output, native)


def verified_native(work, abi):
    work = work.resolve()
    subprocess.run([sys.executable, "-I", str(ROOT / "verify_native_study.py"), str(work), abi], check=True)
    expected = subprocess.check_output([
        sys.executable, "-I", str(ROOT / "android-smoke/verify_native_input.py"), str(work), abi
    ], text=True).strip()
    data = (work / "out" / "libs" / abi / "libsqlcipher.so").read_bytes()
    if digest(data) != expected:
        raise ValueError("Native input changed after verification")
    return data


def stage(vendor, output, builds):
    if not vendor.is_file() or vendor.is_symlink() or digest(vendor.read_bytes()) != VENDOR_SHA:
        raise ValueError("Vendor AAR identity mismatch")
    if not builds or not set(builds) <= set(ABIS):
        raise ValueError("Unexpected ABI selection")
    native = {abi: verified_native(path, abi) for abi, path in builds.items()}
    output.mkdir(mode=0o700, parents=False, exist_ok=False)
    path = output / AAR_NAME
    write_archive(vendor, path, native)
    if digest(vendor.read_bytes()) != VENDOR_SHA:
        raise ValueError("Vendor AAR changed during staging")
    evidence = {"scope": "synthetic-test-only", "vendor_aar_sha256": VENDOR_SHA,
                "aar_sha256": digest(path.read_bytes()),
                "native_sha256": {abi: digest(data) for abi, data in native.items()}}
    (output / "provider-evidence.json").write_text(json.dumps(evidence, sort_keys=True, indent=2) + "\n")
    print(json.dumps(evidence, sort_keys=True))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--vendor", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--x86", type=Path)
    parser.add_argument("--arm64", type=Path)
    args = parser.parse_args()
    try:
        builds = {abi: path for abi, path in zip(ABIS, (args.x86, args.arm64)) if path is not None}
        stage(args.vendor, args.output, builds)
    except (OSError, ValueError, zipfile.BadZipFile, subprocess.CalledProcessError) as error:
        sys.exit(f"BLOCKED: {error}")
