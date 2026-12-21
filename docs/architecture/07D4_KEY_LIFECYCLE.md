# 07D4 — Local journal key lifecycle contract

Status: candidate specification, not implemented or runtime-verified. Complements 07D4_LOCAL_STORAGE_SECURITY.md. Applies only to the new application's local encrypted activity journal; no production migration or automatic backup is authorized here.

## State classification

Inspect under a single exclusive writer lock before opening Room. Treat an unreadable path, alias enumeration error or ambiguous filesystem state as UNKNOWN, never as absent. Database artifacts include the main database and any WAL, SHM, journal or known temporary database artifacts. Envelope artifacts include the canonical wrapped key and atomic-write recovery artifacts. The initialization record is stored separately in app-private no-backup storage.

| Database artifacts | Envelope | Keystore alias | Initialization record | Decision |
|---|---|---|---|---|
| absent | absent | absent | absent | Eligible for explicit first-time initialization only |
| main file present | valid and authenticated | usable | ready | Attempt authenticated database open; reject any failure |
| orphan sidecars only | any | any | any | Stop; never allow Room to create a replacement main file |
| absent | valid and authenticated | usable | ready | Stop; possible database loss |
| any | any | any | pending | Stop; interrupted initialization requires explicit recovery review |
| present | missing, corrupt or unauthenticated | any | any | Stop, preserve all artifacts |
| any | present | absent or unusable | any | Stop, preserve all artifacts |
| absent | absent | present | any | Stop; orphan key, no regeneration |
| any other combination | | | | Stop |
| unknown in any field | | | | Stop |

A valid envelope means successful parsing, strict version and length checks, authenticated decryption in the expected app/database context and exactly 32 unwrapped bytes. It does not by itself prove that the database matches the key.

## Initialization and open

1. Acquire exclusive ownership before inspecting paths or key aliases, including across simultaneous initialization requests. Release only after the operation is complete.
2. On confirmed fresh state, durably record pending initialization before creating the non-exportable wrapping key. Create a cryptographically random 32-byte database secret and wrap with AES-GCM using a fresh provider-generated nonce and versioned, unambiguous AAD.
3. Persist the envelope using single-writer atomic replacement in app-private no-backup storage; validate by reading back and unwrapping before opening the database. Atomic replacement is not a multi-file transaction.
4. Initialize encrypted Room and verify expected schema and authenticated read/write. Only after success mark initialization ready. Never apply plaintext fallback or destructive migration.
5. On subsequent opens use only the authenticated existing secret. Verify database identity/schema; do not silently rebuild missing data. Release temporary secret buffers wherever supported, without promising JVM-wide zeroization.

All interrupted or failed initialization paths retain existing artifacts and fail closed. No general exception handler may delete the DB, replace an alias, regenerate a secret, reset the initialization marker or retry with plaintext. Do not equate Android Keystore availability with hardware backing. File/alias cleanup is a separate, explicitly authorized operation, out of scope here.

## Recovery and privacy

No automatic recovery from a lost Keystore alias is promised; the encrypted journal may be inaccessible. No export of the plaintext secret, no secret or envelope contents in logs, no backup of database/key-state artifacts through platform backup or transfer mechanisms. Validate backup exclusion on supported versions before release. An eventual user-authorized portable backup must use a separate design and must not weaken local encryption.

Expose only coarse states (fresh, ready, recovery required, temporarily unavailable). Show a non-destructive explanation and keep data unchanged on failure. Never infer that a missing file means consent to erase or recreate a journal.

## Acceptance gates (not yet run)

- Parameterized classification tests for every table row, including unknown and interrupted states.
- Concurrent initialization test: no duplicate aliases or replacement of a persisted key.
- Fault injection after pending marker, alias creation, envelope persistence and database creation; reopen must preserve data and refuse unsafe regeneration.
- Corrupt/truncated envelope, wrong AAD, missing/wrong alias, wrong SQLCipher key and missing database after ready: no destructive writes, no plaintext fallback.
- Verify valid existing journal remains readable after process recreation, with synthetic records only.
- Check artifact exclusions, secret-free diagnostics and integration with Android backup rules.
- Evidence must come from the actual test run; this document does not approve production activation.
