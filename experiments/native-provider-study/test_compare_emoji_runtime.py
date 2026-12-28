import unittest
from compare_emoji_runtime import normalize_code


class ListingTest(unittest.TestCase):
    def test_equivalent_offsets(self):
        a = "0: ifne 6\n3: ldc_w # // String text\n6: return"
        b = "0: ifne 5\n3: ldc # // String text\n5: return"
        self.assertEqual(normalize_code(a), normalize_code(b))

    def test_changed_branch(self):
        a = "0: ifne 6\n3: ldc_w # // String text\n6: return"
        self.assertNotEqual(normalize_code(a), normalize_code(a.replace("ifne 6", "ifne 3")))

    def test_changed_constant(self):
        a = "0: ldc # // String first"
        self.assertNotEqual(normalize_code(a), normalize_code(a.replace("first", "second")))
