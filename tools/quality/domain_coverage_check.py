"""Validate measured JVM domain coverage and executed JUnit tests, not Android UI."""
import json
from pathlib import Path
import sys
import xml.etree.ElementTree as ET


def summarize(report, results):
    root = ET.parse(report).getroot()
    if root.tag != 'report' or not root.findall('sessioninfo'):
        raise ValueError('Missing JaCoCo execution session')
    packages = root.findall('package')
    if not packages or any(
        p.get('name') != 'cz/banger/fit/domain'
        and not p.get('name', '').startswith('cz/banger/fit/domain/')
        for p in packages
    ):
        raise ValueError('Unexpected or empty domain scope')
    counters = {}
    for typ in ('LINE', 'INSTRUCTION', 'BRANCH'):
        matches = root.findall(f"counter[@type='{typ}']")
        if not matches and typ == 'BRANCH':
            counters[typ] = {'covered': 0, 'total': 0, 'percent': None}
            continue
        if len(matches) != 1:
            raise ValueError(f'Missing or duplicate {typ} counter')
        covered = int(matches[0].attrib['covered'])
        missed = int(matches[0].attrib['missed'])
        if min(covered, missed) < 0:
            raise ValueError('Negative coverage counter')
        total = covered + missed
        if typ != 'BRANCH' and (not total or not covered):
            raise ValueError(f'No measured execution for {typ}')
        counters[typ] = {
            'covered': covered, 'total': total,
            'percent': round(100 * covered / total, 2) if total else None,
        }
    executed = 0
    for path in sorted(Path(results).glob('TEST-*.xml')):
        suite = ET.parse(path).getroot()
        if suite.tag != 'testsuite':
            raise ValueError('Unexpected JUnit report')
        tests = int(suite.attrib['tests'])
        skipped = int(suite.attrib['skipped'])
        if (min(tests, skipped) < 0 or skipped > tests
                or int(suite.attrib['failures']) or int(suite.attrib['errors'])):
            raise ValueError('Failed or invalid JUnit results')
        executed += tests - skipped
    if not executed:
        raise ValueError('No successful executed JVM tests')
    return {
        'scope': ':core:domain JVM production classes only',
        'tool': 'JaCoCo 0.8.15',
        'successful_tests': executed,
        'counters': counters,
    }


if __name__ == '__main__':
    print(json.dumps(summarize(sys.argv[1], sys.argv[2]), indent=2))
