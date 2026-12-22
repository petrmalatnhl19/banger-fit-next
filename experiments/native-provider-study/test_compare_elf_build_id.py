import struct
import unittest
from compare_elf_build_id import compare, build_id_range


def elf(build_id=b'A' * 20):
    data = bytearray(512)
    ident = b'\x7fELF\x02\x01\x01' + b'\0' * 9
    struct.pack_into('<16sHHIQQQIHHHHHH', data, 0, ident, 3, 183, 1, 0, 0, 256, 0, 64, 56, 0, 64, 4, 1)
    strings = b'\0.shstrtab\0.note.gnu.build-id\0.text\0'
    data[64:64 + len(strings)] = strings
    struct.pack_into('<III', data, 128, 4, 20, 3)
    data[140:144] = b'GNU\0'
    data[144:164] = build_id
    data[192:196] = b'code'
    rows = [(0, 0, 0, 0, 0, 0, 0, 0, 0, 0), (1, 3, 0, 0, 64, len(strings), 0, 0, 1, 0),
            (11, 7, 2, 128, 128, 36, 0, 0, 4, 0), (30, 1, 6, 192, 192, 4, 0, 0, 4, 0)]
    for i, row in enumerate(rows):
        struct.pack_into('<IIQQQQIIQQ', data, 256 + i * 64, *row)
    return bytes(data)


class BinaryTests(unittest.TestCase):
    def test_exact(self):
        self.assertEqual(compare(elf(), elf())['status'], 'IDENTICAL')

    def test_build_id_only(self):
        result = compare(elf(), elf(b'B' * 20))
        self.assertEqual(result['status'], 'BUILD_ID_ONLY')
        self.assertEqual(result['different_bytes'], 20)
        self.assertEqual(result['production'], 'NOT_APPROVED')

    def test_code_difference(self):
        right = bytearray(elf(b'B' * 20))
        right[192] ^= 1
        self.assertEqual(compare(elf(), bytes(right))['status'], 'OTHER_BYTES_DIFFER')

    def test_other_padding_difference(self):
        right = bytearray(elf())
        right[220] ^= 1
        self.assertEqual(compare(elf(), right)['status'], 'OTHER_BYTES_DIFFER')

    def test_different_length(self):
        self.assertEqual(compare(elf(), elf() + b'\0')['status'], 'DIFFERENT_LAYOUT')

    def test_wrong_note_owner(self):
        right = bytearray(elf())
        right[140:144] = b'BAD\0'
        with self.assertRaises(ValueError):
            build_id_range(right)

    def test_duplicate_note(self):
        right = bytearray(elf())
        struct.pack_into('<I', right, 256 + 3 * 64, 11)
        with self.assertRaisesRegex(ValueError, 'exactly one'):
            build_id_range(right)

    def test_overlapping_section(self):
        right = bytearray(elf())
        struct.pack_into('<Q', right, 256 + 3 * 64 + 24, 145)
        with self.assertRaisesRegex(ValueError, 'overlaps another section'):
            build_id_range(right)

    def test_truncated_elf(self):
        with self.assertRaises(ValueError):
            build_id_range(elf()[:-1])
