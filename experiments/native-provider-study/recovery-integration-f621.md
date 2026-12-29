# F6.21 — Android integration review, 2026-12-29

Static review at 04eff9beb99f573f57b52996108d45559b616971. No new runtime or CI evidence. Production HOLD. Python fixtures and Kotlin journals use different formats. The crosswalk assumes independently verified observations.

| Host evidence | Kotlin outcome and gap |
| --- | --- |
| F6.16–18 destination and export | [Classifier](recovery-startup-kotlin/RecoveryClassifier.kt) distinguishes eligible empty and existing candidates. [Coordinator](recovery-startup-kotlin/RecoveryCoordinator.kt) rechecks existing data after read-only verification. Neither decides portable backup age or historical selection. |
| F6.19–20 exit before intent | Existing storage with verified keys may qualify. STAGED with NONE yields HOLD. Both fixture payloads exist before intent. ORIGINAL_ACTIVE cannot prove absence of unexplained staging. Discard old consent. |
| Incomplete intent | [File store](recovery-startup-kotlin/JournalFileStore.kt) returns Unavailable for its own staging remnants. Inventory pointer remnants separately. |
| Old pointer with intent | STAGED + INTENT with matching independent evidence, verified pair and blocked policy can enter review. No automatic replay. |
| New pointer with INTENT | SWITCHED storage + INTENT yields HOLD. Python reports REVIEW_REQUIRED_NEW_ACTIVE. Preserve the stricter stop. Never infer a new journal phase from the pointer. |
| Verified post-switch | Matching SWITCHED or DB_VERIFIED permits post-switch review. POLICY_RESET also requires blocked policy. The Boolean review argument cannot itself bind consent to the exact attempt. Separate post-switch authorization from original consent. |
| Writes | [Resolver](recovery-startup-kotlin/VerifiedGenerationResolver.kt) requires COMPLETE, matching verified evidence and active replacement binding. [Admission](recovery-startup-kotlin/RecoveryTransactionAdmission.kt) checks generation under its owner. Initial generation authorization remains unspecified. Never fabricate COMPLETE. |

[Settings](../../settings.gradle.kts) includes core:data with [Room](../../core/data/build.gradle.kts). [App](../../app/build.gradle.kts) has no direct core:data dependency. The [bridge](room-bridge/prepare_room_bridge.py) stages the provider through androidTestImplementation in a disposable checkout. These paths do not establish host coordinator execution in the installed app.

1. F6.22: check existing Kotlin coverage for pointer-before-journal, orphan staging and stale reference. Test uncovered cases directly in the coordinator. Require zero mutation, preserved evidence and explicit review guidance. Do not relax HOLD.
2. Define independent continuity evidence and initial-generation access. Bind prepared content, owner and single-use consent to the transaction.
3. Exercise an isolated Android adapter under shared exclusion with real Room transactions, key lifecycle and process restart. Retain physical ARM64 16 KiB, distribution and independent security gates.

## F6.22 — Interrupted coordinator regression, 2026-12-29

[CoordinatorTest.kt](recovery-startup-kotlin/CoordinatorTest.kt) at 58fd4d682b20933df53a37f13bf8fb62956df138 passed in [PR regression 52466661570](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52466661570/job/162308202400). The log confirms five new cases inside the existing coordinator program and all 15 Kotlin programs passing.

Each case recreates the coordinator twice over a synthetic backend. Startup and both review choices retained the snapshot, journal and anchor with zero writes. STAGED with matching INTENT requires review. SWITCHED with INTENT, staging without journal or anchor, a stale phase and a different transaction at the same phase all held. Preserve the evidence and stop background writes. Do not retry the switch or advance the journal from pointer state alone.

No production logic changed. This does not resolve a held state or prove physical storage durability. Next F6.23: specify which independent observations are required to distinguish an initial generation from missing recovery history and where ordinary writes must remain blocked. Release HOLD.
