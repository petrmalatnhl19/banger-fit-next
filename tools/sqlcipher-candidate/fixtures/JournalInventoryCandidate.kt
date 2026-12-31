package cz.banger.fit.data

import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.security.KeyStore

// Disposable private fixture paths only. No classification authorizes a write.
internal class JournalInventoryCandidate(
    private val owner: Path,
    private val generation: Path,
    private val keys: KeyStore,
) {
    enum class Status { EMPTY_OBSERVED, EVIDENCE, UNAVAILABLE }

    enum class Reason { BUSY, KEYSTORE, IO, ACCESS, OTHER }

    data class Report(
        val status: Status,
        val ownerEntries: Set<String> = emptySet(),
        val generationEntries: Set<String> = emptySet(),
        val syntheticAliases: Int = 0,
        val reason: Reason? = null,
    )

    private fun requirePrivatePath(path: Path) {
        check(path.isAbsolute && path.toRealPath() == path && Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS))
    }

    private fun entries(root: Path): Set<String> = Files.newDirectoryStream(root).use { stream ->
        val names = mutableSetOf<String>()
        for (entry in stream) {
            check(Files.isRegularFile(entry, LinkOption.NOFOLLOW_LINKS))
            names.add(entry.fileName.toString())
        }
        names
    }

    fun inspect(): Report = try {
        requirePrivatePath(owner)
        val lock = JournalExclusiveLockCandidate(owner.resolve("journal.lock").toFile())
        lock.existingOnly {
            requirePrivatePath(generation)
            val root = entries(owner)
            check("journal.lock" in root)
            val files = if (owner == generation) root - "journal.lock" else entries(generation)
            val aliases = keys.aliases().asSequence().count { it.startsWith("banger-fit-synthetic-") }
            val evidence = root - "journal.lock"
            val status = if (files.isEmpty() && evidence.isEmpty() && aliases == 0) {
                Status.EMPTY_OBSERVED
            } else {
                Status.EVIDENCE
            }
            Report(status, evidence, files, aliases)
        }
    } catch (failure: Exception) {
        Report(Status.UNAVAILABLE, reason = classifyFailure(failure))
    }

    // Keep only a category. Exception messages may contain paths or aliases.
    private fun classifyFailure(failure: Exception): Reason = when (failure) {
        is JournalBusyException, is java.nio.channels.OverlappingFileLockException -> Reason.BUSY
        is java.security.KeyStoreException -> Reason.KEYSTORE
        is java.io.IOException -> Reason.IO
        is SecurityException -> Reason.ACCESS
        else -> Reason.OTHER
    }
}
