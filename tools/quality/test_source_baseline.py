import tempfile
import unittest
from pathlib import Path

from source_baseline import inventory


class SourceBaselineTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)

    def put(self, rel, content):
        path = self.root / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8")

    def test_inventory_and_generated_exclusion(self):
        self.put("app/src/main/A.kt", "package test\n\nval a = 1\n")
        self.put("app/src/test/T.kt", "val t = 2\n")
        self.put("app/build/Generated.kt", "val g = 3\n")
        report = inventory(self.root)
        self.assertEqual(report["totals"]["production"], {"files": 1, "lines": 3})
        self.assertEqual(report["totals"]["test"], {"files": 1, "lines": 1})

    def test_cross_file_duplicate_candidate(self):
        text = "\n".join(f"val a{i} = {i}" for i in range(6))
        self.put("app/src/main/A.kt", text)
        self.put("core/domain/src/main/B.kt", "// header\n" + text)
        self.assertEqual(len(inventory(self.root)["cross_file_exact_fragment_candidates"]), 1)

    def test_distinct_string_literals_not_collapsed(self):
        text = "\n".join(f'val a{i} = "a b"' for i in range(6))
        self.put("app/src/main/A.kt", text)
        self.put("app/src/main/B.kt", text.replace("a b", "ab"))
        self.assertEqual(inventory(self.root)["cross_file_exact_fragment_candidates"], [])

    def test_empty_tree_fails(self):
        with self.assertRaises(ValueError):
            inventory(self.root)
