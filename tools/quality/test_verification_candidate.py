import unittest
from verification_candidate import parse_candidate, compare

KEY = ("g", "a", "1", "a-1.jar")
DIGEST = "a" * 64
OTHER = "b" * 64


def fixture(content=None, config=None):
    if content is None:
        content = f'<artifact name="a-1.jar"><sha256 value="{DIGEST}"/></artifact>'
    if config is None:
        config = "<verify-metadata>true</verify-metadata><verify-signatures>false</verify-signatures>"
    return f'''<verification-metadata xmlns="https://schema.gradle.org/dependency-verification">
        <configuration>{config}</configuration><components>
        <component group="g" name="a" version="1">{content}</component>
        </components></verification-metadata>'''.encode()


class VerificationCandidateTest(unittest.TestCase):
    def test_exact_value(self):
        self.assertEqual(parse_candidate(fixture()), {KEY: DIGEST})
        r = compare({KEY: DIGEST}, {KEY: DIGEST})
        self.assertEqual(r["status"], "candidate_only_review_required")
        self.assertEqual(r["matched"], 1)

    def test_mismatch_blocks(self):
        self.assertEqual(compare({KEY: DIGEST}, {KEY: OTHER})["status"], "blocked")

    def test_unknown_not_approved(self):
        another = ("g", "b", "1", "b-1.jar")
        r = compare({KEY: DIGEST, another: OTHER}, {KEY: DIGEST})
        self.assertEqual(r["unreviewed"], 1)
        self.assertEqual(r["status"], "candidate_only_review_required")
        self.assertEqual(compare({another: OTHER}, {KEY: DIGEST})["status"], "blocked")

    def test_absent_is_distinct(self):
        another = ("g", "b", "1", "b-1.jar")
        self.assertEqual(compare({KEY: DIGEST}, {KEY: DIGEST, another: OTHER})["reference_not_observed"], 1)

    def test_empty_or_invalid_hash_rejected(self):
        for body in ("", '<artifact name="a-1.jar"><sha256 value="bad"/></artifact>',
                     '<artifact name="a-1.jar"><sha1 value="bad"/></artifact>'):
            with self.subTest(body=body), self.assertRaises(ValueError):
                parse_candidate(fixture(body))

    def test_multiple_or_alternate_hashes_rejected(self):
        for body in (f'<artifact name="a-1.jar"><sha256 value="{DIGEST}"/><sha256 value="{OTHER}"/></artifact>',
                     f'<artifact name="a-1.jar"><sha256 value="{DIGEST}"><also-trust value="{OTHER}"/></sha256></artifact>'):
            with self.subTest(body=body), self.assertRaises(ValueError):
                parse_candidate(fixture(body))

    def test_metadata_disabled_and_exemptions_rejected(self):
        for setting in ("<verify-metadata>false</verify-metadata>",
                        '<verify-metadata>true</verify-metadata><trusted-artifacts><trust group="g"/></trusted-artifacts>'):
            with self.subTest(setting=setting), self.assertRaises(ValueError):
                parse_candidate(fixture(config=setting))

    def test_doctype_rejected(self):
        with self.assertRaises(ValueError):
            parse_candidate(b"<!DOCTYPE x>" + fixture())


if __name__ == "__main__":
    unittest.main()
