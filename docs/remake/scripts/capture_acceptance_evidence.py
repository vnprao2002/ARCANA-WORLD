"""Capture scoped observations without converting fixture passes to full acceptance."""
from pathlib import Path
import csv, hashlib, json, re, shutil, subprocess, xml.etree.ElementTree as ET, zipfile

root = Path(__file__).resolve().parents[3]
out = root / 'docs/remake/reaudit-evidence/acceptance'
git = ['git', '-c', 'safe.directory=' + str(root)]

def digest(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()

def rows(name, data):
    with (out / name).open('w', encoding='utf-8', newline='') as f:
        writer = csv.DictWriter(f, fieldnames=list(data[0]))
        writer.writeheader()
        writer.writerows(data)

unit = out / 'unit-tests'
unit.mkdir(exist_ok=True)
suites = []
for p in sorted((root / 'build/test-results/test').glob('TEST-*.xml')):
    shutil.copyfile(p, unit / p.name)
    suites.append(ET.parse(p).getroot())
assert suites
boots = []
for name in ['one', 'two']:
    p = out / 'passive_verified' / ('boot-' + name)
    xml = ET.parse(p.with_suffix('.xml'))
    log = p.with_suffix('.log').read_text(encoding='utf-8')
    witness = re.search(r'PASSIVE-PERSISTENCE\] (SEEDED|RESTORED) all4types clock=(\d+)', log)
    session = re.search(r'Started schema=221 logicalTick=\d+ session=([a-f0-9-]+)', log)
    metrics = re.search(r'Tick metrics samples=(\d+) meanMs=([\d.]+) maxMs=([\d.]+)', log)
    assert witness and session and metrics
    boots.append(dict(Boot=name, Tests=len(xml.findall('.//testcase')), Failures=len(xml.findall('.//failure')),
                      Witness=witness[1], Clock=int(witness[2]), Session=session[1],
                      FoundationEndTick=dict(Samples=int(metrics[1]), MeanMs=float(metrics[2]), MaxMs=float(metrics[3]))))
assert boots[0]['Witness'] == 'SEEDED' and boots[1]['Witness'] == 'RESTORED'
assert boots[0]['Session'] != boots[1]['Session'] and boots[1]['Clock'] > boots[0]['Clock']
assert all(b['Tests'] == 20 and b['Failures'] == 0 for b in boots)
crashes = [json.loads((out / 'acceptance_storage' / scenario / 'result.json').read_text())
           for scenario in ['prepared', 'inventory_saved', 'mod_saved', 'committed']]
assert [c['crossFileConsistent'] for c in crashes] == [True, False, False, True]
jar = root / 'build/libs/arcanaworld-0.1.0.jar'
with zipfile.ZipFile(jar) as z:
    forbidden = [n for n in z.namelist() if any(s in n for s in ['RuntimeGameTest', 'PassiveLifecycleGameTest',
                 'RecoveryGameTest', 'ValidationConnections', 'PlayerSaveInvoker', 'CrashProbe', 'recovery_validation'])]
assert not forbidden
revision = subprocess.run(git + ['rev-parse', 'HEAD'], cwd=root, capture_output=True, text=True, check=True).stdout.strip()
dirty = subprocess.run(git + ['status', '--porcelain', '--', 'src', 'build.gradle'], cwd=root, capture_output=True, text=True, check=True).stdout.splitlines()
summary = dict(UserDate='2026-12-15 Asia/Bangkok', CodeRevision=revision, SourceStatus=dirty,
               UnitSuites=len(suites), UnitTests=sum(int(s.get('tests')) for s in suites),
               UnitFailures=sum(int(s.get('failures')) for s in suites), UnitErrors=sum(int(s.get('errors')) for s in suites),
               BuildCommand='gradle build runRuntimeGameTest -Parcanaworld_gametest=true -Parcanaworld_validation_run=passive_verified --offline --no-daemon',
               BuildExitCode=0, MinecraftBoots=boots, EmbeddedActors=True, TestOnlyLeaseAcknowledgement=True,
               AbruptMinecraftCrashObservations=crashes, CrossFileConsistency='FAIL_OBSERVED',
               CrashSourceProvenance='Crash observations were collected before the final passive configuration extraction. No per-crash whole-tree hash was captured; final source hashes are not proof those JVMs used the final complete tree. Re-run after coordination repair on a frozen revision.',
               DedicatedTwoRealClients='BLOCKED_ENVIRONMENT', ClientRendering='NOT_RUN', RealNetworkPerformance='NOT_RUN',
               PersistenceIoLatency='NOT_MEASURED', Official20Player100MachineWorkload='DEFERRED_R7_R8_CONTENT_DEPENDENCY',
               ReleaseJarSHA256=digest(jar), ReleaseJarHarnessEntries=forbidden,
               FullR2Acceptance='PENDING', R3Started=False,
               ExcludedEarlyHarnessRuns=['acceptance_current: missing embedded player Vanilla save',
                                         'acceptance_verified: recovery mixin package classloading failure'])
assert summary['UnitTests'] == 213 and summary['UnitFailures'] == summary['UnitErrors'] == 0
(out / 'results.json').write_text(json.dumps(summary, indent=2) + '\n', encoding='utf-8')
rows('source-hashes.csv', [dict(Path=p.relative_to(root).as_posix(), SHA256=digest(p))
                         for p in sorted((root / 'src').rglob('*')) if p.is_file()])
paths = subprocess.run(git + ['diff', '895e446', '--name-only'], cwd=root, capture_output=True, text=True, check=True).stdout.splitlines()
paths += subprocess.run(git + ['ls-files', '--others', '--exclude-standard', '--', 'src', 'docs/remake'], cwd=root, capture_output=True, text=True, check=True).stdout.splitlines()
rows('changed-files.csv', [dict(Path=p) for p in sorted(set(paths)) if p != 'docs/remake/reaudit-evidence/acceptance/changed-files.csv'])
rows('artifact-hashes.csv', [dict(Path=p.relative_to(root).as_posix(), SHA256=digest(p))
                           for p in sorted(out.rglob('*')) if p.is_file() and p.name != 'artifact-hashes.csv'])
print(json.dumps({k: summary[k] for k in ['CodeRevision', 'SourceStatus', 'UnitTests', 'MinecraftBoots', 'CrossFileConsistency', 'FullR2Acceptance']}, indent=2))
