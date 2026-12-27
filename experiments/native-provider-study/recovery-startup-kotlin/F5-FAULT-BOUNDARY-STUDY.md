# F5 isolated fault-boundary study

## F5.01 — interrupted journal with an existing encrypted Room database

Baseline: F4.05 accepted for synthetic admission at 6c7479c50f2dafbd8dcf5bded5f8a2fa268a5ad2, Android run 52112087550 (45/45, verified XML, x86_64 16 KiB). Independent freshness remains OPEN. Production HOLD.

Commit 6e5a95ff9174c93d0ef99dac2599d544b5b366fd adds remoteInterruptedJournalBlocksExistingDatabaseWrite to the existing multi-process fixture. It initializes a disposable encrypted Room database and commits a synthetic row through the previously reviewed injected-generation test path. A separate disposable Keystore HMAC alias authenticates INTENT. The existing peer process acquires the common lock and is terminated at the staged SWITCHED write before atomic replacement; the parent validates different PID, contention and Binder death via existing helpers. The reopened backend must observe unavailable journal evidence, reject a database write even with an injected claimed COMPLETE anchor, and never reach the afterPreflight callback. Expected evidence preservation: unchanged database main bytes, key envelope, initialization marker, original journal, staged bytes and both test aliases. No attempt to clear temporary evidence or automatically restore data. Only disposable aliases and files are cleaned at test teardown.

The manifest and transcript verifier now require 46 cases including seven cross-process cases (head a817e4d4e6817c595d24056881c9ef1dfe373a13); 10/10 local transcript regression tests passed at that exact head. Android compilation, Detekt and runtime execution of the added case remain pending. The study does not demonstrate power-loss durability, actual database generation switch, independent rollback protection, production Room admission, cross-device backup recovery or successful database reopening while evidence is ambiguous. Follow up with actual log and XML validation; keep the same production HOLD.

## Later F5 boundaries

- Isolated database switch/reopen with old and replacement generations retained, explicit authenticated evidence and injected trust only for test controls.
- Controlled failed writes, malformed or missing staging and interrupted policy reset; verify no evidence deletion, no silent initialization and no stale writes.
- Cross-device backup recovery using synthetic data, with fresh device key lifecycle and explicit recovery review. Do not equate any synthetic test with an independently trusted freshness provider.

F6 and production release remain separate gates.
