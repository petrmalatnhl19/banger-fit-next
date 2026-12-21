package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalExclusiveLockCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun competingWriterIsRejectedAndLaterObtainsLock() {
        val path = File.createTempFile("synthetic-journal-", ".lock", context.noBackupFilesDir)
        val holder = JournalExclusiveLockCandidate(path)
        val contender = JournalExclusiveLockCandidate(path)
        val worker = Executors.newSingleThreadExecutor()
        try {
            holder.exclusive {
                val rejected = worker.submit(Callable {
                    try {
                        contender.exclusive { fail("Competing writer acquired held lock") }
                        false
                    } catch (_: JournalBusyException) {
                        true
                    }
                })
                assertTrue(rejected.get(5, TimeUnit.SECONDS))
            }
            assertEquals("released", contender.exclusive { "released" })
            assertTrue(path.isFile)
        } finally {
            worker.shutdownNow()
            assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS))
            // Random test file only; production lock files must remain stable.
            assertTrue(path.delete())
        }
    }

    @Test
    fun callbackFailureReleasesLockWithoutRemovingFile() {
        val path = File.createTempFile("synthetic-journal-", ".lock", context.noBackupFilesDir)
        val lock = JournalExclusiveLockCandidate(path)
        var completed = false
        try {
            try {
                lock.exclusive<Unit> {
                    throw IOException("Synthetic callback failure")
                }
                fail("Callback failure was swallowed")
            } catch (expected: IOException) {
                assertEquals("Synthetic callback failure", expected.message)
            }
            assertTrue(path.isFile)
            JournalExclusiveLockCandidate(path).exclusive { completed = true }
            assertTrue(completed)
        } finally {
            assertTrue(path.delete())
            assertFalse(path.exists())
        }
    }

    @Test
    fun nestedWriterRejectedBeforeOpeningAnotherDescriptor() {
        val path = File.createTempFile("synthetic-journal-", ".lock", context.noBackupFilesDir)
        val unused = File(context.noBackupFilesDir, "synthetic-lock-${UUID.randomUUID()}")
        val holder = JournalExclusiveLockCandidate(path)
        val nested = JournalExclusiveLockCandidate(unused)
        try {
            holder.exclusive {
                try {
                    nested.exclusive { fail("Nested initialization permitted") }
                    fail("Nested initialization was not rejected")
                } catch (_: JournalBusyException) {
                    assertFalse(unused.exists())
                }
            }
            nested.exclusive { assertTrue(unused.isFile) }
        } finally {
            assertTrue(path.delete())
            if (unused.exists()) assertTrue(unused.delete())
        }
    }
}
