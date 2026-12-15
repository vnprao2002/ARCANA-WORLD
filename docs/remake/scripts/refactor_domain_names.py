"""Owner-approved naming refactor. Explicit paths only; no registry/save/protocol ID rewrite."""
from pathlib import Path
import subprocess,re,csv
root=Path(__file__).resolve().parents[3]
classes={
 'ContentCatalog':('data','ContentCatalog'),'SkillContract':('magic','SkillContract'),
 'PlayerStore':('player','PlayerStateStore'),'CastService':('magic','CastService'),
 'OwnedResources':('magic','OwnedResources'),'EventWindow':('network','EventWindow'),
 'RescuePolicy':('combat','RescuePolicy'),'RemakeState':('player','PlayerPersistentState'),
 'AtomicStoreFile':('data','AtomicStoreFile'),'LastStand':('infusion','LastStand'),
 'Infusions':('infusion','InfusionComponents'),'HandshakeLease':('network','HandshakeLease'),
 'RemakeBootstrap':('runtime','ArcanaRuntime')}
fq={old:'com.arcanaworld.'+pkg+'.'+new for old,(pkg,new) in classes.items()}
fq['RemakeClient']='com.arcanaworld.client.RuntimeProtocolClient'
fq['RemakeMessage']='com.arcanaworld.network.RuntimeMessage'
names={old:new.rsplit('.',1)[1] for old,new in fq.items()}
manifest=[]
def move(old,new,reason):
 old=root/old;new=root/new
 assert old.resolve().is_relative_to(root) and new.resolve().is_relative_to(root)
 if not old.exists():return
 new.parent.mkdir(parents=True,exist_ok=True)
 tracked=subprocess.run(['git','-c','safe.directory='+str(root),'ls-files','--error-unmatch',str(old.relative_to(root))],cwd=root,capture_output=True).returncode==0
 if tracked:subprocess.run(['git','-c','safe.directory='+str(root),'mv',str(old.relative_to(root)),str(new.relative_to(root))],cwd=root,check=True)
 else:old.rename(new)
 manifest.append(dict(Old=old.relative_to(root).as_posix(),New=new.relative_to(root).as_posix(),Reason=reason,Dependencies='Java package/import/FQ references; build/tests/resource lookup; IDs unchanged',Status='RENAMED_GIT_MV' if tracked else 'RENAMED_NEW_FILE'))
for old,(pkg,new) in classes.items():move(f'src/main/java/com/arcanaworld/remake/{old}.java',f'src/main/java/com/arcanaworld/{pkg}/{new}.java','Domain responsibility; no milestone package')
move('src/main/java/com/arcanaworld/remake/RemakeMessage.java','src/main/java/com/arcanaworld/network/RuntimeMessage.java','Network payload responsibility')
move('src/client/java/com/arcanaworld/client/RemakeClient.java','src/client/java/com/arcanaworld/client/RuntimeProtocolClient.java','Client protocol responsibility')
move('src/main/resources/arcanaworld-r2-identities.json','src/main/resources/content_identities.json','Content identity function; not phase')
testmap={'FoundationTest':('validation','FoundationTest'),'LastStandTest':('infusion','LastStandTest'),'AtomicStoreFileTest':('data','AtomicStoreFileTest'),'HandshakeLeaseTest':('network','HandshakeLeaseTest')}
for old,(pkg,new) in testmap.items():move(f'src/test/java/com/arcanaworld/remake/{old}.java',f'src/test/java/com/arcanaworld/{pkg}/{new}.java','Tests follow subject domain')
move('src/gametest/java/com/arcanaworld/remake/RemakeGameTests.java','src/gametest/java/com/arcanaworld/validation/RuntimeGameTest.java','Runtime behavior validation harness')
move('src/main/java/com/arcanaworld/mixin/RemakePlayerDamageMixin.java','src/main/java/com/arcanaworld/mixin/PlayerShieldDamageMixin.java','Shield damage-stage responsibility')
names.update({'RemakeGameTests':'RuntimeGameTest','RemakePlayerDamageMixin':'PlayerShieldDamageMixin'})
for p in (root/'src').rglob('*.java'):
 t=p.read_text(encoding='utf-8');original=t
 for old,new in fq.items():t=t.replace('com.arcanaworld.remake.'+old,new)
 t=t.replace('import com.arcanaworld.remake.*;','')
 for old,new in names.items():t=re.sub(r'\b'+old+r'\b',new,t)
 if p.stem in [v.rsplit('.',1)[1] for v in fq.values()]:
  full=next(v for v in fq.values() if v.rsplit('.',1)[1]==p.stem);t=re.sub(r'^package [^;]+;',f'package {full.rsplit(".",1)[0]};',t,count=1)
 elif p.stem in testmap:t=re.sub(r'^package [^;]+;',f'package com.arcanaworld.{testmap[p.stem][0]};',t,count=1)
 elif p.stem=='RuntimeGameTest':t=re.sub(r'^package [^;]+;','package com.arcanaworld.validation;',t,count=1)
 # Add only used cross-domain class imports in moved/new code and validation files.
 if t!=original or p.parent.name in ['data','player','infusion','network','validation','runtime']:
  own=re.search(r'^package ([^;]+);',t).group(1)
  imports=[]
  for full in fq.values():
   simple=full.rsplit('.',1)[1]
   if full.rsplit('.',1)[0]!=own and re.search(r'\b'+simple+r'\b',t) and 'import '+full+';' not in t:imports.append('import '+full+';')
  if imports:t=t.replace('package '+own+';','package '+own+';\n'+'\n'.join(imports),1)
 t=t.replace('/arcanaworld-r2-identities.json','/content_identities.json')
 t=t.replace('arcanaworld$r2','arcanaworld$runtime')
 if p.stem=='ContentCatalog':t=re.sub(r'    static (String string|double number|int integer)',r'    public static \1',t)
 if p.stem=='PlayerPersistentState':t=t.replace('    static PlayerPersistentState read(','    public static PlayerPersistentState read(').replace('    static PlayerPersistentState loadStrict(','    public static PlayerPersistentState loadStrict(')
 if p.stem=='LastStandTest':t=t.replace('FoundationTest.emptySnapshot()','new ContentCatalog.Snapshot(1,ContentCatalog.schools(),Map.of())')
 if t!=original:p.write_text(t,encoding='utf-8')
p=root/'src/gametest/resources/fabric.mod.json';t=p.read_text();t=t.replace('com.arcanaworld.remake.RemakeGameTests','com.arcanaworld.validation.RuntimeGameTest').replace('Arcana R2 development GameTests','Arcana runtime development GameTests');p.write_text(t)
p=root/'src/main/resources/arcanaworld.mixins.json';t=p.read_text().replace('RemakePlayerDamageMixin','PlayerShieldDamageMixin');p.write_text(t)
p=root/'build.gradle';t=p.read_text();t=t.replace('arcanaworld_r2_gametest','arcanaworld_gametest').replace('arcanaworld_r2_smoke','arcanaworld_server_smoke').replace('arcanaworld.r2.smoke','arcanaworld.validation.smoke').replace('r2GameTest','runtimeGameTest').replace('runR2GameTest','runRuntimeGameTest').replace('R2 dedicated GameTest','Runtime dedicated GameTest').replace('run-r2-server','run-runtime-server').replace('run-r2-client','run-runtime-client').replace('run-r2-gametest','run-runtime-gametest').replace('r2-gametest-results.xml','runtime-gametest-results.xml')
# test mod ID is intentionally stable; it is not a product package or filename.
t=t.replace('arcanaworld_tests { sourceSet','arcanaworld_r2_tests { sourceSet')
p.write_text(t,encoding='utf-8')
p=root/'src/main/java/com/arcanaworld/runtime/ArcanaRuntime.java';t=p.read_text().replace('arcanaworld.r2.smoke','arcanaworld.validation.smoke');p.write_text(t,encoding='utf-8')
with (root/'docs/remake/reaudit-evidence/naming-moves.csv').open('w',newline='',encoding='utf-8') as f:
 w=csv.DictWriter(f,fieldnames=['Old','New','Reason','Dependencies','Status']);w.writeheader();w.writerows(manifest)
print('Renamed',len(manifest),'explicit paths; no gameplay identity changed.')
