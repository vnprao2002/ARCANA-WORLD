"""Summarize requirement outcomes; an observed crash or successful harness is not a consistency PASS."""
from pathlib import Path
import csv, gzip, hashlib, io, json, shutil, struct, subprocess, zipfile, xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[3]
out = root / 'docs/remake/reaudit-evidence/transactions'
run = out / 'journal_frozen'
expected = ['prepared', 'inventory_saved', 'mod_saved', 'committed', 'before_prepare',
            'journal_prepared_pre_replace', 'before_commit', 'journal_committed_pre_replace', 'after_commit',
            'target_0_pre_replace', 'target_1_pre_replace', 'after_target_1', 'before_applied', 'journal_applied_pre_replace',
            'recovery_before_replay', 'recovery_target_0_pre_replace', 'recovery_after_target_0',
            'recovery_target_1_pre_replace', 'recovery_after_target_1', 'recovery_before_applied',
            'recovery_after_applied', 'corrupt_journal', 'save_failure']

def sha(p): return hashlib.sha256(p.read_bytes()).hexdigest()
def read_mod_snapshot(path):
    # Evidence reader for the four tag types emitted by PlayerPersistentState, not a gameplay serializer.
    stream = io.BytesIO(gzip.decompress(path.read_bytes()))
    def number(fmt): return struct.unpack(fmt, stream.read(struct.calcsize(fmt)))[0]
    def string(): return stream.read(number('>H')).decode('utf-8')
    def tag(kind):
        if kind == 3: return number('>i')
        if kind == 4: return number('>q')
        if kind == 8: return string()
        if kind == 10:
            result = {}
            while True:
                child = number('>B')
                if child == 0: return result
                name = string(); result[name] = tag(child)
        raise ValueError('Unexpected evidence NBT tag: ' + str(kind))
    assert number('>B') == 10
    string()
    return tag(10)['data']
def csvout(name, rows):
    if not rows: return
    with (out / name).open('w', newline='', encoding='utf-8') as f:
        w = csv.DictWriter(f, fieldnames=list(rows[0])); w.writeheader(); w.writerows(rows)

cases, latencies, revisions, source_sets, errors = [], [], set(), [], []
for name in expected:
    directory = run / name
    if not (directory / 'result.json').exists():
        errors.append('MISSING_RESULT:' + name); continue
    result = json.loads((directory / 'result.json').read_text(encoding='utf-8-sig'))
    provenance = json.loads((directory / 'provenance.json').read_text(encoding='utf-8-sig'))
    revisions.add(provenance['Revision'])
    source_sets.append({r['Path']: r['SHA256'].lower() for r in csv.DictReader((directory / 'source-hashes.csv').open(encoding='utf-8-sig'))})
    for row in csv.DictReader((directory / 'artifact-hashes.csv').open(encoding='utf-8-sig')):
        if sha(directory / row['File']) != row['SHA256'].lower(): errors.append('ARTIFACT_HASH:' + name + '/' + row['File'])
    passed = result.get('crossFileConsistent') is True or result.get('consistencyRequirementPassed') is True
    if not passed: errors.append('CONSISTENCY_REQUIREMENT_FAILED:' + name)
    if name != 'corrupt_journal':
        xml = ET.parse(directory / 'restart-tests.xml')
        if len(xml.findall('.//testcase')) != 1 or xml.findall('.//failure'): errors.append('RUNTIME_ASSERTION_FAILED:' + name)
    checkpoints = [json.loads(p.read_text(encoding='utf-8-sig')) for p in sorted(directory.glob('checkpoint-*.json'))]
    if not checkpoints or any(not c.get('pid') or not c.get('transaction') for c in checkpoints): errors.append('MISSING_CHECKPOINT:' + name)
    point = checkpoints[0]
    world = root / 'run-recovery-validation' / provenance['RunId'] / name / 'world'
    snapshot = read_mod_snapshot(world / 'data/arcanaworld_r2.dat')
    player = json.loads(snapshot['players'][point['player']])
    committed = result.get('phoenixCooldown') is True
    expected_deadline = point['logicalClock'] + 18000 if committed else None
    actual_deadline = player['cooldowns'].get('rescue:phoenix')
    actual_grace = player['cooldowns'].get('rescue:grace')
    expected_grace = point['logicalClock'] + 200 if committed else None
    if name != 'corrupt_journal' and actual_deadline != expected_deadline: errors.append('DEADLINE_MISMATCH:' + name)
    if name != 'corrupt_journal' and actual_grace != expected_grace: errors.append('GRACE_MISMATCH:' + name)
    receipt = world / ('data/transactions/' + point['transaction'] + '.json')
    order = []
    if receipt.exists() and name != 'corrupt_journal': order = [r['path'] for r in json.loads(receipt.read_text())['entries']]
    if name == 'mod_saved' and order[0] != 'data/arcanaworld_r2.dat': errors.append('MOD_FIRST_NOT_EXERCISED')
    if name == 'inventory_saved' and not order[0].startswith('playerdata/'): errors.append('INVENTORY_FIRST_NOT_EXERCISED')
    cases.append(dict(Scenario=name, Requirement='PASS' if passed else 'FAIL', Revision=provenance['Revision'],
                      Checkpoints=','.join(c['boundary'] for c in checkpoints), PIDs=','.join(str(c['pid']) for c in checkpoints),
                      ExpectedCharms=result.get('expectedCharms', 'FAIL_CLOSED'), ActualCharms=result.get('charms', 'ORIGINAL_PRESERVED'),
                      Cooldown=result.get('phoenixCooldown', 'NOT_LOADED'), ExpectedDeadline=expected_deadline, ActualDeadline=actual_deadline,
                      ExpectedGrace=expected_grace, ActualGrace=actual_grace,
                      ParticipantOrder=';'.join(order), UnrelatedItems=result.get('unrelatedDiamonds', 'ORIGINAL_HASH_VERIFIED')))
    for channel, values in result.get('latencies', {}).items(): latencies.append(dict(Scenario=name, Channel=channel, **values))
if len(revisions) != 1: errors.append('MIXED_RUNTIME_REVISIONS')
if source_sets and any(s != source_sets[0] for s in source_sets[1:]): errors.append('MIXED_SOURCE_HASHES')
if source_sets:
    for path, digest in source_sets[0].items():
        if sha(root / path) != digest: errors.append('SOURCE_CHANGED:' + path)
csvout('crash-matrix.csv', cases); csvout('latency-by-process.csv', latencies)
faults = {}
for name in ['ambiguous_inventory', 'readonly_inventory']:
    path = out / 'journal_faults' / name / 'result.json'
    if not path.exists(): errors.append('MISSING_FAULT_PROBE:' + name); continue
    fault = json.loads(path.read_text(encoding='utf-8-sig')); faults[name] = fault
    if not fault['ExpectedFailClosed'] or not fault['OriginalsPreserved'] or fault['RuntimeRevision'] not in revisions:
        errors.append('FAULT_PROBE_FAILED:' + name)
    if name == 'readonly_inventory' and not fault['RecoveredAfterFaultRemoved']: errors.append('FILESYSTEM_RETRY_FAILED')
units = [ET.parse(p).getroot() for p in (root / 'build/test-results/test').glob('TEST-*.xml')]
summary = dict(RuntimeRevisions=sorted(revisions), ExpectedScenarios=len(expected), CompletedScenarios=len(cases),
               RequirementPasses=sum(c['Requirement'] == 'PASS' for c in cases), Errors=errors,
               UnitTests=sum(int(s.get('tests')) for s in units), UnitFailures=sum(int(s.get('failures')) for s in units),
               UnitErrors=sum(int(s.get('errors')) for s in units), UnitSuites=len(units),
               EmbeddedActors=True, OfficialAccountAuthentication='NOT_VALIDATED',
               TwoActualDevelopmentClients='OWNER_DEFERRED_EULA; configs/probe prepared; no rendered-client PASS',
               Full20Player100MachineWorkload='DEFERRED_R7_R8', FullR2Acceptance='PENDING',
               AdditionalRuntimeFaultProbes=faults,
               SaveXfileGate='PHOENIX_RUNTIME_VALIDATED_TESTED_SCOPE' if not errors else 'PENDING',
               Percentiles='Per process/channel, bounded4096samples; never average p95/p99 into a pooled percentile',
               Durability='Abrupt JVM termination on tested filesystem; no hardware power-loss or directory-metadata certification')
frozen = list(csv.DictReader((out/'frozen-artifacts.csv').open(encoding='utf-8')))
changed = [r['Path'] for r in frozen if sha(root/r['Path']) != r['SHA256']]
if changed: errors.append('FROZEN_EXECUTABLE_CHANGED:' + repr(changed))
jar = root/'build/libs/arcanaworld-0.1.0.jar'
with zipfile.ZipFile(jar) as z:
    harness_entries = [n for n in z.namelist() if any(s in n for s in ['com/arcanaworld/validation/', 'CrashProbe', 'recovery_validation'])]
if harness_entries: errors.append('RELEASE_CONTAINS_HARNESS')
summary.update(ReleaseJarSHA256=sha(jar), ProtocolProbeJarSHA256=sha(root/'build/libs/arcanaworld-0.1.0-protocol-probe.jar'),
               ReleaseJarTestHarnessEntries=harness_entries, FrozenExecutableHashesVerified=len(frozen),
               ProtectedValidation=json.loads((root/'docs/remake/reaudit-evidence/governance-validation.json').read_text()))
if summary['ProtectedValidation']['Errors']: errors.append('PROTECTED_OR_GOVERNANCE_FAILURE')
if errors: summary['SaveXfileGate']='PENDING'
unit_dir=out/'unit-tests';unit_dir.mkdir(exist_ok=True)
for p in (root/'build/test-results/test').glob('TEST-*.xml'): shutil.copyfile(p,unit_dir/p.name)
(out / 'results.json').write_text(json.dumps(summary, indent=2) + '\n', encoding='utf-8')
git=['git','-c','safe.directory='+str(root)]
paths=subprocess.run(git+['diff','8ac4f3c','--name-only'],cwd=root,capture_output=True,text=True,check=True).stdout.splitlines()
paths+=subprocess.run(git+['ls-files','--others','--exclude-standard','--','docs/remake/scripts','docs/remake/reaudit-evidence/transactions'],cwd=root,capture_output=True,text=True,check=True).stdout.splitlines()
csvout('changed-files.csv',[dict(Path=p) for p in sorted(set(paths))])
csvout('artifact-hashes.csv',[dict(Path=p.relative_to(root).as_posix(),SHA256=sha(p)) for p in sorted(out.rglob('*'))
                            if p.is_file() and p!=out/'artifact-hashes.csv' and p.name not in {'jfr-events.json','summary-command.log'}])
print(json.dumps(summary, indent=2))
raise SystemExit(bool(errors))
