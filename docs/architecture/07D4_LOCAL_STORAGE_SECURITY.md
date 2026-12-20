# 07D.4 — Local storage security

Status: proposed architecture, implementation and dependency approval pending. No real personal data or release authorization.

## Threat model
Protect database files, journals and backups against offline extraction and unauthorized copying. App sandbox and explicit backup exclusions remain mandatory. Encryption does not protect against a compromised running application, unlocked authorized access, or all rooted-device attacks. Never log records, keys or passphrases.

## Proposed architecture
Keep Room behind the existing domain repository. Evaluate SQLCipher for Android as a whole-database encryption candidate, not an approved dependency. Verify exact Room compatibility, supported ABI and 16 KB page alignment, licensing, official artifact provenance, strict checksums, vulnerability scan and APK size before adoption.
Generate a random database secret with a cryptographically secure RNG. Wrap it using an Android Keystore AES-GCM key with unique nonce per encryption and authenticated format/version metadata. Store wrapped secret in app-private storage excluded from backup. No plaintext secret on disk. Do not promise hardware-backed keys on every device. Define key invalidation and rotation explicitly. Never silently regenerate keys when an existing database cannot be opened.

## Portable backup
Separate versioned authenticated encryption envelope using AES-GCM, independent of device-bound key. Evaluate password-based key derivation and parameters before implementation. Explicit export and import only; no automatic cloud transfer. Validate authentication, schema, size and records before transactional import. Wrong password, corrupt file, unsupported version or missing key must preserve existing records. No plaintext temporary export. Recovery without a valid backup or key cannot be guaranteed.

## Acceptance gates
- Verify candidate dependency and license evidence before adding it.
- Test encrypted database create, reopen, wrong key, missing key, tampering and interrupted writes.
- Verify database and sidecar files do not expose sample plaintext; verify packaged backup policy.
- Test migration preserving records, with no destructive fallback.
- Test portable backup round trip, wrong password, corruption and interrupted import.
- Keep sample-only UI until privacy acceptance and app composition review.
- Preserve strict dependency verification and existing CI budget gates.
- Do not merge cumulative branch or enable real data based on this design alone.

Evidence: foundation run 68 (50694672253) passed on 4fa711cd7692d5f8db0cbe255de3ae366cb962e7. Physical encryption and recovery are not yet tested.
