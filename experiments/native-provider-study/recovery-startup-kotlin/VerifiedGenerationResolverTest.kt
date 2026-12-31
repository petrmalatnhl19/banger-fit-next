import javax.crypto.spec.SecretKeySpec

// A synthetic trust-boundary counterexample, not a production rollback mechanism.
private fun verifyReplayBoundary() {
    val first = KeyBinding(1, "generation-one", KeyPurpose.DATABASE)
    val second = KeyBinding(2, "generation-two", KeyPurpose.DATABASE)
    val third = KeyBinding(3, "generation-three", KeyPurpose.DATABASE)
    val older = JournalRecord(RecoveryIdentity("transaction-one", first, second), 4, Phase.COMPLETE)
    val newer = JournalRecord(RecoveryIdentity("transaction-two", second, third), 4, Phase.COMPLETE)
    val auth = JournalAuthenticator(SecretKeySpec(ByteArray(32) { 7 }, "HmacSHA256"))
    val oldJournal = JournalRead.Present(checkNotNull(auth.open(auth.seal(older))))
    val newJournal = JournalRead.Present(checkNotNull(auth.open(auth.seal(newer))))
    val independentNew = AnchorObservation.Verified(newer)
    val replayedOld = AnchorObservation.Verified(older)

    check(resolveVerifiedGeneration(newJournal, independentNew, third) == 3L)
    check(resolveVerifiedGeneration(oldJournal, independentNew, second) == null)
    check(resolveVerifiedGeneration(newJournal, replayedOld, third) == null)
    check(resolveVerifiedGeneration(oldJournal, replayedOld, third) == null)
    check(resolveVerifiedGeneration(oldJournal, AnchorObservation.Unavailable, second) == null)
    // If all three observations are rolled back together, the policy cannot distinguish
    // this from an earlier legitimate state. Verified must come from outside that domain.
    check(resolveVerifiedGeneration(oldJournal, replayedOld, second) == 2L)
    println("PASS: anchor trust-boundary counterexample (coordinated replay remains indistinguishable)")
}

fun main() {
    val old = KeyBinding(1, "old", KeyPurpose.DATABASE)
    val next = KeyBinding(2, "new", KeyPurpose.DATABASE)
    val id = RecoveryIdentity("synthetic", old, next)
    val records = listOf(Phase.INTENT, Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)
        .mapIndexed { i, phase -> JournalRecord(id, i.toLong(), phase) }
    val complete = records.last()
    val journals = records.map { JournalRead.Present(it) } +
        listOf(JournalRead.Absent, JournalRead.Invalid, JournalRead.Unavailable)
    val anchors = records.map { AnchorObservation.Verified(it) } +
        records.map { AnchorObservation.AuthenticatedOnly(it) } +
        listOf(AnchorObservation.Absent, AnchorObservation.Unavailable)
    val bindings = listOf(null, old, next, next.copy(identity = "wrong"), next.copy(generation = 3))
    var cases = 0
    for (journal in journals) for (anchor in anchors) for (binding in bindings) {
        val expected = if (journal == JournalRead.Present(complete) &&
            anchor == AnchorObservation.Verified(complete) && binding == next) 2L else null
        check(resolveVerifiedGeneration(journal, anchor, binding) == expected)
        cases++
    }
    check(resolveVerifiedGeneration(JournalRead.Present(complete.copy(sequence = 0)),
        AnchorObservation.Verified(complete.copy(sequence = 0)), next) == null)
    println("PASS: verified generation policy ($cases combinations plus invalid sequence)")
    verifyReplayBoundary()
}
