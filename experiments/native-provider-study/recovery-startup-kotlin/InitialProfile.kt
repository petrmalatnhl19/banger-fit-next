// Host-only first-use contract. The initial reference must come from outside local storage.
data class InitialIdentity(
    val lineage: String, val attempt: String, val database: String, val binding: KeyBinding,
) {
    fun valid(): Boolean = lineage.isNotBlank() && attempt.isNotBlank() && database.isNotBlank() &&
        binding.identity.isNotBlank() && binding.generation >= 0 && binding.purpose == KeyPurpose.DATABASE
}

enum class PriorHistory { NO_PRIOR, UNKNOWN, PRIOR_FOUND, UNAVAILABLE }
enum class InitialChoice { CANCEL, CREATE, CREATE_ACKNOWLEDGING_UNKNOWN }
enum class InitialStatus { HOLD, OFFER, OFFER_WITH_WARNING, STAGED }

data class InitialEvidence(
    val target: InitialIdentity,
    val snapshot: Snapshot,
    val journal: JournalRead,
    val anchor: AnchorObservation,
    val history: PriorHistory,
    val inventoryComplete: Boolean,
    val pendingArtifacts: Boolean,
)

private fun InitialEvidence.clean(): Boolean = target.valid() && inventoryComplete && !pendingArtifacts &&
    snapshot.policy == Policy.BLOCKED &&
    compareAnchor(journal, anchor) == AnchorDecision.NO_TRANSACTION_EVIDENCE

fun initialOffer(e: InitialEvidence): InitialStatus {
    if (!e.clean() || classify(e.snapshot) != Decision.FRESH_ELIGIBLE) return InitialStatus.HOLD
    return when (e.history) {
        PriorHistory.NO_PRIOR -> InitialStatus.OFFER
        PriorHistory.UNKNOWN -> InitialStatus.OFFER_WITH_WARNING
        else -> InitialStatus.HOLD
    }
}

interface InitialBackend {
    fun <T> exclusive(block: () -> T): T
    fun observe(): InitialEvidence
    // Atomically reserve a new namespace, never replace. Retain interruption evidence on failure.
    fun stageNewOnly(target: InitialIdentity)
    fun reopenReadOnly(target: InitialIdentity): Boolean
    // Null for missing, local-only, superseded or unverifiable evidence.
    fun independentlyCurrent(): InitialIdentity?
}

// One request per displayed choice. No durable write authorization is returned.
class InitialRequest(private val displayed: InitialEvidence) {
    private val used = java.util.concurrent.atomic.AtomicBoolean(false)

    fun submit(backend: InitialBackend, choice: InitialChoice): InitialStatus {
        val firstSubmission = used.compareAndSet(false, true)
        val allowed = when (initialOffer(displayed)) {
            InitialStatus.OFFER -> choice == InitialChoice.CREATE
            InitialStatus.OFFER_WITH_WARNING -> choice == InitialChoice.CREATE_ACKNOWLEDGING_UNKNOWN
            else -> false
        }
        if (!firstSubmission || !allowed) return InitialStatus.HOLD
        return backend.exclusive {
            if (backend.observe() != displayed || backend.independentlyCurrent() != null) {
                return@exclusive InitialStatus.HOLD
            }
            backend.stageNewOnly(displayed.target)
            InitialStatus.STAGED
        }
    }
}

// Readiness assessment only. Never cache this decision or use it as an ordinary write ticket.
fun initialReopenCandidate(backend: InitialBackend, expected: InitialIdentity): Boolean = backend.exclusive {
    val e = backend.observe()
    val matches = e.clean() && e.target == expected && e.history == PriorHistory.PRIOR_FOUND
    if (!matches || classify(e.snapshot) != Decision.EXISTING_CANDIDATE ||
        backend.independentlyCurrent() != expected
    ) return@exclusive false
    backend.reopenReadOnly(expected) && backend.observe() == e && backend.independentlyCurrent() == expected
}
