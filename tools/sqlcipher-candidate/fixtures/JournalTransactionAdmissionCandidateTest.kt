package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.nio.file.Files
import java.security.KeyStore
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalTransactionAdmissionCandidateTest {
    @Test
    fun staleUnknownAndDuplicateWritesPreserveCommittedRow() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val backend = JournalIntegratedBackendCandidate(context, directory, alias)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(backend).activate(true))
            var generation: Long? = 1
            val adapter = JournalTransactionAdmissionCandidate(backend) { generation }
            val row = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
            val executor = Executors.newSingleThreadExecutor()
            try {
                backend.exclusive {
                    val rejected = executor.submit<Boolean> {
                        try {
                            adapter.insert(1, row)
                            false
                        } catch (_: JournalBusyException) {
                            true
                        }
                    }
                    assertTrue(rejected.get(5, TimeUnit.SECONDS))
                }
            } finally {
                executor.shutdownNow()
                assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS))
            }
            assertFalse(adapter.insert(0, row))
            generation = null
            assertFalse(adapter.insert(1, row))
            generation = 1
            assertTrue(adapter.insert(1, row))
            try {
                adapter.insert(1, row)
                fail("Duplicate insert unexpectedly succeeded")
            } catch (_: android.database.sqlite.SQLiteConstraintException) {
                // Expected constraint failure, not a successful commit.
            }
            backend.withVerifiedDatabase { database ->
                database.openHelper.writableDatabase.query("SELECT COUNT(*) FROM activity_journal").use {
                    assertTrue(it.moveToFirst())
                    assertEquals(1L, it.getLong(0))
                }
            }
        } finally {
            if (keys.containsAlias(alias)) keys.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }
}
