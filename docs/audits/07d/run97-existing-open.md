# Run 97 — existing database open (2026-12-21)

- Run 96 failed static ThrowsCount before instrumented tests; handler separated without suppression or weakened validation.
- Run 97: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50783853668 ; job 156716818573; tested revision aba7bed1711dde32132e5938bdd354769fe06133.
- 90 static tests, strict dependency preflight of 18 configurations, successful compilation, 36 positive Android tests (7 integrated backend tests) in normal emulator mode.
- Existing healthy database remains readable and writable. Two newly required cases passed: disappearance after successful read-only preflight did not recreate the primary; existing schema version zero did not trigger initialization. Retained artifacts were compared byte-for-byte in tests.
- Reported artifact ID 17429214939, ZIP SHA256 74eac3e16f24e2d44339d1f8e5deb9c8e99997fcf49f195dd0e0ca5a27aa5551. Evidence from job logs; archive not independently downloaded.
- Still pending: genuine vendor-native corruption callback during writable-path open, non-corruption errors, re-run on 16 KiB for this adapter, recovery policy and shipping integration. No production changes. Native provenance HOLD remains.
