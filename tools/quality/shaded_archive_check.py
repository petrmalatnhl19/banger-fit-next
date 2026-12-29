"""Identify classes in the exact verified Emoji2 nested archive; no code execution."""
from collections import Counter
import hashlib
import io
import json
from pathlib import Path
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
        if not classes:
            raise ValueError('No classes in nested archive')
    return {'coordinate': 'androidx.emoji2:emoji2:1.4.0',
            'outer_sha256': expected_sha,
            'nested_path': 'libs/repackaged.jar',
            'nested_sha256': hashlib.sha256(inner_bytes).hexdigest(),
            'class_count': len(classes), 'packages': dict(sorted(packages.items())),
            'class_paths': classes, 'notice_paths': notices,
            'status': 'inventory_only_manual_version_and_notice_review'}


if __name__ == '__main__':
    cache = Path(sys.argv[1])
    paths = sorted(cache.glob('androidx.emoji2/emoji2/1.4.0/*/emoji2-1.4.0.aar'))
    if len(paths) != 1:
        raise ValueError('Expected exactly one cached Emoji2 archive')
    print(json.dumps(inspect(paths[0]), indent=2))
