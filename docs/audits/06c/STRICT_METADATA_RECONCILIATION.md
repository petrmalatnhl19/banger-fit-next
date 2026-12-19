# Strict metadata reconciliation checkpoint

Historical evidence: four reviewed ledgers (665 rows) and pending ledger (97 rows), 762 unique artifact identities. Run 19 publisher audit reported 97 matches. Canonical ledger representation: first five TSV columns, lexicographically sorted rows joined by LF without trailing LF. Computed SHA-256: c236d455cccccd441740894ce84322956ace23c731531eaaf3fbe23810d4a390. This matches the previously reported candidate XML canonical digest; the XML was not independently reopened in this checkpoint.

Strict activation remains blocked until the original candidate XML and full Run 19 report are retained and directly reconciled, including current build coverage. Do not generate trusted-artifact exceptions or disable metadata checks. No CI dispatch or merge authorized by this checkpoint.
