import unittest
from apk_backup_check import resource_path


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
