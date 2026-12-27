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
fun keyDecision(e: KeyRecoveryEvidence): KeyDecision = evaluateKeyPolicy(e, false)

private fun matchesIdentity(expected: RecoveryIdentity, input: KeyRecoveryEvidence): Boolean =
    expected.transaction.isNotBlank() && expected.old == input.old && expected.replacement == input.replacement

private fun validEvidence(expected: RecoveryIdentity, evidence: List<BoundEvidence>): Boolean =
    evidence.none { it.identity != expected || !it.verified } &&
        evidence.groupBy { it.purpose }.all { it.value.size == 1 }

fun boundKeyDecision(
    expected: RecoveryIdentity, input: KeyRecoveryEvidence, evidence: List<BoundEvidence>,
    journal: JournalRead = JournalRead.Unavailable,
    anchor: AnchorObservation = AnchorObservation.Unavailable,
): KeyDecision {
    if (!matchesIdentity(expected, input) || !validEvidence(expected, evidence)) return KeyDecision.HOLD
    if (!matchesFreshness(expected, input, journal, anchor)) return KeyDecision.HOLD
    val complete = evidence.map { it.purpose }.toSet() == EvidencePurpose.values().toSet()
    val consistentApproval = input.retirementAuthorized && input.newDatabaseVerified && input.durableEvidenceVerified
    return evaluateKeyPolicy(input, complete && consistentApproval)
}

// A matching phase or signed evidence alone cannot establish independently verified freshness.
private fun matchesFreshness(expected: RecoveryIdentity, input: KeyRecoveryEvidence,
    journal: JournalRead, anchor: AnchorObservation): Boolean =
    compareAnchor(journal, anchor) == AnchorDecision.MATCH && journal is JournalRead.Present &&
        journal.record.identity == expected && journal.record.phase == input.snapshot?.journal

private fun validKeyPair(e: KeyRecoveryEvidence): Boolean =
    e.old.generation >= 0 && e.replacement.generation > e.old.generation &&
        e.old.identity.isNotBlank() && e.replacement.identity.isNotBlank()

private fun verifiedDatabasePair(e: KeyRecoveryEvidence): Boolean =
    e.old.purpose == KeyPurpose.DATABASE && e.replacement.purpose == KeyPurpose.DATABASE &&
        e.oldObservation == KeyObservation.VERIFIED && e.newObservation == KeyObservation.VERIFIED

private fun evaluateKeyPolicy(e: KeyRecoveryEvidence, boundApproval: Boolean): KeyDecision {
    if (!validKeyPair(e) || e.old.identity == e.replacement.identity || !verifiedDatabasePair(e)) {
        return KeyDecision.HOLD
    }
    return when (classify(e.snapshot)) {
        Decision.REVIEW_REQUIRED, Decision.POST_SWITCH_REVIEW -> KeyDecision.RETAIN_PAIR
        Decision.RESTORED_CANDIDATE -> if (boundApproval)
            KeyDecision.RETIREMENT_REVIEW else KeyDecision.RETAIN_PAIR
        else -> KeyDecision.HOLD
    }
}
