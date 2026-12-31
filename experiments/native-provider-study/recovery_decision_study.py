"""Read-only synthetic decision policy, not an Android recovery adapter."""
from enum import Enum


class Decision(Enum):
    RECHECK_ORIGINAL = "recheck original under exclusive lock"
    REVIEW_INCOMPLETE = "preserve all files; review incomplete intent"
    REVIEW_OLD = "review verified original; require renewed authorization"
    REVIEW_NEW = "verify new database and reset runtime policy before activation"
    BLOCK = "preserve evidence; manual recovery required"


DECISIONS = {
    "ORIGINAL_ACTIVE": Decision.RECHECK_ORIGINAL,
    "BLOCKED_INCOMPLETE_INTENT": Decision.REVIEW_INCOMPLETE,
    "REVIEW_REQUIRED_OLD_ACTIVE": Decision.REVIEW_OLD,
    "REVIEW_REQUIRED_NEW_ACTIVE": Decision.REVIEW_NEW,
}


def decide(observation: str) -> Decision:
    # No observation authorizes mutation, app access, cleanup or import.
    if not isinstance(observation, str):
        return Decision.BLOCK
    return DECISIONS.get(observation, Decision.BLOCK)
