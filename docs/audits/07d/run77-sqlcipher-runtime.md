# 07D4 — SQLCipher synthetic runtime evidence

Run 77, attempt 2, 2026-12-21. Tested commit 8889316c3df4428035fa7445138b8d7457c5c43b.
- Workflow: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50703073582
- Job: 156456738011, conclusion success.
- First attempt was canceled at static gates; second attempt completed.
- Static architecture PASS and 90 Python tests executed.
- Strict resolution/preflight PASS across 18 configurations; approved baseline plus ten independently checked artifacts in temporary checkout.
- Data module and Android test build successful. Android 15 (API 35) synthetic tests: 5 existing Room tests and 2 encrypted Room tests positively evidenced.
- Encrypted fixture verifies synthetic round trip, missing plaintext header/sample identifier, wrong-key rejection and unchanged main database bytes, correct-key reopen, native version and page HMAC checks.
- Observed runtime identifiers: SQLCipher 4.22.0 community, SQLite 3.55.0, libtomcrypt 1.18.2.
- Uploaded artifact ID 17397263289; workflow-reported ZIP SHA256 a7c09f85f93405c4855793a1df4c197f20ad80e4c412d04c7cdda19e58901524. Link: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50703073582/artifacts/17397263289. Retention 7 days.

## Disposition
Pass for isolated synthetic integration on the tested emulator only. Not a production approval. Native provider source/patch provenance, vulnerability applicability, license notices, 16 KB page-size runtime/package checks, real device support, Keystore envelope integration, interrupted initialization, backup policy and migration remain separate gates. The run did not test a production key manager or real user records. Gradle and Actions deprecation warnings remain maintenance items; no security check was disabled.
