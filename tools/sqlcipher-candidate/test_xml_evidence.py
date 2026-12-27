"""Regression checks for the connected Android XML evidence gate."""
import importlib.util
from pathlib import Path
import tempfile
import unittest
import xml.etree.ElementTree as ET

spec = importlib.util.spec_from_file_location("evidence", Path(__file__).with_name("test_evidence.py"))
gate = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gate)


class EvidenceTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.directory = Path(temp.name)
        self.report = self.directory / "TEST-device.xml"
        matrix = {**gate.expected, "RoomJournalRepositoryTest": gate.room_names()}
        self.names = [("cz.banger.fit.data." + cls, name) for cls, names in matrix.items() for name in names]

    def write(self, names, path=None):
        root = ET.Element("testsuites", tests=str(len(names)), failures="0", errors="0", skipped="0")
        suite = ET.SubElement(root, "testsuite", **root.attrib)
        for cls, name in names:
            ET.SubElement(suite, "testcase", classname=cls, name=name)
        ET.ElementTree(root).write(path or self.report)
        return root

    def reject(self):
        with self.assertRaises(ValueError):
            gate.verify_directory(self.directory)

    def test_complete(self):
        self.write(self.names)
        gate.verify_directory(self.directory)

    def test_absent_and_empty(self):
        self.reject()
        self.write([])
        self.reject()

    def test_split_reports(self):
        self.write(self.names[:-1])
        self.write(self.names[-1:], self.directory / "TEST-other.xml")
        self.reject()

    def test_duplicate_and_unknown(self):
        for extra in (self.names[0], ("unknown", "unknown")):
            self.write(self.names + [extra])
            self.reject()

    def test_wrong_package(self):
        self.write([("other." + self.names[0][0], self.names[0][1])] + self.names[1:])
        self.reject()

    def test_counters(self):
        for field in ("tests", "failures", "errors", "skipped"):
            for element in (".", "testsuite"):
                root = self.write(self.names)
                root.find(element).set(field, "1")
                ET.ElementTree(root).write(self.report)
                self.reject()

    def test_hidden_failures(self):
        for tag in ("failure", "error", "skipped"):
            root = self.write(self.names)
            ET.SubElement(root.find(".//testcase"), tag)
            ET.ElementTree(root).write(self.report)
            self.reject()
