import json
import unittest
from unittest.mock import patch

import stage_test_repository as repo


class MetadataTests(unittest.TestCase):
    def setUp(self):
        def variant(usage, dependencies):
            return {"name": usage, "attributes": {"org.gradle.category": "library",
                    "org.gradle.usage": usage}, "dependencies": dependencies,
                    "files": [{"sha256": repo.VENDOR_SHA}]}
        self.kotlin = {"group": "org.jetbrains.kotlin", "module": "kotlin-stdlib",
                       "version": {"requires": "2.2.10"}}
        self.sqlite = {"group": "androidx.sqlite", "module": "sqlite", "version": {"requires": "2.7.0"}}
        self.source = {"formatVersion": "1.1", "createdBy": {"gradle": {"version": "9.5.0"}},
                       "component": {"group": "net.zetetic", "module": "sqlcipher-android", "version": "4.22.0"},
                       "variants": [variant("java-api", [self.kotlin]),
                                    variant("java-runtime", [self.kotlin, self.sqlite]),
                                    {"attributes": {"org.gradle.category": "documentation"}}]}

    def generate(self):
        raw = json.dumps(self.source).encode()
        with patch.object(repo, "MODULE_SHA", repo.digest(raw)):
            return json.loads(repo.replacement_module(raw, b"synthetic-aar"))

    def test_exact_transitive_dependencies_and_new_coordinate(self):
        value = self.generate()
        self.assertEqual(value["component"], {"group": repo.GROUP, "module": repo.MODULE, "version": repo.VERSION})
        self.assertNotIn("createdBy", value)
        self.assertEqual(len(value["variants"]), 2)
        self.assertEqual(value["variants"][0]["dependencies"], [self.kotlin])
        self.assertEqual(value["variants"][1]["dependencies"], [self.kotlin, self.sqlite])
        for variant in value["variants"]:
            self.assertEqual(variant["files"][0]["sha256"], repo.digest(b"synthetic-aar"))
            self.assertEqual(variant["files"][0]["url"], repo.STEM + ".aar")

    def test_format_version_is_first_even_if_source_order_differs(self):
        raw = json.dumps(self.source, sort_keys=True).encode()
        with patch.object(repo, "MODULE_SHA", repo.digest(raw)):
            result = repo.replacement_module(raw, b"synthetic-aar")
        self.assertEqual(next(iter(json.loads(result))), "formatVersion")
        self.assertEqual(json.loads(result)["formatVersion"], "1.1")

    def test_wrong_module_hash(self):
        with self.assertRaisesRegex(ValueError, "identity mismatch"):
            repo.replacement_module(json.dumps(self.source).encode(), b"aar")

    def test_missing_runtime_variant(self):
        del self.source["variants"][1]
        with self.assertRaisesRegex(ValueError, "two library variants"):
            self.generate()

    def test_wrong_vendor_binary_digest(self):
        self.source["variants"][0]["files"][0]["sha256"] = "0" * 64
        with self.assertRaisesRegex(ValueError, "unexpected artifact"):
            self.generate()

    def test_wrong_vendor_coordinate(self):
        self.source["component"]["group"] = "other"
        with self.assertRaisesRegex(ValueError, "vendor coordinate"):
            self.generate()
