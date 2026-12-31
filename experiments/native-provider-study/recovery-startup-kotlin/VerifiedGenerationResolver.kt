// Shared synthetic recovery policy. Caller holds the common owner and supplies independently verified evidence.
// No initial-generation authorization or persistent trust anchor is implemented here.
fun resolveVerifiedGeneration(
    journal: JournalRead,
    anchor: AnchorObservation,
    active: KeyBinding?,
): Long? {
    if (compareAnchor(journal, anchor) != AnchorDecision.MATCH ||
        journal !is JournalRead.Present || journal.record.phase != Phase.COMPLETE
    ) return null
    val replacement = journal.record.identity.replacement
    return if (active == replacement) replacement.generation else null
}
