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
Hosted execution and report review are pending.
