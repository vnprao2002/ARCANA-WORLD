"""Capture current real results, a two-process witness and exact source-byte provenance."""
from pathlib import Path
import csv,json,hashlib,re,shutil,subprocess,xml.etree.ElementTree as ET,datetime
root=Path(__file__).resolve().parents[3];out=root/'docs/remake/reaudit-evidence';out.mkdir(exist_ok=True)
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def csvout(name,rows):
 with (out/name).open('w',newline='',encoding='utf-8') as f:
  w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
unitdir=out/'unit-tests';unitdir.mkdir(exist_ok=True)
suites=[]
for p in (root/'build/test-results/test').glob('TEST-*.xml'):
 shutil.copyfile(p,unitdir/p.name);suites.append(ET.parse(p).getroot())
for source,dest in [('run-runtime-gametest/logs/latest.log','runtime-boot-two.log'),('run-runtime-gametest/reports/runtime-gametest-results.xml','runtime-boot-two.xml')]:shutil.copyfile(root/source,out/dest)
counts=[];witnesses=[];sessions=[]
for boot in ['one','two']:
 xml=ET.parse(out/f'runtime-boot-{boot}.xml')
 counts.append(dict(Boot=boot,Tests=len(xml.findall('.//testcase')),Failures=len(xml.findall('.//failure'))))
 text=(out/f'runtime-boot-{boot}.log').read_text(encoding='utf-8')
 m=re.search(r'PERSISTENCE-WITNESS\] mode=(\w+) clock=(\d+) deadline=(\d+)',text)
 if not m:raise AssertionError('Missing process restart witness')
 witnesses.append(dict(Mode=m[1],Clock=int(m[2]),Deadline=int(m[3])))
 sessions.append(re.search(r'Started schema=221 logicalTick=(\d+) session=([a-f0-9-]+)',text)[2])
assert witnesses[0]['Mode']=='SEEDED' and witnesses[1]['Mode']=='RESTORED'
assert witnesses[0]['Deadline']==witnesses[1]['Deadline'] and witnesses[1]['Clock']>witnesses[0]['Clock'] and sessions[0]!=sessions[1]
jar=root/'build/libs/arcanaworld-0.1.0.jar'
import zipfile
with zipfile.ZipFile(jar) as z:
 testentries=[n for n in z.namelist() if any(s in n for s in ['RuntimeGameTest','FoundationTest','CrashProbe','arcanaworld_r2_tests'])]
assert not testentries
git=['git','-c','safe.directory='+str(root)]
revision=subprocess.run(git+['rev-parse','HEAD'],cwd=root,capture_output=True,text=True,check=True).stdout.strip()
dirty=subprocess.run(git+['diff','HEAD','--name-only','--','src','build.gradle'],cwd=root,capture_output=True,text=True,check=True).stdout.splitlines()
summary=dict(UserDate='2026-12-15 Asia/Bangkok',CapturedUtc=datetime.datetime.now(datetime.timezone.utc).isoformat(),CodeRevision=revision,TrackedSourceDiffFromCodeRevision=dirty,Command='gradle build runRuntimeGameTest -Parcanaworld_gametest=true --offline --no-daemon',UnitSuites=len(suites),UnitTests=sum(int(s.get('tests')) for s in suites),UnitFailures=sum(int(s.get('failures')) for s in suites),UnitErrors=sum(int(s.get('errors')) for s in suites),MinecraftProcesses=counts,RestartWitness=witnesses,ProcessSessions=sessions,ReleaseJarSHA256=digest(jar),ReleaseJarTestHarnessEntries=testentries,NormalDedicatedTwoClientValidated=False,WholeMinecraftAbruptCrashValidated=False,CrossFileInventoryAtomicityValidated=False,OfficialFullWorkloadPerformanceValidated=False,FullR2Acceptance=False)
assert summary['UnitTests']==209 and not summary['UnitFailures'] and not summary['UnitErrors']
assert all(c['Tests']==12 and c['Failures']==0 for c in counts)
(out/'runtime-results.json').write_text(json.dumps(summary,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
csvout('source-hashes.csv',[dict(Path=p.relative_to(root).as_posix(),SHA256=digest(p)) for p in sorted((root/'src').rglob('*')) if p.is_file()])
# Hashes are worktree bytes; normalized text hash permits a CRLF/LF-aware checkout check.
artifacts=[]
for p in sorted(out.rglob('*')):
 if p.is_file() and p.name!='validation-artifacts.csv':
  raw=p.read_bytes()
  try:normalized=hashlib.sha256(raw.decode('utf-8-sig').replace('\r\n','\n').encode('utf-8')).hexdigest()
  except UnicodeDecodeError:normalized='BINARY'
  artifacts.append(dict(Path=p.relative_to(root).as_posix(),SHA256WorktreeBytes=hashlib.sha256(raw).hexdigest(),NormalizedTextSHA256=normalized))
csvout('validation-artifacts.csv',artifacts)
print(json.dumps(summary,ensure_ascii=False,indent=2))
