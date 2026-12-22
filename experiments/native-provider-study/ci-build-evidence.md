# Repeat native build and diagnostic CI preparation — 2026-12-21

**PASS for clean local rebuild and APK packaging. Runtime still pending.**

The new shell scripts build_native_study.sh and android-smoke/build_probe_apk.sh were executed end-to-end from fresh build directories. Exact pinned official inputs were SHA256 checked (using previously verified local archives where present); the source archive, signature and certificate were retrieved anew and verified. Both SQLCipher Git checkouts were freshly fetched and fsck checked. The native verifier passed the flags, linker command, map, 16 KiB ELF and dynamic dependency checks.

- Repeat OpenSSL archive SHA256 25e3ac22ce80ed791ca97d103a36f08df3888c5719d11e7fc5231cc1180ddcea. Original cc62463ce04e53c69ea31042a0ae9a610b131105654d821e3d944194d5319860. All 1021 archive member names matched; 1020 object hashes were identical; sole differing member libcrypto-lib-cversion.o contained different "built on" timestamps at otherwise matching observed compiler/platform/version strings. Upstream util/mkbuildinf.pl documents SOURCE_DATE_EPOCH handling. Recommend pin a reviewed release-source epoch and validate two clean builds as a separate reproducibility gate; do not claim identical whole archives or binaries today.
- Generated sqlite3.c and sqlite3.h SHA256 matched prior evidence exactly. Rebuilt native SO SHA256 ae39bd29c4878dd88500fd1a0b4e2ce447fe28a9890c833b2ea39cad432411b8; link map SHA256 133bb30c922aa6ed6dd7e360dd21c06e3969fdf93c1d17d049e25a1584d821ae. Actual new binary identity deliberately differs from previous study; evaluated its own link evidence rather than reusing prior conclusions blindly.
- Diagnostic APK SHA256 9a266813f521086fb9f2c774ca68847eff659fbb8f026894dd5cc93350bd5b0e, signed with a new throwaway local key, verified v2/v3 and 16 KiB ZIP alignment. Exact rebuilt SO embedded, x86_64 only, no declared permissions, non-production package cz.banger.providerstudy.
- No binaries, test signing key or credentials committed. No real user data.

On this branch only, existing manually dispatched .github/workflows/foundation.yml now adds job openssl_provider_runtime_study selected by existing sqlcipher-16kb mode, exact experiment branch and existing BANGER_CI_APPROVED variable. Default branch and original candidate workflow remain unchanged; other jobs do not match this branch/mode. Hard 25 minute overall timeout, no push/schedule trigger, no artifact upload, source-to-APK build with exact input validation, real API35 16 KiB official image revision 5, bounded boot, explicit compatibility mode disabled, runtime probe and transcript check. YAML parsed locally, scripts checked and remote content read back. Actual CI runner environment and runtime not yet verified.

Before dispatch recheck account's included usage and zero paid Actions budget. Do not change settings or spend paid resources. Runtime result alone does not close release HOLD; further Room integration, all ABI coverage, supported NDK assessment, reproducible builds, license distribution and independent review remain open.

## Run 100 — 2026-12-21, CI packaging PASS; runtime BLOCKED by runner disk

Workflow run 50815658299 / job 156824877599 on commit f070e327723c7807d878f67e50b345b98a2cc6a8. Actual logs verify 18 mocked guards, signed OpenSSL archive, all 30 flags, actual native link and ELF checks, and signed diagnostic APK packaging. The official image revision 5 installed. The emulator process exited before boot: available 5132.80 MB, requires 7372.80 MB to create userdata. No APK installation or actual runtime test took place; this is infrastructure failure, not proof of provider compatibility or incompatibility.

CI hashes observed in logs:
```
2026-12-21T13:55:48.2216316Z d5aae1209e7af6e87791563cf4e39e42bf15e37baa281c3bcf8a016cab55fc33  /home/runner/work/_temp/provider-native/out/libs/x86_64/libsqlcipher.so
2026-12-21T13:55:48.2250995Z f3a06c9925f554e3fea97808baa8cd9edf7c4fb68e9ac1c45b149f2991eb12a5  /home/runner/work/_temp/provider-native/sqlcipher-link.map
2026-12-21T13:56:12.9346769Z 735ca3626f26923c6cbb93fadbe413d23222a13b6844399e1d7b08b728852aa7  /home/runner/work/_temp/provider-apk/provider-study-x86_64.apk
```

Fix commit b2d18d55d041e325e1fc66b7d5edaaac4a85ff8f stages only the verified APK and its digest, verifies the copied bytes, then reclaims only the three named temporary build directories on the isolated runner. After image installation a conservative 9 GiB space check guards emulator startup. Emulator metrics are disabled; failed synthetic instrument transcript is printed if present. Local YAML parse, shell syntax and two synthetic filesystem tests (valid copy and cleanup, invalid digest blocks cleanup) passed. Other workflow jobs are unchanged. Re-dispatch only with existing zero paid budget. Runtime remains pending; production HOLD unchanged.

## Run 101 — 2026-12-21, cleanup PASS; conservative guard BLOCKED runtime

Run 50836308909, job 156896429349, tested commit 85312a4c8f1ce94582e2634e2dc926a0003a2ec5. Native and APK jobs passed again. Verified stage/copy step passed and reclaimed 2.1G native, 639M package and 872M inputs; free disk restored to 14G. After emulator and official image revision 5 were installed, 8.5G remained. The added 9 GiB self-imposed guard stopped before emulator launch. No native runtime test occurred. The runner's actual minimum previously measured was 7372.80 MiB (6 GiB userdata plus 20%); Google emulator source confirms that sizing behavior (https://android.googlesource.com/platform/external/qemu/+/refs/heads/emu-32-release/android-qemu2-glue/main.cpp). Do not shrink userdata below its minimum or disable its own checks. Commit d235a2c91fba4d1896107d3987ab9a8cee1f8361 changes only the diagnostic guard to 8 GiB, still above measured minimum, leaves emulator configuration and runtime security checks unchanged. YAML and all relevant shell syntax checked; 7/8/8.5/9 GiB threshold cases verified locally. New runner capacity and actual boot remain unverified. Production HOLD remains.

## Run 102 — 2026-12-21, actual 16 KiB emulator preflight PASS; APK install confirmation BLOCKED

Run 50837782717, job 156901574141, commit 498805ed96ccef536e0fa08440362947c18b4273. All build, package, scratch recovery and image setup steps passed. The emulator started, boot completed and run_probe.py reached installation after verifying all six preflight conditions including 16384 page size and both compat properties. The script reported "Diagnostic APK installation not confirmed" after a zero-exit ADB install command. Its exact stdout was not logged; the most plausible cause is the standard two-line streamed-install success response, which the previous strict single-line comparison rejected. Actual installation and instrumentation not proven; no runtime provider PASS yet.

Commits b7d0fcdb76a98dfad299806a6297d2967396db4d and ae0324f2a176d78a73024a784d978106a2015c90 support only exact single-line success or exact known streamed-install success transcript, require independent exact package manager registration, and show bounded diagnostics on nonzero exit or unknown output. Added tests for normal multiline response, ambiguous responses, missing exact package identity, and nonzero ADB failure. All 22 mocked runner/verifier tests passed locally. No checks for signatures, hash, simulator, 16 KiB or runtime provider were removed. Production HOLD remains.

## Run 103 — 2026-12-21, verified x86_64 16 KiB runtime PASS

Run 50859102873, job 156975895332, tested commit da11a84d808541fb81aad6cdb424bae70700cfa8. All job steps succeeded; actual log confirmed 22 mocked guard tests, exact source signature, all 30 flags, actual ELF + linker evidence, APK signature/alignment, and official image revision 5. Real isolated emulator preflight explicitly passed 16384-byte pages with compatibility mode disabled. The exact diagnostic package installed, executed and was removed. Source ProviderSmoke.java (blob 4303a92028dde376e8a0d30e0b4535f2bc236a2b) checks encrypted file header, correct-key reopen and record recovery, wrong-key rejection, byte-for-byte preservation following wrong key, subsequent correct-key recovery. Overall PASS and instrumentation code -1 observed, not inferred from job status alone.

```
2026-12-21T17:39:11.2800772Z INSTRUMENTATION_RESULT: cipher_version=4.22.0 community
2026-12-21T17:39:11.2817074Z INSTRUMENTATION_RESULT: page_size=16384
2026-12-21T17:39:11.2833910Z INSTRUMENTATION_RESULT: provider=openssl
2026-12-21T17:39:11.2847423Z INSTRUMENTATION_RESULT: provider_version=OpenSSL 3.5.10 1 Dec 2026
2026-12-21T17:39:11.2853920Z INSTRUMENTATION_RESULT: result=PASS
2026-12-21T17:39:11.2873726Z INSTRUMENTATION_CODE: -1
```

Run-specific SHA256: libcrypto.a 3598476932762fc9171f3d049ce5b43f23fc022ff9fe6966830723ba76f150c1; libsqlcipher.so 45f2b6e3acf33b3f79f5d201c579ddc3b1817a675f94e736b60a28f0135f0cad; map f3a06c9925f554e3fea97808baa8cd9edf7c4fb68e9ac1c45b149f2991eb12a5; APK 0d40ca0412e81437aafe41946071b8caea1b3d51595a285767d4879010acee4b. The unsigned underlying binary may differ between builds; the one tested was generated in this run and validated with its own hash. No release artifact or signing credential published.

Decision: positive feasibility evidence for OpenSSL provider on x86_64, not full production approval. Remaining gates in order: pin build timestamp and compare independent native rebuilds, assess supported NDK and arm64-v8a with exact native flags and ABI inspection, validate actual Room module using reviewed provider and synthetic migrations/persistence/wrong-key cases, review dependency provenance, current security advisories and redistribution/license obligations, device coverage and independent release review. Preserve existing production HOLD until all required gates pass. No changes to main, release app, or user data.

## Native repeatability experiment — two fresh local builds, 2026-12-21

Pinned SOURCE_DATE_EPOCH=1796135111 (VERSION.dat timestamp in the signature/hash-verified OpenSSL archive, 2026-12-01 14:25:11 UTC) in build script commit 1cd99865acd35900b1f9d0c0243c31b2d0ae2d35. Built independently in distinct fresh directories using the same fixed input archives (each checked), two fresh exact SQLCipher Git fetches, verified 30 flags and ELF/link checks; both build processes exited 0. Comparison tool and 4 mocked tests committed (95211b33372bd2167e6537c710d95876d23becd4, f98c17a3212930db2570db67525ad40cdb055f95); all four tests passed locally.

Actual comparison:
- OpenSSL libcrypto.a identical SHA256 0fb5c67c32e6a03a60cce8084620301c5634aa4bb10108ebaf70da87cb27856a.
- sqlite3.c identical 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319; sqlite3.h identical 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6.
- Stripped SO A f110c8ae5e65a5db8a44a63f1dfee187929b75dcf346995925d6d6926a0f71f6 versus B 7ce3f7f5101677675391360737b6c1e4efeeb9b24355796c7d28381729178d3c. Both length 7390856 bytes. Byte-by-byte comparison showed exactly 20 differing bytes, offsets 0x318–0x32b, solely the GNU build-ID descriptor (readelf verified section offset and IDs 0e2ec56320e6f47c3f3ec6ddeb8a1cf69556bd77 / 9a0d4f1d50d0eef85e00e8024c16aa7ca7bed644). All other bytes identical. Unstripped ELF .debug_str contains differing absolute build paths. Likely cause is path-dependent debug information at link time, not yet proven by remapped rebuild. Link-map hashes differ as expected with absolute input paths. Strict comparison tool correctly BLOCKED on SO bytes; do not strip/overwrite build ID or weaken comparison. Next: test deterministic debug path mapping retaining build IDs, compare independently and revalidate runtime on exact new artifact. Keep all existing feasibility evidence and release HOLD unchanged.

## Native repeatability — fixed source paths, 2026-12-21 (local PASS)

Commit 2468790f163654d9511bf621a5c76558c413dd2e adds NDK APP_CFLAGS=-ffile-prefix-map=$work=/banger-native-study without changing reviewed defines/linker flags. A pinned clang fixture compiled from two distinct directory paths yielded byte-identical objects and no original path in object bytes. Two full fresh builds remap-a/remap-b independently checked pinned archives, exact source signatures/Git commits and all 30 defines; both exited zero. All ten actual C/C++ compile commands in each log contained the mapping flag. Each unstripped SO included the synthetic mapped path and no original build-root path. Native verifier passed both, strict compare_native_rebuilds.py passed all four artifacts, and cmp independently confirmed the exact stripped SO byte equality.

- OpenSSL archive SHA256 0fb5c67c32e6a03a60cce8084620301c5634aa4bb10108ebaf70da87cb27856a.
- sqlite3.c SHA256 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319; sqlite3.h 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6.
- Both SOs: 7390856 bytes; SHA256 b916cfbc9fb17e236b160bae8cf0c337cb727a0d5c9ba5fdec28499d874a736c; genuine GNU build ID 834ff0a9e912c4126706df43d05b2bd5b30ca821, preserved. No normalization of compared binary bytes or ignored sections. Link maps still differ (absolute paths) and are diagnostic rather than delivered binaries.
- 11 comparison/source verification tests and 22 mocked runtime checks passed locally (33 total, with signed fixtures configured).

Scope: same host/toolchain, distinct clean build folders; this is not cross-host reproducibility or deterministic APK signing. Run 103 tested an earlier exact build; new remapped binary has not yet been executed on Android. Next re-run existing budget-gated x86_64 16 KiB runtime study on the new exact commit; separately assess ARM64 and supported NDK; Room integration and production HOLD remain. No release app or user data touched.


## Run 104 — 2026-12-21, remapped native build runtime PASS

Run 50876750873 / job 157037530995, checkout e150d5688f7a129289d0f24f4d79bbfb90969aa3. All steps succeeded. Actual logs verify signed OpenSSL source archive, all 30 reviewed defines, final linker/ELF audit, signed diagnostic APK packaging, isolated 16384-byte x86_64 emulator with compatibility disabled, successful real instrumentation and diagnostic package cleanup. Observed result:
```
cipher_version=4.22.0 community
page_size=16384
provider=openssl
provider_version=OpenSSL 3.5.10 1 Dec 2026
result=PASS
INSTRUMENTATION_CODE: -1
```
Run-specific SHA256:
- libcrypto.a 0fb5c67c32e6a03a60cce8084620301c5634aa4bb10108ebaf70da87cb27856a
- sqlite3.c 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319
- sqlite3.h 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6
- libsqlcipher.so c6426b511ac7b6c64d6e6f3c053b6fbdb935a3579d356f8c752b5c1bfe1c1e97
- map 557665265dca3ec4231aa688358efa82d5e54ab4d245951aba34e155c37a81b2
- APK 8fda64669095d49dd74fc2abe40610f6655af77f209095ba813d247eeda5783f

OpenSSL and generated SQLite input bytes match both fresh local builds, but CI SO differs from local b916cfbc...; no byte-level comparison with CI artifact available. Same-host repeatability remains established; cross-host reproducibility remains open. This exact CI SO passed the probe, not the local SO by inference. Advance to isolated ARM64 and supported NDK assessment; no Room/production approval. All data synthetic.


## ARM64 native feasibility baseline — 2026-12-21 (local cross-build PASS)

The reviewed build script now accepts an explicit arm64-v8a or x86_64 ABI, default unchanged. The verifier checks the exact ELF Machine field for the selected ABI; no provider, flag, linker, or alignment checks relaxed. Unsupported ABI blocked before creating a work folder. Commits e815bf602bef3351ca049cffcb2f15a24363432f, a19af6a324e4b205f9e7d3fe307ebfc2cea4224b, 0b6760f93efca562658eaf8366859d022d78ab13; all three remote contents read back identical. 9 new synthetic ABI guard tests, 11 source/comparator tests, 22 mocked runtime tests passed (42 total). Existing actual x86 evidence passes default and rejects ARM64; new actual ARM64 evidence passes arm64-v8a and rejects x86_64.

Fresh local arm64-baseline build completed with exit 0 using the same signed OpenSSL release, freshly verified exact SQLCipher Git commits and pinned NDK r25c archive, API 23, same 30 defines and existing 16 KiB linker flags. OpenSSL target android-arm64, ndk-build APP_ABI=arm64-v8a. Actual ELF64 AArch64, three LOAD segments each aligned 0x4000 with congruent offsets, only libdl/liblog/libc/libm dynamic dependencies. Exact linked OpenSSL symbols and no old-provider evidence; actual generated C/H byte-identical to local x86 baseline. Build produced 6678496-byte SO.
- libcrypto.a SHA256 9bd190a30665c55a236480b183f1bf58211c3748e39b1436eeb42f86ec918aa3
- sqlite3.c 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319
- sqlite3.h 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6
- libsqlcipher.so 5a238a0f8ca8013c6ebe02435de4574f867ebf1e91bad56ae43def553a362edd
- link map 75dd9922dbc2e9e37e545f279433ad3e0356460cf2b1f066e9a4ae7553a23038

No ARM64 execution or APK packaging claimed. Existing comparator and diagnostic APK/runtime runner are still x86-only. No production changes. Supported toolchain assessment: official Android NDK download page and NDK wiki list r30 LTS (30.0.16248370, supported until r32), Linux archive 738633529 bytes, official SHA1 5107f898313790e449e87eee2183d9a20602dee9; see https://developer.android.com/ndk/downloads and https://github.com/android/ndk/wiki. Official 16 KiB guide https://developer.android.com/guide/practices/page-sizes states r28+ aligns by default. Choose r30 as next isolated candidate, not a production upgrade yet. Pin independently verified archive SHA256 plus official checksum, confirm API 23 support from extracted metadata, build both ABIs and recheck all guards, then evaluate packaging and actual 4/16 KiB ARM64 device runtime and Room integration. Space constraint: approximately 2.2–2.4 GiB free after baseline build; plan controlled cleanup only of generated duplicate toolchain extractions or a separate zero-cost environment before r30 extraction. Production HOLD remains; cross-host SO reproducibility remains unresolved.


## NDK r30 LTS candidate — 2026-12-21 (both local cross-builds PASS)

Official Linux archive downloaded from https://dl.google.com/android/repository/android-ndk-r30-linux.zip, size 738633529 bytes and published SHA1 5107f898313790e449e87eee2183d9a20602dee9 checked before use. Locally calculated SHA256 753611f410d002cfcd3f3dc2ef49aad532089d3180b436c060a90bf0fcb64df2 pinned for subsequent exact-byte verification, not represented as a separately published digest. source.properties revision 30.0.16248370 and platforms.json range 21–37 verified. Actual compiler Android Clang 21.0.0, r574158c, LLVM commit 9f872551d3c681d06fd303b36f16ed5c274735eb. Build script commit 697f1a979ebbee6f18f0dbbafd3132240d92c8c0 adds optional explicit r30 selection with exact checksums/revision/API range (existing r25c default retained); unsupported version rejected before creating build directory. Controlled removal of only three generated duplicate r25c extractions in repro-a, repro-b and remap-b after confirming all recorded artifact hashes and retained original archive; other full toolchain copies, all outputs and logs preserved. Free space recovered from 2.3 GiB to 7.1 GiB before download/build.

Two fresh isolated local builds using explicit r30 and separate fresh source fetches both exited 0; OpenSSL signature and exact pinned SQLCipher Git revisions, all 30 reviewed defines, final linker map and ELF tests passed independently. Generated SQLite C/H compare byte-identical to prior r25c x86 baseline and each other. Clang issued warnings about redefinition of __ANDROID_API__ in OpenSSL build as also seen with prior NDK; observed compiler wrappers target Android API 23, no compilation errors; warnings not waived as production approval. Actual negative ABI mismatch checks refused both new outputs. 42 existing automated checks passed (20 source/comparator/native verifier, 22 mocked runtime checks).

| ABI | SHA256 libcrypto.a | SHA256 libsqlcipher.so | bytes SO |
| --- | --- | --- | ---: |
| x86_64 | fcb6276caa498d91f125d7936c6e50265a36598ba5700a10c6c174a4b7f876dc | a86ce2e1826c4a9f066043039ac5833de3a3a115523458334b8a41336849ec75 | 7155120 |
| arm64-v8a | d7bd28b756a8affe34ad814699d42f45a522e5b371d9a50482ad8752fc05d071 | dbe6749ef24f80cb5b9cabfa7b086b79f6d501b4a4b56169236f6fd8e29bd521 | 6752376 |

Both outputs have exactly three LOAD segments aligned 0x4000 with congruent offsets, and only libdl, liblog, libc, libm dynamic dependencies. Map hashes x86_64 1326337cf215fe27e7b59856297b6dd1d297217596e7bb4d2013c72f64f42e15 / arm64-v8a bd9d63b86fd8ce14ff64c95b0e8ed7afba43d11398e11d375ab730bbd3905807. SQLite C 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319 / H 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6.

Decision: advance r30 as diagnostic candidate. Not yet executed on either architecture, no r30 reproducibility claim, no production approval, no Room integration. Next parameterize diagnostic APK packaging for explicit ABI, preserve all exact binary/signature/ZIP alignment and no-permission gates, verify r30 x86 runtime and ARM64 actual runtime (4/16 KiB as available), then revisit supported toolchain reproducibility and Room. Remaining local disk 1.2 GiB; reclaim only duplicate generated NDK extractions after artifact verification if needed; no paid resources, no main or real data changes.


## r30 diagnostic APK packaging — 2026-12-21 (local both ABI PASS)

Commit 6a95aef09104b3f105bfe0de55f446a5ab3cb49b adds a direct binary input guard, c2b01cbd842cf849f2f167dac38897d56a44fd10 adds 9 synthetic tests, 35160d4ca87e09b5403fc42261ff7ff3e7fea334 extends packaging with optional ABI, x86 default unchanged. Remote exact text read back successfully. Selected file must be regular inside work directory, little-endian ELF64 ET_DYN with exact machine, unique matching SHA256 in native build transcript; actual APK embedded library digest must equal verified input. Existing AAR non-JNI member equality, APK signing, ZIP verification, exact library inventory and no permissions guards retained. Python inline ZIP checks run isolated from PYTHONOPTIMIZE. Wrong ABI actual input blocked before output directory creation. New 9 tests and existing 22 runtime mock tests passed (31 android-smoke tests); earlier 20 source/comparator/native verifier tests unchanged (51 total current checks when combined). Fresh independent package builds returned exit 0.
- x86_64 APK e067eec4f296d66c96ccddf9d3bbe4bb9764a5700cfd693cf49f72a8e2d33e70, embedded SO a86ce2e1826c4a9f066043039ac5833de3a3a115523458334b8a41336849ec75.
- arm64-v8a APK d64e71f117f4a473c8eb614df191af2627bc17dc0a2693d0d115919647137bab, embedded SO dbe6749ef24f80cb5b9cabfa7b086b79f6d501b4a4b56169236f6fd8e29bd521.
- Each APK signed using separate throwaway local probe key, validated package cz.banger.providerstudy and no permissions, one exact stored native library at 688128 (16 KiB aligned). No binaries or keys uploaded. No runtime execution yet.
- Reclaimed only another duplicate generated r25c extraction under rebuild-ci-native after verifying archive and all five recorded artifacts; retained other toolchain copies and evidence.

Commit 3b9a52f9253388c5638eb6aba22e7b6afca411b2 changes only branch-isolated existing manual sqlcipher-16kb job to explicit x86_64 r30 native build and packaging, adds nine native ELF tests to preflight, preserving all prior emulator/disk/runtime gates, timeout, approvals and original other jobs. Local YAML parse and bash syntax for every step passed; no new runner type or paid resources. Dispatch after verifying zero paid budget and included usage. ARM64 actual runtime, supported toolchain reproducibility and Room integration remain pending; production HOLD unchanged.


## Run 105 — 2026-12-21 (r30 x86_64 16 KiB runtime PASS)

Run 50880701607 / job 157051268208, checkout 0a58aca8a907985a29cf7f89ecad8e7b491c4dda. All diagnostic job steps completed successfully; 31 android-smoke and 9 native guard tests passed. Actual logs verify signed OpenSSL release, NDK r30 revision 30.0.16248370 and API 23 support, all 30 reviewed flags, real ELF/link audit, exact native input APK trace and signature/alignment. Verified isolated official image with 16384-byte pages and compatibility mode off; exact package installed, instrumentation completed and diagnostic package removed.
```
cipher_version=4.22.0 community
page_size=16384
provider=openssl
provider_version=OpenSSL 3.5.10 1 Dec 2026
result=PASS
INSTRUMENTATION_CODE: -1
```
Actual CI hashes: libcrypto.a fcb6276caa498d91f125d7936c6e50265a36598ba5700a10c6c174a4b7f876dc; sqlite3.c 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319; sqlite3.h 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6; libsqlcipher.so 36ea7e4810ad62efb905303e930b6f7616b66c11483c26616ad329ade397a67e; map f213ecbf0d746a3e5a4c4dff8ad8a66ae945867a387214a4eca62f0b0cc6128e; APK 2a92675f494edaa55dd5b380c5cc81d0755c26aba6f8f3186ef32050dceba78b.
Local r30 OpenSSL and SQLite inputs match CI exactly; SO differs (local a86ce2e...); cross-host repeatability remains unresolved. Actual runtime PASS applies only to CI artifact and x86_64. ARM64 runtime, Room integration, and production review remain open; no real user data.


## ARM64 physical-device manual diagnostic — 2026-12-21 (packaging PASS, runtime pending)

GitHub standard private ARM64 runner exists, but official runner-images issue https://github.com/actions/runner-images/issues/14062 documents absence of nested KVM on ARM64 hosted fleet; official Android 16 KiB guide https://developer.android.com/guide/practices/page-sizes confirms ARM64 image option yet accelerated ARM64 host availability is unresolved. No paid runner, external device-cloud account or security setting changes. Instead prepare optional user-started, offline physical-device diagnostic. No need for ADB, root or changes to phone configuration. Do not equate manual screenshots with independently attested CI runtime.

Commits 425201b7bd644ff19f5a22863b7a78a47497a38b, f681e8c0ccdccfa70fa47819cb83f28b3e216bcf, ddfabc8b52ae808701760410711d5ec4ad58559f, 18215740bb464e7eb7fe7d7bd9d093f160301eb0, 225016d5a96e2e226f8384aa71c0480f79135f8b introduce shared synthetic probe, optional manual-only arm64 activity and separate manifest/package. All five remote contents read back identical. Original instrumentation still requires real 16384 page value, result code -1 and same provider/data/wrong-key checks; runner remains emulator-only with its strict external preflight. Shared code additionally checks cleanup; new implementation has not yet been executed on Android and requires repeat CI. Manual mode validates reported ARM64 ABI and 64-bit process, accepts only observed 4096 or 16384 pages and explicitly reports compatibility mode not independently verified. Displays result locally, no network/permissions or personal identifiers, temporary generated database only, no production app access. Separate package cz.banger.providerstudy.manual, non-debuggable, backups disabled, exported launcher only, no instrumentation in manual manifest. Initial build failed because LC_ALL=C caused javac US-ASCII; explicit UTF-8 fixed it. Failed scratch-only output removed, log retained. Both fresh packaging runs completed exit 0.
- BANGER-FIT-ARM64-DIAGNOSTIC.apk SHA256 b6eefdec54bda477e927b4303a2869412b7fd57b20d89618df8211e0925000c2, 7447006 bytes. APK v2/v3 signature verified, correct launcher/manifest via aapt, ARM64 only, exact r30 SO dbe6749ef24f80cb5b9cabfa7b086b79f6d501b4a4b56169236f6fd8e29bd521, ZIP 16 KiB check PASS, no permissions. Private diagnostic deliverable saved for owner; no release or signing key uploaded.
- Default x86 instrumentation package (new wrapper) SHA256 42e32318cae451ad133893be363bd37866080df495305e42962c0540dc835d41, packaging PASS only, previous run 105 validated earlier source.
- 51 existing mock/source/native guard tests passed; not actual manual-device execution. Refuse manual x86 package before output creation. Controlled removal of duplicate generated r30 ARM64 toolchain extraction after verified original archive and five recorded artifact digests, retaining x86 toolchain and outputs/logs; recovered to 2.5 GiB available.

Next: if authorized by device owner, run manual diagnostic and capture only its displayed result, then independently revalidate the strict x86 instrumentation on new shared probe. If device reports 4096, only ARM64 4 KiB runtime is observed; 16 KiB and compatibility status remain separate gates. Do not require disabling security protections or changing phone page mode. Room integration, cross-host repeatability and production HOLD remain.


## Physical ARM64 device — 2026-12-21 (user-reported screenshot PASS, 4 KiB)

User confirmed installation of the delivered BANGER-FIT-ARM64-DIAGNOSTIC.apk and provided a screenshot of the manual diagnostic screen displaying:
```
Výsledek: PASS
abi: arm64-v8a
page_size: 4096
cipher_version: 4.22.0 community
provider: openssl
provider_version: OpenSSL 3.5.10 1 Dec 2026
```
Screen explicitly states that system compatibility mode was not verified. This is user-observed runtime evidence on a physical ARM64 device, not independent CI attestation; the screenshot does not independently establish installed APK digest, device model, OS version or compatibility properties. The delivered APK used the reviewed r30 ARM64 artifact and synthetic-only shared probe. PASS indicates the displayed diagnostic completed the encrypted header, correct-key reopen, wrong-key rejection, byte preservation, second correct-key recovery and cleanup checks. ARM64 4 KiB observed PASS; ARM64 16 KiB runtime remains OPEN. Earlier run 105 covers x86_64 16 KiB only, on pre-refactor probe; repeat strict CI for shared refactor before integration. No production approval, no private device details or screenshot copied to GitHub. No change to device settings required.


## Run 106 — shared-probe regression PASS (2026-12-21)

Run [50893761366](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50893761366), job 157096389195, exact checkout 7298e06a61cf62e70024dc60d7f25c2756691b2c. All executed steps passed. Log confirms 31 Android-smoke guard tests and 9 native-input tests; actual isolated x86_64 emulator reported 16384-byte pages with compatibility mode disabled. Instrumentation reported SQLCipher 4.22.0 community, provider openssl, OpenSSL 3.5.10 1 Dec 2026, result PASS and INSTRUMENTATION_CODE -1; diagnostic package removed. Native libcrypto, SQLite C/H, SO and link-map SHA-256 values match run 105 exactly (same CI host layout, not proof of cross-host reproducibility). New APK SHA256 24915d6e443a71568034f1aafe1b011f7eb57e68bc4bdf8d9b7a79772a7b0181. Physical ARM64 16 KiB remains unverified.

## Isolated Room bridge AAR staging — local PASS

Commits 7d2c7e0a9f270c91fe24802c9bb129803ca47b75 and d042efbe28bfe7d52ed03e0ac054f56b86bb122a add test-only stage_provider.py and its tests; exact remote contents read back successfully. Original vendor AAR exact pinned SHA256 checked; existing native link/ELF and build-digest guards reused. Preserve every non-JNI member byte-for-byte; remove all original native members; insert only explicitly selected, verified native outputs; reject duplicate members and existing destination. No vendor coordinate replacement, no generated binary committed.
- Seven new unit tests all passed (including deterministic packaging, wrong vendor, duplicate entry, alteration, unexpected ABI and existing directory).
- Actual local r30 x86-only AAR SHA256 da6f9e8d034de87131928d12c4d23534b5aebff02bc91b2ad160dccdd5618e78, embedded native a86ce2e1826c4a9f066043039ac5833de3a3a115523458334b8a41336849ec75.
- Actual local r30 dual-ABI AAR SHA256 2cb70a128cbe40be8caadbaef5085a53adb53ad5b7882025b74252f5f4dc0296, x86 as above, arm64-v8a dbe6749ef24f80cb5b9cabfa7b086b79f6d501b4a4b56169236f6fd8e29bd521.
- Actual wrong-ABI invocation rejected before output creation. Local AARs are packaging evidence only, not Android Room runtime results. Next: review vendor POM/module variant dependency graph and design explicit disposable test-only selection with strict verification, then actual integration tests. Production HOLD and all remaining release gates unchanged.


## Cross-host ARM64 binary comparison — 2026-12-22

Downloaded run 114 test APK artifact 17513914436 again, matched archive SHA256 928b4f61502c7d6b6bcc4e0ab7eefc5db1f7e66688b85bdfdf6281f3d1bfc04e, extracted APK SHA256 6f85d0160587d32bac038ee44a36b6478efa08200a91b4a34a798abdbbed711b and ARM64 SO SHA256 2253772c58dd5e8820abe549ac5f93497238c5df8b2298148a8358e75bbdb821. Compared against local NDK r30 ARM64 output SHA256 dbe6749ef24f80cb5b9cabfa7b086b79f6d501b4a4b56169236f6fd8e29bd521. Both 6,752,376 bytes; readelf section listings identical. Exhaustive byte comparison found exactly 19 differing bytes, all inside the validated 20-byte GNU build-ID descriptor at file offset 736. Local ID b24cdc0be846893e9d2b110c7728bdee3110d407, CI ID 4ada8b9e4443ba15c12b4d24b8d26d4bdddfd51b. Every byte outside this descriptor matched, including executable code, read-only data, dynamic metadata, headers and padding. No files rewritten or normalized for acceptance. This explains the location of the ARM64 stripped-output difference, not its causal origin or full build reproducibility; exact SHA256 still differs. x86 cross-host difference not yet localized.

Commits 7b97d5211436f94432161b41eeed6f8eabceb6c6 and 6fa158409fd298aede934f943b753711fd576129 add strict read-only ELF64 build-ID comparator and nine tests: all 9/9 PASS, including rejection of invalid notes and overlapping sections, code/padding differences. Actual comparison returned BUILD_ID_ONLY (nonzero exit, not exact reproducibility). Remote code readback verified. Next: inspect pre-strip link inputs/build-ID generation and path-dependent debug information; preserve build ID and avoid post-link patching as a substitute for reproducibility. Production HOLD, independent audit, ARM64 16 KiB runtime and other release blockers remain open.

## Compiler working directory reproducibility — 2026-12-22

Original ARM64 r30 unstripped and stripped libraries both retain build ID b24cdc0be846893e9d2b110c7728bdee3110d407: stripping did not introduce the difference. Actual compiler flags map only the native work directory; original DW_AT_comp_dir entries instead contain the outer checkout working directory. This is a concrete unmapped input. A synthetic ARM64 C fixture compiled and linked using pinned r30 Clang with -g and --build-id=sha1 in two directories produced distinct build IDs and exactly 20 differing bytes after llvm-strip --strip-unneeded. Mapping each build directory to the same logical prefix yielded exact SHA256 equality (42dced023d6c80413e16dd983536d965c28e848e4425919f0a663759e7b951ac).

Two new local ARM64 SQLCipher JNI builds in separate fresh directories copied the same previously verified vendor sources and static OpenSSL archive, used the existing pinned NDK r30 and provider flags, and ran ndk-build from inside the mapped work directory. Both completed successfully, reported DW_AT_comp_dir /banger-native-study, identical build ID c63ffc6cfdb0f96fb15976f40fe1ab92db8ddaa3 and identical stripped library SHA256 2583038821b5022122d24da05616247c1b57a7b31eab9d9af27335a994d9341b; cmp confirmed full byte equality. Against original local ARM64 library, exactly 20 bytes differ, solely at build-ID descriptor offsets 736–755. Original artifacts preserved; no post-link modification. Scope: two local fresh JNI builds using identical existing OpenSSL archive, not two complete independent source builds or cross-host validation.

Commit 7efdaf64d6e6a53d1fa6ce0e8213c6b9c315a208 changes the ndk-build invocation to run in a subshell with cd "$work" before compilation, retaining the existing mapping, defines, linker flags and output paths; bash -n passed. Next: independent full native build on CI and compare exact binary SHA256 with a fresh local full build; revalidate runtime on exact new artifacts. ARM64 16 KiB runtime and release HOLD remain unchanged. No paid resources used.

## Run 115 — ARM64 exact cross-host native output match — 2026-12-22

Manual workflow run 51006571994 (run 115), head 027fc14479fef568bff0d6fe03c18d809aff2950, openssl_room_integration job 157472180962 completed SUCCESS in room-arm64-build mode. Logs verified 90 static tests, 52 bridge tests, 30 provider defines, native build, strict resolved graph, packaging, provider identity and 16 KiB APK/ELF alignment PASS. OSV evidence reported no known findings in 338 packages on that run (not an independent native security audit). Emulator and persistence tests skipped by design: RUNTIME=NOT_RUN, DATABASE_TESTS=NOT_RUN, PRODUCTION=HOLD.

Downloaded artifact 17525336820; archive SHA256 122b65164c1b9c5bbd334cb611d31880e826cbcc1ad5ed665f7f3717c8693c91 matches GitHub digest. APK SHA256 6988ea74da76a8ea19e3158c27ab4ad26c5b10ad342c798177ff435439def744 and extracted libsqlcipher.so SHA256 dcb788253b659b0be70e97f6d5d6c7d0f211e31eb73b179860d0a5a971335e73 match attested provider-apk.json and logs. Evidence archive 17524483754 SHA256 26fbdd185796f73ba16fe27b1c6ef604df559b048bfaf1c4c4d95d7167d78d0c matches GitHub digest. CI output differs from original local pre-fix output only by all 20 bytes in build-ID descriptor at offset 736.

Fresh local JNI build used the exact script directory layout (vendor under android/sqlcipher/src/main/jni, pinned r30 toolchain inside mapped build root via hardlinked read-only-use toolchain files), cwd inside work, same flags and SOURCE_DATE_EPOCH. Verified actual copied libcrypto.a SHA256 d7bd28b756a8affe34ad814699d42f45a522e5b371d9a50482ad8752fc05d071, sqlite3.c 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319 and sqlite3.h 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6 all exactly match freshly built CI inputs. Local compilation/link completed, comp_dir mapped to /banger-native-study, size 6,752,376 bytes; SHA256 dcb788253b659b0be70e97f6d5d6c7d0f211e31eb73b179860d0a5a971335e73 and native build ID c7dafd5a9284fea8b06b321fcef0c4fe67ce9a82 exactly match CI. Independent byte comparison cmp exited 0; no binary modification. This is cross-host exact stripped ARM64 native output reproducibility using separately built previously retained local and fresh CI OpenSSL/SQLite inputs whose exact hashes match. A fresh complete local build from downloaded archives in this invocation was not run; exact APK reproducibility, x86 cross-host reproducibility and actual ARM64 16 KiB runtime not established. Next: repeat x86_64 room-integration runtime on corrected build and compare cross-host native bytes, retain release HOLD pending independent audit and remaining gates.

## Run 116 — corrected x86_64 runtime and cross-host SHA256 match — 2026-12-22

Manual workflow run 51008658848 (run 116), head 029c6e9e7d70645074b6f74f533d8e021c7fbe05, job 157479106521, room-integration mode SUCCESS. Logs confirm 90 static tests, 52 bridge tests, exact OpenSSL signature and 30 reviewed defines, strict Gradle graph verification, actual APK/ELF alignment and packaged provider identity. Downloaded evidence artifact 17527091353 SHA256 a652c2b408ce417758290655061b2bb848abcc53ad78f1454a1eb88f82a0fab9 matches GitHub digest. Parsed actual connected-test XML: 38 tests, 0 failures, 0 errors, 0 skipped, exit-code 0; actual emulator record PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true. Runtime identity cipher=4.22.0 community, sqlite=3.55.0, provider=openssl, OpenSSL 3.5.10. OSV snapshot 338 packages, no known findings; not an independent native audit.

CI provider-apk.json reports tested APK SHA256 e69d6c07b4d49c35b53c2e51564f56427d648f56c0a4ced59a1e4158b180c596 and packaged x86_64 SO SHA256 b5d24dca5e82f27e8cd03a47c9f5de60d4d0bef5bdd53f4626b3ab17a76a38a1, matching CI native-build log and manifest. Fresh local JNI build used exact reviewed layout and cwd mapping, pinned r30 toolchain inside mapped root (hardlinked for read-only use), retained local separately built OpenSSL/SQLite inputs with actual copied file hashes matching CI: libcrypto.a fcb6276caa498d91f125d7936c6e50265a36598ba5700a10c6c174a4b7f876dc, sqlite3.c 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319 and sqlite3.h 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6. Local library exact SHA256 matched CI (sha256sum -c OK); local build ID f7e236fb90f90cfe66b5b37d123bc499de2d3880. CI x86 APK itself was not uploaded; thus comparison is verified digest equality against retained CI records, not independent downloaded binary cmp. No fresh full local archive-to-library build in this invocation, no claim of APK reproducibility. Both target ABIs now have positive cross-host native output reproducibility evidence, with stronger independent byte comparison for ARM64 run 115. Real corrected x86_64 16 KiB Room runtime PASS; ARM64 16 KiB runtime remains NOT_RUN. Production HOLD remains pending device coverage, legal/redistribution review, independent native/security review and remaining recovery/release gates. Recommend consolidating those remaining gates rather than repeating successful CI runs. No production changes.
