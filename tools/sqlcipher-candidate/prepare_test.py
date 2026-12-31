"""Stage verified candidate in the disposable CI checkout; never commit production changes."""
import csv
import hashlib
import shutil
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "room-candidate"))
from review_delta import compare

NS = "https://schema.gradle.org/dependency-verification"
Q = "{" + NS + "}"
BASE_HASH = "f387e19f84c17b15514e402b6448428dc7ea026799028279dc8d4d10539897bb"

def main():
    metadata = Path("gradle/verification-metadata.xml")
    if hashlib.sha256(metadata.read_bytes()).hexdigest() != BASE_HASH:
        raise ValueError("Unexpected baseline verification metadata")
    ledger = Path("docs/audits/07d/run75-test-reviewed.tsv")
    with ledger.open(encoding="utf-8", newline="") as stream:
        rows = list(csv.DictReader(stream, delimiter="\t"))
    backup = Path(sys.argv[1]) / "baseline-verification.xml"
    backup.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(metadata, backup)
    ET.register_namespace("", NS)
    ET.register_namespace("xsi", "http://www.w3.org/2001/XMLSchema-instance")
    tree = ET.parse(metadata)
    components = tree.getroot().find(Q + "components")
    assert components is not None
    for row in rows:
        attrs = {k: row[k] for k in ("group", "version")}
        attrs["name"] = row["module"]
        matches = [e for e in components.findall(Q + "component")
                   if all(e.get(k) == v for k, v in attrs.items())]
        if len(matches) > 1:
            raise ValueError("Duplicate baseline component")
        component = matches[0] if matches else ET.SubElement(components, Q + "component", attrs)
        if any(e.get("name") == row["artifact"] for e in component.findall(Q + "artifact")):
            raise ValueError("Candidate artifact already approved")
        artifact = ET.SubElement(component, Q + "artifact", {"name": row["artifact"]})
        ET.SubElement(artifact, Q + "sha256", {"value": row["candidate_sha256"],
                      "origin": "Run 75 publisher match; CI synthetic test only"})
    tree.write(metadata, encoding="utf-8", xml_declaration=True)
    delta = compare(backup, metadata)
    expected = {(r["group"], r["module"], r["version"], r["artifact"], r["candidate_sha256"]) for r in rows}
    actual = {(r["group"], r["module"], r["version"], r["artifact"], r["sha256"][0]) for r in delta}
    if len(rows) != 10 or len(delta) != 10 or actual != expected:
        raise ValueError("Unexpected verification metadata changes")

    build_path = Path("core/data/build.gradle.kts")
    build = build_path.read_text()
    anchor = "    androidTestImplementation(libs.coroutines.android)"
    assert build.count(anchor) == 1 and "sqlcipher-android" not in build
    build_path.write_text(build.replace(anchor, anchor +
        '\n    androidTestImplementation("net.zetetic:sqlcipher-android:4.22.0")'), encoding="utf-8")
    for name in (
        "EncryptedJournalCandidateTest.kt",
        "KeystoreEnvelopeCandidateTest.kt",
        "KeyLifecycleDecisionCandidateTest.kt",
        "JournalKeyLifecycleCandidate.kt",
        "KeyLifecycleCoordinatorCandidateTest.kt",
        "JournalExclusiveLockCandidate.kt",
        "JournalExclusiveLockCandidateTest.kt",
        "JournalInventoryCandidate.kt",
        "JournalCrossProcessCandidateTest.kt",
        "JournalFileStateCandidate.kt",
        "JournalFileStateCandidateTest.kt",
        "JournalInitializationMarkerCandidate.kt",
        "JournalInitializationMarkerCandidateTest.kt",
        "JournalEnvelopeStoreCandidate.kt",
        "JournalWrappedKeyCandidate.kt",
        "JournalEnvelopeStoreCandidateTest.kt",
        "JournalReadOnlyPreflightCandidate.kt",
        "JournalExistingOpenFactoryCandidate.kt",
        "JournalIntegratedBackendCandidate.kt",
        "JournalIntegratedBackendCandidateTest.kt",
        "JournalTransactionAdmissionCandidate.kt",
        "JournalTransactionAdmissionCandidateTest.kt",
        "JournalGenerationSwitchCandidateTest.kt",
        "JournalFreshKeyRestoreCandidateTest.kt",
        "PortableBackupEnvelopeCandidateTest.kt",
        "JournalPeerProbeCandidate.kt",
        "BackupPickerCandidateTest.kt",
        "PickerWindowTrace.kt",
        "JournalActivePointerCandidate.kt",
        "JournalPolicyCandidate.kt",
        "JournalAuthenticationKeyCandidate.kt",
        "JournalAuthenticationCandidate.kt",
        "JournalAuthenticationKeyCandidateTest.kt",
        "JournalPersistentCandidate.kt",
        "JournalPersistentCandidateTest.kt",
    ):
        source = Path("tools/sqlcipher-candidate/fixtures") / name
        target = Path("core/data/src/androidTest/java/cz/banger/fit/data") / name
        if target.exists():
            raise ValueError("Test fixture target already exists")
        if any(len(line) > 120 for line in source.read_text(encoding="utf-8").splitlines()):
            raise ValueError(f"Fixture exceeds line length limit: {name}")
        shutil.copyfile(source, target)
    # Reuse the canonical host implementation, isolated from Android fixture names.
    shared = Path("core/data/src/androidTest/java/cz/banger/fit/data/recoveryshared")
    shared.mkdir(exist_ok=False)
    for name in (
        "RecoveryClassifier.kt", "KeyLifecycle.kt", "TransactionEvidence.kt",
        "JournalRecord.kt", "JournalCodec.kt", "JournalAuthenticator.kt",
        "JournalFileStore.kt", "JournalAnchor.kt", "VerifiedGenerationResolver.kt",
    ):
        original = (Path("experiments/native-provider-study/recovery-startup-kotlin") / name).read_text(
            encoding="utf-8"
        )
        if any(line.strip().startswith("package ") for line in original.splitlines()):
            raise ValueError(f"Unexpected package in shared recovery source: {name}")
        (shared / name).write_text("package cz.banger.fit.data.recoveryshared\n\n" + original, encoding="utf-8")
    # A non-exported disposable debug service is needed to exercise real OS process death.
    debug = Path("core/data/src/debug")
    peer = debug / "java/cz/banger/fit/data/JournalLockProbeService.kt"
    manifest = debug / "AndroidManifest.xml"
    if peer.exists() or manifest.exists():
        raise ValueError("Unexpected pre-existing debug process fixture")
    source = Path("tools/sqlcipher-candidate/fixtures/JournalLockProbeService.kt")
    if any(len(line) > 120 for line in source.read_text(encoding="utf-8").splitlines()):
        raise ValueError("Peer fixture exceeds line length limit")
    peer.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, peer)
    # Same candidate marker and file-state code, isolated package to avoid duplicate test classes.
    peer_package = peer.parent / "peer"
    peer_package.mkdir(exist_ok=False)
    for name in (
        "JournalKeyLifecycleCandidate.kt",
        "JournalFileStateCandidate.kt",
        "JournalInitializationMarkerCandidate.kt",
        "JournalEnvelopeStoreCandidate.kt",
        "JournalWrappedKeyCandidate.kt",
        "JournalActivePointerCandidate.kt",
        "JournalPolicyCandidate.kt",
    ):
        original = (Path("tools/sqlcipher-candidate/fixtures") / name).read_text(encoding="utf-8")
        relocated = original.replace("cz.banger.fit.data", "cz.banger.fit.data.peer")
        if any(len(line) > 120 for line in relocated.splitlines()):
            raise ValueError(f"Relocated peer fixture exceeds line length limit: {name}")
        (peer_package / name).write_text(relocated, encoding="utf-8")
    # Stage canonical recovery sources for the independent debug process.
    peer_shared = peer_package / "recoveryshared"
    peer_shared.mkdir(exist_ok=False)
    for source in sorted(shared.glob("*.kt")):
        relocated = source.read_text(encoding="utf-8").replace(
            "package cz.banger.fit.data.recoveryshared",
            "package cz.banger.fit.data.peer.recoveryshared",
            1,
        )
        if any(len(line) > 120 for line in relocated.splitlines()):
            raise ValueError(f"Relocated recovery source exceeds line length: {source.name}")
        (peer_shared / source.name).write_text(relocated, encoding="utf-8")
    name = "JournalAuthenticationKeyCandidate.kt"
    original = (Path("tools/sqlcipher-candidate/fixtures") / name).read_text(encoding="utf-8")
    relocated = original.replace("package cz.banger.fit.data", "package cz.banger.fit.data.peer", 1)
    if any(len(line) > 120 for line in relocated.splitlines()):
        raise ValueError(f"Relocated peer fixture exceeds line length limit: {name}")
    (peer_package / name).write_text(relocated, encoding="utf-8")
    manifest.write_text(
        '<manifest xmlns:android="http://schemas.android.com/apk/res/android">\n'
        '  <application>\n'
        '    <activity android:name="cz.banger.fit.data.SyntheticPickerActivity" android:exported="false" />\n'
        '    <provider android:name="cz.banger.fit.data.SyntheticTransferProvider"\n'
        '        android:authorities="${applicationId}.synthetic.transfer"\n'
        '        android:exported="false" android:process=":transfer_probe" />\n'
        '    <service android:name="cz.banger.fit.data.JournalLockProbeService"\n'
        '        android:exported="false" android:process=":journal_probe" />\n'
        '  </application>\n'
        '</manifest>\n',
        encoding="utf-8",
    )
    print("Staged ten reviewed artifacts, synthetic tests and a non-exported debug-only peer process.")

if __name__ == "__main__":
    main()
