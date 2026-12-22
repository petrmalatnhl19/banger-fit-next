// Host-only study. Observations must come from trusted adapters.
enum class Storage { EMPTY, EXISTING, STAGED, SWITCHED, INVALID }
enum class Keys { ABSENT, EXISTING_VERIFIED, PAIR_VERIFIED, UNKNOWN }
enum class Phase { NONE, INTENT, SWITCHED, DB_VERIFIED, POLICY_RESET, COMPLETE, UNKNOWN }
enum class Identity { MATCH, UNKNOWN, MISMATCH }
enum class Policy { BLOCKED, NOT_BLOCKED, UNKNOWN }
enum class Decision { FRESH_ELIGIBLE, EXISTING_CANDIDATE, REVIEW_REQUIRED, POST_SWITCH_REVIEW, RESTORED_CANDIDATE, HOLD }
data class Snapshot(val storage: Storage, val keys: Keys, val journal: Phase, val anchor: Phase, val identity: Identity, val policy: Policy)
fun classify(s: Snapshot?): Decision {
    if (s == null || s.identity != Identity.MATCH || s.journal != s.anchor || s.journal == Phase.UNKNOWN || s.policy == Policy.UNKNOWN) return Decision.HOLD
    if (s.journal == Phase.NONE) return when {
        s.storage == Storage.EMPTY && s.keys == Keys.ABSENT && s.policy == Policy.BLOCKED -> Decision.FRESH_ELIGIBLE
        s.storage == Storage.EXISTING && s.keys == Keys.EXISTING_VERIFIED -> Decision.EXISTING_CANDIDATE
        else -> Decision.HOLD
    }
    if (s.keys != Keys.PAIR_VERIFIED) return Decision.HOLD
    if (s.journal == Phase.INTENT && s.storage == Storage.STAGED && s.policy == Policy.BLOCKED) return Decision.REVIEW_REQUIRED
    if (s.storage != Storage.SWITCHED) return Decision.HOLD
    if (s.journal == Phase.SWITCHED || s.journal == Phase.DB_VERIFIED) return Decision.POST_SWITCH_REVIEW
    if (s.policy != Policy.BLOCKED) return Decision.HOLD
    return when (s.journal) {
        Phase.POLICY_RESET -> Decision.POST_SWITCH_REVIEW
        Phase.COMPLETE -> Decision.RESTORED_CANDIDATE
        else -> Decision.HOLD
    }
}
