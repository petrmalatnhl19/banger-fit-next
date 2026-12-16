"""Conservative static foundation gates; not a parser or security audit."""
import json
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2]
POLICY = json.loads((ROOT / 'tools/quality/policy.json').read_text())

def check_graph(graph, allowed):
    errors = []
    for node, targets in graph.items():
        for target in targets:
            if target not in allowed.get(node, []):
                errors.append(f'Forbidden dependency: {node} -> {target}')
    def visit(node, path):
        if node in path:
            errors.append('Cycle: ' + ' -> '.join(path + [node]))
            return
        for target in graph.get(node, []):
            visit(target, path + [node])
    for node in graph:
        visit(node, [])
    return errors

def check_size(path, source):
    errors = []
    limit = POLICY['limits'].get(Path(path).suffix)
    if limit and len(source.splitlines()) > limit:
        errors.append(f'{path}: line limit {limit}')
    if Path(path).suffix == '.kt' and '@Composable' in source and len(source.splitlines()) > 250:
        errors.append(f'{path}: Compose file review limit 250')
    if Path(path).suffix in ('.kt', '.kts') and len(source) > POLICY['kotlin_chars']:
        errors.append(f'{path}: character limit')
    return errors

def inspect(root):
    errors = []
    settings = (root / 'settings.gradle.kts').read_text()
    included = set(re.findall(r'"(:[a-z][a-z:]+)"', settings))
    allowed = POLICY['modules']
    if included != set(allowed):
        errors.append('Settings modules differ from architecture policy')
    graph = {}
    for module in included:
        path = root / module[1:].replace(':', '/') / 'build.gradle.kts'
        if not path.is_file():
            errors.append(f'Missing module: {module}')
            continue
        graph[module] = re.findall(r'project\("([^"]+)"\)', path.read_text())
    errors.extend(check_graph(graph, allowed))
    seen = {}
    for folder in ('app', 'core', 'feature'):
        for path in (root / folder).rglob('*'):
            if not path.is_file() or 'build' in path.parts or path.suffix not in POLICY['limits']:
                continue
            source = path.read_text()
            errors.extend(check_size(path.relative_to(root), source))
            if path.suffix == '.kt' and len(source.splitlines()) >= 12:
                normalized = re.sub(r'\s+', '', source)
                if normalized in seen:
                    errors.append(f'Duplicate source: {path} and {seen[normalized]}')
                seen[normalized] = path
            if folder == 'core' and 'domain' in path.parts and path.suffix == '.kt':
                if re.search(r'^import (android|androidx)\.', source, re.M):
                    errors.append(f'Android import in domain: {path}')
    manifest = ET.parse(root / 'app/src/main/AndroidManifest.xml').getroot()
    if manifest.findall('uses-permission'):
        errors.append('Foundation manifest must not request permissions')
    app = manifest.find('application')
    ns = '{http://schemas.android.com/apk/res/android}'
    if app is None or app.get(ns+'allowBackup') != 'false' or app.get(ns+'usesCleartextTraffic') != 'false':
        errors.append('Manifest privacy defaults missing')
    for path in root.rglob('*'):
        if path.is_file() and not any(p in ('.git','build','.gradle','__pycache__') for p in path.parts):
            if path.suffix in ('.jks','.keystore','.p12','.apk','.aab','.db','.sqlite') or path.name in ('.env','local.properties'):
                errors.append(f'Forbidden binary/secret file: {path}')
    return errors

if __name__ == '__main__':
    failures = inspect(ROOT)
    for failure in failures:
        print(failure)
    print(f'Foundation static checks: {"FAIL" if failures else "PASS"} ({len(failures)} errors)')
    sys.exit(bool(failures))
