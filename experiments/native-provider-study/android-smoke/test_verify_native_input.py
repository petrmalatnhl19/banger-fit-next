import hashlib
from pathlib import Path
import struct
import tempfile
import unittest
from verify_native_input import verify_native_input


class NativeInputTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.work = Path(self.temp.name).resolve()

    def fixture(self, abi, machine, ty=3):
        so = self.work / 'out' / 'libs' / abi / 'libsqlcipher.so'
        so.parent.mkdir(parents=True, exist_ok=True)
        data = bytearray(64)
        data[:7] = b'\x7fELF\x02\x01\x01'
        struct.pack_into('<HH', data, 16, ty, machine)
        so.write_bytes(data)
        digest = hashlib.sha256(data).hexdigest()
        (self.work / 'native-sha256.txt').write_text(f'{digest}  {so}\n')
        return so, digest

    def test_x86(self):
        _, digest = self.fixture('x86_64', 62)
        self.assertEqual(verify_native_input(self.work, 'x86_64'), digest)

    def test_arm(self):
        _, digest = self.fixture('arm64-v8a', 183)
        self.assertEqual(verify_native_input(self.work, 'arm64-v8a'), digest)

    def test_wrong_machine(self):
        self.fixture('arm64-v8a', 62)
        with self.assertRaisesRegex(ValueError, 'selected ABI'):
            verify_native_input(self.work, 'arm64-v8a')

    def test_wrong_type(self):
        self.fixture('x86_64', 62, ty=2)
        with self.assertRaisesRegex(ValueError, 'shared object'):
            verify_native_input(self.work, 'x86_64')

    def test_modified_bytes(self):
        so, _ = self.fixture('x86_64', 62)
        so.write_bytes(so.read_bytes() + b'modified')
        with self.assertRaisesRegex(ValueError, 'digest mismatch'):
            verify_native_input(self.work, 'x86_64')

    def test_duplicate_digest(self):
        self.fixture('x86_64', 62)
        manifest = self.work / 'native-sha256.txt'
        manifest.write_text(manifest.read_text() * 2)
        with self.assertRaisesRegex(ValueError, 'exactly one'):
            verify_native_input(self.work, 'x86_64')

    def test_no_digest(self):
        self.fixture('x86_64', 62)
        (self.work / 'native-sha256.txt').write_text('')
        with self.assertRaisesRegex(ValueError, 'exactly one'):
            verify_native_input(self.work, 'x86_64')

    def test_symlink(self):
        so, _ = self.fixture('x86_64', 62)
        real = so.with_suffix('.real')
        so.rename(real)
        so.symlink_to(real)
        with self.assertRaisesRegex(ValueError, 'regular native artifact'):
            verify_native_input(self.work, 'x86_64')

    def test_unknown_abi(self):
        with self.assertRaisesRegex(ValueError, 'Unsupported'):
            verify_native_input(self.work, 'armeabi-v7a')


if __name__ == '__main__':
    unittest.main()
