# Native provider experiment — pre-build flag guard

This isolated study branch is non-production. No Gradle dependency, vendor binary, workflow, application data or shipping configuration is modified. No automated job is dispatched by this experiment. Production HOLD is unchanged.

## Input and local tests

The pinned vendor input is [Android.mk at 3645fc3dd799365fffa611a16132887f479a0631](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/jni/sqlcipher/Android.mk). Git blob SHA-1 b29b721abb9469dcd3b686cb7617fda3e3541dc3 matched the content retrieved from GitHub; independently computed SHA-256 f081199ea297c67b30661c3bcacdc95f277b262da34af0b2611c7fbd2f994fec. The upstream file is not copied into this repository.

Retrieve this exact upstream file through a verified source channel before running the guard. Use its pathname as the argument:

```sh
python3 experiments/native-provider-study/verify_provider_flags.py /path/to/Android.mk > /tmp/proposed-flags.txt
python3 experiments/native-provider-study/verify_provider_flags.py /path/to/Android.mk --candidate-file /tmp/proposed-flags.txt
BANGER_VENDOR_ANDROID_MK=/path/to/Android.mk python3 -m unittest discover -s experiments/native-provider-study -v
```

The guard validates exact file identity, extracts the 30 default defines, rejects unexpected or repeated tokens and permits precisely one provider macro substitution while preserving the other 29 defines and order. The result is plain data; the guard never invokes a compiler or evaluates the supplied flags as shell commands. Release NDEBUG and ELF linker flags are separate vendor makefile settings and still require actual build review.

**Actual verification on 2026-12-21:** Python 3.12.16; 12/12 local unit tests passed using the retrieved pinned upstream file; all 30 single-flag deletion cases were rejected in one parameterized test. CLI generation and verification succeeded. Existing Android run 99 baseline remains 128/128 for its original configuration only; these local guard tests are separate, not a new Android run.

## Next gate

The exact OpenSSL 3.5.10 source archive and detached signature have now been independently verified (see [source verification](source-verification.md)); the offline authentication guard passed 7 local tests. Before compiling: recheck current advisories, run both guards on exact build inputs, and confirm available SDK/NDK and no-cost execution resources. Then reproduce the provider-only flags in the actual native build graph, first for an isolated x86_64 synthetic candidate. This pre-build check does not prove a linked provider, binary compatibility, or Android runtime safety. No build was launched. See [feasibility assessment](../../docs/audits/07d/openssl-source-feasibility.md) and [provider decision](../../docs/architecture/07D4_NATIVE_PROVIDER_DECISION.md).
