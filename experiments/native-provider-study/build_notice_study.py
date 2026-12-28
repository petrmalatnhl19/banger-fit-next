#!/usr/bin/env python3
"""Build a deterministic non-installable notice ZIP from pinned local originals."""
import argparse
import hashlib
import io
from pathlib import Path
import stat
import zipfile

from verify_notice_inventory import PREFIX, MAX_NOTICE, load_manifest, verify_archive

MAX_TOTAL = 32 * 1024 * 1024
MARKER = b"PARTIAL_STUDY_ONLY\nRELEASE_HOLD\nNot an installable or release-approved package.\n"


def read_source(root, relative):
    current = root
    for component in relative.split("/"):
        current = current / component
        if current.is_symlink():
            raise ValueError(f"symlink source rejected: {relative}")
    if not stat.S_ISREG(current.stat().st_mode):
        raise ValueError(f"non-regular source: {relative}")
    with current.open("rb") as stream:
        content = stream.read(MAX_NOTICE + 1)
    if len(content) > MAX_NOTICE:
        raise ValueError(f"oversized source: {relative}")
    return content


def make_bundle(root, expected):
    root = Path(root)
    if root.is_symlink() or not root.is_dir():
        raise ValueError("source root must be a real directory")
    payloads = {"STUDY_ONLY.txt": MARKER}
    total = len(MARKER)
    for name, digest in sorted(expected.items()):
        content = read_source(root, name.removeprefix(PREFIX))
        if hashlib.sha256(content).hexdigest() != digest:
            raise ValueError(f"source digest mismatch: {name}")
        total += len(content)
        if total > MAX_TOTAL:
            raise ValueError("notice payload total exceeds study limit")
        payloads[name] = content
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w", compression=zipfile.ZIP_STORED) as z:
        for name, content in sorted(payloads.items()):
            info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
            info.create_system = 3
            info.external_attr = (stat.S_IFREG | 0o644) << 16
            z.writestr(info, content)
    result = buffer.getvalue()
    verify_archive(io.BytesIO(result), expected)
    return result


def verify_study_bundle(archive, expected):
    """Require only pinned notices and the exact HOLD marker in a study ZIP."""
    with zipfile.ZipFile(archive) as z:
        members = z.infolist()
        names = set(expected) | {"STUDY_ONLY.txt"}
        if len(members) != len(names) or {i.orig_filename for i in members} != names:
            raise ValueError("unexpected study ZIP contents")
        if sum(i.file_size for i in members) > MAX_TOTAL + len(MARKER):
            raise ValueError("oversized study ZIP")
        for info in members:
            if info.compress_type != zipfile.ZIP_STORED or info.flag_bits & 1:
                raise ValueError("unexpected study ZIP encoding")
            if not stat.S_ISREG(info.external_attr >> 16):
                raise ValueError("nonregular study ZIP entry")
        marker = z.getinfo("STUDY_ONLY.txt")
        if marker.file_size != len(MARKER) or z.read(marker) != MARKER:
            raise ValueError("invalid study marker")
    verify_archive(archive, expected)


def build(root, inventory, output):
    output = Path(output)
    if output.suffix != ".zip":
        raise ValueError("study output must use .zip, never .apk or .aab")
    expected = load_manifest(inventory)
    result = make_bundle(root, expected)
    created = False
    try:
        with output.open("xb") as stream:
            created = True
            stream.write(result)
        verify_study_bundle(output, expected)
    except Exception:
        if created:
            output.unlink()
        raise
    return hashlib.sha256(result).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source_root", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--inventory", type=Path,
                        default=Path(__file__).with_name("notice-inventory.json"))
    args = parser.parse_args()
    try:
        digest = build(args.source_root, args.inventory, args.output)
    except (OSError, ValueError, RuntimeError, zipfile.BadZipFile) as exc:
        parser.exit(1, f"BLOCKED: {exc}\n")
    print(f"PASS: study ZIP SHA256={digest}; PARTIAL_STUDY_ONLY; RELEASE_HOLD")


if __name__ == "__main__":
    main()
