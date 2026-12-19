import unittest
from unittest.mock import Mock
import subprocess
from pathlib import Path

from history_disposition import EXPECTED, REVIEW, RULE, gate, key, reviewed_location


class HistoryDispositionTest(unittest.TestCase):
    def setUp(self):
        self.entry = REVIEW[0]
        self.data = [""] * self.entry["line"]
        self.data[-1] = self.entry["source"]
        self.git = Mock(side_effect=lambda *a: self.entry["blob"].encode() if a[0] == "rev-parse"
                        else "\n".join(self.data).encode() if a[1] == "blob"
                        else self.entry["type"].encode())
        self.row = {"RuleID": RULE, "StartLine": self.entry["line"],
                    "EndLine": self.entry["line"], "File": self.entry["path"],
                    "Commit": self.entry["commit"]}

    def test_exact_git_and_blob_cases_all_reviewed_objects(self):
        for entry in REVIEW:
            self.entry = entry
            self.data = [""] * entry["line"]
            self.data[-1] = entry["source"]
            row = dict(self.row, StartLine=entry["line"], EndLine=entry["line"],
                       File=entry["path"], Commit=entry["commit"])
            self.assertEqual(reviewed_location("git", row, self.git), key(entry))
            row.update(File=f"/scan/blobs/{entry['blob']}/{Path(entry['path']).name}", Commit="")
            self.assertEqual(reviewed_location("dir", row, self.git), key(entry))

    def test_changed_rule_path_commit_line_blocked(self):
        for change in ({"RuleID": "other"}, {"File": "other.md"},
                       {"Commit": "b" * 40}, {"StartLine": 1, "EndLine": 1},
                       {"EndLine": self.entry["line"] + 1}):
            self.assertIsNone(reviewed_location("git", dict(self.row, **change), self.git))

    def test_blob_mismatch_and_wrong_type_blocked(self):
        self.assertIsNone(reviewed_location("git", self.row, Mock(return_value=b"other")))
        self.git.side_effect = lambda *a: self.entry["blob"].encode() if a[0] == "rev-parse" else (
            "\n".join(self.data).encode() if a[1] == "blob" else b"tree")
        self.assertIsNone(reviewed_location("git", self.row, self.git))

    def test_changed_source_blocked(self):
        self.data[-1] += " changed"
        self.assertIsNone(reviewed_location("git", self.row, self.git))

    def test_git_error_blocks(self):
        self.git.side_effect = subprocess.CalledProcessError(1, ["git"])
        self.assertIsNone(reviewed_location("git", self.row, self.git))

    def test_gate_requires_exact_both_sets(self):
        locations = [{"review_key": n, "disposition": "reviewed_false_positive"}
                     for n in sorted(EXPECTED)]
        scan = {"status": "findings", "exit_code": 42, "finding_count": len(EXPECTED),
                "locations": locations}
        self.assertEqual(gate({"git": scan, "dir": scan}), "pass_reviewed_false_positives")
        self.assertEqual(gate({"git": scan, "dir": dict(scan, finding_count=11)}), "blocked")
        self.assertEqual(gate({"git": scan, "dir": dict(scan, exit_code=1)}), "blocked")
        duplicate = [locations[0]] * len(EXPECTED)
        self.assertEqual(gate({"git": scan, "dir": dict(scan, locations=duplicate)}), "blocked")
        new = [dict(x) for x in locations]
        new[0]["disposition"] = "needs_review"
        self.assertEqual(gate({"git": scan, "dir": dict(scan, locations=new)}), "blocked")
        clean = {"status": "pass", "finding_count": 0, "exit_code": 0}
        self.assertEqual(gate({"git": clean, "dir": clean}), "pass")
        self.assertEqual(gate({"git": clean, "dir": scan}), "blocked")
