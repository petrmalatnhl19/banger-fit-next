package cz.banger.fit.data

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

private const val POLL_MILLIS = 100L
private const val MAX_BACK_STEPS = 4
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

private fun android.app.UiAutomation.pickerWindow(
    picker: String,
    trace: PickerWindowTrace,
): AccessibilityNodeInfo? {
    val root = rootInActiveWindow
    val state = when {
        root == null -> PickerWindowTrace.State.MISSING
        root.packageName?.toString() != picker -> PickerWindowTrace.State.OTHER
        root.childCount <= 0 -> PickerWindowTrace.State.EMPTY
        else -> PickerWindowTrace.State.POPULATED
    }
    trace.sample(state, SystemClock.elapsedRealtime())
    return root.takeIf { state == PickerWindowTrace.State.POPULATED }
}

/** Non-exported test activity, only staged in the disposable instrumentation APK. */
class SyntheticPickerActivity : Activity() {
    val results = LinkedBlockingQueue<Pair<Int, Uri?>>()

    fun openPicker(folder: Uri? = null) {
        val request = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            addFlags(READ)
            if (folder != null) putExtra(DocumentsContract.EXTRA_INITIAL_URI, folder)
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

    private fun openAndAwaitPicker(activity: SyntheticPickerActivity, folder: Uri? = null): String {
        val automation = instrumentation.uiAutomation
        val started = SystemClock.elapsedRealtime()
        val picker = try {
            awaitWindowEvent(activity, folder)
        } catch (timeout: TimeoutException) {
            val elapsed = SystemClock.elapsedRealtime() - started
            error("DocumentsUI event timeout after ${elapsed}ms (${timeout.javaClass.simpleName})")
        }
        val trace = PickerWindowTrace(SystemClock.elapsedRealtime())
        val deadline = SystemClock.elapsedRealtime() + TimeUnit.SECONDS.toMillis(WAIT_SECONDS)
        val quiet = TimeUnit.SECONDS.toMillis(1)
        while (deadline - SystemClock.elapsedRealtime() > quiet) {
            check(activity.results.isEmpty()) {
                "Picker returned early: ${trace.report(SystemClock.elapsedRealtime())}"
            }
            val root = automation.pickerWindow(picker, trace)
            if (root != null) {
                val remaining = deadline - SystemClock.elapsedRealtime()
                if (remaining <= quiet) break
                awaitPickerIdle(quiet, remaining, trace)
                if (automation.pickerWindow(picker, trace)?.windowId == root.windowId) return picker
                trace.changedAfterIdle()
            }
            SystemClock.sleep(POLL_MILLIS)
        }
        error("DocumentsUI unstable: ${trace.report(SystemClock.elapsedRealtime())}")
    }

    private fun awaitPickerIdle(quiet: Long, remaining: Long, trace: PickerWindowTrace) {
        try {
            instrumentation.uiAutomation.waitForIdle(quiet, remaining)
        } catch (timeout: TimeoutException) {
            val summary = trace.report(SystemClock.elapsedRealtime())
            error("DocumentsUI idle ${timeout.javaClass.simpleName}: $summary")
        }
    }

    private fun awaitWindowEvent(activity: SyntheticPickerActivity, folder: Uri?): String {
        val opened = instrumentation.uiAutomation.executeAndWaitForEvent(
            { instrumentation.runOnMainSync { activity.openPicker(folder) } },
            { event ->
                event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                    event.packageName?.toString()?.endsWith(".documentsui") == true
            },
            TimeUnit.SECONDS.toMillis(WAIT_SECONDS),
        )
        return checkNotNull(opened.packageName).toString()
    }

    private fun visibleFixture(name: String, picker: String): AccessibilityNodeInfo? {
        val root = instrumentation.uiAutomation.rootInActiveWindow
        if (root == null || root.packageName?.toString() != picker) return null
        return root.findAccessibilityNodeInfosByText(name).singleOrNull {
            it.isVisibleToUser && it.text?.toString() == name
        }
    }

    private fun selectFixture(name: String, picker: String) {
        val deadline = android.os.SystemClock.elapsedRealtime() + TimeUnit.SECONDS.toMillis(WAIT_SECONDS)
        val automation = instrumentation.uiAutomation
        while (android.os.SystemClock.elapsedRealtime() < deadline) {
            if (visibleFixture(name, picker) != null) {
                // Downloads can replace the result tree while the initial loader finishes.
                val remaining = deadline - android.os.SystemClock.elapsedRealtime()
                if (remaining <= TimeUnit.SECONDS.toMillis(1)) break
                automation.waitForIdle(TimeUnit.SECONDS.toMillis(1), remaining)
                val match = visibleFixture(name, picker)
                if (match != null) {
                    val row = generateSequence(match) { it.parent }.first { it.isClickable }
                    assertTrue(row.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                    return
                }
            }
            android.os.SystemClock.sleep(POLL_MILLIS)
        }
        val focused = automation.rootInActiveWindow?.packageName?.toString() == picker
        error("Synthetic document not stable in Downloads, picker focused=$focused")
    }

    private fun pickFixture(name: String): Uri {
        val launch = Intent(context, SyntheticPickerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(launch) as SyntheticPickerActivity
        try {
            val folder = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Download")
            val picker = openAndAwaitPicker(activity, folder)
            selectFixture(name, picker)
            val result = checkNotNull(activity.results.poll(WAIT_SECONDS, TimeUnit.SECONDS))
            assertEquals(Activity.RESULT_OK, result.first)
            val selected = checkNotNull(result.second)
            context.contentResolver.takePersistableUriPermission(selected, READ)
            return selected
        } finally {
            instrumentation.runOnMainSync { activity.finishAndRemoveTask() }
            instrumentation.waitForIdleSync()
        }
    }

    private fun verifyRelease(selected: Uri, bytes: ByteArray) {
        val resolver = context.contentResolver
        try {
            assertTrue(resolver.persistedUriPermissions.any { it.uri == selected && it.isReadPermission })
            checkNotNull(resolver.openInputStream(selected)).use {
                org.junit.Assert.assertArrayEquals(bytes, it.readBytes())
            }
        } finally {
            resolver.releasePersistableUriPermission(selected, READ)
        }
        awaitGrantLoss(selected)
        try {
            resolver.openInputStream(selected)?.close()
            org.junit.Assert.fail("Document reopened without a grant")
        } catch (_: SecurityException) {
            assertNull(readableSelection(context, Activity.RESULT_OK, Intent().setData(selected).addFlags(READ)))
        }
    }

    private fun awaitGrantLoss(selected: Uri) {
        val resolver = context.contentResolver
        val deadline = android.os.SystemClock.elapsedRealtime() + TimeUnit.SECONDS.toMillis(WAIT_SECONDS)
        while (context.checkUriPermission(selected, Process.myPid(), Process.myUid(), READ) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            check(android.os.SystemClock.elapsedRealtime() < deadline) { "Temporary grant survived task removal" }
            android.os.SystemClock.sleep(POLL_MILLIS)
        }
        assertFalse(resolver.persistedUriPermissions.any { it.uri == selected })
    }

    internal fun readPrefixAndRelease(selected: Uri, bytes: ByteArray): ByteArray {
        val resolver = context.contentResolver
        val prefix = ByteArray(bytes.size / 2)
        try {
            assertTrue(resolver.persistedUriPermissions.any { it.uri == selected && it.isReadPermission })
            checkNotNull(resolver.openInputStream(selected)).use {
                java.io.DataInputStream(it).readFully(prefix)
            }
            org.junit.Assert.assertArrayEquals(bytes.copyOf(prefix.size), prefix)
        } finally {
            resolver.releasePersistableUriPermission(selected, READ)
        }
        awaitGrantLoss(selected)
        return prefix
    }

    @Test
    fun selectedBackupLosesAccessAfterReadGrantRelease() = withSelectedBackup(::verifyRelease)

    internal fun withSelectedBackup(block: (Uri, ByteArray) -> Unit) =
        withReselectableBackup { selected, bytes, _ -> block(selected, bytes) }

    internal fun withReselectableBackup(block: (Uri, ByteArray, () -> Uri) -> Unit) {
        val resolver = context.contentResolver
        val bytes = priorExport()
        val name = "bf-${UUID.randomUUID()}.bngr"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val source = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
        try {
            checkNotNull(resolver.openOutputStream(source)).use { it.write(bytes) }
            val publish = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
            assertEquals(1, resolver.update(source, publish, null, null))
            val selectedUris = mutableSetOf<Uri>()
            val select = { pickFixture(name).also { selectedUris.add(it) } }
            try {
                block(select(), bytes, select)
            } finally {
                releaseSelectedGrants(selectedUris)
            }
            checkNotNull(resolver.openInputStream(source)).use {
                org.junit.Assert.assertArrayEquals(bytes, it.readBytes())
            }
        } finally {
            assertEquals(1, resolver.delete(source, null, null))
        }
    }

    private fun releaseSelectedGrants(selectedUris: Set<Uri>) {
        val resolver = context.contentResolver
        selectedUris.forEach { selected ->
            if (resolver.persistedUriPermissions.any { it.uri == selected && it.isReadPermission }) {
                resolver.releasePersistableUriPermission(selected, READ)
            }
        }
    }

    private fun cancelPicker(activity: SyntheticPickerActivity, picker: String): Pair<Int, Uri?> {
        val automation = instrumentation.uiAutomation
        repeat(MAX_BACK_STEPS) {
            if (activity.results.isEmpty() && automation.rootInActiveWindow?.packageName?.toString() == picker) {
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            }
            val result = activity.results.poll(1, TimeUnit.SECONDS)
            if (result != null) return result
        }
        return checkNotNull(activity.results.poll(WAIT_SECONDS, TimeUnit.SECONDS))
    }

    @Test
    fun systemPickerCancellationLeavesNoSelectionOrNewPersistedGrant() {
        val before = context.contentResolver.persistedUriPermissions.map { it.uri }.toSet()
        val launch = Intent(context, SyntheticPickerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(launch) as SyntheticPickerActivity
        try {
            val picker = openAndAwaitPicker(activity)
            val result = cancelPicker(activity, picker)
            assertEquals(Activity.RESULT_CANCELED, result.first)
            assertNull(result.second)
            assertEquals(before, context.contentResolver.persistedUriPermissions.map { it.uri }.toSet())
        } finally {
            instrumentation.runOnMainSync { activity.finishAndRemoveTask() }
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
