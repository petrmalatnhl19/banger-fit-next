# BANGER FIT — NEW GENERATION

Foundation 0.0.1 (pre-alpha, NOT a distributable product). Android-first, offline/local-first personal wellness app. Original banger-fit-vera is explicitly out of scope. Repository target: private `petrmalatnhl19/banger-fit-next`. Current archive is local only.

## Start here
Read PROJECT_STATE.md and AGENTS.md first. Approved source documents are copied byte-for-byte; their internal old draft labels are historical snapshots, with actual approvals recorded in PROJECT_STATE. Do not copy the HTML prototype into production; it is a design reference in docs/visual.

## Toolchain candidate
JDK 17, Android SDK 36 (min 28), Gradle 8.13, AGP 8.13.2, Kotlin/Compose compiler 2.2.21, pinned Compose BOM. Versions are candidates pending actual resolution/build and security review. No Gradle wrapper JAR included: generate it from verified distribution and commit reviewed wrapper before normal CI. `tools/bootstrap-gradle.sh` verifies SHA-256 against official Gradle release checksum before running. Requires Bash, curl, unzip, sha256sum, network and JDK17/SDK36.

Local static checks (Python 3):
```
python3 tools/quality/check.py
python3 -m unittest discover -s tools/quality -v
```
Android verification (only where SDK/JDK exist):
```
bash tools/bootstrap-gradle.sh :app:assembleDebug :app:assembleQa :app:lintDebug :core:domain:test :app:detekt :core:domain:detekt :core:designsystem:detekt :feature:home:detekt
```
Then install DEV on a test phone only after checking application IDs against original app and run instrumented smoke test `:app:connectedDebugAndroidTest`. No real data. No production signing or deployment.

## CI and cost
Workflow is manual-only and gated by `BANGER_CI_APPROVED=true`; unset by default. A skipped workflow is not verification. Check account included quota and verified spending stop before enabling. Never turn on paid tools. See DEPLOYMENT.md. Do not install an unverified APK.
