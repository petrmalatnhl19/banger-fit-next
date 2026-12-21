package cz.banger.fit.data

import android.app.Application
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.FileLock

/** Disposable debug-only peer process. Never installed in the shipping application. */
class JournalLockProbeService : Service() {
    private var descriptor: RandomAccessFile? = null
    private var held: FileLock? = null

    private val endpoint = Messenger(Handler(Looper.getMainLooper()) { message ->
        check(Application.getProcessName().endsWith(":journal_probe"))
        // Only same-UID callers can bind to this non-exported fixture.
        when (message.what) {
            1 -> message.replyTo.send(Message.obtain(null, 1, Process.myPid(), 0))
            2 -> Process.killProcess(Process.myPid())
            else -> error("Unknown synthetic lock probe command")
        }
        true
    })

    override fun onBind(intent: Intent): IBinder {
        check(Application.getProcessName().endsWith(":journal_probe"))
        val name = checkNotNull(intent.getStringExtra("fixture"))
        require(name.startsWith("synthetic-peer-") && name.endsWith(".lock") && File(name).name == name)
        val file = RandomAccessFile(File(noBackupFilesDir, name), "rw")
        try {
            check(descriptor == null)
            held = checkNotNull(file.channel.tryLock())
            descriptor = file
        } finally {
            if (descriptor !== file) file.close()
        }
        return endpoint.binder
    }

    override fun onDestroy() {
        try {
            held?.release()
        } finally {
            descriptor?.close()
            super.onDestroy()
        }
    }
}
