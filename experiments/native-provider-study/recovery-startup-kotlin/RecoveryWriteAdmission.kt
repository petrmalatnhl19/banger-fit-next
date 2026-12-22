// Host-only adapter contract. Backend must use the existing shared owner.
// Callbacks are synchronous; never suspend or let database handles escape.
interface RecoveryWriteOwner {
    fun <T> exclusive(block: () -> T): T
    fun verifiedGeneration(): Long?
}
class RecoveryWriteAdmission(private val owner: RecoveryWriteOwner) {
    fun commit(expected: Long, mutation: () -> Unit): Boolean {
        require(expected >= 0)
        return owner.exclusive {
            if (owner.verifiedGeneration() != expected) false
            else {
                mutation()
                true
            }
        }
    }
}
