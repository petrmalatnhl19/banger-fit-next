"""Bounded synthetic logical manifest validation; not a production schema."""
import json
import re

MAX_BYTES = 4096
MAX_RECORDS = 16
ID = re.compile(r"synthetic-[1-9][0-9]{0,2}", re.ASCII)


class ManifestRejected(ValueError):
    pass


def _reject():
    raise ManifestRejected("manifest rejected")


def _unique_pairs(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            _reject()
        result[key] = value
    return result


def _bounded_depth(text):
    # Pre-parse depth bound; brackets within strings do not affect depth.
    depth = 0
    quoted = escaped = False
    for ch in text:
        if quoted:
            if escaped:
                escaped = False
            elif ch == "\\":
                escaped = True
            elif ch == '"':
                quoted = False
        elif ch == '"':
            quoted = True
        elif ch in "[{":
            depth += 1
            if depth > 3:
                _reject()
        elif ch in "]}":
            depth -= 1
            if depth < 0:
                _reject()
    if depth or quoted:
        _reject()


def validate(payload):
    """Return only fixture record count, not data. Call after full AEAD verification."""
    if type(payload) is not bytes or not 0 < len(payload) <= MAX_BYTES:
        _reject()
    try:
        text = payload.decode("utf-8", errors="strict")
        _bounded_depth(text)
        manifest = json.loads(text, object_pairs_hook=_unique_pairs,
                              parse_constant=lambda _: _reject())
    except (UnicodeError, ValueError, RecursionError):
        raise ManifestRejected("manifest rejected") from None
    if type(manifest) is not dict or set(manifest) != {"manifest", "records"}:
        _reject()
    if type(manifest["manifest"]) is not int or manifest["manifest"] != 1:
        _reject()
    records = manifest["records"]
    if type(records) is not list or len(records) > MAX_RECORDS:
        _reject()
    seen = set()
    for record in records:
        if type(record) is not dict or set(record) != {"id", "value"}:
            _reject()
        identifier = record["id"]
        if type(identifier) is not str or not ID.fullmatch(identifier) or identifier in seen:
            _reject()
        if record["value"] != "fixture":
            _reject()
        seen.add(identifier)
    return len(records)
