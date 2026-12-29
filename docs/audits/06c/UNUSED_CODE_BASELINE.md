# R8 reachability baseline — 06C
Run #30 passed ktlint after 35 findings were addressed; all 12 tracked Kotlin
files scanned, no violations, JVM 2.0.0 asset hash verified.
https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50516954991
The new manual budget-gated unused-code mode applies an opt-in Gradle init
script to a fresh, unsigned isolated release build. It does not change standard
build variants, production signing, Gradle catalog or verification metadata.
R8's usage.txt describes classes and members removed during minification:
https://developer.android.com/studio/debug/apk-analyzer
Generated and optimized code can also appear: results are review candidates, not
proof that a source declaration or Gradle dependency is safe to remove. A full
dependency-declaration usage analyzer and Android UI coverage remain distinct.
No APK is retained; source remains unchanged. Hosted execution recorded below.

## Actual R8 evidence — run #31

[Hosted run 50526367531](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50526367531), input 88ed66f: :app:minifyReleaseWithR8 completed successfully (3m59s); overall workflow failed in the Python summarizer because actual R8 output repeats class headers. Raw artifact 17325726048 was retained and ZIP integrity and SHA-256 independently verified. Offline reprocessing of the original 2,428,318-byte usage.txt succeeds with corrected aggregation: 12,359 header occurrences, 10,928 unique classes, 1,431 repeat occurrences, 13 unique project-namespace classes (7 full-class reports, 6 member-only). Generated resource classes, compiler-generated Compose code and optimized constants appear; MainActivity has member-only evidence. No source or dependency deletion justified. Corrected parser unions members and retains full-class observations across repeated headers; malformed or empty evidence still fails. Regression fixture reproduces repeats; 76/76 local policy tests and architecture check pass. Original hosted workflow remains failed; corrected offline result is not a new hosted run. No APK published.
