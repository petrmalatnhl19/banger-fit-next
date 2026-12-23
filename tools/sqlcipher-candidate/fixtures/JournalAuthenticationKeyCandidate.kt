package cz.banger.fit.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

// Synthetic fixture only. Caller must hold the shared owner.
// Creation is explicit and must follow a separately verified fresh-state decision.
internal class JournalAuthenticationKeyCandidate(
    private val alias: String,
    private val keyStore: KeyStore,
) {
    private companion object {
        const val KEY_SIZE_BITS = 256
    }

    init {
        require(alias.startsWith("banger-fit-synthetic-journal-auth-"))
    }

    fun existing(): SecretKey? {
        val key = keyStore.getKey(alias, null) as? SecretKey ?: return null
        return key.takeIf { it.algorithm.equals("HmacSHA256", ignoreCase = true) && it.encoded == null }
    }

    fun createFresh(): SecretKey {
        check(!keyStore.containsAlias(alias))
        val key = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(
                    alias,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY,
                ).setKeySize(KEY_SIZE_BITS)
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .build(),
            )
            generateKey()
        }
        check(key.encoded == null)
        return checkNotNull(existing())
    }
}
