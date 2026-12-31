package cz.banger.fit.data

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.security.MessageDigest
import java.util.concurrent.Executors

class TransferProbeActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var result: TextView
    private lateinit var send: Button
    private lateinit var receive: Button

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        result = TextView(this).apply {
            text = "BANGER FIT • F5.15\nJen umělý záznam. Veřejný testovací klíč.\n" +
                "Po ověření se testovací databáze odstraní.\nAndroid ${android.os.Build.VERSION.SDK_INT} API"
        }
        send = action("Telefon • Vytvořit testovací zálohu", 1)
        receive = action("Tablet • Ověřit obnovu", 2)
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 96, 36, 36)
            addView(result)
            addView(send)
            addView(receive)
        })
    }

    private fun action(label: String, code: Int) = Button(this).apply {
        text = label
        setOnClickListener {
            val intent = if (code == 1) {
                Intent(Intent.ACTION_CREATE_DOCUMENT).putExtra(Intent.EXTRA_TITLE, "Banger-F515.bin")
            } else {
                Intent(Intent.ACTION_OPEN_DOCUMENT)
            }
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.type = if (code == 1) "application/octet-stream" else "*/*"
            startActivityForResult(intent, code)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        result.text = "Výběr zrušen nebo neplatný."
        val uri = data?.data ?: return
        if (resultCode != RESULT_OK || uri.scheme != "content") return
        send.isEnabled = false
        receive.isEnabled = false
        result.text = "Probíhá kontrola…"
        worker.execute {
            val status = runCatching { transfer(uri, requestCode) }
                .getOrElse { "NEOVĚŘENO • ${it.javaClass.simpleName}" }
            runOnUiThread {
                result.text = status
                send.isEnabled = true
                receive.isEnabled = true
            }
        }
    }

    private fun transfer(uri: Uri, code: Int): String {
        val probe = JournalFreshKeyRestoreCandidateTest(applicationContext)
        val label = if (code == 1) "EXPORT" else "OBNOVA"
        val bytes = if (code == 1) {
            val blob = probe.exportForTransfer()
            checkNotNull(contentResolver.openOutputStream(uri, "wt")).use { it.write(blob) }
            check(blob.contentEquals(readDocument(uri)))
            blob
        } else {
            check(code == 2)
            readDocument(uri).also { probe.verifyPortableRestore(it) }
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val id = digest.take(12).joinToString("") { "%02x".format(it) }
        return "$label OK • F5.15 • ARM64\nKontrolní kód\n$id\nAPI ${android.os.Build.VERSION.SDK_INT}"
    }

    private fun readDocument(uri: Uri): ByteArray =
        checkNotNull(contentResolver.openInputStream(uri)).use { input ->
            readBoundedExport(input).also { check(it.size == priorExport().size) }
        }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }
}
