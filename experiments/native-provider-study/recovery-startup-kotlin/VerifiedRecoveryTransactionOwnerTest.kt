import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private class VerifiedBackendFixture : VerifiedRecoveryBackend {
    private val lock = ReentrantLock()
    val binding = KeyBinding(2, "new", KeyPurpose.DATABASE)
    val record = JournalRecord(
        RecoveryIdentity("synthetic", KeyBinding(1, "old", KeyPurpose.DATABASE), binding),
        4, Phase.COMPLETE,
    )
    var journalState: JournalRead = JournalRead.Present(record)
    var anchorState: AnchorObservation = AnchorObservation.Verified(record)
    var active: KeyBinding? = binding
    var writes = 0
    override fun <T> exclusive(block: () -> T): T = lock.withLock {
        check(lock.holdCount == 1)
        block()
    }
    override fun journal(): JournalRead { check(lock.isHeldByCurrentThread); return journalState }
    override fun anchor(): AnchorObservation { check(lock.isHeldByCurrentThread); return anchorState }
    override fun activeBinding(): KeyBinding? { check(lock.isHeldByCurrentThread); return active }
    override fun transaction(mutation: () -> Unit) {
        check(lock.isHeldByCurrentThread)
        mutation()
        writes++
    }
}

// Startup candidates must not turn missing history into ordinary write permission.
private fun verifyInitialWriteBoundary() {
    val backend = VerifiedBackendFixture()
    val admission = RecoveryTransactionAdmission(VerifiedRecoveryTransactionOwner(backend))
    val empty = Snapshot(Storage.EMPTY, Keys.ABSENT, Phase.NONE, Phase.NONE, Identity.MATCH, Policy.BLOCKED)
    val existing = empty.copy(storage = Storage.EXISTING, keys = Keys.EXISTING_VERIFIED)
    check(classify(empty) == Decision.FRESH_ELIGIBLE)
    check(classify(existing) == Decision.EXISTING_CANDIDATE)
    check(classify(existing.copy(keys = Keys.UNKNOWN)) == Decision.HOLD)
    check(classify(empty.copy(storage = Storage.STAGED)) == Decision.HOLD)

    val absent = JournalRead.Absent
    val noAnchor = AnchorObservation.Absent
    check(compareAnchor(absent, noAnchor) == AnchorDecision.NO_TRANSACTION_EVIDENCE)
    val incomplete = listOf(
        absent to noAnchor,
        absent to AnchorObservation.Unavailable,
        absent to AnchorObservation.Verified(backend.record),
        JournalRead.Present(backend.record) to noAnchor,
        JournalRead.Unavailable to noAnchor,
        JournalRead.Invalid to noAnchor,
    )
    var denied = 0
    for ((journal, anchor) in incomplete) {
        backend.journalState = journal
        backend.anchorState = anchor
        for (binding in listOf(null, backend.record.identity.old, backend.binding)) {
            backend.active = binding
            for (expected in 0L..2L) {
                check(!admission.commit(expected) { error("missing history admitted a mutation") })
                check(backend.writes == 0)
                denied++
            }
        }
    }
    check(denied == 54)
    backend.journalState = JournalRead.Present(backend.record)
    backend.anchorState = AnchorObservation.Verified(backend.record)
    backend.active = backend.binding
    check(admission.commit(2) {})
    check(backend.writes == 1)
    println("PASS: initial write boundary, 54 denials and verified recovery control")
}

fun main() {
    verifyInitialWriteBoundary()
    val backend = VerifiedBackendFixture()
    val admission = RecoveryTransactionAdmission(VerifiedRecoveryTransactionOwner(backend))
    check(!admission.commit(1) { error("stale") })
    check(admission.commit(2) {})
    backend.anchorState = AnchorObservation.AuthenticatedOnly(backend.record)
    check(!admission.commit(2) { error("authenticated but no independent freshness") })
    check(backend.writes == 1)
    backend.anchorState = AnchorObservation.Unavailable
    check(!admission.commit(2) { error("unavailable anchor") })
    backend.anchorState = AnchorObservation.Verified(backend.record)
    backend.active = null
    check(!admission.commit(2) { error("unknown binding") })
    backend.active = backend.binding
    backend.journalState = JournalRead.Invalid
    check(!admission.commit(2) { error("invalid journal") })
    backend.journalState = JournalRead.Present(backend.record)
    check(admission.commit(2) {})
    check(backend.writes == 2)
    println("PASS: verified evidence transaction composition under shared owner; authenticated-only anchor denied")
}
