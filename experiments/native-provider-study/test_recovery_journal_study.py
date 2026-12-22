import os
import unittest

from recovery_journal_study import BODY, JournalRejected, Phase, _mac, next_phase, record, verify


class JournalTest(unittest.TestCase):
    def setUp(self):
        self.key = os.urandom(32)
        self.transaction = os.urandom(16)
        self.blob = record(self.key, self.transaction, Phase.INTENT)

    def reject(self, blob, key=None, transaction=None, phase=Phase.INTENT):
        with self.assertRaisesRegex(JournalRejected, "^journal rejected$"):
            verify(blob, self.key if key is None else key,
                   self.transaction if transaction is None else transaction, phase)

    def test_exact_phases(self):
        for phase in Phase:
            self.assertIs(verify(record(self.key, self.transaction, phase),
                                 self.key, self.transaction, phase), phase)

    def test_every_byte_tamper(self):
        for i in range(len(self.blob)):
            candidate = bytearray(self.blob)
            candidate[i] ^= 1
            self.reject(bytes(candidate))

    def test_every_truncation_and_trailing(self):
        for i in range(len(self.blob)):
            self.reject(self.blob[:i])
        self.reject(self.blob + b"\0")

    def test_wrong_key_and_transaction(self):
        self.reject(self.blob, key=bytes(x ^ 1 for x in self.key))
        self.reject(self.blob, transaction=bytes(x ^ 1 for x in self.transaction))

    def test_old_record_cannot_match_expected_later_phase(self):
        for phase in list(Phase)[1:]:
            self.reject(self.blob, phase=phase)

    def test_authenticated_but_wrong_fields(self):
        for index in (0, 8, 9, 25, 26, BODY.size - 1):
            body = bytearray(self.blob[:BODY.size])
            body[index] ^= 1
            self.reject(bytes(body) + _mac(self.key, bytes(body)))

    def test_sequence_and_terminal_rejection(self):
        phases = list(Phase)
        for before, after in zip(phases, phases[1:]):
            self.assertIs(next_phase(before), after)
        for phase in (Phase.POLICY_RESET, 1, None):
            with self.assertRaises(JournalRejected):
                next_phase(phase)

    def test_invalid_args(self):
        for key in (b"", b"x"*31, "synthetic"):
            self.reject(self.blob, key=key)
        self.reject(self.blob, transaction=b"x")
        self.reject(self.blob, phase=1)
        with self.assertRaises(JournalRejected):
            record(self.key, self.transaction, 1)


if __name__ == "__main__":
    unittest.main()
