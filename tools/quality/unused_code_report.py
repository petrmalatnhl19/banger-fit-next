"""Summarize R8 removal evidence, not recommendations to delete source."""
import json
from pathlib import Path
import sys


def summarize(path):
    groups = {}
    current = None
    for line in Path(path).read_text(encoding='utf-8').splitlines():
        if not line.strip():
            continue
        if line[0].isspace():
            if current is None:
                raise ValueError('R8 member without class header')
            groups[current]['members'].append(line.strip())
            continue
        current = line.rstrip(':').strip()
        if not current or current in groups:
            raise ValueError('Invalid or duplicate R8 class header')
        groups[current] = {'whole_class': not line.endswith(':'), 'members': []}
    if not groups:
        raise ValueError('No R8 removal evidence')
    own = {k: v for k, v in groups.items() if k.startswith('cz.banger.fit.')}
    return {
        'scope': 'isolated unsigned minified release only',
        'total_class_headers': len(groups),
        'own_class_headers': len(own),
        'own_removals': own,
        'limitations': [
            'R8 may remove inlined or optimized members, not only unused source.',
            'Does not identify unused Gradle declarations or all unreachable runtime paths.',
            'No source deletion is authorized by this report.',
        ],
    }


if __name__ == '__main__':
    print(json.dumps(summarize(sys.argv[1]), indent=2))
