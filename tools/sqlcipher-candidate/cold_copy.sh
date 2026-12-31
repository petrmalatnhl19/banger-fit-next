#!/usr/bin/env bash
# CI-only disposable emulator. Do not install on a user's device.
set -euo pipefail
test "${GITHUB_ACTIONS:-}" = true
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
pkg=cz.banger.fit.data.test
case_name=remoteCopyDeathPreservesPartialAndAllowsFreshRetry
class_name=cz.banger.fit.data.JournalFreshKeyRestoreCandidateTest
nonce=$(cat /proc/sys/kernel/random/uuid)
dir="no_backup/synthetic-integrated-$nonce"
report=build/reports/dependency-audit
apks=(core/data/build/outputs/apk/androidTest/debug/*.apk)
test "${#apks[@]}" -eq 1
test -f "${apks[0]}"
adb install -r -t "${apks[0]}"

run_copy_phase() {
    local phase=$1 file="$report/cold-copy-$1.txt"
    adb shell am instrument -w -r -e class "$class_name#$case_name" \
        -e copyPhase "$phase" -e copyNonce "$nonce" \
        "$pkg/androidx.test.runner.AndroidJUnitRunner" | tr -d '\r' | tee "$file"
    grep -Fxq "INSTRUMENTATION_STATUS: test=$case_name" "$file"
    grep -Fxq "INSTRUMENTATION_STATUS: numtests=1" "$file"
    grep -Fxq 'INSTRUMENTATION_STATUS_CODE: 0' "$file"
    grep -Fxq 'INSTRUMENTATION_CODE: -1' "$file"
    grep -Fq 'OK (1 test)' "$file"
}

run_copy_phase stage
adb shell am force-stop "$pkg"
processes=$(adb shell ps -A -o NAME | tr -d '\r')
test -n "$processes"
if grep -Eq '^cz\.banger\.fit\.data\.test(:.*)?$' <<<"$processes"; then
    echo "Test process still active" >&2
    exit 1
fi
writer=$(adb shell run-as "$pkg" cat "$dir/writer.pid" | tr -d '\r')
[[ "$writer" =~ ^[1-9][0-9]*$ ]]
run_copy_phase resume
echo "PASS: cold copy recovery after force-stop, original PID $writer" | tee "$report/cold-copy-result.txt"

# Exercise a separate reservation before any key or database exists.
case_name=reservationSurvivesRestart
class_name=cz.banger.fit.data.InitialReservationTest
nonce=$(cat /proc/sys/kernel/random/uuid)
run_reservation_phase() {
    local file="$report/reservation-$1.txt"
    adb shell am instrument -w -r -e class "$class_name#$case_name" \
        -e reservationPhase "$1" -e reservationNonce "$nonce" \
        "$pkg/androidx.test.runner.AndroidJUnitRunner" | tr -d '\r' | tee "$file"
    grep -Fxq "INSTRUMENTATION_STATUS: test=$case_name" "$file"
    grep -Fxq 'INSTRUMENTATION_STATUS: numtests=1' "$file"
    grep -Fxq 'INSTRUMENTATION_STATUS_CODE: 0' "$file"
    grep -Fxq 'INSTRUMENTATION_CODE: -1' "$file"
    grep -Fq 'OK (1 test)' "$file"
}
run_reservation_phase stage
adb shell am force-stop "$pkg"
processes=$(adb shell ps -A -o NAME | tr -d '\r')
test -n "$processes"
if grep -Eq '^cz\.banger\.fit\.data\.test(:.*)?$' <<<"$processes"; then
    echo "Reservation process still active" >&2
    exit 1
fi
adb shell run-as "$pkg" ls -d "no_backup/bf-reserve-$nonce/synthetic-one"
run_reservation_phase resume
echo "PASS: initial reservation on HOLD after force-stop" | tee "$report/reservation-result.txt"
