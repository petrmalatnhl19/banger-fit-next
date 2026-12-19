# Kotlin source style baseline — 06C
Run the isolated, budget-gated `source-style` mode. It checks every tracked
.kt and .kts file with the official ktlint 2.0.0 Linux x86-64 standalone
release, verifying its immutable publisher SHA-256 before execution.
Source: https://api.github.com/repos/ktlint/ktlint/releases/tags/2.0.0
CLI reference: https://ktlint.github.io/ktlint/latest/install/cli/
No formatting edits or Gradle dependencies are introduced. Start with standard
rules; review findings before choosing an explicit project style configuration.
A style finding fails the job; preserve the report and distinguish from
tool failure. The binary is a test-only tool, outside Maven app inventory;
digest verification is not a vulnerability assessment. Hosted baseline pending.
