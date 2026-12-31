package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.data.JournalInventoryCandidate.Status
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyStore
import java.util.UUID
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalInventoryCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun files(root: Path) = Files.newDirectoryStream(root).use { entries ->
        entries.associate { it.fileName.toString() to Files.readAllBytes(it).toList() }
    }

    private fun aliases(keys: KeyStore) = keys.aliases().asSequence().toSet()

    private fun fixture(block: (Path, KeyStore) -> Unit) {
        val root = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-").toRealPath()
        try {
            block(root, KeyStore.getInstance("AndroidKeyStore").apply { load(null) })
        } finally {
            check(root.toFile().deleteRecursively())
        }
    }

    private fun inspect(root: Path, keys: KeyStore, expected: Status) {
        val before = files(root)
        val names = aliases(keys)
        val inventory = JournalInventoryCandidate(root, root, keys)
        repeat(2) {
            val report = inventory.inspect()
            check(report.status == expected)
            if (expected != Status.UNAVAILABLE) {
                check(report.syntheticAliases == names.count { it.startsWith("banger-fit-synthetic-") })
                check(report.generationEntries == before.keys - "journal.lock")
            }
            check(before == files(root))
            check(names == aliases(keys))
        }
    }

    @Test
    fun missingAndBusyLockLeaveStorageUnchanged() = fixture { root, keys ->
        inspect(root, keys, Status.UNAVAILABLE)
        val lock = Files.write(root.resolve("journal.lock"), byteArrayOf(1))
        JournalExclusiveLockCandidate(lock.toFile()).exclusive {
            check(JournalInventoryCandidate(root, root, keys).inspect().status == Status.UNAVAILABLE)
        }
        check(files(root) == mapOf("journal.lock" to listOf(1.toByte())))
        val evidence = aliases(keys).any { it.startsWith("banger-fit-synthetic-") }
        inspect(root, keys, if (evidence) Status.EVIDENCE else Status.EMPTY_OBSERVED)
    }

    @Test
    fun existingAliasAndRecoveryArtifactsSurviveInventory() = fixture { root, keys ->
        val lock = Files.createFile(root.resolve("journal.lock"))
        val owner = JournalExclusiveLockCandidate(lock.toFile())
        val alias = "banger-fit-synthetic-journal-auth-" + UUID.randomUUID()
        val key = JournalAuthenticationKeyCandidate(alias, keys)
        check(!keys.containsAlias(alias))
        try {
            owner.existingOnly { key.createFresh() }
            check(alias in aliases(keys))
            inspect(root, keys, Status.EVIDENCE)
            for (name in listOf("journal.db-wal", "journal.envelope.new", "initialization.marker.bak",
                ".active-1.tmp", ".journal-1.tmp")) {
                Files.write(root.resolve(name), byteArrayOf(3, 5))
            }
            inspect(root, keys, Status.EVIDENCE)
            owner.existingOnly { check(key.existing() != null) }
        } finally {
            owner.existingOnly {
                if (keys.containsAlias(alias)) keys.deleteEntry(alias)
                check(!keys.containsAlias(alias))
            }
        }
    }

    @Test
    fun remoteLockBlocksInventoryUntilPeerDeath() = fixture { root, keys ->
        val lock = Files.write(root.resolve("journal.lock"), byteArrayOf(7))
        val peer = JournalPeerProbeCandidate(context)
        val intent = peer.peerIntent().putExtra("pendingDirectory", root.fileName.toString())
        val names = aliases(keys)
        val expected = mapOf(
            "journal.lock" to listOf(7.toByte()),
            "initialization.marker" to listOf(1.toByte()),
        )
        var checks = 0
        peer.bindAndTerminate(intent, lock.toFile()) {
            repeat(2) {
                val report = JournalInventoryCandidate(root, root, keys).inspect()
                check(report.status == Status.UNAVAILABLE && report.reason == JournalInventoryCandidate.Reason.BUSY)
                check(report.ownerEntries.isEmpty() && report.generationEntries.isEmpty())
                check(files(root) == expected && aliases(keys) == names)
                checks++
            }
        }
        check(checks == 2)
        inspect(root, keys, Status.EVIDENCE)
        check(files(root) == expected && aliases(keys) == names)
    }
}
