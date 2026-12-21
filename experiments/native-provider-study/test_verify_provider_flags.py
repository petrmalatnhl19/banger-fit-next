"""Run against the independently retrieved, pinned upstream Android.mk fixture."""
import os
from pathlib import Path
import unittest

from verify_provider_flags import derive_flags, verify_candidate, TARGET_PROVIDER, DEFAULT_PROVIDER


class ProviderFlagTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.source = Path(os.environ["BANGER_VENDOR_ANDROID_MK"]).read_bytes()
        cls.flags = derive_flags(cls.source)

    def verify(self, flags):
        return verify_candidate(self.source, " ".join(flags))

    def test_exact_provider_substitution(self):
        self.assertEqual(len(self.flags), 30)
        self.assertEqual(self.flags.count(TARGET_PROVIDER), 1)
        self.assertNotIn(DEFAULT_PROVIDER, self.flags)
        self.assertEqual(self.verify(self.flags), self.flags)

    def test_critical_hooks_preserved(self):
        for flag in (
            "-DSQLITE_HAS_CODEC",
            "-DSQLITE_THREADSAFE=1",
            "-DSQLITE_EXTRA_INIT=sqlcipher_extra_init",
            "-DSQLITE_EXTRA_INIT_MUTEXED=sqlcipher_extra_init",
            "-DSQLITE_EXTRA_SHUTDOWN=sqlcipher_extra_shutdown",
        ):
            self.assertIn(flag, self.flags)

    def test_rejects_removed_any_flag(self):
        for index in range(len(self.flags)):
            with self.subTest(index=index), self.assertRaises(ValueError):
                self.verify(self.flags[:index] + self.flags[index + 1:])

    def test_rejects_altered_value(self):
        with self.assertRaises(ValueError):
            self.verify(["-DSQLITE_THREADSAFE=0" if x == "-DSQLITE_THREADSAFE=1" else x for x in self.flags])

    def test_rejects_duplicate(self):
        with self.assertRaises(ValueError):
            self.verify(self.flags + [self.flags[0]])

    def test_rejects_old_provider(self):
        with self.assertRaises(ValueError):
            self.verify([DEFAULT_PROVIDER if x == TARGET_PROVIDER else x for x in self.flags])

    def test_rejects_both_providers(self):
        with self.assertRaises(ValueError):
            self.verify(self.flags + [DEFAULT_PROVIDER])

    def test_rejects_extra_define(self):
        with self.assertRaises(ValueError):
            self.verify(self.flags + ["-DUNREVIEWED"])

    def test_rejects_arbitrary_shell_tokens(self):
        with self.assertRaises(ValueError):
            self.verify(self.flags + [";echo", "unexpected"])

    def test_rejects_reordering(self):
        with self.assertRaises(ValueError):
            self.verify(list(reversed(self.flags)))

    def test_rejects_tampered_source(self):
        with self.assertRaises(ValueError):
            derive_flags(self.source + b"\n")

    def test_rejects_documentation_minimal_example(self):
        with self.assertRaises(ValueError):
            self.verify(["-DSQLITE_HAS_CODEC", TARGET_PROVIDER])


if __name__ == "__main__":
    unittest.main()
