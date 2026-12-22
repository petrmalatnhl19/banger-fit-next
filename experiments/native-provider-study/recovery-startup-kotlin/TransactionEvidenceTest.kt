fun main() {
    val old = KeyBinding(1,"old",KeyPurpose.DATABASE)
    val next = KeyBinding(2,"new",KeyPurpose.DATABASE)
    val id = RecoveryIdentity("transaction-a",old,next)
    val s = Snapshot(Storage.SWITCHED,Keys.PAIR_VERIFIED,Phase.COMPLETE,Phase.COMPLETE,Identity.MATCH,Policy.BLOCKED)
    val input = KeyRecoveryEvidence(old,next,KeyObservation.VERIFIED,KeyObservation.VERIFIED,s,true,true,true)
    val all = EvidencePurpose.values().map { BoundEvidence(id,it,true) }
    check(boundKeyDecision(id,input,all) == KeyDecision.RETIREMENT_REVIEW)
    check(boundKeyDecision(id,input,emptyList()) == KeyDecision.RETAIN_PAIR)
    for (item in all) {
        check(boundKeyDecision(id,input,all-item) == KeyDecision.RETAIN_PAIR)
        check(boundKeyDecision(id,input,all+item) == KeyDecision.HOLD)
        check(boundKeyDecision(id,input,all-item+item.copy(verified=false)) == KeyDecision.HOLD)
        for (wrong in listOf(id.copy(transaction="transaction-b"),id.copy(old=old.copy(generation=0)),id.copy(replacement=next.copy(identity="other")))) {
            check(boundKeyDecision(id,input,all-item+item.copy(identity=wrong)) == KeyDecision.HOLD)
        }
    }
    check(boundKeyDecision(id.copy(transaction=""),input,all) == KeyDecision.HOLD)
    check(boundKeyDecision(id,input.copy(old=old.copy(identity="other")),all) == KeyDecision.HOLD)
    println("PASS: transaction evidence policy assertions")
}
