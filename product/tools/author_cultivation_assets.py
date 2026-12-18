"""Author the original 16px cultivation sprites. Run with Python 3 and Pillow."""
from pathlib import Path
from PIL import Image, ImageColor

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcanaworld/textures"


def sprite(rows, palette):
    assert len(rows) == 16 and all(len(row) == 16 for row in rows), rows
    image = Image.new("RGBA", (16, 16))
    image.putdata([(0, 0, 0, 0) if pixel == "." else (*ImageColor.getrgb(palette[pixel]), 255)
                   for row in rows for pixel in row])
    return image


def texture(points, palette):
    return sprite(["".join(row) for row in points], palette)


def silk_top():
    # The stitched gold inset is deliberately broken around the four folded corners.
    points = [["D" for x in range(16)] for y in range(16)]
    for y in range(1, 15):
        for x in range(1, 15):
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 1:
                points[y][x] = "N" if (x + y) % 3 else "P"
            elif edge == 2:
                points[y][x] = "G" if (x + y) % 4 != 0 else "O"
            else:
                points[y][x] = ("P", "M", "P", "N", "P", "L", "P")[((x - y) * 3 + (x + y) // 3) % 7]
    # Diamond of alternating indigo and bright silk, tied by an inlaid leaf knot.
    for x, y in [(7, 4), (8, 4), (6, 5), (9, 5), (5, 6), (10, 6), (4, 7), (11, 7), (4, 8),
                 (11, 8), (5, 9), (10, 9), (6, 10), (9, 10), (7, 11), (8, 11)]:
        points[y][x] = "L"
    for x, y in [(7, 6), (8, 6), (6, 7), (9, 7), (6, 8), (9, 8), (7, 9), (8, 9)]:
        points[y][x] = "O"
    for x, y in [(7, 7), (8, 8)]:
        points[y][x] = "F"
    for x, y in [(8, 7), (7, 8)]:
        points[y][x] = "G"
    for cx, cy in [(3, 3), (12, 3), (3, 12), (12, 12)]:
        points[cy][cx] = "G"
        points[cy + (1 if cy < 8 else -1)][cx] = "O"
        points[cy][cx + (1 if cx < 8 else -1)] = "O"
    return texture(points, {
        "D": "#251c31", "N": "#3a2a50", "P": "#4c3867", "M": "#523e72", "L": "#785e91",
        "G": "#d8b46e", "O": "#9f7950", "F": "#f3d492",
    })


def silk_side():
    rows = [[
        ("O" if (x + 2*y) % 5 < 2 else "G") if 3 <= y <= 5
        else "D" if y >= 13 or y == 0
        else "M" if (x + y*3) % 6 == 0
        else "P" if y < 10 else "N"
        for x in range(16)] for y in range(16)]
    return texture(rows, {
        "D": "#21192c", "N": "#34274b", "P": "#4b3766", "M": "#654678", "G": "#c8a260", "O": "#8e6a48",
    })


MAT = [
    "................",
    "................",
    "......DD........",
    "....DDLPDD......",
    "..DDLPOGPPDD....",
    ".DLMOGLPGOPPDD..",
    ".DPOGLPMPGOLPPD.",
    ".DLPMPGOFPLPGOD.",
    ".DPPGOPLLPGOPDD.",
    "..DPPPOGOPLPD...",
    "...DDPPPGOPD....",
    ".....DDGODD.....",
    ".......DD.......",
    "................",
    "................",
    "................",
]

PILL = [
    "................",
    "................",
    ".........DD.....",
    "........DCHD....",
    ".......DCHHMD...",
    "......DCHMFMD...",
    ".....DCMFSMD....",
    "....DMMFSWD.....",
    "...DMFSWMD......",
    "..DCFSWMD.......",
    "..DMFWMD........",
    "..DMWMD.........",
    "...DDD..........",
    "................",
    "................",
    "................",
]


def main():
    images = {
        "block/cultivation_meditation_mat_top.png": silk_top(),
        "block/cultivation_meditation_mat_side.png": silk_side(),
        "item/cultivation_meditation_mat.png": sprite(MAT, {
            "D": "#261e34", "M": "#523c6f", "P": "#654a83", "L": "#806699",
            "G": "#d5b172", "O": "#9d7952", "F": "#f4d690",
        }),
        "item/meridian_opening_pill.png": sprite(PILL, {
            "D": "#392630", "C": "#8d584a", "H": "#f0c78b", "M": "#ae735a",
            "F": "#fff1b8", "S": "#dbad68", "W": "#85ac82",
        }),
    }
    for name, image in images.items():
        path = ROOT / name
        path.parent.mkdir(parents=True, exist_ok=True)
        image.save(path, optimize=True)


if __name__ == "__main__":
    main()
