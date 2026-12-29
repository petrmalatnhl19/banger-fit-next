#!/usr/bin/env bash
# Full reachable Git history + all unique reachable blobs, official pinned image.
set -euo pipefail
umask 077
image='ghcr.io/gitleaks/gitleaks@sha256:c00b6bd0aeb3071cbcb79009cb16a60dd9e0a7c60e2be9ab65d25e6bc8abbb7f'
test "$(git rev-parse --is-shallow-repository)" = false
test "$(git rev-parse HEAD)" = "$GITHUB_SHA"
root="$(git rev-parse --show-toplevel)"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp/blobs" "$tmp/out" "$root/build/reports/history-security"
printf '[extend]\nuseDefault = true\n' > "$tmp/config.toml"
touch "$tmp/empty.ignore"
python3 - "$tmp" <<'PY'
import json, pathlib, subprocess, sys
tmp = pathlib.Path(sys.argv[1])
def git(*args):
    return subprocess.check_output(["git", *args])
refs = [line.split(" ", 1) for line in git("for-each-ref", "--format=%(objectname) %(refname)", "refs/remotes/origin", "refs/tags", "refs/heads").decode().splitlines()]
if not refs or not any(ref.endswith("/main") for _, ref in refs):
    raise SystemExit("Full remote refs not present")
objects = git("rev-list", "--objects", "--all").splitlines()
counts = {"blobs": 0, "bytes": 0}
for line in objects:
    oid, _, path = line.partition(b" ")
    if git("cat-file", "-t", oid.decode()).strip() != b"blob":
        continue
    size = int(git("cat-file", "-s", oid.decode()))
    if size > 20_000_000 or counts["bytes"] + size > 200_000_000:
        raise SystemExit("Review scan size limit; no objects silently skipped")
    data = git("cat-file", "blob", oid.decode())
    if len(data) != size:
        raise SystemExit("Incomplete object")
    name = pathlib.PurePosixPath(path.decode("utf-8", "replace")).name or "blob"
    if name in {".", ".."}:
        name = "blob"
    target = tmp / "blobs" / oid.decode() / name
    target.parent.mkdir()
    target.write_bytes(data)
    counts["blobs"] += 1
    counts["bytes"] += size
if not counts["blobs"]:
    raise SystemExit("No reachable blobs")
scope = {"commit": git("rev-parse","HEAD").decode().strip(), "refs": refs,
         "commits": int(git("rev-list","--all","--count")), **counts}
(tmp / "scope.json").write_text(json.dumps(scope))
PY
docker pull "$image"
run_scan() {
  local mode="$1" source="$2"
  shift 2
  local code=0
  docker run --rm --network none --read-only --cap-drop ALL --security-opt no-new-privileges \
    --user "$(id -u):$(id -g)" -e HOME=/tmp --tmpfs /tmp:rw,noexec,nosuid,size=64m \
    -v "$root:/repo:ro" -v "$tmp:/scan:ro" -v "$tmp/out:/out:rw" \
    "$image" "$mode" "$source" --config /scan/config.toml --gitleaks-ignore-path /scan/empty.ignore \
    --ignore-gitleaks-allow --redact=100 --no-banner --no-color --max-archive-depth 2 \
    --max-decode-depth 1 --exit-code 42 --report-format json --report-path "/out/$mode.json" \
    "$@" > "$tmp/out/$mode.log" 2>&1 || code=$?
  printf '%s\n' "$code" > "$tmp/out/$mode.exit"
}
run_scan git /repo --log-opts='--all --full-history -m'
run_scan dir /scan/blobs
PYTHONPATH="$root/tools/quality" python3 - "$tmp" "$root/build/reports/history-security/summary.json" <<'PY'
import collections, hashlib, json, pathlib, re, subprocess, sys
from history_disposition import gate, reviewed_location
tmp, destination = map(pathlib.Path, sys.argv[1:])
report = {"schema": 1, "scope": json.loads((tmp/"scope.json").read_text()),
          "scanner": "gitleaks v8.30.1 pinned OCI digest", "scans": {}}
def locate(row, mode):
    # Only location and classification are exported; never matching strings.
    name = str(row.get("File", ""))
    commit = str(row.get("Commit", ""))
    start = int(row.get("StartLine", 0))
    end = int(row.get("EndLine", start))
    safe = re.fullmatch(r"[A-Za-z0-9_./ -]+", name) and not any(
        p == ".." for p in pathlib.PurePosixPath(name).parts)
    result = {"rule": row["RuleID"], "file": name if safe else
              "path-sha256:" + hashlib.sha256(name.encode()).hexdigest(),
              "start_line": start, "end_line": end,
              "commit": commit if re.fullmatch(r"[a-f0-9]{40}", commit) else "",
              "classification": "needs_review"}
    if row["RuleID"] != "sourcegraph-access-token" or not safe or start < 1:
        return result
    try:
        if mode == "dir":
            match = re.search(r"(?:^|/)blobs/([a-f0-9]{40})/[^/]+$", name)
            if not match:
                match = re.fullmatch(r"([a-f0-9]{40})/[^/]+", name)
            if not match:
                return result
            data = subprocess.check_output(["git","cat-file","blob",match[1]],stderr=subprocess.DEVNULL)
            result["blob_sha"] = match[1]
        else:
            if not result["commit"]:
                return result
            relative = name.removeprefix("/repo/")
            data = subprocess.check_output(["git","show",commit+":"+relative],stderr=subprocess.DEVNULL)
        lines = data.decode("utf-8").splitlines()
        source = "\n".join(lines[start-1:end])
        # Do not classify a prefixed token or ambiguous same-line match.
        candidates = re.findall(r"(?i)\b[a-f0-9]{40}\b", source)
        if len(candidates) != 1 or re.search(r"(?i)sgp_", source):
            return result
        value = candidates[0]
        obj = subprocess.check_output(["git","cat-file","-t",value],stderr=subprocess.DEVNULL).decode().strip()
        if obj in {"commit","tree","blob","tag"}:
            result["classification"] = "matches_existing_git_object"
            result["git_object_type"] = obj
    except (OSError, ValueError, UnicodeError, subprocess.CalledProcessError):
        pass
    return result

for mode in ("git", "dir"):
    code = int((tmp/"out"/f"{mode}.exit").read_text())
    item = {"exit_code": code, "status": "incomplete"}
    try:
        findings = json.loads((tmp/"out"/f"{mode}.json").read_text())
        if not isinstance(findings, list):
            raise ValueError("Invalid scanner report")
        item["finding_count"] = len(findings)
        item["rule_counts"] = dict(collections.Counter(
            row["RuleID"] for row in findings))
        item["locations"] = []
        for row in findings:
            location = locate(row, mode)
            review_key = reviewed_location(mode, row)
            location["disposition"] = "reviewed_false_positive" if review_key else "needs_review"
            if review_key:
                location["review_key"] = review_key
            item["locations"].append(location)
        if code == 0 and not findings:
            item["status"] = "pass"
        elif code == 42 and findings:
            item["status"] = "findings"
    except (OSError, ValueError, KeyError, TypeError):
        pass
    report["scans"][mode] = item
report["status"] = gate(report["scans"])
destination.write_text(json.dumps(report, indent=2) + "\n")
print("Native credential scan:", report["status"], {k:v["status"] for k,v in report["scans"].items()})
raise SystemExit(0 if report["status"] in {"pass", "pass_reviewed_false_positives"} else 1)
PY
