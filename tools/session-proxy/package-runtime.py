"""Rebuild the self-contained Windows service embedded in the Diadlo JAR."""
import argparse
import json
import subprocess
import sys
import hashlib
from pathlib import Path
import shutil
import zipfile

parser = argparse.ArgumentParser()
parser.add_argument('--node', default=shutil.which('node'))
options = parser.parse_args()
if not options.node:
    parser.error('Provide the Windows node.exe with --node')
base = Path(__file__).resolve().parent
node = Path(options.node).resolve()
license_path = node.parent / 'LICENSE'
if not license_path.exists():
    license_path = base / 'NODE-LICENSE.txt'
if not license_path.exists():
    parser.error('The matching Node.js LICENSE is required')
if not (base / 'node_modules/minecraft-protocol').exists():
    parser.error('Run npm ci in tools/session-proxy first')
subprocess.run([sys.executable, str(base / 'apply-protocol-patches.py')], check=True)
hidden_lock = base / 'node_modules/.package-lock.json'
if hidden_lock.exists():
    metadata = json.loads(hidden_lock.read_text(encoding='utf-8'))
    metadata['name'] = json.loads((base / 'package.json').read_text(encoding='utf-8'))['name']
    hidden_lock.write_text(json.dumps(metadata, indent=2) + '\n', encoding='utf-8')
out = base.parent.parent / 'src/main/resources/session-runtime'
out.mkdir(parents=True, exist_ok=True)
archive = out / 'windows-x64.zip'
with zipfile.ZipFile(archive, 'w', zipfile.ZIP_DEFLATED, compresslevel=1) as bundle:
    bundle.write(node, 'node.exe')
    bundle.write(license_path, 'NODE-LICENSE.txt')
    for name in ['proxy.js', 'integrated.js', 'package.json', 'package-lock.json']:
        bundle.write(base / name, name)
    for file in (base / 'node_modules').rglob('*'):
        if file.is_file() and '.bin' not in file.parts:
            bundle.write(file, file.relative_to(base).as_posix())
archive.with_suffix('.sha256').write_text(hashlib.sha256(archive.read_bytes()).hexdigest(), encoding='ascii')
print('Bundled Windows runtime:', archive.stat().st_size, 'bytes')
