# Public history credential review — run 197

2026-12-29. Isolated recovery study, PR #5. Production HOLD.

- [Native scan run 197](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52618421329), job 162826396018, tested head fe1fd63; raw conclusion FAILURE. Six existing policy tests passed.
- Sanitized artifact 18186127319 downloaded; the archived byte digest matched the GitHub-published SHA-256. Scope: 861 reachable commits, 1,322 unique blobs, 15,843,526 bytes, 12 recorded refs (including checkout). No complete coverage of deleted/unreachable history, external Actions logs/artifacts, secret storage, encrypted archives or image OCR.
- Each of both raw native reports exited 42 with 11 detections: ten exact previously reviewed sourcegraph-access-token locations plus one generic-api-key location. The latter is the same historical line in both scans, not two credentials.

## Independent disposition of the additional location

The location is line 13 of [the exact historical verification source](https://github.com/petrmalatnhl19/banger-fit-next/blob/84287138312dd3fdc23f7524856aece991b52f67/experiments/native-provider-study/verify_openssl_source.py). The connector returned the same Git blob identity as the blob scan; the complete fetched bytes also reproduced that Git blob hash locally. The constant is a SHA-256 of a public OpenSSL release-signing key bundle, used only to compare bytes before importing the public keys for signature verification, not to authenticate to a service.

Over TLS, downloaded the exact official bundle from https://openssl-library.org/source/pubkeys.asc, independently computed its SHA-256, compared it to the historical line and the existing download pin, and confirmed the published primary OpenSSL certificate fingerprint from https://www.openssl-library.org/source/ occurs in the downloaded public key bundle via GnuPG. All comparisons matched. No private key, credential or matched literal is published in this review record.

## Narrow candidate reconciliation

Extend the existing exact reviewed-location inventory by one entry only. Require the precise rule, full historical path, introducing commit or blob-scan path, exact immutable blob, single line number, expected public-checksum assignment format and independently derived SHA-256 of that exact source line. The previous ten object reviews remain unchanged. No scanner configuration, ignore list, input scope, exit code or raw findings are changed; both reports must contain exactly the expected reviewed set or both must be genuinely clean. Unknown, changed, extra, duplicate or incomplete reports remain blocked. The generic matcher's raw classification is not changed; the separately recorded exact review disposition is authoritative only for that location.

Local seven-method policy suite PASS, including amended exact-set and mismatch tests. Replaying only the prior sanitized artifact with the verified historical source and immutable identities gives pass_reviewed_false_positives; this is not a new native scan or current-head clearance. The downloaded source archive was checked against the three original Git blob identities for the edited files before static validation. Foundation static checks PASS (0 errors); all 107 policy tests PASS. New native scan required on committed candidate. Public log/artifact review, physical ARM64 16 KiB, license and independent review remain open; no production change.
