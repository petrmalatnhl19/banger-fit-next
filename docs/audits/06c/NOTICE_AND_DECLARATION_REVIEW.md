# 06C remaining dependency and notice review — 2026-12-19

## Reconciliation of actual run #24 evidence
Independently reopened the verified inventory and archive reports from run
50490298081, exact input 7ee74e7. Joined the 88 unique release runtime
coordinates against release-license-inventory.tsv: 88/88 matched, no missing
or extra, all declare Apache-2.0 under three equivalent names. This is POM
declaration evidence (not complete binary provenance or legal clearance).
57 selected AAR/JAR files: 38 have outer license/notice paths, 19 have none.
Nine further notice entries in nested archives; 47 total entries, one
distinct text digest as previously recorded. Each actual #24 APK retains
five matching paths; this is not assurance of complete attribution.
One distinct additional payload is emoji2 1.4.0 -> libs/repackaged.jar,
not a normal classes.jar/lint.jar/inspector.jar. Neither the outer nor
nested archive has a recognized notice path. The exact AAR digest matches
the reviewed strict checksum. AndroidX upstream build source documents
bundling and relocation of FlatBuffers:
https://android.googlesource.com/platform/frameworks/support/+/e3192709befd3623a24b2bd8a6ab04b311087386/emoji2/emoji2/build.gradle
https://developer.android.com/jetpack/androidx/releases/emoji2
https://github.com/google/flatbuffers/blob/master/LICENSE
The exact 1.4.0 source commit could not be retrieved; the upstream source
above is corroboration, not proof of the exact bundled FlatBuffers version.
New collector inventories package/class names and nested digest from the
exact verified AAR on the next normal build; no execution or archive upload.
Do not declare licensing complete until exact bundled provenance and notices
are reviewed. Apache license instructions: https://apache.org/licenses/LICENSE-2.0.html
Release gate: prepare readable applicable third-party license/attribution
material for distribution and verify it against the actual artifact; no legal
clearance or release authorization from this technical audit.

## Direct declaration review (current foundation)
- app: two internal module references, activity-compose directly used by
  MainActivity, BOM is version alignment not a used class, material3 has no
  direct app import (candidate for a differential build, not a proven unused
  dependency); UI test used, runner is manifest test runner, AndroidX JUnit
  provides instrumentation support and remains until validated.
- design system: material3 used directly, UI supplies color/type references
  and BOM alignment; foundation dark theme API is transitive today.
- home: domain is directly used; material3 and UI used; BOM alignment kept.
  The foundation layout API is currently available transitively.
- domain: JUnit directly used in tests. No production external declaration.
This is source-level usage review, not compiler-backed Gradle dependency
analysis. Retain all declarations until a controlled differential build
verifies removals; no new dependencies or source edits in this checkpoint.
A separate R8 test (run #31) was dispatched and is not yet a final verdict.

## Run #32 exact nested payload — 2026-12-19
Verified artifact 17325419007 contains the collector output: 49 classes in androidx.emoji2.text.flatbuffer, no recognized nested notices. Outer AAR hash matched the exact previously reviewed artifact. The package identification is now verified on the selected binary, but the upstream version and complete attribution are not. No distribution clearance. See [RUN32_HANDOFF](RUN32_HANDOFF.md).
