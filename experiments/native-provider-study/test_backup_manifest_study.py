import json
import os
import unittest

from backup_envelope_study import FIXTURES, seal, unseal
from backup_manifest_study import MAX_RECORDS, ManifestRejected, validate


class ManifestTest(unittest.TestCase):
    def reject(self, payload):
        with self.assertRaisesRegex(ManifestRejected, "^manifest rejected$"):
            validate(payload)

    def test_existing_envelope_fixtures(self):
        secret = os.urandom(32)
        self.assertEqual([validate(unseal(seal(p, secret), secret)) for p in FIXTURES], [0, 1])

    def test_exact_record_limit(self):
        records = [{"id": f"synthetic-{i}", "value": "fixture"} for i in range(1, MAX_RECORDS+1)]
        self.assertEqual(validate(json.dumps({"manifest": 1, "records": records}).encode()), MAX_RECORDS)
        records.append({"id": "synthetic-99", "value": "fixture"})
        self.reject(json.dumps({"manifest": 1, "records": records}).encode())

    def test_duplicate_keys_and_ids(self):
        for p in (b'{"manifest":1,"manifest":1,"records":[]}',
                  b'{"manifest":1,"records":[{"id":"synthetic-1","id":"synthetic-2","value":"fixture"}]}',
                  b'{"manifest":1,"records":[{"id":"synthetic-1","value":"fixture"},{"id":"synthetic-1","value":"fixture"}]}'):
            self.reject(p)

    def test_version_and_types(self):
        for p in (b'[]', b'{"manifest":2,"records":[]}', b'{"manifest":true,"records":[]}',
                  b'{"manifest":1.0,"records":[]}', b'{"manifest":1,"records":{}}',
                  b'{"manifest":NaN,"records":[]}', b'{"manifest":1,"records":[null]}'):
            self.reject(p)

    def test_unknown_fields_and_non_fixture_values(self):
        for p in (b'{"manifest":1,"records":[],"token":"synthetic"}',
                  b'{"manifest":1,"records":[{"id":"../x","value":"fixture"}]}',
                  b'{"manifest":1,"records":[{"id":"synthetic-1","value":"other"}]}',
                  b'{"manifest":1,"records":[{"id":"synthetic-1","value":"fixture","extra":0}]}'):
            self.reject(p)

    def test_bounds_and_malformed_text(self):
        for p in (b"", b"x"*4097, b"\xff", b"{"*1000, b'{"manifest":1,"records":[[[[]]]]}'):
            self.reject(p)
        self.reject(FIXTURES[0] + b"{}")


if __name__ == "__main__":
    unittest.main()
