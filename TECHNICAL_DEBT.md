# TECHNICAL_DEBT

Intentional limits of pre-alpha; no feature work until foundation closure. TD-01 official wrapper committed; new 8.14.8 verified wrapper checksum, runtime validation passed run #7; 06C. TD-02 partial static policy and tests, configure/verify AST checks, ktlint, secrets/dependency audit and resolved graph; 06B. TD-03 no full Compose design system, variant icons or navigation; 07. TD-04 no persisted schema/crypto; SPIKE-04 before real data. TD-05 initial APK build and one emulator smoke test passed on prior candidate; detailed startup/size/performance and updated candidate smoke test passed; physical-device evidence pending; SPIKE-01/07. TD-06 docs retain original proposal metadata to preserve provenance; approval record in PROJECT_STATE. At milestones record LOC, chars, complexity, dependencies, duplicates, dead code, size, coverage, known exceptions. No permanent exceptions approved.

TD-07: temporary root buildscript security version overrides (seven coordinates) in modernization trial. Review on every AGP update; remove when native graph selects fixed versions and complete OSV/build tests pass. No runtime override or security exception. See TOOLCHAIN_EXPERIMENT_06C.md.

TD-07 update: run #14 validates all seven pins, zero known OSV findings and full hosted build; remove only on verified upstream-fixed graph. Remaining dependency integrity/license and full history secret checks still pending. Phone evidence pending.

TD-08: reproducible non-production signing and upgrade path needed to avoid test-install conflicts across CI runners; observed package conflict resolved by removing old DEV. Confirm certificate behavior before choosing signing strategy; no key generation, storage or secret changes in this checkpoint. DEV physical smoke confirmed; QA physical reinstall not verified.

TD-02 update: reviewed available history with adapted credential-pattern rules (all reachable branch text blobs); native scanner not available locally, binary and unreachable/log scope limitations documented. Dedicated native scan remains open.

TD-02 update: published dependency license and main-artifact checksum review complete for run #14; strict Gradle actual dependency verification not configured. Generate and independently validate candidate metadata before enforcement; complete license notices review before distribution.

TD-02: temporary draft capture workflow must be restored to ordinary strict enforcement before merge, after independent review of generated candidate. No trust exemptions or blindly accepted bootstrap hashes.

Run #15 passed configured gates and captured 762 candidate checksums; 665 independently matched (97 pending, registry access blocked), 51 extra captured binary coordinates include 5 OSV-affected versions; normal fresh-cache diagnostic candidate prepared, local 43/43 tests PASS, hosted not run. See docs/audits/06c/RUN15_HANDOFF.md. No active verification metadata, APK upload or merge.

Run #16 (2026-12-19; exact 30de6eb4ebb47a0e5f0d302610d4b074535cdc9c) failed at final normal-cache security gate: 283 matching downloaded binaries, 37 extra versions beyond preflight, 334 union scanned, 5 affected versions / 6 advisory IDs confirmed present in normal validation (not proven executed or release-runtime dependencies). Preflight/real Android builds, manifest, Lint, domain/Detekt and 1/1 emulator PASS. Exact scoped graph unchanged; no APK upload. Trace-only next candidate retains gates and records actual scope/direct parent/chain for the five old versions. Extracted static 0 errors and 48/48 policy/unit tests (5 new), YAML/bash/gate ordering PASS; hosted trace NOT RUN. 665/762 independent checksum matches unchanged; 97 pending; no strict verification metadata, merge or 06D. See docs/audits/06c/RUN16_HANDOFF.md.
