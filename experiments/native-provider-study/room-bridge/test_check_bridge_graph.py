import unittest
from check_bridge_graph import check, NAME, VERSION, VENDOR, COMPILE, RUNTIME


class GraphTests(unittest.TestCase):
    def setUp(self):
        self.graph = {"schema": 1, "unresolved": [], "packages": [
            {"name": NAME, "version": VERSION, "scopes": [COMPILE, RUNTIME]},
            {"name": "androidx.sqlite:sqlite-android", "version": "2.7.0", "scopes": [RUNTIME]},
        ]}

    def test_public_scan_keeps_original_wrapper(self):
        result = check(self.graph)
        self.assertEqual(result["packages"][0]["name"], VENDOR)
        self.assertEqual(result["packages"][0]["version"], "4.22.0")
        self.assertEqual(self.graph["packages"][0]["name"], NAME)

    def test_vendor_duplicate_rejected(self):
        self.graph["packages"].append({"name": VENDOR, "version": "4.22.0", "scopes": [RUNTIME]})
        with self.assertRaisesRegex(ValueError, "vendor provider"):
            check(self.graph)

    def test_shipping_scope_rejected(self):
        self.graph["packages"][0]["scopes"].append(":app:releaseRuntimeClasspath")
        with self.assertRaisesRegex(ValueError, "not isolated"):
            check(self.graph)

    def test_missing_runtime_scope_rejected(self):
        self.graph["packages"][0]["scopes"] = [COMPILE]
        with self.assertRaisesRegex(ValueError, "not isolated"):
            check(self.graph)

    def test_wrong_sqlite_rejected(self):
        self.graph["packages"][1]["version"] = "2.6.2"
        with self.assertRaisesRegex(ValueError, "SQLite runtime"):
            check(self.graph)

    def test_unresolved_rejected(self):
        self.graph["unresolved"] = ["missing"]
        with self.assertRaisesRegex(ValueError, "unresolved"):
            check(self.graph)
