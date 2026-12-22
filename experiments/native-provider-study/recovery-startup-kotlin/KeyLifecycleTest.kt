fun main() {
    val s = Snapshot(Storage.SWITCHED, Keys.PAIR_VERIFIED, Phase.COMPLETE, Phase.COMPLETE, Identity.MATCH, Policy.BLOCKED)
    val e = KeyRecoveryEvidence(KeyBinding(1,"synthetic-old",KeyPurpose.DATABASE),KeyBinding(2,"synthetic-new",KeyPurpose.DATABASE),KeyObservation.VERIFIED,KeyObservation.VERIFIED,s,true,true,true)
    check(keyDecision(e) == KeyDecision.RETIREMENT_REVIEW)
    for (a in KeyObservation.values()) for (b in KeyObservation.values()) {
        val expected = if (a == KeyObservation.VERIFIED && b == KeyObservation.VERIFIED) KeyDecision.RETIREMENT_REVIEW else KeyDecision.HOLD
        check(keyDecision(e.copy(oldObservation=a,newObservation=b)) == expected)
    }
    for (a in listOf(false,true)) for (b in listOf(false,true)) for (c in listOf(false,true)) {
        check(keyDecision(e.copy(retirementAuthorized=a,newDatabaseVerified=b,durableEvidenceVerified=c)) ==
            if (a && b && c) KeyDecision.RETIREMENT_REVIEW else KeyDecision.RETAIN_PAIR)
    }
    check(keyDecision(e.copy(replacement=e.old)) == KeyDecision.HOLD)
    check(keyDecision(e.copy(replacement=e.replacement.copy(purpose=KeyPurpose.STAGING))) == KeyDecision.HOLD)
    check(keyDecision(e.copy(snapshot=s.copy(anchor=Phase.INTENT))) == KeyDecision.HOLD)
    check(keyDecision(e.copy(snapshot=s.copy(journal=Phase.SWITCHED,anchor=Phase.SWITCHED))) == KeyDecision.RETAIN_PAIR)
    println("PASS: key lifecycle policy assertions")
}
