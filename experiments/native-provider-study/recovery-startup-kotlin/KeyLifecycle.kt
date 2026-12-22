// Host-only policy. No key creation, deletion or cryptographic operations.
enum class KeyPurpose { DATABASE, STAGING, JOURNAL }
data class KeyBinding(val generation: Long, val identity: String, val purpose: KeyPurpose)
enum class KeyObservation { VERIFIED, MISSING, INVALID, UNKNOWN }
enum class KeyDecision { HOLD, RETAIN_PAIR, RETIREMENT_REVIEW }
data class KeyRecoveryEvidence(
    val old: KeyBinding, val replacement: KeyBinding,
    val oldObservation: KeyObservation, val newObservation: KeyObservation,
    val snapshot: Snapshot?, val retirementAuthorized: Boolean,
    val newDatabaseVerified: Boolean, val durableEvidenceVerified: Boolean
)
fun keyDecision(e: KeyRecoveryEvidence): KeyDecision {
    if (e.old.generation < 0 || e.replacement.generation <= e.old.generation ||
        e.old.identity.isBlank() || e.replacement.identity.isBlank() ||
        e.old.identity == e.replacement.identity ||
        e.old.purpose != KeyPurpose.DATABASE || e.replacement.purpose != KeyPurpose.DATABASE ||
        e.oldObservation != KeyObservation.VERIFIED || e.newObservation != KeyObservation.VERIFIED)
        return KeyDecision.HOLD
    return when (classify(e.snapshot)) {
        Decision.REVIEW_REQUIRED, Decision.POST_SWITCH_REVIEW -> KeyDecision.RETAIN_PAIR
        Decision.RESTORED_CANDIDATE -> if (e.retirementAuthorized && e.newDatabaseVerified && e.durableEvidenceVerified)
            KeyDecision.RETIREMENT_REVIEW else KeyDecision.RETAIN_PAIR
        else -> KeyDecision.HOLD
    }
}
