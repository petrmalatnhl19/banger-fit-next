import json
import unittest

from classify_release_inventory import APP, DATA, classify

TEST = ":core:data:debugAndroidTestRuntimeClasspath"


class ClassifyTest(unittest.TestCase):
    def setUp(self):
        self.graph = {
            "schema": 1, "unresolved": [],
            "configurations": [{"scope": APP, "modules": 1},
                               {"scope": DATA, "modules": 2},
                               {"scope": TEST, "modules": 1}],
            "packages": [{"name": "a:both", "version": "1", "scopes": [APP, DATA]},
                         {"name": "b:data", "version": "2", "scopes": [DATA]},
                         {"name": "local.synthetic:test", "version": "1", "scopes": [TEST]}]
        }

    def run_graph(self):
        return classify(json.dumps(self.graph).encode())

    def test_correct_union(self):
        result = self.run_graph()
        self.assertEqual(result["counts"], {"all_packages": 3, "app_release": 1,
                                           "data_release": 2, "overlap": 1,
                                           "union": 2, "outside_target_scopes": 1})
        self.assertEqual(result["production"], "HOLD")
        self.assertEqual(len(result["synthetic_outside_release"]), 1)

    def test_reject_synthetic_in_release(self):
        self.graph["packages"][-1]["scopes"].append(APP)
        self.graph["configurations"][0]["modules"] += 1
        with self.assertRaisesRegex(ValueError, "synthetic"):
            self.run_graph()

    def test_unresolved(self):
        self.graph["unresolved"] = ["fixture"]
        with self.assertRaises(ValueError):
            self.run_graph()

    def test_duplicated_package(self):
        self.graph["packages"].append(self.graph["packages"][0])
        with self.assertRaises(ValueError):
            self.run_graph()

    def test_missing_scope(self):
        self.graph["configurations"].pop(0)
        with self.assertRaises(ValueError):
            self.run_graph()

    def test_invalid_module_count(self):
        self.graph["configurations"][0]["modules"] = 2
        with self.assertRaisesRegex(ValueError, "count"):
            self.run_graph()

    def test_duplicate_scope(self):
        self.graph["packages"][0]["scopes"].append(APP)
        with self.assertRaises(ValueError):
            self.run_graph()

    def test_duplicate_json_key(self):
        with self.assertRaises(ValueError):
            classify(b'{"schema":1,"schema":1}')


if __name__ == "__main__":
    unittest.main()
