// Host-only journal transition policy; no persistence or authentication.
data class JournalRecord(val identity: RecoveryIdentity, val sequence: Long, val phase: Phase)
private val journalPhases = listOf(Phase.INTENT, Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)
fun validJournalRecord(record: JournalRecord): Boolean {
    val id = record.identity
    val index = journalPhases.indexOf(record.phase)
    return index >= 0 && record.sequence == index.toLong() &&
        id.transaction.isNotBlank() && id.old.generation >= 0 &&
        id.replacement.generation > id.old.generation &&
        id.old.identity.isNotBlank() && id.replacement.identity.isNotBlank() &&
        id.old.identity != id.replacement.identity &&
        id.old.purpose == KeyPurpose.DATABASE && id.replacement.purpose == KeyPurpose.DATABASE
}
fun validJournalTransition(previous: JournalRecord?, next: JournalRecord): Boolean {
    if (!validJournalRecord(next)) return false
    if (previous == null) return next.phase == Phase.INTENT
    return validJournalRecord(previous) && previous.identity == next.identity &&
        next.sequence == previous.sequence + 1
}
