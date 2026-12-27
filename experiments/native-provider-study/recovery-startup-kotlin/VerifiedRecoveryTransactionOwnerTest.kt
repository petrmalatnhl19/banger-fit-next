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

fun main() {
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
