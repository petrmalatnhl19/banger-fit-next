# Kotlin source style baseline — 06C
Run the isolated, budget-gated `source-style` mode. It checks every tracked
.kt and .kts file with the official ktlint 2.0.0 standalone JVM
release, verifying its immutable publisher SHA-256 before execution.
Source: https://api.github.com/repos/ktlint/ktlint/releases/tags/2.0.0
CLI reference: https://ktlint.github.io/ktlint/latest/install/cli/
No formatting edits or Gradle dependencies are introduced. Start with standard
rules; review findings before choosing an explicit project style configuration.
A style finding fails the job; preserve the report and distinguish from
tool failure. The binary is a test-only tool, outside Maven app inventory;
digest verification is not a vulnerability assessment. Run #28 on 0ac2965 verified the native Linux asset hash and version, enumerated 12 tracked Kotlin files, then failed before linting with ExceptionInInitializerError (caused by NullPointerException). No style results. Switch only to the same official release’s executable JAR, pinned independently, on the existing JDK 17. Rerun pending; no rules disabled.

## Run #29 — JVM baseline
[Run 50505207643](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50505207643), exact input 1205ef7: SHA-256 verified, ktlint 2.0.0 started successfully, 12 tracked Kotlin files inspected, 35 violations (33 auto-correctable, two function-naming on @Composable UI functions). The artifact 17316408881 was retained; results verified from native job logs. Formatting-only candidate addresses line breaks, trailing commas, semicolons and blank lines. Scoped .editorconfig preserves the Compose naming convention using the documented ktlint annotation setting; no blanket rule disabled. See https://ktlint.github.io/ktlint/latest/rules/standard/#function-naming. Rerun and full build pending.

## Run #30 — PASS
Exact input 8a5c89b; native hosted job confirmed ktlint JAR digest, version 2.0.0, 12 tracked files and zero violations, successful report upload. No full Android build in this mode. https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50516954991
