#!/usr/bin/env python3
"""Original pixel textures for product spell meshes and temporary terrain. Python stdlib only."""
import json
import math
import random
import struct
import zlib
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcanaworld"


def write_png(path, n, pixel):
    def chunk(kind, body):
        return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))
    rows = b"".join(b"\0" + bytes(value for x in range(n) for value in pixel(x, y)) for y in range(n))
    result = (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", n, n, 8, 6, 0, 0, 0))
              + chunk(b"IDAT", zlib.compress(rows, 9)) + chunk(b"IEND", b""))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(result)


def meteor(x, y):
    u, v = (x + .5 - 16) / 16, (y + .5 - 16) / 16
    d = max(abs(u) * .81 + abs(v) * .64, abs(u) * .37 + abs(v))
    if d > .98:
        return (0, 0, 0, 0)
    vein = abs(u + .16 * math.sin(y * .69) - v * .35) < .12
    cross = abs(v + .2 * math.sin(x * .55) + u * .36) < .08
    if vein or cross:
        return (255, 181 + 42 * ((x + y) % 2), 75, 250)
    if d < .32:
        return (234, 92, 29, 245)
    return (105 + (x * 7 + y * 13) % 60, 30 + (x+y) % 24, 34, 225)


def frost(x, y):
    center = 16 + (y-16) * .03
    taper = 10 - .23 * abs(y - 19)
    dx = abs(x + .5 - center)
    if dx > taper:
        return (0, 0, 0, 0)
    if dx > taper - 1.3 or abs((x-16)*.5 + y-20) < 1.1:
        return (195, 249, 254, 245)
    return (51 + (x * 11 + y * 7) % 42, 164 + y % 38, 233, 196)


def lightning(x, y):
    path = 16 + round(4 * math.sin(x*.55) + 2*math.sin(x*1.21))
    d = abs(y - path)
    if d > 6:
        return (0, 0, 0, 0)
    if d <= 1:
        return (229, 253, 255, 250)
    if d <= 3:
        return (93, 183, 255, 219)
    return (68, 79, 231, 75)


def blood(x, y):
    u, v = (x + .5 - 16)/16, (y + .5 - 16)/16
    rim = abs(u) + abs(v) * .78
    if rim > 1.08:
        return (0, 0, 0, 0)
    horns = .47 < abs(u) < .8 and v < -.13
    eye = .2 < abs(u) < .42 and -.26 < v < -.03
    if eye or horns:
        return (255, 195 if eye else 99, 144, 246)
    scales = (x//4 + y//3 + (x%4==0)) % 3
    return (225-25*scales, 33+scales*9, 72+scales*8, 228 if rim < .8 else 130)


def blade(x, y):
    u = (x + .5 - 16)/16
    ribbon = 16 - 7*(1-u*u)
    d = y - ribbon
    thick = 3.3*(1-abs(u)**1.5)+.8
    if abs(d) > thick:
        return (0, 0, 0, 0)
    if d < -0.3:
        return (245, 250, 255, 250)
    return (132 + 35*((x+y) % 2), 192, 227, 205)


styles = {
    "earth": ((72, 62, 55), (153, 120, 78)),
    "ice": ((41, 101, 147), (183, 237, 253)),
    "fire": ((56, 33, 38), (244, 99, 42)),
    "chaos": ((47, 28, 62), (183, 89, 223)),
}


def tile(style):
    base, accent = styles[style]
    def pixel(x, y):
        noise = random.Random((y * 16 + x) * 917 + len(style)).randrange(-12, 13)
        split = (abs(x-(4+math.sin(y*.43)*2))<.7 or abs(y-(10+math.sin(x*.67)*2))<.7)
        trim = x in (0, 15) or y in (0, 15)
        chosen = accent if split or trim else base
        return (*(max(0, min(255, channel+noise)) for channel in chosen), 255)
    return pixel


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    for key, painter in [("meteor", meteor), ("frost_wall", frost), ("thunder_grid", lightning),
                         ("crimson_dragon", blood), ("blade_storm", blade)]:
        write_png(ASSETS / "textures/vfx/spells" / (key+".png"), 32, painter)
    variants = {}
    for number, style in enumerate(styles):
        name = "temporary_construct_" + style
        write_png(ASSETS / "textures/block" / (name+".png"), 16, tile(style))
        write_json(ASSETS / "models/block" / (name+".json"), {
            "parent": "minecraft:block/cube_all", "textures": {"all": "arcanaworld:block/" + name}})
        variants["style=" + str(number)] = {"model": "arcanaworld:block/" + name}
    write_json(ASSETS / "blockstates/temporary_construct.json", {"variants": variants})
