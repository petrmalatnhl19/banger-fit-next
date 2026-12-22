import unittest
from restore_contract_model import Destination, Event, Phase, advance, start

COMMON = [
    Event.AUTHENTICATE_INPUT, Event.VALIDATE_CONTENT, Event.AUTHORIZE_PREPARATION,
    Event.QUIESCE,
]
TAIL = [
    Event.VERIFY_STAGED_DATABASE, Event.CONFIRM_REPLACEMENT,
    Event.PERSIST_SWAP_INTENT, Event.COMMIT_SWAP, Event.VERIFY_NEW_DATABASE,
    Event.RESET_RUNTIME_POLICY, Event.FINISH,
]


def sequence(destination):
    baseline = (Event.VERIFY_SAFETY_COPY if destination is Destination.EXISTING
                else Event.VERIFY_FRESH_DESTINATION)
    return COMMON + [baseline] + TAIL


class RestoreContractTest(unittest.TestCase):
    def test_existing_success_preserves_original(self):
        state = start(Destination.EXISTING)
        for event in sequence(Destination.EXISTING):
            state = advance(state, event)
            self.assertTrue(state.original_preserved)
            self.assertTrue(state.import_blocked)
        self.assertEqual(state.phase, Phase.COMPLETE)
        self.assertTrue(state.safety_copy_verified)
        self.assertTrue(state.used_new_local_key)
        self.assertTrue(state.swap_committed)

    def test_fresh_success_without_old_copy(self):
        state = start(Destination.VERIFIED_EMPTY)
        for event in sequence(Destination.VERIFIED_EMPTY):
            state = advance(state, event)
        self.assertEqual(state.phase, Phase.COMPLETE)
        self.assertFalse(state.safety_copy_verified)
        self.assertTrue(state.used_new_local_key)

    def test_unknown_destination_blocked(self):
        state = start(Destination.UNKNOWN)
        self.assertEqual(state.phase, Phase.REVIEW_REQUIRED)
        for event in Event:
            with self.subTest(event=event), self.assertRaises(ValueError):
                advance(state, event)

    def test_every_out_of_order_event_rejected(self):
        for destination in (Destination.EXISTING, Destination.VERIFIED_EMPTY):
            state = start(destination)
            for permitted in sequence(destination):
                for event in Event:
                    if event not in (permitted, Event.INTERRUPT):
                        with self.subTest(destination=destination, phase=state.phase, event=event):
                            with self.assertRaises(ValueError):
                                advance(state, event)
                state = advance(state, permitted)

    def test_interruption_at_every_boundary_requires_review(self):
        for destination in (Destination.EXISTING, Destination.VERIFIED_EMPTY):
            state = start(destination)
            for event in sequence(destination):
                with self.subTest(destination=destination, phase=state.phase):
                    interrupted = advance(state, Event.INTERRUPT)
                    self.assertEqual(interrupted.phase, Phase.REVIEW_REQUIRED)
                    self.assertEqual(interrupted.interrupted_at, state.phase)
                    self.assertEqual(interrupted.swap_committed, state.swap_committed)
                    self.assertTrue(interrupted.original_preserved)
                    self.assertTrue(interrupted.import_blocked)
                    for retry in Event:
                        with self.assertRaises(ValueError):
                            advance(interrupted, retry)
                state = advance(state, event)

    def test_no_terminal_cleanup_or_retry(self):
        state = start(Destination.EXISTING)
        for event in sequence(Destination.EXISTING):
            state = advance(state, event)
        for event in Event:
            with self.assertRaises(ValueError):
                advance(state, event)

    def test_existing_cannot_skip_safety_copy(self):
        state = start(Destination.EXISTING)
        for event in COMMON:
            state = advance(state, event)
        with self.assertRaises(ValueError):
            advance(state, Event.VERIFY_FRESH_DESTINATION)

    def test_no_swap_before_confirmation(self):
        state = start(Destination.VERIFIED_EMPTY)
        for event in COMMON + [Event.VERIFY_FRESH_DESTINATION, Event.VERIFY_STAGED_DATABASE]:
            state = advance(state, event)
        with self.assertRaises(ValueError):
            advance(state, Event.COMMIT_SWAP)


if __name__ == "__main__":
    unittest.main()
