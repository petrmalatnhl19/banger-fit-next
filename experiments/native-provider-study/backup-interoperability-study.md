# 07D7 — host backup interoperability and authenticated recovery observations

Date 2026-12-22. Base 273021079c9b27a21430d564823863fdaab18741, draft PR #5.
Synthetic host study only. Production HOLD. No real data, passwords, databases,
portable backups, application or workflow modifications. Not a security audit.

## 1. JVM interoperability

BackupJvmStudy.java uses Java 21 source-file mode and JCA AES/GCM/NoPadding,
128-bit tags and HmacSHA256. It implements only the single 32-byte
HKDF-SHA-256 output block required by the 07D6 study format, using JCA HMAC
for RFC 5869 extract and expand. This is a separate host implementation,
not a library selection for Android and not a general HKDF API. The public
test input is derived from a constant explicitly identified as a fixture;
it must never be used in a real backup. Only the two pre-existing exact
synthetic payloads are accepted. No file read/write, no argument accepting
a real recovery secret, and no new dependency.

Verified: both permitted payloads Python -> Java and Java -> Python using
fresh random per-export DEKs/salts/nonces; Java rejects wrong secret,
truncation, suffix, version tamper, wrapped-DEK tamper, and payload-tag tamper.
RFC 5869 Appendix A.1: first 32 bytes of the 42-byte reference output match.
This is one public known-answer check, not complete cryptographic conformance.

References:
- https://datatracker.ietf.org/doc/html/rfc5869#appendix-A.1
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/javax/crypto/spec/GCMParameterSpec.html

## 2. Synthetic manifest validation

backup_manifest_study.py accepts at most 4096 bytes, UTF-8 strict, nesting
depth at most 3 outside strings, unique JSON object keys and exact root
fields manifest and records. Manifest must be integer 1 (not float or
boolean); maximum 16 records, exactly id and value fields; unique fixture
IDs synthetic-1 through synthetic-999, value only literal fixture. Returns
record count only. Existing encrypted fixture -> authenticated plaintext ->
validator round trips tested. Rejects duplicate IDs/keys, future version,
unknown fields, non-fixture data, invalid JSON/UTF-8, nested input, trailing
JSON and over-size input. No production schema, real record validator,
FK/enum/catalog/revision/migration logic, compression, DB snapshots or
general import API. The original 07D6 envelope remains fixed to two
payloads independently of these manifest study limits.

## 3. Journal observation authentication

recovery_journal_study.py is an in-memory model, not storage or a recovery
engine. Canonical big-endian record: study magic (8), version (1), transaction
ID (16), phase (1), old/new SHA-256 digests (32 each), then HMAC-SHA-256 (32).
HMAC covers the entire 90-byte body and separate study domain. Old/new
digests bind the exact pre-existing synthetic generation bytes, not real
database or key-envelope identities. Separate 32-byte ephemeral test key;
no real key persistence or key lifecycle decision. Proposed phases:

1. INTENT: authenticated durable replacement intent must exist before switch.
2. SWITCHED: pointer operation observed; no app activation yet.
3. NEW_VERIFIED: independent adapter must verify actual new database/key.
4. POLICY_RESET: verify reset of runtime policy before future activation.

The record function only encodes labels; it cannot establish that an event
occurred. Verification requires independently trusted expected transaction
and exact phase. Invalid length, MAC, transaction, phase, generation
binding and other fields reject uniformly. All single-byte changes and
truncations tested, including valid-MAC but unexpected bodies. Valid old
records are rejected against a later expected phase. This **does not**
prevent rollback of both journal and trusted state, or replay at the same
phase. Real design requires independently validated anchor and key storage,
locking, durable record writes, crash windows, anti-rollback threat model,
DB/key identity validation, fail-closed startup and idempotent resets.
The model does not permit actual swap, repair, deletion or reopening.

## 4. Local evidence

Host Python 3.12.16; cryptography 50.0.0, installed OpenSSL 4.0.1;
OpenJDK 21.0.13.1 (source mode). No installation, dependency acquisition,
CI or Gradle required. From experiments/native-provider-study:

    python -m unittest -v test_backup_jvm_study test_backup_manifest_study test_recovery_journal_study test_backup_envelope_study test_recovery_decision_study test_restore_swap_study test_restore_contract_model

49/49 PASS, zero errors/failures/skips: 4 JVM cross-provider, 6 synthetic
manifest, 8 journal, and 31 prior regression tests. Overall observed
runtime 7.081 s on this host. Test-only source; no new Android runtime
evidence. The independent provider interoperability is not an independent
security review.

## 5. Next gate

Design an isolated encrypted staging and crash-recovery adapter with
journal/key identities, durable observation boundaries and retention of
old/candidate bytes. Explicitly model stale/replayed journal plus anchor,
disk-full, partial writes and restart, keeping runtime import blocked.
Prior ARM64 16 KiB, Android portable restore, independent security review,
actual release notice/SBOM, migration/lifecycle and OEM backup gates
remain OPEN. No merge or release authorization.
