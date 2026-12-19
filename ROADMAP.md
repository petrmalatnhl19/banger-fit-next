# ROADMAP — BANGER FIT

Stage 00–05: owner approved (see PROJECT_STATE). Stage 06: private remote and exact foundation import verified (61/61); prior real build and emulator tests passed; Gradle security update validated in run #7; dependency audit completed; run #14 on isolated modernization passed all hosted gates and reported zero known OSV findings; DEV device smoke user-confirmed; remaining security/quality gates pending. Stage 06 exit: verified private remote, reviewed bootstrap commit, budget-safe CI, reproducible Android build, tests/logs, separation of IDs, no secrets. No release.

| Stage | Deliverable | Gate |
|---|---|---|
| 06A | Private repository and local package import — PASS | verified owner, privacy, no original changes |
| 06B | Exact remote import — PASS | 61/61 manifest blob IDs match |
| 06C | Gradle wrapper, CI, real build and SPIKE-01 — HOSTED + DEV DEVICE SMOKE PASS; SECURITY REVIEW PENDING | trusted toolchain, verified budget, build/tests, install DEV and smoke UI test |
| 06D | Technical spikes 02–07 in isolated branches | motion assets, session restore, encrypted storage/backup, Health Connect, notification/update, performance/accessibility evidence |
| 07 | App shell, navigation, shared UI | design tokens, offline and theme tests |
| 08 | Profile and personalization | synthetic test fixtures, approved privacy gate |
| 09 | Exercise catalog | verified content, stable IDs, media metadata |
| 10 | Planner and session engine | deterministic state, interruption/restore |
| 11 | Offline Coach | safe rule-based proposals, explanations and alternatives |
| 12 | History/insights | canonical queries, no duplicate metrics |
| 13 | Read-only Health Connect | source/consent/deletion/deduplication tests |
| 14 | Reminders, backup and recovery | optional/quiet, encrypted portable backup |
| 15 | Comprehensive QA | no critical issue, real device validation |
| 16 | Private stable release | owner approval, signing and rollback plan |
| 17 | Future expansions | independent cost/privacy/architecture review |

Milestones: pre-alpha → 0.1 FOUNDATION (MVP 12–16 reviewed exercises and animated guide, no external AI) → 0.2 MOTION expansion (40–60 target) → 0.3 CONNECTED WELLNESS → 0.4 PERSONAL EXPERIENCE → 1.0 private stable → later AI, extra characters, iOS/public subject to review. Stage and release numbers are different. Technical spikes do not authorize deployment or real data collection. Exact scope in PRODUCT_SPEC.

Run #16 (2026-12-19; exact 30de6eb4ebb47a0e5f0d302610d4b074535cdc9c) failed at final normal-cache security gate: 283 matching downloaded binaries, 37 extra versions beyond preflight, 334 union scanned, 5 affected versions / 6 advisory IDs confirmed present in normal validation (not proven executed or release-runtime dependencies). Preflight/real Android builds, manifest, Lint, domain/Detekt and 1/1 emulator PASS. Exact scoped graph unchanged; no APK upload. Trace-only next candidate retains gates and records actual scope/direct parent/chain for the five old versions. Extracted static 0 errors and 48/48 policy/unit tests (5 new), YAML/bash/gate ordering PASS; hosted trace NOT RUN. 665/762 independent checksum matches unchanged; 97 pending; no strict verification metadata, merge or 06D. See docs/audits/06c/RUN16_HANDOFF.md.
