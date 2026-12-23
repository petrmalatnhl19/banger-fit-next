package cz.banger.fit.data

import cz.banger.fit.data.recoveryshared.JournalAuthenticator
import cz.banger.fit.data.recoveryshared.JournalFileStore
import cz.banger.fit.data.recoveryshared.JournalRead
import cz.banger.fit.data.recoveryshared.JournalRecord
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption

// Synthetic only. The caller supplies the same stable owner used by the database.
internal class JournalPersistentCandidate(
    private val directory: File,
    private val owner: JournalExclusiveLockCandidate,
    private val keys: JournalAuthenticationKeyCandidate,
) {
    private fun existingStore(): JournalFileStore? {
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)) return null
        val key = keys.existing() ?: return null
        return JournalFileStore(directory.toPath(), JournalAuthenticator(key))
    }

    fun read(): JournalRead = owner.exclusive {
        existingStore()?.read() ?: JournalRead.Unavailable
    }

    // False is uncertain or denied. Never create a key or retry blindly.
    fun append(next: JournalRecord, initialAuthorized: Boolean = false): Boolean = owner.exclusive {
        val store = existingStore()
        if (store == null) {
            false
        } else {
            when (store.read()) {
                JournalRead.Absent -> initialAuthorized && store.write(next)
                is JournalRead.Present -> store.write(next)
                else -> false
            }
        }
    }
}
