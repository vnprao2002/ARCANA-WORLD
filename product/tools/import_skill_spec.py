"""Generate the A1 skill definition from the current on-disk File03 example, not legacy JSON."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
source = ROOT / 'docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md'
text = source.read_text(encoding='utf-8')
section = text.split('### 3.4.', 1)[1].split('```json', 1)[1].split('```', 1)[0]
skill = json.loads(section)
assert skill['skill_id'] == 'arcanaworld:fire_spark_slash'
skill['school_id'] = skill.pop('school')
skill['cast_ticks'] = skill.pop('cast_time_ticks')
skill['parameter_status'] = 'STARTING_VALUE'
target = ROOT / 'product/src/main/resources/data/arcanaworld/skills/fire_spark_slash.json'
target.parent.mkdir(parents=True, exist_ok=True)
target.write_text(json.dumps(skill, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print('Generated', target)
