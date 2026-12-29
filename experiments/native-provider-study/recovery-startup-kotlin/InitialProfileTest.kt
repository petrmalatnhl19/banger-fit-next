private val target = InitialIdentity("profile", "attempt", "db", KeyBinding(1, "key", KeyPurpose.DATABASE))
private val emptyState = Snapshot(Storage.EMPTY, Keys.ABSENT, Phase.NONE, Phase.NONE, Identity.MATCH, Policy.BLOCKED)
private val clean = InitialEvidence(
    target, emptyState, JournalRead.Absent, AnchorObservation.Absent, PriorHistory.NO_PRIOR, true, false,
)
private val ready = clean.copy(
    snapshot = emptyState.copy(storage = Storage.EXISTING, keys = Keys.EXISTING_VERIFIED),
    history = PriorHistory.PRIOR_FOUND,
)

private class InitialFixture(var state: InitialEvidence) : InitialBackend {
    private var held = false
    var stages = 0
    var reference: InitialIdentity? = null
    var verify: () -> Boolean = { true }

    override fun <T> exclusive(block: () -> T): T {
        check(!held)
        held = true
        return try { block() } finally { held = false }
    }

    override fun observe(): InitialEvidence { check(held); return state }
    override fun independentlyCurrent(): InitialIdentity? { check(held); return reference }
    override fun reopenReadOnly(target: InitialIdentity): Boolean {
        check(held && target == state.target)
        return verify()
    }

    override fun stageNewOnly(target: InitialIdentity) {
        check(held && target == state.target && stages == 0)
        stages++
        state = state.copy(pendingArtifacts = true)
    }
}

private fun verifyChoices() {
    var count = 0
    for (history in PriorHistory.entries) for (choice in InitialChoice.entries) {
        val e = clean.copy(history = history)
        val f = InitialFixture(e)
        val request = InitialRequest(e)
        val allowed = history == PriorHistory.NO_PRIOR && choice == InitialChoice.CREATE ||
            history == PriorHistory.UNKNOWN && choice == InitialChoice.CREATE_ACKNOWLEDGING_UNKNOWN
        check(request.submit(f, choice) == if (allowed) InitialStatus.STAGED else InitialStatus.HOLD)
        check(request.submit(f, InitialChoice.CREATE) == InitialStatus.HOLD)
        check(f.stages == if (allowed) 1 else 0)
        if (allowed) {
            check(initialOffer(f.state) == InitialStatus.HOLD)
            check(InitialRequest(e).submit(f, choice) == InitialStatus.HOLD)
        }
        count++
    }
    check(count == 12)
}

private fun verifyChangedState() {
    val conflict = InitialFixture(clean)
    conflict.reference = target
    check(InitialRequest(clean).submit(conflict, InitialChoice.CREATE) == InitialStatus.HOLD)
    check(conflict.stages == 0)
    val changed = listOf(
        clean.copy(inventoryComplete = false), clean.copy(pendingArtifacts = true),
        clean.copy(journal = JournalRead.Invalid), clean.copy(anchor = AnchorObservation.Unavailable),
        clean.copy(snapshot = emptyState.copy(storage = Storage.STAGED)),
        clean.copy(snapshot = emptyState.copy(keys = Keys.UNKNOWN)),
        clean.copy(snapshot = emptyState.copy(policy = Policy.NOT_BLOCKED)),
        clean.copy(target = target.copy(attempt = "another")), clean.copy(history = PriorHistory.UNKNOWN), ready,
    )
    for (state in changed) {
        val f = InitialFixture(state)
        val ticket = InitialRequest(clean)
        check(ticket.submit(f, InitialChoice.CREATE) == InitialStatus.HOLD)
        f.state = clean
        check(ticket.submit(f, InitialChoice.CREATE) == InitialStatus.HOLD && f.stages == 0)
    }
}

private fun verifyContinuity() {
    val f = InitialFixture(ready)
    for (other in listOf(null, target.copy(lineage = "other"), target.copy(database = "old"),
        target.copy(attempt = "previous"), target.copy(binding = target.binding.copy(identity = "lost")),
        target.copy(binding = target.binding.copy(generation = 2)))) {
        f.reference = other
        check(!initialReopenCandidate(f, target))
    }
    f.reference = target
    check(initialReopenCandidate(f, target))
    f.verify = { false }
    check(!initialReopenCandidate(f, target))
    f.verify = { f.reference = null; true }
    check(!initialReopenCandidate(f, target))
    f.reference = target
    f.verify = { f.state = ready.copy(pendingArtifacts = true); true }
    check(!initialReopenCandidate(f, target))
    f.state = ready.copy(snapshot = ready.snapshot.copy(keys = Keys.ABSENT))
    check(!initialReopenCandidate(f, target) && initialOffer(f.state) == InitialStatus.HOLD)
    check(f.stages == 0)
}

fun main() {
    verifyChoices()
    verifyChangedState()
    verifyContinuity()
    println("PASS: initial profile 12 choice combinations, 10 changes, interruption and continuity")
}
