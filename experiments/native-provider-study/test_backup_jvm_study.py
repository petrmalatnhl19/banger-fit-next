"""Cross-provider tests using public, non-secret fixture material only."""
import hashlib
from pathlib import Path
import subprocess
import unittest

from backup_envelope_study import FIXTURES, HEADER, seal, unseal

SOURCE = Path(__file__).with_name("BackupJvmStudy.java")
PUBLIC_FIXTURE = hashlib.sha256(b"PUBLIC 07D7 INTEROP FIXTURE").digest()


def jvm(*args):
    return subprocess.run(["java", str(SOURCE), *args], capture_output=True,
                          text=True, timeout=30, check=False)


class InteropTest(unittest.TestCase):
    def result(self, *args):
        process = jvm(*args)
        self.assertEqual(process.returncode, 0, process.stderr)
        return bytes.fromhex(process.stdout.strip())

    def test_python_to_jvm(self):
        for payload in FIXTURES:
            self.assertEqual(self.result("unseal", seal(payload, PUBLIC_FIXTURE).hex()), payload)

    def test_jvm_to_python(self):
        for index, payload in enumerate(FIXTURES):
            self.assertEqual(unseal(self.result("seal", str(index)), PUBLIC_FIXTURE), payload)

    def test_hkdf_rfc5869_case1_first_block(self):
        self.assertEqual(self.result("kat").hex(),
                         "3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf")

    def test_jvm_rejects_tamper_truncation_wrong_key(self):
        original = seal(FIXTURES[1], PUBLIC_FIXTURE)
        candidates = [original[:-1], original + b"\x00",
                      seal(FIXTURES[1], bytes(x ^ 1 for x in PUBLIC_FIXTURE))]
        for pos in (8, HEADER.size, len(original) - 1):
            altered = bytearray(original)
            altered[pos] ^= 1
            candidates.append(bytes(altered))
        for candidate in candidates:
            proc = jvm("unseal", candidate.hex())
            self.assertEqual((proc.returncode, proc.stdout, proc.stderr.strip()),
                             (2, "", "backup rejected"))


if __name__ == "__main__":
    unittest.main()
