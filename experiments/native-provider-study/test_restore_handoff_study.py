"""F6.20 POSIX child exits with synthetic evidence and an exclusively owned fixture."""
from dataclasses import replace
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

import restore_swap_study as disk
from offline_restore_policy import Choice, Evidence, Export
from restore_attempt_study import RestoreOwner
from restore_contract_model import Destination, Event


DATA = Evidence(Destination.EXISTING, Export.MATCH, "fixture-new", "fixture-old", "session")
EXIT = 73


def approve(owner):
    attempt = owner.begin(Choice(DATA))
    for event in (Event.AUTHENTICATE_INPUT, Event.VALIDATE_CONTENT,
                  Event.AUTHORIZE_PREPARATION, Event.QUIESCE,
                  Event.VERIFY_SAFETY_COPY, Event.VERIFY_STAGED_DATABASE):
        if not owner.prepare(attempt, event):
            raise RuntimeError("preparation rejected")
    ticket = owner.approve(attempt, explicit=True)
    if ticket is None:
        raise RuntimeError("confirmation missing")
    return attempt, ticket


def handoff(root, owner, ticket, checkpoint=lambda _: None):
    if disk.inspect(root) != "ORIGINAL_ACTIVE":
        owner.consume(ticket, replace(DATA, pending=True))  # Revoke matching consent.
        return False
    if not owner.consume(ticket, DATA):
        return False
    checkpoint("after_consume")
    disk.swap(root, checkpoint)
    return True


def child(root, stop):
    def checkpoint(point):
        if point == stop:
            os._exit(EXIT)

    owner = RestoreOwner()
    attempt, ticket = approve(owner)
    checkpoint("before_consume")
    if stop == "cancelled":
        if not owner.cancel(attempt) or handoff(root, owner, ticket):
            raise RuntimeError("cancelled handoff accepted")
        checkpoint("cancelled")
    handoff(root, owner, ticket, checkpoint)
    raise RuntimeError("requested checkpoint not reached")


def snapshot(root):
    return {p.name: p.read_bytes() for p in root.iterdir()}


@unittest.skipUnless(os.name == "posix", "POSIX synthetic fixture")
class HandoffTests(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)

    def crash(self, point):
        root = self.root / point
        disk.initialize(root)
        original = snapshot(root)
        result = subprocess.run([sys.executable, str(Path(__file__).resolve()), str(root), point],
                                timeout=10)
        self.assertEqual(result.returncode, EXIT)
        return root, original

    def restart(self, root, expected):
        before = snapshot(root)
        for _ in range(2):
            owner = RestoreOwner()
            self.assertEqual(disk.inspect(root), expected)
            self.assertFalse(handoff(root, owner, None))
            self.assertEqual(snapshot(root), before)
        for name, payload in disk.PAYLOADS.items():
            self.assertEqual(before[name + ".bin"], payload)

    def test_no_intent_requires_fresh_consent(self):
        for point in ("cancelled", "before_consume", "after_consume", "before_intent"):
            with self.subTest(point=point):
                root, original = self.crash(point)
                self.assertEqual(snapshot(root), original)
                self.restart(root, "ORIGINAL_ACTIVE")
                owner = RestoreOwner()
                _, fresh = approve(owner)
                self.assertTrue(handoff(root, owner, fresh))
                self.assertEqual(disk.inspect(root), "REVIEW_REQUIRED_NEW_ACTIVE")

    def test_pending_evidence_blocks_even_new_consent(self):
        expected = {
            "intent_tmp_synced": "BLOCKED_INCOMPLETE_INTENT",
            "intent_renamed": "REVIEW_REQUIRED_OLD_ACTIVE",
            "intent_dir_synced": "REVIEW_REQUIRED_OLD_ACTIVE",
            "pointer_tmp_synced": "REVIEW_REQUIRED_OLD_ACTIVE",
            "pointer_renamed": "REVIEW_REQUIRED_NEW_ACTIVE",
            "pointer_dir_synced": "REVIEW_REQUIRED_NEW_ACTIVE",
        }
        self.assertEqual(set(expected) | {"before_intent"}, set(disk.CHECKPOINTS))
        for point, state in expected.items():
            with self.subTest(point=point):
                root, _ = self.crash(point)
                self.restart(root, state)
                before = snapshot(root)
                owner = RestoreOwner()
                _, ticket = approve(owner)
                self.assertFalse(handoff(root, owner, ticket))
                self.assertFalse(owner.consume(ticket, DATA))
                self.assertEqual(snapshot(root), before)


if __name__ == "__main__":
    if len(sys.argv) == 3 and sys.argv[2] in (*disk.CHECKPOINTS, "before_consume", "after_consume", "cancelled"):
        child(Path(sys.argv[1]), sys.argv[2])
    else:
        unittest.main()
