"""Index complete document text for review. Automated indexing is not a completed semantic audit."""
from pathlib import Path
import csv, hashlib, json, re

ROOT=Path(__file__).resolve().parents[3]
OUT=ROOT/'docs/remake/reaudit-evidence'
sources=sorted((ROOT/'docs/integrated_rework').glob('*.md'))
sources += [ROOT/p for p in [
    'docs/vfx/VFX_ART_DIRECTION.md','docs/remake/GUI_DESIGN_SYSTEM.md',
    'docs/remake/REMAKE_ROADMAP.md','docs/remake/TECHNICAL_CONTRACT.md',
    'docs/remake/OWNER_BLOCKBENCH_TASKS.md','docs/remake/REMAKE_MASTER_INDEX.md',
    'docs/remake/REMAKE_ASSET_MASTER_MANIFEST.md','docs/remake/REMAKE_CONTENT_COMPLETION_MATRIX.md',
    'docs/remake/FIRST_PLAYABLE_CONTENT_MANIFEST.md','docs/remake/ONBOARDING_SPEC.md',
    'docs/remake/NETWORK_PROTOCOL_SPEC.md','docs/remake/PERSISTENCE_AND_RECOVERY_SPEC.md']]
clauses=[];inventory=[]
pattern=re.compile(r'art direction|silhouette|texture|animation|geometry|pixel|voxel|UV|pivot|render|VFX|HUD|GUI|Magitech|ngoại hình|kiến trúc|hình ảnh|âm thanh|màu sắc|mô hình',re.I)
for path in sources:
    data=path.read_bytes();lines=data.decode('utf-8-sig').splitlines();section=''
    inventory.append(dict(path=path.relative_to(ROOT).as_posix(),lines=len(lines),sha256=hashlib.sha256(data).hexdigest(),review='FULL_TEXT_INDEXED_NOT_EXHAUSTIVELY_SEMANTICALLY_REVIEWED'))
    for number,line in enumerate(lines,1):
        if line.startswith('#'):section=line.strip('# ')
        if pattern.search(line):clauses.append(dict(path=path.relative_to(ROOT).as_posix(),section=section,line=number,text=line))
OUT.mkdir(exist_ok=True)
with (OUT/'asset-design-clauses.csv').open('w',newline='',encoding='utf-8') as stream:
    writer=csv.DictWriter(stream,fieldnames=['path','section','line','text']);writer.writeheader();writer.writerows(clauses)
(OUT/'asset-document-inventory.json').write_text(json.dumps(inventory,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps(dict(documents=len(inventory),indexedLines=sum(r['lines'] for r in inventory),matchingClauses=len(clauses),semanticAudit='IN_PROGRESS'),indent=2))
