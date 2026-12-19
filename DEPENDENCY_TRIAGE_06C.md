# Foundation 06C — resolved dependency triage (2026-12-18)

## Evidence
- Exact audited head: `8e89197ab124bfef88713396ebb0b55c518bae6b`. [CI run #8](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50386329398) failed at the OSV security gate, as intended.
- Build, Lint, Detekt, unit/policy tests (17/17), package IDs, emulator smoke passed before the audit. APKs from this run are **not security-cleared**; do not distribute or release them.
- [Audit ZIP](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50386329398/artifacts/17267072824) SHA-256 `912932ea5e634c8ae4b84ace261b262e22039536d056e559983a9807e0893362` verified independently after download. It contains two JSON reports; retention through 2026-12-25.
- 315 distinct resolved Maven package versions in 57 configurations; zero unresolved; 13 affected package versions, 49 unique advisory IDs, 50 package/advisory associations.
- Joining the OSV report to the resolved inventory by exact name and version shows every affected version appears only in `::buildscript:classpath`. None of the 88 versions in `:app:releaseRuntimeClasspath` matched these findings. This is a scope result, not a proof of absence of vulnerable code in an APK or a complete software supply-chain audit.

## Exact findings (all root buildscript only)
| Maven coordinate | Version | Advisory IDs |
|---|---|---|
| com.google.guava:guava | 33.3.1-jre | GHSA-xxph-c9ww-hj94 |
| io.netty:netty-codec | 4.1.110.Final | GHSA-3p8m-j85q-pgmj, GHSA-558v-64gr-wgg4, GHSA-mj4r-2hfc-f8p6 |
| io.netty:netty-codec-http | 4.1.110.Final | GHSA-38f8-5428-x5cv, GHSA-4mp9-239f-g9hg, GHSA-57rv-r2g8-2cj3, GHSA-6cqp-g7gg-8hr5, GHSA-6jqx-86gh-f27w, GHSA-84h7-rjj3-6jx4, GHSA-8c42-7qj2-3j46, GHSA-f6hv-jmp6-3vwv, GHSA-fghv-69vj-qj49, GHSA-gcjf-9mgh-3p7g, GHSA-hvcg-qmg6-jm4c, GHSA-jppx-w49h-x2qq, GHSA-m4cv-j2px-7723, GHSA-mvh2-crg5-v77c, GHSA-pwqr-wmgm-9rr8, GHSA-q4f6-jm68-57ww, GHSA-v8h7-rr48-vmmv, GHSA-xxqh-mfjm-7mv9 |
| io.netty:netty-codec-http2 | 4.1.110.Final | GHSA-563q-j3cm-6jxm, GHSA-5x3r-wrvg-rp6q, GHSA-93wv-jw9v-4972, GHSA-c2gf-v879-257j, GHSA-c69g-56f8-xwqj, GHSA-f6hv-jmp6-3vwv, GHSA-prj3-ccx8-p6x4, GHSA-w9fj-cfpg-grvv |
| io.netty:netty-common | 4.1.110.Final | GHSA-389x-839f-4rhx, GHSA-xq3w-v528-46rv |
| io.netty:netty-handler | 4.1.110.Final | GHSA-3qp7-7mw8-wx86, GHSA-4g8c-wm8x-jfhw, GHSA-c4c3-7fpv-j4q5, GHSA-c653-97m9-rcg9, GHSA-fccg-mwvh-qqg4, GHSA-x4gw-5cx5-pgmh |
| io.netty:netty-handler-proxy | 4.1.110.Final | GHSA-45q3-82m4-75jr |
| org.apache.commons:commons-compress | 1.21 | GHSA-4265-ccf5-phj5, GHSA-4g9r-vxhx-9pgx |
| org.bitbucket.b_c:jose4j | 0.9.5 | GHSA-3677-xxcr-wjqv |
| org.bouncycastle:bcpkix-jdk18on | 1.79 | GHSA-wg6q-6289-32hp |
| org.bouncycastle:bcprov-jdk18on | 1.79 | GHSA-574f-3g2m-x479, GHSA-9pwp-9qqc-pr26, GHSA-c3fc-8qff-9hwx, GHSA-p93r-85wp-75v3, GHSA-qp49-qgx5-5m26 |
| org.jdom:jdom2 | 2.0.6 | GHSA-2363-cqg2-863c |
| org.jetbrains.kotlin:kotlin-gradle-plugin | 2.2.21 | GHSA-r937-wjx7-w2jp |

## Remediation decision
- Kotlin plugin 2.2.21: JetBrains lists CVE-2026-53914 fixed in 2.4.20; stable patch 2.4.21 exists. Do not blindly bump the catalog: Kotlin compiler metadata / R8 compatibility, Gradle and AGP migration, Compose integration and Detekt need validation. AGP 8.13.2 includes R8 8.13.19 and supports Kotlin 2.3; official Kotlin 2.4 R8 requirement 9.1.29. AGP 9 introduces built-in Kotlin, so changes require a separate compatibility candidate.
- Guava: upstream advisory lists affected through 33.7.1-jre; investigate fixed JRE artifact and parent plugin before enforcing a version.
- Netty (6 modules), Bouncy Castle (2 modules), Commons Compress, jose4j and JDOM2: determine actual incoming plugin path(s) using the root `buildEnvironment` dependency tree, then evaluate official upstream fixes and compatible plugin versions. Keep families aligned; no blanket force or unchecked exclusions. Exact remediation versions for these findings are not yet established.
- Immediate containment: explicit Gradle build cache disabled (project property and CI flags), no remote cache configured in current settings; no persisted checkout credentials; CI uses manual budget gate and read-only contents permission. Cache disable is defense-in-depth, NOT a fix for the advisory.
- CI now runs the dependency gate before assembly and emulator and uploads APKs only after the gate and emulator succeed. It retains the root buildscript tree and OSV report even when findings stop the job. Do not weaken the gate or suppress findings; the build tooling itself must run to resolve the graph.
- Next: collect buildEnvironment from budget-approved CI, verify plugin origin and candidate compatible versions, isolated toolchain upgrade, rerun scan + entire build, emulator, APK manifest and remaining checks. Draft PR remains blocked. No external costs or product changes authorized.

## References
- https://www.jetbrains.com/privacy-security/issues-fixed/?product=Kotlin
- https://github.com/advisories/GHSA-r937-wjx7-w2jp
- https://kotlinlang.org/releases.html
- https://kotlinlang.org/docs/gradle-configure-project.html
- https://developer.android.com/build/kotlin-support
- https://developer.android.com/build/releases/agp-8-13-0-release-notes
- https://developer.android.com/build/releases/agp-9-0-0-release-notes
- https://github.com/google/guava/security/advisories/GHSA-xxph-c9ww-hj94
- https://docs.gradle.org/current/userguide/viewing_debugging_dependencies.html

## Toolchain compatibility follow-up (candidate only)
Kotlin 2.4.21 is an upstream stable patch; vendor support matrix includes AGP through 9.3.1 and Gradle through 9.7.0. AGP 9.3 requires Gradle >=9.5.0 and JDK17. Kotlin 2.5.0 is also stable; compatibility extends through AGP 9.4.1/Gradle 9.8.1. Neither path is selected or security-cleared: check Gradle security advisories, wrapper digests, actual AGP transitive graph and R8 requirement; Detekt stable 1.23.8 was tested against older toolchain and Detekt 2.0 matching versions are alpha. Prefer isolated candidate with built-in Kotlin on Android modules (app, designsystem, home), retain Kotlin JVM on domain, align Compose plugin, and do not silently disable static analysis. Prove compatible Detekt invocation or evaluate stable standalone analyzer before adopting new toolchain. Do not copy unverified versions to production catalog.
Sources: https://kotlinlang.org/docs/gradle-configure-project.html ; https://kotlinlang.org/releases.html ; https://developer.android.com/build/releases/agp-9-3-0-release-notes ; https://developer.android.com/build/migrate-to-built-in-kotlin ; https://detekt.dev/docs/introduction/compatibility/

## CI run #9 — observed 2026-12-19
Exact head `336f12d8d031c43853007df5b34b1ab1fb5a6f04` [run 50395743264](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50395743264): static checks and dependency inventory passed, OSV failed, build/manifest/emulator/APK upload correctly skipped. Audit ZIP artifact 17270458159 SHA-256 `a7103e6be44fcfc853760eeaffe7847df597c41c47a4648d4cee6c423e66ef91` independently verified. 314 resolved versions (one fewer than #8), 57 configurations, 0 unresolved, 13 affected versions; all root buildscript only. The 88 release runtime versions do not match these findings. No APK produced by #9. Root buildEnvironment evidence identifies these actual dependency origins (tree deduplicates repeated branches):

| Affected group | Actual dependency origin in run #9 |
|---|---|
| Guava | AGP 8.13.2 -> sdk-common -> analytics shared -> Android common |
| 6 Netty modules | AGP -> UTP result-listener Gradle proto -> grpc-netty 1.69.1 -> Netty 4.1.110.Final |
| Commons Compress | AGP -> Android SDK common / sdklib / repository |
| Bouncy Castle 2 modules | AGP -> sdk-common and builder/apkzlib |
| jose4j | AGP -> bundletool 1.18.1 |
| JDOM2 | AGP -> jetifier-processor 1.0.0-beta10 |
| Kotlin Gradle plugin | Kotlin Android/JVM plugin 2.2.21; Compose compiler plugin/BOM shares same selected version |

12 affected versions trace to AGP, one to Kotlin KGP. Do not patch application dependencies blindly. Upgrade the upstream toolchain, then use fresh inventory and OSV to identify residual findings. No claim AGP update fixes all transitive libraries.

## Newly identified Gradle distribution advisories
Gradle vendor's 2026-12-10 advisory GHSA-586q-8676-p43g lists 8.14.8 affected and 8.14.9 patched; precompiled script plugin use is the stated exposure (not observed in this project). Official release notes list a second high advisory and bundled dependency updates. Current candidate independently verified existing wrapper JAR digest matches 8.14.9 vendor checksum; update distribution pin/bootstrap to 8.14.9, same wrapper JAR. Runtime unverified. For a major-line experiment free 9.9.4 is the patched version, not 9.8.1. Android AGP 9.6.0 officially requires Gradle >=9.9.3 and defaults to KGP 2.5.0; Kotlin's own fully supported matrix currently stops at Gradle 9.8.1 / AGP 9.4.1. Therefore this combination must be an isolated compatibility experiment, not presumed validated. Detekt compatibility must be established without dropping static checks. No paid security backports.
Sources: https://github.com/gradle/gradle/security/advisories/GHSA-586q-8676-p43g ; https://docs.gradle.org/8.14.9/release-notes.html ; https://docs.gradle.org/9.9.4/release-notes.html ; https://gradle.org/release-checksums/ ; https://developer.android.com/build/releases/agp-9-6-0-release-notes ; https://kotlinlang.org/docs/gradle-configure-project.html
