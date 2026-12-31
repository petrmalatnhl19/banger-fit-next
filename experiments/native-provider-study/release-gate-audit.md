# 07D5 — Native provider release-gate audit

Date: 2026-12-22. Scope: isolated synthetic database provider study only. Production remains HOLD. No changes to application behavior, dependencies, security policy or release configuration. This is a technical evidence inventory, not a legal opinion or independent security review.

## Verified baseline

- Run 115 (51006571994): ARM64 native output and 16 KiB ELF/APK alignment PASS; downloaded native payload independently compared byte-for-byte against local JNI output. Actual ARM64 16 KiB execution NOT_RUN.
- Run 116 (51008658848): 90 architecture checks, 52 bridge checks, 38 Android Room tests PASS; API 35 x86_64 page size 16384, both compatibility gates disabled. Locally rebuilt x86_64 SHA256 equals CI-recorded packaged native SHA256. APK was not uploaded in run 116; no independent byte comparison of its payload.
- Physical ARM64 standalone 4 KiB diagnostic observed PASS in prior screenshot; not integrated Room or 16 KiB evidence.
- Run 116 public dependency inventory contains 338 packages, no unresolved entries. Its OSV snapshot has no known findings; neither this nor passing tests substitutes for an independent security audit.
- See ci-build-evidence.md for exact hashes, commits, scope and earlier evidence.

## Source/license evidence inventory

The following local file bytes were verified directly against the retained pinned Git commits or downloaded pinned source/toolchain archives. License identifiers below describe the observed text, not a compliance determination.

| Component | Origin / version | Evidence path | SHA256 |
| --- | --- | --- | --- |
| SQLCipher Android wrapper | commit 3645fc3dd799365fffa611a16132887f479a0631 | LICENSE (three-clause BSD-style text) | 09e4af560ce2e3c9c2aa6b564e35947b03db7d1ae345f22a32793ed46542cc14 |
| SQLCipher core | commit 9c847bda1c2a24f1fdec634399529253163766fc | LICENSE.md and identical LICENSE.txt (three-clause BSD-style text) | 2a2826f6acf46fa650730cf42cbb22a642be33a7ef119c9c4f4bf6daf3bef48e |
| OpenSSL | 3.5.10, already reviewed source archive | LICENSE.txt (Apache 2.0) | 7d5450cb2d142651b8afa315b5f238efc805dad827d91ba367d8516bc9d49e7a |
| Android NDK | r30, 30.0.16248370 | NOTICE | a3c12eee897f63991da71464b690433a15d0d74a508ce0e275436279bdcaff58 |
| Android NDK toolchain | r30, 30.0.16248370 | NOTICE.toolchain | 6b8633011d874b75629180e60de13ebfd546a10e56dc7d0380a35f6609f30617 |

Git object IDs for the wrapper LICENSE and core LICENSE.md/LICENSE.txt are 7167addca133ce72d9cb791929d2e168d9204bc2 and 3f71443161b6ff424ca4f335e910469f46ed4c44 respectively. Nine inspected wrapper C++ translation units retain Apache license references; several have Android Open Source Project copyright headers. Do not rely solely on the top-level SQLCipher license.

Both reviewed native link maps report archive members from libcrypto.a, libc++_static.a, libc++abi.a, libunwind.a and the architecture-specific libclang_rt.builtins-*-android.a. Both retained ELF outputs dynamically require only libdl.so, liblog.so, libc.so and libm.so. Therefore static runtime and compiler-library notices must be explicitly classified, not inferred from dynamic NEEDED entries. NDK-wide notice files contain mixed toolchain licenses; distinguish linked components from tools used only to build. No conclusion that an entire toolchain license applies to the app is made here.

## Packaging finding: OPEN (distribution blocker)

Observed exact local input vendor-sqlcipher.aar SHA256 a3e7a7b853436fb00114b27e3e61724b1fe8dc67a03cdc24f62047d235839615. Neither outer vendor AAR nor nested classes.jar contained entry names matching license, notice or copyright. The prior local diagnostic-arm64-v8a.aar likewise had no such entry names. Its classes.jar matches the vendor's exact SHA256 5645a25ec54673d6593603d75ab19fd8db3ac9c4a3d83c74b28009b4bb3973d8. This does not establish that no attribution appears anywhere in documentation/resources, nor determine packaging of a future production APK. It identifies an actual missing standalone notice artifact in inspected archives.

Observed sqlite-android.aar SHA256 61694731fb7108d40e2b9ffbb72af21f8b3de33b4af304130cc62f42fa5e001d contains META-INF/androidx/sqlite/sqlite/LICENSE.txt. This single file does not establish complete distribution compliance.

Run 116 public inventory includes app releaseRuntimeClasspath (88 resolved modules) and core:data releaseRuntimeClasspath (21 modules); counts overlap and must not be added as unique shipped dependencies. The inventory includes test/build dependencies and a synthetic provider substitution; it is not a production software bill of materials. Reconcile eventual actual release APK/AAB contents and static link membership with notices before distribution.

## Release gate register

| Gate | State | Acceptance criterion / next action |
| --- | --- | --- |
| Reviewed native inputs and isolated build | PASS (study) | Preserve pinned source hashes, toolchain and flags. |
| Cross-host native output reproducibility | PASS (study scope) | ARM64 direct byte comparison, x86_64 exact recorded digest; fresh full independent build and APK signing reproducibility not inferred. |
| x86_64 16 KiB Room runtime | PASS (study) | Exact corrected artifact, 38/38; do not rerun without material change. |
| ARM64 16 KiB Room runtime | OPEN | Compatible ARM64 device/emulator, actual page size and disabled compatibility; execute same integrated test suite on identified APK. Do not purchase hardware or CI capacity without approval. |
| Source/license evidence | PARTIAL | Complete linked-component and embedded-third-party inventory, including upstream notices for AOSP/JNI sources and NDK runtime archives. |
| Distribution notice package | OPEN | Create release-specific attribution/notice bundle from reviewed originals; ensure it survives final packaging and is available to recipients; validate legal obligations separately. |
| Runtime dependency SBOM | OPEN | Derive actual release artifact inventory, identify exact versions/digests, static and dynamic native components, and license provenance; distinguish build/test-only inputs. |
| Native independent security review | OPEN | Separate qualified review of provider substitution, native source/flags, crypto configuration, dependency/advisory assessment and build provenance; no self-certification. |
| Recovery/release approval | OPEN | Review synthetic recovery, migration and key lifecycle coverage versus documented acceptance criteria; verify applicable release device coverage; record approval or explicitly retain HOLD. |

Next engineering task: prepare reviewable machine-readable inventory and notice-packaging plan, with tests that fail closed on missing expected notices in the eventual distribution candidate. Do not insert test-only provider into production or mark license review or independent review complete. No additional CI run needed for this audit.

## 07D6 — machine-readable notice baseline, 2026-12-22

Added notice-inventory.json (five pinned original notice payload hashes and unresolved gates), verify_notice_inventory.py (read-only APK-style ZIP verification under assets/third_party_notices/), and test_verify_notice_inventory.py. Commits a9b537112bd1c5ad215ce4f61daef9557c6113a9, f5dfc7e0fef67c24be07d620eda0df7ec32bc259 and 200e8bed80010a8833120653928c8e2c44d42a5d; exact remote contents verified. Local 12/12 unit tests passed (valid, missing, modified, duplicate, case collision, unknown, symlink, traversal manifest, open-gate requirement, duplicate JSON key, rejected release state and oversized payload). Synthetic non-installable ZIP containing the five retained exact original notice payloads passed. Existing local provider-study-arm64-v8a.apk was correctly BLOCKED by the new APK-style check for missing expected SQLCipher-Android notice. Neither archive nor original APK was modified for acceptance. No copyright/license text added to the repository; inventory references originals. Archive prefix is a proposed packaging convention, not a feature already integrated into the app. The check explicitly reports PARTIAL_STUDY_ONLY and RELEASE_HOLD, and is not a full APK security scan, license review, SBOM, or automatic release approval. No workflow or production changes. Next: classify actual linked runtime components and release-scope dependency inventory, then choose the reviewed notice package and integrate in a future isolated release-candidate packaging step.

## 07D6 — runtime-scope dependency classification — 2026-12-22

Verified retained run 116 archive SHA256 a652c2b408ce417758290655061b2bb848abcc53ad78f1454a1eb88f82a0fab9 equals GitHub artifact record. Actual-inventory.json SHA256 7d9407df2741827083eb79b58d0d7ac769a5d16cd01ceff86b1f4bdd6cd9d9a8, 338 unique name/version pairs, 0 unresolved; all declared configuration module counts match their actual package-scope assignments. New classifier classify_release_inventory.py and eight unit tests (all PASS) validate scope counts, uniqueness, unresolved graph and reject synthetic provider in either observed release runtime configuration. Output run116-release-candidates.json is a deterministic candidate list, license status UNREVIEWED for each row, not a shipping SBOM. Exact remote readback of three files verified (commits dc6507b66f259d23de167dd988b5b7a76de0fc0c, 56e7d3314be3a659e3be167b905e3f08438494f8, 88213e587e555491c3e1d58fdbd27af643d603ee).

Actual graph: app release runtime 88; core:data release runtime 21; overlap 13; union 96; outside those two scopes 242 (not automatically build/test-only). Eight core:data-only candidate coordinates are not present in the app release graph in this capture: androidx.annotation:annotation-experimental 1.5.0; androidx.room:room-common, room-common-jvm, room-runtime-android 2.8.5; androidx.sqlite:sqlite, sqlite-android, sqlite-framework, sqlite-framework-android 2.6.2. This is expected evidence requiring reconciliation at later app integration, not proof they are shipped. Actual local.synthetic:sqlcipher-openssl-room-study:4.22.0-study.1 occurs only in core:data debugAndroidTestCompileClasspath and debugAndroidTestRuntimeClasspath; the public scan maps it to vendor SQLCipher 4.22.0 in the same scopes. No synthetic provider in either inspected release runtime graph; do not treat it as a production dependency.

Further native component classification: original retained r30 link maps (SHA256 ARM64 bd9d63b86fd8ce14ff64c95b0e8ed7afba43d11398e11d375ab730bbd3905807; x86_64 1326337cf215fe27e7b59856297b6dd1d297217596e7bb4d2013c72f64f42e15) contain distinct referenced archive object-member names: libcrypto.a 819/829, libc++_static.a 3/3, libc++abi.a 14/14, libunwind.a 4/4, architecture-specific libclang_rt.builtins 12/1 (ARM64/x86_64). Counts are link-map references, not source-file counts or proof each member is wholly present after section garbage collection. This establishes specific native notice-review targets, not complete per-member licensing. Next: reconcile attribution for linked NDK runtime components and embedded source notices; build-only and test-only scope separation must be maintained; no production packaging yet. No additional CI used. Production HOLD.

## 07D6 — linked native runtime evidence — 2026-12-22

Added native-runtime-license-evidence.json (commit e292036cf6a384fa374c99a8617a40b0d380ec88). Verified full pinned r30 archive digest and four exact NOTICE sources against ZIP payload: top-level NOTICE and NOTICE.toolchain plus toolchains/llvm/prebuilt/linux-x86_64/NOTICE (SHA256 f96f763beb66a7ba7a667647fc64c0226ace875e590c831fdd9579ec1c1d91e1) and its sysroot/NOTICE (SHA256 0ed879a95b81b7d73beb4bc8ca5d1899ce5e3d65cedecbb9b642fc34d00005e8). Toolchain NOTICE contains LLVM Apache-2.0-with-exception text and named historical libc++/libc++abi licensing sections; this observation does not attribute every linked object or determine legal obligations. No full license text copied into GitHub.

For both retained r30 original link maps, extracted exact archive paths and distinct referenced .o member names; checked all names against llvm-ar t of the corresponding actual archive. Eight NDK archive payloads verified byte-for-byte against pinned NDK ZIP (four per ABI); two OpenSSL archive copies verified against corresponding locally built libcrypto.a. JSON records exact archive hashes, normalized relative source paths, archive unique-member counts, reference-set counts and SHA256 of sorted referenced names with trailing newlines, and pointers to candidate notice sources. ARM64: 852 total referenced names across five archives; x86_64: 851 across five. All referenced names found. These are counts of distinct archive-member names in link-map evidence, not proof that each object section survives linking. Toolchain/sysroot notice evidence is a review source, not a mandatory-final-distribution determination. Per-member attribution, third-party notices and legal/distribution review remain OPEN. Existing partial notice verifier and inventory unchanged; no production changes and no additional CI. Next: use the pinned evidence in a non-installable, isolated notice-packaging study; do not mark production approved.

## 07D6 — reproducible partial notice packaging study — 2026-12-22

Added build_notice_study.py and test_build_notice_study.py (commits 37efce3f2400d92cf0dd7bf3d610f073da9c3e30 and 61a89bfcd98688b933623fb340203ff9ec4b47af), verified exact remote contents. Generator accepts source directory using the paths in notice-inventory.json; validates pinned digests, rejects missing/modified/nonregular/symlink inputs, bounds payload sizes, creates deterministic uncompressed ZIP with fixed order, timestamp and permissions, re-verifies payloads against existing verifier, refuses overwrite and non-.zip destinations. It includes a conspicuous STUDY_ONLY.txt marker, never builds or signs an APK/AAB, and reports RELEASE_HOLD. Local unit tests 8/8 and existing notice verification regression 12/12 passed. Two local builds from staged exact originals yielded identical bytes (cmp PASS), SHA256 bc31dd9a4069fe780b402f5968115e6f90a013fd50be3a4e3c6fbc3861927e8f; ZIP contains five pinned notice payloads and marker, totaling 1284235 uncompressed bytes. Independent existing notice verifier PASS. ZIP/source staging remains local only, no redistribution of notice contents or production changes. This proves reproducible packaging of the partial five-input baseline, not completeness, legal approval, final Android assets integration or security audit. Future release-specific notice bundle still requires scoped reviewed originals, final artifact SBOM, independent security audit and ARM64 16 KiB Room runtime. Recommend next consolidating remaining evidence requirements rather than extending partial packaging or repeating successful tests. No additional CI used.

## F6.03 Native notices and dependency scopes

Run 52377167963 evidence archive 18085830313 and APK 18083972672 matched their logged ZIP digests. The actual inventory matches the run 116 SHA-256 above. Reclassifying the captured graph yielded identical JSON to run116-release-candidates.json. The app release scope has 88 entries and data release has 21, including 13 shared entries (96 candidates). These remain candidates pending final packaging review.

The diagnostic APK contains LICENSE-junit.txt and three AndroidX LICENSE.txt entries. None of the five pinned assets/third_party_notices paths is present. The synthetic SQLCipher bridge appears on the 34-entry Android test runtime classpath. Do not infer the final app's notice coverage from this APK.

Host run 52380158114 on 11c83f6 passed 15 host programs, 13 transcript tests and 32 notice/inventory tests. The native workflow now collects the five original files from the build tree before cleanup, verifies them against notice-inventory.json and retains partial-native-notices.zip separately. The live collection step awaits the next budget-approved native build. Check the retained ZIP with verify_notice_inventory.py before accepting it. No release assets or independent license clearance are implied.

ARM64 16 KiB runtime remains open. AOSP Cuttlefish requires an ARM64 Linux host for that configuration. The inspected workspace is x86_64 without /dev/kvm. GitHub-hosted nested virtualization has no official support. No paid device or runner was provisioned.

## F6.04 Native notice collection verified

Build fe85238a0a10d018e5bcd086d52d6022f7063e84, ARM64 run 52380680696, retained evidence 18086386240. Downloaded evidence ZIP SHA-256 9a57b8c9a31fbe15f26778fdb9108a0c1985374498930ac92a0d06ac6299d3ce and nested partial-native-notices.zip SHA-256 bc31dd9a4069fe780b402f5968115e6f90a013fd50be3a4e3c6fbc3861927e8f agreed with the job log. Reverified all five pinned original payloads plus the exact STUDY_ONLY.txt marker. The dependency inventory and ARM64 provider digest match the F6.02 baseline.

The strict study verifier checks the complete member set, regular file types, storage format, size budget and marker before checking payload hashes. The general APK verifier retains separate semantics. Host run 52380606962 passed all 15 host programs, 13 transcript checks and 34 notice/inventory tests, including extra content and altered marker cases.

This closes F6.03 live collection only. Packaging is separate from application assets. Remaining work includes the 96 candidate dependency reviews, embedded third-party notices, runtime classification, distribution review, independent security review and ARM64 16 KiB execution. Production HOLD.

## F6.05 Declaration coverage

Run 52382095144 retrieved all eight data-only POMs from Google Maven and checked group, artifact and version. data-pom-declarations.json retains the URLs, digests and declarations. The 88 app coordinates match docs/audits/06c/release-license-inventory.tsv. Of these, 75 are app-only and 13 are shared with data. All 96 unique captured candidates declare Apache-2.0.

Run 52382322230 (9f6bea2335bf4d79879d69d4e5f8244d6a316d6d) passed the offline reconciliation, four additional tests, 34 notice/inventory tests, 13 transcript tests and all 15 host programs. Run python3 reconcile_declarations.py from this directory for the captured baseline. Optional --refresh-check compares the eight direct publisher responses again. A new Gradle graph requires reclassification and comparison to the baseline before relying on this result.

The original candidate snapshot remains historical. This closes only the missing declaration records. Review bundled binaries and embedded code separately, including the 06C emoji2 repackaged JAR, notice obligations and final distribution assets. Native inputs remain separate. Production HOLD.


## F6.06 Embedded Emoji2 classes

Foundation run 52382872602 on 2a77c113a9ac72c06b5317c76af4583f5908cd05 passed 92 quality tests and 8/8 API 35 UI tests (XML, zero failed, skipped or errored). The UI suite is separate from ARM64 Room qualification. Normal cache artifact 18085069951 matched SHA-256 cf1fa182ef772f3270deb8eaf3cb1dedd69fb1dfdc0c1ff46f0446c46d48378e. See [retained class evidence](run184-emoji2-evidence.json).

The app graph had 88 coordinates, 57 matching runtime archives and 31 coordinates without a matching cache binary. The pinned Emoji2 1.4.0 AAR contains libs/repackaged.jar. All 49 relocated class names under androidx.emoji2.text.flatbuffer occur as DEX definitions in each of debug, QA and release. APK hashes agree between the class and archive reports. FLATBUFFERS_1_12_0 is a compatibility marker. It does not prove exact source version or byte identity.

Release APK SHA-256 bae419e0db4b8d0f0b23145190669c461b30cf860715252323061ad24ff7ddac has five recognized license paths with one shared digest. Neither the Emoji2 AAR nor its nested JAR yielded a recognized notice path. Review upstream provenance and applicable attribution before distribution. Keep production HOLD.


## F6.07 FlatBuffers comparison and attribution review

Runs 52385644898 and 52385780784 matched 45/45 reference classes in com.google.flatbuffers:flatbuffers-java:1.12.0 against the pinned Emoji2 nested JAR using compare_emoji_runtime.py. Compare javap -p -s -c -constants after relocation, pool index and instruction position normalization. This is strong compatibility evidence, not a byte match or proof of the originating commit. Four additional classes are MetadataItem, MetadataList and their Vector classes. Review their provenance separately. AndroidX build context: https://android.googlesource.com/platform/frameworks/support/+/e3192709befd3623a24b2bd8a6ab04b311087386/emoji2/emoji2/build.gradle

The Maven Central 1.12.0 sources JAR contains separate 2008 redistribution conditions in Utf8Safe.java. The release variant includes the corresponding class. Review materials in emoji2-review preserve those terms, the Google copyright lines, the Apache text matching the run 184 license digest and the comparison record. No Apache header was detected in ArrayReadWriteBuf, ByteBufferReadWriteBuf, ReadBuf or ReadWriteBuf. Confirm attribution scope in distribution review.

Offline run 52386017336 validated both text hashes, 49 class records, 3 comparison tests, 51 earlier checks and 15 host programs. The draft materials are outside application assets. Do not treat them as distributed until packaging and the resulting APK are checked. Production HOLD.

## F6.08 Offline Emoji2 terms in the foundation app

Run 52386843613 on 1806b59c58c53f87eedb9824a4fcfe1b53cb1746 passed 93 quality tests and 9/9 API 35 debug UI tests with no errors, failures or skips. The new offlineLicenseDialogShowsBothTextsAndCloses case checks the Utf8Safe attribution and end of Apache terms in the Settings dialog, then returns to Settings. Czech and English labels are supplied. The original terms remain in English.

The UI XML (18090385000), manifest reports (18087103700) and archive evidence (18087698884) ZIP digests matched the workflow log. Debug, QA and release contain both exact assets under assets/licenses/emoji2/ (10175-byte Apache license and 1974-byte FlatBuffers notice). All three manifests retain allowBackup=false and usesCleartextTraffic=false. Release APK SHA-256 c0528fbdbafea2bef099da62f866fc33f8853e0945688fbe650f39f909cd51b8.

This supersedes F6.07's packaging gap for these two texts only. The foundation APK is separate from the experimental native recovery build. Remaining gates include distribution review, native notices at integration, independent security review, independent freshness protection and ARM64 16 KiB runtime evidence. Production HOLD.

## F6.09 — Packaged manifest and backup policy regression checks

[Recovery host regression 52461195102](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52461195102) passed at `c68144bff0a0aee11a41e175850d9cd6930d828f`. Logs confirm 15 host programs and five suites of 13, 34, 4, 3 and 18 tests. The last suite checks manifest and backup policy with synthetic fixtures. PR #5 now runs it on relevant checker changes.

Reject additional backup XML configurations until all alternatives can be inspected. Reject ambiguous paths, unexpected backup agents, restore flags, storage management activities and startup provider URI grants or path permissions.

Local replay of decoded debug, QA and release outputs from foundation run 52386843613 (artifact 18087103700) passed both updated validators. No fresh APK build or device test. This covers packaged declarations only. Independent security review, freshness protection, distribution review and ARM64 16 KiB runtime evidence remain open. Production HOLD.

## F6.10 — Foundation isolation declarations

[Recovery host regression 52461663248](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52461663248) passed at `4cf4115d7433d027fb58e924902277ddb69b295a`. Logs confirm 15 host programs and suites of 13, 34, 4, 3 and 22 tests.

The manifest checker rejects shared UID, package visibility queries, direct boot access on the application or its components, device-protected default storage and any release profileable declaration. These are foundation policy restrictions. Four added synthetic tests exposed seven failures before the fix. All 22 policy tests passed after it. Local replay of the three decoded manifests from foundation run 52386843613 passed.

Static checks only. No new APK build, runtime storage verification or independent review. F6.09 release gates remain open. Production HOLD.

## F6.11 — Backup XML structure and exclusion coverage

[Recovery host regression 52462163596](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52462163596) passed at `2ccfcfd2c615d315d17559e35aafd148f1b665d2`. Logs confirm 15 host programs and suites of 13, 34, 4, 3 and 26 tests.

Synthetic tests exercise narrower paths in nine domains across legacy backup, cloud backup and device transfer (27 combinations). The existing checker rejected these. Seven additional cases exposed acceptance of nested include elements and extra container attributes. The checker now requires leaf exclusions and attribute-free containers for the current foundation policy. All 26 policy tests passed locally and in CI.

Decoded backup XML and manifest replay passed locally for debug, QA and release from run 52386843613. No new APK build or device transfer test. These results concern static policy enforcement only. Production HOLD.

## F6.12 — ARM64 transcript consistency

[Recovery host regression 52462507940](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52462507940) passed at `cc677bebad235e6e8f50144e79c769681184797a`. Logs confirm 15 host programs and suites of 17, 34, 4, 3 and 26 tests.

Seven synthetic cases showed acceptance of conflicting counts, a failure summary, repeated summaries or duplicate/misplaced result fields. Result fields now follow the complete 69-case matrix and precede the final instrumentation code. The optional JUnit OK summary must match the matrix count if present. Tests also cover inline CRLF summaries and a simulated final code inside stream text.

All 17 transcript tests passed locally and in CI. This checks text consistency only. APK provenance, device identity and physical ARM64 16 KiB execution of the 69 tests remain separate requirements. Production HOLD.

## F6.14 — Completion review, 2026-12-29

Baseline 2841deb665e20f5f82ab7da81462f250c5b6c303, draft PR #5. F6 remains open. Production HOLD. Prior entries are historical evidence. Priorities below sequence work, all applicable release gates still apply.

[Host regression](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52463346093/job/162297314481) passed for F6.13, including 4 synthetic preflight, 17 transcript and 67 other Python tests. No physical execution in this job. See [manual evidence](../../tools/sqlcipher-candidate/manual/README.md).

| Priority | Outstanding evidence | Acceptance |
| --- | --- | --- |
| P0 device | F6.02 on physical ARM64 | Verify provenance, installed digest against run 52377167963, 16384-byte pages and compatibility mode off. Retain same-session evidence of all 69 expected tests passing without skips and check transcript. Preflight alone cannot bind the results to the device. The recorded API 35 phone at 4096 bytes only demonstrated loading. |
| P0 recovery | Protection against rollback | Document what trusted state survives each restore scenario and how an older valid snapshot is detected. Cover restart, interrupted restore, lost state and migration. Require explicit handling of unknown freshness before integration. |
| P1 inventory | Native and embedded components | Reconcile linked inputs and embedded code with original notices. Reconcile 96 candidates with the eventual shipped binaries, versions and hashes. Verify the final SBOM and recipient-accessible notices against that package. Five study texts and the foundation dialog are partial evidence. |
| P1 review | Independent security and distribution reviews | Supply build provenance, provider configuration, dependency findings, recovery and key lifecycle evidence and notice inventory. Record independent findings, resolutions and release decision before lifting HOLD. |

Next proposed F6.15: map existing recovery tests to rollback scenarios and identify missing cases before selecting a freshness mechanism. This can proceed without hardware. Preserve existing x86_64 evidence. No repeat installation on the unchanged 4 KiB configuration.

## F6.15 — Rollback coverage and remaining cases, 2026-12-29

Reviewed at d3803202854d0257bfff87e93617cd8801c9055f against the F6.13 host log linked above. These checks cover local recovery transactions. They do not establish which portable backup is newest.

| Scenario | Existing host evidence | Limit |
| --- | --- | --- |
| Interrupted update or old journal | [JournalRestartTest](recovery-startup-kotlin/JournalRestartTest.kt) retains prior bytes and orphan evidence. Either direction of journal/anchor mismatch and a missing journal with a verified anchor yield HOLD. | Simulated restart only. No durable external reference or device power-loss result. |
| Missing trust | [JournalAnchor](recovery-startup-kotlin/JournalAnchor.kt) distinguishes both absent from a match. [Owner test](recovery-startup-kotlin/VerifiedRecoveryTransactionOwnerTest.kt) rejects authenticated-only evidence, stale generation and unknown binding before commit. | Both absent cannot establish first installation. |
| Coordinated replay | [Resolver test](recovery-startup-kotlin/VerifiedGenerationResolverTest.kt) rejects the old journal with a current reference or current binding. Replaying all three inputs, including an old reference supplied as Verified, resolves generation 2 after 3. | Expected counterexample. No independent freshness provider demonstrated. |
| Replacement phone | [F5.15](../../tools/sqlcipher-candidate/manual/README.md) records synthetic transfer and fresh local key reopen. | Successful import does not prove recency or continuity with the source. |

### F6.16 proposed acceptance cases before Android integration

1. Compare two valid exports from one lineage in both orders. With a trusted later checkpoint, flag the older export and preserve the active database. Without comparable evidence report unknown. Never infer order from file timestamps or a valid signature alone.
2. Model reinstall, key loss and a replacement device separately from a confirmed first install. With no trustworthy history, prohibit automatic replacement and retain existing data. An intentional historical restore requires a separate explicit decision.
3. Interrupt before and after each durable update of the journal, database selection and independent checkpoint. Restart twice. Require consistent selection or HOLD with preserved evidence and no background writes.
4. Retain the coordinated replay counterexample. A local copy restored with the database cannot provide independent evidence. Review the offline trust model before implementing a provider.

No new runtime checks, production changes or release approval. F6 remains open.

## F6.16 — Synthetic freshness acceptance cases, 2026-12-29

[Host acceptance model](test_restore_freshness_study.py) at 328f5a217ccd2658a2b02e073e446416d8e25435. From this directory run
`python3 -m unittest -v test_restore_freshness_study test_restore_swap_study`.
Local PASS: 6 new cases and 8 existing swap regressions. No Actions result claimed.

Both export orders yield the same comparison against a fixed trusted reference. Without it, order is unknown. A fork, unrelated lineage or unconfirmed higher sequence also yields unknown. Empty destinations model only the shared lack of evidence after reinstall, replacement or first use. Matching metadata never grants automatic replacement.

Seven file boundaries plus two simulated reference boundaries were interrupted by exceptions. Two read-only startup evaluations per case preserved all captured files and both original payloads. Before intent the original remained selected. Pending work stayed on HOLD. These are repeated reads, not Android restarts or hardware durability tests. The reference is an in-memory assumption. Coordinated replay still produces an apparent match.

Next F6.17: define the offline recovery decision table for unavailable history, lost keys, confirmed first use and deliberate historical import. Separate ability to read an export from permission to replace local data. No production integration or independent checkpoint yet. Release HOLD.

## F6.17 — Proposed offline recovery decisions, 2026-12-29

Scope: decision contract only. Apply [startup and key custody](android-recovery-architecture-study.md) before the [restore sequence](restore_contract_model.py). Destination safety, local journal continuity and export age are separate questions. No decision below grants automatic replacement.

### Destination checks in priority order

| Observation | Decision | Permitted action |
| --- | --- | --- |
| Pending intent, interrupted switch, conflicting evidence or missing required local transaction reference | REVIEW_REQUIRED | Retain both generations, keys and journal. Block new imports and background writes. Reconcile the interrupted transaction first. |
| Existing data with a missing or unusable key, unreadable storage or uncertain inventory | UNKNOWN | Preserve originals. Never regenerate a key over an existing generation or reset automatically. A separately readable export cannot authorize overwriting this destination. |
| Existing readable database with consistent local state | EXISTING | Read-only preflight. Require verified safety copy under exclusive access before staging can be accepted. |
| Confirmed first use with verified absence of all local recovery evidence and runtime writes blocked | VERIFIED_EMPTY | Offer explicit creation or restore. Recheck emptiness under exclusive access. No automatic initialization. |
| Reinstall or replacement phone | UNKNOWN until independently checked | An empty directory alone proves nothing. If all local absence checks pass, allow the verified-empty path after explicit selection. Keep source history unknown unless independently established. |
| Anything else | UNKNOWN | Preserve evidence and stop. |

### Export checks after destination classification

| Evidence | User decision |
| --- | --- |
| Unreadable, unauthenticated or invalid content | Stop before staging. Allow selection of another file. No override. |
| Matches trusted checkpoint | Offer normal restore review. A match does not establish that local edits are included. |
| Older in the same lineage | Label historical. Require a deliberate historical selection in addition to final confirmation. Preserve the current checkpoint and record any approved import as a new local generation. |
| No comparable source history or higher unconfirmed sequence | Display “Aktuálnost zálohy nelze ověřit.” Allow isolated preview after validation. On a verified-empty destination require explicit acknowledgement before import. On existing data keep replacement blocked pending a reviewed policy. |
| Known fork or different lineage | Keep separate from ordinary restore. No automatic merge or replacement, even if the comparison model returns UNKNOWN. |

Before any swap require explicit preparation, quiescence, baseline verification, staged reopen with a new local key and a distinct final confirmation bound to the exact export and destination generation. Recheck under the same owner. Changes invalidate confirmation. Cancellation before intent preserves the active data. After intent require review. Keep background writes blocked until startup and recovery checks pass. Never lower a trusted reference to the imported version.

Local baseline at 65d32893332a669f7bc5b9bdbec7eab2b5954a5c: 22/22 existing Python tests passed across test_restore_contract_model, test_restore_freshness_study and test_restore_swap_study. These suites do not implement this table. No Android execution or independent reference provider. Release HOLD.

F6.18 proposal: exercise the combined decision table in an isolated host model, including conflict precedence, explicit historical choice, changed input after confirmation and preservation on denial. Keep production wiring separate.

## F6.18 — Offline decision model, 2026-12-29

[Policy](offline_restore_policy.py) and [tests](test_offline_restore_policy.py) consume synthetic classifications and the existing restore sequence. Pending recovery or untrusted local continuity takes priority. Known forks must be classified as CONFLICT before age comparison. A verified-empty target does not need an old database key. A missing key on an existing target blocks preparation.

Local command in this directory: `python3 -m unittest test_offline_restore_policy test_restore_contract_model test_restore_freshness_study test_restore_swap_study`. 28/28 passed (6 new, 22 regression). One test exhausts 480 decision combinations. Final confirmation is distinct from historical selection or acknowledgement. Eight changed observations denied intent with the synthetic state preserved.

Limits: identities, validated classifications, staged state and exclusive ownership are supplied by the harness. Equality checks cannot prove provenance, detect a change that was reversed, enforce one-time consumption or persist an independent checkpoint. No Android execution, production authorization or CI result inferred. Release HOLD.

Next F6.19: bind staged evidence to the exact preparation attempt and exercise cancellation, repeated confirmation use and stale sessions before any production integration.

## F6.19 — Single-use confirmation study, 2026-12-29

[In-memory owner](restore_attempt_study.py) and [tests](test_restore_attempt_study.py) wrap F6.18. Each preparation starts a new sequence. The owner accepts events only for its current handle. An identical retry invalidates old handles and even value-equal approvals. Cancellation before handoff revokes consent. An observed mismatch consumes the approval. Successful handoff seals that owner for review, without writing intent or changing storage.

Local run: `python3 -m unittest test_restore_attempt_study test_offline_restore_policy test_restore_contract_model test_restore_freshness_study test_restore_swap_study` passed 37/37 (9 new, 28 regression). Repeated both concurrency cases 100 times each with 200/200 passes: exactly one of eight consumers won and cancellation versus handoff had exactly one winner.

Scope: one process, one owner, synthetic events and object identity only. F6.18 predicates alone remain reusable. No persistent ownership, crash recovery guarantee, Android execution, independent freshness evidence or CI result claimed. Release HOLD.

F6.20 proposal: test the gap between handoff and durable intent using existing synthetic file boundaries. Distinguish cancellation before handoff from restart review after intent. Do not retry a swap automatically.

## F6.20 — Process exit across consent and intent, 2026-12-29

[POSIX handoff tests](test_restore_handoff_study.py) join the F6.19 owner to the synthetic file swap under exclusive access. Local Python unittest discovery in the isolated six-suite workspace passed 39/39 (2 new methods, 37 regression). Run the new cases with `python3 -m unittest test_restore_handoff_study` from this directory.

Ten child exits, each followed by two fresh in-memory owner checks in the parent. Cancellation, before consumption, after consumption and before intent left identical files. These histories cannot be distinguished on disk. No automatic retry. A fresh explicit attempt was required in the harness. Six later exits retained both payloads and blocked even newly presented consent: one incomplete intent, three old-active review states and two new-active review states. The blocked ticket was also invalidated.

Test harness only. A process exit preserves OS caches and cannot establish power-loss durability. No independent checkpoint, cross-process exclusion, production wiring, Android execution or CI result inferred. Release HOLD.

F6.21 proposal: compare these host outcomes with the Kotlin startup and transaction gates, identify any mismatches and prioritize outstanding integration evidence before adding further simulations.
