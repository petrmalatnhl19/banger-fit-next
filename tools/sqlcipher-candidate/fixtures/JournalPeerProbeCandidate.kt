package cz.banger.fit.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail

internal class JournalPeerProbeCandidate(private val context: Context) {
    private class PeerConnection : ServiceConnection {
        val connected = LinkedBlockingQueue<IBinder>()
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            connected.add(service)
        }

        override fun onServiceDisconnected(name: ComponentName) = Unit
    }

    private fun assertBlocked(path: File) {
        try {
            JournalExclusiveLockCandidate(path).exclusive { fail("A remote writer already owns this lock") }
            fail("Remote lock was not respected")
        } catch (_: JournalBusyException) {
            // Expected OS-level contention across different processes.
        }
    }

    private fun remotePid(endpoint: Messenger): Int {
        val replies = LinkedBlockingQueue<Int>()
        val handler = Messenger(Handler(Looper.getMainLooper()) { message ->
            replies.add(message.arg1)
            true
        })
        endpoint.send(Message.obtain(null, 1).apply { replyTo = handler })
        return checkNotNull(replies.poll(15, TimeUnit.SECONDS))
    }

    private fun terminatePeerWhileHoldingLock(binder: IBinder, path: File, command: Int, whileHeld: () -> Unit) {
        val endpoint = Messenger(binder)
        val pid = remotePid(endpoint)
        assertTrue(pid > 0)
        assertNotEquals(Process.myPid(), pid)
        assertBlocked(path)
        val death = CountDownLatch(1)
        binder.linkToDeath({ death.countDown() }, 0)
        try {
            whileHeld()
        } finally {
            endpoint.send(Message.obtain(null, command))
            assertTrue("Independent process did not terminate", death.await(15, TimeUnit.SECONDS))
        }
    }

    fun peerIntent(): Intent = Intent().setComponent(
        ComponentName(context.packageName, "cz.banger.fit.data.JournalLockProbeService"),
    )

    fun bindAndTerminate(intent: Intent, path: File, command: Int = 2, whileHeld: () -> Unit = {}) {
        val connection = PeerConnection()
        assertTrue(context.bindService(intent, connection, Context.BIND_AUTO_CREATE))
        try {
            val binder = checkNotNull(connection.connected.poll(15, TimeUnit.SECONDS))
            terminatePeerWhileHoldingLock(binder, path, command, whileHeld)
        } finally {
            // Stop the binding so a replacement service cannot be started for this test.
            context.unbindService(connection)
        }
    }
}
