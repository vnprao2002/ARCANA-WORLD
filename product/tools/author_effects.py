"""Original Spark material, impact flipbook and editable synthesized audio sources.
No recordings, legacy assets, stock samples or Vanilla textures are inputs.
WAV sources require Vorbis export before use in Minecraft; they are not registered sounds.
"""
from pathlib import Path
import json
import math
import random
import struct
import wave
import zlib
import sys

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/arcanaworld'
SOURCE = ROOT / 'art_source'
PALETTE = [(78, 26, 29), (157, 47, 25), (232, 83, 24), (255, 156, 41), (255, 225, 134)]

def chunk(kind, data):
    return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data) & 0xffffffff)

def png(path, width, height, pixel):
    rows = bytearray()
    for y in range(height):
        rows.append(0)
        for x in range(width):
            rows.extend(pixel(x, y))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
                     + chunk(b'IDAT', zlib.compress(bytes(rows))) + chunk(b'IEND', b''))

def ribbon(x, y):
    # UV material for a curved world-space ribbon, not a stationary screen-space crescent.
    along = x / 31
    center = 7.5 + 1.1 * math.sin(x * .62) + .6 * math.sin(x * 1.9)
    thickness = 1.1 + 4.2 * math.sin(math.pi * along) ** .7
    distance = abs(y - center) / thickness
    if distance >= 1: return (0, 0, 0, 0)
    level = min(4, max(0, int((1 - distance) * 5)))
    return (*PALETTE[level], int(255 * min(1, (1 - distance) * 3)))

def impact(x, y):
    frame, py = divmod(y, 16)
    dx, dy = x - 7.5, py - 7.5
    r = math.hypot(dx, dy)
    angle = math.atan2(dy, dx)
    boundary = 2 + frame * 1.35 + 1.2 * math.cos(angle * 5 + frame * .6)
    thickness = 1.8 - frame * .25
    distance = abs(r - boundary)
    if distance > thickness or r > 7.5: return (0, 0, 0, 0)
    level = max(0, min(4, int((1 - distance / thickness) * 4)))
    return (*PALETTE[level], int((255 - 45 * frame) * (1 - distance / thickness)))

png(ASSETS / 'textures/vfx/fire/spark_ribbon.png', 32, 16, ribbon)
png(ASSETS / 'textures/vfx/fire/spark_impact.png', 16, 64, impact)
def freeze_icon(x, y):
    dx, dy = x-7, y-7
    arm = (dx == 0 and abs(dy) <= 6) or (dy == 0 and abs(dx) <= 6) or (abs(dx) == abs(dy) and abs(dx) <= 4)
    branches = (abs(dx) == 2 and abs(dy) == 4) or (abs(dy) == 2 and abs(dx) == 4)
    return (185, 235, 245, 255) if arm or branches else (0, 0, 0, 0)
png(ASSETS / 'textures/mob_effect/freeze.png', 16, 16, freeze_icon)
palette_file = SOURCE / 'effects/spark_palette.json'
palette_file.parent.mkdir(parents=True, exist_ok=True)
palette_file.write_text(json.dumps({'palette_rgb': PALETTE, 'generator': 'tools/author_effects.py',
                                  'status': 'CANDIDATE_NOT_ART_ACCEPTED'}, indent=2) + '\n', encoding='utf-8')

def audio(name, seconds, seed, mode):
    sample_rate = 44100
    rng = random.Random(seed)
    smooth = 0
    values = []
    for i in range(round(sample_rate * seconds)):
        t = i / sample_rate
        u = t / seconds
        noise = rng.uniform(-1, 1)
        smooth = .82 * smooth + .18 * noise
        if mode == 'cast':
            envelope = math.sin(math.pi * u) ** 1.5
            value = (.55 * (noise - smooth) + .3 * smooth + .15 * math.sin(2 * math.pi * (220 * t + 600 * t * t))) * envelope
        elif mode == 'impact':
            envelope = min(1, t / .003) * math.exp(-u * 6)
            value = (.65 * smooth + .2 * noise + .15 * math.sin(2 * math.pi * (95 * t - 45 * t * t))) * envelope
        elif mode == 'spider':
            envelope = math.sin(math.pi * u) ** .8
            value = (noise - smooth) * (.6 + .4 * math.sin(2 * math.pi * 47 * t)) * envelope
        elif mode == 'warning':
            envelope = math.sin(math.pi * ((u * 2) % 1)) ** 2 * (1 - .4 * u)
            value = (.8 * math.sin(2 * math.pi * (320 * t - 450 * t * t)) + .2 * smooth) * envelope
        else:
            envelope = min(1, t / .004) * math.exp(-u * 7)
            value = (.7 * math.sin(2 * math.pi * 690 * t) + .3 * math.sin(2 * math.pi * 1035 * t)) * envelope
        values.append(value)
    peak = max(abs(value) for value in values)
    path = SOURCE / 'audio' / (name + '.wav')
    path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(path), 'wb') as output:
        output.setnchannels(1); output.setsampwidth(2); output.setframerate(sample_rate)
        output.writeframes(b''.join(struct.pack('<h', round(value / peak * .65 * 32767)) for value in values))

audio('spark_release', .18, 1901, 'cast')
audio('spark_impact', .24, 1902, 'impact')
audio('caustic_spider_attack', .32, 1903, 'spider')
audio('interface_confirm', .12, 1904, 'ui')
audio('mana_depleted', .16, 1905, 'warning')
sys.path.insert(0, str(ROOT / '.tools/python'))
import soundfile
exports = {
    'spark_release': 'magic/fire/spark_release',
    'spark_impact': 'magic/fire/spark_impact',
    'caustic_spider_attack': 'entity/caustic_spider_attack',
    'interface_confirm': 'ui/confirm',
    'mana_depleted': 'ui/mana_depleted',
}
for source, export in exports.items():
    data, rate = soundfile.read(SOURCE / 'audio' / (source + '.wav'))
    output = ASSETS / 'sounds' / (export + '.ogg')
    output.parent.mkdir(parents=True, exist_ok=True)
    soundfile.write(output, data, rate, format='OGG', subtype='VORBIS')
    info = soundfile.info(output)
    assert info.format == 'OGG' and info.subtype == 'VORBIS' and info.frames == len(data)
(ASSETS / 'sounds.json').write_text(json.dumps({
    'skill.fire.spark_slash': {'sounds': ['arcanaworld:magic/fire/spark_release']},
    'skill.fire.spark_slash.impact': {'sounds': ['arcanaworld:magic/fire/spark_impact']},
    'ui.mana_depleted': {'sounds': ['arcanaworld:ui/mana_depleted']},
    'entity.caustic_spider.attack': {'sounds': ['arcanaworld:entity/caustic_spider_attack']},
}, indent=2) + '\n', encoding='utf-8')
(SOURCE / 'effects/provenance.json').write_text(json.dumps({
    'status': 'CANDIDATE_NOT_ART_ACCEPTED', 'generator': 'product/tools/author_effects.py',
    'inputs': 'Original equations, deterministic noise and authored color palette; no external samples',
    'material_contract': 'File03 Spark Slash + current VFX_ART_DIRECTION; geometry stays cosmetic',
    'audio': 'Original mono PCM 44.1kHz 16-bit sources, exported and verified as OGG/Vorbis',
    'encoder': 'SoundFile0.13.1, workspace-only official PyPI Windows wheel; SHA256 1e70a05a0626524a69e9f0f4dd2ec174b4e9567f4d8b6c11d38b5c289be36ee9',
    'limitations': 'Minecraft renderer/confirmed-hit routing exists; final motion, mix and art acceptance remain pending'
}, indent=2) + '\n', encoding='utf-8')
print('Authored ribbon/impact materials and five original PCM sources; five OGG/Vorbis exports verified.')
