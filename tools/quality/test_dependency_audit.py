import unittest
from dependency_audit import REQUIRED, load_inventory, scan

class DependencyAuditTests(unittest.TestCase):
    def fixture(self):
        return {"schema": 1, "unresolved": [],
                "configurations": [{"scope": scope, "modules": 1} for scope in REQUIRED],
                "packages": [{"name": "org.example:demo", "version": "1.0"}]}

    def test_inventory(self):
        self.assertEqual(load_inventory(self.fixture()), [("org.example:demo", "1.0")])

    def test_unresolved(self):
        data = self.fixture()
        data["unresolved"] = ["missing"]
        with self.assertRaises(ValueError):
            load_inventory(data)

    def test_missing_scope(self):
        data = self.fixture()
        data["configurations"].pop()
        with self.assertRaises(ValueError):
            load_inventory(data)

    def test_snapshot_rejected(self):
        data = self.fixture()
        data["packages"][0]["version"] = "1.0-SNAPSHOT"
        with self.assertRaises(ValueError):
            load_inventory(data)

    def test_no_findings(self):
        self.assertEqual(scan([("org.example:demo", "1.0")], lambda _: {"results": [{}]}), [])

    def test_findings(self):
        result = scan([("org.example:demo", "1.0")],
                      lambda _: {"results": [{"vulns": [{"id": "TEST-1"}]}]})
        self.assertEqual(result[0]["advisories"], ["TEST-1"])

    def test_missing_result_rejected(self):
        with self.assertRaises(ValueError):
            scan([("org.example:demo", "1.0")], lambda _: {"results": []})

    def test_pagination(self):
        calls = []
        def query(queries):
            calls.append(queries)
            if len(calls) == 1:
                return {"results": [{"vulns": [{"id": "TEST-1"}], "next_page_token": "next"}]}
            self.assertEqual(queries[0]["page_token"], "next")
            return {"results": [{"vulns": [{"id": "TEST-2"}]}]}
        result = scan([("org.example:demo", "1.0")], query)
        self.assertEqual(result[0]["advisories"], ["TEST-1", "TEST-2"])

    def test_pagination_never_finishes(self):
        with self.assertRaises(ValueError):
            scan([("org.example:demo", "1.0")],
                 lambda _: {"results": [{"next_page_token": "repeat"}]})
