// Host-only journal transition policy; no persistence or authentication.
data class JournalRecord(val identity: RecoveryIdentity, val sequence: Long, val phase: Phase)
private val journalPhases = listOf(Phase.INTENT, Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)

private fun validGenerations(id: RecoveryIdentity): Boolean =
    id.old.generation >= 0 && id.replacement.generation > id.old.generation

private fun validIdentities(id: RecoveryIdentity): Boolean =
    id.transaction.isNotBlank() && id.old.identity.isNotBlank() &&
        id.replacement.identity.isNotBlank() && id.old.identity != id.replacement.identity

private fun databaseBindings(id: RecoveryIdentity): Boolean =
    id.old.purpose == KeyPurpose.DATABASE && id.replacement.purpose == KeyPurpose.DATABASE

private fun validSequence(record: JournalRecord, index: Int): Boolean =
    index >= 0 && record.sequence == index.toLong()

fun validJournalRecord(record: JournalRecord): Boolean {
    val id = record.identity
    val index = journalPhases.indexOf(record.phase)
    return validSequence(record, index) && validGenerations(id) &&
        validIdentities(id) && databaseBindings(id)
}

fun validJournalTransition(previous: JournalRecord?, next: JournalRecord): Boolean =
    validJournalRecord(next) && when {
        previous == null -> next.phase == Phase.INTENT
        else -> validJournalRecord(previous) && previous.identity == next.identity &&
            next.sequence == previous.sequence + 1
    }
