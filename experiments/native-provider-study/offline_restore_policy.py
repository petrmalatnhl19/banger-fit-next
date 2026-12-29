"""F6.18 synthetic decisions only. No storage, key access or Android authorization."""
from dataclasses import dataclass
from enum import Enum, auto

from restore_contract_model import Destination, Phase, RestoreState


class Export(Enum):
    INVALID = auto()
    MATCH = auto()
    OLDER = auto()
    UNKNOWN = auto()
    CONFLICT = auto()  # Known fork or different lineage takes precedence over unknown age.


class Decision(Enum):
    REVIEW = auto()
    STOP = auto()
    PREVIEW_ONLY = auto()
    SELECT_HISTORY = auto()
    ACKNOWLEDGE_UNKNOWN = auto()
    READY_FOR_PREPARATION = auto()


@dataclass(frozen=True)
class Evidence:
    destination: Destination
    export: Export
    export_id: str  # Synthetic identity for exact validated content, never a filename.
    generation: str  # Includes destination identity even for a verified-empty target.
    owner: str  # Exclusive session identity.
    pending: bool = False
    local_trust: bool = True
    key_usable: bool = True


@dataclass(frozen=True)
class Choice:
    evidence: Evidence
    historical: bool = False
    acknowledge_unknown: bool = False


def decide(e: Evidence, choice: Choice | None = None) -> Decision:
    if e.pending is not False or e.local_trust is not True:
        return Decision.REVIEW
    if e.destination not in (Destination.EXISTING, Destination.VERIFIED_EMPTY):
        return Decision.STOP
    if e.destination is Destination.EXISTING and e.key_usable is not True:
        return Decision.STOP
    if not all(isinstance(v, str) and v.strip() for v in (e.export_id, e.generation, e.owner)):
        return Decision.STOP
    if choice is not None and choice.evidence != e:
        return Decision.STOP
    if e.export is Export.UNKNOWN:
        if e.destination is Destination.EXISTING:
            return Decision.PREVIEW_ONLY
        if choice is None or choice.acknowledge_unknown is not True:
            return Decision.ACKNOWLEDGE_UNKNOWN
    elif e.export is Export.OLDER:
        if choice is None or choice.historical is not True:
            return Decision.SELECT_HISTORY
    elif e.export is not Export.MATCH:
        return Decision.STOP
    return Decision.READY_FOR_PREPARATION


@dataclass(frozen=True)
class Confirmation:
    choice: Choice
    staged: RestoreState


def confirm(choice: Choice, staged: RestoreState, *, explicit: bool) -> Confirmation | None:
    e = choice.evidence
    if explicit is not True or decide(e, choice) is not Decision.READY_FOR_PREPARATION:
        return None
    if staged.destination is not e.destination or staged.phase is not Phase.STAGED_VERIFIED:
        return None
    if not (staged.original_preserved and staged.used_new_local_key and staged.import_blocked):
        return None
    if staged.swap_committed or staged.interrupted_at is not None:
        return None
    if e.destination is Destination.EXISTING and not staged.safety_copy_verified:
        return None
    return Confirmation(choice, staged)


def may_record_intent(ticket: Confirmation | None, current: Evidence, staged: RestoreState) -> bool:
    """Recheck immediately before entering the durable intent sequence. Never swaps."""
    return (ticket is not None and ticket.choice.evidence == current
            and ticket.staged == staged
            and confirm(ticket.choice, staged, explicit=True) == ticket)
