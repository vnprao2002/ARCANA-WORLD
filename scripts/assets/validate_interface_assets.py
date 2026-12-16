"""Validate production atlas linkage/localization; never infer visual runtime acceptance."""
from pathlib import Path
from PIL import Image
import csv, hashlib, json, re

root = Path(__file__).resolve().parents[2]
asset = root / 'src/main/resources/assets/arcanaworld'
image_path = asset / 'textures/gui/interface_widgets.png'
manifest = json.loads((asset / 'gui/interface_regions.json').read_text(encoding='utf-8'))
errors = []
with Image.open(image_path) as image:
    if image.size != (256, 256) or image.mode != 'RGBA':
        errors.append('Atlas must be 256x256 RGBA')
    for name, r in manifest['regions'].items():
        x, y, w, h, border = (r[k] for k in ('x', 'y', 'width', 'height', 'border'))
        if min(x, y, border) < 0 or min(w, h) <= 0 or x+w > 256 or y+h > 256 or border*2 >= min(w, h):
            errors.append('Invalid bounds/nine-slice '+name)
        if not image.crop((x, y, x+w, y+h)).getchannel('A').getbbox():
            errors.append('Empty sprite '+name)
    for scale in (2, 3, 4):
        with Image.open(root / f'docs/remake/gui-evidence/interface_atlas_{scale}x.png') as preview:
            if preview.tobytes() != image.resize((256*scale, 256*scale), Image.Resampling.NEAREST).tobytes():
                errors.append('Preview differs from nearest-neighbor atlas: '+str(scale))
java = (root / 'src/client/java/com/arcanaworld/client/gui/theme/InterfaceSprites.java').read_text(encoding='utf-8')
if set(re.findall(r'Map.entry\("([^"]+)"', java)) != set(manifest['regions']):
    errors.append('Java/JSON sprite names differ')
pack = root / 'src/main/resources/resourcepacks/interface_theme/assets/arcanaworld/lang'
languages = {locale: json.loads((pack / (locale+'.json')).read_text(encoding='utf-8')) for locale in ('en_us', 'vi_vn')}
if languages['en_us'].keys() != languages['vi_vn'].keys():
    errors.append('Locale keys differ')
for key, value in languages['en_us'].items():
    if re.findall(r'%\w', value) != re.findall(r'%\w', languages['vi_vn'].get(key, '')):
        errors.append('Locale placeholders differ: '+key)
    for locale in languages:
        original = root / f'src/main/resources/assets/arcanaworld/lang/{locale}.json'
        if key in json.loads(original.read_text(encoding='utf-8')):
            errors.append('Overlay replaces protected language key: '+key)
sources = '\n'.join(p.read_text(encoding='utf-8') for p in (root / 'src/client/java/com/arcanaworld/client/gui').rglob('*.java') if p.name in ('InterfaceClient.java', 'SkillLibraryPreviewScreen.java'))
for key in set(re.findall(r'"((?:interface|key|category)\.arcanaworld\.[a-z_]+)"', sources)):
    if key not in languages['en_us']:
        errors.append('Missing translation: '+key)
baseline = root / 'docs/remake/baselines/R0-2026-12-15-01/files.csv'
protected = [r for r in csv.DictReader(baseline.open(encoding='utf-8-sig')) if re.match(r'^(assets/|assets_archive/|assets_staging/|src/main/resources/(?:assets/|data/arcanaworld/skills/))', r['Path'])]
changed = [r['Path'] for r in protected if not (root/r['Path']).is_file() or hashlib.sha256((root/r['Path']).read_bytes()).hexdigest().lower() != r['SHA256'].lower()]
if changed:
    errors.append('Protected files changed: '+repr(changed))
result = dict(Scope='STATIC_RESOURCE_VALIDATION_ONLY', Errors=errors, SpriteCount=len(manifest['regions']), LocalizedKeys=len(languages['en_us']), ProtectedFiles=len(protected), ProtectedChanged=changed, AtlasSHA256=hashlib.sha256(image_path.read_bytes()).hexdigest(), Runtime='PENDING', Multiplayer='BLOCKED_OWNER_DEFERRED_EULA', FullR2Acceptance='PENDING')
(root/'docs/remake/gui-evidence/interface-validation.json').write_text(json.dumps(result, indent=2)+'\n', encoding='utf-8')
print(json.dumps(result, indent=2))
raise SystemExit(bool(errors))
