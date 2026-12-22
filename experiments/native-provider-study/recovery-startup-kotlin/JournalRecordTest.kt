fun main() {
    val id = RecoveryIdentity("synthetic", KeyBinding(1,"old",KeyPurpose.DATABASE), KeyBinding(2,"new",KeyPurpose.DATABASE))
    val phases = listOf(Phase.INTENT,Phase.SWITCHED,Phase.DB_VERIFIED,Phase.POLICY_RESET,Phase.COMPLETE)
    val records = phases.mapIndexed { i,p -> JournalRecord(id,i.toLong(),p) }
    for (a in records) for (b in records) {
        check(validJournalTransition(a,b) == (b.sequence == a.sequence + 1))
        check(!validJournalTransition(a,b.copy(identity=id.copy(transaction="other"))))
    }
    for (a in records) {
        check(validJournalTransition(null,a) == (a.phase == Phase.INTENT))
        check(!validJournalRecord(a.copy(sequence=Long.MAX_VALUE)))
        check(!validJournalRecord(a.copy(phase=Phase.UNKNOWN)))
    }
    check(!validJournalRecord(records.first().copy(identity=id.copy(replacement=id.old))))
    println("PASS: journal transition policy")
}
