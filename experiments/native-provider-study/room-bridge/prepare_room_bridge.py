"""Opt-in staging for a disposable synthetic Room checkout, not a shipping build."""
import argparse
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import xml.etree.ElementTree as ET

from stage_provider import ABIS
from stage_test_repository import build_repository, GROUP, MODULE, VERSION, COORDINATE, STEM

SETTINGS_SHA = "3ab691f869115bc82c94ed150611b931c371f4ed9b4bafe60346c520c2f134f7"
BUILD_SHA = "f8c62bdd6da78f7b228440803cd76e17e7ffc182e1b99b8536c009758c41283f"
BASE_SHA = "f387e19f84c17b15514e402b6448428dc7ea026799028279dc8d4d10539897bb"
NS = "https://schema.gradle.org/dependency-verification"
Q = "{" + NS + "}"
LOCAL_DIR = ".provider-study-repository"
VENDOR_LINE = '    androidTestImplementation("net.zetetic:sqlcipher-android:4.22.0")'
ANCHOR = "    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)\n    repositories {\n"
REPO_BLOCK = '''        exclusiveContent {
            forRepository {
                maven {
                    url = uri(rootDir.resolve(".provider-study-repository/maven"))
                    metadataSources { gradleMetadata() }
                }
            }
            filter { includeVersion("local.synthetic", "sqlcipher-openssl-room-study", "4.22.0-study.1") }
        }
'''


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def check_baseline(root):
    for path, digest in (("settings.gradle.kts", SETTINGS_SHA), ("core/data/build.gradle.kts", BUILD_SHA),
                         ("gradle/verification-metadata.xml", BASE_SHA)):
        if sha(root / path) != digest:
            raise ValueError(f"Unexpected pristine checkout: {path}")
    if (root / LOCAL_DIR).exists():
        raise ValueError("Study repository already exists")


def add_pins(metadata, pins):
    if set(pins) != {STEM + ".aar", STEM + ".module"}:
        raise ValueError("Unexpected generated artifact set")
    ET.register_namespace("", NS)
    ET.register_namespace("xsi", "http://www.w3.org/2001/XMLSchema-instance")
    tree = ET.parse(metadata)
    components = tree.getroot().find(Q + "components")
    if components is None or any(c.get("group") == GROUP for c in components):
        raise ValueError("Unexpected verification metadata components")
    component = ET.SubElement(components, Q + "component", {"group": GROUP, "name": MODULE, "version": VERSION})
    for name, value in sorted(pins.items()):
        if len(value) != 64 or any(c not in "0123456789abcdef" for c in value):
            raise ValueError("Invalid generated digest")
        artifact = ET.SubElement(component, Q + "artifact", {"name": name})
        ET.SubElement(artifact, Q + "sha256", {"value": value, "origin": "Verified synthetic local study only"})
    tree.write(metadata, encoding="utf-8", xml_declaration=True)


def prepare(root, vendor, vendor_module, native, evidence, *, abi="x86_64"):
    if abi not in ABIS:
        raise ValueError("Unexpected native ABI selection")
    root, evidence = root.resolve(), evidence.resolve()
    check_baseline(root)
    if evidence.exists():
        raise ValueError("Evidence directory must be new")
    repo = root / LOCAL_DIR
    build_repository(vendor.resolve(), vendor_module.resolve(), native.resolve(), repo, abi=abi)
    details = json.loads((repo / "repository-evidence.json").read_text())
    if (details["coordinate"] != COORDINATE or details["scope"] != "synthetic-test-only"
            or details["abi"] != abi):
        raise ValueError("Unexpected generated repository identity")
    base = repo / "maven" / GROUP.replace(".", "/") / MODULE / VERSION
    pins = details["pins"]
    if pins != {p.name: sha(p) for p in base.iterdir()}:
        raise ValueError("Generated repository contents changed")
    # Reuse original fixture staging and its reviewed ten-artifact metadata delta.
    subprocess.run([sys.executable, str(root / "tools/sqlcipher-candidate/prepare_test.py"), str(evidence)],
                   cwd=root, check=True)
    metadata = root / "gradle/verification-metadata.xml"
    before = evidence / "vendor-stage-verification.xml"
    before.write_bytes(metadata.read_bytes())
    sys.path.insert(0, str(root / "tools/room-candidate"))
    from review_delta import compare
    add_pins(metadata, pins)
    delta = compare(before, metadata)
    actual = {(r["group"], r["module"], r["version"], r["artifact"], tuple(r["sha256"])) for r in delta}
    expected = {(GROUP, MODULE, VERSION, name, (value,)) for name, value in pins.items()}
    if actual != expected:
        raise ValueError("Unexpected verification metadata delta")
    settings = root / "settings.gradle.kts"
    text = settings.read_text()
    if text.count(ANCHOR) != 1:
        raise ValueError("Repository anchor mismatch")
    settings.write_text(text.replace(ANCHOR, ANCHOR + REPO_BLOCK))
    build = root / "core/data/build.gradle.kts"
    text = build.read_text()
    if text.count(VENDOR_LINE) != 1:
        raise ValueError("Test dependency anchor mismatch")
    replacement = f'    androidTestImplementation("{COORDINATE}")'
    build.write_text(text.replace(VENDOR_LINE, replacement))
    fixture = root / "core/data/src/androidTest/java/cz/banger/fit/data/EncryptedJournalCandidateTest.kt"
    if abi == "x86_64":
        shared = fixture.parent / "recoveryshared"
        for name in ("InitialProfile.kt", "DirectoryFixture.kt"):
            source = root / "experiments/native-provider-study/recovery-startup-kotlin" / name
            with (shared / name).open("x", encoding="utf-8") as target:
                target.write("package cz.banger.fit.data.recoveryshared\n\n" + source.read_text(encoding="utf-8"))
        for name in ("JournalInventoryCandidateTest.kt", "JournalRepositoryAccessTest.kt", "InitialReservationTest.kt"):
            source = root / "tools/sqlcipher-candidate/fixtures" / name
            with fixture.with_name(name).open("xb") as target:
                target.write(source.read_bytes())
    text = fixture.read_text()
    anchor = '                assertEquals("3.55.0", sqlite)\n'
    if text.count(anchor) != 1:
        raise ValueError("Provider assertion anchor mismatch")
    fixture.write_text(text.replace(anchor, anchor +
        '                assertEquals("openssl", provider)\n'
        '                assertEquals("OpenSSL 3.5.10 1 Dec 2026", providerVersion)\n'))
    (evidence / "provider-repository.json").write_text(json.dumps(details, indent=2, sort_keys=True) + "\n")
    print("PASS: disposable Room test staging; Gradle resolution and runtime have not run")


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    for name in ("disposable-checkout", "vendor", "vendor-module", "evidence"):
        p.add_argument("--" + name, required=True, type=Path)
    native = p.add_mutually_exclusive_group(required=True)
    native.add_argument("--x86", type=Path)
    native.add_argument("--arm64", type=Path)
    args = p.parse_args()
    prepare(args.disposable_checkout, args.vendor, args.vendor_module, args.arm64 or args.x86, args.evidence,
            abi="arm64-v8a" if args.arm64 else "x86_64")
