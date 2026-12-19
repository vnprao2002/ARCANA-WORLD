"""Regenerate the original 16px Aquamarine/Verdant ore textures (Pillow)."""
from pathlib import Path
from random import Random
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcanaworld/textures/block"
OUT.mkdir(parents=True, exist_ok=True)
AQUA = [(16, 54, 69), (25, 93, 120), (35, 140, 157), (75, 204, 209), (166, 250, 226)]
VERDANT = [(37, 55, 32), (54, 94, 44), (87, 138, 64), (140, 190, 93), (230, 222, 128)]
STONE_SEAMS = [[(0, 6), (4, 5), (7, 6)], [(8, 14), (11, 12), (15, 12)],
               [(1, 14), (5, 14), (6, 15)], [(11, 2), (14, 1), (15, 2)]]

for kind, gems in (("aquamarine", AQUA), ("verdant", VERDANT)):
    for deep in (False, True):
        rng = Random(310 + 71 * deep)
        base = (74, 72, 76) if deep else (120, 120, 115)
        im = Image.new("RGB", (16, 16), base)
        d = ImageDraw.Draw(im)
        for y in range(16):
            for x in range(16):
                v = rng.choice((-16, -10, -6, -2, 2, 5, 9, 14))
                if deep and (y + x // 6) % 4 == 0:
                    v -= 7
                d.point((x, y), tuple(c + v for c in base))
        for line in STONE_SEAMS:
            d.line(line, fill=tuple(c - 20 for c in base))
            d.line([(x, (y + 1) % 16) for x, y in line], fill=tuple(c + 12 for c in base))
        if kind == "aquamarine":
            # Three faceted aquatic crystals and two small exposed glints.
            for x, y in ((3, 2), (11, 5), (5, 10)):
                d.polygon([(x-2,y+2),(x,y-1),(x+2,y),(x+2,y+3),(x,y+4),(x-2,y+3)], fill=gems[0])
                d.polygon([(x-1,y+2),(x,y),(x+1,y),(x+1,y+3),(x,y+3),(x-1,y+3)], fill=gems[2])
                d.line([(x,y),(x,y+2)], fill=gems[3])
                d.point((x,y), gems[4])
                d.point((x+1,y+2), gems[1])
            d.point((12, 12), gems[3])
            d.point((13, 1), gems[2])
        else:
            # Branching spore veins, with warm yellow seeds rather than faceted ore.
            for x,y in ((4, 4), (11, 5), (8, 11)):
                d.line([(x-3,y+2),(x-2,y+2),(x-1,y+1),(x,y+1),(x,y),(x+2,y-1)], fill=gems[0], width=2)
                d.line([(x-2,y+2),(x-1,y+1),(x,y+1),(x,y)], fill=gems[2])
                d.rectangle((x,y-1,x+1,y), fill=gems[3])
                d.point((x,y-1),gems[4])
                d.point((x+2,y-2),gems[2])
            d.point((14, 10), gems[3])
            d.point((2, 11), gems[2])
        im.save(OUT / (("deepslate_" if deep else "") + kind + "_ore.png"))
