package cz.banger.fit.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.provider.DocumentsContract
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

private const val POLL_MILLIS = 100L
private const val PICK_BACKUP = 1
private const val WAIT_SECONDS = 15L
private const val READ = Intent.FLAG_GRANT_READ_URI_PERMISSION

private fun readableSelection(context: Context, code: Int, result: Intent?): Uri? {
    if (code != Activity.RESULT_OK || result == null || (result.flags and READ) == 0) return null
    return result.data
        ?.takeIf { it.scheme == "content" && DocumentsContract.isDocumentUri(context, it) }
        ?.takeIf {
            context.checkUriPermission(it, Process.myPid(), Process.myUid(), READ) == PackageManager.PERMISSION_GRANTED
        }
}

/** Non-exported test activity, only staged in the disposable instrumentation APK. */
class SyntheticPickerActivity : Activity() {
    val results = LinkedBlockingQueue<Pair<Int, Uri?>>()

    fun openPicker() {
        val request = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            addFlags(READ)
            putExtra(Intent.EXTRA_LOCAL_ONLY, true)
        }
        startActivityForResult(request, PICK_BACKUP)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_BACKUP) {
            results.add(resultCode to readableSelection(this, resultCode, data))
        }
    }
}

@RunWith(AndroidJUnit4::class)
class BackupPickerCandidateTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Test
    fun systemPickerCancellationLeavesNoSelectionOrNewPersistedGrant() {
        val before = context.contentResolver.persistedUriPermissions.map { it.uri }.toSet()
        val launch = Intent(context, SyntheticPickerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(launch) as SyntheticPickerActivity
        try {
            val automation = instrumentation.uiAutomation
            val opened = automation.executeAndWaitForEvent(
                { instrumentation.runOnMainSync { activity.openPicker() } },
                { event ->
                    event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                        event.packageName?.toString()?.endsWith(".documentsui") == true
                },
                TimeUnit.SECONDS.toMillis(WAIT_SECONDS),
            )
            assertTrue(opened.packageName.toString().endsWith(".documentsui"))
            val deadline = android.os.SystemClock.elapsedRealtime() + TimeUnit.SECONDS.toMillis(WAIT_SECONDS)
            while (automation.rootInActiveWindow?.packageName?.toString() != opened.packageName.toString()) {
                check(android.os.SystemClock.elapsedRealtime() < deadline) { "Picker did not gain focus" }
                instrumentation.waitForIdleSync()
                android.os.SystemClock.sleep(POLL_MILLIS)
            }
            automation.waitForIdle(TimeUnit.SECONDS.toMillis(1), TimeUnit.SECONDS.toMillis(WAIT_SECONDS))
            val root = checkNotNull(automation.rootInActiveWindow)
            assertEquals(opened.packageName.toString(), root.packageName.toString())
            assertTrue(root.childCount > 0)
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            val result = checkNotNull(activity.results.poll(WAIT_SECONDS, TimeUnit.SECONDS))
            assertEquals(Activity.RESULT_CANCELED, result.first)
            assertNull(result.second)
            assertEquals(before, context.contentResolver.persistedUriPermissions.map { it.uri }.toSet())
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            instrumentation.waitForIdleSync()
        }
    }

    @Test
    fun documentReferenceWithoutReadGrantIsRejected() {
        val id = "primary:Download/synthetic-${UUID.randomUUID()}.bngr"
        val uri = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", id)
        val reference = Intent().setData(uri)
        assertFalse(context.contentResolver.persistedUriPermissions.any { it.uri == uri })
        assertEquals(
            PackageManager.PERMISSION_DENIED,
            context.checkUriPermission(uri, Process.myPid(), Process.myUid(), READ),
        )
        assertNull(readableSelection(context, Activity.RESULT_OK, reference))
        reference.addFlags(READ)
        assertNull(readableSelection(context, Activity.RESULT_OK, reference))
        assertNull(readableSelection(context, Activity.RESULT_CANCELED, reference))
    }
}
