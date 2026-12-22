package cz.banger.fit.data

// Synthetic fixture only. Generation source is injected for tests, not durable evidence.
internal class JournalTransactionAdmissionCandidate(
    private val backend: JournalIntegratedBackendCandidate,
    private val verifiedGeneration: () -> Long?,
) {
    // Invoke on an IO worker. No suspension or database handle escape.
    fun insert(expected: Long, row: JournalRow): Boolean {
        require(expected >= 0)
        return backend.withVerifiedDatabase { database ->
            if (verifiedGeneration() != expected) {
                false
            } else {
                val connection = database.openHelper.writableDatabase
                connection.beginTransaction()
                try {
                    connection.execSQL(
                        "INSERT INTO activity_journal (entry_id, kind, day_epoch) VALUES (?, ?, ?)",
                        arrayOf<Any>(row.id, row.kind, row.dayEpoch),
                    )
                    connection.setTransactionSuccessful()
                } finally {
                    connection.endTransaction()
                }
                true
            }
        }
    }
}
