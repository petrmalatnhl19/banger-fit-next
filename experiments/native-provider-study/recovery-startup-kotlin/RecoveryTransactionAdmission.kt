// Host contract only: transaction returns only after commit; exceptions propagate.
interface RecoveryTransactionOwner : RecoveryWriteOwner {
    fun transaction(mutation: () -> Unit)
}
class RecoveryTransactionAdmission(private val owner: RecoveryTransactionOwner) {
    fun commit(expected: Long, mutation: () -> Unit): Boolean {
        require(expected >= 0)
        return owner.exclusive {
            if (owner.verifiedGeneration() != expected) false
            else {
                owner.transaction(mutation)
                true
            }
        }
    }
}
