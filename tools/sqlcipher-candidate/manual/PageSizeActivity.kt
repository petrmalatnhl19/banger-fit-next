package cz.banger.fit.data

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.system.Os
import android.system.OsConstants
import android.widget.ScrollView
import android.widget.TextView

class PageSizeActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val page = Os.sysconf(OsConstants._SC_PAGESIZE)
        val architecture = System.getProperty("os.arch")
        val provider = runCatching { System.loadLibrary("sqlcipher") }.isSuccess
        val report = TextView(this).apply {
            textSize = 19f
            setPadding(48, 48, 48, 48)
            text = listOf(
                "BANGER FIT • F6.02",
                "Android API ${Build.VERSION.SDK_INT}",
                "Proces: $architecture",
                "Velikost stránky: $page B",
                "SQLCipher: " + if (provider) "načteno" else "chyba načtení",
                "Databázové testy zatím neproběhly.",
            ).joinToString("\n\n")
        }
        setContentView(ScrollView(this).apply {
            addView(report)
            setOnApplyWindowInsetsListener { view, insets ->
                view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                    insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
                insets
            }
        })
    }
}
