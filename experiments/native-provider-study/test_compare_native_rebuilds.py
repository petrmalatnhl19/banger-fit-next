from contextlib import redirect_stdout
import io
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from compare_native_rebuilds import ARTIFACTS, compare


class RebuildComparisonTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.a = Path(self.temp.name) / "a"
        self.b = Path(self.temp.name) / "b"
        for root in (self.a, self.b):
            for name in ARTIFACTS:
                path = root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_bytes(name.encode())

    @patch("compare_native_rebuilds.verify")
    def test_equal_verified_builds(self, verify):
        with redirect_stdout(io.StringIO()):
            compare(self.a, self.b)
        self.assertEqual(verify.call_count, 2)

    @patch("compare_native_rebuilds.verify")
    def test_mismatch_blocks_pass(self, _verify):
        for name in ARTIFACTS:
            with self.subTest(name=name):
                path = self.b / name
                path.write_bytes(b"changed")
                with redirect_stdout(io.StringIO()), self.assertRaisesRegex(ValueError, "Different artifact bytes"):
                    compare(self.a, self.b)
                path.write_bytes(name.encode())

    @patch("compare_native_rebuilds.verify")
    def test_same_directory_is_rejected(self, verify):
        with self.assertRaisesRegex(ValueError, "distinct"):
            compare(self.a, self.a)
        verify.assert_not_called()

    @patch("compare_native_rebuilds.verify", side_effect=ValueError("native evidence missing"))
    def test_unverified_build_is_rejected(self, _verify):
        with self.assertRaisesRegex(ValueError, "evidence missing"):
            compare(self.a, self.b)
