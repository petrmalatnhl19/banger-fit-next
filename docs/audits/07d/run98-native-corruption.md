# Run 98 — native writable corruption callback (2026-12-21)

- Workflow https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50786768489 ; job 156726699952; tested revision 87b6020e2c2bf5f35a1a00576efa21fffd89c46b.
- 90 static tests, strict dependency preflight of 18 configurations, successful compilation, 37 positive Android tests (8 integrated backend tests).
- New test modified only a disposable synthetic encrypted database after successful read-only preflight. The malformed schema subsequently triggered the native SQLiteDatabaseCorruptException; the adapter's explicitly preserving callback caused recovery-required propagation. The test required this exception cause, verifying that the native callback ran rather than preflight alone. Damaged primary, wrapped key and marker remained byte-for-byte unchanged and alias retained.
- Artifact ID 17432021979, workflow-reported ZIP SHA256 99c077090899a22618111e345bd3db29d3639b1c06164f02a9ae70af37ec2312. Evidence from job logs; archive not independently downloaded.
- Limits: confirms corruption detected at writable open, not arbitrary failure during ongoing write, external file replacement, real-device or power-loss durability. Still pending non-corruption error handling and 16 KiB revalidation of this new adapter, recovery policy and shipping integration. Native provenance HOLD remains unchanged.
