package cz.banger.fit.data

import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.LinkOption
import cz.banger.fit.data.JournalFileStateCandidate.Kind

/**
 * Candidate marker in a verified private directory. Caller must hold journal ownership.
 * Reads never invoke AtomicFile recovery, which could mutate existing evidence.
 * Any ambiguous base or recovery artifact blocks automatic transitions.
 */
internal class JournalInitializationMarkerCandidate(private val marker: File) {
    fun inspect(): InitializationState {
        val path = marker.toPath()
        val parent = path.parent
        val hasRecoveryArtifact = listOf(".new", ".bak").any { suffix ->
            JournalFileStateCandidate.kind(path.resolveSibling(path.fileName.toString() + suffix)) != Kind.ABSENT
        }
        return when {
            parent == null || JournalFileStateCandidate.kind(parent) != Kind.DIRECTORY -> InitializationState.UNKNOWN
            hasRecoveryArtifact -> InitializationState.UNKNOWN
            else -> when (JournalFileStateCandidate.kind(path)) {
                Kind.ABSENT -> InitializationState.ABSENT
                Kind.REGULAR -> readExisting()
                else -> InitializationState.UNKNOWN
            }
        }
    }

    private fun readExisting(): InitializationState = try {
        Files.newInputStream(marker.toPath(), LinkOption.NOFOLLOW_LINKS).use { input ->
            val first = input.read()
            when {
                input.read() != -1 -> InitializationState.UNKNOWN
                first == 1 -> InitializationState.PENDING
                first == 2 -> InitializationState.READY
                else -> InitializationState.UNKNOWN
            }
        }
    } catch (_: IOException) {
        InitializationState.UNKNOWN
    } catch (_: SecurityException) {
        InitializationState.UNKNOWN
    }

    fun persistPending() = writeTransition(InitializationState.ABSENT, InitializationState.PENDING, 1)
    fun persistReady() = writeTransition(InitializationState.PENDING, InitializationState.READY, 2)

    private fun writeTransition(expected: InitializationState, target: InitializationState, value: Int) {
        check(inspect() == expected) { "Unexpected initialization marker state" }
        val file = AtomicFile(marker)
        val output = file.startWrite()
        try {
            output.write(value)
        } catch (failure: IOException) {
            file.failWrite(output)
            throw failure
        }
        file.finishWrite(output)
        check(inspect() == target) { "Initialization marker write not verified" }
    }
}
