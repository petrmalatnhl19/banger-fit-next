package cz.banger.fit.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.DataInputStream
import java.io.File
import java.io.IOException
import java.security.KeyStore
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/** Test-only synthetic envelope, not a production key manager or storage implementation. */
@RunWith(AndroidJUnit4::class)
class KeystoreEnvelopeCandidateTest {
    private val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private val aad = "banger-fit:synthetic-journal-key:v1".toByteArray(Charsets.UTF_8)

    private data class Envelope(val iv: ByteArray, val ciphertext: ByteArray)

    private fun generate(alias: String): SecretKey {
        check(!store.containsAlias(alias))
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(
                    alias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                ).setKeySize(256)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build(),
            )
            generateKey()
        }
    }

    private fun wrap(key: SecretKey, secret: ByteArray): Envelope {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        cipher.updateAAD(aad)
        return Envelope(cipher.iv.copyOf(), cipher.doFinal(secret))
    }

    private fun unwrap(alias: String, envelope: Envelope, context: ByteArray = aad): ByteArray {
        require(envelope.iv.size == 12 && envelope.ciphertext.size == 48)
        val key = store.getKey(alias, null) as? SecretKey ?: error("Wrapping key unavailable")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, envelope.iv))
        cipher.updateAAD(context)
        return cipher.doFinal(envelope.ciphertext)
    }

    private fun assertRejected(block: () -> ByteArray) {
        try {
            block().fill(0)
            fail("Authentication unexpectedly succeeded")
        } catch (_: AEADBadTagException) {
            // Expected authentication rejection; other exceptions fail the test.
        }
    }

    @Test
    fun randomNonceRoundTripAndAuthenticatedContext() {
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val secret = ByteArray(32).also { SecureRandom().nextBytes(it) }
        try {
            val key = generate(alias)
            assertNull("Wrapping key must not be exportable", key.encoded)
            val first = wrap(key, secret)
            val second = wrap(key, secret)
            assertEquals(12, first.iv.size)
            assertEquals(48, first.ciphertext.size)
            assertFalse(first.iv.contentEquals(second.iv))
            assertFalse(first.ciphertext.contentEquals(second.ciphertext))
            val restored = unwrap(alias, first)
            try {
                assertArrayEquals(secret, restored)
            } finally {
                restored.fill(0)
            }
            val changed = first.ciphertext.copyOf().also {
                it[it.lastIndex] = (it.last().toInt() xor 1).toByte()
            }
            assertRejected { unwrap(alias, Envelope(first.iv, changed)) }
            assertRejected { unwrap(alias, first, "different-context".toByteArray()) }
        } finally {
            secret.fill(0)
            store.deleteEntry(alias)
        }
    }

    @Test
    fun wrongAndMissingKeyDoNotRegenerate() {
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val otherAlias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val secret = ByteArray(32).also { SecureRandom().nextBytes(it) }
        try {
            val envelope = wrap(generate(alias), secret)
            generate(otherAlias)
            assertRejected { unwrap(otherAlias, envelope) }
            // Only a test-generated, randomized disposable alias is deleted.
            store.deleteEntry(alias)
            try {
                unwrap(alias, envelope).fill(0)
                fail("Missing wrapping key accepted")
            } catch (expected: IllegalStateException) {
                assertEquals("Wrapping key unavailable", expected.message)
            }
            assertFalse(store.containsAlias(alias))
            assertTrue(store.containsAlias(otherAlias))
        } finally {
            secret.fill(0)
            if (store.containsAlias(alias)) store.deleteEntry(alias)
            if (store.containsAlias(otherAlias)) store.deleteEntry(otherAlias)
        }
    }

    // Synthetic format: exactly version(1), GCM nonce(12), ciphertext/tag(48).
    private fun encode(envelope: Envelope): ByteArray = byteArrayOf(1) + envelope.iv + envelope.ciphertext

    private fun decode(bytes: ByteArray): Envelope {
        require(bytes.size == 61 && bytes[0] == 1.toByte())
        return Envelope(bytes.copyOfRange(1, 13), bytes.copyOfRange(13, 61))
    }

    private fun readEnvelope(file: AtomicFile): Envelope {
        val bytes = ByteArray(61)
        DataInputStream(file.openRead()).use { input ->
            input.readFully(bytes)
            require(input.read() == -1)
        }
        return decode(bytes)
    }

    @Test
    fun atomicEnvelopeRoundTripAndFailedWritePreserveKey() {
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val path = File(context.noBackupFilesDir, "$alias.envelope")
        val file = AtomicFile(path)
        val secret = ByteArray(32).also { SecureRandom().nextBytes(it) }
        try {
            val encoded = encode(wrap(generate(alias), secret))
            val output = file.startWrite()
            try {
                output.write(encoded)
            } catch (failure: IOException) {
                file.failWrite(output)
                throw failure
            }
            file.finishWrite(output)
            assertArrayEquals(encoded, path.readBytes())

            // Simulate a controlled failed replacement; all files are test-generated.
            val interrupted = file.startWrite()
            try {
                interrupted.write(byteArrayOf(1, 2, 3))
            } finally {
                file.failWrite(interrupted)
            }

            val restored = unwrap(alias, readEnvelope(AtomicFile(path)))
            try {
                assertArrayEquals(secret, restored)
                assertArrayEquals(encoded, path.readBytes())
            } finally {
                restored.fill(0)
            }
        } finally {
            secret.fill(0)
            if (store.containsAlias(alias)) store.deleteEntry(alias)
            file.delete()
        }
    }

    private fun assertMalformed(bytes: ByteArray) {
        try {
            decode(bytes)
            fail("Malformed envelope accepted")
        } catch (_: IllegalArgumentException) {
            // Expected strict format rejection.
        }
    }

    @Test
    fun strictEnvelopeRejectsTruncationTrailingDataAndUnknownVersion() {
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val secret = ByteArray(32).also { SecureRandom().nextBytes(it) }
        try {
            val bytes = encode(wrap(generate(alias), secret))
            assertMalformed(bytes.copyOf(60))
            assertMalformed(bytes + byteArrayOf(0))
            assertMalformed(bytes.copyOf().also { it[0] = 2 })
            val damaged = bytes.copyOf().also {
                it[it.lastIndex] = (it.last().toInt() xor 1).toByte()
            }
            assertRejected { unwrap(alias, decode(damaged)) }
        } finally {
            secret.fill(0)
            if (store.containsAlias(alias)) store.deleteEntry(alias)
        }
    }
}
