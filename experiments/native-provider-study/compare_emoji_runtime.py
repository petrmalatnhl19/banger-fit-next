"""Compare javap listings for pinned Emoji2 and a candidate runtime. No class execution."""
import difflib
import hashlib
import io
import json
from pathlib import Path
import re
import subprocess
import sys
import zipfile

HERE = Path(__file__).parent
ORIGINAL = "com/google/flatbuffers/"
MOVED = "androidx/emoji2/text/flatbuffer/"


def digest(blob):
    return hashlib.sha256(blob).hexdigest()


def classes(path, prefix):
    with zipfile.ZipFile(path) as jar:
        names = [name for name in jar.namelist() if name.endswith(".class")]
    if len(set(names)) != len(names) or not names:
        raise ValueError("Missing or repeated class")
    if any(not re.fullmatch(prefix + r"[A-Za-z0-9_$]+\.class", name) for name in names):
        raise ValueError("Unexpected class path")
    return {name[len(prefix):-6] for name in names}


def normalize_code(block):
    """Use instruction indices, preserving the target of each branch."""
    lines = block.splitlines()
    instruction = re.compile(r"^\s*(\d+):\s+([a-z][a-z0-9_]*)(.*)$")
    offsets = {m[1]: i for i, m in enumerate(filter(None, map(instruction.match, lines)))}
    result = []
    for line in lines:
        match = instruction.match(line)
        if match:
            pc, opcode, operand = match.groups()
            operand = operand.strip()
            if opcode.startswith("if") or opcode in {"goto", "goto_w", "jsr", "jsr_w"}:
                operand = str(offsets[operand])
            if opcode == "ldc_w":
                opcode = "ldc"
            line = f"{offsets[pc]}: {opcode} {operand}"
        else:
            case = re.fullmatch(r"\s*(default|-?\d+):\s+(\d+)", line)
            if case:
                line = f"{case[1]}: {offsets[case[2]]}"
            handler = re.fullmatch(r"\s*(\d+)\s+(\d+)\s+(\d+)\s+(Class .*|any)", line)
            if handler:
                line = " ".join(str(offsets[handler[i]]) for i in (1, 2, 3)) + " " + handler[4]
        result.append(line)
    return "\n".join(result)


def listing(path, prefix, names):
    targets = [prefix.replace("/", ".") + name for name in sorted(names)]
    raw = subprocess.check_output(["javap", "-classpath", str(path), "-p", "-s", "-c",
                                   "-constants", *targets], timeout=60, text=True)
    raw = raw.replace(MOVED, ORIGINAL).replace(MOVED.replace("/", "."), ORIGINAL.replace("/", "."))
    sections = re.split(r'(?m)^Compiled from "[^"]+"\n', raw)
    if len(sections) != len(names) + 1 or sections[0].strip():
        raise ValueError("Unexpected javap sections")
    result = {}
    for name, section in zip(sorted(names), sections[1:]):
        if "com.google.flatbuffers." + name not in section.splitlines()[0]:
            raise ValueError("Unexpected javap identity")
        # Remove constant pool indices only where javap supplies a symbolic comment.
        section = re.sub(r"#\d+(, +\d+)?[ \t]+//", r"#\1 //", section)
        result[name] = "\n    Code:\n".join(
            normalize_code(block) for block in section.split("\n    Code:\n"))
    return result


def compare(aar, reference, nested):
    evidence = json.loads((HERE / "run184-emoji2-evidence.json").read_text())
    if digest(reference.read_bytes()) != "3f8c088b4dd04a9858721f2e162508c94db0dd86f961e306ee63ef2eda871bf7":
        raise ValueError("Unexpected FlatBuffers reference")
    content = aar.read_bytes()
    if digest(content) != evidence["outer_sha256"]:
        raise ValueError("Unexpected Emoji2 AAR")
    with zipfile.ZipFile(io.BytesIO(content)) as outer:
        blob = outer.read(evidence["nested_path"])
    if digest(blob) != evidence["nested_sha256"]:
        raise ValueError("Unexpected nested JAR")
    with nested.open("xb") as stream:
        stream.write(blob)
    left, right = classes(nested, MOVED), classes(reference, ORIGINAL)
    common = left & right
    if not common:
        raise ValueError("No matching classes")
    a, b = listing(nested, MOVED, common), listing(reference, ORIGINAL, common)
    for n in sorted(common):
        if a[n] != b[n]:
            delta = difflib.unified_diff(a[n].splitlines(), b[n].splitlines(), n, n, n=0)
            print("Example difference:", "\\n".join(list(delta)[:9]))
            break
    return {"reference_sha256": digest(reference.read_bytes()), "nested_sha256": digest(blob),
            "nested_only": sorted(left - right), "reference_only": sorted(right - left),
            "same_listing": sorted(n for n in common if a[n] == b[n]),
            "different_listing": sorted(n for n in common if a[n] != b[n]),
            "scope": "normalized javap comparison only", "production": "HOLD"}


if __name__ == "__main__":
    print(json.dumps(compare(*map(Path, sys.argv[1:])), sort_keys=True))
