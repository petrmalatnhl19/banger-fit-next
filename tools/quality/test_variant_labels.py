"""Guard the three foundation launcher labels and standard resource merging."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2]
A = "{http://schemas.android.com/apk/res/android}"


class VariantLabelsTest(unittest.TestCase):
    def test_variant_label_resources(self):
        for variant, name in {"main": "BANGER FIT", "debug": "BANGER FIT DEV", "qa": "BANGER FIT QA"}.items():
            with self.subTest(variant=variant):
                xml = ET.parse(ROOT / "app" / "src" / variant / "res" / "values" / "app_name.xml").getroot()
                labels = xml.findall("string[@name='app_name']")
                self.assertEqual(len(labels), 1)
                self.assertEqual(labels[0].text, name)
                self.assertEqual(labels[0].get("translatable"), "false")

    def test_manifest_uses_resource(self):
        app = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot().find("application")
        self.assertEqual(app.get(A + "label"), "@string/app_name")
        self.assertNotIn("resValue(", (ROOT / "app/build.gradle.kts").read_text())
