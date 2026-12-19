import tempfile
import unittest
from pathlib import Path
from unused_code_report import summarize


class UnusedCodeReportTest(unittest.TestCase):
    def measure(self, contents):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / 'usage.txt'
            path.write_text(contents, encoding='utf-8')
            return summarize(path)

    def test_scoped_report(self):
        data = self.measure('androidx.Example\ncz.banger.fit.domain.BuildStage:\n    int example()\ncz.banger.fit.ui.Other\n')
        self.assertEqual(data['total_class_headers'], 3)
        self.assertEqual(data['own_class_headers'], 2)
        self.assertTrue(data['own_removals']['cz.banger.fit.ui.Other']['whole_class'])
        self.assertEqual(data['own_removals']['cz.banger.fit.domain.BuildStage']['members'], ['int example()'])

    def test_empty_or_orphan_fails(self):
        for contents in ('', '    int orphan()\n'):
            with self.assertRaises(ValueError):
                self.measure(contents)
