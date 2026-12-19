# Run #24 — exact hosted build and archive evidence, 2026-12-19

Run: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50490298081
Exact input: 7ee74e70ac78320da4372bb6d140393c881a89d5
Required verify job PASS; all required steps successful, failure-only upload and other modes skipped. Raw logs confirm 61 Python policy tests, static 0 errors, four Gradle BUILD SUCCESSFUL results; emulator XML one test, zero failures/errors/skips. DEV, QA, unsigned release builds, manifest gates, Lint, Detekt and domain tests passed. 297 preflight coordinates across 42 scopes, no unresolved or known OSV findings. Fresh-cache union 324, zero known findings; all 273 cache binaries independently matched full coordinate/artifact/hash to 767 active metadata entries. All four ZIP digests checked independently.

## APK measurements (not published)
| Variant | Bytes | SHA-256 |
|---|---:|---|
| DEV | 26502784 | 4b60862ea9728f93605404e6b6dc62dbaa002253d0e102651f28a7c8618c45d7 |
| QA | 26502780 | 262ed5a1c3cb15808d237d2be8d005ea05fe398589b51c6ab94a2ed46dd27cb8 |
| Release unsigned | 20858453 | 69c5ea17b9ecb67962357c4e09f6e00032eb58f177ab0a2d7600fd5909eca9fb |

Source baseline reproduced: four production Kotlin files, 103 physical lines; two test files, 29 lines; zero six-significant-line cross-file exact candidates.

## Runtime archive review
88 declared runtime coordinates; 57 actual hash-matched runtime archives. 38 had matching notice paths (47 total, one unique SHA-256); 19 had none. No archive entry was reported as uninspected under the collector's one nested-level and size bounds. Each of three APKs retained five notice paths, each matching the same unique observed runtime digest. This establishes hash equality only; does not establish all notice obligations met, semantic shaded-component identification, or absence of other licenses.

31 coordinates without directly cached binary: 25 have published Android/JVM named variant present at identical group/version and non-POM packaging; 6 are POM declarations (two also have matching named JVM variant). Naming/packaging is evidence consistent with variant or metadata resolution, not a component selection proof. No unidentified group/version gaps after this classification.
| Coordinate | Published packaging | Related cached variant (name match only) |
|---|---|---|
| androidx.annotation:annotation:1.9.1 | jar | androidx.annotation:annotation-jvm:1.9.1 |
| androidx.collection:collection:1.5.0 | jar | androidx.collection:collection-jvm:1.5.0 |
| androidx.compose.animation:animation:1.9.3 | aar | androidx.compose.animation:animation-android:1.9.3 |
| androidx.compose.animation:animation-core:1.9.3 | aar | androidx.compose.animation:animation-core-android:1.9.3 |
| androidx.compose.foundation:foundation:1.9.3 | aar | androidx.compose.foundation:foundation-android:1.9.3 |
| androidx.compose.foundation:foundation-layout:1.9.3 | aar | androidx.compose.foundation:foundation-layout-android:1.9.3 |
| androidx.compose.material3:material3:1.4.0 | aar | androidx.compose.material3:material3-android:1.4.0 |
| androidx.compose.material:material-ripple:1.9.3 | aar | androidx.compose.material:material-ripple-android:1.9.3 |
| androidx.compose.runtime:runtime:1.9.3 | aar | androidx.compose.runtime:runtime-android:1.9.3 |
| androidx.compose.runtime:runtime-annotation:1.9.3 | jar | androidx.compose.runtime:runtime-annotation-android:1.9.3 |
| androidx.compose.runtime:runtime-saveable:1.9.3 | aar | androidx.compose.runtime:runtime-saveable-android:1.9.3 |
| androidx.compose.ui:ui:1.9.3 | aar | androidx.compose.ui:ui-android:1.9.3 |
| androidx.compose.ui:ui-geometry:1.9.3 | aar | androidx.compose.ui:ui-geometry-android:1.9.3 |
| androidx.compose.ui:ui-graphics:1.9.3 | aar | androidx.compose.ui:ui-graphics-android:1.9.3 |
| androidx.compose.ui:ui-text:1.9.3 | aar | androidx.compose.ui:ui-text-android:1.9.3 |
| androidx.compose.ui:ui-unit:1.9.3 | aar | androidx.compose.ui:ui-unit-android:1.9.3 |
| androidx.compose.ui:ui-util:1.9.3 | aar | androidx.compose.ui:ui-util-android:1.9.3 |
| androidx.compose:compose-bom:2025.10.00 | pom | metadata only candidate |
| androidx.lifecycle:lifecycle-common:2.9.4 | jar | androidx.lifecycle:lifecycle-common-jvm:2.9.4 |
| androidx.lifecycle:lifecycle-runtime:2.9.4 | aar | androidx.lifecycle:lifecycle-runtime-android:2.9.4 |
| androidx.lifecycle:lifecycle-runtime-compose:2.9.4 | aar | androidx.lifecycle:lifecycle-runtime-compose-android:2.9.4 |
| androidx.lifecycle:lifecycle-runtime-ktx:2.9.4 | aar | androidx.lifecycle:lifecycle-runtime-ktx-android:2.9.4 |
| androidx.lifecycle:lifecycle-viewmodel:2.9.4 | aar | androidx.lifecycle:lifecycle-viewmodel-android:2.9.4 |
| androidx.lifecycle:lifecycle-viewmodel-savedstate:2.9.4 | aar | androidx.lifecycle:lifecycle-viewmodel-savedstate-android:2.9.4 |
| androidx.savedstate:savedstate:1.3.3 | aar | androidx.savedstate:savedstate-android:1.3.3 |
| androidx.savedstate:savedstate-compose:1.3.3 | aar | androidx.savedstate:savedstate-compose-android:1.3.3 |
| org.jetbrains.kotlin:kotlin-stdlib-common:2.5.0 | pom | metadata only candidate |
| org.jetbrains.kotlinx:kotlinx-coroutines-bom:1.8.1 | pom | metadata only candidate |
| org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1 | pom | org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.8.1 |
| org.jetbrains.kotlinx:kotlinx-serialization-bom:1.7.3 | pom | metadata only candidate |
| org.jetbrains.kotlinx:kotlinx-serialization-core:1.7.3 | pom | org.jetbrains.kotlinx:kotlinx-serialization-core-jvm:1.7.3 |

## Evidence artifacts
- foundation-normal-cache-audit: 17311141547, sha256:626f895ef6fa2362de8b384665b57a9a400564f66c959fb40818f6d41ce32bb5
- foundation-ui-test-evidence: 17310708586, sha256:3e61a90a416d31c9ce4c2b43018cbaa442c552ce609463c539927488e709fcc4
- foundation-dependency-audit: 17310642837, sha256:f7c6936e404fd79dbe7645abec8c0d013917441776ad50a6b3ae670e39515681
- foundation-apk-manifests: 17310534538, sha256:4ed82e4df3878dc2d3ecbc87812957946316dbcf291e02a9470eb2740db9d1bb

## Remaining gates
Native history run #23 manually reconciled false positives; automated result remains failed. Advanced formatter, compiler-backed unused code/dependency checks, code coverage, notice completeness/shaded review, latest physical device evidence and stacked review remain. Do not equate archive evidence with legal clearance. No new APK upload, merge, or release in this checkpoint.
