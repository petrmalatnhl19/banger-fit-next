import unittest
import xml.etree.ElementTree as ET

from preview_evidence import NAME, QA, REQUIRED, review


class PreviewEvidenceTest(unittest.TestCase):
    def setUp(self):
        self.manifest = ET.Element("manifest", package=QA)
        self.report = ET.Element("testsuites", tests="10", errors="0", skipped="0", failures="0")
        self.suite = ET.SubElement(self.report, "testsuite", self.report.attrib)
        for suite, names in REQUIRED.items():
            for name in names:
                ET.SubElement(self.suite, "testcase", classname="cz.banger.fit.next." + suite, name=name)

    def test_complete(self):
        self.assertEqual(review(self.manifest, self.report), 10)

    def test_wrong_package(self):
        self.manifest.set("package", QA + ".dev")
        self.assertRaises(ValueError, review, self.manifest, self.report)

    def test_network_permission(self):
        for tag in ("uses-permission", "uses-permission-sdk-23"):
            manifest = ET.Element("manifest", package=QA)
            ET.SubElement(manifest, tag, {NAME: "android.permission.INTERNET"})
            self.assertRaises(ValueError, review, manifest, self.report)

    def test_missing_case_with_unchanged_total(self):
        self.suite[0].set("name", "unrelated")
        self.assertRaises(ValueError, review, self.manifest, self.report)

    def test_count_mismatch(self):
        self.report.set("tests", "11")
        self.assertRaises(ValueError, review, self.manifest, self.report)

    def test_skip_even_with_zero_summary(self):
        ET.SubElement(self.suite[0], "skipped")
        self.assertRaises(ValueError, review, self.manifest, self.report)

    def test_failed_suite(self):
        self.suite.set("failures", "1")
        self.assertRaises(ValueError, review, self.manifest, self.report)
