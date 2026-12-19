import unittest
from policy_line_coverage import executable_lines, summarize


class PolicyLineCoverageTest(unittest.TestCase):
    def test_nested_function_lines_are_in_denominator(self):
        code = compile("def f():\n    return 7\nf()\n", "fixture.py", "exec")
        self.assertTrue({1, 2, 3} <= executable_lines(code))

    def test_unobserved_and_outside_source(self):
        self.assertEqual(summarize({1, 2, 3}, {1, 4}),
                         {"observed_lines": 1, "bytecode_lines": 3,
                          "unobserved_lines": [2, 3]})
