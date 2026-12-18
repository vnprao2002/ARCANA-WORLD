"""Original Magitech UI atlas, Mod Icon (128x128), and ARCANA WORLD Logo banner."""
from pathlib import Path
import json
import math
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from pixel_kit import Canvas, MaskBuffer, hex_rgb, mix_rgb

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'build/magitech/assets/arcanaworld'


def author_mod_icon():
    c = Canvas(128, 128)
    # Outer obsidian shield plate with beveled copper/steel trim
    c.bevel_box(
        4, 4, 120, 120,
        fill=(14, 19, 28, 255),
        hi=(196, 138, 86, 255),
        lo=(78, 46, 26, 255),
        outline=(7, 9, 14, 255),
        cut_corners=True,
    )
    c.bevel_box(
        9, 9, 110, 110,
        fill=(10, 14, 22, 255),
        hi=(62, 82, 102, 255),
        lo=(22, 30, 42, 255),
        outline=(6, 8, 12, 255),
        cut_corners=True,
    )
    # Corner rivets + cyan inlays
    for rx, ry in ((14, 14), (110, 14), (14, 110), (110, 110)):
        c.rect(rx, ry, 4, 4, (214, 152, 92, 255))
        c.put(rx + 1, ry + 1, (90, 232, 236, 255))

    # Deep cyan arcane radial aura
    c.glow_circle(64, 64, 52, (42, 188, 206), strength=0.45, power=1.7)
    c.glow_circle(64, 64, 28, (240, 188, 92), strength=0.30, power=1.8)

    # Outer copper astrolabe ring & inner runic ring
    c.ring(64, 64, 44, 2.8, (188, 126, 68, 255))
    c.ring(64, 64, 44, 1.0, (250, 208, 142, 255))
    c.ring(64, 64, 34, 1.4, (74, 212, 218, 220))
    for i in range(12):
        a = i * math.pi / 6
        px = round(64 + math.cos(a) * 39)
        py = round(64 + math.sin(a) * 39)
        c.rect(px - 1, py - 1, 3, 3, (112, 244, 245, 255) if i % 3 == 0 else (232, 174, 102, 255))

    # Heroic central arcane diamond crystal + 4-point star
    m = MaskBuffer(128, 128)
    m.polygon([(64, 20), (74, 54), (108, 64), (74, 74), (64, 108), (54, 74), (20, 64), (54, 54)], 'main')
    m.polygon([(64, 36), (70, 58), (92, 64), (70, 70), (64, 92), (58, 70), (36, 64), (58, 58)], 'light')
    m.shade_onto(
        c,
        shadow_rgb=(28, 102, 128),
        main_rgb=(76, 222, 228),
        light_rgb=(188, 255, 252),
        core_rgb=(255, 250, 228),
        outline_rgb=(10, 16, 24),
    )
    c.save_png(ASSETS / 'icon.png')


# 5x7 crisp pixel font for ARCANA WORLD banner logo
FONT_5X7 = {
    'A': ['01110', '10001', '10001', '11111', '10001', '10001', '10001'],
    'R': ['11110', '10001', '10001', '11110', '10100', '10010', '10001'],
    'C': ['01111', '10000', '10000', '10000', '10000', '10000', '01111'],
    'N': ['10001', '11001', '10101', '10011', '10001', '10001', '10001'],
    'W': ['10001', '10001', '10001', '10101', '10101', '11011', '10001'],
    'O': ['01110', '10001', '10001', '10001', '10001', '10001', '01110'],
    'L': ['10000', '10000', '10000', '10000', '10000', '10000', '11111'],
    'D': ['11110', '10001', '10001', '10001', '10001', '10001', '11110'],
    ' ': ['00000', '00000', '00000', '00000', '00000', '00000', '00000'],
}


def author_banner_logo():
    c = Canvas(208, 40)
    # Subtle backdrop bar with beveled copper hairline
    c.bevel_box(2, 4, 204, 32, (14, 19, 28, 220), (168, 114, 66, 230), (62, 38, 22, 230), (8, 10, 16, 240), cut_corners=True)
    c.glow_circle(22, 20, 16, (72, 224, 230), strength=0.55, power=1.7)
    c.glow_circle(114, 20, 48, (220, 158, 80), strength=0.18, power=2.0)

    # Mini astrolabe crest on left
    c.ring(22, 20, 12, 1.3, (214, 150, 86, 255))
    c.ring(22, 20, 8, 0.9, (92, 234, 240, 220))
    crest = MaskBuffer(208, 40)
    crest.polygon([(22, 8), (25, 17), (34, 20), (25, 23), (22, 32), (19, 23), (10, 20), (19, 17)], 'light')
    crest.shade_onto(c, (24, 92, 118), (82, 226, 232), (196, 255, 252), (255, 252, 232))

    # Shaded pixel-art "ARCANA WORLD" lettering (2x pixel scale -> 10x14 per char)
    title = 'ARCANA WORLD'
    text_mask = MaskBuffer(208, 40)
    ox, oy = 44, 13
    for idx, ch in enumerate(title):
        glyph = FONT_5X7[ch]
        gx = ox + idx * 13
        for r, row in enumerate(glyph):
            for col, bit in enumerate(row):
                if bit == '1':
                    tag = 'light' if r < 2 else ('dark' if r >= 5 else 'main')
                    for dy in (0, 1):
                        for dx in (0, 1):
                            text_mask.mark(gx + col * 2 + dx, oy + r * 2 + dy, tag)
    text_mask.shade_onto(
        c,
        shadow_rgb=(122, 74, 34),
        main_rgb=(218, 166, 98),
        light_rgb=(255, 236, 178),
        core_rgb=(255, 250, 224),
        outline_rgb=(9, 11, 16),
    )
    # Subtle teal rule line beneath text
    c.rect(44, 30, 152, 1, (72, 212, 218, 180))
    c.save_png(ASSETS / 'textures/gui/arcana_logo.png')


def author_magitech_widgets():
    # 256x256 Magitech UI sprite sheet
    c = Canvas(256, 256)

    # 1) (0, 0, 48, 48): 9-slice Main Magitech Panel (outer drop shadow + copper bevel + slate etched plate)
    c.rect(2, 2, 46, 46, (6, 8, 12, 160))
    c.bevel_box(0, 0, 46, 46, (19, 26, 37, 245), (196, 134, 82, 255), (82, 48, 26, 255), (9, 12, 17, 255), cut_corners=True)
    c.bevel_box(3, 3, 40, 40, (15, 21, 31, 255), (10, 14, 21, 255), (42, 56, 74, 255), None, cut_corners=False)
    for py in range(5, 41):
        for px in range(5, 41):
            if (px + py) % 8 == 0:
                c.blend(px, py, (28, 40, 56, 45))
    for rx, ry in ((3, 3), (41, 3), (3, 41), (41, 41)):
        c.rect(rx, ry, 2, 2, (238, 182, 112, 255))
        c.put(rx + 1, ry + 1, (82, 226, 232, 255))

    # 2) (48, 0, 48, 48): 9-slice Deep Recessed Sub-Panel
    c.bevel_box(48, 0, 48, 48, (11, 15, 23, 240), (7, 10, 16, 255), (52, 68, 88, 255), (18, 25, 36, 255), cut_corners=True)
    c.bevel_box(50, 2, 44, 44, (11, 15, 23, 255), (72, 198, 206, 90), (24, 34, 48, 180), None, cut_corners=False)

    # 3) (96, 0, 24, 24): Normal Recessed Skill Socket
    c.bevel_box(96, 0, 24, 24, (14, 19, 28, 245), (112, 134, 152, 255), (36, 45, 58, 255), (8, 10, 15, 255), cut_corners=True)
    c.bevel_box(98, 2, 20, 20, (10, 14, 21, 255), (7, 9, 14, 255), (32, 42, 56, 255), None, cut_corners=False)
    for rx, ry in ((97, 1), (118, 1), (97, 22), (118, 22)):
        c.put(rx, ry, (186, 124, 68, 255))

    # 4) (120, 0, 24, 24): Highlighted / Aiming Skill Socket
    c.bevel_box(120, 0, 24, 24, (16, 24, 36, 250), (116, 244, 246, 255), (38, 118, 134, 255), (10, 14, 22, 255), cut_corners=True)
    c.bevel_box(122, 2, 20, 20, (11, 17, 26, 255), (42, 172, 186, 180), (20, 56, 68, 255), None, cut_corners=False)

    # 5) (144, 0, 28, 28): Passive Octagonal Medallion Socket
    for py in range(28):
        for px in range(28):
            dx = abs(px - 13.5)
            dy = abs(py - 13.5)
            oct_d = max(dx, dy, (dx + dy) * 0.72)
            if oct_d <= 13.5:
                if oct_d >= 12.4:
                    c.put(144 + px, py, (8, 11, 16, 255))
                elif oct_d >= 10.6:
                    tl = (px + py) < 27
                    c.put(144 + px, py, (108, 224, 228, 255) if tl else (42, 98, 114, 255))
                elif oct_d >= 9.6:
                    c.put(144 + px, py, (12, 16, 24, 255))
                else:
                    c.put(144 + px, py, (13, 18, 27, 245))

    # 6) (172, 0, 32, 32): Ultimate Gilded Crowned Socket
    c.bevel_box(172, 2, 32, 28, (20, 15, 28, 250), (255, 218, 118, 255), (130, 74, 28, 255), (11, 8, 16, 255), cut_corners=True)
    c.bevel_box(175, 5, 26, 22, (11, 10, 19, 255), (192, 128, 56, 255), (62, 36, 18, 255), None, cut_corners=False)
    # Crown crest & gem
    for cx, cy in ((187, 0), (188, 0), (186, 1), (187, 1), (188, 1), (189, 1)):
        c.put(cx, cy, (255, 228, 134, 255))
    c.put(187, 1, (106, 246, 250, 255))
    c.put(188, 1, (106, 246, 250, 255))
    c.glow_circle(188, 16, 11, (255, 198, 86), strength=0.35, power=1.8)

    # 7) (204, 0, 28, 28): School Emblem Astrolabe Pedestal
    for py in range(28):
        for px in range(28):
            d = math.hypot(px - 13.5, py - 13.5)
            if d <= 13.6:
                if d >= 12.5:
                    c.put(204 + px, py, (8, 10, 16, 255))
                elif d >= 10.8:
                    c.put(204 + px, py, (206, 146, 86, 255) if (px + py) < 27 else (98, 60, 32, 255))
                else:
                    c.put(204 + px, py, (13, 18, 26, 250))

    # 8) (0, 48, 128, 12): Mana Bar Track
    c.bevel_box(0, 48, 128, 12, (9, 14, 21, 255), (176, 120, 72, 255), (68, 42, 24, 255), (6, 8, 12, 255), cut_corners=True)
    c.rect(2, 50, 124, 8, (10, 15, 22, 255))
    for tick in (32, 64, 96):
        c.rect(tick, 50, 1, 8, (34, 48, 66, 200))

    # 9) (0, 60, 128, 12): Mana Bar Fill (luminous arcane teal-cyan gradient)
    for y in range(8):
        t = y / 7.0
        col = mix_rgb((152, 255, 248), (28, 128, 146), t)
        if y == 1:
            col = (212, 255, 252)
        c.rect(2, 62 + y, 124, 1, (*col, 255))

    # 10) (0, 72, 128, 12): Mana Flash Warning Fill
    for y in range(8):
        col = mix_rgb((255, 190, 160), (196, 46, 44), y / 7.0)
        c.rect(2, 74 + y, 124, 1, (*col, 255))

    # 11) (0, 84, 160, 14): Ultimate Cast Bar Track & (0, 98, 160, 14): Ultimate Cast Fill
    c.bevel_box(0, 84, 160, 14, (12, 10, 18, 255), (242, 196, 98, 255), (112, 66, 26, 255), (7, 6, 11, 255), cut_corners=True)
    c.rect(3, 87, 154, 8, (14, 12, 22, 255))
    for y in range(8):
        col = mix_rgb((255, 244, 178), (218, 92, 42), y / 7.0)
        c.rect(3, 101 + y, 154, 1, (*col, 255))

    # 12) (0, 116, 80, 20): Button Normal / (0, 136): Hover / (0, 156): Selected
    styles = [
        ((24, 33, 46, 245), (116, 138, 158, 255), (42, 54, 70, 255)),
        ((32, 46, 64, 250), (196, 142, 86, 255), (74, 48, 28, 255)),
        ((22, 52, 64, 255), (104, 238, 242, 255), (32, 106, 118, 255)),
    ]
    for idx, (fill, hi, lo) in enumerate(styles):
        by = 116 + idx * 20
        c.bevel_box(0, by, 80, 20, fill, hi, lo, (8, 11, 16, 255), cut_corners=True)
        c.rect(2, by + 2, 76, 1, (255, 255, 255, 35))

    c.save_png(ASSETS / 'textures/gui/magitech_widgets.png')


author_mod_icon()
author_banner_logo()
author_magitech_widgets()
print('Authored ARCANA WORLD mod icon, logo banner, and Magitech UI widget atlas.')
