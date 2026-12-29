import tempfile
import unittest
from pathlib import Path

from domain_coverage_check import summarize


REPORT = """<report name="domain"><sessioninfo id="run"/>
<package name="cz/banger/fit/domain"/>
<counter type="LINE" covered="3" missed="1"/>
<counter type="INSTRUCTION" covered="8" missed="2"/></report>"""
TESTS = '<testsuite tests="2" skipped="0" failures="0" errors="0"/>'


class DomainCoverageCheckTest(unittest.TestCase):
    def run_report(self, report=REPORT, tests=TESTS):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / 'coverage.xml').write_text(report)
            if tests is not None:
                (root / 'TEST-domain.xml').write_text(tests)
            return summarize(root / 'coverage.xml', root)

    def test_baseline(self):
        result = self.run_report()
        self.assertEqual(result['successful_tests'], 2)
        self.assertEqual(result['counters']['LINE']['percent'], 75.0)
        self.assertIsNone(result['counters']['BRANCH']['percent'])

    def test_empty_or_wrong_scope(self):
        for report in (REPORT.replace('<sessioninfo id="run"/>', ''),
                       REPORT.replace('cz/banger/fit/domain', 'other'),
                       REPORT.replace('covered="3"', 'covered="0"')):
            with self.assertRaises(ValueError):
                self.run_report(report)

    def test_requires_executed_passes(self):
        for tests in (None, TESTS.replace('skipped="0"', 'skipped="2"'),
                      TESTS.replace('errors="0"', 'errors="1"')):
            with self.assertRaises(ValueError):
                self.run_report(tests=tests)
