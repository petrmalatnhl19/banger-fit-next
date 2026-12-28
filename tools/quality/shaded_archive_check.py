"""Identify classes in the exact verified Emoji2 nested archive; no code execution."""
from collections import Counter
import hashlib
import io
import json
from pathlib import Path
import re
import struct
import sys
import zipfile


EXPECTED_AAR_SHA256 = '433febd3434a45667176c76a64f3f205ca6335a6b544c5b5d57f25a38a375242'


def inspect(aar, expected_sha=EXPECTED_AAR_SHA256):
    content = Path(aar).read_bytes()
    if hashlib.sha256(content).hexdigest() != expected_sha:
        raise ValueError('Emoji2 archive differs from reviewed publisher hash')
    with zipfile.ZipFile(io.BytesIO(content)) as outer:
        inner_bytes = outer.read('libs/repackaged.jar')
    with zipfile.ZipFile(io.BytesIO(inner_bytes)) as inner:
        names = inner.namelist()
        if len(set(names)) != len(names):
            raise ValueError('Duplicate nested zip entries')
        classes = sorted(name for name in names if name.endswith('.class'))
        packages = Counter(name.rsplit('/', 1)[0].replace('/', '.') if '/' in name else '<default>' for name in classes)
        notices = sorted(name for name in names
                         if any(token in name.upper().rsplit('/', 1)[-1]
                                for token in ('LICENSE', 'NOTICE', 'COPYRIGHT')))
        markers = sorted({match.decode('ascii') for name in classes
                          for match in re.findall(rb'FLATBUFFERS_[0-9]+_[0-9]+_[0-9]+', inner.read(name))})
        if not classes:
            raise ValueError('No classes in nested archive')
    return {'coordinate': 'androidx.emoji2:emoji2:1.4.0',
            'outer_sha256': expected_sha,
            'nested_path': 'libs/repackaged.jar',
            'nested_sha256': hashlib.sha256(inner_bytes).hexdigest(),
            'flatbuffers_markers': markers, 'class_count': len(classes), 'packages': dict(sorted(packages.items())),
            'class_paths': classes, 'notice_paths': notices,
            'status': 'inventory_only_manual_version_and_notice_review'}


def defined_classes(raw):
    """Read class definitions, excluding references from other classes."""
    if len(raw) < 112 or raw[:4] != b'dex\n' or raw[4:8] not in (
            b'035\0', b'037\0', b'038\0', b'039\0', b'040\0'):
        raise ValueError('Unsupported DEX')
    def word(offset):
        return struct.unpack_from('<I', raw, offset)[0]
    def table(offset, width):
        size, start = word(offset), word(offset + 4)
        if start + size * width > len(raw):
            raise ValueError('Invalid DEX table')
        return size, start
    strings, string_base = table(56, 4)
    types, type_base = table(64, 4)
    count, base = table(96, 32)
    for index in range(count):
        kind = word(base + index * 32)
        if kind >= types:
            raise ValueError('Invalid DEX type')
        name = word(type_base + kind * 4)
        if name >= strings:
            raise ValueError('Invalid DEX name')
        start = word(string_base + name * 4)
        for _ in range(5):
            if start >= len(raw):
                raise ValueError('Truncated DEX string')
            start += 1
            if raw[start - 1] < 128:
                break
        else:
            raise ValueError('Invalid DEX string length')
        yield raw[start:raw.index(b'\0', start)]


def inspect_apk(path, classes):
    targets = {('L' + item[:-6] + ';').encode(): item for item in classes}
    matched = set()
    with zipfile.ZipFile(path) as apk:
        dex = [i for i in apk.infolist() if re.fullmatch(r'classes[0-9]*\.dex', i.filename)]
        if not dex or len({i.filename for i in dex}) != len(dex):
            raise ValueError('Missing or duplicate DEX')
        for info in dex:
            if info.file_size > 128 * 1024 * 1024:
                raise ValueError('DEX exceeds study budget')
            matched.update(targets[c] for c in defined_classes(apk.read(info)) if c in targets)
    return {'variant': path.parent.name, 'apk': path.name,
            'sha256': hashlib.sha256(path.read_bytes()).hexdigest(),
            'exact_class_matches': sorted(matched)}


if __name__ == '__main__':
    cache = Path(sys.argv[1])
    paths = sorted(cache.glob('androidx.emoji2/emoji2/1.4.0/*/emoji2-1.4.0.aar'))
    if len(paths) != 1:
        raise ValueError('Expected exactly one cached Emoji2 archive')
    report = inspect(paths[0])
    if len(sys.argv) == 3:
        apks = sorted(Path(sys.argv[2]).glob('*/*.apk'))
        if not any(path.parent.name == 'release' for path in apks):
            raise ValueError('Missing release APK')
        report['apk_evidence'] = [inspect_apk(path, report['class_paths']) for path in apks]
    print(json.dumps(report, indent=2))
