import unittest
import xml.etree.ElementTree as ET
from apk_backup_check import A, resource_path, validate


class BackupResourceTest(unittest.TestCase):
    def setUp(self):
        self.table = "resource 0x7f0b0000 xml/backup_rules\n  () (file) res/Qq.xml type=XML\n"

    def test_default_path(self):
        self.assertEqual(resource_path(self.table, "backup_rules"), "/res/Qq.xml")

    def test_additional_configuration_requires_review(self):
        for line in ("(v31) (file) res/xml-v31/other.xml type=XML", "(cs) @0x7f0b0001"):
            with self.subTest(line=line), self.assertRaises(ValueError):
                resource_path(self.table + "  " + line + "\n", "backup_rules")

    def test_ambiguous_path(self):
        for value in ("res/../other.xml", "res//other.xml", "res/./other.xml", "res/file.bin"):
            with self.subTest(value=value), self.assertRaises(ValueError):
                resource_path(self.table.replace("res/Qq.xml", value), "backup_rules")


class BackupContentTest(unittest.TestCase):
    def setUp(self):
        self.manifest = ET.Element("manifest")
        ET.SubElement(self.manifest, "application", {
            A + "allowBackup": "false",
            A + "fullBackupContent": "@xml/backup_rules",
            A + "dataExtractionRules": "@xml/data_extraction_rules",
        })
        self.legacy = ET.Element("full-backup-content")
        self.modern = ET.Element("data-extraction-rules")
        self.sections = [self.legacy, ET.SubElement(self.modern, "cloud-backup"),
                         ET.SubElement(self.modern, "device-transfer")]
        for section in self.sections:
            for domain in ("root", "file", "database", "sharedpref", "external",
                           "device_root", "device_file", "device_database", "device_sharedpref"):
                ET.SubElement(section, "exclude", domain=domain, path=".")

    def valid(self):
        return validate(self.manifest, self.legacy, self.modern, "")

    def test_complete_exclusions(self):
        self.assertTrue(self.valid())

    def test_narrowed_exclusion_in_each_domain(self):
        for section in self.sections:
            for rule in section:
                with self.subTest(section=section.tag, domain=rule.get("domain")):
                    rule.set("path", "partial")
                    self.assertFalse(self.valid())
                    rule.set("path", ".")

    def test_nested_include(self):
        for section in self.sections:
            with self.subTest(section=section.tag):
                nested = ET.SubElement(section[0], "include", domain="database", path=".")
                accepted = self.valid()
                section[0].remove(nested)
                self.assertFalse(accepted)

    def test_unreviewed_attributes(self):
        for node in [self.modern] + self.sections:
            with self.subTest(node=node.tag):
                node.set("unexpected", "true")
                accepted = self.valid()
                del node.attrib["unexpected"]
                self.assertFalse(accepted)
