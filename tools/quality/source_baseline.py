"""Dependency-free source size and exact fragment inventory; not an AST analysis."""
import argparse
from collections import defaultdict
import json
from pathlib import Path
import re

MODULE_ROOTS = ("app", "core", "feature")
WINDOW = 6


def inventory(root):
    root = Path(root)
    files = []
    windows = defaultdict(list)
    for folder in MODULE_ROOTS:
        for path in sorted((root / folder).rglob("*.kt")):
            rel = path.relative_to(root)
            if "build" in rel.parts or ".gradle" in rel.parts:
                continue
            if path.is_symlink():
                raise ValueError(f"Unexpected source symlink: {rel}")
            lines = path.read_text(encoding="utf-8").splitlines()
            kind = "production" if "main" in rel.parts else "test" if any(
                p in ("test", "androidTest") for p in rel.parts
            ) else "other"
            files.append({"path": rel.as_posix(), "kind": kind, "lines": len(lines),
                          "nonblank_lines": sum(bool(line.strip()) for line in lines)})
            # Preserve text within lines, including string literals; strip only edges.
            # Ignore empty and punctuation-only lines. This is a conservative heuristic:
            # multiline comments/strings and semantic clones need manual analysis.
            significant = [(i, s.strip()) for i, s in enumerate(lines, 1)
                           if s.strip() and not s.lstrip().startswith(
                               ("package ", "import ", "//", "/*", "*"))
                           and re.search(r"\w", s)]
            for start in range(len(significant) - WINDOW + 1):
                block = significant[start:start + WINDOW]
                windows[tuple(s for _, s in block)].append(
                    {"path": rel.as_posix(), "line": block[0][0]}
                )
    if not files:
        raise ValueError("No Kotlin sources found")
    candidates = [hits for hits in windows.values()
                  if len({h["path"] for h in hits}) > 1]
    return {"schema": 1, "window_significant_lines": WINDOW, "files": files,
            "totals": {kind: {"files": sum(f["kind"] == kind for f in files),
                             "lines": sum(f["lines"] for f in files if f["kind"] == kind)}
                       for kind in ("production", "test", "other")},
            "cross_file_exact_fragment_candidates": candidates}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[2])
    args = parser.parse_args()
    print(json.dumps(inventory(args.root), indent=2))
