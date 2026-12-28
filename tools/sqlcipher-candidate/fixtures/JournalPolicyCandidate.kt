package cz.banger.fit.data

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Disposable runtime settings under the shared lock. No OS permissions or user data. */
internal class JournalPolicyCandidate(private val owner: File) {
    private val state = File(owner, "synthetic-policy")

    fun seed() = persist("allow,consent,synthetic-token,scheduled")

    fun read() = state.readText(Charsets.US_ASCII)

    fun reset(afterDenial: () -> Unit = {}) {
        when (read()) {
            "allow,consent,synthetic-token,scheduled" -> persist("deny,consent,synthetic-token,scheduled")
            "deny,consent,synthetic-token,scheduled" -> Unit
            "deny,none,none,off" -> return
            else -> error("Unrecognized synthetic policy")
        }
        afterDenial()
        persist("deny,none,none,off")
    }

    // Caller holds the owner lock for this read and the entire admitted operation.
    fun isBlocked(): Boolean = try {
        state.isFile && read() == "deny,none,none,off"
    } catch (_: IOException) {
        false
    }

    fun completeIfBlocked(advance: () -> Boolean): Boolean =
        isBlocked() && advance()

    private fun persist(value: String) {
        val temp = Files.createTempFile(owner.toPath(), ".policy-", ".tmp")
        FileOutputStream(temp.toFile()).use {
            it.write(value.toByteArray(Charsets.US_ASCII))
            it.fd.sync()
        }
        Files.move(temp, state.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }
}
