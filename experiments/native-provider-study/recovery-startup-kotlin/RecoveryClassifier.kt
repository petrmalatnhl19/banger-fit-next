// Host-only study. Observations must come from trusted adapters.
enum class Storage { EMPTY, EXISTING, STAGED, SWITCHED, INVALID }
enum class Keys { ABSENT, EXISTING_VERIFIED, PAIR_VERIFIED, UNKNOWN }
enum class Phase { NONE, INTENT, SWITCHED, DB_VERIFIED, POLICY_RESET, COMPLETE, UNKNOWN }
enum class Identity { MATCH, UNKNOWN, MISMATCH }
enum class Policy { BLOCKED, NOT_BLOCKED, UNKNOWN }
enum class Decision {
    FRESH_ELIGIBLE, EXISTING_CANDIDATE, REVIEW_REQUIRED, POST_SWITCH_REVIEW, RESTORED_CANDIDATE, HOLD
}
data class Snapshot(
    val storage: Storage, val keys: Keys, val journal: Phase,
    val anchor: Phase, val identity: Identity, val policy: Policy,
)

private fun consistent(s: Snapshot): Boolean =
    s.identity == Identity.MATCH && s.journal == s.anchor &&
        s.journal != Phase.UNKNOWN && s.policy != Policy.UNKNOWN

private fun initial(s: Snapshot): Decision = when {
    s.storage == Storage.EMPTY && s.keys == Keys.ABSENT && s.policy == Policy.BLOCKED -> Decision.FRESH_ELIGIBLE
    s.storage == Storage.EXISTING && s.keys == Keys.EXISTING_VERIFIED -> Decision.EXISTING_CANDIDATE
    else -> Decision.HOLD
}

private fun switched(s: Snapshot): Decision = when {
    s.storage != Storage.SWITCHED -> Decision.HOLD
    s.journal == Phase.SWITCHED || s.journal == Phase.DB_VERIFIED -> Decision.POST_SWITCH_REVIEW
    s.policy != Policy.BLOCKED -> Decision.HOLD
    s.journal == Phase.POLICY_RESET -> Decision.POST_SWITCH_REVIEW
    s.journal == Phase.COMPLETE -> Decision.RESTORED_CANDIDATE
    else -> Decision.HOLD
}

fun classify(s: Snapshot?): Decision = when {
    s == null || !consistent(s) -> Decision.HOLD
    s.journal == Phase.NONE -> initial(s)
    s.keys != Keys.PAIR_VERIFIED -> Decision.HOLD
    s.journal == Phase.INTENT && s.storage == Storage.STAGED && s.policy == Policy.BLOCKED ->
        Decision.REVIEW_REQUIRED
    else -> switched(s)
}
