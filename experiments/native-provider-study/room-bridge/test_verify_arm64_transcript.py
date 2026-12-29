import hashlib
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
import verify_arm64_transcript as verifier


def bundle(case, current, code):
    cls, test = case
    return '\n'.join((f'INSTRUMENTATION_STATUS: class={cls}',
                      f'INSTRUMENTATION_STATUS: test={test}',
                      f'INSTRUMENTATION_STATUS: current={current}',
                      'INSTRUMENTATION_STATUS: numtests=69',
                      f'INSTRUMENTATION_STATUS_CODE: {code}')) + '\n'


class TranscriptTests(unittest.TestCase):
    def setUp(self):
        self.expected = verifier.expected_matrix()
        self.cases = sorted(self.expected)
        self.text = ''.join(bundle(case, i, 1) + bundle(case, i, 0)
                            for i, case in enumerate(self.cases, 1)) + 'INSTRUMENTATION_CODE: -1\n'

    def test_exact_matrix_passes(self):
        result = verifier.verify(self.text, self.expected)
        self.assertEqual(result['tests_passed'], 69)
        self.assertEqual(result['device_identity'], 'NOT_VERIFIED_BY_THIS_TOOL')
        self.assertEqual(result['apk_identity'], 'NOT_VERIFIED_BY_THIS_TOOL')

    def test_cli_writes_sha256_of_exact_input(self):
        with tempfile.TemporaryDirectory() as root:
            source = Path(root) / "synthetic.txt"
            output = Path(root) / "result.json"
            raw = self.text.encode("utf-8")
            source.write_bytes(raw)
            command = [sys.executable, verifier.__file__, "--transcript", str(source), "--evidence", str(output)]
            subprocess.run(command, check=True, capture_output=True)
            result = json.loads(output.read_text(encoding="utf-8"))
            self.assertEqual(result["transcript_sha256"], hashlib.sha256(raw).hexdigest())
            self.assertEqual(result["tests_passed"], verifier.TOTAL)
            self.assertEqual(result["status"], "PASS")

    def test_missing_case(self):
        text = self.text.replace(bundle(self.cases[-1], 69, 1) + bundle(self.cases[-1], 69, 0), '')
        with self.assertRaisesRegex(ValueError, 'Incomplete'):
            verifier.verify(text, self.expected)

    def test_failure_skip_and_unknown_code(self):
        for code in (-2, -3, -4, 2):
            with self.subTest(code=code), self.assertRaisesRegex(ValueError, 'failed, skipped'):
                verifier.verify(self.text.replace('STATUS_CODE: 0', f'STATUS_CODE: {code}', 1), self.expected)

    def test_duplicate_test(self):
        with self.assertRaises(ValueError):
            verifier.verify(self.text.replace('INSTRUMENTATION_CODE: -1',
                            bundle(self.cases[0], 1, 1) + bundle(self.cases[0], 1, 0) + 'INSTRUMENTATION_CODE: -1'),
                            self.expected)

    def test_wrong_reported_count(self):
        with self.assertRaisesRegex(ValueError, 'reported test count'):
            verifier.verify(self.text.replace('numtests=69', 'numtests=68', 1), self.expected)

    def test_unexpected_identity(self):
        with self.assertRaisesRegex(ValueError, 'Unexpected test identity'):
            verifier.verify(self.text.replace(self.cases[0][1], 'unrelatedTest', 1), self.expected)

    def test_final_result_required(self):
        for ending in ('', 'INSTRUMENTATION_CODE: 0', 'INSTRUMENTATION_CODE: -1\nINSTRUMENTATION_CODE: -1'):
            with self.subTest(ending=ending), self.assertRaises(ValueError):
                verifier.verify(self.text.replace('INSTRUMENTATION_CODE: -1', ending), self.expected)

    def test_incomplete_or_duplicate_status_bundle(self):
        for replacement in ('', 'INSTRUMENTATION_STATUS: current=1\nINSTRUMENTATION_STATUS: current=1\n'):
            with self.subTest(replacement=replacement), self.assertRaises(ValueError):
                verifier.verify(self.text.replace('INSTRUMENTATION_STATUS: current=1\n', replacement, 1), self.expected)

    def test_explicit_error_rejected(self):
        for line in ('INSTRUMENTATION_FAILED: failed', 'INSTRUMENTATION_ABORTED: aborted',
                     'INSTRUMENTATION_RESULT: shortMsg=crash'):
            with self.subTest(line=line), self.assertRaises(ValueError):
                verifier.verify(self.text + line, self.expected)

    def test_contradictory_failure_markers(self):
        for marker in ('INSTRUMENTATION_STATUS: Error=runner failed',
                       'INSTRUMENTATION_STATUS: stack=AssertionError',
                       'INSTRUMENTATION_RESULT: stream=FAILURES!!!',
                       '  INSTRUMENTATION_ABORTED: process died',
                       'INSTRUMENTATION_RESULT:  shortMsg=crash',
                       'FAILURES!!!'):
            with self.subTest(marker=marker), self.assertRaises(ValueError):
                verifier.verify(marker + '\n' + self.text, self.expected)

    def test_normal_runner_stream(self):
        summary = 'INSTRUMENTATION_RESULT: stream=\nTime: 3.2\n\nOK (69 tests)\n'
        text = self.text.replace('INSTRUMENTATION_CODE:', summary + 'INSTRUMENTATION_CODE:')
        self.assertEqual(verifier.verify(text, self.expected)['tests_passed'], 69)

    def test_test_after_final_rejected(self):
        with self.assertRaisesRegex(ValueError, 'Status after final'):
            verifier.verify(self.text + bundle(self.cases[0], 1, 1), self.expected)

    def test_conflicting_runner_counts(self):
        for summary in ('OK (68 tests)', 'OK (70 tests)', 'Tests run: 69,  Failures: 1',
                        'OK (69 tests)\nOK (69 tests)'):
            with self.subTest(summary=summary), self.assertRaises(ValueError):
                tail = 'INSTRUMENTATION_RESULT: stream=\n' + summary + '\nINSTRUMENTATION_CODE:'
                verifier.verify(self.text.replace('INSTRUMENTATION_CODE:', tail), self.expected)

    def test_result_outside_terminal_phase(self):
        result = 'INSTRUMENTATION_RESULT: stream=OK (69 tests)\n'
        for text in (result + self.text, self.text + result,
                     self.text.replace('INSTRUMENTATION_CODE:', result * 2 + 'INSTRUMENTATION_CODE:')):
            with self.subTest(tail=text[-100:]), self.assertRaises(ValueError):
                verifier.verify(text, self.expected)

    def test_inline_summary_and_crlf(self):
        tail = 'INSTRUMENTATION_RESULT: stream=OK (69 tests)\nINSTRUMENTATION_CODE:'
        text = self.text.replace('INSTRUMENTATION_CODE:', tail).replace('\n', '\r\n')
        self.assertEqual(verifier.verify(text, self.expected)['tests_passed'], 69)

    def test_stream_cannot_supply_final_code(self):
        fake = 'INSTRUMENTATION_RESULT: stream=INSTRUMENTATION_CODE: -1'
        with self.assertRaises(ValueError):
            verifier.verify(self.text.replace('INSTRUMENTATION_CODE: -1', fake), self.expected)
