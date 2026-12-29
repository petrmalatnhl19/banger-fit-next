"""Host-only acceptance tests using the existing restore sequencing contract."""
from dataclasses import replace
from itertools import product
import unittest

from restore_contract_model import Destination as D, Event, advance, start
from offline_restore_policy import Choice, Decision as R, Evidence, Export as X, confirm, decide, may_record_intent


BASE = Evidence(D.EXISTING, X.MATCH, "export-A", "device-A:7", "session-A")


def stage(destination):
    baseline = Event.VERIFY_SAFETY_COPY if destination is D.EXISTING else Event.VERIFY_FRESH_DESTINATION
    state = start(destination)
    for event in (Event.AUTHENTICATE_INPUT, Event.VALIDATE_CONTENT, Event.AUTHORIZE_PREPARATION,
                  Event.QUIESCE, baseline, Event.VERIFY_STAGED_DATABASE):
        state = advance(state, event)
    return state


class OfflinePolicyTests(unittest.TestCase):
    def test_decision_matrix(self):
        flags = (False, True)
        count = 0
        for dest, export, pending, trust, key, history, ack in product(D, X, flags, flags, flags, flags, flags):
            e = Evidence(dest, export, "backup", "target", "session", pending, trust, key)
            expected = R.STOP
            if pending or not trust:
                expected = R.REVIEW
            elif dest is D.VERIFIED_EMPTY or (dest is D.EXISTING and key):
                expected = {
                    X.INVALID: R.STOP, X.CONFLICT: R.STOP, X.MATCH: R.READY_FOR_PREPARATION,
                    X.OLDER: R.READY_FOR_PREPARATION if history else R.SELECT_HISTORY,
                    X.UNKNOWN: (R.PREVIEW_ONLY if dest is D.EXISTING else
                                R.READY_FOR_PREPARATION if ack else R.ACKNOWLEDGE_UNKNOWN),
                }[export]
            self.assertIs(decide(e, Choice(e, history, ack)), expected, e)
            count += 1
        self.assertEqual(count, 480)

    def test_historical_choice_and_final_confirmation_are_separate(self):
        e = replace(BASE, export=X.OLDER)
        s = stage(e.destination)
        self.assertIsNone(confirm(Choice(e), s, explicit=True))
        chosen = Choice(e, historical=True)
        self.assertIsNone(confirm(chosen, s, explicit=False))
        self.assertTrue(may_record_intent(confirm(chosen, s, explicit=True), e, s))

    def test_unverified_history_only_on_verified_empty(self):
        for d in (D.EXISTING, D.VERIFIED_EMPTY):
            e = replace(BASE, destination=d, export=X.UNKNOWN)
            s = stage(d)
            self.assertIsNone(confirm(Choice(e), s, explicit=True))
            ticket = confirm(Choice(e, acknowledge_unknown=True), s, explicit=True)
            self.assertEqual(may_record_intent(ticket, e, s), d is D.VERIFIED_EMPTY)

    def test_change_after_confirmation_preserves_state(self):
        s = stage(BASE.destination)
        ticket = confirm(Choice(BASE), s, explicit=True)
        self.assertTrue(may_record_intent(ticket, BASE, s))
        for change in (dict(export_id="export-B"), dict(generation="device-A:8"), dict(owner="session-B"),
                       dict(destination=D.VERIFIED_EMPTY), dict(export=X.OLDER), dict(pending=True),
                       dict(local_trust=False), dict(key_usable=False)):
            self.assertFalse(may_record_intent(ticket, replace(BASE, **change), s), change)
            self.assertEqual(s, stage(D.EXISTING))
            self.assertTrue(s.original_preserved and s.import_blocked and not s.swap_committed)

    def test_missing_prerequisites(self):
        s = stage(D.EXISTING)
        for bad in (start(D.EXISTING), stage(D.VERIFIED_EMPTY), advance(s, Event.INTERRUPT),
                    replace(s, safety_copy_verified=False), replace(s, original_preserved=False),
                    replace(s, used_new_local_key=False), replace(s, import_blocked=False)):
            self.assertIsNone(confirm(Choice(BASE), bad, explicit=True))
        for field in ("owner", "export_id", "generation"):
            self.assertIs(decide(replace(BASE, **{field: " "})), R.STOP)

    def test_stale_selection_cannot_transfer(self):
        old = replace(BASE, export=X.OLDER)
        self.assertIs(decide(replace(old, export_id="different"), Choice(old, historical=True)), R.STOP)
