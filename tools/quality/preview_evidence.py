"""Review exported Foundation reports. This does not run the QA app on a device."""
import argparse
from collections import Counter
import xml.etree.ElementTree as ET

QA = "cz.banger.fit.next.qa"
NAME = "{http://schemas.android.com/apk/res/android}name"
REQUIRED = {
    "FoundationSmokeTest": (
        "systemBarsFollowAppAppearance", "appearanceSelectionIsExclusiveAcrossNavigation",
        "sampleJournalAddsRemovesAndResets", "restDialogLeavesTheJournalEmpty",
        "journalSummaryTracksRemovalUntilEmpty",
    ),
    "LargeTextChoicesTest": (
        "bothChoicesOpenAtDoubleFontScale", "walkAtDoubleFontScale",
        "runAtDoubleFontScale", "exerciseAtDoubleFontScale",
        "lastActivityCanBeSelectedAndAddedAtDoubleFontScale",
    ),
}


def review(manifest, report):
    if manifest.tag != "manifest" or manifest.get("package") != QA:
        raise ValueError("Expected the QA manifest")
    for item in manifest:
        if item.tag.startswith("uses-permission") and item.get(NAME) != (
            QA + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        ):
            raise ValueError("Unexpected permission: " + str(item.get(NAME)))
    if report.tag != "testsuites" or not report.findall("testsuite"):
        raise ValueError("Missing test suites")
    for group in [report, *report.iter("testsuite")]:
        if any(group.get(k) != "0" for k in ("failures", "errors", "skipped")):
            raise ValueError("Missing or nonzero failure, error or skip count")
        if group.get("tests") != str(len(group.findall(".//testcase"))):
            raise ValueError("Incorrect test count")
    if any(node.tag in {"failure", "error", "skipped"} for node in report.iter()):
        raise ValueError("Unsuccessful test case")
    seen = Counter((c.get("classname"), c.get("name")) for c in report.iter("testcase"))
    for suite, names in REQUIRED.items():
        for name in names:
            if seen["cz.banger.fit.next." + suite, name] != 1:
                raise ValueError("Missing or duplicate test: " + name)
    return sum(seen.values())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("manifest")
    parser.add_argument("report")
    args = parser.parse_args()
    count = review(ET.parse(args.manifest).getroot(), ET.parse(args.report).getroot())
    print(f"QA permission policy and {count} emulator results checked. Phone verification separate.")
