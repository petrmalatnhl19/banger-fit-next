import hashlib
import tempfile
import unittest
from pathlib import Path
from cache_binary_audit import cache_inventory, compare_cache


class CacheBinaryAuditTest(unittest.TestCase):
    def test_exact_cache_file_and_exclude_metadata(self):
        with tempfile.TemporaryDirectory() as tmp:
            cache = Path(tmp)
            folder = cache / "g" / "a" / "1" / "hash"
            folder.mkdir(parents=True)
            (folder / "a-1.jar").write_bytes(b"synthetic")
            (folder / "a-1.pom").write_text("metadata")
            rows = cache_inventory(cache)
            self.assertEqual(len(rows), 1)
            self.assertEqual(rows[0]["sha256"], hashlib.sha256(b"synthetic").hexdigest())

    def test_empty_and_invalid_layout_fail(self):
        with tempfile.TemporaryDirectory() as tmp:
            cache = Path(tmp)
            with self.assertRaises(ValueError):
                cache_inventory(cache)
            (cache / "stray.jar").write_bytes(b"x")
            with self.assertRaises(ValueError):
                cache_inventory(cache)

    def test_compare_detects_extra_capture_only_and_changed(self):
        rows = [
            dict(group="g", module="a", version="1", artifact="alias.jar", sha256="a"*64),
            dict(group="g", module="b", version="1", artifact="b.jar", sha256="b"*64),
            dict(group="g", module="c", version="1", artifact="c.jar", sha256="c"*64),
        ]
        captured = {("g","a","1"): {"a"*64}, ("g","b","1"): {"d"*64}, ("g","d","1"): {"e"*64}}
        evidence, scanned = compare_cache(rows, captured, [("g:a","1")])
        self.assertEqual(evidence["hash_matches_to_capture"], 1)
        self.assertEqual(len(evidence["binary_hash_not_in_capture"]), 1)
        self.assertEqual(len(evidence["binary_coordinate_not_in_capture"]), 1)
        self.assertEqual(len(evidence["capture_binary_coordinates_not_downloaded"]), 1)
        self.assertEqual(len(scanned), 3)
        self.assertEqual(len(evidence["extra_coordinates_over_preflight"]), 2)


if __name__ == "__main__":
    unittest.main()
