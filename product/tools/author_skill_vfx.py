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


def spark_slash(x, y):
    v = (y + .5 - 16) / 16
    if abs(v) >= .93:
        return (0,0,0,0)
    outer = 26 - 15*v*v
    thickness = 6.5 * (1-abs(v)**1.55)
    d=outer-x
    if d < -1.3 or d > thickness+2:
        if 1.0 < d-thickness < 4.3 and (x*7+y*13)%5==0:
            return (217,75,25,130)
        return (0,0,0,0)
    if -.55<d<1.5:
        return (255,247,183,255)
    if d<3.2:
        return (255,177,54,250)
    if d<=thickness:
        return (244,94,29,220)
    return (167,47,25,118)


def fire_rune(x, y):
    u=(x+.5-16)/16
    v=(y+.5-16)/16
    r=math.hypot(u,v)
    theta=math.atan2(v,u)
    star=min(abs(u),abs(v),abs(u-v)/math.sqrt(2),abs(u+v)/math.sqrt(2))
    ring=min(abs(r-.91),abs(r-.69),abs(r-.30))
    if ring<.032 or (star<.025 and .32<r<.92):
        return (255,225,129,239)
    diamond=abs(abs(u)+abs(v)-.63)
    if diamond<.045 or (ring<.078 and (int(theta*16)%3!=0)):
        return (250,127,39,167)
    if .80<r<.86 and abs(math.sin(theta*17))>.78:
        return (255,155,52,203)
    return (0,0,0,0)


def fire_impact(x,y):
    u=(x+.5-16)/16
    v=(y+.5-16)/16
    r=math.hypot(u,v)
    if r<.19:
        return (255,250,191,255)
    theta=math.atan2(v,u)
    spoke=abs(math.sin(theta*4))*(.14+r)
    if r<.89 and spoke<.09:
        return (255,193 if r<.43 else 119,58,244-int(r*94))
    if .37<r<.98 and (x*11+y*19)%23==0:
        return (242,113,34,181)
    return (0,0,0,0)


def flame_pillar(x,y):
    h=1-y/31
    center=16+math.sin(y*.62)*(3.0*h+.6)
    half=(1-h)*11+.8
    d=abs(x-center)
    if d>half*(.77+.23*math.cos(y*.71)):
        if h>.45 and abs(x-16)<12 and (x*17+y*13)%31==0:
            return (251,137,42,180)
        return (0,0,0,0)
    return (255,232,153,245) if d<half*.31 else (255,153,48,213) if d<half*.65 else (219,65,25,172)


def thermal_vortex(x, y):
    ridge = 16 + 5*math.sin(x*.37) + 2*math.sin(x*.87)
    d = y-ridge
    if abs(d)>6:
        return (0, 0, 0, 0)
    if abs(d)<1.3:
        return (255, 226, 150, 252)
    if abs(d)<3.1:
        return (255, 127, 43, 212)
    return (175, 47, 31, 100)


def fire_serpent(x, y):
    a, b = (x + .5 - 16) / 16, (y + .5 - 16) / 16
    d=abs(a)*.69+abs(b)*.58
    if d>1.02:
        return (0, 0, 0, 0)
    horn=.40<abs(a)<.77 and b<-.30 and abs(a+b+0.3)<1.25
    eye=.19<abs(a)<.42 and -.28<b<-.03
    if eye or horn:
        return (255, 236 if eye else 174, 108, 248)
    tone=(x//4+y//4)%3
    return (239-tone*28, 86+tone*15, 28+tone*8, 222 if d<.75 else 110)


def skill_frame(x, y):
    perimeter=min(x,y,31-x,31-y)
    if perimeter==0:
        return (28,42,51,248)
    if perimeter==1:
        if (x<=5 or x>=26) and (y<=5 or y>=26):
            return (192,141,85,255)
        return (91,113,117,255)
    if y==2 or y==29:
        return (54,86,94,255)
    if x==3 and 4<y<26:
        return (36,74,80,224)
    return (16+(x+y)%3,27+(31-y)//7,39+(31-y)//6,245)


if __name__ == "__main__":
    for key, painter in [("meteor", meteor), ("frost_wall", frost), ("thunder_grid", lightning),
                         ("crimson_dragon", blood), ("blade_storm", blade), ("spark_slash", spark_slash),
                         ("thermal_vortex", thermal_vortex), ("fire_serpent", fire_serpent), ("fire_rune", fire_rune),
                         ("fire_impact", fire_impact), ("flame_pillar", flame_pillar)]:
        write_png(ASSETS / "textures/vfx/spells" / (key+".png"), 32, painter)
    write_png(ASSETS / "textures/gui/magitech/skill_frame.png", 32, skill_frame)
    variants = {}
    for number, style in enumerate(styles):
        name = "temporary_construct_" + style
        write_png(ASSETS / "textures/block" / (name+".png"), 16, tile(style))
        write_json(ASSETS / "models/block" / (name+".json"), {
            "parent": "minecraft:block/cube_all", "textures": {"all": "arcanaworld:block/" + name}})
        variants["style=" + str(number)] = {"model": "arcanaworld:block/" + name}
    write_json(ASSETS / "blockstates/temporary_construct.json", {"variants": variants})
