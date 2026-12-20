"""Require positive execution evidence from all required synthetic Android Room tests."""
from pathlib import Path
import xml.etree.ElementTree as ET

root = Path("core/data/build/outputs/androidTest-results/connected")
expected = {
    "survivesCloseAndReopen",
    "duplicateOrderingAndDelete",
    "emptyDatabase",
    "invalidRowsRejectedByRepository",
    "failedTransactionRollsBack",
}
passed = set()
reports = list(root.rglob("TEST-*.xml"))
if not reports:
    raise SystemExit("No Android test result files")
for report in reports:
    for case in ET.parse(report).getroot().iter("testcase"):
        if any(case.find(tag) is not None for tag in ("failure", "error", "skipped")):
            raise SystemExit("Room Android test failed or skipped")
        if case.get("classname", "").endswith(".RoomJournalRepositoryTest"):
            passed.add(case.get("name", "").split("[")[0])
if not expected <= passed:
    raise SystemExit(f"Missing Room Android tests: {expected - passed}")
print(f"Room Android persistence tests executed successfully: {len(expected)}")
