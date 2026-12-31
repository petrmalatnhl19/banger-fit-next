package cz.banger.fit.data

import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.domain.ActivityJournalEntry
import cz.banger.fit.domain.ActivityKind
import java.nio.file.Files
import java.security.KeyStore
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

// Disposable instrumentation only. The injected generation is not a trusted reference.
private class ChangedGeneration : IllegalStateException("Synthetic generation changed")

private class RepositoryProbe(private val backend: JournalIntegratedBackendCandidate) {
    val generation = AtomicLong(1)
    var beforeCommit: suspend () -> Unit = {}

    // Called on the instrumentation thread. Only materialized values leave the transaction.
    fun <T : Any> access(expected: Long, operation: suspend RoomJournalRepository.() -> T): T? {
        require(expected >= 0)
        var result: T? = null
        val admitted = backend.withAdmittedDatabase({ generation.get() == expected }) { db ->
            result = runBlocking {
                db.withTransaction {
                    verify(expected)
                    val value = RoomJournalRepository(db.journalDao()).operation()
                    beforeCommit()
                    currentCoroutineContext().ensureActive()
                    verify(expected)
                    value
                }
            }
        }
        return if (admitted) checkNotNull(result) else null
    }

    private fun verify(expected: Long) {
        if (generation.get() != expected) throw ChangedGeneration()
    }
}

@RunWith(AndroidJUnit4::class)
class JournalRepositoryAccessTest {
    private val day = LocalDate.ofEpochDay(20000)
    private val entry = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day)

    private fun fixture(block: (RepositoryProbe) -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val alias = "banger-fit-synthetic-" + UUID.randomUUID()
        check(!keys.containsAlias(alias))
        val root = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        try {
            val backend = JournalIntegratedBackendCandidate(context, root, alias)
            check(JournalKeyLifecycleCandidate(backend).activate(true) == KeyActivation.INITIALIZED)
            block(RepositoryProbe(backend))
        } finally {
            if (keys.containsAlias(alias)) keys.deleteEntry(alias)
            check(root.deleteRecursively())
        }
    }

    @Test
    fun deniedAccessDiffersFromEmptyMissingAndDuplicate() = fixture { probe ->
        check(probe.access(1) { listBetween(day, day) } == emptyList<ActivityJournalEntry>())
        check(probe.access(0) { insert(entry) } == null)
        check(probe.access(1) { insert(entry) } == true)
        check(probe.access(1) { insert(entry) } == false)
        check(probe.access(0) { listBetween(day, day) } == null)
        check(probe.access(0) { delete(entry.id) } == null)
        check(probe.access(1) { listBetween(day, day) } == listOf(entry))
        check(probe.access(1) { delete(entry.id) } == true)
        check(probe.access(1) { delete(entry.id) } == false)
    }

    @Test
    fun changedGenerationRollsBackInsertAndDelete() = fixture { probe ->
        probe.beforeCommit = { probe.generation.incrementAndGet() }
        val insertFailure = runCatching { probe.access(1) { insert(entry) } }.exceptionOrNull()
        check(insertFailure is ChangedGeneration)
        probe.beforeCommit = {}
        check(probe.access(2) { insert(entry) } == true)
        probe.beforeCommit = { probe.generation.incrementAndGet() }
        val deleteFailure = runCatching { probe.access(2) { delete(entry.id) } }.exceptionOrNull()
        check(deleteFailure is ChangedGeneration)
        probe.beforeCommit = {}
        check(probe.access(3) { listBetween(day, day) } == listOf(entry))
    }

    @Test
    fun cancelledDeletePreservesCommittedActivity() = fixture { probe ->
        check(probe.access(1) { insert(entry) } == true)
        probe.beforeCommit = { currentCoroutineContext().cancel() }
        val failure = runCatching { probe.access(1) { delete(entry.id) } }.exceptionOrNull()
        check(failure is CancellationException)
        probe.beforeCommit = {}
        check(probe.access(1) { listBetween(day, day) } == listOf(entry))
    }
}
