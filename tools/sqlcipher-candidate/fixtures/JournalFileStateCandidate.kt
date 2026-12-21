package cz.banger.fit.data

import java.io.IOException
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes

/**
 * Candidate probe, invoked only under journal ownership in a verified private directory.
 * Access failures, symlinks and unexpected object types must not be interpreted as absence.
 * Known suffixes only; production must account for all managed temporary paths.
 */
internal object JournalFileStateCandidate {
    private enum class Kind { ABSENT, REGULAR, DIRECTORY, UNKNOWN }

    private fun kind(path: Path): Kind = try {
        val attributes = Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
        when {
            attributes.isRegularFile -> Kind.REGULAR
            attributes.isDirectory -> Kind.DIRECTORY
            else -> Kind.UNKNOWN
        }
    } catch (_: NoSuchFileException) {
        Kind.ABSENT
    } catch (_: IOException) {
        Kind.UNKNOWN
    } catch (_: SecurityException) {
        Kind.UNKNOWN
    }

    fun inspect(main: Path): DatabaseState {
        val parent = main.parent ?: return DatabaseState.UNKNOWN
        if (kind(parent) != Kind.DIRECTORY) return DatabaseState.UNKNOWN
        val primary = kind(main)
        val sidecars = listOf("-wal", "-shm", "-journal").map { suffix ->
            kind(main.resolveSibling(main.fileName.toString() + suffix))
        }
        val allowed = setOf(Kind.ABSENT, Kind.REGULAR)
        if (primary !in allowed || sidecars.any { it !in allowed }) return DatabaseState.UNKNOWN
        return when {
            primary == Kind.REGULAR -> DatabaseState.MAIN_PRESENT
            sidecars.any { it == Kind.REGULAR } -> DatabaseState.ORPHAN_ARTIFACTS
            else -> DatabaseState.ABSENT
        }
    }
}
