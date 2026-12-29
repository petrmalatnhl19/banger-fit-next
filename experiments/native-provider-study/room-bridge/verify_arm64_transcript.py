"""Check a captured AndroidJUnitRunner transcript against the exact synthetic test matrix.

This verifies evidence text, not device identity or an APK. Target preflight and
APK identity must be verified separately. No ADB commands or device changes.
"""
import argparse
import ast
import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
PACKAGE = "cz.banger.fit.data."
TOTAL = 69


def expected_value(path):
    tree = ast.parse(path.read_text(encoding="utf-8"))
    nodes = [node.value for node in tree.body if isinstance(node, ast.Assign)
             and any(isinstance(t, ast.Name) and t.id == "expected" for t in node.targets)]
    if len(nodes) != 1:
        raise ValueError("Missing or ambiguous expected test manifest")
    return ast.literal_eval(nodes[0])


def expected_matrix(root=ROOT):
    cases = expected_value(root / "tools/sqlcipher-candidate/test_evidence.py")
    room = expected_value(root / "tools/quality/room_test_evidence.py")
    if not isinstance(cases, dict) or not isinstance(room, set) or "RoomJournalRepositoryTest" in cases:
        raise ValueError("Unexpected existing test matrix shape")
    cases["RoomJournalRepositoryTest"] = room
    result = {(PACKAGE + cls, test) for cls, tests in cases.items() for test in tests}
    if len(result) != TOTAL:
        raise ValueError(f"Expected exactly {TOTAL} baseline tests")
    return result


def verify(transcript, expected):
    if len(expected) != TOTAL:
        raise ValueError("Invalid baseline test count")
    bundle = {}
    started = set()
    passed = set()
    active = None
    result_fields = set()
    summary_seen = False
    final = False
    for raw in transcript.splitlines():
        line = raw.strip()
        summary = line
        if line.startswith("INSTRUMENTATION_RESULT:"):
            key, sep, data = line.partition(":")[2].strip().partition("=")
            key = key.strip()
            if final or active is not None or bundle or passed != expected:
                raise ValueError("Result outside terminal phase")
            if not sep or not key or key in result_fields:
                raise ValueError("Malformed or duplicate result field")
            result_fields.add(key)
            if key == "stream":
                summary = data.strip()
        if summary.startswith(("OK (", "Tests run:")):
            if (final or passed != expected or summary_seen
                    or summary != f"OK ({TOTAL} tests)"):
                raise ValueError("Contradictory runner summary")
            summary_seen = True
        if line == "FAILURES!!!":
            raise ValueError("Runner reported failures")
        if line.startswith(("INSTRUMENTATION_STATUS:", "INSTRUMENTATION_RESULT:")):
            field, _, value = line.partition(":")[2].strip().partition("=")
            if field.strip().lower() in {"error", "stack", "shortmsg", "longmsg"}:
                raise ValueError("Instrumentation reported an error")
            if field.strip() == "stream" and value.strip() == "FAILURES!!!":
                raise ValueError("Runner reported failures")
        if line.startswith(("INSTRUMENTATION_FAILED:", "INSTRUMENTATION_ABORTED:")):
            raise ValueError("Instrumentation failed or aborted")
        if line.startswith("INSTRUMENTATION_STATUS: "):
            if final or result_fields or summary_seen:
                raise ValueError("Status after final result")
            value = line.removeprefix("INSTRUMENTATION_STATUS: ")
            key, sep, data = value.partition("=")
            if not sep:
                raise ValueError("Malformed test status")
            if key in {"class", "test", "current", "numtests"}:
                if key in bundle:
                    raise ValueError("Duplicate test status field")
                bundle[key] = data
        elif line.startswith("INSTRUMENTATION_STATUS_CODE:"):
            if final or set(bundle) != {"class", "test", "current", "numtests"}:
                raise ValueError("Incomplete test status bundle")
            case = (bundle["class"], bundle["test"])
            if case not in expected or bundle["numtests"] != str(TOTAL):
                raise ValueError("Unexpected test identity or reported test count")
            code = line.partition(":")[2].strip()
            current = bundle["current"]
            bundle.clear()
            if code == "1":
                if active is not None or case in started or current != str(len(started) + 1):
                    raise ValueError("Duplicate or out-of-order test start")
                started.add(case)
                active = (case, current)
            elif code == "0":
                if active != (case, current) or case in passed:
                    raise ValueError("Test finished without its matching start")
                passed.add(case)
                active = None
            else:
                raise ValueError("Test failed, skipped or returned an unknown status")
        elif line.startswith("INSTRUMENTATION_CODE:"):
            if final or active is not None or bundle or line.partition(":")[2].strip() != "-1":
                raise ValueError("Invalid final instrumentation result")
            final = True
    if not final or started != expected or passed != expected:
        raise ValueError("Incomplete instrumentation evidence")
    return {"scope": "transcript-verification-only", "status": "PASS", "tests_passed": len(passed),
            "device_identity": "NOT_VERIFIED_BY_THIS_TOOL", "apk_identity": "NOT_VERIFIED_BY_THIS_TOOL",
            "tests": sorted(f"{cls}#{name}" for cls, name in passed)}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--transcript", required=True, type=Path)
    parser.add_argument("--evidence", required=True, type=Path)
    args = parser.parse_args()
    if args.evidence.exists():
        raise SystemExit("Evidence must be a new file")
    raw = args.transcript.read_bytes()
    if len(raw) > 4 * 1024 * 1024:
        raise SystemExit("Transcript exceeds safety size limit")
    result = verify(raw.decode("utf-8"), expected_matrix())
    result["transcript_sha256"] = hashlib.sha256(raw).hexdigest()
    with args.evidence.open("x", encoding="utf-8") as out:
        json.dump(result, out, indent=2, sort_keys=True)
        out.write("\n")
    print(f"PASS: transcript has all {TOTAL} named tests; device and APK provenance remain separate")


if __name__ == "__main__":
    main()

