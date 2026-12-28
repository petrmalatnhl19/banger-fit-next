from io import BytesIO
from pathlib import Path
import tempfile
import unittest
import zipfile

from archive_evidence import EMOJI_TERMS, check_emoji_terms, collect, digest, inspect_archive


def archive_bytes(entries):
    stream = BytesIO()
    with zipfile.ZipFile(stream, "w") as archive:
        for name, value in entries.items():
            archive.writestr(name, value)
    return stream.getvalue()


class ArchiveEvidenceTest(unittest.TestCase):
    def test_emoji_asset_checks(self):
        rows = [{"path": p, "sha256": sha} for p, sha in EMOJI_TERMS.items()]
        check_emoji_terms({"notice_entries": rows})
        alias = dict(rows[0], path=rows[0]["path"].upper())
        for entries in (rows[1:], rows + [alias], [alias, rows[1]], [dict(rows[0], sha256="0" * 64), rows[1]]):
            with self.subTest(entries=entries), self.assertRaises(ValueError):
                check_emoji_terms({"notice_entries": entries})

    def test_nested_notice_inventory(self):
        nested = archive_bytes({"META-INF/NOTICE": b"fixture", "A.class": b"dummy"})
        report = inspect_archive(BytesIO(archive_bytes({"classes.jar": nested})))
        notice = report["nested_archives"][0]["notice_entries"][0]
        self.assertEqual(notice["path"], "META-INF/NOTICE")
        self.assertNotIn("fixture", str(report))

    def test_second_nested_level_reported_not_silently_ignored(self):
        nested = archive_bytes({"inner.jar": archive_bytes({"LICENSE": b"fixture"})})
        report = inspect_archive(BytesIO(archive_bytes({"classes.jar": nested})))
        self.assertEqual(report["nested_archives"][0]["uninspected"], ["inner.jar"])

    def test_collect_verified_blob_and_three_apks(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            cache = root / "cache"
            p = cache / "g" / "m" / "1" / "hash" / "m.jar"
            p.parent.mkdir(parents=True)
            p.write_bytes(archive_bytes({"LICENSE": b"fixture"}))
            for variant in ("debug", "qa", "release"):
                apk = root / "apk" / variant / "app.apk"
                apk.parent.mkdir(parents=True)
                apk.write_bytes(archive_bytes({"classes.dex": b"fixture"}))
            inventory = {"packages": [{"name": "g:m", "version": "1",
                         "scopes": [":app:releaseRuntimeClasspath"]}], "unresolved": []}
            row = {"group": "g", "module": "m", "version": "1", "artifact": "m.jar",
                   "sha256": digest(p)}
            audit = {"status": "no_known_findings", "binary_artifacts": [row]}
            result = collect(cache, inventory, audit, root / "apk")
            self.assertEqual(len(result["apks"]), 3)
            self.assertEqual(result["coordinates_without_matching_cache_binary"], [])
            row["sha256"] = "0" * 64
            with self.assertRaises(ValueError):
                collect(cache, inventory, audit, root / "apk")
