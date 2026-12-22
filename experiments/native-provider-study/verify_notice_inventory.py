#!/usr/bin/env python3
"""Check exact known notice payloads in a ZIP/APK, not distribution compliance."""
import argparse
import hashlib
import json
from pathlib import Path, PurePosixPath
import re
import stat
import zipfile

PREFIX = "assets/third_party_notices/"
MAX_NOTICE = 4 * 1024 * 1024
MAX_ENTRIES = 100_000


def unique_object(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError(f"duplicate JSON key: {key}")
        result[key] = value
    return result


def load_manifest(path):
    data = json.loads(Path(path).read_text(encoding="utf-8"),
                      object_pairs_hook=unique_object)
    if (not isinstance(data, dict) or type(data.get("schema")) is not int
            or data["schema"] != 1
            or data.get("state") != "partial-study-only"
            or data.get("archive_prefix") != PREFIX):
        raise ValueError("unsupported notice inventory")
    items, gates = data.get("entries"), data.get("open_gates")
    if not isinstance(items, list) or not items or not isinstance(gates, list) or not gates:
        raise ValueError("missing entries or unresolved gates")
    if any(not isinstance(g, str) or not g.strip() for g in gates):
        raise ValueError("invalid unresolved gate")
    expected = {}
    for item in items:
        if not isinstance(item, dict):
            raise ValueError("invalid entry")
        name, digest, origin = (item.get(k) for k in ("path", "sha256", "origin"))
        if (not isinstance(name, str) or not re.fullmatch(r"[A-Za-z0-9._/-]+", name)
                or any(c in ("", ".", "..") for c in name.split("/"))
                or PurePosixPath(name).is_absolute()
                or not isinstance(digest, str) or not re.fullmatch(r"[0-9a-f]{64}", digest)
                or not isinstance(origin, str) or not origin.strip()):
            raise ValueError("invalid notice path, digest or origin")
        full_name = PREFIX + name
        if full_name.casefold() in {n.casefold() for n in expected}:
            raise ValueError("ambiguous notice path")
        expected[full_name] = digest
    return expected


def verify_archive(archive, expected):
    with zipfile.ZipFile(archive) as z:
        infos = z.infolist()
        if len(infos) > MAX_ENTRIES:
            raise ValueError("too many archive members")
        found = {}
        # Reject case collisions and malformed aliases within the notice namespace.
        seen = set()
        for info in infos:
            name = info.filename
            if not name.casefold().startswith(PREFIX.casefold()):
                continue
            folded = name.casefold()
            if folded in seen:
                raise ValueError(f"ambiguous notice member: {name}")
            seen.add(folded)
            if info.is_dir():
                continue
            if name not in expected:
                raise ValueError(f"unreviewed notice member: {name}")
            mode = (info.external_attr >> 16) & 0xFFFF
            if stat.S_IFMT(mode) not in (0, stat.S_IFREG):
                raise ValueError(f"non-regular notice member: {name}")
            if info.flag_bits & 1 or info.file_size > MAX_NOTICE:
                raise ValueError(f"unreadable or oversized notice: {name}")
            with z.open(info) as stream:
                contents = stream.read(MAX_NOTICE + 1)
            if len(contents) != info.file_size or len(contents) > MAX_NOTICE:
                raise ValueError(f"invalid notice size: {name}")
            found[name] = hashlib.sha256(contents).hexdigest()
        for name, digest in expected.items():
            if name not in found:
                raise ValueError(f"missing notice: {name}")
            if found[name] != digest:
                raise ValueError(f"notice digest mismatch: {name}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("archive", type=Path)
    parser.add_argument("--inventory", type=Path,
                        default=Path(__file__).with_name("notice-inventory.json"))
    args = parser.parse_args()
    try:
        expected = load_manifest(args.inventory)
        verify_archive(args.archive, expected)
    except (OSError, ValueError, RuntimeError, NotImplementedError, zipfile.BadZipFile) as exc:
        parser.exit(1, f"BLOCKED: {exc}\n")
    print(f"PASS: {len(expected)} pinned notice payloads; PARTIAL_STUDY_ONLY; RELEASE_HOLD")


if __name__ == "__main__":
    main()
