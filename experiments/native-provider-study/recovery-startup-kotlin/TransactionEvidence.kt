// Host-only identity matching. Inputs must be authenticated by future adapters.
data class RecoveryIdentity(val transaction: String, val old: KeyBinding, val replacement: KeyBinding)
enum class EvidencePurpose { DATABASE_VERIFICATION, DURABLE_JOURNAL, RETIREMENT_AUTHORIZATION }
data class BoundEvidence(val identity: RecoveryIdentity, val purpose: EvidencePurpose, val verified: Boolean)
