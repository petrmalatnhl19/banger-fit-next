import hashlib
import io
from pathlib import Path
import struct
import tempfile
import unittest
import zipfile

from shaded_archive_check import inspect, defined_classes


class ShadedArchiveTest(unittest.TestCase):
    def test_exact_package_and_digest(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / 'fixture.aar'
            inner = io.BytesIO()
            with zipfile.ZipFile(inner, 'w') as archive:
                archive.writestr('androidx/emoji2/text/flatbuffer/Example.class', b'FLATBUFFERS_1_2_3')
                archive.writestr('META-INF/LICENSE.txt', 'synthetic')
            with zipfile.ZipFile(path, 'w') as outer:
                outer.writestr('libs/repackaged.jar', inner.getvalue())
            digest = hashlib.sha256(path.read_bytes()).hexdigest()
            result = inspect(path, digest)
            self.assertEqual(result['flatbuffers_markers'], ['FLATBUFFERS_1_2_3'])
            self.assertEqual(result['class_count'], 1)
            self.assertEqual(result['packages'], {'androidx.emoji2.text.flatbuffer': 1})
            self.assertEqual(result['notice_paths'], ['META-INF/LICENSE.txt'])
            with self.assertRaises(ValueError):
                inspect(path, '0' * 64)

    def test_definitions_exclude_references(self):
        raw = bytearray(160)
        raw[:8] = b'dex\n039\0'
        struct.pack_into('<4I', raw, 56, 2, 112, 2, 120)
        struct.pack_into('<2I', raw, 96, 1, 128)
        struct.pack_into('<4I', raw, 112, 160, 165, 0, 1)
        raw.extend(b'\x03LA;\0\x03LB;\0')
        self.assertEqual(list(defined_classes(raw)), [b'LA;'])
        struct.pack_into('<I', raw, 128, 2)
        with self.assertRaises(ValueError):
            list(defined_classes(raw))

    def test_truncated_dex(self):
        with self.assertRaises(ValueError):
            list(defined_classes(b'dex\n039\0'))
