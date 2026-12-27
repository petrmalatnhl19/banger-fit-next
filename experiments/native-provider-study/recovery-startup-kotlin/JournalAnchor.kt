// Host-only comparison policy. No trusted persistent anchor implementation.
sealed class AnchorObservation {
    object Absent : AnchorObservation()
    object Unavailable : AnchorObservation()
    // Integrity is known, but independent freshness has not been established.
    data class AuthenticatedOnly(val record: JournalRecord) : AnchorObservation()
    // Reserved for a source independently verified outside the rollback domain.
    data class Verified(val record: JournalRecord) : AnchorObservation()
}
enum class AnchorDecision { NO_TRANSACTION_EVIDENCE, MATCH, HOLD }
fun compareAnchor(journal: JournalRead, anchor: AnchorObservation): AnchorDecision {
    if (journal == JournalRead.Absent && anchor == AnchorObservation.Absent)
        return AnchorDecision.NO_TRANSACTION_EVIDENCE
    if (journal !is JournalRead.Present || anchor !is AnchorObservation.Verified)
        return AnchorDecision.HOLD
    return if (validJournalRecord(journal.record) && journal.record == anchor.record)
        AnchorDecision.MATCH else AnchorDecision.HOLD
}
