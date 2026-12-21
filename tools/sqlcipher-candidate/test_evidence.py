"""Require positive execution evidence from the two encrypted Room tests."""
from pathlib import Path
import xml.etree.ElementTree as ET

root = Path("core/data/build/outputs/androidTest-results/connected")
expected = {"encryptedRoundTripAndWrongKeyPreserveRecords", "nativeIdentityAndPageIntegrity"}
passed = set()
for report in root.rglob("TEST-*.xml"):
    for case in ET.parse(report).getroot().iter("testcase"):
        if not case.get("classname", "").endswith(".EncryptedJournalCandidateTest"):
            continue
        if any(case.find(tag) is not None for tag in ("failure", "error", "skipped")):
            raise SystemExit("Encrypted Room Android test failed or skipped")
        passed.add(case.get("name", "").split("[")[0])
if not expected <= passed:
    raise SystemExit(f"Missing encrypted Room tests: {expected - passed}")
print(f"Encrypted Room Android tests executed successfully: {len(expected)}")
