"""Exercise the proposed local database contract with synthetic fixtures, never real data."""
import sqlite3
import tempfile
import unittest
from pathlib import Path

SCHEMA = (Path(__file__).parent / "fixtures" / "activity_journal_v1.sql").read_text()
FIRST = "00000000-0000-4000-8000-000000000001"
SECOND = "00000000-0000-4000-8000-000000000002"
THIRD = "00000000-0000-4000-8000-000000000003"


class ActivityJournalSchemaTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.path = Path(self.temp.name) / "synthetic.sqlite"
        self.conn = sqlite3.connect(self.path)
        self.addCleanup(lambda: self.conn.close())
        self.conn.executescript(SCHEMA)

    def insert(self, entry_id, kind, day):
        return self.conn.execute(
            "INSERT INTO activity_journal VALUES (?, ?, ?)", (entry_id, kind, day)
        )

    def rows(self, start, end):
        return self.conn.execute(
            "SELECT entry_id, kind, day_epoch FROM activity_journal "
            "WHERE day_epoch BETWEEN ? AND ? ORDER BY day_epoch DESC, entry_id ASC",
            (start, end),
        ).fetchall()

    def test_persistence_after_reopen(self):
        self.insert(FIRST, "WALK", 20000)
        self.conn.commit()
        self.conn.close()
        self.conn = sqlite3.connect(self.path)
        self.assertEqual(self.rows(20000, 20000), [(FIRST, "WALK", 20000)])

    def test_duplicate_preserves_original(self):
        self.insert(FIRST, "WALK", 20000)
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert(FIRST, "RUN", 20001)
        self.assertEqual(self.rows(0, 30000), [(FIRST, "WALK", 20000)])

    def test_inclusive_range_and_stable_order(self):
        self.insert(SECOND, "RUN", 20001)
        self.insert(FIRST, "OTHER", 20001)
        self.insert(THIRD, "EXERCISE", 20000)
        self.assertEqual(
            [row[0] for row in self.rows(20000, 20001)], [FIRST, SECOND, THIRD]
        )
        self.assertEqual([row[0] for row in self.rows(20000, 20000)], [THIRD])
        self.assertEqual(self.rows(20002, 20003), [])

    def test_delete_is_targeted_and_idempotent(self):
        self.insert(FIRST, "WALK", 20000)
        self.insert(SECOND, "OTHER", 20000)
        self.assertEqual(
            self.conn.execute("DELETE FROM activity_journal WHERE entry_id = ?", (FIRST,)).rowcount, 1
        )
        self.assertEqual(
            self.conn.execute("DELETE FROM activity_journal WHERE entry_id = ?", (FIRST,)).rowcount, 0
        )
        self.conn.commit()
        self.conn.close()
        self.conn = sqlite3.connect(self.path)
        self.assertEqual(self.rows(0, 30000), [(SECOND, "OTHER", 20000)])

    def test_rejects_bad_kind_and_non_integer_day(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert(FIRST, "UNKNOWN", 20000)
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert(FIRST, "RUN", "invalid")
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert("short", "RUN", 20000)
        self.assertEqual(self.rows(0, 30000), [])

    def test_transaction_rollback_retains_prior_rows(self):
        self.insert(FIRST, "WALK", 20000)
        self.conn.commit()
        with self.assertRaises(sqlite3.IntegrityError):
            with self.conn:
                self.insert(SECOND, "RUN", 20000)
                self.insert(FIRST, "OTHER", 20001)
        self.assertEqual(self.rows(0, 30000), [(FIRST, "WALK", 20000)])

    def test_schema_has_only_minimal_fields(self):
        columns = self.conn.execute("PRAGMA table_info(activity_journal)").fetchall()
        self.assertEqual([column[1] for column in columns], ["entry_id", "kind", "day_epoch"])
