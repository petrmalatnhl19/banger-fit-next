# Run 95 — native 16 KiB runtime (2026-12-21)

Disposition: PASS for isolated synthetic candidate; production remains HOLD.

- Workflow: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50770889337 ; job 156673027330; tested revision b13d16cf697839a7af0e299547b873174f226ba9.
- Static architecture checks: zero errors; 90 Python tests passed; strict reviewed dependency preflight passed across 18 configurations.
- Actual candidate test APK passed SDK ZIP alignment and 64-bit ELF LOAD alignment. SQLCipher arm64-v8a (3 LOAD segments) SHA-256 1d79ced3c3feeafb7d4b296d8e235fcdc481a1699f100fe297d2108dafdce64c; x86_64 (3 LOAD segments) SHA-256 3c9fc231584f0992837602779826a069d55c688f8437d1b3808b38f7eeac2802.
- Official API 35 x86_64 Google APIs 16 KiB image revision 5, system-images;android-35;google_apis_ps16k;x86_64. Runtime log: PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- All 34 positive instrumented tests passed (5 baseline persistence, 29 candidate tests including 4 cross-process cases); no reported failures. Runtime identified SQLCipher 4.22.0 community, SQLite 3.55.0, libtomcrypt 1.18.2.
- Artifact 17425590944: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50770889337/artifacts/17425590944 ; reported ZIP SHA-256 44023955137065357e62c3744bbaaaf95d59265996499b258abd07ddb94a898d; retention 7 days. Evidence based on actual job logs; artifact contents not separately downloaded.

Limits: runtime x86_64 only; arm64 ELF alignment verified but arm64 runtime and shipping APK not tested. No evidence of arbitrary mid-write/power-loss durability. Writable Room corruption preservation, distribution notices, native provenance HOLD, and shipping wiring remain open. No production dependencies or user data involved.
