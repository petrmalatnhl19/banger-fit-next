"""Offline tests for publisher integrity checker."""
import hashlib
import io
import unittest
from unittest.mock import patch
from publisher_integrity_check import check, BASE


class Response(io.BytesIO):
    def geturl(self):
        return BASE + "org/example/demo/1/demo-1.jar"


class PublisherIntegrityTests(unittest.TestCase):
    def setUp(self):
        self.row = dict(group="org.example", module="demo", version="1",
                        artifact="demo-1.jar",
                        candidate_sha256=hashlib.sha256(b"example").hexdigest())

    @patch("publisher_integrity_check.urllib.request.urlopen")
    def test_match(self, fetch):
        fetch.return_value = Response(b"example")
        self.assertEqual(check(self.row)["status"], "matched")

    @patch("publisher_integrity_check.urllib.request.urlopen")
    def test_mismatch(self, fetch):
        fetch.return_value = Response(b"changed")
        self.assertEqual(check(self.row)["status"], "mismatch")

    @patch("publisher_integrity_check.urllib.request.urlopen")
    def test_unavailable(self, fetch):
        fetch.side_effect = OSError("offline")
        self.assertEqual(check(self.row)["status"], "unavailable")

    @patch("publisher_integrity_check.urllib.request.urlopen")
    def test_invalid_coordinate(self, fetch):
        self.row["artifact"] = "../secret"
        self.assertEqual(check(self.row)["status"], "unavailable")
        fetch.assert_not_called()

    @patch("publisher_integrity_check.urllib.request.urlopen")
    def test_invalid_hash(self, fetch):
        self.row["candidate_sha256"] = "invalid"
        self.assertEqual(check(self.row)["status"], "unavailable")
        fetch.assert_not_called()

    @patch("publisher_integrity_check.urllib.request.urlopen")
    def test_size_limit(self, fetch):
        fetch.return_value = Response(b"example")
        with patch("publisher_integrity_check.LIMIT", 3):
            self.assertEqual(check(self.row)["status"], "unavailable")


if __name__ == "__main__":
    unittest.main()
