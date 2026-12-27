package cz.banger.fit.data

import java.io.File
import java.io.FileOutputStream
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption

/** Disposable pointer only. The caller must hold the common owner lock. */
internal object JournalActivePointerCandidate {
    fun replace(pointer: File, alias: String) {
        require(alias.startsWith("banger-fit-synthetic-"))
        val parent = checkNotNull(pointer.parentFile).toPath()
        val staging = Files.createTempFile(parent, ".active-", ".tmp")
        FileOutputStream(staging.toFile()).use {
            it.write(alias.toByteArray(Charsets.US_ASCII))
            it.fd.sync()
        }
        Files.move(staging, pointer.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        FileChannel.open(parent, StandardOpenOption.READ).use { it.force(true) }
    }
}
