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

    def test_repeat_headers_union_members(self):
        data = self.measure('cz.banger.fit.Example:\n    int x\ncz.banger.fit.Example:\n    int x\n    int y\ncz.banger.fit.Example\n')
        result = data['own_removals']['cz.banger.fit.Example']
        self.assertEqual(data['total_class_headers'], 1)
        self.assertEqual(data['header_occurrences'], 3)
        self.assertEqual(data['repeated_class_headers'], 2)
        self.assertEqual(result['header_occurrences'], 3)
        self.assertTrue(result['whole_class'])
        self.assertEqual(result['members'], ['int x', 'int y'])

    def test_empty_or_orphan_fails(self):
        for contents in ('', '    int orphan()\n', 'example.Type\n    int orphan()\n', 'bad header\n'):
            with self.assertRaises(ValueError):
                self.measure(contents)
