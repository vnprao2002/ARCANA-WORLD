"""Original layered pixel-art skill, passive, school emblem & status icon generator."""
from pathlib import Path
import json
import math
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from pixel_kit import Canvas, MaskBuffer, hex_rgb, mix_rgb

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'build/magitech/assets/arcanaworld'
SOURCE = ROOT / 'build/magitech/art_source/magic_icons'
catalog = json.loads((ROOT / 'src/main/resources/data/arcanaworld/magic/catalog.json').read_text(encoding='utf-8'))

# 17 schools: (id_key, main_hex, shadow_hex, light_hex, core_hex)
PALETTES = {
    'fire':      ('f07c33', '8c2414', 'ffd278', 'fff4cf'),
    'water':     ('3ab6d8', '124869', '9eefff', 'e6fcff'),
    'earth':     ('c4955e', '593b21', 'f2d6a7', 'fff2d9'),
    'wind':      ('7be0c4', '22695b', 'c9ffef', 'f2fffb'),
    'plant':     ('6cc45a', '245922', 'bcf58e', 'edffdb'),
    'lightning': ('f2dc5c', '6e5a14', 'fff8a8', 'ffffff'),
    'ice':       ('8ad8f0', '285d7a', 'd9f9ff', 'ffffff'),
    'metal':     ('b7cbd4', '465661', 'ebf5fa', 'ffffff'),
    'poison':    ('9ac443', '3b5414', 'daff85', 'f5ffd6'),
    'light':     ('ffe38c', '8f671e', 'fff9d6', 'ffffff'),
    'shadow':    ('9d7fd4', '2f1f4f', 'd6c2ff', 'f5edff'),
    'sound':     ('b59be8', '44326e', 'e8dcff', 'faf5ff'),
    'blood':     ('d94c62', '611323', 'ffa8b6', 'ffe3e8'),
    'gravity':   ('a67de0', '381f61', 'dfc4ff', 'f7edff'),
    'spatial':   ('5ad9cf', '165959', 'bdfcf7', 'ebfffe'),
    'chrono':    ('e6c27a', '664c1f', 'ffedb8', 'fffbe6'),
    'chaos':     ('cc6ec2', '591a54', 'ffbdf7', 'ffebfc'),
}

SCHOOL_VI = [
    'Hỏa', 'Thủy', 'Thổ', 'Phong', 'Mộc', 'Lôi', 'Băng', 'Kim', 'Độc',
    'Quang', 'Ám', 'Âm thanh', 'Huyết mạch', 'Trọng lực', 'Không gian', 'Thời gian', 'Hỗn mang',
]
STATUS_VI = [
    'Cháy', 'Ướt', 'Lạnh', 'Đóng băng', 'Trói chân', 'Điện giật',
    'Ăn mòn giáp', 'Chảy máu', 'Ghì xuống đất', 'Trì hoãn thời gian', 'Dấu ấn hỗn mang',
]


def line(*xy, color='main', width=2):
    return dict(kind='line', points=[list(xy[i:i + 2]) for i in range(0, len(xy), 2)], color=color, width=width)


def ring(x, y, radius, color='main', width=1.1):
    return dict(kind='ring', center=[x, y], radius=radius, color=color, width=width)


def disc(x, y, radius, color='main'):
    return dict(kind='disc', center=[x, y], radius=radius, color=color)


def poly(*xy, color='main'):
    return dict(kind='polygon', points=[list(xy[i:i + 2]) for i in range(0, len(xy), 2)], color=color)


# Four distinct skill glyphs per school
GLYPHS = {
    'fire': [
        [poly(8, 24, 13, 12, 16, 6, 18, 15, 25, 9, 21, 23, 15, 26), line(10, 23, 23, 10, color='light')],
        [ring(16, 16, 9), line(10, 13, 15, 9, 23, 12, 23, 20, 17, 24, 10, 20, 12, 15, 18, 14, 20, 18, 16, 20)],
        [line(7, 24, 13, 22, 12, 17, 18, 17, 17, 11, 24, 9, width=4), poly(20, 7, 27, 8, 24, 15), line(22, 10, 24, 10, color='light', width=1)],
        [poly(7, 13, 13, 7, 19, 12, 17, 19, 10, 21), poly(11, 13, 14, 10, 17, 13, 14, 17, color='light'), line(19, 11, 26, 5, width=2), line(20, 17, 27, 11, width=2), line(7, 25, 16, 24, 23, 22, color='light', width=2)],
    ],
    'water': [
        [line(6, 10, 24, 10), line(6, 16, 24, 16), line(6, 22, 21, 22), poly(22, 7, 27, 10, 22, 13, color='light')],
        [ring(16, 15, 9), disc(15, 15, 3, color='light'), line(10, 25, 22, 25)],
        [line(5, 22, 9, 16, 13, 16, 12, 11, 17, 8, 22, 10, 23, 16, 27, 19, width=3), line(7, 25, 25, 25, color='light')],
        [ring(16, 16, 10), line(8, 16, 12, 10, 20, 10, 24, 16, 20, 22, 13, 21, 12, 16, 16, 14, 19, 17, 16, 19, width=2), disc(16, 16, 2, color='light')],
    ],
    'earth': [
        [poly(8, 12, 17, 7, 24, 13, 21, 23, 12, 25, 6, 19), line(10, 14, 17, 11, 21, 14, color='light')],
        [poly(6, 10, 25, 10, 25, 25, 6, 25), line(6, 17, 25, 17, color='dark'), line(14, 10, 14, 17, color='dark'), line(19, 18, 19, 25, color='dark')],
        [poly(5, 25, 9, 17, 12, 25), poly(12, 23, 17, 11, 21, 23), poly(21, 21, 25, 6, 27, 21), line(16, 13, 17, 18, color='light', width=1)],
        [ring(16, 16, 10), line(6, 15, 14, 17, 11, 23, color='dark', width=3), line(17, 6, 16, 14, 24, 19, color='dark', width=3), disc(16, 16, 2, color='light')],
    ],
    'wind': [
        [line(6, 23, 12, 13, 25, 8, 21, 16, 11, 24), line(13, 15, 26, 6, color='light')],
        [line(6, 10, 20, 10, 16, 6), line(6, 16, 26, 16, 22, 11), line(6, 22, 20, 22, 16, 26)],
        [line(7, 8, 25, 8, 9, 13, 23, 14, 11, 18, 20, 19, 15, 25, width=3)],
        [line(16, 6, 25, 11, 25, 21, 16, 26, 7, 21, 7, 11, 16, 6), line(12, 12, 22, 14, 11, 18, 18, 22, color='light')],
    ],
    'plant': [
        [line(7, 25, 24, 8), poly(14, 15, 8, 9, 17, 10), poly(17, 12, 18, 6, 25, 7), line(8, 25, 5, 20, color='light')],
        [line(16, 6, 16, 17, 9, 24), line(16, 16, 23, 24), line(13, 20, 6, 21), line(20, 21, 26, 19), line(16, 13, 10, 10, color='light')],
        [line(6, 10, 25, 24), line(6, 24, 25, 10), line(9, 8, 10, 25), line(21, 7, 21, 25), poly(13, 13, 16, 6, 19, 13, color='light')],
        [line(16, 16, 16, 26, color='dark', width=4), poly(6, 18, 10, 11, 10, 8, 15, 6, 21, 8, 22, 11, 26, 17, 22, 21, 10, 21), line(16, 23, 11, 26, 21, 26, color='light')],
    ],
    'lightning': [
        [poly(18, 6, 8, 17, 15, 17, 12, 26, 25, 12, 18, 12), line(17, 9, 13, 16, color='light', width=1)],
        [line(6, 23, 11, 23, 16, 16, 21, 16, 26, 7), poly(16, 6, 10, 14, 17, 14, 15, 21, 24, 10, 18, 10, color='light')],
        [line(7, 7, 25, 7, 25, 25, 7, 25, 7, 7), line(7, 16, 25, 16), line(16, 7, 16, 25), poly(18, 11, 12, 18, 17, 18, 14, 23, 22, 15, 17, 15, color='light')],
        [line(16, 6, 16, 21, width=4), poly(10, 18, 16, 26, 22, 18, color='light'), line(7, 7, 10, 12, 6, 14), line(25, 7, 22, 12, 26, 14)],
    ],
    'ice': [
        [poly(6, 9, 12, 13, 8, 24), poly(14, 6, 19, 12, 15, 23, color='light'), poly(22, 11, 26, 16, 22, 26)],
        [poly(6, 24, 7, 10, 12, 7, 16, 11, 21, 6, 25, 10, 26, 24), line(11, 12, 12, 23, color='light'), line(21, 11, 21, 23, color='light')],
        [line(16, 6, 16, 26), line(6, 10, 26, 22), line(6, 22, 26, 10), ring(16, 16, 5, color='light')],
        [ring(16, 16, 10), line(16, 6, 13, 13, 6, 16, 13, 19, 16, 26, 19, 19, 26, 16, 19, 13, 16, 6, color='light'), disc(16, 16, 2, color='light')],
    ],
    'metal': [
        [poly(7, 24, 20, 7, 25, 7, 25, 12, 11, 25), line(11, 22, 22, 10, color='light')],
        [line(8, 7, 8, 20, 12, 25, 20, 25, 24, 20, 24, 7, width=4), line(7, 11, 10, 11, color='light'), line(22, 11, 25, 11, color='light')],
        [ring(16, 16, 6), line(16, 6, 16, 13), line(26, 16, 19, 16), line(16, 26, 16, 19), line(6, 16, 13, 16), line(8, 8, 12, 12, color='light'), line(24, 24, 20, 20, color='light')],
        [poly(6, 7, 11, 7, 11, 11, 15, 11, 15, 7, 20, 7, 20, 11, 25, 11, 25, 23, 16, 26, 6, 23), line(16, 14, 16, 22, color='light')],
    ],
    'poison': [
        [poly(8, 13, 15, 6, 23, 10, 26, 18, 20, 24, 10, 23, 6, 18), ring(14, 14, 2, color='light'), ring(21, 18, 2, color='dark')],
        [ring(10, 18, 5), ring(16, 13, 7), ring(22, 19, 5), line(8, 25, 23, 25, color='light')],
        [ring(16, 16, 4, color='light'), ring(7, 7, 2), ring(25, 8, 2), ring(24, 25, 2), line(10, 10, 13, 13), line(20, 12, 23, 10), line(20, 20, 23, 23)],
        [line(6, 10, 11, 6, 20, 6, 26, 11), line(9, 14, 7, 21), line(16, 13, 14, 23, color='light'), line(24, 15, 22, 25), line(6, 26, 26, 26, color='light')],
    ],
    'light': [
        [line(6, 24, 25, 6, width=4), line(6, 15, 12, 15, color='light'), line(18, 24, 18, 19, color='light')],
        [ring(16, 16, 4, color='light'), ring(16, 8, 4), ring(24, 16, 4), ring(16, 24, 4), ring(8, 16, 4), line(16, 12, 16, 20, color='light')],
        [ring(16, 16, 6, color='light'), line(16, 5, 16, 9), line(16, 23, 16, 27), line(5, 16, 9, 16), line(23, 16, 27, 16), line(8, 8, 11, 11), line(21, 21, 24, 24)],
        [line(13, 6, 13, 23, width=3), line(19, 6, 19, 23, width=3), ring(16, 24, 6), line(8, 11, 24, 11, color='light')],
    ],
    'shadow': [
        [poly(7, 25, 12, 14, 23, 6, 25, 11, 17, 21), line(6, 21, 12, 26, color='light')],
        [ring(16, 23, 9), line(8, 24, 8, 14, 11, 17, 11, 10), line(24, 24, 24, 14, 21, 17, 21, 10), line(16, 22, 16, 6, color='light')],
        [line(8, 10, 8, 22), line(16, 6, 16, 26, width=3, color='light'), line(24, 10, 24, 22), line(6, 19, 11, 19), line(12, 22, 20, 22), line(21, 19, 26, 19)],
        [ring(16, 16, 10), poly(16, 6, 13, 12, 13, 20, 16, 26, 9, 24, 6, 16, 9, 8, color='light'), line(12, 16, 25, 16, color='dark', width=3)],
    ],
    'sound': [
        [line(7, 12, 7, 20, width=3), line(12, 9, 15, 12, 15, 20, 12, 23), line(20, 6, 25, 12, 25, 20, 20, 26, color='light')],
        [line(6, 24, 7, 16, 10, 9, 16, 6, 22, 9, 25, 16, 26, 24), line(9, 24, 10, 18, 13, 13, 19, 13, 22, 18, 23, 24, color='light')],
        [ring(16, 16, 9), line(6, 15, 12, 15, 15, 10, 17, 23, 21, 16, 26, 16, color='light')],
        [line(6, 8, 6, 24), line(11, 12, 11, 20), line(16, 6, 16, 26, color='light'), line(21, 10, 21, 22), line(26, 7, 26, 25), ring(16, 16, 10)],
    ],
    'blood': [
        [poly(8, 25, 14, 12, 15, 6, 20, 12, 19, 17), line(11, 21, 21, 11, color='light')],
        [ring(8, 16, 4), ring(24, 16, 4), line(12, 16, 20, 16, width=3), line(16, 11, 16, 21, color='light')],
        [poly(6, 25, 8, 17, 13, 21, 16, 8, 20, 19, 25, 13, 26, 25), ring(9, 9, 2, color='light'), ring(23, 7, 2, color='light')],
        [line(6, 24, 12, 22, 11, 16, 17, 17, 18, 11, 25, 9, width=4), poly(21, 6, 27, 9, 24, 15, color='light'), line(19, 10, 17, 6, color='light')],
    ],
    'gravity': [
        [ring(10, 16, 4, color='light'), line(16, 16, 26, 16, 22, 12), line(26, 16, 22, 20), line(11, 8, 16, 5), line(11, 24, 16, 27)],
        [ring(16, 16, 10), ring(16, 16, 4, color='light'), line(16, 10, 16, 5), line(16, 22, 16, 27)],
        [disc(16, 16, 3, color='light'), ring(16, 16, 9), line(6, 7, 12, 12), line(26, 7, 20, 12), line(6, 25, 12, 20), line(26, 25, 20, 20)],
        [ring(16, 16, 7), line(6, 14, 10, 10, 22, 10, 26, 14, 26, 18, 22, 22, 10, 22, 6, 18, 6, 14, color='light'), line(16, 6, 16, 26, color='dark', width=4)],
    ],
    'spatial': [
        [line(7, 25, 25, 7, width=3), line(6, 20, 11, 20, 11, 25, color='light'), line(21, 6, 21, 11, 26, 11, color='light')],
        [ring(8, 17, 5), ring(24, 15, 5), line(10, 7, 22, 7, 19, 5, color='light'), line(22, 25, 10, 25, 13, 27, color='light')],
        [ring(7, 8, 3), ring(25, 8, 3), ring(7, 24, 3), ring(25, 24, 3), line(10, 11, 22, 21), line(22, 11, 10, 21), disc(16, 16, 2, color='light')],
        [line(6, 25, 12, 18, 10, 14, 21, 8, 26, 6, width=4), line(11, 26, 18, 20, 16, 16, 26, 11, color='light')],
    ],
    'chrono': [
        [line(6, 24, 24, 7, 18, 7), line(24, 7, 24, 14), ring(11, 16, 6), line(11, 12, 11, 16, 14, 18, color='light')],
        [line(8, 6, 24, 6, 19, 14, 13, 18, 8, 26, 24, 26, 19, 18, 13, 14, 8, 6), line(13, 23, 19, 23, color='light')],
        [line(23, 8, 15, 6, 7, 10, 6, 18, 10, 25, 19, 26, 26, 22), line(23, 8, 23, 16, 16, 12), line(16, 11, 16, 18, 21, 18, color='light')],
        [ring(16, 16, 10), line(16, 8, 16, 16, 21, 19, color='light'), line(8, 10, 8, 22, width=3), line(24, 10, 24, 22, width=3)],
    ],
    'chaos': [
        [poly(7, 24, 12, 13, 10, 8, 20, 11, 25, 6, 22, 20, 15, 25), line(11, 22, 21, 13, color='light')],
        [line(16, 6, 26, 23, 6, 23, 16, 6), ring(16, 17, 4, color='light'), line(16, 23, 16, 27, color='light')],
        [ring(16, 16, 5, color='light'), line(16, 5, 16, 9), line(23, 8, 20, 11), line(27, 16, 23, 16), line(23, 24, 20, 21), line(16, 27, 16, 23), line(8, 24, 11, 21), line(5, 16, 9, 16), line(8, 8, 11, 11)],
        [line(16, 5, 26, 10, 26, 22, 16, 27, 6, 22, 6, 10, 16, 5), poly(16, 9, 23, 21, 9, 21), disc(16, 16, 3, color='dark')],
    ],
}

# Distinct Passive glyphs matching each school's File 03 Passive mechanic
PASSIVE_GLYPHS = {
    'fire':      [ring(16, 16, 8), poly(12, 21, 14, 12, 16, 8, 18, 13, 21, 19, 16, 23), disc(16, 17, 2, color='light')],
    'water':     [ring(16, 16, 9), ring(16, 16, 5), poly(16, 9, 12, 17, 16, 21, 20, 17, color='light')],
    'earth':     [poly(11, 7, 21, 7, 23, 22, 9, 22), line(7, 24, 25, 24, width=3, color='light'), line(16, 10, 16, 19, color='dark', width=2)],
    'wind':      [line(7, 19, 12, 11, 21, 7, 18, 14, 10, 22), line(13, 24, 18, 16, 25, 12, 22, 19, 15, 25, color='light')],
    'plant':     [poly(9, 8, 23, 8, 22, 18, 16, 25, 10, 18), line(16, 10, 16, 21, color='light'), line(16, 15, 20, 12, color='light')],
    'lightning': [line(10, 8, 10, 24, width=3), line(22, 8, 22, 24, width=3), line(12, 16, 16, 12, 17, 19, 20, 14, color='light', width=2)],
    'ice':       [line(16, 6, 16, 26), line(7, 11, 25, 21), line(7, 21, 25, 11), poly(13, 16, 16, 12, 19, 16, 16, 20, color='light')],
    'metal':     [poly(7, 10, 15, 10, 15, 22, 11, 25, 7, 21), line(18, 23, 25, 8, width=3, color='light'), line(16, 6, 16, 26, color='dark', width=1)],
    'poison':    [poly(16, 7, 11, 16, 12, 22, 16, 25, 20, 22, 21, 16), disc(14, 18, 2, color='light'), ring(21, 10, 2, color='light')],
    'light':     [poly(10, 10, 22, 10, 21, 19, 16, 25, 11, 19), line(6, 12, 10, 14, color='light'), line(26, 12, 22, 14, color='light'), line(16, 6, 16, 18, color='light', width=2)],
    'shadow':    [poly(7, 22, 11, 10, 16, 7, 21, 10, 25, 22, 20, 18, 12, 18), line(12, 14, 20, 14, color='light', width=2)],
    'sound':     [line(13, 7, 13, 17, 16, 20, 19, 17, 19, 7), line(16, 20, 16, 26), ring(16, 13, 9, color='light')],
    'blood':     [poly(10, 12, 14, 9, 16, 12, 18, 9, 22, 12, 16, 24), line(11, 14, 14, 16, color='light', width=1), line(16, 6, 16, 8, color='light')],
    'gravity':   [disc(11, 16, 3, color='light'), disc(21, 16, 3, color='dark'), ring(16, 16, 9)],
    'spatial':   [line(8, 8, 24, 8, 24, 24, 8, 24, 8, 8), line(12, 12, 20, 12, 20, 20, 12, 20, 12, 12, color='light'), line(8, 8, 12, 12, color='light'), line(24, 24, 20, 20, color='light')],
    'chrono':    [ring(16, 16, 8), line(16, 10, 16, 16, 21, 16, color='light'), disc(16, 6, 1.5, color='light'), disc(25, 20, 1.5, color='light'), disc(7, 20, 1.5, color='light')],
    'chaos':     [ring(16, 10, 4), ring(10, 21, 4), ring(22, 21, 4), disc(16, 17, 2.5, color='light')],
}

# Clean emblematic symbols for the 17 School Emblems
SCHOOL_EMBLEMS = {
    'fire':      [poly(16, 5, 22, 13, 24, 20, 19, 26, 12, 26, 8, 19, 11, 12), poly(16, 12, 19, 18, 16, 24, 13, 18, color='light')],
    'water':     [poly(16, 6, 10, 16, 10, 22, 16, 26, 22, 22, 22, 16), line(13, 17, 15, 21, color='light')],
    'earth':     [poly(16, 6, 25, 14, 21, 25, 11, 25, 7, 14), line(11, 14, 16, 9, 21, 14, color='light')],
    'wind':      [line(7, 13, 21, 10, 24, 14, 18, 17, 8, 18), line(10, 22, 24, 20, 22, 25, color='light')],
    'plant':     [line(16, 26, 16, 12), poly(16, 16, 8, 12, 9, 7, 16, 11), poly(16, 18, 24, 12, 23, 7, 16, 12, color='light')],
    'lightning': [poly(18, 5, 9, 16, 15, 16, 12, 27, 23, 14, 17, 14), line(16, 8, 13, 14, color='light', width=1)],
    'ice':       [line(16, 5, 16, 27), line(6, 11, 26, 21), line(6, 21, 26, 11), poly(13, 16, 16, 12, 19, 16, 16, 20, color='light')],
    'metal':     [poly(16, 5, 24, 12, 19, 25, 13, 25, 8, 12), line(16, 7, 16, 23, color='light')],
    'poison':    [poly(16, 6, 12, 13, 9, 19, 12, 25, 20, 25, 23, 19, 20, 13), disc(14, 18, 2, color='light'), disc(19, 21, 1.5, color='dark')],
    'light':     [poly(16, 4, 19, 13, 28, 16, 19, 19, 16, 28, 13, 19, 4, 16, 13, 13), disc(16, 16, 3, color='light')],
    'shadow':    [poly(19, 6, 11, 10, 8, 16, 11, 22, 19, 26, 14, 20, 14, 12), disc(21, 16, 2, color='light')],
    'sound':     [disc(12, 16, 3, color='light'), arc_hint := line(17, 11, 20, 16, 17, 21), line(21, 8, 25, 16, 21, 24, color='light')],
    'blood':     [poly(16, 6, 10, 16, 11, 23, 16, 26, 21, 23, 22, 16), line(12, 14, 16, 18, 20, 14, color='light')],
    'gravity':   [disc(16, 16, 4, color='light'), ring(16, 16, 9), line(6, 12, 26, 20)],
    'spatial':   [poly(16, 5, 26, 16, 16, 27, 6, 16), poly(16, 10, 21, 16, 16, 22, 11, 16, color='light')],
    'chrono':    [ring(16, 16, 9), line(16, 9, 16, 16, 22, 16, color='light'), line(12, 5, 20, 5, color='light')],
    'chaos':     [poly(16, 5, 26, 22, 6, 22), poly(16, 27, 26, 10, 6, 10), disc(16, 16, 3, color='light')],
}


def build_mask(operations) -> MaskBuffer:
    m = MaskBuffer(32, 32)
    for op in operations:
        tag = op['color'] if op['color'] in ('dark', 'main', 'light') else 'main'
        if op['kind'] == 'ring':
            x, y = op['center']
            m.ring(x, y, op['radius'], op.get('width', 1.1), tag)
        elif op['kind'] == 'disc':
            x, y = op['center']
            m.disc(x, y, op['radius'], tag)
        elif op['kind'] == 'line':
            m.line([tuple(p) for p in op['points']], op['width'], tag)
        elif op['kind'] == 'polygon':
            m.polygon([tuple(p) for p in op['points']], tag)
    return m


def draw_normal_plate(c: Canvas, main_rgb: tuple[int, int, int]):
    # Outer beveled Magitech slate-copper plate (30x30 centered)
    c.bevel_box(
        1, 1, 30, 30,
        fill=(18, 24, 34, 245),
        hi=(150, 170, 186, 255),
        lo=(46, 56, 70, 255),
        outline=(9, 12, 18, 255),
        cut_corners=True,
    )
    # Recessed inner well
    c.bevel_box(
        3, 3, 26, 26,
        fill=(12, 16, 24, 255),
        hi=(9, 12, 18, 255),
        lo=(34, 44, 58, 255),
        outline=None,
        cut_corners=False,
    )
    # Copper corner rivets
    for rx, ry in ((2, 2), (29, 2), (2, 29), (29, 29)):
        c.put(rx, ry, (186, 120, 68, 255))
    # Subtle school ambient glow inside well
    c.glow_circle(16, 16, 12, main_rgb, strength=0.38, power=2.0)


def draw_ultimate_plate(c: Canvas, main_rgb: tuple[int, int, int], light_rgb: tuple[int, int, int]):
    # Gilded gold-copper double-beveled Ultimate frame
    c.bevel_box(
        0, 1, 32, 30,
        fill=(22, 18, 30, 255),
        hi=(255, 222, 128, 255),
        lo=(138, 84, 34, 255),
        outline=(14, 10, 16, 255),
        cut_corners=True,
    )
    c.bevel_box(
        2, 3, 28, 26,
        fill=(13, 12, 22, 255),
        hi=(196, 134, 62, 255),
        lo=(68, 42, 24, 255),
        outline=(10, 8, 14, 255),
        cut_corners=True,
    )
    # Crown gem at top center + glowing corner runes
    for gx, gy, col in ((15, 0, (255, 232, 140, 255)), (16, 0, (255, 232, 140, 255)),
                        (15, 1, (*light_rgb, 255)), (16, 1, (*light_rgb, 255))):
        c.put(gx, gy, col)
    for rx, ry in ((2, 2), (29, 2), (2, 29), (29, 29)):
        c.put(rx, ry, (*light_rgb, 255))
    c.glow_circle(16, 16, 14, main_rgb, strength=0.58, power=1.5)
    c.ring(16, 16, 11.5, 0.85, (*light_rgb, 110))


def draw_passive_plate(c: Canvas, main_rgb: tuple[int, int, int], arch: str):
    # Distinct octagonal medallion frame colored by Passive Architecture (A/B/C/D)
    trim = {
        'ALWAYS':       ((186, 126, 72), (105, 64, 32)),
        'STANCE':       ((92, 214, 224), (36, 98, 114)),
        'CONDITIONAL':  ((114, 204, 138), (42, 92, 58)),
        'ACCUMULATION': ((226, 178, 92), (110, 72, 28)),
    }[arch]
    hi_rgb, lo_rgb = trim
    for py in range(32):
        for px in range(32):
            dx = abs(px - 15.5)
            dy = abs(py - 15.5)
            oct_dist = max(dx, dy, (dx + dy) * 0.72)
            if oct_dist <= 14.5:
                if oct_dist >= 13.4:
                    c.put(px, py, (10, 12, 18, 255))
                elif oct_dist >= 11.8:
                    tl = (px + py) < 31
                    c.put(px, py, (*(hi_rgb if tl else lo_rgb), 255))
                elif oct_dist >= 10.6:
                    c.put(px, py, (12, 15, 22, 255))
                else:
                    c.put(px, py, (15, 20, 29, 250))
    c.glow_circle(16, 16, 10.5, main_rgb, strength=0.45, power=1.8)


def draw_school_emblem(c: Canvas, main_rgb: tuple[int, int, int], light_rgb: tuple[int, int, int]):
    # Circular Magitech astrolabe emblem background
    for py in range(32):
        for px in range(32):
            d = math.hypot(px - 15.5, py - 15.5)
            if d <= 14.8:
                if d >= 13.6:
                    c.put(px, py, (10, 13, 20, 255))
                elif d >= 12.1:
                    tl = (px + py) < 31
                    c.put(px, py, (206, 144, 86, 255) if tl else (94, 58, 32, 255))
                elif d >= 11.0:
                    c.put(px, py, (24, 32, 44, 255))
                else:
                    c.put(px, py, (13, 18, 27, 250))
    # Cardinal astrolabe pips
    for px, py in ((15, 2), (16, 2), (15, 29), (16, 29), (2, 15), (2, 16), (29, 15), (29, 16)):
        c.put(px, py, (*light_rgb, 255))
    c.glow_circle(16, 16, 11, main_rgb, strength=0.52, power=1.7)


def export_icon(path: Path, source_json_path: Path | None, key: str, ops, mode: str, arch: str = 'ALWAYS'):
    main_hex, shadow_hex, light_hex, core_hex = PALETTES[key]
    main_rgb = hex_rgb(main_hex)
    shadow_rgb = hex_rgb(shadow_hex)
    light_rgb = hex_rgb(light_hex)
    core_rgb = hex_rgb(core_hex)

    c = Canvas(32, 32)
    if mode == 'normal':
        draw_normal_plate(c, main_rgb)
    elif mode == 'ultimate':
        draw_ultimate_plate(c, main_rgb, light_rgb)
    elif mode == 'passive':
        draw_passive_plate(c, main_rgb, arch)
    elif mode == 'school':
        draw_school_emblem(c, main_rgb, light_rgb)
    elif mode == 'status':
        c.glow_circle(16, 16, 11, main_rgb, strength=0.35, power=1.8)

    mask = build_mask(ops)
    mask.shade_onto(c, shadow_rgb, main_rgb, light_rgb, core_rgb)
    c.save_png(path)

    if source_json_path is not None:
        source_json_path.parent.mkdir(parents=True, exist_ok=True)
        source_json_path.write_text(
            json.dumps({
                'size': 32,
                'mode': mode,
                'palette': {'main': main_hex, 'shadow': shadow_hex, 'light': light_hex, 'core': core_hex},
                'operations': ops,
                'status': 'CANDIDATE_NOT_ART_ACCEPTED',
            }, indent=2) + '\n',
            encoding='utf-8',
        )


for school in catalog['schools']:
    key = school['id'].split(':')[1]
    arch = school['passive_architecture']
    for index, skill in enumerate(school['skills']):
        sid = skill['id'].split(':')[1]
        mode = 'ultimate' if index == 3 else 'normal'
        export_icon(
            ASSETS / 'textures/gui/skills' / f'{sid}.png',
            SOURCE / f'{sid}.json',
            key,
            GLYPHS[key][index],
            mode,
        )
    pid = school['passive_id'].split(':')[1]
    export_icon(
        ASSETS / 'textures/gui/skills' / f'{pid}.png',
        SOURCE / f'{pid}.json',
        key,
        PASSIVE_GLYPHS[key],
        'passive',
        arch,
    )
    export_icon(
        ASSETS / 'textures/gui/schools' / f'{key}.png',
        SOURCE / f'school_{key}.json',
        key,
        SCHOOL_EMBLEMS[key],
        'school',
    )

STATUS_GLYPHS = dict(
    burn=('fire', 0), wet=('water', 1), chill=('ice', 0), freeze=('ice', 3), rooted=('plant', 1),
    electrocuted=('lightning', 0), acid_corrosion=('poison', 0), bleeding=('blood', 0),
    grounded=('gravity', 3), temporal_slow=('chrono', 1), entropy_mark=('chaos', 1),
)
for status, (school, index) in STATUS_GLYPHS.items():
    export_icon(
        ASSETS / 'textures/gui/skills' / f'status_{status}.png',
        SOURCE / f'status_{status}.json',
        school,
        GLYPHS[school][index],
        'status',
    )
    # 16x16 mob effect icon scaled cleanly (box-sampled 2x2) from shaded 32x32
    src_canvas = Canvas(32, 32)
    main_hex, shadow_hex, light_hex, core_hex = PALETTES[school]
    src_canvas.glow_circle(16, 16, 11, hex_rgb(main_hex), strength=0.32, power=1.8)
    build_mask(GLYPHS[school][index]).shade_onto(
        src_canvas, hex_rgb(shadow_hex), hex_rgb(main_hex), hex_rgb(light_hex), hex_rgb(core_hex)
    )
    small = Canvas(16, 16)
    for y in range(16):
        for x in range(16):
            samples = [src_canvas.get(x * 2 + dx, y * 2 + dy) for dx in (0, 1) for dy in (0, 1)]
            a_sum = sum(p[3] for p in samples)
            if a_sum > 0:
                r = sum(p[0] * p[3] for p in samples) // a_sum
                g = sum(p[1] * p[3] for p in samples) // a_sum
                b = sum(p[2] * p[3] for p in samples) // a_sum
                small.put(x, y, (r, g, b, a_sum // 4))
    small.save_png(ASSETS / 'textures/mob_effect' / f'{status}.png')

for locale in ('vi_vn', 'en_us'):
    path = ASSETS / 'lang' / f'{locale}.json'
    labels = json.loads(path.read_text(encoding='utf-8')) if path.exists() else {}
    vi = locale == 'vi_vn'
    labels.update({
        'key.arcanaworld.cast_skill_1': 'Kỹ năng 1' if vi else 'Cast skill 1',
        'key.arcanaworld.cast_skill_2': 'Kỹ năng 2' if vi else 'Cast skill 2',
        'key.arcanaworld.cast_skill_3': 'Kỹ năng 3' if vi else 'Cast skill 3',
        'key.arcanaworld.cast_skill_4': 'Kỹ năng Tối Thượng (Ultimate)' if vi else 'Cast Ultimate',
        'key.arcanaworld.skill_interface': 'Bảng kỹ năng' if vi else 'Skill interface',
        'key.arcanaworld.toggle_passive_stance': 'Kích hoạt / Đổi thế Nội tại' if vi else 'Toggle passive stance',
        'key.arcanaworld.radial_wheel': 'Vòng chọn hệ (Giữ)' if vi else 'School radial wheel (Hold)',
        'screen.arcanaworld.skills': 'Thư Viện Ma Pháp & Thông Thạo' if vi else 'Arcana Grimoire & Mastery',
        'screen.arcanaworld.mastery': 'Thông thạo Lv %s · EXP %s' if vi else 'Mastery Lv %s · EXP %s',
        'screen.arcanaworld.skill_cost': 'Mana %s · Hồi %ss' if vi else 'Mana %s · CD %ss',
        'screen.arcanaworld.skill_locked': 'Chưa mở khóa (Cần Core & Hệ)' if vi else 'Locked (Requires Core & School stage)',
        'screen.arcanaworld.no_school': 'Chưa thức tỉnh hệ ma pháp' if vi else 'No awakened school',
        'hud.arcanaworld.passive': 'NỘI TẠI' if vi else 'PASSIVE',
        'hud.arcanaworld.ultimate': 'TỐI THƯỢNG' if vi else 'ULTIMATE',
        'hud.arcanaworld.ready': 'SẴN SÀNG' if vi else 'READY',
        'hud.arcanaworld.active': 'ĐANG BẬT' if vi else 'ACTIVE',
        'hud.arcanaworld.preview_hint': 'Kéo chuột chỉnh vùng · Cuộn chỉnh tầm · Thả/Chuột trái thi triển · Chuột phải hủy' if vi else 'Aim to adjust · Scroll distance · Release/LMB cast · RMB cancel',
        'hud.arcanaworld.preview_out_of_range': 'Ngoài tầm hoặc thiếu Mana' if vi else 'Out of range or insufficient Mana',
    })
    for status, vi_name in zip(STATUS_GLYPHS, STATUS_VI):
        labels['effect.arcanaworld.' + status] = vi_name if vi else status.replace('_', ' ').title()
    for school, vi_name in zip(catalog['schools'], SCHOOL_VI):
        labels['school.' + school['id'].replace(':', '.')] = vi_name if vi else school['id'].split(':')[1].title()
        labels['passive.' + school['passive_id'].replace(':', '.')] = ('Nội tại ' + vi_name) if vi else school['passive_id'].split(':')[1].replace('_', ' ').title()
        for skill in school['skills']:
            labels['skill.' + skill['id'].replace(':', '.')] = skill['name_vi'] if vi else skill['id'].split(':')[1].replace('_', ' ').title()
        damage_type = school['id'].split(':')[1] + '_magic'
        labels['death.attack.arcanaworld.' + damage_type] = '%1$s bị hạ gục bởi ma pháp' if vi else '%1$s was overcome by arcane power'
        labels['death.attack.arcanaworld.' + damage_type + '.player'] = '%1$s bị ma pháp của %2$s hạ gục' if vi else "%1$s was overcome by %2$s's arcane power"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(labels, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')

(SOURCE / 'provenance.json').write_text(
    json.dumps({
        'authoring': 'Layered pixel-art generator in product/tools/author_magic_icons.py using pixel_kit.py',
        'inputs': 'Current File03 identities and Magitech concept direction; no copied images/Vanilla/legacy textures',
        'outputs': '68 layered skill icons (with gilded Ultimate frames) + 17 unique passive medallions + 17 school emblems + 11 status icons',
        'status': 'CANDIDATE_NOT_ART_ACCEPTED',
        'limitations': '2D UI icons only; requires in-game visual inspection',
    }, indent=2) + '\n',
    encoding='utf-8',
)
print('Authored 68 shaded skill icons, 17 unique passive medallions, 17 school emblems, and 11 status icons.')
