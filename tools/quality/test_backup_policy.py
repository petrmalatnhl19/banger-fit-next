"""Verify explicit source backup policy; packaged resources require separate validation."""
import unittest
from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2] / "app/src/main"
A = "{http://schemas.android.com/apk/res/android}"
DOMAINS = {
    "root", "file", "database", "sharedpref", "external",
    "device_root", "device_file", "device_database", "device_sharedpref",
}


class BackupPolicyTest(unittest.TestCase):
    def assert_exclusions(self, node):
        self.assertEqual(len(node), len(DOMAINS))
        self.assertEqual({child.get("domain") for child in node}, DOMAINS)
        for child in node:
            self.assertEqual(child.tag, "exclude")
            self.assertEqual(child.get("path"), ".")
            self.assertEqual(set(child.attrib), {"domain", "path"})

    def test_manifest_binds_rules(self):
        app = ET.parse(ROOT / "AndroidManifest.xml").getroot().find("application")
        self.assertEqual(app.get(A + "allowBackup"), "false")
        self.assertEqual(app.get(A + "fullBackupContent"), "@xml/backup_rules")
        self.assertEqual(app.get(A + "dataExtractionRules"), "@xml/data_extraction_rules")

    def test_legacy_backup_exclusions(self):
        root = ET.parse(ROOT / "res/xml/backup_rules.xml").getroot()
        self.assertEqual(root.tag, "full-backup-content")
        self.assert_exclusions(root)

    def test_cloud_and_device_transfer_exclusions(self):
        root = ET.parse(ROOT / "res/xml/data_extraction_rules.xml").getroot()
        self.assertEqual(root.tag, "data-extraction-rules")
        self.assertEqual([child.tag for child in root], ["cloud-backup", "device-transfer"])
        for child in root:
            self.assert_exclusions(child)
