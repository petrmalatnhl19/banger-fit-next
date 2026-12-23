import java.nio.file.Files
import javax.crypto.spec.SecretKeySpec

// Simulated restart and rollback; not a process-kill or power-loss test.
fun main() {
    val dir = Files.createTempDirectory("journal-restart-")
    try {
        val auth = JournalAuthenticator(SecretKeySpec(ByteArray(32){9},"HmacSHA256"))
        val id = RecoveryIdentity("synthetic",KeyBinding(1,"old",KeyPurpose.DATABASE),KeyBinding(2,"new",KeyPurpose.DATABASE))
        val first = JournalRecord(id,0,Phase.INTENT)
        val second = JournalRecord(id,1,Phase.SWITCHED)
        val target = dir.resolve("recovery.journal")
        check(JournalFileStore(dir,auth).write(first))
        val oldBytes = Files.readAllBytes(target)
        val orphan = dir.resolve(".journal-orphan.tmp")
        Files.write(orphan,auth.seal(second))
        check(compareAnchor(JournalFileStore(dir,auth).read(),AnchorObservation.Verified(first)) == AnchorDecision.HOLD)
        check(!JournalFileStore(dir,auth).write(second))
        check(Files.readAllBytes(target).contentEquals(oldBytes))
        check(Files.readAllBytes(orphan).contentEquals(auth.seal(second)))
        // Test harness only: remove synthetic evidence to exercise the separate rollback scenario.
        Files.delete(orphan)
        check(JournalFileStore(dir,auth).write(second))
        check(compareAnchor(JournalFileStore(dir,auth).read(),AnchorObservation.Verified(first)) == AnchorDecision.HOLD)
        check(compareAnchor(JournalFileStore(dir,auth).read(),AnchorObservation.Verified(second)) == AnchorDecision.MATCH)
        Files.write(target,oldBytes)
        check(compareAnchor(JournalFileStore(dir,auth).read(),AnchorObservation.Verified(second)) == AnchorDecision.HOLD)
        // Explicit limitation: rolling back both observations defeats comparison.
        check(compareAnchor(JournalFileStore(dir,auth).read(),AnchorObservation.Verified(first)) == AnchorDecision.MATCH)
        Files.delete(target)
        check(compareAnchor(JournalFileStore(dir,auth).read(),AnchorObservation.Verified(second)) == AnchorDecision.HOLD)
        println("PASS: simulated journal restart and rollback comparison")
    } finally {
        Files.newDirectoryStream(dir).use { entries -> entries.forEach { Files.deleteIfExists(it) } }
        Files.deleteIfExists(dir)
    }
}
