// Host-only composition. All observations and mutations share the backend's exclusive interval.
interface VerifiedRecoveryBackend {
    fun <T> exclusive(block: () -> T): T
    fun journal(): JournalRead
    fun anchor(): AnchorObservation
    fun activeBinding(): KeyBinding?
    fun transaction(mutation: () -> Unit)
}

class VerifiedRecoveryTransactionOwner(private val backend: VerifiedRecoveryBackend) : RecoveryTransactionOwner {
    override fun <T> exclusive(block: () -> T): T = backend.exclusive(block)
    override fun verifiedGeneration(): Long? =
        resolveVerifiedGeneration(backend.journal(), backend.anchor(), backend.activeBinding())
    override fun transaction(mutation: () -> Unit) = backend.transaction(mutation)
}
