"""F6.19 single-owner, in-memory host study. No persistent or Android operations."""
from threading import Lock

from offline_restore_policy import Choice, Decision, Evidence, confirm, decide, may_record_intent
from restore_contract_model import Event, Phase, advance, start


class RestoreOwner:
    """One instance per exclusive coordinator. Handles are local object identities."""

    def __init__(self):
        self._lock = Lock()
        self._sealed = False
        self._clear()

    def _clear(self):
        self._attempt = self._ticket = self._choice = self._state = None

    def begin(self, choice: Choice):
        with self._lock:
            if self._sealed:
                return None
            self._clear()  # Even a denied new selection supersedes prior consent.
            if decide(choice.evidence, choice) is not Decision.READY_FOR_PREPARATION:
                return None
            self._attempt = object()
            self._choice = choice
            self._state = start(choice.evidence.destination)
            return self._attempt

    def cancel(self, attempt) -> bool:
        with self._lock:
            if attempt is None or attempt is not self._attempt:
                return False
            self._clear()
            return True

    def prepare(self, attempt, event: Event) -> bool:
        with self._lock:
            if attempt is None or attempt is not self._attempt:
                return False
            if (self._state.phase is Phase.STAGED_VERIFIED or
                    event in (Event.INTERRUPT, Event.CONFIRM_REPLACEMENT)):
                self._clear()
                return False
            try:
                self._state = advance(self._state, event)
            except ValueError:
                self._clear()
                return False
            return True

    def approve(self, attempt, *, explicit: bool):
        with self._lock:
            if attempt is None or attempt is not self._attempt:
                return None
            if explicit is not True:
                self._clear()
                return None
            if self._ticket is not None:
                return None
            self._ticket = confirm(self._choice, self._state, explicit=explicit)
            return self._ticket

    def consume(self, ticket, current: Evidence) -> bool:
        """Reserve the intent handoff once. A successful handoff requires external review."""
        with self._lock:
            if ticket is None or ticket is not self._ticket:
                return False
            valid = may_record_intent(ticket, current, self._state)
            self._clear()  # An observed mismatch cannot be retried after reverting it.
            self._sealed = valid
            return valid
