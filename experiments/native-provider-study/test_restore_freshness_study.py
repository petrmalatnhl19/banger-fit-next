"""F6.16 host-only acceptance model. No real backups, keys or Android storage."""
from dataclasses import dataclass
from pathlib import Path
import tempfile
import unittest

import restore_swap_study as disk


@dataclass(frozen=True)
class Snapshot:
    # Already validated synthetic metadata. Identity distinguishes forks.
    lineage: str
    sequence: int
    identity: str


OLD = Snapshot("A", 1, "old")
NEW = Snapshot("A", 2, "new")


def assess(candidate, checkpoint):
    """Checkpoint is independently trusted by assumption, never from the export."""
    if checkpoint is None or candidate.lineage != checkpoint.lineage:
        return "UNKNOWN"
    if candidate.sequence < checkpoint.sequence:
        return "OLDER"
    if candidate != checkpoint:
        return "UNKNOWN"
    return "MATCH"  # Evidence only. Never authorization to replace data.


def startup(root, checkpoint):
    state = disk.inspect(root)
    if state == "ORIGINAL_ACTIVE" and checkpoint == OLD:
        return "ORIGINAL"
    # Pending intent requires review even with an updated checkpoint.
    return "HOLD"


def capture(root):
    return {p.name: p.read_bytes() for p in root.iterdir()}


class FreshnessTests(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name) / "fixture"
        disk.initialize(self.root)
        self.original = capture(self.root)

    def test_orders(self):
        for order in ((OLD, NEW), (NEW, OLD)):
            self.assertEqual({s: assess(s, NEW) for s in order},
                             {OLD: "OLDER", NEW: "MATCH"})
            self.assertEqual([assess(s, None) for s in order], ["UNKNOWN"] * 2)
        self.assertEqual(capture(self.root), self.original)

    def test_unconfirmed_newer_fork_and_other_lineage(self):
        for candidate in (NEW, Snapshot("A", 1, "fork"), Snapshot("B", 1, "old")):
            self.assertEqual(assess(candidate, OLD), "UNKNOWN")

    def test_reinstall_and_replacement_without_history(self):
        # Neither an empty directory nor absence of the app proves first use.
        for name in ("reinstall", "replacement", "first-install"):
            target = self.root.parent / name
            target.mkdir()
            self.assertEqual(assess(NEW, None), "UNKNOWN")
            self.assertEqual(startup(target, None), "HOLD")
            self.assertEqual(capture(target), {})

    def test_lost_reference_with_existing_data(self):
        self.assertEqual(startup(self.root, None), "HOLD")
        self.assertEqual(capture(self.root), self.original)

    def test_coordinated_replay_limit(self):
        self.assertEqual(startup(self.root, NEW), "HOLD")
        # A stale reference incorrectly supplied as trusted defeats comparison.
        self.assertEqual(startup(self.root, OLD), "ORIGINAL")

    def test_two_restarts_per_boundary(self):
        class Interrupted(Exception):
            pass

        for point in disk.CHECKPOINTS + ("before_reference", "after_reference"):
            with self.subTest(point=point):
                root = self.root.parent / point
                disk.initialize(root)
                trusted = OLD

                def stop(here):
                    if here == point:
                        raise Interrupted

                with self.assertRaises(Interrupted):
                    disk.swap(root, stop)
                    stop("before_reference")
                    trusted = NEW  # Simulated external update only.
                    stop("after_reference")

                evidence = capture(root)
                for name in ("old.bin", "new.bin"):
                    self.assertEqual(evidence[name], self.original[name])
                expected = "ORIGINAL" if point == "before_intent" else "HOLD"
                for _ in range(2):
                    self.assertEqual(startup(root, trusted), expected)
                    self.assertEqual(capture(root), evidence)


if __name__ == "__main__":
    unittest.main()
