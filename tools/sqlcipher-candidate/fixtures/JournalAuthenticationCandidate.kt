package cz.banger.fit.data

import java.security.GeneralSecurityException
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.SecretKey

// Synthetic authentication primitive, not a durable journal or rollback anchor.
internal class JournalAuthenticationCandidate(private val key: SecretKey) {
    fun tag(payload: ByteArray): ByteArray {
        require(payload.size in 1..420)
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(key)
        mac.update("BANGER-FIT/JOURNAL/V1\u0000".toByteArray(Charsets.US_ASCII))
        return mac.doFinal(payload)
    }

    fun verify(payload: ByteArray, supplied: ByteArray): Boolean {
        if (payload.size !in 1..420 || supplied.size != 32) return false
        return try {
            MessageDigest.isEqual(tag(payload), supplied)
        } catch (_: GeneralSecurityException) {
            false
        } catch (_: RuntimeException) {
            false
        }
    }
}
