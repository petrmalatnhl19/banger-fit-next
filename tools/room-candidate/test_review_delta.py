import tempfile
import unittest
from pathlib import Path
from review_delta import compare

NS = "https://schema.gradle.org/dependency-verification"


def fixture(components):
    body = "".join(
        f'<component group="g" name="{name}" version="1"><artifact name="{name}.jar">'
        f'<sha256 value="{digest}"/></artifact></component>'
        for name, digest in components
    )
    return f'<verification-metadata xmlns="{NS}"><components>{body}</components></verification-metadata>'


class DeltaTest(unittest.TestCase):
    def compare_files(self, before, after):
        with tempfile.TemporaryDirectory() as temporary:
            old, new = Path(temporary) / "old.xml", Path(temporary) / "new.xml"
            old.write_text(fixture(before))
            new.write_text(fixture(after))
            return compare(old, new)

    def test_only_new_artifacts_are_listed(self):
        old = [("base", "a" * 64)]
        delta = self.compare_files(old, [*old, ("room", "b" * 64)])
        self.assertEqual(len(delta), 1)
        self.assertEqual(delta[0]["module"], "room")
        self.assertEqual(delta[0]["status"], "UNREVIEWED")

    def test_rejects_changed_approved_hash(self):
        with self.assertRaises(ValueError):
            self.compare_files([("base", "a" * 64)], [("base", "b" * 64)])

    def test_rejects_missing_approved_artifact(self):
        with self.assertRaises(ValueError):
            self.compare_files([("base", "a" * 64)], [])

    def test_rejects_invalid_hash(self):
        with self.assertRaises(ValueError):
            self.compare_files([], [("room", "bad")])
