import unittest
from concurrent.futures import ThreadPoolExecutor
from dataclasses import replace
from threading import Barrier

from offline_restore_policy import Choice, Evidence, Export
from restore_attempt_study import RestoreOwner
from restore_contract_model import Destination, Event


DATA = Evidence(Destination.EXISTING, Export.MATCH, "fixture", "destination:4", "owner")
STEPS = (Event.AUTHENTICATE_INPUT, Event.VALIDATE_CONTENT, Event.AUTHORIZE_PREPARATION,
         Event.QUIESCE, Event.VERIFY_SAFETY_COPY, Event.VERIFY_STAGED_DATABASE)


class AttemptTests(unittest.TestCase):
    def setUp(self):
        self.owner = RestoreOwner()

    def staged(self):
        attempt = self.owner.begin(Choice(DATA))
        self.assertIsNotNone(attempt)
        for event in STEPS:
            self.assertTrue(self.owner.prepare(attempt, event))
        return attempt

    def approved(self):
        a = self.staged()
        ticket = self.owner.approve(a, explicit=True)
        self.assertIsNotNone(ticket)
        return a, ticket

    def test_consumed_once_and_no_cancel_after_handoff(self):
        a, t = self.approved()
        self.assertIsNone(self.owner.approve(a, explicit=True))
        self.assertTrue(self.owner.consume(t, DATA))
        self.assertFalse(self.owner.consume(t, DATA))
        self.assertFalse(self.owner.cancel(a))
        self.assertIsNone(self.owner.begin(Choice(DATA)))

    def test_cancel_at_every_preparation_boundary(self):
        for count in range(len(STEPS) + 1):
            a = self.owner.begin(Choice(DATA))
            for event in STEPS[:count]:
                self.assertTrue(self.owner.prepare(a, event))
            self.assertTrue(self.owner.cancel(a))
            self.assertFalse(self.owner.prepare(a, STEPS[0]))
            self.assertIsNone(self.owner.approve(a, explicit=True))
        a, t = self.approved()
        self.assertTrue(self.owner.cancel(a))
        self.assertFalse(self.owner.consume(t, DATA))
        self.assertTrue(t.staged.original_preserved)
        self.assertFalse(t.staged.swap_committed)

    def test_identical_retry_and_stale_callbacks(self):
        old, first = self.approved()
        _, second = self.approved()
        self.assertEqual(first, second)
        self.assertFalse(self.owner.cancel(old))
        self.assertFalse(self.owner.prepare(old, Event.INTERRUPT))
        self.assertFalse(self.owner.consume(first, DATA))
        self.assertFalse(self.owner.consume(replace(second), DATA))
        self.assertTrue(self.owner.consume(second, DATA))

    def test_denied_new_attempt_revokes_old(self):
        _, t = self.approved()
        self.assertIsNone(self.owner.begin(Choice(replace(DATA, pending=True))))
        self.assertFalse(self.owner.consume(t, DATA))

    def test_observed_change_then_reversion(self):
        for change in (dict(owner="other"), dict(export_id="other"), dict(generation="other")):
            _, t = self.approved()
            self.assertFalse(self.owner.consume(t, replace(DATA, **change)))
            self.assertFalse(self.owner.consume(t, DATA))

    def test_recreated_owner_rejects_old_ticket(self):
        _, t = self.approved()
        self.owner = RestoreOwner()
        _, new = self.approved()
        self.assertFalse(self.owner.consume(t, DATA))
        self.assertTrue(self.owner.consume(new, DATA))

    def test_no_bypass_or_implicit_consent(self):
        a = self.owner.begin(Choice(DATA))
        self.assertIsNone(self.owner.approve(a, explicit=True))
        self.assertFalse(self.owner.prepare(a, Event.COMMIT_SWAP))
        a = self.staged()
        self.assertFalse(self.owner.prepare(a, Event.CONFIRM_REPLACEMENT))
        self.assertIsNone(self.owner.approve(a, explicit=True))
        a = self.staged()
        self.assertIsNone(self.owner.approve(a, explicit=False))
        self.assertIsNone(self.owner.approve(a, explicit=True))

    def test_competing_consumers(self):
        _, ticket = self.approved()
        barrier = Barrier(8, timeout=5)

        def consume(_):
            barrier.wait()
            return self.owner.consume(ticket, DATA)

        with ThreadPoolExecutor(max_workers=8) as pool:
            self.assertEqual(sum(pool.map(consume, range(8))), 1)

    def test_cancel_races_handoff(self):
        a, ticket = self.approved()
        barrier = Barrier(2, timeout=5)

        def run(action):
            barrier.wait()
            return action()

        with ThreadPoolExecutor(max_workers=2) as pool:
            cancel = pool.submit(run, lambda: self.owner.cancel(a))
            consume = pool.submit(run, lambda: self.owner.consume(ticket, DATA))
            self.assertNotEqual(cancel.result(), consume.result())
        self.assertFalse(self.owner.consume(ticket, DATA))
