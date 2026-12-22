import javax.crypto.spec.SecretKeySpec
fun main() {
    val auth = JournalAuthenticator(SecretKeySpec(ByteArray(32){1},"HmacSHA256"))
    val wrong = JournalAuthenticator(SecretKeySpec(ByteArray(32){2},"HmacSHA256"))
    val id = RecoveryIdentity("synthetic",KeyBinding(1,"old",KeyPurpose.DATABASE),KeyBinding(2,"new",KeyPurpose.DATABASE))
    val record = JournalRecord(id,0,Phase.INTENT)
    val sealed = auth.seal(record)
    check(auth.open(sealed) == record)
    check(wrong.open(sealed) == null)
    for (i in sealed.indices) {
        val modified = sealed.copyOf()
        modified[i] = (modified[i].toInt() xor 1).toByte()
        check(auth.open(modified) == null)
        check(auth.open(sealed.copyOf(i)) == null)
    }
    check(auth.open(sealed + byteArrayOf(0)) == null)
    check(auth.open(ByteArray(453)) == null)
    println("PASS: journal authentication and tamper rejection")
}
