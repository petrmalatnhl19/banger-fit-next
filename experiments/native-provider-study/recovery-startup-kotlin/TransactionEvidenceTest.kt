fun main() {
    val old = KeyBinding(1,"old",KeyPurpose.DATABASE)
    val next = KeyBinding(2,"new",KeyPurpose.DATABASE)
    val id = RecoveryIdentity("transaction-a",old,next)
    val s = Snapshot(Storage.SWITCHED,Keys.PAIR_VERIFIED,Phase.COMPLETE,Phase.COMPLETE,Identity.MATCH,Policy.BLOCKED)
    val input = KeyRecoveryEvidence(old,next,KeyObservation.VERIFIED,KeyObservation.VERIFIED,s,true,true,true)
    val all = EvidencePurpose.values().map { BoundEvidence(id,it,true) }
    val record = JournalRecord(id, 4, Phase.COMPLETE)
    val journal = JournalRead.Present(record)
    val anchor = AnchorObservation.Verified(record)
    fun decide(expected: RecoveryIdentity, e: KeyRecoveryEvidence, evidence: List<BoundEvidence>) =
        boundKeyDecision(expected, e, evidence, journal, anchor)
    check(boundKeyDecision(id,input,all) == KeyDecision.HOLD)
    check(decide(id,input,all) == KeyDecision.RETIREMENT_REVIEW)
    check(decide(id,input,emptyList()) == KeyDecision.RETAIN_PAIR)
    for (item in all) {
        check(decide(id,input,all-item) == KeyDecision.RETAIN_PAIR)
        check(decide(id,input,all+item) == KeyDecision.HOLD)
        check(decide(id,input,all-item+item.copy(verified=false)) == KeyDecision.HOLD)
        for (wrong in listOf(id.copy(transaction="transaction-b"),id.copy(old=old.copy(generation=0)),id.copy(replacement=next.copy(identity="other")))) {
            check(decide(id,input,all-item+item.copy(identity=wrong)) == KeyDecision.HOLD)
        }
    }
    check(decide(id.copy(transaction=""),input,all) == KeyDecision.HOLD)
    check(decide(id,input.copy(old=old.copy(identity="other")),all) == KeyDecision.HOLD)
    for (a in listOf(false, true)) for (b in listOf(false, true)) for (c in listOf(false, true)) {
        val flags = input.copy(retirementAuthorized=a,newDatabaseVerified=b,durableEvidenceVerified=c)
        check(decide(id,flags,all) == if (a && b && c) KeyDecision.RETIREMENT_REVIEW else KeyDecision.RETAIN_PAIR)
    }
    val records = listOf(Phase.INTENT, Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)
        .mapIndexed { i, phase -> JournalRecord(id, i.toLong(), phase) }
    val journals = records.map { JournalRead.Present(it) } +
        listOf(JournalRead.Absent, JournalRead.Invalid, JournalRead.Unavailable)
    val anchors = records.map { AnchorObservation.Verified(it) } +
        records.map { AnchorObservation.AuthenticatedOnly(it) } +
        listOf(AnchorObservation.Absent, AnchorObservation.Unavailable)
    var cases = 0
    for (expected in records) for (j in journals) for (a in anchors) {
        val snapshot = s.copy(storage=if (expected.phase == Phase.INTENT) Storage.STAGED else Storage.SWITCHED,
            journal=expected.phase,anchor=expected.phase)
        val decision = if (j != JournalRead.Present(expected) || a != AnchorObservation.Verified(expected))
            KeyDecision.HOLD else if (expected.phase == Phase.COMPLETE) KeyDecision.RETIREMENT_REVIEW
            else KeyDecision.RETAIN_PAIR
        check(boundKeyDecision(id,input.copy(snapshot=snapshot),all,j,a) == decision)
        cases++
    }
    val other = record.copy(identity=id.copy(transaction="transaction-c"))
    check(boundKeyDecision(id,input,all,JournalRead.Present(other),AnchorObservation.Verified(other)) == KeyDecision.HOLD)
    val invalid = record.copy(sequence=0)
    check(boundKeyDecision(id,input,all,JournalRead.Present(invalid),AnchorObservation.Verified(invalid)) == KeyDecision.HOLD)
    println("PASS: transaction evidence policy assertions ($cases freshness combinations; no deletion authorization)")
}
