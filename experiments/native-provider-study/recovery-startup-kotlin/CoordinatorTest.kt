private class FakeBackend : RecoveryBackend {
    var state = Snapshot(Storage.SWITCHED, Keys.PAIR_VERIFIED, Phase.SWITCHED, Phase.SWITCHED, Identity.MATCH, Policy.NOT_BLOCKED)
    var valid = true
    var writes = 0
    var failAt: Phase? = null
    var independent = true
    var unavailable = false
    var afterVerify: () -> Unit = {}
    var afterReset: () -> Unit = {}
    var identity = RecoveryIdentity("synthetic", KeyBinding(1, "old", KeyPurpose.DATABASE),
        KeyBinding(2, "new", KeyPurpose.DATABASE))
    private fun record(phase: Phase) = JournalRecord(identity, (phase.ordinal - Phase.INTENT.ordinal).toLong(), phase)
    override fun journalEvidence() = if (state.journal == Phase.NONE) JournalRead.Absent
        else JournalRead.Present(record(state.journal))
    override fun anchorEvidence(): AnchorObservation = when {
        unavailable -> AnchorObservation.Unavailable
        state.anchor == Phase.NONE -> AnchorObservation.Absent
        independent -> AnchorObservation.Verified(record(state.anchor))
        else -> AnchorObservation.AuthenticatedOnly(record(state.anchor))
    }
    override fun observe() = state
    override fun verifyExistingReadOnly() = valid
    override fun verifyNewReadOnly(): Boolean { afterVerify(); return valid }
    override fun verifyRuntimeBlocked() = state.policy == Policy.BLOCKED
    override fun resetRuntimePolicy() { writes++; state = state.copy(policy = Policy.BLOCKED); afterReset() }
    override fun advance(expected: Phase, next: Phase) {
        check(state.journal == expected && state.anchor == expected)
        if (failAt == next) error("synthetic failure")
        writes++
        state = state.copy(journal = next, anchor = next)
    }
}
fun main() {
    val b = FakeBackend()
    val gate = RecoveryGate()
    val c = RecoveryCoordinator(gate, b)
    check(c.startup() == RecoveryResult.REVIEW_REQUIRED && b.writes == 0)
    check(c.reviewPostSwitch(false) == RecoveryResult.REVIEW_REQUIRED && b.writes == 0)
    b.valid = false
    check(c.reviewPostSwitch(true) == RecoveryResult.HOLD && b.writes == 0)
    b.valid = true
    check(c.reviewPostSwitch(true) == RecoveryResult.RESTORED_CANDIDATE)
    val writes = b.writes
    check(c.startup() == RecoveryResult.RESTORED_CANDIDATE && b.writes == writes)
    b.state = b.state.copy(anchor = Phase.SWITCHED)
    check(c.startup() == RecoveryResult.HOLD)
    check(gate.exclusive { c.startup() } == RecoveryResult.BUSY)
    for (phase in listOf(Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)) {
        val f = FakeBackend()
        val coordinator = RecoveryCoordinator(RecoveryGate(), f)
        f.failAt = phase
        check(coordinator.reviewPostSwitch(true) == RecoveryResult.HOLD)
        f.failAt = null
        check(coordinator.reviewPostSwitch(true) == RecoveryResult.RESTORED_CANDIDATE)
    }
    // User authorization cannot replace missing independent freshness.
    for (phase in listOf(Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)) {
        for (missing in listOf(false, true)) {
            val f = FakeBackend()
            f.state = f.state.copy(journal = phase, anchor = phase, policy = Policy.BLOCKED)
            f.independent = false
            f.unavailable = missing
            val coordinator = RecoveryCoordinator(RecoveryGate(), f)
            check(coordinator.startup() == RecoveryResult.HOLD)
            check(coordinator.reviewPostSwitch(true) == RecoveryResult.HOLD)
            check(f.writes == 0)
        }
    }
    val fresh = FakeBackend()
    fresh.state = Snapshot(Storage.EMPTY, Keys.ABSENT, Phase.NONE, Phase.NONE, Identity.MATCH, Policy.BLOCKED)
    fresh.unavailable = true
    check(RecoveryCoordinator(RecoveryGate(), fresh).startup() == RecoveryResult.HOLD)
    fresh.unavailable = false
    check(RecoveryCoordinator(RecoveryGate(), fresh).startup() == RecoveryResult.FRESH_ELIGIBLE)
    check(fresh.writes == 0)
    val lost = FakeBackend()
    lost.afterVerify = { lost.unavailable = true }
    check(RecoveryCoordinator(RecoveryGate(), lost).reviewPostSwitch(true) == RecoveryResult.HOLD)
    check(lost.writes == 0 && lost.state.journal == Phase.SWITCHED)
    val changed = FakeBackend()
    changed.afterVerify = { changed.identity = changed.identity.copy(transaction = "different") }
    check(RecoveryCoordinator(RecoveryGate(), changed).reviewPostSwitch(true) == RecoveryResult.HOLD)
    check(changed.writes == 0)
    val reset = FakeBackend()
    reset.afterReset = { reset.independent = false }
    check(RecoveryCoordinator(RecoveryGate(), reset).reviewPostSwitch(true) == RecoveryResult.HOLD)
    check(reset.state.journal == Phase.DB_VERIFIED && reset.writes == 2)
    println("PASS: coordinator smoke, transition retries and missing freshness HOLD")
}
