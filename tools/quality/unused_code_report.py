"""Summarize R8 removal evidence, not recommendations to delete source."""
import json
from pathlib import Path
import sys


def summarize(path):
    groups = {}
    current = None
    member_section = False
    occurrences = 0
    for line in Path(path).read_text(encoding='utf-8').splitlines():
        if not line.strip():
            continue
        if line[0].isspace():
            if current is None or not member_section:
                raise ValueError('R8 member without member section')
            members = groups[current]['members']
            members.add(line.strip())
            continue
        header = line.rstrip()
        member_section = header.endswith(':')
        current = header.removesuffix(':')
        if not current or ':' in current or any(c.isspace() for c in current):
            raise ValueError('Invalid R8 class header')
        occurrences += 1
        group = groups.setdefault(current, {'whole_class': False, 'header_occurrences': 0, 'members': set()})
        group['header_occurrences'] += 1
        group['whole_class'] |= not member_section
    if not groups:
        raise ValueError('No R8 removal evidence')
    own = {k: {**v, 'members': sorted(v['members'])} for k, v in groups.items()
           if k.startswith('cz.banger.fit.')}
    return {
        'scope': 'isolated unsigned minified release only',
        'total_class_headers': len(groups),
        'header_occurrences': occurrences,
        'repeated_class_headers': occurrences - len(groups),
        'own_class_headers': len(own),
        'own_removals': own,
        'limitations': [
            'Repeated class headers from multiple optimization stages are aggregated; whole_class means observed at least once.',
            'R8 may remove inlined or optimized members, not only unused source.',
            'Does not identify unused Gradle declarations or all unreachable runtime paths.',
            'No source deletion is authorized by this report.',
        ],
    }


if __name__ == '__main__':
    print(json.dumps(summarize(sys.argv[1]), indent=2))
