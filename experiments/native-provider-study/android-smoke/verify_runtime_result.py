"""Fail-closed verifier for the isolated Android instrumentation result."""
from __future__ import annotations

import argparse
from pathlib import Path
import re
import sys

EXPECTED = {
    "result": "PASS",
    "page_size": "16384",
    "provider": "openssl",
}


def verify(transcript: str) -> dict[str, str]:
    fields: dict[str, str] = {}
    codes: list[str] = []
    for line in transcript.splitlines():
        if line.startswith(("INSTRUMENTATION_FAILED", "INSTRUMENTATION_ABORTED")):
            raise ValueError("Instrumentation did not complete successfully")
        if line.startswith("INSTRUMENTATION_RESULT: "):
            key, sep, value = line.removeprefix("INSTRUMENTATION_RESULT: ").partition("=")
            if not sep or not key or key in fields:
                raise ValueError("Malformed or duplicate result field")
            fields[key] = value.strip()
        elif line.startswith("INSTRUMENTATION_CODE: "):
            codes.append(line.removeprefix("INSTRUMENTATION_CODE: ").strip())
    if codes != ["-1"]:
        raise ValueError("Expected exactly one successful final instrumentation code")
    if any(fields.get(key) != value for key, value in EXPECTED.items()):
        raise ValueError("Missing or unexpected runtime result, page size or provider")
    if not re.fullmatch(r"OpenSSL 3\.5\.10(?:\s+.+)?", fields.get("provider_version", "")):
        raise ValueError("Unexpected OpenSSL runtime version")
    if not re.fullmatch(r"4\.22\.0(?:\s+.+)?", fields.get("cipher_version", "")):
        raise ValueError("Unexpected SQLCipher runtime version")
    if "error_class" in fields or "stage" in fields:
        raise ValueError("Probe reported a failure stage")
    return {key: fields[key] for key in (*EXPECTED, "provider_version", "cipher_version")}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("transcript", type=Path)
    args = parser.parse_args()
    try:
        verify(args.transcript.read_text(encoding="utf-8"))
    except (OSError, UnicodeError, ValueError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        return 1
    print("PASS: verified Android 16 KiB runtime, provider, versions and probe result")
    return 0


if __name__ == "__main__":
    sys.exit(main())
