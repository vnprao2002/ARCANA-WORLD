"""Generate traceable conflict carry-forward, model inventory and naming findings."""
from pathlib import Path
import csv,json,re,hashlib,os,subprocess,difflib
root=Path(__file__).resolve().parents[3];out=root/'docs/remake/reaudit-evidence'
def writecsv(name,rows):
 if not rows:return
 with (out/name).open('w',newline='',encoding='utf-8') as f:
  w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
def table(rows,cols):return '| '+' | '.join(cols)+' |\n| '+' | '.join('---' for _ in cols)+' |\n'+'\n'.join('| '+' | '.join(str(r.get(c,'')).replace('|','/').replace('\n',' ') for c in cols)+' |' for r in rows)+'\n'

# Do not silently drop the earlier reconciliation register.
carry=[]
p=root/'docs/remake/R1A_RECONCILIATION.md'
for i,line in enumerate(p.read_text(encoding='utf-8').splitlines(),1):
 if not re.match(r'^\| REC-\d+',line):continue
 c=[x.strip() for x in line.strip('|').split('|')]
 if len(c)<5:continue
 carry.append(dict(ID=c[0],FileSectionAndValues=c[1],Authority=c[2],ImpactAndAction=c[3],RecordedStatus=c[4],Approval='KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening',Source=f'docs/remake/R1A_RECONCILIATION.md:{i}'))
writecsv('reconciliation-carry-forward.csv',carry)
new=[
('DOC-01','Downloads REMAKE_PLAN_R0_R9.md vs repo6edfb34','Original R0–R9 absent in Git; download says DRAFT','Owner task + original hash','Agents could follow old12-phase plan','Import byte-identical original; functional roadmap with explicit overrides','CLOSED_PROVENANCE; no blanket draft approval'),
('DOC-02','docs/ vs docs/integrated_rework/16MDpairs','Two copies; whether divergent unknown before this audit','R1A canonical/mirror policy','Two competing authorities','Compare bytes/SHA/NFC text; keep mirrors, no deletion','CLOSED_CHECK;16pairs identical'),
('DOC-03','Architecture§6 / implementation_plan05 schema220 vs TC05 schema221','Old migration/aliases vs fresh-world remake','OAD-R1A-08 + TC05','Destructive legacy-save writes if wrong contract applied','Current technical specs221; old migration prose reference-only; keep stable save key','RESOLVED_SCOPED_OVERRIDE'),
('DOC-04','implementation_plan/05_FULL_IMPLEMENTATION_ROADMAP.md§1 vs File11PartXII vs downloadedR0–R9','12phases0–11 vs8specphases vs10managementstages','Original roadmap mapping + Owner current scope','Wrong sequencing/deletion/acceptance','Keep historical plans; use dependency table, no scope cuts','RESOLVED_MANAGEMENT_MAPPING'),
('DOC-05','File02§6.2;03§2.1;04§5.3C5;Architecture§4.2;TC06','LastStand fatal source vs nonfatal threshold shield','OAD-R2-02','Wrong rescue/consumption and abuse','Typed shield; remove LastStand from fatal chain; update all active specs','OWNER_APPROVED; integration tests recorded separately'),
('DOC-06','File04title/§5.3;File11§6.3;legacyroadmap','35headline vs38unique listedIDs: A5+B8+C5+D5+E5+F5+G5','OAD-R2-03','Three features might be silently cut','Retain38; update counts/schema/validators; per-ID metadata/test requirement','OWNER_APPROVED; full38effects not implemented'),
('DOC-07','OriginalroadmapD2/§5 vs TC02 and protectedJSON','Rewrite68target_type immediately vs preserve until reviewed conversion','TC02 + Owner no protectedJSON edits','Overloaded selection/geometry; bulkmechanical rewrite','Six-axis contract; keep68JSON byte-stable; rejectUNMAPPED','RESOLVED_CONTRACT; per-skillmappingR4/R6OPEN'),
('DOC-08','Originalroadmap§2 vs Owner acceptance taxonomy','UNIT_TESTED=STATIC/BUILD vs independent evidence states','Current Owner request§6','Tests incorrectly certify content','Independent design/framework/content/build/runtime/MP/full acceptance','RESOLVED_GOVERNANCE'),
('DOC-09','implementation_plan/03_DOCUMENT_CLEANUP_PLAN.md§3/§6','DELETE_SUPERSEDED113files and20mirrors vs preserveoriginal/protected','Current Owner no-delete instruction','Loss of provenance/assets','Mark old deletion directives reference-only; no deletion this audit','OWNER_INSTRUCTION_APPLIED'),
('DOC-10','File01§5.3chain02 reward vs File05item212','speed_upgrade_module vs module_speed','File05 authoritative itemregistry; R1A IDpolicy','Undefined reward ID','Correct example reward to module_speed; do not create alias/newitem','CORRECTED_BY_EXISTING_AUTHORITY'),
('DOC-11','File01questschema giver vs File06§3.0','arcanaworld:bulletin_board vs bulletin_board_terminal','File06 registered block contract','Undefined questgiver reference','Normalize schema example to bulletin_board_terminal','CORRECTED_BY_EXISTING_AUTHORITY'),
('DOC-12','File07§4headline and§4.1 technicaltable vs roadmap14structures','10custom+4modified vs12technicalrows includingriftgate/arenachamber','File07 preserves both scopes; Owner no contentcut','Wrong denominator/new-registrycount','Keep union12technicalIDs+4modifications; distinguish2infrastructure entries; classify per-ID beforeR8acceptance','NO_CONTENT_REMOVED; semantic classification trackedR8'),
('DOC-13','File04§3.6 vs roadmap10armor','10groups vs19protectiveitemIDs including1shield','File04 grouping + File05 identities','Doublecount or assume40armorpieces','Record10groups/19listedIDs; itemsubtypes not additive','RESOLVED_COUNT_UNIT; no change to items'),
('DOC-14','File05§2 ore families vs blocktable/R2registry','7orefamilies/11blockvariants vs5plainregisteredblocks','File05 technicaltable','Registration mistaken for completeorecontent','Track11IDs; current5reuse only compatibility, not full oreacceptance','IMPLEMENTATION_GAP_R7/R8'),
('DOC-15','File10§2.4 / R1A REC11/30','Seed benchmark PASS-style rows vs absentrunartifacts','Evidence taxonomy + R1A evidencegate','False biomecoveragevalidation','Keep PENDING until actual10seed sweep; no infer10.8% from11.5%regiongate','OPEN_EVIDENCE; no Owner numeric choice invented'),
('DOC-16','Architecture§8.2 / docs validators','Text saysall216/38/19/12/9definedinJSON vs actualmostly68skills+legacyloot/worldgen','Actualresources + independentcontentmatrix','False implementationcoverage','Restate data-driven requirement in future tense; trackmissingdata perID','CORRECTED_CLAIM; contentpending'),
('DOC-17','R2report performance counters vs Architecture§7.2','END_SERVER_TICK foundationmean/max vs totalmod<=3.50ms/tick20players100machines','TC09 + Architecturebudget','False full-loadperformancePASS','BLOCKED fullworkload; collectseparatecallback/IO/CPU/GPUcosts','OPEN_DEPENDENCY; no fakeworkload'),
('DOC-18','R2tests nonfatalArmorDoesNotRescue vs actualfixture','Setabsorption20 withdefaultmaxabsorption0; oldassert onlyabs<20','Mapped1.21.1 + correctedRuntimeGameTest','OldPASS didnotproveabsorption consumed','Setmaxabsorptioncapacity; assertHPunchanged andexactabsorption15','TEST_CORRECTED; currentresult required'),
('DOC-19','TC05 vs initialPersistentState.save/loadbehavior','Strictread butVanillamanager canswallow; noquarantine/atomicmodsave','TC05 persistencecontract','Silentdefaults/savefailure/data loss','Strictcustomload; quarantinecopy; forcedtemp+backup+atomicreplace; dirtyonfailure; coordinated Phoenix journal now tested','IMPLEMENTED; PHOENIX_RUNTIME_SCOPE_VALIDATED_c45ff70; see DOC-27'),
('DOC-20','TC04 vs initialhello/readywiring','ACKcheckedprotocol/session only; nofreshleaseforreload/dimension','TC04session/revision authority','Staleready/intents afterworldorrevisionchange','Connectionlease boundrevision/dimension;invalidatebeforeACK; negativeunittests','IMPLEMENTED; actual2clientsOPEN'),
('DOC-21','Newruntimepackage/resource names vs OAD-R2-04','com.arcanaworld.remake and arcanaworld-r2-identities.json','OAD-R2-04','Temporaryarchitecturepersists','22explicitmoves bydomain; fixedimports/mixin/Fabric/build; stableidentityexemptions','OWNER_APPROVED_REFACTOR; currentbuild required'),
('DOC-22','File04chaosarmor§3.6 vs LastStandshield','Setbonus35%reduction3s90sCD and notsametickLastStand; orderingnotdefined','File04 + OAD-R2-02 nonfatalcontract','Futuretwoeffectcoordination ambiguous','Do not addChaossetbehaviorinR2; requiretypedsetandprioritycontractbeforeR6','OPEN_R6; no inventedpriority'),
('DOC-23','Recipes/NPC/quests/professions catalog prose vs exhaustiveIDrequest','Full namedbehavior butnotallstabledefinitionIDs/formulas allocated','DomainSSOT + Owner fullcontentrule','Unknown denominator cannot claim100%','TrackactualIDsandSPECreferences; allocateexactIDs/contracts beforecontentacceptance','OPEN_DESIGN_COMPLETENESS; not silently fabricated'),
('DOC-24','Assetreuse plans/license/tooling vs actualassetfiles','MITtoolinglicense vs UNVERIFIEDtextures/models; matchingfilename vs validgeometry/rights','R0provenance + Ownerassetpolicy','Wrongreleaseasset/reassignallworktoOwner','Candidatesonly, per-filehash/UV/rigreview; AIproductionfirst; conditionalOwnercards','OPEN_RIGHTS/QUALITY; no assetoverwrites'),
('DOC-25','R1BTBD02/arena/beast gates vs labelsR1ACompleted','Awakeningcost/probability/burden/manualbinding;bleedout/wipe/insurance/rewards/recallunknown','R1Bscopedgates + Owner decisions','Unapprovedconstants accidentallycoded','KeepconfigTBD/progressiongateR3 andarenabeastgateR8; HoldGalreadyclosed','OPEN_SCOPED; do not reopenclosedPhoenix/taming/dualbeast'),
('DOC-26','OriginalR2passivegate vs earlierPlayerStateStore/tests','EarlierTypeAidentityonly vs requiredA/B/C/D five-boundary runtime samples','OriginalroadmapR2 + TC09/PAS01','Catalog/typecoverage mistaken for completepassiveframework','PassiveService now implements Fire/Gravity/Ice/Lightning samples; current acceptance evidence records actual entity effects, reload and restart; full17effectsR6 separate','SAMPLE_IMPLEMENTED; EMBEDDED_RUNTIME_EVIDENCE; REAL_CLIENT_LIFECYCLE_OPEN'),
('DOC-27','TC05 cross-file consistency vs historical8ac4f3c abrupt crash checkpoints','Historical inventory-first/mod-first mismatches vs required consistent Phoenix consumption/ICD','TC05 + Owner no loss/duplication; transactions evidence at frozen c45ff70','Lost item or restored consumed item across independently saved files','PREPARED/COMMITTED/APPLIED journal; exact image validation; save fences;23/23requirements+2real fault probes; old negative artifacts retained','TECHNICAL_REPAIR_RUNTIME_VALIDATED_TESTED_SCOPE; multiplayer OWNER_DEFERRED; no gameplay decision reopened'),
('DOC-28','ENDtick mean vs total persistence/tick performance','Historical max164.702ms with no JFR; synchronous journal callbacks outside ENDtick','Architecture<=3.50ms/tick workload + Owner evidence policy','Low mean mistaken for total-budget acceptance or a controlled A/B improvement','Per-channel mean/p95/p99/max and JFR; report43.855ms mean/63.144ms max transaction sample; no causal claim for old spike; full workload deferred','MEASURED_LIMITATION_OPEN; no dummy20player/100machine benchmark'),
]
conflicts=[dict(ID=i,FileSection=f,ConflictingValues=v,Authority=a,Impact=im,Resolution=r,OwnerApprovalStatus=s) for i,f,v,a,im,r,s in new]
writecsv('document-conflicts.csv',conflicts)
doc='# Remake document conflict register\n\nBase6edfb34; current decisions OAD-R2-02/03/04 recorded2026-12-15. Resolved design does not imply runtime acceptance. No original document deleted. Open items block only their stated feature/stage; never choose gameplay from two genuinely conflicting approved clauses.\n\n'
doc+=table(conflicts,list(conflicts[0]))
doc+='\n## Carry-forward of the complete R1A reconciliation table\n\nHistorical findings and authority remain traceable below. CLOSED decisions are not reopened. For Last Stand, newOAD-R2-02 takes precedence over olderfour-source text; R0 asset/seed/openarena gates continue. R1A OWNER_COMPLETION and DecisionLog determine approval when this earlier table records a preapproval status.\n\n'+table(carry,list(carry[0]))
(root/'docs/remake/REMAKE_DOCUMENT_CONFLICT_REGISTER.md').write_text(doc,encoding='utf-8')

models=[];naming=[]
for top in ['src','docs','tools','assets','assets_archive','assets_staging']:
 for directory,dirs,files in os.walk(root/top):
  dirs[:]=[d for d in dirs if d not in ['node_modules','.git','__pycache__','build']]
  for name in files:
   p=Path(directory)/name;rel=p.relative_to(root).as_posix()
   protected=rel.startswith(('assets/','assets_archive/','assets_staging/','src/main/resources/assets/'))
   historical=any(x in p.parts for x in ['baselines','r1a-evidence','r2-evidence','reaudit-evidence','phase_1']) or bool(re.match(r'R[0-9]',name)) or name=='REMAKE_PLAN_R0_R9_ORIGINAL.md'
   if re.search(r'(?:^|[_/-])(?:r[0-9](?:[_/-]|$)|phase[_-]?\d+)',rel,re.I) or (protected and re.search(r'[A-Z -]',name)):
    status='EXEMPT_HISTORICAL_EVIDENCE' if historical else 'DEFERRED_PROTECTED_ASSET_REVIEW' if protected else 'REVIEW_COMPATIBILITY_OR_LEGACY'
    proposed='/'.join(re.sub(r'[^a-z0-9_.-]+','_',part.lower()).replace('-','_') for part in p.relative_to(root).parts)
    naming.append(dict(Old=rel,Proposed=rel if historical else proposed,Reason='Historical exception; keep exact path' if historical else 'Proposal only; protected/legacy identity, rights and collision audit required before any rename',Dependencies='dynamic references, generators, model textures, save/protocol identities',Status=status))
   if name.endswith(('.bbmodel','.geo.json','.animation.json')):
    info=dict(Path=rel,SHA256=hashlib.sha256(p.read_bytes()).hexdigest(),Kind=p.suffix,Elements='',Bones='',Animations='',TextureSize='',Status='CANDIDATE_NOT_REUSE_VERIFIED')
    try:
     j=json.loads(p.read_text(encoding='utf-8'));info['Elements']=len(j.get('elements',[]));info['Animations']=','.join(j.get('animations',{})) if isinstance(j.get('animations',{}),dict) else len(j.get('animations',[]));info['TextureSize']=str(j.get('resolution',{}))
     if 'minecraft:geometry' in j:info['Bones']=sum(len(g.get('bones',[])) for g in j['minecraft:geometry']);info['TextureSize']=str([g.get('description',{}) for g in j['minecraft:geometry']])
     else:info['Bones']=len(j.get('outliner',[]))
    except Exception as e:info['Status']='PARSE_REVIEW_REQUIRED:'+type(e).__name__
    models.append(info)
writecsv('model-candidates.csv',models);writecsv('naming-audit.csv',naming)
diffs=[];pairs=[]
for p in sorted((root/'docs/integrated_rework').glob('*.md')):
 rel=p.relative_to(root).as_posix();mirror='docs/'+p.name
 a=subprocess.run(['git','-c','safe.directory='+str(root),'show','6edfb34:'+rel],cwd=root,capture_output=True,check=True).stdout
 b=subprocess.run(['git','-c','safe.directory='+str(root),'show','6edfb34:'+mirror],cwd=root,capture_output=True,check=True).stdout
 pairs.append(dict(Canonical=rel,Mirror=mirror,BaseCanonicalSHA256=hashlib.sha256(a).hexdigest(),BaseMirrorSHA256=hashlib.sha256(b).hexdigest(),BaseByteEqual=a==b))
 diffs.extend(difflib.unified_diff(a.decode('utf-8').splitlines(True),p.read_text(encoding='utf-8').splitlines(True),fromfile='6edfb34/'+rel,tofile='working/'+rel))
writecsv('base-mirror-comparison.csv',pairs)
(out/'spec-semantic-review.diff').write_text(''.join(diffs),encoding='utf-8')
print(json.dumps(dict(NewConflictRows=len(conflicts),CarriedReconciliationRows=len(carry),ModelCandidates=len(models),NamingFindings=len(naming),BaseMirrorPairsEqual=sum(r['BaseByteEqual'] for r in pairs)),indent=2))
