import unittest
from resolution_trace_check import summarize

TARGET = "com.google.guava:guava:33.4.0-jre"
REPORT = {
    "schema": 1, "status": "findings",
    "binary_artifacts": [{"group": "com.google.guava", "module": "guava", "version": "33.4.0-jre"}],
}
ROW = {"schema": 1, "phase": "connected-test", "scope": ":app:detachedConfiguration1",
       "target": TARGET, "parent": "fixture:tool:1", "chain": ["project :app", "fixture:tool:1", TARGET]}


class ResolutionTraceCheckTest(unittest.TestCase):
    def test_exact_target_trace(self):
        result = summarize(REPORT, [ROW])
        self.assertEqual(result["missing_targets"], [])
        self.assertEqual(result["invalid_or_error_rows"], 0)

    def test_missing_trace(self):
        self.assertEqual(summarize(REPORT, [])["missing_targets"], [TARGET])

    def test_invalid_chain_and_listener_error(self):
        result = summarize(REPORT, [{**ROW, "chain": ["wrong", TARGET]},
                                    {"schema": 1, "phase": "inventory", "error": "FixtureError"}])
        self.assertEqual(result["missing_targets"], [TARGET])
        self.assertEqual(result["invalid_or_error_rows"], 2)

    def test_incomplete_report_fails(self):
        with self.assertRaises(ValueError):
            summarize({**REPORT, "status": "incomplete"}, [])

    def test_no_targets_requires_no_trace(self):
        result = summarize({**REPORT, "binary_artifacts": []}, [])
        self.assertEqual(result["missing_targets"], [])


if __name__ == "__main__":
    unittest.main()
