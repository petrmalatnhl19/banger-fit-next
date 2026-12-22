"""Pure synthetic restore sequencing model; no crypto, I/O, or real database."""
from dataclasses import dataclass, replace
from enum import Enum, auto


class Phase(Enum):
    IDLE = auto()
    AUTHENTICATED = auto()
    VALIDATED = auto()
    PREPARATION_AUTHORIZED = auto()
    QUIESCED = auto()
    BASELINE_VERIFIED = auto()
    STAGED_VERIFIED = auto()
    REPLACEMENT_CONFIRMED = auto()
    SWAP_INTENT_DURABLE = auto()
    SWAP_COMMITTED = auto()
    NEW_DATABASE_VERIFIED = auto()
    RUNTIME_POLICY_RESET = auto()
    COMPLETE = auto()
    REVIEW_REQUIRED = auto()


class Event(Enum):
    AUTHENTICATE_INPUT = auto()
    VALIDATE_CONTENT = auto()
    AUTHORIZE_PREPARATION = auto()
    QUIESCE = auto()
    VERIFY_SAFETY_COPY = auto()
    VERIFY_FRESH_DESTINATION = auto()
    VERIFY_STAGED_DATABASE = auto()
    CONFIRM_REPLACEMENT = auto()
    PERSIST_SWAP_INTENT = auto()
    COMMIT_SWAP = auto()
    VERIFY_NEW_DATABASE = auto()
    RESET_RUNTIME_POLICY = auto()
    FINISH = auto()
    INTERRUPT = auto()


class Destination(Enum):
    EXISTING = auto()
    VERIFIED_EMPTY = auto()
    UNKNOWN = auto()


@dataclass(frozen=True)
class RestoreState:
    destination: Destination
    phase: Phase = Phase.IDLE
    original_preserved: bool = True
    safety_copy_verified: bool = False
    used_new_local_key: bool = False
    swap_committed: bool = False
    import_blocked: bool = True
    interrupted_at: Phase | None = None


TRANSITIONS = {
    (Phase.IDLE, Event.AUTHENTICATE_INPUT): Phase.AUTHENTICATED,
    (Phase.AUTHENTICATED, Event.VALIDATE_CONTENT): Phase.VALIDATED,
    (Phase.VALIDATED, Event.AUTHORIZE_PREPARATION): Phase.PREPARATION_AUTHORIZED,
    (Phase.PREPARATION_AUTHORIZED, Event.QUIESCE): Phase.QUIESCED,
    (Phase.QUIESCED, Event.VERIFY_SAFETY_COPY): Phase.BASELINE_VERIFIED,
    (Phase.QUIESCED, Event.VERIFY_FRESH_DESTINATION): Phase.BASELINE_VERIFIED,
    (Phase.BASELINE_VERIFIED, Event.VERIFY_STAGED_DATABASE): Phase.STAGED_VERIFIED,
    (Phase.STAGED_VERIFIED, Event.CONFIRM_REPLACEMENT): Phase.REPLACEMENT_CONFIRMED,
    (Phase.REPLACEMENT_CONFIRMED, Event.PERSIST_SWAP_INTENT): Phase.SWAP_INTENT_DURABLE,
    (Phase.SWAP_INTENT_DURABLE, Event.COMMIT_SWAP): Phase.SWAP_COMMITTED,
    (Phase.SWAP_COMMITTED, Event.VERIFY_NEW_DATABASE): Phase.NEW_DATABASE_VERIFIED,
    (Phase.NEW_DATABASE_VERIFIED, Event.RESET_RUNTIME_POLICY): Phase.RUNTIME_POLICY_RESET,
    (Phase.RUNTIME_POLICY_RESET, Event.FINISH): Phase.COMPLETE,
}


def start(destination: Destination) -> RestoreState:
    # Unknown, corrupt or unclassifiable state is never assumed to be empty.
    if not isinstance(destination, Destination):
        raise ValueError("invalid destination classification")
    if destination is Destination.UNKNOWN:
        return RestoreState(destination, phase=Phase.REVIEW_REQUIRED)
    return RestoreState(destination)


def advance(state: RestoreState, event: Event) -> RestoreState:
    if state.phase in (Phase.COMPLETE, Phase.REVIEW_REQUIRED):
        raise ValueError("terminal state; no implicit retry or cleanup")
    if event is Event.INTERRUPT:
        return replace(state, phase=Phase.REVIEW_REQUIRED, interrupted_at=state.phase)
    next_phase = TRANSITIONS.get((state.phase, event))
    if next_phase is None:
        raise ValueError("out-of-order restore event")
    if event is Event.VERIFY_SAFETY_COPY and state.destination is not Destination.EXISTING:
        raise ValueError("safety copy only applies to existing destination")
    if event is Event.VERIFY_FRESH_DESTINATION and state.destination is not Destination.VERIFIED_EMPTY:
        raise ValueError("existing or unknown destination cannot be treated as fresh")
    if event is Event.VERIFY_STAGED_DATABASE and state.destination is Destination.EXISTING:
        if not state.safety_copy_verified:
            raise ValueError("verified safety copy required")
    if event is Event.COMMIT_SWAP:
        if not state.used_new_local_key or not state.original_preserved:
            raise ValueError("restore prerequisite missing")
    return replace(
        state, phase=next_phase,
        safety_copy_verified=state.safety_copy_verified or event is Event.VERIFY_SAFETY_COPY,
        used_new_local_key=state.used_new_local_key or event is Event.VERIFY_STAGED_DATABASE,
        swap_committed=state.swap_committed or event is Event.COMMIT_SWAP,
    )
