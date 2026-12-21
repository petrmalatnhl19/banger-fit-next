# Android provider runtime readiness (2026-12-21)

**PASS for local runner/result-verifier unit tests only; actual device tests NOT RUN.**

## Resource and budget gate

Local x86_64 environment rechecked after restart: prior diagnostic APK exists; no /dev/kvm, CPU virtualization flags not visible, adb unavailable. Android's [command-line docs](https://developer.android.com/studio/run/emulator-commandline) describe unaccelerated software emulation as unsupported and very slow. Do not spend resources on an uncertain software boot. Existing prior GitHub run 99 used system-images;android-35;google_apis_ps16k;x86_64 revision 5, successfully observed PAGE_SIZE=16384 and both compatibility properties. The user account's billing overview and Actions budget page were inspected read-only: included compute remained and Actions paid budget was zero with usage blocked; no billing settings changed. Recheck before dispatch; no current CI dispatch. Do not expose detailed account billing data in repository logs.

## Runtime automation

- run_probe.py verifies the expected reviewed APK digest and only permits an emulator-N serial. Before installation require ro.kernel.qemu=1, boot completed, x86_64, PAGE_SIZE=16384 and explicit linker/PM compatibility-disable properties. Reject existing probe package to avoid overwriting anything. Invoke only our synthetic instrumentation with timeouts and remove the freshly installed diagnostic package even on a reported probe failure.
- verify_runtime_result.py requires one explicit final successful instrumentation code and PASS, expected page size, provider and exact version series, rejecting duplicate/incomplete/failure markers. It checks the probe's output, not merely adb exit status. These checks complement the app-side checks; they do not prove a real test until actual emulator output exists.
- Local tests: 18/18 (8 mocked runner control-flow tests, 10 transcript validation tests). Includes wrong device, digest mismatch, six preflight failures, existing package, failed install, failure cleanup, missing/duplicate markers, wrong page size or versions and fake PASS. No adb call occurred during mocked tests.

## Next bounded step

Prepare reproducible source-to-APK build automation in the isolated study branch and integrate it with a manually dispatched, budget-gated existing CI workflow. Use pinned sources and verified inputs, a single x86_64 job with a hard timeout and official 16 KiB image, no production merge, no automatic push/schedule run and no secret or user data. Do not publish APK, private key or native binary. Recheck included allowance and zero paid budget immediately before dispatch; if unavailable, stop. The test only passes on actual verified runtime output. All other release gates remain open.
