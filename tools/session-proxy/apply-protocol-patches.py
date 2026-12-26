from pathlib import Path
import shutil
import json
base = Path(__file__).resolve().parent
installed = json.loads((base / 'node_modules/minecraft-protocol/package.json').read_text(encoding='utf-8'))
if installed['version'] != '1.68.0':
    raise SystemExit('Protocol patches require minecraft-protocol 1.68.0 from package-lock.json')
for relative in ['src/datatypes/compiler-minecraft.js', 'src/datatypes/minecraft.js', 'src/transforms/serializer.js']:
    target = base / 'node_modules/minecraft-protocol' / relative
    if not target.is_file():
        raise SystemExit('Install locked dependencies with npm ci first')
    shutil.copyfile(base / 'protocol-patches' / target.name, target)
