"""Reconcile only the ten reviewed detections from run 23; never filter scanner input."""
import re
import subprocess

FILE = "HISTORY_SECURITY_AUDIT_06C.md"
COMMIT = "e1c90ad773d5cd59a200cd4dcbf9d539e560a751"
BLOB = "62161bb202bb868e9f43c47f18bfd9aa752fd74b"
RULE = "sourcegraph-access-token"
BRANCHES = {
    5: "engineering/foundation-06b",
    6: "engineering/foundation-06c-quality",
    7: "engineering/foundation-06c-toolchain-modernization",
    8: "engineering/06-foundation-import",
    9: "main",
}


def git(*args):
    return subprocess.check_output(["git", *args], stderr=subprocess.DEVNULL)


def reviewed_location(mode, row, run_git=git):
    """True only for a documented single literal commit ID in the exact historical blob."""
    try:
        if row["RuleID"] != RULE or row["StartLine"] != row["EndLine"]:
            return False
        line = row["StartLine"]
        if type(line) is not int or line not in BRANCHES:
            return False
        if mode == "git":
            if row["File"] != FILE or row["Commit"] != COMMIT:
                return False
            if run_git("rev-parse", COMMIT + ":" + FILE).decode().strip() != BLOB:
                return False
        elif mode == "dir":
            if row["File"] != f"/scan/blobs/{BLOB}/{FILE}" or row.get("Commit", "") != "":
                return False
        else:
            return False
        data = run_git("cat-file", "blob", BLOB).decode("utf-8").splitlines()
        source = data[line - 1]
        pattern = r"- `" + re.escape(BRANCHES[line]) + r"`: `([a-f0-9]{40})`"
        found = re.fullmatch(pattern, source)
        if found is None:
            return False
        return run_git("cat-file", "-t", found[1]).decode().strip() == "commit"
    except (KeyError, IndexError, TypeError, ValueError, UnicodeError, OSError,
            subprocess.CalledProcessError):
        return False


def gate(scans):
    """Preserve raw statuses; only both complete exact reviewed sets can be reconciled."""
    if set(scans) != {"git", "dir"}:
        return "blocked"
    if all(x.get("status") == "pass" and x.get("finding_count") == 0
           and x.get("exit_code") == 0 for x in scans.values()):
        return "pass"
    for item in scans.values():
        if item.get("status") != "findings" or item.get("exit_code") != 42:
            return "blocked"
        locations = item.get("locations", [])
        if item.get("finding_count") != len(BRANCHES) or len(locations) != len(BRANCHES):
            return "blocked"
        if any(x.get("disposition") != "reviewed_false_positive_run23" for x in locations):
            return "blocked"
        if {x.get("start_line") for x in locations} != set(BRANCHES):
            return "blocked"
    return "pass_reviewed_false_positives"
