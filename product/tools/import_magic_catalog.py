"""Import the full current File03 tables. No Git, old implementation or invented values."""
from pathlib import Path
import hashlib
import json
import re

ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT / 'docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md'
text = SOURCE.read_text(encoding='utf-8')
schools = []
for match in re.finditer(r'^#### \d+\. .*?\(`arcanaworld:(\w+)`\).*?Passive: `(\w+)`', text, re.M):
    school, passive = match.groups()
    body = text[match.end():].split('\n#### ', 1)[0].split('\n## ', 1)[0]
    rows = {}
    for line in body.splitlines():
        if line.startswith('| **'):
            cells = [cell.strip() for cell in line.strip('|').split('|')]
            if len(cells) == 5:
                rows[cells[0]] = cells[1:]
    keys = ['**Skill ID & Tên**', '**Role & Cast**', '**Cast · Mana · CD**', '**Range & Hitbox**', '**Base Damage**', '**Effect & Limit**']
    if any(key not in rows for key in keys):
        raise ValueError(f'Incomplete current table: {school}')
    tier = 1 if len(schools) < 5 else 2 if len(schools) < 10 else 3 if len(schools) < 14 else 4
    architecture = 'ALWAYS' if school in ('fire', 'wind', 'poison', 'spatial') else 'STANCE' if school in ('metal', 'shadow', 'sound', 'gravity') else 'ACCUMULATION' if school in ('lightning', 'chrono', 'chaos') else 'CONDITIONAL'
    skills = []
    for i in range(4):
        identity = re.search(r'`(\w+)`', rows[keys[0]][i]).group(1)
        name = re.search(r'\*\*(.+?)\*\*', rows[keys[0]][i]).group(1)
        cast, mana, cooldown = re.fullmatch(r'`(\d+) ticks` · `(\d+) Mana` · `([\d.]+)s`', rows[keys[2]][i]).groups()
        cooldown_ticks = round(float(cooldown) * 20)
        if abs(cooldown_ticks - float(cooldown) * 20) > 1e-8:
            raise ValueError(f'Non-integral cooldown: {identity}')
        archetypes = [int(n) for n in re.findall(r'(\d{2})(?=[. +`])', rows[keys[1]][i])]
        if not archetypes:
            raise ValueError(f'Missing archetype: {identity}')
        skills.append(dict(id='arcanaworld:' + identity, name_vi=name, slot=i+1,
            cast_ticks=int(cast), mana_cost=int(mana), cooldown_ticks=cooldown_ticks,
            archetypes=archetypes, role_spec=rows[keys[1]][i], geometry_spec=rows[keys[3]][i],
            damage_spec=rows[keys[4]][i], behavior_spec=rows[keys[5]][i]))
    schools.append(dict(id='arcanaworld:' + school, tier=tier, passive_id='arcanaworld:' + passive,
        passive_architecture=architecture, skills=skills))
if len(schools) != 17 or sum(len(s['skills']) for s in schools) != 68:
    raise ValueError('Full current catalog required; no sample publication')
all_ids = [skill['id'] for school in schools for skill in school['skills']]
if len(set(all_ids)) != 68:
    raise ValueError('Duplicate skill ID')
output = ROOT / 'product/src/main/resources/data/arcanaworld/magic/catalog.json'
output.parent.mkdir(parents=True, exist_ok=True)
output.write_text(json.dumps(dict(format_version=1, source='docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md',
    source_sha256=hashlib.sha256(SOURCE.read_bytes()).hexdigest(), schools=schools), ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
print('Imported full current catalog: 17 schools / 68 skills / 17 passive identities. Behavior implementation tracked separately.')
# Technical damage-type identities follow the existing File03 fire_magic convention.
# Do not overwrite existing definitions/tags: they may contain authored behavior.
for school in schools:
    key=school['id'].split(':')[1]+'_magic'
    path=ROOT/'product/src/main/resources/data/arcanaworld/damage_type'/f'{key}.json'
    if not path.exists():
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text(json.dumps(dict(message_id='arcanaworld.'+key,scaling='never',exhaustion=0),indent=2)+'\n',encoding='utf-8')
