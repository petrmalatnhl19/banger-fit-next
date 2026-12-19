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
python3 - "$tmp" "$root/build/reports/history-security/summary.json" <<'PY'
import collections, json, pathlib, sys
tmp, destination = map(pathlib.Path, sys.argv[1:])
report = {"schema": 1, "scope": json.loads((tmp/"scope.json").read_text()),
          "scanner": "gitleaks v8.30.1 pinned OCI digest", "scans": {}}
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
        if code == 0 and not findings:
            item["status"] = "pass"
        elif code == 42 and findings:
            item["status"] = "findings"
    except (OSError, ValueError, KeyError, TypeError):
        pass
    report["scans"][mode] = item
report["status"] = "pass" if all(x["status"] == "pass" for x in report["scans"].values()) else "blocked"
destination.write_text(json.dumps(report, indent=2) + "\n")
print("Native credential scan:", report["status"], {k:v["status"] for k,v in report["scans"].items()})
raise SystemExit(0 if report["status"] == "pass" else 1)
PY
