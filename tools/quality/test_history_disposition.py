import unittest
from unittest.mock import Mock
import subprocess

from history_disposition import BLOB, BRANCHES, COMMIT, FILE, RULE, gate, reviewed_location


class HistoryDispositionTest(unittest.TestCase):
    def setUp(self):
        data = [""] * 9
        for line, branch in BRANCHES.items():
            data[line - 1] = "- `" + branch + "`: `" + "a" * 40 + "`"
        self.data = "\n".join(data).encode()
        self.git = Mock(side_effect=lambda *a: BLOB.encode() if a[0] == "rev-parse"
                        else self.data if a[1] == "blob" else b"commit")
        self.row = {"RuleID": RULE, "StartLine": 5, "EndLine": 5,
                    "File": FILE, "Commit": COMMIT}

    def test_exact_git_and_blob_cases(self):
        self.assertTrue(reviewed_location("git", self.row, self.git))
        row = dict(self.row, File=f"/scan/blobs/{BLOB}/{FILE}", Commit="")
        self.assertTrue(reviewed_location("dir", row, self.git))

    def test_changed_rule_path_commit_line_blocked(self):
        for change in ({"RuleID": "other"}, {"File": "other.md"},
                       {"Commit": "b" * 40}, {"StartLine": 4, "EndLine": 4},
                       {"EndLine": 6}):
            self.assertFalse(reviewed_location("git", dict(self.row, **change), self.git))

    def test_blob_mismatch_and_non_commit_blocked(self):
        self.assertFalse(reviewed_location("git", self.row, Mock(return_value=b"other")))
        self.git.side_effect = lambda *a: BLOB.encode() if a[0] == "rev-parse" else (
            self.data if a[1] == "blob" else b"blob")
        self.assertFalse(reviewed_location("git", self.row, self.git))

    def test_prefixed_or_changed_source_blocked(self):
        self.data = self.data.replace(b"a" * 40, b"sgp_" + b"a" * 40)
        self.assertFalse(reviewed_location("git", self.row, self.git))

    def test_git_error_blocks(self):
        self.git.side_effect = subprocess.CalledProcessError(1, ["git"])
        self.assertFalse(reviewed_location("git", self.row, self.git))

    def test_gate_requires_exact_both_sets(self):
        locations = [{"start_line": n, "disposition": "reviewed_false_positive_run23"}
                     for n in BRANCHES]
        scan = {"status": "findings", "exit_code": 42, "finding_count": 5,
                "locations": locations}
        self.assertEqual(gate({"git": scan, "dir": scan}), "pass_reviewed_false_positives")
        self.assertEqual(gate({"git": scan, "dir": dict(scan, finding_count=6)}), "blocked")
        self.assertEqual(gate({"git": scan, "dir": dict(scan, exit_code=1)}), "blocked")
        duplicate = [locations[0]] * 5
        self.assertEqual(gate({"git": scan, "dir": dict(scan, locations=duplicate)}), "blocked")
        new = [dict(x) for x in locations]
        new[0]["disposition"] = "needs_review"
        self.assertEqual(gate({"git": scan, "dir": dict(scan, locations=new)}), "blocked")
        clean = {"status": "pass", "finding_count": 0, "exit_code": 0}
        self.assertEqual(gate({"git": clean, "dir": clean}), "pass")
        self.assertEqual(gate({"git": clean, "dir": scan}), "blocked")
