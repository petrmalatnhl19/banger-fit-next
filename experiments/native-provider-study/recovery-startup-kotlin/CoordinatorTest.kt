private class FakeBackend : RecoveryBackend {
    var state = Snapshot(Storage.SWITCHED, Keys.PAIR_VERIFIED, Phase.SWITCHED, Phase.SWITCHED, Identity.MATCH, Policy.NOT_BLOCKED)
    var valid = true
    var writes = 0
    var failAt: Phase? = null
    override fun observe() = state
    override fun verifyExistingReadOnly() = valid
    override fun verifyNewReadOnly() = valid
    override fun verifyRuntimeBlocked() = state.policy == Policy.BLOCKED
    override fun resetRuntimePolicy() { writes++; state = state.copy(policy = Policy.BLOCKED) }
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
    println("PASS: coordinator smoke and transition retry tests")
}
