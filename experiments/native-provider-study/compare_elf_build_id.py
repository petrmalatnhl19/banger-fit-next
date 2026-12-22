"""Read-only ELF64 comparison; never rewrite or approve differing binaries."""
import argparse
import hashlib
import json
from pathlib import Path
import struct


def sha(data):
    return hashlib.sha256(data).hexdigest()


def build_id_range(data):
    if len(data) < 64 or data[:7] != b'\x7fELF\x02\x01\x01':
        raise ValueError('Expected little-endian ELF64')
    header = struct.unpack_from('<16sHHIQQQIHHHHHH', data)
    if header[1] != 3 or header[2] not in (62, 183):
        raise ValueError('Expected supported Android shared library architecture')
    offset, size, count, string_index = header[6], header[11], header[12], header[13]
    if size != 64 or not count or not 0 < string_index < count or offset + size * count > len(data):
        raise ValueError('Invalid ELF section table')
    rows = [struct.unpack_from('<IIQQQQIIQQ', data, offset + i * size) for i in range(count)]
    names = rows[string_index]
    if names[1] != 3 or names[4] + names[5] > len(data):
        raise ValueError('Invalid section string table')
    strings = data[names[4]:names[4] + names[5]]
    matches = []
    for row in rows:
        start = row[0]
        if start >= len(strings) or b'\0' not in strings[start:]:
            raise ValueError('Invalid section name')
        name = strings[start:].split(b'\0', 1)[0]
        if name == b'.note.gnu.build-id':
            matches.append(row)
    if len(matches) != 1:
        raise ValueError('Expected exactly one GNU build ID note')
    row = matches[0]
    start, length = row[4], row[5]
    if row[1] != 7 or length != 36 or start + length > len(data):
        raise ValueError('Unexpected GNU note layout')
    if struct.unpack_from('<III', data, start) != (4, 20, 3) or data[start + 12:start + 16] != b'GNU\0':
        raise ValueError('Expected SHA1-sized GNU build ID descriptor')
    begin, end = start + 16, start + 36
    # Do not mask bytes overlapped by another file-backed section or section table.
    if begin < 64 or (begin < offset + size * count and end > offset):
        raise ValueError('GNU descriptor overlaps ELF metadata')
    for other in rows:
        if other is row or other[1] in (0, 8) or not other[5]:
            continue
        if begin < other[4] + other[5] and end > other[4]:
            raise ValueError('GNU descriptor overlaps another section')
    return (header[2], begin, end)


def compare(left, right):
    a, b = build_id_range(left), build_id_range(right)
    report = {'left_sha256': sha(left), 'right_sha256': sha(right), 'left_bytes': len(left),
              'right_bytes': len(right), 'scope': 'binary-comparison-only', 'production': 'NOT_APPROVED'}
    if a != b or len(left) != len(right):
        return {**report, 'status': 'DIFFERENT_LAYOUT'}
    _, begin, end = a
    report.update(machine=a[0], note_payload_offset=begin, note_payload_bytes=end - begin,
                  left_build_id=left[begin:end].hex(), right_build_id=right[begin:end].hex())
    report['different_bytes'] = sum(x != y for x, y in zip(left, right))
    if left == right:
        status = 'IDENTICAL'
    elif left[:begin] == right[:begin] and left[end:] == right[end:]:
        status = 'BUILD_ID_ONLY'
    else:
        status = 'OTHER_BYTES_DIFFER'
    return {**report, 'status': status}


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('left', type=Path)
    p.add_argument('right', type=Path)
    p.add_argument('--evidence', required=True, type=Path)
    args = p.parse_args()
    result = compare(args.left.read_bytes(), args.right.read_bytes())
    with args.evidence.open('x', encoding='utf-8') as out:
        json.dump(result, out, indent=2, sort_keys=True)
        out.write('\n')
    print(json.dumps(result, sort_keys=True))
    # Distinguish exact reproducibility from an explained difference.
    raise SystemExit(0 if result['status'] == 'IDENTICAL' else 1)
