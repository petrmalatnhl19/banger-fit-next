"""Synthetic negative and positive checks for architecture and link gates."""
from pathlib import Path
import tempfile
import unittest
from verify_native_study import verify


class NativeEvidenceTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.work = Path(self.temp.name)
        flags = ['-DSQLCIPHER_CRYPTO_OPENSSL'] + [f'-DFLAG{i}' for i in range(29)]
        self.write('provider-flags.txt', ' '.join(flags))
        self.write('sqlcipher.log', 'SQLCipher LOCAL_CFLAGS:' + ' '.join(flags) + ' -DNDEBUG\nclang++ -shared libsqlcipher.so libcrypto.a --exclude-libs,ALL max-page-size=16384 common-page-size=16384 -Map,out\n')
        self.write('sqlcipher-link.map', 'sqlcipher_openssl_setup sqlcipher_openssl_get_provider_name libcrypto.a(member.o)')
        self.write('strings.txt', 'OpenSSL 3.5.10 1 Dec 2026\nopenssl\n')
        self.elf('Advanced Micro Devices X86-64')

    def write(self, name, content):
        (self.work / name).write_text(content)

    def elf(self, machine, alignment='0x4000', offset='0x000000', need='libc.so'):
        self.write('elf.txt', f'  Class: ELF64\n  Machine: {machine}\n  LOAD {offset} 0x000000 0x000000 0x0200 0x0200 R E {alignment}\n Shared library: [{need}]\n')

    def test_default_x86(self):
        verify(self.work)

    def test_arm64(self):
        self.elf('AArch64')
        verify(self.work, 'arm64-v8a')

    def test_x86_cannot_pass_as_arm64(self):
        with self.assertRaisesRegex(ValueError, 'architecture'):
            verify(self.work, 'arm64-v8a')

    def test_arm64_cannot_pass_as_x86(self):
        self.elf('AArch64')
        with self.assertRaisesRegex(ValueError, 'architecture'):
            verify(self.work)

    def test_unknown_abi(self):
        with self.assertRaisesRegex(ValueError, 'Unsupported'):
            verify(self.work, 'armeabi-v7a')

    def test_arm64_4k_alignment_rejected(self):
        self.elf('AArch64', alignment='0x1000')
        with self.assertRaisesRegex(ValueError, 'alignment'):
            verify(self.work, 'arm64-v8a')

    def test_arm64_offset_rejected(self):
        self.elf('AArch64', offset='0x001000')
        with self.assertRaisesRegex(ValueError, 'alignment'):
            verify(self.work, 'arm64-v8a')

    def test_arm64_unexpected_dependency_rejected(self):
        self.elf('AArch64', need='libcrypto.so')
        with self.assertRaisesRegex(ValueError, 'dependency'):
            verify(self.work, 'arm64-v8a')

    def test_machine_label_must_match_exactly(self):
        self.elf('X86-64 AArch64')
        with self.assertRaisesRegex(ValueError, 'architecture'):
            verify(self.work, 'arm64-v8a')


if __name__ == '__main__':
    unittest.main()
