# Domain coverage — 06C
Manual budget-gated mode `domain-coverage` measures actual JVM execution of
the existing `:core:domain:test` task via JaCoCo 0.8.15. The publisher asset
is immutable and pinned to the SHA-256 from the official release API:
https://api.github.com/repos/jacoco/jacoco/releases/tags/v0.8.15
The ZIP is verified before extracting only the agent and CLI to a temporary
directory. Gradle's existing strict dependency verification remains intact.
The agent is confined to the domain test JVM; no application packaging,
new runtime dependency, permission or personal-data processing is introduced.
Artifacts contain XML/HTML coverage and test results, not executables or APKs.
A missing execution session, incorrect package, missing successful tests or
zero executed lines/instructions fails the check. Branch coverage is N/A when
there are no executable branches. No arbitrary percentage threshold is set
until real evidence exists. Domain coverage is NOT Android UI coverage or
coverage of the total application. JaCoCo and its bundled dependencies are
a separate test tool outside the existing Maven runtime inventory; the
publisher digest is an integrity check, not a vulnerability assessment.
## Hosted result — run #27 (2026-12-19)
Exact input: cd545add34e734dfec8b88f12e85c117d31cec4d.
[Run 50504378717](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50504378717)
completed successfully; only domain_coverage executed. Wrapper, strict metadata
and JaCoCo ZIP checksums passed, Gradle BUILD SUCCESSFUL, two JVM tests passed.
Actual JaCoCo log: LINE 3/3 (100%), INSTRUCTION 32/32 (100%), BRANCH 0/0 (N/A).
Artifact 17316147170 exists, digest published by GitHub; its archive was not
independently downloaded in this checkpoint. The denominator is small, so this
is not a whole-application quality score. No Android APK or UI coverage run.
