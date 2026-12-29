"""Measure Python policy test line events against CPython bytecode source lines."""
import argparse
import dis
import json
from pathlib import Path
import sys
import types
import unittest


def executable_lines(code):
    result = {line for _, line in dis.findlinestarts(code) if line is not None and line > 0}
    for child in code.co_consts:
        if isinstance(child, types.CodeType):
            result.update(executable_lines(child))
    return result


def summarize(expected, observed):
    matched = expected & observed
    return {"observed_lines": len(matched), "bytecode_lines": len(expected),
            "unobserved_lines": sorted(expected - observed)}


def run(root):
    root = root.resolve()
    files = sorted(p for p in root.glob("*.py")
                   if not p.name.startswith("test_") and p.name != Path(__file__).name)
    if not files:
        raise ValueError("No policy modules")
    observed = {str(p): set() for p in files}
    sys.path.insert(0, str(root))

    def watch(frame, event, arg):
        if event == "line" and frame.f_code.co_filename in observed:
            observed[frame.f_code.co_filename].add(frame.f_lineno)
        return watch

    previous = sys.gettrace()
    try:
        sys.settrace(watch)
        suite = unittest.defaultTestLoader.discover(str(root), pattern="test_*.py")
        result = unittest.TextTestRunner(verbosity=1).run(suite)
    finally:
        sys.settrace(previous)
        sys.path.remove(str(root))
    modules = {}
    for p in files:
        lines = executable_lines(compile(p.read_text(encoding="utf-8"), str(p), "exec"))
        modules[p.name] = summarize(lines, observed[str(p)])
    return {"schema": 1, "metric": "CPython line events / bytecode source lines",
            "tested": result.testsRun, "passed": result.wasSuccessful(),
            "observed_lines": sum(x["observed_lines"] for x in modules.values()),
            "bytecode_lines": sum(x["bytecode_lines"] for x in modules.values()),
            "modules": modules}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parent)
    args = parser.parse_args()
    report = run(args.root)
    print(json.dumps(report, indent=2))
    raise SystemExit(0 if report["passed"] else 1)
