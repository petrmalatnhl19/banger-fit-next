# Run #19 — publisher integrity audit

Run 50484210305, head c712532a444e770fd976203fcbe6f9d53010cf1c. Publisher integrity job PASS, foundation build skipped. Six offline regression tests and direct Maven Central comparison passed.

Artifact 17307389760, publisher-integrity-evidence, 6895 bytes. Independently computed archive SHA-256 ae6c5ca2c569cbe1974652f44d991f45a6619e807acea574966f9b4539182984 matches GitHub. Parsed publisher-report.json: 97 matched, 0 mismatch, 0 unavailable; all 97 candidate and publisher SHA-256 values equal. Combined with prior documented 665 reviewed entries, 762/762 historical capture entries reviewed. This does not establish signature verification or completeness of the current dependency graph.

Next: retain full per-artifact report before expiry, reconcile historical candidate XML against current normal build and reviewed evidence, activate strict metadata only after reconciliation. No merge, no new CI dispatch, no changes to original application.
