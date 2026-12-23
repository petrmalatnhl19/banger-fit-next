import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.ByteArrayInputStream
import java.io.DataInputStream

// Host-only canonical codec. Authentication is a separate required layer.
object JournalCodec {
    private const val MAX_ID_LENGTH = 128
    private const val MAX_ASCII = 127
    private const val MIN_PAYLOAD = 39
    private const val MAX_PAYLOAD = 420
    private const val MAGIC = 0x42464A31
    private val phases = listOf(Phase.INTENT, Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)
    private fun validId(s: String) = s.length in 1..MAX_ID_LENGTH && s.all {
        it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it in "-_."
    }
    private fun DataOutputStream.id(s: String) {
        require(validId(s))
        writeShort(s.length)
        write(s.toByteArray(Charsets.US_ASCII))
    }
    private fun DataInputStream.id(): String {
        val n = readUnsignedShort()
        require(n in 1..MAX_ID_LENGTH)
        val bytes = ByteArray(n)
        readFully(bytes)
        require(bytes.all { it.toInt() in 0..MAX_ASCII })
        return String(bytes, Charsets.US_ASCII).also { require(validId(it)) }
    }
    fun encode(record: JournalRecord): ByteArray {
        require(validJournalRecord(record))
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use {
            it.writeInt(MAGIC)
            it.writeByte(1)
            it.id(record.identity.transaction)
            it.writeLong(record.identity.old.generation)
            it.id(record.identity.old.identity)
            it.writeLong(record.identity.replacement.generation)
            it.id(record.identity.replacement.identity)
            it.writeLong(record.sequence)
            it.writeByte(phases.indexOf(record.phase))
        }
        return buffer.toByteArray()
    }
    fun decode(bytes: ByteArray): JournalRecord? {
        if (bytes.size !in MIN_PAYLOAD..MAX_PAYLOAD) return null
        return try {
            DataInputStream(ByteArrayInputStream(bytes)).use {
                require(it.readInt() == MAGIC && it.readUnsignedByte() == 1)
                val transaction = it.id()
                val old = KeyBinding(it.readLong(), it.id(), KeyPurpose.DATABASE)
                val replacement = KeyBinding(it.readLong(), it.id(), KeyPurpose.DATABASE)
                val sequence = it.readLong()
                val phase = requireNotNull(phases.getOrNull(it.readUnsignedByte()))
                val record = JournalRecord(RecoveryIdentity(transaction, old, replacement), sequence, phase)
                require(it.read() == -1 && validJournalRecord(record))
                require(encode(record).contentEquals(bytes))
                record
            }
        } catch (_: java.io.IOException) { null } catch (_: IllegalArgumentException) { null }
    }
}
