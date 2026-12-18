"""Original 16px UI glyph atlas. Tile order matches ArcanaTheme.Mark."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[1]/"src/main/resources/assets/arcanaworld/textures/gui"
GOLD="#d9b16e"
PLUM="#9270bc"
LILAC="#e1c8f0"
CYAN="#7fbac9"
DARK="#473456"
marks=Image.new("RGBA",(16*8,16))
for i in range(8):
    m=Image.new("RGBA",(16,16))
    d=ImageDraw.Draw(m)
    if i==0:  # Character seal
        d.ellipse((4,2,10,8),fill=PLUM,outline=GOLD)
        d.polygon([(2,13),(3,10),(7,8),(11,9),(13,12),(13,14),(2,14)],fill=DARK,outline=GOLD)
        d.point((6,4),fill=LILAC)
    elif i==1:  # Cultivation crystal
        d.polygon([(7,1),(12,5),(12,10),(7,14),(3,10),(3,5)],fill=DARK,outline=GOLD)
        d.polygon([(7,3),(10,6),(7,12),(5,7)],fill=PLUM,outline=LILAC)
        d.point((7,5),fill=CYAN)
    elif i==2:  # Journal clasp
        d.rounded_rectangle((2,2,13,13),2,fill=DARK,outline=GOLD)
        d.line((5,3,5,12),fill=PLUM)
        d.line((7,6,10,6),fill=LILAC)
        d.line((7,9,10,9),fill=LILAC)
        d.rectangle((12,6,14,8),fill=GOLD)
    elif i==3:  # World compass
        d.ellipse((1,1,14,14),fill=DARK,outline=GOLD)
        d.polygon([(10,4),(9,9),(5,11),(6,6)],fill=PLUM,outline=LILAC)
        d.point((7,7),fill=GOLD)
    elif i==4:  # Tuning sliders
        for y,x in [(4,6),(8,10),(12,4)]:
            d.line((2,y,13,y),fill=PLUM)
            d.rectangle((x-1,y-1,x+1,y+1),outline=GOLD,fill=DARK)
    elif i==5:  # Merchant scale
        d.line((3,4,12,4),fill=GOLD)
        d.line((7,2,7,12),fill=GOLD)
        d.line((4,13,10,13),fill=GOLD)
        for x in (3,11):
            d.polygon([(x,5),(x-2,10),(x+2,10)],outline=PLUM,fill=DARK)
            d.line((x-1,10,x+1,10),fill=LILAC)
    elif i==6:  # Machine gear
        d.polygon([(5,1),(10,1),(10,3),(13,3),(13,6),(15,6),(15,10),(12,10),(12,13),(9,13),(9,15),
                   (6,15),(6,13),(3,13),(3,10),(1,10),(1,6),(3,6),(3,3),(5,3)],fill=DARK,outline=GOLD)
        d.rectangle((5,5,10,10),outline=PLUM)
        d.point((7,7),fill=CYAN)
    elif i==7:  # Help beacon / unavailable state symbol
        d.polygon([(7,1),(13,7),(7,13),(1,7)],fill=DARK,outline=GOLD)
        d.line((7,4,7,7),fill=LILAC)
        d.point((7,9),fill=LILAC)
    marks.alpha_composite(m,(i*16,0))
ROOT.mkdir(parents=True,exist_ok=True)
marks.save(ROOT/"interface_marks.png")
