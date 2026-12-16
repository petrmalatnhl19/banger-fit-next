import unittest
from check import check_graph, check_size, inspect, ROOT

class GateTests(unittest.TestCase):
    def test_allowed(self):
        self.assertEqual(check_graph({'a':['b'],'b':[]},{'a':['b'],'b':[]}), [])
    def test_forbidden(self):
        self.assertTrue(check_graph({'a':['b']},{'a':[]}))
    def test_cycle(self):
        self.assertTrue(any('Cycle' in e for e in check_graph({'a':['b'],'b':['a']},{'a':['b'],'b':['a']})))
    def test_size(self):
        self.assertTrue(check_size('large.kt', 'x\n'*501))
    def test_boundary(self):
        self.assertFalse(check_size('ok.kt', 'x\n'*500))
    def test_chars(self):
        self.assertTrue(check_size('large.kt', 'x'*40001))
    def test_compose_size(self):
        self.assertTrue(check_size('ui.kt', '@Composable\n' + 'x\n'*250))
    def test_project(self):
        self.assertEqual(inspect(ROOT), [])

if __name__ == '__main__':
    unittest.main()
