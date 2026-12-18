"""Analyze measured channels and JFR samples without pooling percentiles or asserting a causal A/B result."""
from pathlib import Path
import collections, csv, datetime, json, re, subprocess, xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[3]
out = root / 'docs/remake/reaudit-evidence/transactions/profile'
raw = out / 'jfr-events.json'
if not raw.exists():
    with raw.open('w', encoding='utf-8') as f:
        subprocess.run(['jfr', 'print', '--json', '--events', 'jdk.GarbageCollection,jdk.GCPhasePause,jdk.ExecutionSample,jdk.NativeMethodSample,jdk.FileWrite,jdk.FileRead', str(out/'server.jfr')], stdout=f, check=True)
events = json.loads(raw.read_text(encoding='utf-8-sig'))['recording']['events']
def millis(duration): return float(duration.removeprefix('PT').removesuffix('S')) * 1000
counts = collections.Counter(e['type'] for e in events)
pauses = [millis(e['values']['duration']) for e in events if e['type'] == 'jdk.GCPhasePause']
server_samples, force_samples = collections.Counter(), 0
for e in events:
    values = e['values']
    if values.get('sampledThread', {}).get('javaName') != 'Server thread': continue
    frames = values.get('stackTrace', {}).get('frames', [])
    names = [f['method']['type']['name'].replace('/', '.') + '.' + f['method']['name'] for f in frames]
    if names: server_samples[names[0]] += 1
    if any('FileDispatcherImpl.force' in n or 'FileChannelImpl.force' in n for n in names): force_samples += 1
boots, channels = [], []
for boot in ['one', 'two']:
    log = (out/f'boot-{boot}.log').read_text(encoding='utf-8')
    xml = ET.parse(out/f'boot-{boot}.xml')
    metrics = json.loads(re.search(r'\[PERSISTENCE-METRICS\] (\{.*\})', log)[1])
    (out/f'boot-{boot}-latencies.json').write_text(json.dumps(metrics, indent=2)+'\n', encoding='utf-8')
    for channel, values in metrics.items(): channels.append(dict(Boot=boot, Channel=channel, **values))
    witness = re.search(r'PASSIVE-PERSISTENCE\] (SEEDED|RESTORED) all4types clock=(\d+)', log)
    boots.append(dict(Boot=boot, Tests=len(xml.findall('.//testcase')), Failures=len(xml.findall('.//failure')),
                      Witness=witness[1], Clock=int(witness[2]), SpikesAbove20ms=re.findall(r'\[PERF\].*', log)))
assert all(b['Tests']==22 and b['Failures']==0 for b in boots)
assert boots[0]['Witness']=='SEEDED' and boots[1]['Witness']=='RESTORED' and boots[1]['Clock']>boots[0]['Clock']
with (out/'latency-channels.csv').open('w', newline='', encoding='utf-8') as f:
    writer=csv.DictWriter(f, fieldnames=list(channels[0]));writer.writeheader();writer.writerows(channels)
summary=dict(Boots=boots, JfrEventCounts=dict(counts), GcPauseCount=len(pauses),
             GcPauseMaxMs=max(pauses, default=0), GcPauseSumMs=sum(pauses),
             ServerForceStackSamples=force_samples, ServerTopSampleFrames=server_samples.most_common(12),
             Historical164msSpikeCause='UNDETERMINED: no JFR existed for that earlier run',
             Scope='Accelerated Minecraft GameTests, embedded actors; ENDtick excludes transaction callbacks',
             Comparison='Not a controlled baseline/refined A/B scene; rare synchronous journal IO stalls remain measured',
             OfficialBudgetAccepted=False, FullWorkload='DEFERRED_R7_R8', ClientRendering='NOT_RUN', RealNetwork='OWNER_DEFERRED_EULA')
(out/'analysis.json').write_text(json.dumps(summary, indent=2)+'\n', encoding='utf-8')
print(json.dumps(summary, indent=2))
