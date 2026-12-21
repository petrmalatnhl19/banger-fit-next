package cz.banger.fit.data

import android.util.AtomicFile
import cz.banger.fit.data.JournalFileStateCandidate.Kind
import java.io.DataInputStream
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.LinkOption
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Synthetic candidate only. All calls require the same exclusive journal lock and private directory.
 * The caller resolves the exact existing alias; this class never generates or deletes a key.
 * Recovery artifacts are evidence: never read via AtomicFile.openRead or overwrite them.
 */
internal class JournalEnvelopeStoreCandidate(private val path: File, alias: String) {
    private val aad = "banger-fit:synthetic-journal-key:v1:$alias".toByteArray(Charsets.UTF_8)

    private companion object {
        const val VERSION: Byte = 1
        const val NONCE_SIZE = 12
        const val SECRET_SIZE = 32
        const val TAG_BITS = 128
        const val TAG_BYTES = TAG_BITS / 8
        const val ENCODED_SIZE = 1 + NONCE_SIZE + SECRET_SIZE + TAG_BYTES
    }

    private fun fileState(): Kind {
        val base = path.toPath()
        val parent = base.parent
        val partial = listOf(".new", ".bak").any { suffix ->
            JournalFileStateCandidate.kind(base.resolveSibling(base.fileName.toString() + suffix)) != Kind.ABSENT
        }
        return if (parent == null || JournalFileStateCandidate.kind(parent) != Kind.DIRECTORY || partial) {
            Kind.UNKNOWN
        } else {
            JournalFileStateCandidate.kind(base)
        }
    }

    fun inspect(key: SecretKey?): EnvelopeState = when (fileState()) {
        Kind.ABSENT -> EnvelopeState.ABSENT
        Kind.REGULAR -> if (key == null) EnvelopeState.INVALID_OR_PARTIAL else authenticate(key)
        else -> EnvelopeState.UNKNOWN
    }

    private fun authenticate(key: SecretKey): EnvelopeState = try {
        load(key).fill(0)
        EnvelopeState.AUTHENTICATED
    } catch (_: GeneralSecurityException) {
        EnvelopeState.INVALID_OR_PARTIAL
    } catch (_: IOException) {
        EnvelopeState.INVALID_OR_PARTIAL
    } catch (_: IllegalArgumentException) {
        EnvelopeState.INVALID_OR_PARTIAL
    } catch (_: SecurityException) {
        EnvelopeState.UNKNOWN
    }

    /** Caller owns the returned plaintext buffer and must wipe it in finally. */
    fun load(key: SecretKey): ByteArray {
        check(fileState() == Kind.REGULAR) { "Envelope is not an unambiguous regular file" }
        val bytes = ByteArray(ENCODED_SIZE)
        DataInputStream(Files.newInputStream(path.toPath(), LinkOption.NOFOLLOW_LINKS)).use { input ->
            input.readFully(bytes)
            require(input.read() == -1 && bytes[0] == VERSION) { "Invalid envelope format" }
        }
        val nonceEnd = 1 + NONCE_SIZE
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, bytes.copyOfRange(1, nonceEnd)))
        cipher.updateAAD(aad)
        return cipher.doFinal(bytes, nonceEnd, bytes.size - nonceEnd)
    }

    fun writeFresh(key: SecretKey, secret: ByteArray) {
        check(fileState() == Kind.ABSENT) { "Existing or ambiguous envelope must be preserved" }
        require(secret.size == SECRET_SIZE)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        cipher.updateAAD(aad)
        val ciphertext = cipher.doFinal(secret)
        check(cipher.iv.size == NONCE_SIZE && ciphertext.size == SECRET_SIZE + TAG_BYTES)
        writeAtomically(byteArrayOf(VERSION) + cipher.iv + ciphertext)
        val restored = load(key)
        try {
            check(restored.contentEquals(secret)) { "New envelope verification failed" }
        } finally {
            restored.fill(0)
        }
    }

    private fun writeAtomically(encoded: ByteArray) {
        val file = AtomicFile(path)
        val output = file.startWrite()
        try {
            output.write(encoded)
        } catch (failure: IOException) {
            file.failWrite(output)
            throw failure
        }
        file.finishWrite(output)
    }
}
