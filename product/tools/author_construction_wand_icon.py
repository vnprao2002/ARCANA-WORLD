"""Author an original 16×16 ARCANA construction wand sprite (Pillow)."""
from pathlib import Path
from PIL import Image

# Orthographic pixel silhouette: a cyan cross-jaw nib, copper collar and dark bamboo grip.
PIXELS = [
    "...........###..",
    "..........#Aaa#.",
    ".........#A.Cc#.",
    ".........#AC.c#.",
    "........#BBc#c#.",
    ".......#Bbo###..",
    "......#BbO#.....",
    ".....#HbO#......",
    "....#HhO#.......",
    "...#HhO#........",
    "..#gHO#.........",
    ".#gHG#..........",
    "#BgG#...........",
    "#Bb#............",
    ".##.............",
    "................",
]
PALETTE = {
    "#": (40, 33, 39, 255), "A": (133, 248, 223, 255),
    "a": (47, 118, 136, 255), "C": (221, 252, 226, 255),
    "c": (44, 185, 166, 255), "B": (235, 145, 79, 255),
    "b": (174, 93, 64, 255), "O": (101, 58, 58, 255),
    "o": (255, 193, 110, 255), "H": (107, 76, 72, 255),
    "h": (146, 101, 78, 255), "G": (61, 46, 51, 255),
    "g": (119, 92, 84, 255),
}
if __name__ == "__main__":
    assert len(PIXELS) == 16 and all(len(row) == 16 for row in PIXELS)
    img = Image.new("RGBA", (16, 16))
    for y, row in enumerate(PIXELS):
        for x, char in enumerate(row):
            if char != ".":
                img.putpixel((x, y), PALETTE[char])
    root = Path(__file__).resolve().parents[1]
    img.save(root / "src/main/resources/assets/arcanaworld/textures/item/construction_wand.png")
