"""Copy the current real-client evidence before an art iteration, without relabelling test results."""
from pathlib import Path
import hashlib, json, shutil

root = Path(__file__).resolve().parents[2]
target = root / 'docs/remake/gui-evidence/art_before'
target.mkdir(parents=True, exist_ok=True)
rows = []
paths = list((root / 'run-interface-validation/screenshots').glob('interface_case_*.png'))
paths += [root / 'run-interface-validation/interface-validation.json', root / 'run-playable-validation/playable-validation.json']
# Only the three captures belonging to the latest failed combat run. Other names may be older runs.
paths += [root / 'run-playable-validation/screenshots' / name for name in ('registration_new.png', 'registration_ready.png', 'training_started.png')]
paths += [root / 'src/main/resources/assets/arcanaworld/textures/gui/interface_widgets.png']
for source in paths:
    if not source.is_file():
        continue
    relative = source.relative_to(root)
    output = target / relative
    digest = hashlib.sha256(source.read_bytes()).hexdigest()
    if output.exists() and hashlib.sha256(output.read_bytes()).hexdigest() != digest:
        raise SystemExit('Refusing to replace an existing baseline: ' + str(output))
    output.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(source, output)
    rows.append(dict(source=relative.as_posix(), sha256=digest, sourceModifiedNs=source.stat().st_mtime_ns))
(target / 'provenance.json').write_text(json.dumps(dict(
    scope='BEFORE_ART_REWORK; REAL_FRAMEBUFFERS; NOT_ART_ACCEPTED',
    gameplay='Latest run FAIL_COMBAT, not implied PASS by Gradle exit code', files=rows), indent=2) + '\n', encoding='utf-8')
print('Preserved', len(rows), 'baseline files')
