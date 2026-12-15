"""Scoped governance checks; a pass is not exhaustive design or full content acceptance."""
from pathlib import Path
import csv,hashlib,json,re,zipfile,subprocess

root=Path(__file__).resolve().parents[3];out=root/'docs/remake/reaudit-evidence'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
errors=[]
docs=root/'docs/integrated_rework'
for p in docs.glob('*.md'):
    mirror=root/'docs'/p.name
    if not mirror.exists() or p.read_bytes()!=mirror.read_bytes():errors.append('Mirror mismatch '+p.name)
for p in (docs/'schemas').glob('*.json'):
    mirror=root/'docs/schemas'/p.name
    if not mirror.exists() or p.read_bytes()!=mirror.read_bytes():errors.append('Schema mismatch '+p.name)
required=['REMAKE_MASTER_INDEX.md','REMAKE_DOCUMENT_CONFLICT_REGISTER.md','R0_R2_REAUDIT_REPORT.md','REMAKE_CONTENT_COMPLETION_MATRIX.md','REMAKE_ASSET_MASTER_MANIFEST.md','OWNER_BLOCKBENCH_TASKS.md','NAMING_AND_PROJECT_STRUCTURE_STANDARD.md','TECHNICAL_CONTRACT.md','REMAKE_ROADMAP.md','PLAYER_STATE_SPEC.md','NETWORK_PROTOCOL_SPEC.md','PERSISTENCE_AND_RECOVERY_SPEC.md','SKILL_EXECUTION_SPEC.md','RUNTIME_VALIDATION_RUNBOOK.md']
for name in required:
    if not (root/'docs/remake'/name).exists():errors.append('Missing '+name)
matrix=list(csv.DictReader((out/'content-completion.csv').open(encoding='utf-8')))
for category,count in {'school':17,'active_skill':68,'passive':17,'item':216,'infusion':38,'entity':12,'perk':36,'biome':9}.items():
    actual=[r['ID'] for r in matrix if r['Category']==category]
    if len(actual)!=count or len(set(actual))!=count:errors.append(f'{category}: expected{count}, got{len(actual)}')
for category,count in [('weapon',28),('tool',17),('machine_upgrade_module',5),('functional_block_item',19)]:
    if sum(r['Category']=='item' and r['Subtype']==category for r in matrix)!=count:errors.append('Subtype mismatch '+category)
for r in matrix:
    if any(not r.get(k) for k in ['Design','Registry','Data','Gameplay','Asset','Integration','Test','Acceptance','Source']):errors.append('Missing independent state '+r['ID'])
    if r['Acceptance']=='FULL_ACCEPTANCE':errors.append('Unexpected unproven full acceptance '+r['ID'])
catalog=json.loads((root/'src/main/resources/infusion_catalog.json').read_text(encoding='utf-8'))
spec=(docs/'04_WEAPONS_TOOLS_FORGING_ENCHANTING.md').read_text(encoding='utf-8')
ids=re.findall(r'^\| \*\*[A-G]\d\*\* \| `([a-z0-9_]+)`',spec,re.M)
if {r['id'] for r in catalog}!={'arcanaworld:'+id for id in ids}:errors.append('Infusion source/runtime identity mismatch')
for r in catalog:
    if not all(r.get(k) for k in ['catalyst','effect','limits','test_requirement']):errors.append('Missing infusion metadata '+r['id'])
for p in (root/'src').rglob('*.java'):
    if re.search(r'(?:^R[0-9]|Phase\d)',p.stem):errors.append('Phase-named Java '+str(p))
    if 'com.arcanaworld.remake' in p.read_text(encoding='utf-8'):errors.append('Temporary runtime package '+str(p))
if (root/'src/main/resources/arcanaworld-r2-identities.json').exists():errors.append('Phase-named resource remains')
# Protect both original asset roots AND production assets; historical 1111 count excluded production assets.
baseline=root/'docs/remake/baselines/R0-2026-12-15-01'
files=list(csv.DictReader((baseline/'files.csv').open(encoding='utf-8-sig')))
protected=[r for r in files if re.match(r'^(assets/|assets_archive/|assets_staging/|src/main/resources/(?:assets/|data/arcanaworld/skills/))',r['Path'])]
changed=[]
for r in protected:
    p=root/r['Path']
    if not p.is_file() or sha(p).lower()!=r['SHA256'].lower():changed.append(r['Path'])
if changed:errors.append('Protected modifications: '+repr(changed))
zipfilePath=baseline/'baseline.zip';zip_verified=False
if zipfilePath.exists():
    expected={r['Path']:r['SHA256'].lower() for r in files}
    with zipfile.ZipFile(zipfilePath) as z:
        members=[n for n in z.namelist() if not n.endswith('/')]
        zip_verified=len(members)==len(expected) and all(hashlib.sha256(z.read(n)).hexdigest()==expected.get(n.replace('\\','/')) for n in members)
    if not zip_verified:errors.append('Baseline ZIP hash/member mismatch')
else:errors.append('Local baseline ZIP missing')
original=root/'docs/remake/REMAKE_PLAN_R0_R9_ORIGINAL.md';download=Path('C:/Users/User/Downloads/REMAKE_PLAN_R0_R9.md')
if download.exists() and original.read_bytes()!=download.read_bytes():errors.append('Original roadmap was modified')
report=dict(Checks='SCOPED_GOVERNANCE_NOT_FULL_ACCEPTANCE',Errors=errors,ProtectedFiles=len(protected),ProtectedChanged=changed,BaselineFiles=len(files),BaselineZipMembersVerified=zip_verified,BaselineZipSHA256=sha(zipfilePath) if zipfilePath.exists() else None,OriginalRoadmapSHA256=sha(original),Mirrors=16,FullR2Acceptance=False)
(out/'governance-validation.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps(report,ensure_ascii=False,indent=2));raise SystemExit(bool(errors))
