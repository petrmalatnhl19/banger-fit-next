package cz.banger.fit.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.KeyGenerator

/** Shared synthetic key-creation path. Caller must hold the journal lock and a durable PENDING marker. */
internal class JournalWrappedKeyCandidate(
    private val alias: String,
    private val envelope: JournalEnvelopeStoreCandidate,
    private val keyStore: KeyStore,
) {
    private companion object {
        const val WRAPPING_KEY_BITS = 256
        const val DATABASE_SECRET_BYTES = 32
    }

    fun create() {
        check(alias.startsWith("banger-fit-synthetic-"))
        check(!keyStore.containsAlias(alias) && envelope.inspect(null) == EnvelopeState.ABSENT)
        val key = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(
                    alias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                ).setKeySize(WRAPPING_KEY_BITS)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build(),
            )
            generateKey()
        }
        check(key.encoded == null)
        val secret = ByteArray(DATABASE_SECRET_BYTES).also { SecureRandom().nextBytes(it) }
        try {
            envelope.writeFresh(key, secret)
        } finally {
            secret.fill(0)
        }
    }
}
