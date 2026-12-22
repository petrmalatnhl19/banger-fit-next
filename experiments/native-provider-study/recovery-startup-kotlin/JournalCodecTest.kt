fun main() {
    val id = RecoveryIdentity("transaction-a",KeyBinding(1,"old",KeyPurpose.DATABASE),KeyBinding(2,"new",KeyPurpose.DATABASE))
    val phases = listOf(Phase.INTENT,Phase.SWITCHED,Phase.DB_VERIFIED,Phase.POLICY_RESET,Phase.COMPLETE)
    for ((i,p) in phases.withIndex()) {
        val record = JournalRecord(id,i.toLong(),p)
        val bytes = JournalCodec.encode(record)
        check(JournalCodec.decode(bytes) == record)
        check(JournalCodec.encode(record).contentEquals(bytes))
        for (n in bytes.indices) check(JournalCodec.decode(bytes.copyOf(n)) == null)
        check(JournalCodec.decode(bytes + byteArrayOf(0)) == null)
        check(JournalCodec.decode(bytes.copyOf().also { it[4] = 2 }) == null)
    }
    val max = JournalRecord(id.copy(transaction="a".repeat(128),old=id.old.copy(identity="b".repeat(128)),replacement=id.replacement.copy(identity="c".repeat(128))),0,Phase.INTENT)
    check(JournalCodec.decode(JournalCodec.encode(max)) == max)
    check(runCatching { JournalCodec.encode(max.copy(identity=id.copy(transaction="invalid space"))) }.isFailure)
    check(JournalCodec.decode(ByteArray(421)) == null)
    println("PASS: canonical journal codec")
}
