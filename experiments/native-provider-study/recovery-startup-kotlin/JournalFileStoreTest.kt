import java.nio.file.Files
import javax.crypto.spec.SecretKeySpec
fun main() {
    val dir = Files.createTempDirectory("journal-study-")
    try {
        val auth = JournalAuthenticator(SecretKeySpec(ByteArray(32){7},"HmacSHA256"))
        val id = RecoveryIdentity("synthetic",KeyBinding(1,"old",KeyPurpose.DATABASE),KeyBinding(2,"new",KeyPurpose.DATABASE))
        val first = JournalRecord(id,0,Phase.INTENT)
        val second = JournalRecord(id,1,Phase.SWITCHED)
        val store = JournalFileStore(dir,auth)
        check(store.read() == JournalRead.Absent)
        check(!store.write(second))
        check(store.write(first))
        check(JournalFileStore(dir,auth).read() == JournalRead.Present(first))
        check(!store.write(first))
        check(!store.write(second.copy(identity=id.copy(transaction="other"))))
        check(store.write(second))
        check(JournalFileStore(dir,auth).read() == JournalRead.Present(second))
        Files.write(dir.resolve("recovery.journal"),ByteArray(453))
        check(store.read() == JournalRead.Invalid)
        check(!store.write(first))
        check(JournalFileStore(dir.resolve("missing"),auth).read() == JournalRead.Unavailable)
        println("PASS: journal file store")
    } finally {
        Files.newDirectoryStream(dir).use { entries -> entries.forEach { Files.deleteIfExists(it) } }
        Files.deleteIfExists(dir)
    }
}
