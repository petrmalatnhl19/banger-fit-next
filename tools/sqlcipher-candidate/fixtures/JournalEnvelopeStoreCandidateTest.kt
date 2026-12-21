package cz.banger.fit.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalEnvelopeStoreCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun generate(alias: String): SecretKey =
        KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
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

    private fun withStore(block: (File, String, SecretKey, ByteArray) -> Unit) {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-envelope-").toFile()
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = ByteArray(32).also { SecureRandom().nextBytes(it) }
        try {
            check(!keyStore.containsAlias(alias))
            block(File(directory, "journal.envelope"), alias, generate(alias), secret)
        } finally {
            secret.fill(0)
            if (keyStore.containsAlias(alias)) keyStore.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }

    private fun expectBlocked(block: () -> Unit) {
        try {
            block()
            fail("Existing evidence was overwritten")
        } catch (_: IllegalStateException) {
            // Expected fail-closed rejection.
        }
    }

    @Test
    fun freshEnvelopeAuthenticatesAndCannotBeReplaced() = withStore { path, alias, key, secret ->
        val store = JournalEnvelopeStoreCandidate(path, alias)
        assertEquals(EnvelopeState.ABSENT, store.inspect(null))
        store.writeFresh(key, secret)
        val encoded = path.readBytes()
        val reopened = JournalEnvelopeStoreCandidate(path, alias)
        assertEquals(EnvelopeState.AUTHENTICATED, reopened.inspect(key))
        assertEquals(EnvelopeState.INVALID_OR_PARTIAL, reopened.inspect(null))
        assertEquals(
            EnvelopeState.INVALID_OR_PARTIAL,
            JournalEnvelopeStoreCandidate(path, "$alias-other").inspect(key),
        )
        val restored = reopened.load(key)
        try {
            assertArrayEquals(secret, restored)
        } finally {
            restored.fill(0)
        }
        expectBlocked { reopened.writeFresh(key, secret) }
        assertArrayEquals(encoded, path.readBytes())
    }

    @Test
    fun corruptAndPartialEnvelopeEvidenceIsPreserved() = withStore { path, alias, key, secret ->
        val store = JournalEnvelopeStoreCandidate(path, alias)
        store.writeFresh(key, secret)
        val encoded = path.readBytes()
        val damaged = encoded.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        for (invalid in listOf(damaged, encoded.copyOf(60), encoded + byteArrayOf(0))) {
            path.writeBytes(invalid)
            assertEquals(EnvelopeState.INVALID_OR_PARTIAL, store.inspect(key))
            expectBlocked { store.writeFresh(key, secret) }
            assertArrayEquals(invalid, path.readBytes())
        }
        assertTrue(path.delete())
        val partial = File(path.parentFile, path.name + ".new")
        partial.writeBytes(encoded)
        assertEquals(EnvelopeState.UNKNOWN, store.inspect(key))
        expectBlocked { store.writeFresh(key, secret) }
        assertFalse(path.exists())
        assertArrayEquals(encoded, partial.readBytes())
    }
}
