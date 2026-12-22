// Host-only identity matching. Inputs must be authenticated by future adapters.
data class RecoveryIdentity(val transaction: String, val old: KeyBinding, val replacement: KeyBinding)
enum class EvidencePurpose { DATABASE_VERIFICATION, DURABLE_JOURNAL, RETIREMENT_AUTHORIZATION }
data class BoundEvidence(val identity: RecoveryIdentity, val purpose: EvidencePurpose, val verified: Boolean)
fun boundKeyDecision(expected: RecoveryIdentity, input: KeyRecoveryEvidence, evidence: List<BoundEvidence>): KeyDecision {
    if (expected.transaction.isBlank() || expected.old != input.old || expected.replacement != input.replacement)
        return KeyDecision.HOLD
    if (evidence.any { it.identity != expected || !it.verified } ||
        evidence.groupBy { it.purpose }.any { it.value.size != 1 }) return KeyDecision.HOLD
    val purposes = evidence.map { it.purpose }.toSet()
    return keyDecision(input.copy(
        retirementAuthorized = EvidencePurpose.RETIREMENT_AUTHORIZATION in purposes,
        newDatabaseVerified = EvidencePurpose.DATABASE_VERIFICATION in purposes,
        durableEvidenceVerified = EvidencePurpose.DURABLE_JOURNAL in purposes
    ))
}
