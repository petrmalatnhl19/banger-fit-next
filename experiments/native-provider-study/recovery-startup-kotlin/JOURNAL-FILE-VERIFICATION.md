# E4 host regression evidence

Baseline: 9457902ea63b01223c3ef0ef4c45e18bc4cea79f. Local reconstructed 18 Kotlin sources and runner matched previously fetched Git blob hashes. Executed `bash run-host-tests.sh` in Linux with kotlinc-jvm 1.9.0 and OpenJDK 21.0.12.1. Exit 0.

```
PASS: 8820 classifier combinations and null
PASS: generation gate assertions
PASS: coordinator smoke and transition retry tests
PASS: key lifecycle policy assertions
PASS: transaction evidence policy assertions
PASS: journal transition policy
PASS: canonical journal codec
PASS: journal authentication and tamper rejection
PASS: journal file store
PASS: all 9 host test programs
```

This supersedes prior host regression claims for this source baseline. No CI run, Android runtime, independent anchor, crash injection or power-loss durability verified. File store assumes a trusted private directory and externally held exclusive lock. Absence is not authorization to create a fresh database. E5 must compare authenticated records against independent trusted evidence; a simulated anchor is not production rollback protection.
