import unittest
from pathlib import Path
from tempfile import TemporaryDirectory

from recovery_decision_study import Decision, decide
from restore_swap_study import initialize, inspect, swap


class RecoveryDecisionTest(unittest.TestCase):
    def test_all_known_observations(self):
        for observation, expected in {
            "ORIGINAL_ACTIVE": Decision.RECHECK_ORIGINAL,
            "BLOCKED_INCOMPLETE_INTENT": Decision.REVIEW_INCOMPLETE,
            "REVIEW_REQUIRED_OLD_ACTIVE": Decision.REVIEW_OLD,
            "REVIEW_REQUIRED_NEW_ACTIVE": Decision.REVIEW_NEW,
        }.items():
            self.assertIs(decide(observation), expected)

    def test_unknown_and_corrupt_fail_closed(self):
        for observation in ("BLOCKED_INVALID_INTENT", "BLOCKED_MISSING_INTENT",
                            "BLOCKED_INVALID_FIXTURE", "BLOCKED_UNKNOWN_POINTER",
                            "COMPLETE", "", None, 1, []):
            self.assertIs(decide(observation), Decision.BLOCK)

    def test_read_only_across_real_synthetic_swap(self):
        with TemporaryDirectory() as tmp:
            root = Path(tmp) / "fixture"
            initialize(root)
            self.assertIs(decide(inspect(root)), Decision.RECHECK_ORIGINAL)
            swap(root)
            before = {p.name: p.read_bytes() for p in root.iterdir()}
            self.assertIs(decide(inspect(root)), Decision.REVIEW_NEW)
            self.assertEqual(before, {p.name: p.read_bytes() for p in root.iterdir()})


if __name__ == "__main__":
    unittest.main()
