import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

from restore_swap_study import CHECKPOINTS, PAYLOADS, initialize, inspect, swap, canonical, pointer


class SwapStudyTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)

    def fixture(self, name):
        target = self.root / name
        initialize(target)
        return target

    def snapshot(self, root):
        return {p.name: p.read_bytes() for p in root.iterdir() if p.is_file()}

    def check_read_only(self, root, expected):
        before = self.snapshot(root)
        self.assertEqual(inspect(root), expected)
        self.assertEqual(before, self.snapshot(root))
        self.assertEqual((root / "old.bin").read_bytes(), PAYLOADS["old"])
        self.assertEqual((root / "new.bin").read_bytes(), PAYLOADS["new"])

    @unittest.skipUnless(os.name == "posix", "POSIX host study")
    def test_process_exit_at_each_checkpoint(self):
        expected = (
            "ORIGINAL_ACTIVE", "BLOCKED_INCOMPLETE_INTENT",
            "REVIEW_REQUIRED_OLD_ACTIVE", "REVIEW_REQUIRED_OLD_ACTIVE",
            "REVIEW_REQUIRED_OLD_ACTIVE", "REVIEW_REQUIRED_NEW_ACTIVE",
            "REVIEW_REQUIRED_NEW_ACTIVE",
        )
        code = ("import os,sys; from restore_swap_study import swap; "
                "swap(sys.argv[1], lambda name: os._exit(73) if name==sys.argv[2] else None)")
        for stop, result in zip(CHECKPOINTS, expected):
            with self.subTest(checkpoint=stop):
                root = self.fixture(stop)
                proc = subprocess.run([sys.executable, "-c", code, str(root), stop],
                                      cwd=Path(__file__).parent, timeout=10)
                self.assertEqual(proc.returncode, 73)
                self.check_read_only(root, result)

    def test_success_retains_both_generations_and_intent(self):
        root = self.fixture("success")
        swap(root)
        self.check_read_only(root, "REVIEW_REQUIRED_NEW_ACTIVE")
        self.assertTrue((root / "intent.json").is_file())
        with self.assertRaises(ValueError):
            swap(root)

    def test_invalid_intent_blocks(self):
        root = self.fixture("bad-intent")
        (root / "intent.json").write_bytes(b"partial")
        self.check_read_only(root, "BLOCKED_INVALID_INTENT")

    def test_new_pointer_without_intent_blocks(self):
        root = self.fixture("missing-intent")
        (root / "active.json").write_bytes(canonical(pointer("new")))
        self.check_read_only(root, "BLOCKED_MISSING_INTENT")

    def test_corrupted_original_blocks_without_repair(self):
        root = self.fixture("corrupt")
        (root / "old.bin").write_bytes(b"damaged synthetic original")
        before = self.snapshot(root)
        self.assertEqual(inspect(root), "BLOCKED_INVALID_FIXTURE")
        self.assertEqual(before, self.snapshot(root))
        with self.assertRaises(ValueError):
            swap(root)

    def test_invalid_pointer_blocks(self):
        root = self.fixture("invalid-pointer")
        (root / "active.json").write_bytes(b"unknown")
        self.check_read_only(root, "BLOCKED_UNKNOWN_POINTER")

    def test_no_existing_directory_initialization(self):
        root = self.fixture("existing")
        before = self.snapshot(root)
        with self.assertRaises(FileExistsError):
            initialize(root)
        self.assertEqual(before, self.snapshot(root))

    def test_reject_unmarked_fixture(self):
        root = self.fixture("unmarked")
        (root / "STUDY_ONLY").unlink()
        before = self.snapshot(root)
        with self.assertRaises(ValueError):
            swap(root)
        self.assertEqual(before, self.snapshot(root))


if __name__ == "__main__":
    unittest.main()
