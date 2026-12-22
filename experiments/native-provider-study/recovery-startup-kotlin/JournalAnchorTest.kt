fun main() {
    val id = RecoveryIdentity("synthetic",KeyBinding(1,"old",KeyPurpose.DATABASE),KeyBinding(2,"new",KeyPurpose.DATABASE))
    val records = listOf(Phase.INTENT,Phase.SWITCHED,Phase.DB_VERIFIED,Phase.POLICY_RESET,Phase.COMPLETE).mapIndexed { i,p -> JournalRecord(id,i.toLong(),p) }
    for (a in records) for (b in records) {
        check(compareAnchor(JournalRead.Present(a),AnchorObservation.Verified(b)) ==
            if (a == b) AnchorDecision.MATCH else AnchorDecision.HOLD)
        check(compareAnchor(JournalRead.Present(a),AnchorObservation.Verified(b.copy(identity=id.copy(transaction="other")))) == AnchorDecision.HOLD)
    }
    for (j in listOf(JournalRead.Absent,JournalRead.Invalid,JournalRead.Unavailable))
        for (a in listOf(AnchorObservation.Absent,AnchorObservation.Unavailable,AnchorObservation.Verified(records.first())))
            check(compareAnchor(j,a) == if (j == JournalRead.Absent && a == AnchorObservation.Absent) AnchorDecision.NO_TRANSACTION_EVIDENCE else AnchorDecision.HOLD)
    check(compareAnchor(JournalRead.Present(records.first()),AnchorObservation.Absent) == AnchorDecision.HOLD)
    check(compareAnchor(JournalRead.Present(records.first()),AnchorObservation.Unavailable) == AnchorDecision.HOLD)
    println("PASS: anchor comparison policy")
}
