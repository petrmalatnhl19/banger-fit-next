"""Reconcile immutable reviewed locations after native scanning, never filter scan input."""
import hashlib
import json
from pathlib import Path
import re
import subprocess

RULE = "sourcegraph-access-token"
REVIEW = json.loads(Path(__file__).with_name("reviewed_history_objects.json").read_text())


def key(entry):
    return f"{entry['path']}:{entry['line']}"


EXPECTED = {key(e) for e in REVIEW}
if len(EXPECTED) != len(REVIEW) or len(EXPECTED) != 11:
    raise ValueError("Invalid reviewed location inventory")


def git(*args):
    return subprocess.check_output(["git", *args], stderr=subprocess.DEVNULL)


def reviewed_location(mode, row, run_git=git):
    """Return exact reviewed identity, or None for any unreviewed finding."""
    try:
        if row["StartLine"] != row["EndLine"]:
            return None
        line = row["StartLine"]
        if type(line) is not int:
            return None
        for e in REVIEW:
            if line != e["line"] or row["RuleID"] != e.get("rule", RULE):
                continue
            if mode == "git":
                if row["File"] != e["path"] or row["Commit"] != e["commit"]:
                    continue
                actual_blob = run_git("rev-parse", e["commit"] + ":" + e["path"])
                if actual_blob.decode().strip() != e["blob"]:
                    return None
            elif mode == "dir":
                name = Path(e["path"]).name
                if row["File"] != f"/scan/blobs/{e['blob']}/{name}" or row.get("Commit", ""):
                    continue
            else:
                return None
            data = run_git("cat-file", "blob", e["blob"]).decode("utf-8").splitlines()
            source = data[line - 1]
            if e.get("rule") == "generic-api-key":
                # Only the independently reviewed public-bundle checksum in this
                # exact historical blob is eligible. No rule-wide exemption.
                if (re.fullmatch(r'KEY_BUNDLE_SHA256 = "[0-9a-f]{64}"', source)
                        and hashlib.sha256(source.encode("utf-8")).hexdigest() == e["line_sha256"]):
                    return key(e)
                return None
            if row["RuleID"] != RULE:
                return None
            if source != e["source"] or re.findall(r"(?i)\b[a-f0-9]{40}\b", source) != [e["object"]]:
                return None
            if e["type"] not in ("commit", "blob"):
                return None
            if run_git("cat-file", "-t", e["object"]).decode().strip() == e["type"]:
                return key(e)
            return None
    except (KeyError, IndexError, TypeError, ValueError, UnicodeError, OSError,
            subprocess.CalledProcessError):
        return None
    return None


def gate(scans):
    """Raw statuses are preserved; unknown, duplicate or incomplete evidence blocks."""
    if set(scans) != {"git", "dir"}:
        return "blocked"
    if all(x.get("status") == "pass" and x.get("finding_count") == 0
           and x.get("exit_code") == 0 for x in scans.values()):
        return "pass"
    for item in scans.values():
        if item.get("status") != "findings" or item.get("exit_code") != 42:
            return "blocked"
        locations = item.get("locations", [])
        if item.get("finding_count") != len(EXPECTED) or len(locations) != len(EXPECTED):
            return "blocked"
        if any(x.get("disposition") != "reviewed_false_positive" for x in locations):
            return "blocked"
        if {x.get("review_key") for x in locations} != EXPECTED:
            return "blocked"
    return "pass_reviewed_false_positives"
