import unittest

from reconcile_declarations import location, parse, reconcile

KEY = ("androidx.room", "room-common", "2.8.5")
ROW = dict(module="androidx.room:room-common", version="2.8.5", pom_url=location(KEY),
           pom_sha256="a" * 64, declared_license_names="Apache-2.0",
           declared_license_urls="https://www.apache.org/licenses/LICENSE-2.0.txt")


class DeclarationTest(unittest.TestCase):
    def test_exact(self):
        self.assertEqual(reconcile({KEY: (False, True)}, [], [ROW]), 1)

    def test_bad_evidence(self):
        for rows in ([], [ROW, ROW], [dict(ROW, version="2.8.4")], [dict(ROW, pom_sha256="x")],
                     [dict(ROW, declared_license_names="unknown")], [dict(ROW, pom_url="wrong")],
                     [dict(ROW, declared_license_urls="wrong")]):
            with self.subTest(rows=rows), self.assertRaises(ValueError):
                reconcile({KEY: (False, True)}, [], rows)

    def test_wrong_scope(self):
        with self.assertRaises(ValueError):
            reconcile({KEY: (True, True)}, [], [ROW])

    def test_wrong_pom(self):
        with self.assertRaisesRegex(ValueError, "identity"):
            parse(KEY, b"<project/>")
