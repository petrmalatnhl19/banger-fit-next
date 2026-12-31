import errno
import multiprocessing
import os
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from encrypted_stage_study import (
    Anchor, CHECKPOINTS, State, inspect, initialize, make_fixture, stage, switch,
)
from restore_swap_study import PAYLOADS


def run_interrupt(root, fixture, stop):
    def checkpoint(name):
        if name == stop:
            os._exit(73)
    stage(root, fixture, Anchor.BEFORE_SWITCH, checkpoint)
    switch(root, fixture, Anchor.BEFORE_SWITCH, True, checkpoint)


def expected_state(checkpoint):
    name, step = checkpoint.split(":")
    if step in ("partial", "file_synced"):
        return State.BLOCKED
    if name == "new":
        return State.ORIGINAL if step == "before" else State.STAGED
    if name == "intent":
        return State.STAGED if step == "before" else State.REVIEW_OLD
    return State.REVIEW_OLD if step == "before" else State.REVIEW_NEW


class EncryptedStageTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.directory = Path(self.temp.name)

    def fresh(self, name):
        fixture = make_fixture()
        root = self.directory / name
        initialize(root, fixture)
        return root, fixture

    def snapshot(self, root):
        return {p.name: p.read_bytes() for p in root.iterdir()}

    def assert_preserved(self, root, fixture, expected):
        before = self.snapshot(root)
        self.assertIs(inspect(root, fixture, Anchor.BEFORE_SWITCH), expected)
        self.assertEqual(self.snapshot(root), before)
        self.assertEqual(before["old.bin"], fixture.old_blob)
        if "new.bin" in before:
            self.assertEqual(before["new.bin"], fixture.new_blob)
        for data in before.values():
            for payload in PAYLOADS.values():
                self.assertNotIn(payload, data)
            for key in (fixture.old_key, fixture.new_key, fixture.metadata_key):
                self.assertNotIn(key, data)

    def test_normal_switch_retains_both_encrypted_generations(self):
        root, fixture = self.fresh("normal")
        self.assert_preserved(root, fixture, State.ORIGINAL)
        stage(root, fixture, Anchor.BEFORE_SWITCH)
        self.assert_preserved(root, fixture, State.STAGED)
        switch(root, fixture, Anchor.BEFORE_SWITCH, True)
        self.assert_preserved(root, fixture, State.REVIEW_NEW)
        self.assertIs(inspect(root, fixture, Anchor.AFTER_SWITCH), State.REVIEW_NEW)
        self.assertNotEqual(fixture.old_key, fixture.new_key)
        with self.assertRaises(ValueError):
            switch(root, fixture, Anchor.BEFORE_SWITCH, True)

    def test_no_switch_without_stage_and_confirmation(self):
        root, fixture = self.fresh("confirm")
        with self.assertRaises(ValueError):
            switch(root, fixture, Anchor.BEFORE_SWITCH, True)
        stage(root, fixture, Anchor.BEFORE_SWITCH)
        before = self.snapshot(root)
        for value in (False, None, 1):
            with self.assertRaises(ValueError):
                switch(root, fixture, Anchor.BEFORE_SWITCH, value)
        self.assertEqual(self.snapshot(root), before)

    def test_injected_io_errors_each_boundary(self):
        for error in (errno.ENOSPC, errno.EIO):
            for stop in CHECKPOINTS:
                with self.subTest(error=error, stop=stop):
                    root, fixture = self.fresh(f"{error}-{stop.replace(':', '-')}")
                    def inject(name):
                        if name == stop:
                            raise OSError(error, "synthetic fault")
                    with self.assertRaises(OSError) as exc:
                        stage(root, fixture, Anchor.BEFORE_SWITCH, inject)
                        switch(root, fixture, Anchor.BEFORE_SWITCH, True, inject)
                    self.assertEqual(exc.exception.errno, error)
                    self.assert_preserved(root, fixture, expected_state(stop))

    @unittest.skipUnless("fork" in multiprocessing.get_all_start_methods(), "Linux fork study")
    def test_process_exit_each_boundary(self):
        ctx = multiprocessing.get_context("fork")
        for stop in CHECKPOINTS:
            with self.subTest(stop=stop):
                root, fixture = self.fresh("exit-" + stop.replace(":", "-"))
                worker = ctx.Process(target=run_interrupt, args=(root, fixture, stop))
                worker.start()
                worker.join(10)
                if worker.is_alive():
                    worker.kill()
                    worker.join()
                    self.fail("worker timeout")
                self.assertEqual(worker.exitcode, 73)
                self.assert_preserved(root, fixture, expected_state(stop))

    def test_tampered_generation_or_metadata_blocks(self):
        for name in ("old.bin", "new.bin", "active.bin", "intent.bin"):
            root, fixture = self.fresh("tamper-" + name)
            stage(root, fixture, Anchor.BEFORE_SWITCH)
            switch(root, fixture, Anchor.BEFORE_SWITCH, True)
            path = root / name
            data = bytearray(path.read_bytes())
            data[-1] ^= 1
            path.write_bytes(data)
            before = self.snapshot(root)
            self.assertIs(inspect(root, fixture, Anchor.BEFORE_SWITCH), State.BLOCKED)
            self.assertEqual(self.snapshot(root), before)

    def test_stale_pointer_and_full_rollback_block_with_later_anchor(self):
        root, fixture = self.fresh("rollback")
        original = self.snapshot(root)
        stage(root, fixture, Anchor.BEFORE_SWITCH)
        switch(root, fixture, Anchor.BEFORE_SWITCH, True)
        (root / "active.bin").write_bytes(original["active.bin"])
        self.assertIs(inspect(root, fixture, Anchor.BEFORE_SWITCH), State.REVIEW_OLD)
        self.assertIs(inspect(root, fixture, Anchor.AFTER_SWITCH), State.BLOCKED)
        (root / "intent.bin").unlink()
        (root / "new.bin").unlink()
        self.assertIs(inspect(root, fixture, Anchor.AFTER_SWITCH), State.BLOCKED)
        # Deliberately documents failure if the trusted anchor is also rolled back.
        self.assertIs(inspect(root, fixture, Anchor.BEFORE_SWITCH), State.ORIGINAL)

    def test_foreign_context_missing_intent_unexpected_file(self):
        root, fixture = self.fresh("foreign")
        stage(root, fixture, Anchor.BEFORE_SWITCH)
        switch(root, fixture, Anchor.BEFORE_SWITCH, True)
        self.assertIs(inspect(root, make_fixture(), Anchor.AFTER_SWITCH), State.BLOCKED)
        (root / "intent.bin").unlink()
        self.assertIs(inspect(root, fixture, Anchor.BEFORE_SWITCH), State.BLOCKED)
        (root / "unexpected").write_bytes(b"fixture")
        self.assertIs(inspect(root, fixture, Anchor.BEFORE_SWITCH), State.BLOCKED)

    def test_unknown_anchor_and_symlink_block(self):
        root, fixture = self.fresh("symlink")
        self.assertIs(inspect(root, fixture, None), State.BLOCKED)
        (root / "active.bin").unlink()
        (root / "active.bin").symlink_to(root / "old.bin")
        self.assertIs(inspect(root, fixture, Anchor.BEFORE_SWITCH), State.BLOCKED)

    def test_later_anchor_prevents_mutation_even_if_disk_rolled_back(self):
        root, fixture = self.fresh("later")
        before = self.snapshot(root)
        with self.assertRaises(ValueError):
            stage(root, fixture, Anchor.AFTER_SWITCH)
        self.assertEqual(self.snapshot(root), before)
        stage(root, fixture, Anchor.BEFORE_SWITCH)
        before = self.snapshot(root)
        with self.assertRaises(ValueError):
            switch(root, fixture, Anchor.AFTER_SWITCH, True)
        self.assertEqual(self.snapshot(root), before)

    def test_os_call_failures_keep_original(self):
        for name in ("replace", "fsync"):
            for action in ("stage", "switch"):
                with self.subTest(name=name, action=action):
                    root, fixture = self.fresh(f"os-{name}-{action}")
                    if action == "switch":
                        stage(root, fixture, Anchor.BEFORE_SWITCH)
                    with patch("encrypted_stage_study.os." + name,
                               side_effect=OSError(errno.EIO, "synthetic syscall failure")):
                        with self.assertRaises(OSError):
                            if action == "stage":
                                stage(root, fixture, Anchor.BEFORE_SWITCH)
                            else:
                                switch(root, fixture, Anchor.BEFORE_SWITCH, True)
                    expected = State.STAGED if action == "switch" and name == "fsync" else State.BLOCKED
                    self.assert_preserved(root, fixture, expected)

    def test_existing_directory_never_initialized_again(self):
        root, fixture = self.fresh("existing")
        before = self.snapshot(root)
        with self.assertRaises(FileExistsError):
            initialize(root, fixture)
        self.assertEqual(self.snapshot(root), before)

    def test_missing_or_truncated_candidate_after_intent_blocks_retry(self):
        def stop_after_intent(point):
            if point == "intent:dir_synced":
                raise OSError(errno.EIO, "synthetic stop after intent")

        for fault in ("missing", "truncated"):
            with self.subTest(fault=fault):
                root, fixture = self.fresh(fault)
                stage(root, fixture, Anchor.BEFORE_SWITCH)
                with self.assertRaisesRegex(OSError, "synthetic stop after intent"):
                    switch(root, fixture, Anchor.BEFORE_SWITCH, True, stop_after_intent)
                self.assert_preserved(root, fixture, State.REVIEW_OLD)
                candidate = root / "new.bin"
                if fault == "missing":
                    candidate.unlink()
                else:
                    candidate.write_bytes(candidate.read_bytes()[:-1])
                before = self.snapshot(root)
                for anchor in (Anchor.BEFORE_SWITCH, Anchor.AFTER_SWITCH):
                    self.assertIs(inspect(root, fixture, anchor), State.BLOCKED)
                with self.assertRaises(ValueError):
                    stage(root, fixture, Anchor.BEFORE_SWITCH)
                with self.assertRaises(ValueError):
                    switch(root, fixture, Anchor.BEFORE_SWITCH, True)
                self.assertEqual(self.snapshot(root), before)

    def test_partial_candidate_blocks_retry(self):
        root, fixture = self.fresh("partial")
        def inject(name):
            if name == "new:partial":
                raise OSError(errno.ENOSPC, "synthetic fault")
        with self.assertRaises(OSError):
            stage(root, fixture, Anchor.BEFORE_SWITCH, inject)
        before = self.snapshot(root)
        self.assertIn("new.tmp", before)
        with self.assertRaises(ValueError):
            stage(root, fixture, Anchor.BEFORE_SWITCH)
        with self.assertRaises(ValueError):
            switch(root, fixture, Anchor.BEFORE_SWITCH, True)
        self.assertEqual(self.snapshot(root), before)


if __name__ == "__main__":
    unittest.main()
