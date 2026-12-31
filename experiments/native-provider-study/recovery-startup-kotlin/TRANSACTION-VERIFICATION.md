# 07D10D5 host regression evidence

Source commit: 9fe5694e0ff8215a60a865df6b174789f7fbcd88.
Ten reconstructed Kotlin sources matched previously fetched Git blob hashes. Compiled together using kotlinc *.kt -include-runtime -d all.jar. Each of five JVM entry points ran with timeout 10 and exited successfully.

Observed output:
- PASS: 8820 classifier combinations and null
- PASS: generation gate assertions
- PASS: coordinator smoke and transition retry tests
- PASS: key lifecycle policy assertions
- PASS: transaction evidence policy assertions

Host prototype gate passed. No production authorization. The transaction evidence adapter remains synthetic; identity matching does not authenticate evidence. No Android Keystore, durable journal, Room integration or cross-process runtime verified. Next: persistent journal design, authenticated canonical record, independent anchor, fail-closed restart handling. Keep both keys; no deletion implementation.
