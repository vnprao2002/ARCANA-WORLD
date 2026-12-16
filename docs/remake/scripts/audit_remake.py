"""Read complete local documents/catalogs; emit evidence and conservative per-ID manifests.
No gameplay or protected-resource mutation. Stdlib only. Never infer acceptance from existence.
"""
from pathlib import Path
import csv, hashlib, json, re, struct, unicodedata, collections, subprocess, os

ROOT = Path(__file__).resolve().parents[3]
DOC = ROOT / 'docs/integrated_rework'
OUT = ROOT / 'docs/remake/reaudit-evidence'
OUT.mkdir(exist_ok=True)
texts = {p: p.read_text(encoding='utf-8-sig') for p in (ROOT/'docs').rglob('*.md')}

def relative(p): return p.relative_to(ROOT).as_posix()
def digest(p): return hashlib.sha256(p.read_bytes()).hexdigest()
def write_csv(name, rows):
    if not rows: return
    with (OUT/name).open('w',encoding='utf-8',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
def spec(prefix): return next(DOC.glob(prefix+'*.md'))
def rows(prefix,start,end):
    active=False
    for i,line in enumerate(texts[spec(prefix)].splitlines(),1):
        if line.startswith(start): active=True;continue
        if active and end and line.startswith(end): break
        if active and line.startswith('|'):
            yield i,[c.strip() for c in line.strip('|').split('|')],line
def ids(cell): return re.findall(r'`((?:arcanaworld:)?[a-z][a-z0-9_./]*)`',cell)
def ns(value): return value if ':' in value else 'arcanaworld:'+value
def source(prefix,line): return relative(spec(prefix))+':'+str(line)

# Complete byte/text inventory, not a claim of complete machine-understood semantics.
inventory=[]
for p,t in sorted(texts.items()):
    role='REFERENCE_ONLY'
    if p.parent==DOC: role='HISTORICAL_AUDIT_NOT_RUNTIME_AUTHORITY' if p.name in ['DOCUMENT_AUDIT.md','DOCUMENT_VALIDATION_REPORT.md'] else 'AUTHORITATIVE_DOMAIN_WITH_OWNER_OVERRIDES'
    elif p.parent==ROOT/'docs' and (DOC/p.name).exists():role='MIRROR_NOT_SECOND_AUTHORITY'
    elif 'implementation_plan' in p.parts:role='SUPERSEDED_FOR_REMAKE_CONTROL_REFERENCE_CONTENT_ONLY'
    elif 'remake' in p.parts:role='HISTORICAL_EVIDENCE_OR_SCOPED_TECHNICAL_CONTRACT'
    if p.parent==ROOT/'docs/remake' and p.name in ['TECHNICAL_CONTRACT.md','PLAYER_STATE_SPEC.md','NETWORK_PROTOCOL_SPEC.md','PERSISTENCE_AND_RECOVERY_SPEC.md','SKILL_EXECUTION_SPEC.md','NAMING_AND_PROJECT_STRUCTURE_STANDARD.md']:role='CURRENT_FUNCTIONAL_TECHNICAL_SPEC'
    if p.name=='REMAKE_ROADMAP.md':role='CURRENT_MANAGEMENT_MAP_WITH_SCOPED_OWNER_OVERRIDES'
    inventory.append(dict(Path=relative(p),SHA256=digest(p),NormalizedSHA256=hashlib.sha256(unicodedata.normalize('NFC',t.replace('\r\n','\n')).encode()).hexdigest(),Lines=len(t.splitlines()),Role=role))
write_csv('document-inventory.csv',inventory)
pairs=[]
for p in sorted(DOC.glob('*.md')):
    mirror=ROOT/'docs'/p.name
    a=texts[p];b=texts.get(mirror,'')
    pairs.append(dict(Canonical=relative(p),Mirror=relative(mirror),SHA256=digest(p),MirrorSHA256=digest(mirror) if mirror.exists() else 'MISSING',ByteEqual=mirror.exists() and p.read_bytes()==mirror.read_bytes(),NormalizedTextEqual=unicodedata.normalize('NFC',a)==unicodedata.normalize('NFC',b),SemanticDifference='NONE_IDENTICAL_TEXT' if a==b else 'MANUAL_REVIEW_REQUIRED'))
write_csv('mirror-comparison.csv',pairs)

content={}
def add(kind,id,src,phase,**extra):
    id=ns(id) if not id.startswith('SPEC:') else id
    key=(kind,id)
    if key in content:return content[key]
    row=dict(Category=kind,ID=id,Source=src,Phase=phase,Design='SPEC_DEFINED_NOT_ALL_FIELDS_RECONCILED',Registry='NOT_REGISTERED_R2',Data='NOT_IMPLEMENTED_R2',Gameplay='NOT_IMPLEMENTED_R2',Asset='NOT_AUDITED_PER_FILE_YET',Integration='NOT_INTEGRATED_R2',Test='NOT_RUN_PER_ID',Acceptance='NOT_ACCEPTED',LegacyReference='')
    row.update(extra);content[key]=row;return row

# Catalog identity is separate from execution acceptance.
definitions=[]
for p in sorted((ROOT/'src/main/resources/data/arcanaworld/skills').rglob('*.json')):
    definitions.append((p,json.loads(p.read_text(encoding='utf-8'))))
schools={}
for p,d in definitions:
    school=ns(d['school_id']);schools[school]=True
    slice_ids={'fire_spark_slash','water_jet_needle','earth_bulwark_wall','wind_slipstream_dash','fire_meteor_cataclysm'}
    add('active_skill',d['skill_id'],relative(p),'R4/R5' if d['skill_id'].split(':')[-1] in slice_ids else 'R6',Registry='R2_CATALOG_VALIDATED',Data='LEGACY_JSON_IDENTITY_ONLY',Gameplay='UNMAPPED',Integration='REJECTS_UNMAPPED',Test='CATALOG_TEST_ONLY')
for school in sorted(schools): add('school',school,source('03',146),'R2/R3/R6',Registry='R2_CATALOG_VALIDATED',Data='R2_DEFINITION',Gameplay='FRAMEWORK_ONLY',Test='CATALOG_TEST_ONLY')
for i,c,l in rows('03','## 4.','## 5.'):
    if len(c)>2:
        names=ids(c[2])
        if names:
            sample=names[0] in {'fire_ember_affinity','gravity_polarity','ice_frost_reaction','lightning_voltage_reservoir'}
            add('passive',names[0],source('03',i),'R2/R6',Registry='R2_CATALOG_VALIDATED',Data='STARTUP_VALIDATED_SAMPLE_DEFINITION' if sample else 'R2_IDENTITY_TYPE',Gameplay='FRAMEWORK_RUNTIME_SAMPLE_ONLY' if sample else ('LIGHT_LIVE_RESCUE_ADAPTER' if names[0]=='light_last_bastion' else 'FRAMEWORK_ONLY'),Test='MINECRAFT_EMBEDDED_ACTOR_FIXTURE_SEE_ACCEPTANCE_EVIDENCE' if sample else 'FRAMEWORK_TEST_ONLY')
items={}
for i,l in enumerate(texts[spec('05')].splitlines(),1):
    m=re.match(r'^\|\s*\*\*(\d{3})\*\*\s*\|\s*`([a-z0-9_]+)`',l)
    if m:
        items[m[2]]=int(m[1]);add('item',m[2],source('05',i),'R6/R7/R8')
for category,st,en,col in [('weapon','### 3.2.','### 3.4.',1),('tool','### 4.2.','### 4.3.',1)]:
    for i,c,l in rows('04',st,en):
        # tables carry ID in a variable column; filter exact 216 catalog identities
        for cell in c[:3]:
            for id in ids(cell):
                if id in items:
                    content[('item',ns(id))]['Category']='item' # never duplicate an item merely because it is a weapon
                    content[('item',ns(id))]['Subtype']=category
for row in content.values():row.setdefault('Subtype','')
armor_sets=[]
for i,c,l in rows('04','### 3.6.','## 4.'):
    names=[id for cell in c for id in ids(cell) if id in items]
    if names:
        armor_sets.append(dict(Source=source('04',i),Items=','.join(dict.fromkeys(names)),Label=c[1] if len(c)>1 else ''))
        for id in names:content[('item',ns(id))]['Subtype']='armor_or_protective_equipment'
write_csv('armor-sets.csv',armor_sets)
for i,c,l in rows('06','### 3.0.','### 3.1.'):
    if len(c)>2 and re.search(r'\d',c[0]):
        for id in ids(c[2]):
            add('block',id,source('06',i),'R7',Subtype='functional_block')
            if ('item',ns(id)) in content:content[('item',ns(id))]['Subtype']='functional_block_item'
for i,c,l in rows('05','### Bảng Đặc Tả Kỹ Thuật','## 3.'):
    if len(c)>1:
        for id in ids(c[1]):add('block',id,source('05',i),'R7/R8',Subtype='ore_block')
        if len(c)>2:
            for id in ids(c[2]):add('placed_feature',id,source('05',i),'R7/R8')
for i,c,l in rows('04','### 5.3.','### 5.4.'):
    if len(c)>1 and re.match(r'\*\*[A-G]\d',c[0]):
        for id in ids(c[1]):add('infusion',id,source('04',i),'R2/R6/R7' if id=='last_stand' else 'R6/R7')
for i,c,l in rows('08','### 3.1.','### 3.2.'):
    if c and c[0].startswith('`arcanaworld:'):
        id=c[0].strip('`');add('entity',id,source('08',i),'R8',Subtype=c[1])
for i,c,l in rows('09','### 3.5.','## 4.'):
    if len(c)>1 and re.fullmatch(r'\d{2}',c[0]):
        for id in ids(c[1]):add('perk',id,source('09',i),'R7/R8')
for i,c,l in rows('07','### 4.1.','### 4.2.'):
    if c and c[0].startswith('`arcanaworld:'):
        for col,category in [(0,'structure'),(1,'structure_set'),(2,'template_pool'),(9,'loot_table')]:
            if len(c)>col:
                for id in re.findall(r'`(arcanaworld:[a-z0-9_/]+)`',c[col]):add(category,id,source('07',i),'R8')
        if len(c)>9 and '..`f3`' in c[9]:
            for f in ['f2','f3']:add('loot_table','chests/derelict_lab_'+f,source('07',i),'R8',Design='EXPLICIT_F1_TO_F3_RANGE_EXPANSION')
for i,l in enumerate(texts[spec('10')].splitlines(),1):
    if l.startswith('| **01. Biome ID**'):
        for id in re.findall(r'`(arcanaworld:[a-z_]+)`',l):add('biome',id,source('10',i),'R8')
add('dimension','rift_arena',source('07',152),'R8')

# Preserve unresolved naming as planning references, not invented registry IDs.
for name,line in [('Arcane Blacksmith',71),('Apothecary & Alchemist',89),('Magitech Engineer',107),('Rift Stalker',125)]:
    add('profession','SPEC:profession:'+name,source('09',line),'R7',Design='DESIGN_DEFINED_REGISTRY_ID_NOT_EXPLICIT')
for name,line in [('corrupted_trial_chambers',43),('miasma_mineshaft',48),('elemental_spawner_rooms',52),('void_touched_ancient_city',55)]:
    add('modified_vanilla_structure','SPEC:'+name,source('07',line),'R8',Design='MODIFICATION_NOT_NEW_STRUCTURE_ID')
for i,c,l in rows('01','### 5.3.','## 6.'):
    if len(c)>1:
        for id in ids(c[1]):
            if id.startswith('chain_'):add('quest_chain',id,source('01',i),'R3/R7/R8')
for id in ['quest_station04_containment','quest_intro_awakening']:
    add('quest','SPEC:'+id,source('01',190),'R3/R7/R8',Design='SCHEMA_EXAMPLE_OR_REFERENCE_NOT_FULL_QUEST_CATALOG')
add('npc_entity','arcana_npc','src/main/java/com/arcanaworld/entity/ArcanaEntityRegistry.java:13','R3/R7',Design='LEGACY_ID_CANDIDATE_NOT_COUNTED_IN_12_COMBAT_ENTITIES')
for name in ['registration_official','Master Korin','Jax','Village Smith/Healer','Urban Arcane Specialist','Hermit Grandmaster/Veil Broker']:
    add('npc_role','SPEC:NPC:'+name,source('09',199),'R3/R7/R8',Design='ROLE_OR_NAME_NOT_AUTHORITATIVE_REGISTRY_ID')
for name in ['hunter_association','the_veil_society','radical_research_syndicates','neutral_brokers']:
    add('faction','SPEC:faction:'+name,source('01',150),'R3/R7/R8',Design='LORE_ROLE_KEY_NOT_ALL_REGISTRY_IDS_FINAL')
for name in ['Volcanic Magma Vents','Abyssal Cold Seeps','Skyward Wind Shrine','Primeval Lush Grove']:
    add('landmark','SPEC:'+name,source('07',140),'R8',Design='FEATURE_DESIGN_ID_ALLOCATION_PENDING')
for id,number in items.items():
    # Recipes with explicit input arrows are requirements with unknown durable recipe IDs.
    line=next((l for l in texts[spec('05')].splitlines() if re.match(r'^\|\s*\*\*'+f'{number:03}'+r'\*\*\s*\|',l)), '')
    if 'Input' in line or '\\rightarrow' in line or '→' in line:
        add('recipe_requirement','SPEC:recipe-for:'+ns(id),content[('item',ns(id))]['Source'],'R6/R7/R8',Design='INPUT_OUTPUT_PROSE_NEEDS_EXACT_RECIPE_ID_AND_CONTRACT')
for p,prefix,patterns in [(spec('01'),'quest',r'quest_id[^\n]*'),(spec('09'),'npc',r'NPC[^\n]*')]:
    pass # explicit requirement rows below cover prose without fabricating registry identities
requirements=[('HUD','R3/R5','02',241),('Radial Wheel Hold G','R3','02',241),('Manual Stance binding TBD','R3','03',42),('NPC 3-tab interactions','R3/R7','09',199),('NPC service tiers 1/2/3','R3/R7/R8','09',216),('Economy credits/trades/insurance','R3/R7','09',226),('Quest schema and 6 onboarding chains','R3/R7/R8','01',188),('Factions and standing 4 factions','R3/R7/R8','01',150),('Boss telegraphs and ambient VFX','R5/R8','08',98),('Arena session lifecycle','R8','07',168)]
for name,phase,pre,line in requirements:add('feature_requirement','SPEC:'+name,source(pre,line),phase,Design='DESIGN_REFERENCE_ID_ALLOCATION_PENDING')
# One VFX requirement per school, active, passive, weapon. These are presentation children, not new skills/items.
for row in list(content.values()):
    if row['Category'] in ['active_skill','passive'] or row.get('Subtype')=='weapon':
        add('vfx_requirement','SPEC:VFX:'+row['ID'],row['Source'],'R5/R6',Design='CHILD_PRESENTATION_REQUIREMENT')
    if row['Category']=='active_skill':add('gui_requirement','SPEC:icon:'+row['ID'],row['Source'],'R3/R5/R6',Design='CHILD_PRESENTATION_REQUIREMENT')
# Acquisition/recipe/loot completeness per item: no assumption that all 216 must be craftable.
for id in items:
    add('acquisition_requirement','SPEC:obtain:'+ns(id),content[('item',ns(id))]['Source'],'R6/R7/R8',Design='RECIPE_OR_LOOT_OR_TRADE_PATH_REQUIRED_ID_NOT_ALLOCATED')
# Existing datapack recipe/loot/worldgen IDs must also be tracked, even when legacy-only.
dataRoot=ROOT/'src/main/resources/data/arcanaworld'
for folder in ['recipe','loot_table','worldgen/configured_feature','worldgen/placed_feature','worldgen/biome','worldgen/structure','worldgen/structure_set','worldgen/template_pool','dimension']:
    for p in (dataRoot/folder).rglob('*.json'):
        category=folder.split('/')[-1];kind={'recipe':'recipe','loot_table':'loot_table'}.get(category,category)
        id='arcanaworld:'+p.relative_to(dataRoot/folder).with_suffix('').as_posix()
        row=add(kind,id,relative(p),'R7/R8',Design='LEGACY_DATA_CANDIDATE_AUTHORITY_REVIEW_REQUIRED')
        row['Data']='LEGACY_FILE_PRESENT_NOT_VALIDATED';row['LegacyReference']=relative(p)

# Registered implementation children are tracked separately; they are not additional catalog mobs/items/skills.
add('projectile','caustic_acid_bubble','src/main/java/com/arcanaworld/registry/CreatureContentRegistry.java:12; docs/integrated_rework/08_ENTITIES_MOBS_AND_BEAST_TAMING.md:56','R3/R8',Design='TECHNICAL_CHILD_OF_CAUSTIC_SPIDER_NOT_ADDITIONAL_CATALOG_MOB',Registry='ACTIVE_REMAKE',Data='ENTITY_TYPE_AND_AUTHORED_TEXTURE',Gameplay='IMPLEMENTED_NOT_FULLY_VALIDATED',Integration='CUSTOM_PROJECTILE_RENDERER',Test='PER_ID_COLLISION_STATUS_LIFECYCLE_ACCEPTANCE_PENDING')
add('sound_event','skill.spark_slash','src/main/java/com/arcanaworld/registry/SpellPresentationRegistry.java:13','R3/R5',Design='TECHNICAL_PRESENTATION_CHILD_OF_FIRE_SPARK_SLASH',Registry='ACTIVE_REMAKE',Data='ORIGINAL_WAV_AND_OGG',Gameplay='COSMETIC_ONLY',Integration='RELEASE_EVENT_SOUND',Test='INVOKED_IN_CLIENT_WITNESS_NOT_AUDIO_QUALITY_ACCEPTANCE')
for particle in ['spark_slash','spark_slash_hit']:
    add('particle_type',particle,'src/main/java/com/arcanaworld/registry/SpellPresentationRegistry.java','R3/R5',Design='TECHNICAL_PRESENTATION_CHILD_OF_FIRE_SPARK_SLASH',Registry='ACTIVE_REMAKE',Data='CUSTOM_SPRITE_DEFINITION',Gameplay='COSMETIC_ONLY',Integration='SHARED_CAST_BUDGET_NATIVE_PARTICLE_LIFECYCLE',Test='CLIENT_WITNESS_NOT_ART_ACCEPTANCE')

raw={'raw_ember','raw_aquamarine','raw_terran','raw_verdant','raw_gale_quartz'}
ore={'ember_ore','aquamarine_ore','terran_ore','verdant_ore','gale_quartz_ore'}
java='\n'.join(p.read_text(encoding='utf-8') for p in (ROOT/'src').rglob('*.java') if 'remake' not in p.parts)
assetrows=[]
assetroot=ROOT/'src/main/resources/assets/arcanaworld'
archive_index=collections.defaultdict(list)
for base in ['assets','assets_archive','assets_staging']:
    for folder,dirs,files in os.walk(ROOT/base):
        dirs[:]=[d for d in dirs if d not in ['node_modules','.git','__pycache__']]
        for name in files:
            p=Path(folder)/name
            if p.suffix.lower() in ['.png','.json','.bbmodel']:archive_index[p.stem].append(p)
for row in content.values():
    id=row['ID'].removeprefix('arcanaworld:');kind=row['Category']
    row.setdefault('Subtype','')
    if id in items and id.startswith('module_'):row['Subtype']='machine_upgrade_module'
    if kind=='item' and id in raw|{'phoenix_rebirth_feather_charm'}:row['Registry']='R2_REGISTERED';row['Integration']='R2_ADAPTER' if id.startswith('phoenix') else 'RAW_LOOT_REFERENCE_ONLY'
    if kind=='item' and id=='phoenix_rebirth_feather_charm':row['Gameplay']='LIVE_RESCUE';row['Test']='GAMETEST_PHOENIX_NOT_FULL_ITEM_ACCEPTANCE'
    if kind=='block' and id in ore:row['Registry']='R2_REGISTERED_REUSED';row['Integration']='CONFIGURED_FEATURE_COMPATIBILITY_ONLY'
    if kind=='infusion' and id=='last_stand':row['Registry']='TYPED_COMPONENT_NOT_FULL_INFUSION_REGISTRY';row['Gameplay']='LIVE_THRESHOLD_SHIELD_ADAPTER_NOT_FULL_FORGING_ACCEPTANCE';row['Test']='UNIT_AND_MINECRAFT_SHIELD_TESTS_SEE_RUNTIME_RESULTS'
    if kind=='infusion':
        row['Data']='38_ID_TYPED_METADATA_CATALOG'
        if id!='last_stand':row['Test']='INFUSION-'+id.upper()+'; EFFECT_ACCEPTANCE_PENDING'
    if not row['LegacyReference'] and id in java:row['LegacyReference']='SOURCE_TEXT_MENTION_ONLY_NOT_REGISTRATION_PROOF'
    if kind not in ['item','block','active_skill','passive','entity','npc_entity','npc_role','school','infusion','perk','profession','biome','structure','modified_vanilla_structure','landmark','vfx_requirement','gui_requirement','projectile','sound_event','particle_type']:continue
    if kind=='item': paths=[assetroot/'models/item'/f'{id}.json',assetroot/'textures/item'/f'{id}.png'];plan='AUTO_CREATE_3D' if row.get('Subtype')=='weapon' else 'AUTO_CREATE_2D'
    elif kind=='block':paths=[assetroot/'blockstates'/f'{id}.json',assetroot/'models/block'/f'{id}.json',assetroot/'textures/block'/f'{id}.png'];plan='AUTO_CREATE_3D'
    elif kind in ['entity','npc_entity']:paths=[assetroot/'textures/entity'/f'{id}.png',assetroot/'geo'/f'{id}.geo.json'];plan='AUTO_CREATE_3D'
    elif kind=='school':paths=[assetroot/'textures/gui/schools'/f'{id}.png'];plan='AUTO_CREATE_2D'
    elif kind in ['infusion','perk']:paths=[assetroot/f'textures/gui/{kind}s'/f'{id}.png'];plan='AUTO_CREATE_2D'
    elif kind=='profession':paths=[];plan='AUTO_CREATE_2D_AFTER_ID_ALLOCATION'
    elif kind in ['npc_role','biome','structure','modified_vanilla_structure','landmark','vfx_requirement','gui_requirement']:paths=[];plan='AI_PRODUCTION_AFTER_DOMAIN_CONCEPT_REVIEW'
    else:paths=[assetroot/'textures/gui/skills'/f'{id}.png',assetroot/'textures/gui'/f'{id}.png'];plan='AUTO_CREATE_2D'
    existing=[p for p in paths if p.is_file()]
    # Archive hits are candidates only; no borrowed rights, mapping or quality inferred from a matching stem.
    candidates=archive_index.get(id,[])
    row['Asset']='FILE_CANDIDATE_REVIEW_REQUIRED' if existing or candidates else 'MISSING_EXACT_PATH_AI_PRODUCTION_PENDING'
    details=[]
    for p in existing:
        size=''
        if p.suffix=='.png':
            data=p.read_bytes()
            if data[:8]==b'\x89PNG\r\n\x1a\n':size='x'.join(map(str,struct.unpack('>II',data[16:24])))
        details.append(relative(p)+';sha256='+digest(p)+';dimensions='+size)
    assetrows.append(dict(RegistryID=row['ID'],Kind=kind,Subtype=row['Subtype'],Phase=row['Phase'],Production=plan,Reuse='CANDIDATE_ONLY' if existing or candidates else 'NONE_EXACT_MATCH',Rights='RIGHTS_REVIEW_REQUIRED' if existing or candidates else 'AI_NEW_PROVENANCE_REQUIRED',Existing=' | '.join(details),ArchiveCandidates=' | '.join(relative(p) for p in candidates),Output=' | '.join(relative(p) for p in paths),Design='Public Modern Magic + Modern Cosmic Horror; voxel silhouettes; per-domain SSOT',TextureTarget='16x16 or 32x32 item; 64x64 cuboid; rigged entity 128x128 PROPOSAL',GeometryUVPivot='Cuboid Minecraft JSON when suitable; texel-aligned UV; pivot in model-local coordinates; validate clipping and scale',RigAnimation='Entity: rig/idle/walk/attack/hurt/death per AI contract; exact rig pending art review' if kind=='entity' else 'None unless explicit functional animation',Format='PNG + Minecraft model JSON / BBMODEL+GEO+animation JSON as renderer supports',Acceptance='Rights verified; correct silhouette/palette/UV; no placeholder; owner art review; in-game verification',Priority='P1_R2' if id in ['last_stand','phoenix_rebirth_feather_charm'] else 'P2_PHASE_DEPENDENT',OwnerTask='NONE_CONFIRMED; escalate only after AI geometry/rig assessment'))

# Independent art evidence; no promotion from build, registry or framework evidence.
quality=json.loads((ROOT/'docs/remake/asset_quality_overrides.json').read_text(encoding='utf-8'))
visual_categories={'item','block','active_skill','passive','school','entity','npc_entity','infusion','perk','profession','biome','structure','projectile','particle_type','sound_event'}
for row in content.values():
    review=quality.get(row['ID'],{})
    for field,value in review.get('ContentStatus',{}).items():row[field]=value
    if review and 'R3' not in row['Phase'].split('/'):row['Phase']='R3/'+row['Phase']
    row['ArtStatus']=review.get('ArtStatus','NOT_REVIEWED' if row['Category'] in visual_categories else 'SEE_DEPENDENT_CONTENT')
    row['ArtIssues']=review.get('ArtIssues','Per-ID concept, production and in-game art review not completed')
    row['ArtEvidence']=review.get('ArtEvidence','')
for row in assetrows:
    review=quality.get(row['RegistryID'],{})
    if review and 'R3' not in row['Phase'].split('/'):row['Phase']='R3/'+row['Phase']
    if review.get('AssetFiles'):
        row['Output']=' | '.join(review['AssetFiles'])
        row['Existing']=' | '.join(path+';sha256='+digest(ROOT/path) for path in review['AssetFiles'] if (ROOT/path).is_file())
        row['Rights']='ORIGINAL_AUTHORED_NO_EXTERNAL_IMAGE_INPUT'
        row['Production']='AI_AUTHORED_ART_REVIEW_PENDING'
    row['ArtStatus']=review.get('ArtStatus','NOT_REVIEWED')
    row['ArtIssues']=review.get('ArtIssues','No per-ID art acceptance; existing files and archive candidates are insufficient')
    row['ArtEvidence']=review.get('ArtEvidence','')
    row['ArtSource']=review.get('ArtSource','Canonical domain specification; editable authoring source required')
    for field in ['TextureTarget','Format','RigAnimation','GeometryUVPivot']:
        if field in review:row[field]=review[field]

# CSV has a fixed set of columns regardless of per-category extra metadata.
fields=list(next(iter(content.values())))
for row in content.values():
    for k in row:
        if k not in fields:fields.append(k)
write_csv('content-completion.csv',[{k:r.get(k,'') for k in fields} for r in sorted(content.values(),key=lambda r:(r['Category'],r['ID']))])
write_csv('asset-manifest.csv',assetrows)
counts=collections.Counter(r['Category'] for r in content.values())
summary=dict(BaseRevision='6edfb348bcb64b401744083e986bf9343f543ad8',DocumentsFullTextScanned=len(texts),ScanScope='Automated full-text inventory, not exhaustive semantic review',DocumentLines=sum(len(t.splitlines()) for t in texts.values()),MirrorPairs=len(pairs),ByteEqualPairs=sum(p['ByteEqual'] for p in pairs),NormalizedEqualPairs=sum(p['NormalizedTextEqual'] for p in pairs),Counts=dict(counts),ItemSubtypes=dict(collections.Counter(r['Subtype'] for r in content.values() if r['Category']=='item')),ArmorGroupRows=len(armor_sets),AssetRows=len(assetrows),FullContentAccepted=0)
(OUT/'audit-summary.json').write_text(json.dumps(summary,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

def md_table(rows,cols):
    return '| '+' | '.join(cols)+' |\n| '+' | '.join('---' for _ in cols)+' |\n'+'\n'.join('| '+' | '.join(str(r.get(k,'')).replace('|','/').replace('\n',' ') for k in cols)+' |' for r in rows)+'\n'

matrix='# Remake — Content completion matrix\n\nGenerated by `scripts/audit_remake.py`; base `6edfb34`. Mỗi hàng là một ID hoặc planning reference có nguồn. `SPEC:` không phải registry ID đã được duyệt. Không cộng item subtype, block-item, VFX/icon/acquisition child vào tổng item.\n\nFramework validation và content acceptance độc lập. File tồn tại không chứng minh registry đang active, data đúng, gameplay hoặc asset hợp lệ. Không có hàng FULL_ACCEPTANCE. Xem CSV để có nguồn, legacy reference và trạng thái đầy đủ.\n\n'
matrix+=md_table([dict(Category=k,Rows=v) for k,v in sorted(counts.items())],['Category','Rows'])
matrix+='\n**OAD-R2-03:** '+str(counts['infusion'])+' infusion ID được giữ nguyên; tổng đếm35 lịch sử đã bị supersede. 10 custom structures + 4 sửa Vanilla là14 nội dung được headline cũ đếm; technical table còn rift gate/arena infrastructure. Mọi ID đều được giữ trong manifest, không suy14 là số new structure registry IDs. Recipe/NPC/quest chưa có ID authoritative đầy đủ dùng SPEC references, nên completeness denominator các nhóm đó còn gate mở.\n\n'
matrix+='Status: DESIGN=spec-defined/pending reconciliation; REGISTRY=R2 actual registration hoặc catalog-only; DATA=legacy/candidate; GAMEPLAY=live/framework/unmapped; ASSET=candidate/missing; INTEGRATION=adapter/not integrated; TEST=per-ID evidence only; ACCEPTANCE=not accepted. `BUILD_VALIDATED` là trạng thái revision, không tự gán mọi ID.\n\n'
for category in sorted(counts):
    matrix+='## '+category+'\n\n'+md_table([r for r in content.values() if r['Category']==category],['ID','Phase','Design','Registry','Data','Gameplay','Asset','ArtStatus','Integration','Test','Acceptance','Source'])+'\n'
matrix += '\n## Conditional first-playable interface integration\n\nShared GUI atlas and read-only library are new interface infrastructure, not accepted skills or added catalog IDs. Existing per-ID content rows remain conservative historical audit states; do not infer implementation from a preview. Spark Slash and custom onboarding have candidate implementations; technical and art evidence are separate and full acceptance remains pending. Custom weapon/enemy/reward/NPC IDs and scoped access are OWNER_APPROVED (OAD-ONBOARDING-01), full acceptance pending; see FIRST_PLAYABLE_CONTENT_MANIFEST.md. GUI_SCREEN_MANIFEST.md tracks each surface separately. Full R2 and R3 acceptance remain PENDING.\n'
(ROOT/'docs/remake/REMAKE_CONTENT_COMPLETION_MATRIX.md').write_text(matrix.rstrip()+'\n',encoding='utf-8')
assetmd='# Remake — Asset master manifest\n\nKhông thay đổi asset được bảo vệ. Ảnh đính kèm chỉ là art reference, chưa có mapping/licence release. AI ưu tiên reuse sau kiểm tra thực tế; nếu không phù hợp thì tự tạo 2D/3D trong phase cần dùng. Không dùng placeholder để nghiệm thu. Manifest không tự mở R3–R9 để sản xuất asset trước gate.\n\n`REUSE_VERIFIED` đòi kiểm tra quyền, geometry/UV và runtime; hiện chỉ có candidates. `AUTO_CREATE_2D/3D` là phân công tương lai, không phải asset đã tạo. CSV lưu từng file/hash/dimensions và archive candidates. Model JSON parent/texture references cần được kiểm tra trước reuse.\n\n'
assetmd += '\n## Independent art quality gate\n\nExisting lore/domain specifications and GUI_DESIGN_SYSTEM.md retain authority. The gate applies to every required ID in R3–R9, without opening future production early. Required sequence: canonical ID/lore, visual requirements, concept/silhouette, palette/materials, authoring, geometry/UV/rig/animation checks, Minecraft integration, actual image/motion inspection, independent art review, per-ID manifest evidence.\n\nArtStatus: ART_REQUIREMENTS_DEFINED, CONCEPT_READY, ASSET_CREATED, TECHNICALLY_VALIDATED, IN_GAME_VISUALLY_VALIDATED, ART_REVIEW_PENDING, ART_ACCEPTED, OWNER_BLOCKBENCH_REQUIRED. NOT_REVIEWED is the initial state when no per-ID requirements review exists. No automatic promotion from file existence, build or GameTests. ART_ACCEPTED needs a recorded review, revision and asset hashes with relevant transform/motion evidence. Current first-playable assets remain ART_REVIEW_PENDING. See ASSET_QUALITY_REVIEW.md and asset_quality_overrides.json.\n\nAI retains suitable 2D/3D work. Owner handoff needs a failed suitable attempt, ID, concept, dimensions, UV/pivots/bones, animation requirements, editable base, output paths/formats and acceptance criteria. An unavailable editor alone does not justify delegation.\n\n'
assetmd += "\n## Domain art acceptance requirements\n\nThese requirements apply when each catalog ID reaches its roadmap stage; they do not authorize early production or change mechanics. Every ID needs source paths, source/output hashes, texture dimensions, model/UV/pivots/bones where applicable, concept/material intent, actual in-game viewpoints/motion and an explicit review outcome. Unknown evidence remains NOT_REVIEWED.\n\n| Group | Required independent visual checks |\n|---|---|\n| Items, materials, weapons and tools | Distinct readable silhouette at native16/32px; material/light separation; no template recolor substitute. Weapons distinguish point/blade, socket/core, grip and counterweight. Check first/third-person both hands, GUI, ground and fixed display transforms; no UV stretch, unsupported geometry or excessive view occlusion. |\n| Armor and accessories | Coherent set/role/material identity with distinct tiers. Inspect equip layers and clipping while idle, walking, running, crouching, swimming and attacking where applicable. Appearance cannot change stats, compatibility, hitboxes or bonuses. |\n| Infusions and machine modules | All38 infusion identities and all5 module identities retain their individual meaning/compatibility. Icon shape plus labels/state must distinguish them; icon production does not implement the corresponding effect or recipe. Do not count item subtypes as additional items. |\n| Ores, blocks, machines and functional blocks | Recognizable purpose, front/back/top/bottom and real ports; canonical idle/working/special states; coherent adjacent blocks. Match actual sided inventory/automation and collision. Avoid generic glowing boxes and renderer costs inappropriate for many placed blocks. |\n| Mobs, NPCs, bosses and spirit beasts | Species/role silhouette, proportions, joints, purposeful UV/texel density and correct pivots/hierarchy. Inspect all sides, distant readability, ground contact and self-intersection. Animation must follow actual server attack/phase events without inventing delays or changing hitboxes. |\n| Projectile, skill/passive icons and VFX | Mechanism-specific shapes and direction, small-icon readability, visible start/motion/impact/end as events support. No recolored Vanilla particle substitute. Preserve150/400 caps, shared instance accounting, one50% OR throttle and essential telegraph readability. |\n| Animation | Validate required idle/walk/run/attack/cast/hurt/death/special states only where gameplay calls for them. Check weight, alternating support, sliding, joint limits, attachment, interruption and cleanup. A clip existing in JSON is not motion acceptance. |\n| GUI and HUD | Shared atlas, pixel-aligned/integer icon presentation, purposeful frame detail, semantic primary/secondary/tab/card/locked states and localization. Inspect supported scales, small windows, focus/narration, tooltips and reload. Preserve Vanilla HUD and approved bindings; display only authoritative stats and unlock decisions. Components QA must remain outside the player-facing catalog. |\n| Biomes, vegetation, structures and arenas | Use each domain catalog's palette/material/ecology/architecture and lore. Differentiate urban, industrial, dungeon, landmark and arena roles. Inspect neighboring chunks, repeated construction, lighting and distance. Do not change generation coverage, geology, collision or grief protection for appearance. |\n| Audio | Original or explicitly licensed editable source and correct game encoding. Inspect loudness, spatial placement/attenuation, repetition, accessibility and event alignment in the actual client. A valid Ogg or sound invocation alone is not audio quality acceptance. Never change the user's system volume to obtain evidence. |\n\nFailed visual review records the precise issue and next iteration. OWNER_BLOCKBENCH_REQUIRED needs a suitable failed AI attempt and full concept/dimensions/UV/pivot/bone/animation/output handoff; lack of editor automation alone is insufficient. Current mandatory handoffs remain zero.\n\n"
assetmd+=md_table(assetrows,['RegistryID','Kind','Subtype','Phase','Production','Reuse','Rights','Output','ArtStatus','ArtIssues','OwnerTask'])
assetmd += '\n## Shared production interface assets\n\ninterface_widgets.png: new 256x256 RGBA procedural pixel atlas, 66 regions, own geometry/no external images. Source scripts/assets/build_interface_atlas.py; UV/Java coordinates and 2x/3x/4x nearest previews generated together. Status FILE_CREATED / BUILD_VALIDATED, visual runtime and release acceptance PENDING. Additive en_us/vi_vn pack leaves protected language files intact. No Owner Blockbench task. See GUI_COMPONENT_CATALOG.md for sprite-only versus interactive integration. Custom first-playable IDs are OWNER_APPROVED (OAD-ONBOARDING-01); original geometry, textures, clips and WAV source are created under art_source and new resource paths; candidate runtime integration exists; final art, motion and full acceptance remain pending; no protected overwrites authorized.\n'
(ROOT/'docs/remake/REMAKE_ASSET_MASTER_MANIFEST.md').write_text(assetmd,encoding='utf-8')
print(json.dumps(summary,ensure_ascii=False,indent=2))
