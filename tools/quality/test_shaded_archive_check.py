import hashlib
import io
from pathlib import Path
import tempfile
import unittest
import zipfile

from shaded_archive_check import inspect


class ShadedArchiveTest(unittest.TestCase):
    def test_exact_package_and_digest(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / 'fixture.aar'
            inner = io.BytesIO()
            with zipfile.ZipFile(inner, 'w') as archive:
                archive.writestr('androidx/emoji2/text/flatbuffer/Example.class', b'fixture')
                archive.writestr('META-INF/LICENSE.txt', 'synthetic')
            with zipfile.ZipFile(path, 'w') as outer:
                outer.writestr('libs/repackaged.jar', inner.getvalue())
            digest = hashlib.sha256(path.read_bytes()).hexdigest()
            result = inspect(path, digest)
            self.assertEqual(result['class_count'], 1)
            self.assertEqual(result['packages'], {'androidx.emoji2.text.flatbuffer': 1})
            self.assertEqual(result['notice_paths'], ['META-INF/LICENSE.txt'])
            with self.assertRaises(ValueError):
                inspect(path, '0' * 64)
