"""Synthetic CLI reports only. This suite never launches Android."""
import os
from pathlib import Path
import re
import runpy
import subprocess
import sys
import tempfile
import unittest
import xml.etree.ElementTree as ET


TOOLS = Path(__file__).resolve().parents[3] / "tools/sqlcipher-candidate"
SCRIPT = TOOLS / "test_evidence.py"
CLASS = "JournalInventoryCandidateTest"


class InventoryReports(unittest.TestCase):
    def setUp(self):
        manifest = runpy.run_path(str(SCRIPT))
        matrix = dict(manifest["expected"], RoomJournalRepositoryTest=manifest["room_names"]())
        self.base = [(cls, name) for cls, names in matrix.items() for name in sorted(names)]
        self.extra = []
        for cls in (CLASS, "JournalRepositoryAccessTest"):
            source = (TOOLS / "fixtures" / (cls + ".kt")).read_text(encoding="utf-8")
            methods = re.findall(r"@Test\s+fun (\w+)", source)
            self.assertEqual(len(set(methods)), 3)
            self.extra.extend((cls, method) for method in methods)
        self.assertEqual(len(self.base), 69)
        self.full = self.base + self.extra
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.cwd = Path(tmp.name)
        self.directory = self.cwd / manifest["root"]
        self.directory.mkdir(parents=True)

    def report(self, cases, device="one", skip=False):
        root = ET.Element("testsuites", tests=str(len(cases)), errors="0", failures="0", skipped="0")
        for cls, name in cases:
            case = ET.SubElement(root, "testcase", classname="cz.banger.fit.data." + cls, name=name)
        if skip:
            ET.SubElement(case, "skipped")
        ET.ElementTree(root).write(self.directory / f"TEST-{device}.xml")

    def verify(self, abi, success):
        result = subprocess.run(
            [sys.executable, str(SCRIPT)], cwd=self.cwd, env=dict(os.environ, STUDY_ABI=abi),
            capture_output=True, text=True, timeout=15, check=False,
        )
        if success:
            self.assertEqual(result.returncode, 0, result.stderr)
            if abi == "x86_64":
                self.assertIn(CLASS + " Android tests executed successfully: 3", result.stdout)
        else:
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("ValueError:", result.stderr)

    def test_separate_platforms(self):
        self.report(self.base)
        self.verify("", True)
        self.verify("arm64-v8a", True)
        self.verify("x86_64", False)
        self.report(self.full[:-3])
        self.verify("x86_64", False)
        self.report(self.full)
        self.verify("x86_64", True)
        self.verify("arm64-v8a", False)

    def test_missing_duplicate_or_skipped(self):
        for cases in (self.full[:-1], self.full[:-1] + self.extra[:1], self.full + self.extra):
            self.report(cases)
            self.verify("x86_64", False)
        self.report(self.full, skip=True)
        self.verify("x86_64", False)

    def test_no_pooling_between_devices(self):
        self.report(self.full[:-1])
        self.report(self.base + self.extra[1:], device="two")
        self.verify("x86_64", False)
        self.report(self.full)
        self.verify("x86_64", False)
        self.report(self.full, device="two")
        self.verify("x86_64", True)
