"""Original hybrid VFX PNG textures, flipbooks, and synthesized OGG/Vorbis audio sources."""
from pathlib import Path
import json
import math
import random
import struct
import sys
import wave

sys.path.insert(0, str(Path(__file__).resolve().parent))
from pixel_kit import Canvas, clamp_byte

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'build/magitech/assets/arcanaworld'
SOURCE = ROOT / 'build/magitech/art_source'
PALETTE = [(78, 26, 29), (157, 47, 25), (232, 83, 24), (255, 156, 41), (255, 225, 134)]


def make_spark_ribbon():
    c = Canvas(64, 32)
    for y in range(32):
        for x in range(64):
            u = x / 63.0
            center = 15.5 + 2.0 * math.sin(x * 0.35) + 1.0 * math.sin(x * 0.9)
            thick = 2.0 + 9.2 * (math.sin(math.pi * u) ** 0.65)
            d = abs(y - center) / max(0.5, thick)
            if d >= 1.0:
                continue
            level = min(4, max(0, int((1.0 - d) * 5)))
            alpha = clamp_byte(255 * min(1.0, (1.0 - d) * 2.4) * math.sin(math.pi * u) ** 0.35)
            c.put(x, y, (*PALETTE[level], alpha))
    c.save_png(ASSETS / 'textures/vfx/fire/spark_ribbon.png')


def make_spark_impact():
    c = Canvas(32, 128)
    for frame in range(4):
        for py in range(32):
            for px in range(32):
                dx, dy = px - 15.5, py - 15.5
                r = math.hypot(dx, dy)
                ang = math.atan2(dy, dx)
                boundary = 4.0 + frame * 2.7 + 2.2 * math.cos(ang * 5 + frame * 0.7)
                thick = 3.2 - frame * 0.45
                d = abs(r - boundary)
                if d <= thick and r <= 15.2:
                    t = 1.0 - d / thick
                    level = min(4, max(0, int(t * 4.9)))
                    alpha = clamp_byte((255 - 42 * frame) * t)
                    c.put(px, frame * 32 + py, (*PALETTE[level], alpha))
    c.save_png(ASSETS / 'textures/vfx/fire/spark_impact.png')


def make_magic_circle_outer():
    c = Canvas(128, 128)
    cx, cy = 63.5, 63.5
    for y in range(128):
        for x in range(128):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            ang = math.atan2(dy, dx)
            a = 0.0
            # Outer double rings
            if abs(r - 58.0) < 1.8:
                a = max(a, 1.0 - abs(r - 58.0) / 1.8)
            if abs(r - 51.0) < 1.3:
                a = max(a, (1.0 - abs(r - 51.0) / 1.3) * 0.85)
            # Runic tick band between r=51 and r=58
            if 51.5 <= r <= 57.5:
                seg = ((ang + math.pi) / (2 * math.pi)) * 24.0
                frac = seg - math.floor(seg)
                if frac < 0.28 or (0.45 < frac < 0.62 and 53.0 <= r <= 56.0):
                    a = max(a, 0.75)
            # Inner geometric 12-tick band at r=40
            if abs(r - 40.0) < 1.2:
                a = max(a, (1.0 - abs(r - 40.0) / 1.2) * 0.65)
            # 4 cardinal arcane diamonds at r=54.5
            for k in range(4):
                ka = k * math.pi / 2.0
                kx, ky = cx + math.cos(ka) * 54.5, cy + math.sin(ka) * 54.5
                kd = abs(x - kx) + abs(y - ky)
                if kd < 4.5:
                    a = max(a, 1.0 - kd / 4.5)
            if a > 0.01:
                v = clamp_byte(215 + 40 * a)
                c.put(x, y, (v, v, 255, clamp_byte(255 * min(1.0, a))))
    c.save_png(ASSETS / 'textures/vfx/core/magic_circle_outer.png')


def make_magic_circle_inner():
    c = Canvas(128, 128)
    cx, cy = 63.5, 63.5
    # Two rotated squares forming an octagram + center ring
    def seg_dist(px, py, x1, y1, x2, y2):
        vx, vy = x2 - x1, y2 - y1
        wx, wy = px - x1, py - y1
        l2 = vx * vx + vy * vy
        t = max(0.0, min(1.0, (wx * vx + wy * vy) / l2)) if l2 > 0 else 0.0
        return math.hypot(px - (x1 + t * vx), py - (y1 + t * vy))

    polys = []
    for offset in (0.0, math.pi / 4.0):
        pts = [(cx + math.cos(offset + i * math.pi / 2.0) * 44.0, cy + math.sin(offset + i * math.pi / 2.0) * 44.0) for i in range(4)]
        polys.append(pts)

    for y in range(128):
        for x in range(128):
            r = math.hypot(x - cx, y - cy)
            a = 0.0
            if abs(r - 24.0) < 1.5:
                a = max(a, (1.0 - abs(r - 24.0) / 1.5) * 0.9)
            if abs(r - 12.0) < 1.2:
                a = max(a, (1.0 - abs(r - 12.0) / 1.2) * 0.8)
            for pts in polys:
                for p1, p2 in zip(pts, pts[1:] + pts[:1]):
                    d = seg_dist(x, y, p1[0], p1[1], p2[0], p2[1])
                    if d < 1.8:
                        a = max(a, (1.0 - d / 1.8) * 0.9)
            if r < 10.0:
                a = max(a, ((1.0 - r / 10.0) ** 2.0) * 0.65)
            if a > 0.01:
                c.put(x, y, (245, 245, 255, clamp_byte(255 * min(1.0, a))))
    c.save_png(ASSETS / 'textures/vfx/core/magic_circle_inner.png')


def make_ultimate_crown_sigil():
    c = Canvas(128, 128)
    cx, cy = 63.5, 63.5
    for y in range(128):
        for x in range(128):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            ang = math.atan2(dy, dx)
            a = 0.0
            # 8-point heroic starburst
            star = 24.0 + 34.0 * (abs(math.cos(ang * 4.0)) ** 3.2)
            if r <= star:
                a = max(a, (1.0 - r / star) ** 1.2 * 0.92)
            if abs(r - 48.0) < 2.2:
                a = max(a, (1.0 - abs(r - 48.0) / 2.2) * 0.95)
            if abs(r - 58.0) < 1.4:
                a = max(a, (1.0 - abs(r - 58.0) / 1.4) * 0.65)
            if a > 0.01:
                c.put(x, y, (255, 252, 240, clamp_byte(255 * min(1.0, a))))
    c.save_png(ASSETS / 'textures/vfx/core/ultimate_crown_sigil.png')


def make_telegraph_ring():
    c = Canvas(128, 128)
    cx, cy = 63.5, 63.5
    for y in range(128):
        for x in range(128):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            ang = math.atan2(dy, dx)
            a = 0.0
            if abs(r - 58.0) < 2.4:
                a = max(a, 1.0 - abs(r - 58.0) / 2.4)
            if abs(r - 51.0) < 1.0:
                seg = ((ang + math.pi) / (2 * math.pi)) * 16.0
                if (seg - math.floor(seg)) < 0.6:
                    a = max(a, (1.0 - abs(r - 51.0) / 1.0) * 0.7)
            if r < 51.0:
                # Subtle radial gradient fill inside targeting boundary
                a = max(a, 0.08 + 0.16 * ((r / 51.0) ** 2.2))
            if a > 0.01:
                c.put(x, y, (255, 255, 255, clamp_byte(255 * min(1.0, a))))
    c.save_png(ASSETS / 'textures/vfx/core/telegraph_ring.png')


def make_telegraph_grid():
    c = Canvas(64, 64)
    for y in range(64):
        for x in range(64):
            border = x < 2 or x >= 62 or y < 2 or y >= 62
            diag = abs(((x + y) % 16) - 8) <= 0 or abs(((x - y) % 16) - 8) <= 0
            a = 0.85 if border else (0.28 if diag else 0.10)
            c.put(x, y, (255, 255, 255, clamp_byte(255 * a)))
    c.save_png(ASSETS / 'textures/vfx/core/telegraph_grid.png')


def make_slash_crescent():
    c = Canvas(64, 32)
    for y in range(32):
        for x in range(64):
            u = x / 63.0
            center = 16.0 + 2.2 * math.sin(u * math.pi)
            thick = 1.6 + 10.5 * (math.sin(math.pi * u) ** 0.55)
            d = abs(y - center) / max(0.5, thick)
            if d >= 1.0:
                continue
            wisp = 0.85 + 0.15 * math.sin(x * 0.7 + y * 0.8)
            core = max(0.0, 1.0 - d)
            alpha = clamp_byte(255 * min(1.0, (core ** 0.7) * 1.4) * (math.sin(math.pi * u) ** 0.3) * wisp)
            bright = clamp_byte(195 + 60 * core)
            c.put(x, y, (bright, bright, 255, alpha))
    c.save_png(ASSETS / 'textures/vfx/core/slash_crescent.png')


def make_beam_core():
    c = Canvas(64, 32)
    for y in range(32):
        d = abs(y - 15.5) / 15.5
        for x in range(64):
            streak = 0.82 + 0.18 * math.sin(x * 0.45 + y * 0.6)
            core = max(0.0, 1.0 - d)
            a = clamp_byte(255 * (core ** 1.4) * streak)
            v = clamp_byte(180 + 75 * (core ** 2.0))
            c.put(x, y, (v, v, 255, a))
    c.save_png(ASSETS / 'textures/vfx/core/beam_core.png')


def make_pillar_column():
    c = Canvas(64, 64)
    for y in range(64):
        vf = math.sin(math.pi * (y / 63.0)) ** 0.35
        for x in range(64):
            d = abs(x - 31.5) / 31.5
            core = max(0.0, 1.0 - d)
            rune = 0.78 + 0.22 * math.sin(y * 0.55 + abs(x - 31.5) * 0.7)
            a = clamp_byte(255 * (core ** 1.25) * vf * rune)
            c.put(x, y, (245, 248, 255, a))
    c.save_png(ASSETS / 'textures/vfx/core/pillar_column.png')


def make_vortex_spiral():
    c = Canvas(128, 128)
    cx, cy = 63.5, 63.5
    for y in range(128):
        for x in range(128):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            if r > 61.0:
                continue
            ang = math.atan2(dy, dx)
            spiral = 0.5 + 0.5 * math.sin(ang * 4.0 + r * 0.28)
            falloff = math.sin(math.pi * (r / 61.0)) ** 0.7
            a = clamp_byte(255 * (spiral ** 1.6) * falloff * 0.95)
            c.put(x, y, (245, 248, 255, a))
    c.save_png(ASSETS / 'textures/vfx/core/vortex_spiral.png')


def make_meteor_shell():
    c = Canvas(64, 32)
    rng = random.Random(4242)
    for y in range(32):
        for x in range(64):
            crack = abs(math.sin(x * 0.35 + math.cos(y * 0.45) * 2.0))
            hot = 1.0 if crack < 0.22 else (0.35 + 0.2 * rng.random())
            v = clamp_byte(80 + 175 * hot)
            c.put(x, y, (v, clamp_byte(v * (0.95 if hot > 0.8 else 0.75)), clamp_byte(v * 0.7), 255))
    c.save_png(ASSETS / 'textures/vfx/core/meteor_shell.png')


def make_impact_burst():
    c = Canvas(32, 128)
    for frame in range(4):
        for py in range(32):
            for px in range(32):
                dx, dy = px - 15.5, py - 15.5
                r = math.hypot(dx, dy)
                ang = math.atan2(dy, dx)
                spikes = 4.5 + frame * 2.4 + 3.0 * abs(math.cos(ang * 6.0 + frame * 0.5))
                if r <= spikes and r <= 15.5:
                    t = 1.0 - r / spikes
                    fade = 1.0 - frame * 0.22
                    c.put(px, frame * 32 + py, (255, 252, 245, clamp_byte(255 * (t ** 0.7) * fade)))
    c.save_png(ASSETS / 'textures/vfx/core/impact_burst.png')


def make_shockwave_ring():
    c = Canvas(32, 128)
    for frame in range(4):
        rad = 4.0 + frame * 3.1
        thick = 2.6 - frame * 0.35
        for py in range(32):
            for px in range(32):
                r = math.hypot(px - 15.5, py - 15.5)
                d = abs(r - rad)
                if d <= thick and r <= 15.5:
                    t = 1.0 - d / thick
                    c.put(px, frame * 32 + py, (255, 255, 255, clamp_byte((245 - frame * 40) * t)))
    c.save_png(ASSETS / 'textures/vfx/core/shockwave_ring.png')


def make_rune_spark():
    c = Canvas(16, 64)
    for frame in range(4):
        scale = 2.5 + frame * 1.1
        for py in range(16):
            for px in range(16):
                dx, dy = abs(px - 7.5), abs(py - 7.5)
                d = (dx + dy) / scale
                if d <= 1.0:
                    c.put(px, frame * 16 + py, (255, 255, 255, clamp_byte((245 - frame * 40) * (1.0 - d))))
    c.save_png(ASSETS / 'textures/vfx/core/rune_spark.png')


make_spark_ribbon()
make_spark_impact()
make_magic_circle_outer()
make_magic_circle_inner()
make_ultimate_crown_sigil()
make_telegraph_ring()
make_telegraph_grid()
make_slash_crescent()
make_beam_core()
make_pillar_column()
make_vortex_spiral()
make_meteor_shell()
make_impact_burst()
make_shockwave_ring()
make_rune_spark()

palette_file = SOURCE / 'effects/spark_palette.json'
palette_file.parent.mkdir(parents=True, exist_ok=True)
palette_file.write_text(
    json.dumps({
        'palette_rgb': PALETTE,
        'generator': 'tools/author_effects.py',
        'status': 'CANDIDATE_NOT_ART_ACCEPTED',
    }, indent=2) + '\n',
    encoding='utf-8',
)


def audio(name, seconds, seed, mode):
    sample_rate = 44100
    rng = random.Random(seed)
    smooth = 0.0
    values = []
    for i in range(round(sample_rate * seconds)):
        t = i / sample_rate
        u = t / seconds
        noise = rng.uniform(-1, 1)
        smooth = 0.82 * smooth + 0.18 * noise
        if mode == 'cast':
            envelope = math.sin(math.pi * u) ** 1.5
            value = (0.55 * (noise - smooth) + 0.3 * smooth + 0.15 * math.sin(2 * math.pi * (220 * t + 600 * t * t))) * envelope
        elif mode == 'impact':
            envelope = min(1, t / 0.003) * math.exp(-u * 6)
            value = (0.65 * smooth + 0.2 * noise + 0.15 * math.sin(2 * math.pi * (95 * t - 45 * t * t))) * envelope
        elif mode == 'spider':
            envelope = math.sin(math.pi * u) ** 0.8
            value = (noise - smooth) * (0.6 + 0.4 * math.sin(2 * math.pi * 47 * t)) * envelope
        elif mode == 'warning':
            envelope = math.sin(math.pi * ((u * 2) % 1)) ** 2 * (1 - 0.4 * u)
            value = (0.8 * math.sin(2 * math.pi * (320 * t - 450 * t * t)) + 0.2 * smooth) * envelope
        elif mode == 'ult_charge':
            envelope = (u ** 0.8) * (1.0 - 0.15 * (u ** 4))
            freq = 160 + 440 * (u ** 1.4)
            value = (0.5 * math.sin(2 * math.pi * freq * t) + 0.3 * math.sin(2 * math.pi * freq * 1.5 * t) + 0.2 * smooth) * envelope
        elif mode == 'ult_release':
            envelope = min(1.0, t / 0.005) * math.exp(-u * 3.8)
            sub = math.sin(2 * math.pi * (120 * t * math.exp(-u * 1.8)))
            chime = math.sin(2 * math.pi * 780 * t) * math.exp(-u * 7.0)
            value = (0.55 * sub + 0.28 * smooth + 0.17 * chime) * envelope
        elif mode == 'stance':
            envelope = min(1.0, t / 0.004) * math.exp(-u * 8.0)
            value = (0.55 * math.sin(2 * math.pi * 520 * t) + 0.35 * math.sin(2 * math.pi * 780 * t) + 0.1 * noise) * envelope
        elif mode == 'telegraph':
            envelope = min(1.0, t / 0.003) * math.exp(-u * 9.0)
            value = (0.65 * math.sin(2 * math.pi * 660 * t) + 0.35 * math.sin(2 * math.pi * 990 * t)) * envelope
        elif mode == 'generic_cast':
            envelope = math.sin(math.pi * u) ** 1.3
            value = (0.45 * smooth + 0.35 * math.sin(2 * math.pi * (300 + 260 * u) * t) + 0.2 * (noise - smooth)) * envelope
        else:
            envelope = min(1, t / 0.004) * math.exp(-u * 7)
            value = (0.7 * math.sin(2 * math.pi * 690 * t) + 0.3 * math.sin(2 * math.pi * 1035 * t)) * envelope
        values.append(value)
    peak = max(abs(value) for value in values)
    path = SOURCE / 'audio' / (name + '.wav')
    path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(path), 'wb') as output:
        output.setnchannels(1)
        output.setsampwidth(2)
        output.setframerate(sample_rate)
        output.writeframes(b''.join(struct.pack('<h', round(value / peak * 0.65 * 32767)) for value in values))


audio('spark_release', 0.18, 1901, 'cast')
audio('spark_impact', 0.24, 1902, 'impact')
audio('caustic_spider_attack', 0.32, 1903, 'spider')
audio('interface_confirm', 0.12, 1904, 'ui')
audio('mana_depleted', 0.16, 1905, 'warning')
audio('cast_generic', 0.22, 1906, 'generic_cast')
audio('skill_impact', 0.24, 1907, 'impact')
audio('ultimate_charge', 0.65, 1908, 'ult_charge')
audio('ultimate_release', 0.60, 1909, 'ult_release')
audio('stance_toggle', 0.18, 1910, 'stance')
audio('telegraph_confirm', 0.10, 1911, 'telegraph')

sys.path.insert(0, str(ROOT / '.tools/python'))
import soundfile

exports = {
    'spark_release': 'magic/fire/spark_release',
    'spark_impact': 'magic/fire/spark_impact',
    'caustic_spider_attack': 'entity/caustic_spider_attack',
    'interface_confirm': 'ui/confirm',
    'mana_depleted': 'ui/mana_depleted',
    'cast_generic': 'magic/common/cast_generic',
    'skill_impact': 'magic/common/skill_impact',
    'ultimate_charge': 'magic/common/ultimate_charge',
    'ultimate_release': 'magic/common/ultimate_release',
    'stance_toggle': 'magic/common/stance_toggle',
    'telegraph_confirm': 'ui/telegraph_confirm',
}
for source, export in exports.items():
    data, rate = soundfile.read(SOURCE / 'audio' / (source + '.wav'))
    output = ASSETS / 'sounds' / (export + '.ogg')
    output.parent.mkdir(parents=True, exist_ok=True)
    soundfile.write(output, data, rate, format='OGG', subtype='VORBIS')
    info = soundfile.info(output)
    assert info.format == 'OGG' and info.subtype == 'VORBIS' and info.frames == len(data)

(ASSETS / 'sounds.json').write_text(
    json.dumps({
        'skill.fire.spark_slash': {'sounds': ['arcanaworld:magic/fire/spark_release']},
        'skill.fire.spark_slash.impact': {'sounds': ['arcanaworld:magic/fire/spark_impact']},
        'skill.common.cast': {'sounds': ['arcanaworld:magic/common/cast_generic']},
        'skill.common.impact': {'sounds': ['arcanaworld:magic/common/skill_impact']},
        'skill.ultimate.charge': {'sounds': ['arcanaworld:magic/common/ultimate_charge']},
        'skill.ultimate.release': {'sounds': ['arcanaworld:magic/common/ultimate_release']},
        'passive.stance.toggle': {'sounds': ['arcanaworld:magic/common/stance_toggle']},
        'ui.confirm': {'sounds': ['arcanaworld:ui/confirm']},
        'ui.mana_depleted': {'sounds': ['arcanaworld:ui/mana_depleted']},
        'ui.telegraph_confirm': {'sounds': ['arcanaworld:ui/telegraph_confirm']},
        'entity.caustic_spider.attack': {'sounds': ['arcanaworld:entity/caustic_spider_attack']},
    }, indent=2) + '\n',
    encoding='utf-8',
)
(SOURCE / 'effects/provenance.json').write_text(
    json.dumps({
        'status': 'CANDIDATE_NOT_ART_ACCEPTED',
        'generator': 'product/tools/author_effects.py',
        'inputs': 'Original equations, deterministic noise and authored color palette; no external samples',
        'material_contract': 'File03 + VFX_ART_DIRECTION; geometry stays cosmetic',
        'audio': 'Original mono PCM 44.1kHz 16-bit sources, exported and verified as OGG/Vorbis',
        'outputs': '15 hybrid VFX PNG textures/flipbooks + 11 OGG/Vorbis sound cues',
    }, indent=2) + '\n',
    encoding='utf-8',
)
print('Authored 15 VFX PNG textures/flipbooks and 11 OGG/Vorbis sound cues.')
