package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import cz.banger.fit.domain.ActivityJournalEntry
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/** Test-only BNGRTEST interoperability codec limited to public synthetic fixtures. */
internal object PortableBackupEnvelopeCandidate {
    private const val HEADER = 86
    private const val WRAPPED = 48
    private const val TAG = 16
    private const val MAX_PAYLOAD = 4096
    private const val KEY_BYTES = 32
    private const val ID_BYTES = 16
    private const val NONCE_BYTES = 12
    private const val ROW = "BNGRROW1|00000000-0000-4000-8000-000000000001|OTHER|2026-01-01"
    private val random = SecureRandom()
    private val magic = "BNGRTEST".toByteArray(Charsets.US_ASCII)
    private val context = "BANGER BACKUP STUDY v1/wrap".toByteArray(Charsets.US_ASCII)
    private val permitted = listOf(
        """{"manifest":1,"records":[]}""",
        """{"manifest":1,"records":[{"id":"synthetic-1","value":"fixture"}]}""",
    ).map { it.toByteArray(Charsets.US_ASCII) }

    private data class Fields(
        val id: ByteArray,
        val salt: ByteArray,
        val wrapNonce: ByteArray,
        val dataNonce: ByteArray,
    )

    private fun ByteBuffer.take(size: Int): ByteArray = ByteArray(size).also { get(it) }

    private fun parse(blob: ByteArray): Fields {
        require(blob.size in (HEADER + WRAPPED + TAG)..(HEADER + WRAPPED + MAX_PAYLOAD + TAG))
        val buffer = ByteBuffer.wrap(blob)
        require(buffer.take(magic.size).contentEquals(magic))
        require(buffer.get() == 1.toByte() && buffer.get() == 1.toByte())
        val fields = Fields(
            buffer.take(ID_BYTES),
            buffer.take(KEY_BYTES),
            buffer.take(NONCE_BYTES),
            buffer.take(NONCE_BYTES),
        )
        val length = buffer.int
        require(length in 1..MAX_PAYLOAD)
        require(blob.size == HEADER + WRAPPED + length + TAG)
        return fields
    }

    private fun hmac(key: ByteArray, data: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").run {
            init(SecretKeySpec(key, "HmacSHA256"))
            doFinal(data)
        }

    private fun wrappingKey(secret: ByteArray, fields: Fields): ByteArray {
        val prk = hmac(fields.salt, secret)
        return try {
            hmac(prk, context + fields.id + byteArrayOf(1))
        } finally {
            prk.fill(0)
        }
    }

    private fun decrypt(key: ByteArray, nonce: ByteArray, aad: ByteArray, body: ByteArray): ByteArray =
        Cipher.getInstance("AES/GCM/NoPadding").run {
            init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG * Byte.SIZE_BITS, nonce))
            updateAAD(aad)
            doFinal(body)
        }

    private fun encrypt(key: ByteArray, nonce: ByteArray, aad: ByteArray, body: ByteArray): ByteArray =
        Cipher.getInstance("AES/GCM/NoPadding").run {
            init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG * Byte.SIZE_BITS, nonce))
            updateAAD(aad)
            doFinal(body)
        }

    private fun fresh(size: Int): ByteArray = ByteArray(size).also { random.nextBytes(it) }

    private fun header(fields: Fields, length: Int): ByteArray =
        ByteBuffer.allocate(HEADER).put(magic).put(1.toByte()).put(1.toByte())
            .put(fields.id).put(fields.salt).put(fields.wrapNonce).put(fields.dataNonce).putInt(length).array()

    fun exportSyntheticRow(entry: ActivityJournalEntry, secret: ByteArray): ByteArray {
        require(secret.size == KEY_BYTES)
        val encoded = "BNGRROW1|${entry.id}|${entry.kind.name}|${entry.day}"
        require(encoded == ROW)
        val fields = Fields(fresh(ID_BYTES), fresh(KEY_BYTES), fresh(NONCE_BYTES), fresh(NONCE_BYTES))
        val key = wrappingKey(secret, fields)
        return try {
            sealRow(fields, key, encoded.toByteArray(Charsets.US_ASCII))
        } finally {
            key.fill(0)
        }
    }

    private fun sealRow(fields: Fields, key: ByteArray, payload: ByteArray): ByteArray {
        val dek = fresh(KEY_BYTES)
        return try {
            val prefix = header(fields, payload.size)
            val wrapped = encrypt(key, fields.wrapNonce, prefix, dek)
            val aad = prefix + wrapped
            aad + encrypt(dek, fields.dataNonce, aad, payload)
        } finally {
            dek.fill(0)
            payload.fill(0)
        }
    }

    private fun unwrap(blob: ByteArray, secret: ByteArray, fields: Fields): ByteArray {
        val key = wrappingKey(secret, fields)
        return try {
            decrypt(key, fields.wrapNonce, blob.copyOfRange(0, HEADER), blob.copyOfRange(HEADER, HEADER + WRAPPED))
        } finally {
            key.fill(0)
        }
    }

    fun unseal(blob: ByteArray, secret: ByteArray): ByteArray = decode(blob, secret, permitted)

    fun syntheticRow(blob: ByteArray, secret: ByteArray): List<String> {
        val payload = decode(blob, secret, listOf(ROW.toByteArray(Charsets.US_ASCII)))
        return try {
            payload.toString(Charsets.US_ASCII).split('|')
        } finally {
            payload.fill(0)
        }
    }

    private fun decode(blob: ByteArray, secret: ByteArray, allowed: List<ByteArray>): ByteArray {
        require(secret.size == KEY_BYTES)
        val fields = parse(blob)
        val dek = unwrap(blob, secret, fields)
        val split = HEADER + WRAPPED
        val payload = try {
            decrypt(dek, fields.dataNonce, blob.copyOfRange(0, split), blob.copyOfRange(split, blob.size))
        } finally {
            dek.fill(0)
        }
        if (allowed.none { it.contentEquals(payload) }) {
            payload.fill(0)
            throw IllegalArgumentException("Unapproved synthetic payload")
        }
        return payload
    }
}

@RunWith(AndroidJUnit4::class)
class PortableBackupEnvelopeCandidateTest {
    private val publicSecret = MessageDigest.getInstance("SHA-256")
        .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))

    private fun hex(value: String): ByteArray = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    // Produced by backup_envelope_study.py with its existing two permitted payloads and public fixture secret.
    private val empty = hex(
            "424e4752544553540101dbeaf390079155bc48ed61aabc6f8e967bd505b896fbab0f5a7047ca8e0c" +
            "ffd7f642b0f28e7983ff0123a2a83ba985e13ab5ddbce4e29211457b94b70168ff1b841ac14a7afb" +
            "08420000001bf5e7a7bbee795165d69a3fbb2b84135aa99631d464a3c43c3d15a945111d74e63169" +
            "f9bf36869cfdce12d3484f6d55ade34d034a179b1dda9e00e198596f23ee33c0ca30fd67830e041c" +
            "2966b9e76af0624acc61c2f710c48e0800",
    )
    private val populated = hex(
            "424e4752544553540101561a655ee5dfd4d6c0608cbe61c28a87d4a942acffd819d8057dc97fb8ee" +
            "66a7f775e52e4bb5fd63efd3963ab50a7b173c6b39b037575f8cebd6d6a7e3488fe38683f546a83f" +
            "9f7a000000419a504c0ff193ab3547baf468f9ca0497fadfb01d973e0c0773b7d1e8cf05830c0e85" +
            "dd822af3a51a58399aec76281b935b55497d2e1a787c7ed53c5df83ec904b7d8f86103f9599610c2" +
            "e68028e7bb52846d0c2146d95ddcbfc8131fa8e9e5917fe5449b4711ff872b1f246cf010e4b78cb9" +
            "9e6f78f72b7809cdd504c2e28f9251",
    )

    private fun altered(input: ByteArray, offset: Int): ByteArray =
        input.copyOf().also { it[offset] = (it[offset].toInt() xor 1).toByte() }

    private fun expectMalformed(blob: ByteArray) {
        try {
            PortableBackupEnvelopeCandidate.unseal(blob, publicSecret)
            fail("Malformed study envelope accepted")
        } catch (_: IllegalArgumentException) {
            // Expected structural rejection, before plaintext is returned.
        }
    }

    private fun expectAuthenticationFailure(blob: ByteArray, secret: ByteArray) {
        try {
            PortableBackupEnvelopeCandidate.unseal(blob, secret)
            fail("Unauthenticated study envelope accepted")
        } catch (_: GeneralSecurityException) {
            // Actual Android JCA authentication failure.
        }
    }

    @Test
    fun pythonPortableFixturesAuthenticateOnAndroidAndRejectTampering() {
        assertArrayEquals(
            """{"manifest":1,"records":[]}""".toByteArray(Charsets.US_ASCII),
            PortableBackupEnvelopeCandidate.unseal(empty, publicSecret),
        )
        assertArrayEquals(
            """{"manifest":1,"records":[{"id":"synthetic-1","value":"fixture"}]}""".toByteArray(Charsets.US_ASCII),
            PortableBackupEnvelopeCandidate.unseal(populated, publicSecret),
        )
        listOf(altered(populated, 8), populated.copyOf(populated.size - 1), populated + byteArrayOf(0))
            .forEach { expectMalformed(it) }
        listOf(10, 86, populated.lastIndex).forEach {
            expectAuthenticationFailure(altered(populated, it), publicSecret)
        }
        expectAuthenticationFailure(populated, altered(publicSecret, 0))
    }
}
