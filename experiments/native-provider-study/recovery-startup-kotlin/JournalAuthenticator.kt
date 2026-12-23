import javax.crypto.Mac
import javax.crypto.SecretKey
import java.security.MessageDigest
import java.security.GeneralSecurityException

// Host prototype. The caller must supply a dedicated journal authentication key.
class JournalAuthenticator(private val key: SecretKey) {
    private companion object {
        const val MIN_ENVELOPE = 69
        const val MAX_ENVELOPE = 452
        const val TAG_LENGTH = 32
    }
    private val domain = "BANGER-FIT/JOURNAL/V1\u0000".toByteArray(Charsets.US_ASCII)
    private fun tag(payload: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(key)
        mac.update(domain)
        return mac.doFinal(payload)
    }
    fun seal(record: JournalRecord): ByteArray {
        val payload = JournalCodec.encode(record)
        return payload + tag(payload)
    }
    fun open(envelope: ByteArray): JournalRecord? {
        if (envelope.size !in MIN_ENVELOPE..MAX_ENVELOPE) return null
        val copy = envelope.copyOf()
        val payload = copy.copyOfRange(0,copy.size - TAG_LENGTH)
        val supplied = copy.copyOfRange(copy.size - TAG_LENGTH,copy.size)
        return try {
            if (!MessageDigest.isEqual(tag(payload),supplied)) null
            else JournalCodec.decode(payload)
        } catch (_: GeneralSecurityException) { null } catch (_: RuntimeException) { null }
    }
}
