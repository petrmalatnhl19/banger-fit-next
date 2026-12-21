package cz.banger.fit.data

// Candidate source only; never included in the shipping app until all security gates pass.
internal enum class DatabaseState { ABSENT, MAIN_PRESENT, ORPHAN_ARTIFACTS, UNKNOWN }
internal enum class EnvelopeState { ABSENT, AUTHENTICATED, INVALID_OR_PARTIAL, UNKNOWN }
internal enum class AliasState { ABSENT, USABLE, UNUSABLE, UNKNOWN }
internal enum class InitializationState { ABSENT, PENDING, READY, UNKNOWN }
internal enum class KeyDecision { ELIGIBLE_FRESH, ATTEMPT_EXISTING_OPEN, HOLD }

internal data class KeySnapshot(
    val database: DatabaseState,
    val envelope: EnvelopeState,
    val alias: AliasState,
    val record: InitializationState,
)

internal fun classifyKeySnapshot(state: KeySnapshot): KeyDecision = when (state) {
    KeySnapshot(
        DatabaseState.ABSENT,
        EnvelopeState.ABSENT,
        AliasState.ABSENT,
        InitializationState.ABSENT,
    ) ->
        KeyDecision.ELIGIBLE_FRESH
    KeySnapshot(
        DatabaseState.MAIN_PRESENT,
        EnvelopeState.AUTHENTICATED,
        AliasState.USABLE,
        InitializationState.READY,
    ) ->
        KeyDecision.ATTEMPT_EXISTING_OPEN
    else -> KeyDecision.HOLD
}

internal enum class KeyActivation { NOT_INITIALIZED, INITIALIZED, EXISTING_VERIFIED, RECOVERY_REQUIRED }

/**
 * All operations require exclusive ownership of the same journal.
 * Implementations must propagate failures, preserve artifacts and never recreate existing keys.
 * The durable pending marker must precede any creation; the ready marker follows verified initialization.
 */
internal interface KeyLifecycleBackend {
    fun <T> exclusive(block: () -> T): T
    fun snapshot(): KeySnapshot
    fun persistPending()
    fun createAndVerifyWrappedKey()
    fun initializeAndVerifyDatabase()
    fun persistReady()
    fun verifyExistingDatabase()
}

/**
 * Coordinates state transitions only. The real filesystem, Keystore, database, locking
 * and crash-consistency adapters remain separate implementation and test gates.
 */
internal class JournalKeyLifecycleCandidate(private val backend: KeyLifecycleBackend) {
    fun activate(allowFirstInitialization: Boolean): KeyActivation = backend.exclusive {
        when (classifyKeySnapshot(backend.snapshot())) {
            KeyDecision.HOLD -> KeyActivation.RECOVERY_REQUIRED
            KeyDecision.ATTEMPT_EXISTING_OPEN -> {
                backend.verifyExistingDatabase()
                KeyActivation.EXISTING_VERIFIED
            }
            KeyDecision.ELIGIBLE_FRESH -> initialize(allowFirstInitialization)
        }
    }

    private fun initialize(allowed: Boolean): KeyActivation {
        if (!allowed) return KeyActivation.NOT_INITIALIZED
        backend.persistPending()
        backend.createAndVerifyWrappedKey()
        backend.initializeAndVerifyDatabase()
        backend.persistReady()
        return KeyActivation.INITIALIZED
    }
}
