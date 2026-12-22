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
}
