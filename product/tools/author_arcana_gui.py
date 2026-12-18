#!/usr/bin/env python3
"""Original Obsidian / Amethyst Magitech UI kit. No pixels sampled from references."""
from argparse import ArgumentParser
from pathlib import Path
import json

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
DEST = ROOT / "src/main/resources/assets/arcanaworld/textures/gui/sprites/arcana"
GOLD_DARK = "#343444"
GOLD = "#8d775c"
EDGE = "#cdb38a"
GLINT = "#f3dfb6"
INK = "#10131e"
MID = "#272638"
AMETHYST = "#a450d9"
VIOLET = "#63328f"
ICE = "#eac8ff"


def chamfer(w, h, n, inset=0):
    l=t=inset; r=w-1-inset; b=h-1-inset
    return [(l+n,t),(r-n,t),(r,t+n),(r,b-n),(r-n,b),(l+n,b),(l,b-n),(l,t+n)]


def frame(w, h, kind):
    large = kind == "panel"
    slot = kind.startswith("slot")
    selected = kind.endswith("selected")
    hover = kind.endswith("hover")
    hot = selected or hover
    dim = kind.endswith("locked")
    n = 8 if large else (4 if slot else 3)
    im=Image.new("RGBA",(w,h)); d=ImageDraw.Draw(im)
    d.polygon(chamfer(w,h,n),fill="#080710",outline=GOLD_DARK)
    d.polygon(chamfer(w,h,n-1,1),fill=MID,outline=EDGE if hot else GOLD)
    d.polygon(chamfer(w,h,max(1,n-2),2),fill=INK,outline="#4b2f62" if hot else "#38314b")
    if dim:
        d.polygon(chamfer(w,h,2,2),fill="#171321",outline="#554563")
    if large:
        for y in range(7,h-7):
            for x in range(7,w-7):
                grit=(x*197+y*101+x*y*19)%23
                if grit<4:
                    d.point((x,y),fill=("#202437" if grit==0 else "#1b1e2c"))
    if large:
        # Engraved circuit breaks stay in the border, never underneath readable text.
        for offset in (10,17,29,36):
            d.line((offset,3,offset+3,3),fill="#67707d")
            d.line((3,offset,3,offset+3),fill="#766786")
            d.point((offset+1,4),fill="#a2c9cc")
        d.line((11,h-4,w-12,h-4),fill="#5a5162")
    if kind.startswith(("tab","button")):
        band=(("#3b3558","#494165","#514973") if selected else
              ("#293446","#334155","#3a4961") if hover else ("#202330","#292c3c","#303346"))
        for j,color in enumerate(band):
            for y in range(3+j*2,min(h-3,5+j*2)):
                d.line((4,y,w-5,y),fill=color)
    if large or slot:
        coords=[(n+4,1),(n,1),(3,n-1),(2,n+4)]
        inner=[(n-1,3),(n-2,5),(5,n-2),(3,n-1)]
    else:
        coords=[(n+3,1),(n,1),(1,n),(1,n+2)]
        inner=[(n+1,2),(n-1,3),(2,n+1)]
    for xi,yi in [(1,1),(-1,1),(1,-1),(-1,-1)]:
        def mirror(seq):
            return [(a if xi>0 else w-1-a,b if yi>0 else h-1-b) for a,b in seq]
        d.line(mirror(coords),fill=GLINT if hot else EDGE)
        d.line(mirror(inner),fill="#bf62ed" if hot else "#70428e")
        if large:
            d.point(mirror([(4,4)])[0],fill=ICE)
    if selected:
        d.line((8,2,w-9,2),fill=AMETHYST)
        d.line((9,h-3,w-10,h-3),fill="#8846aa")
        if slot:
            d.polygon([(w//2,0),(w//2+3,3),(w//2,6),(w//2-3,3)],fill=AMETHYST,outline=GLINT)
    if dim and slot:
        d.line((5,h-4,w-6,h-4),fill="#5f4979")
    return im


def crest():
    im=Image.new("RGBA",(48,17)); d=ImageDraw.Draw(im)
    d.line([(1,9),(8,9),(12,7),(16,7),(21,6),(24,8),(27,6),(32,7),(36,7),(40,9),(46,9)],fill=GOLD_DARK,width=3)
    d.line([(0,8),(8,8),(12,6),(17,6),(24,8),(30,6),(35,6),(39,8),(47,8)],fill=EDGE)
    d.line([(3,9),(10,9),(14,8),(19,8),(24,11),(28,8),(34,8),(38,9),(44,9)],fill="#71358d")
    d.polygon([(24,0),(32,8),(24,16),(16,8)],fill="#1d1227",outline=GOLD)
    d.polygon([(24,2),(29,8),(24,14),(19,8)],fill=VIOLET,outline=AMETHYST)
    d.polygon([(24,3),(24,12),(20,8)],fill="#c66bef")
    d.line([(23,5),(21,8),(23,8)],fill=ICE)
    d.point((24,3),fill="#fff2ff")
    return im


def meter(fill=False):
    im=Image.new("RGBA",(24,8)); d=ImageDraw.Draw(im)
    d.polygon(chamfer(24,8,3),fill="#0b0915",outline=GOLD)
    d.polygon(chamfer(24,8,2,1),fill="#20102d" if not fill else "#21677d")
    if fill:
        d.line((4,2,19,2),fill="#c5f6ef")
        d.line((3,3,20,3),fill="#64cde1")
        d.line((4,5,19,5),fill="#23546f")
    else:
        d.line((3,2,20,2),fill="#3a274f")
        d.line((3,5,20,5),fill="#21172f")
    return im


SCHOOL_COLORS=["#f2aa65","#6fd1df","#c9a477","#a4d9bd","#9bc67c","#b8b9f6","#b5e3ef","#c7d0df","#bdce76","#f4dba0","#b09bd3","#7dd2cd","#de8599","#bc9eeb","#7ee2d8","#dcc693","#da9cda"]


def school_crests():
    """Original 24px pixel heraldry; deterministic editable geometry, no sampled artwork."""
    import math
    sheet=Image.new("RGBA",(24*17,24))
    for school,color in enumerate(SCHOOL_COLORS):
        tile=Image.new("RGBA",(24,24));d=ImageDraw.Draw(tile)
        d.polygon([(12,0),(23,11),(23,13),(12,23),(0,13),(0,11)],fill="#0c101a",outline="#5c5369")
        d.polygon([(12,2),(21,12),(12,21),(2,12)],fill="#1d2333",outline=color)
        if school==0:
            points=[(12,4),(13,10),(16,7),(18,13),(15,18),(10,19),(6,15),(7,10),(9,13)]
            d.polygon(points,fill=color);d.polygon([(12,11),(14,16),(11,18),(10,15)],fill="#fff0ca")
        elif school in (1,6,12):
            d.polygon([(12,4),(17,12),(17,16),(13,19),(9,18),(6,14),(8,10)],outline=color)
            d.line([(11,9),(9,14),(12,16)],fill=color,width=2)
            if school==6:d.line((6,7,18,18),fill="#e6fcff")
        elif school==5:
            d.polygon([(13,4),(7,13),(12,13),(10,20),(18,10),(13,10)],fill=color)
        elif school in (2,7):
            d.polygon([(6,9),(11,5),(18,9),(18,16),(12,19),(6,15)],outline=color)
            d.line([(6,9),(12,12),(18,9)],fill=color);d.line((12,12,12,19),fill=color)
        elif school in (3,4,8):
            for i in range(3):
                y=7+i*4;d.line([(6,y+2),(10,y),(16,y),(18,y-2)],fill=color)
            if school==4:d.polygon([(11,5),(17,6),(14,12),(10,13)],fill=color)
            if school==8:
                d.rectangle((10,5,14,7),fill=color);d.line((9,9,7,17,17,17,15,9),fill=color)
        else:
            n=3+(school%4)
            pts=[(12+round(7*math.cos(-math.pi/2+i*math.tau/n)),12+round(7*math.sin(-math.pi/2+i*math.tau/n))) for i in range(n)]
            d.line(pts+[pts[0]],fill=color,width=1)
            if school in (9,10):d.line((12,4,12,20),fill=color)
            elif school in (13,14):d.line([(7,9),(17,15),(17,9),(7,15)],fill=color)
            elif school==15:d.line([(8,6),(16,6),(9,18),(16,18)],fill=color)
            else:d.line((5,12,19,12),fill=color)
            d.rectangle((11,11,13,13),fill="#eee6e2")
        sheet.alpha_composite(tile,(24*school,0))
    return sheet


def write_preview(images,path):
    # The sheet is composed from shipped sprites, not a painted mock-up or in-game screenshot.
    canvas=Image.new("RGB",(1104,676),"#0b0916");d=ImageDraw.Draw(canvas)
    font=ImageFont.load_default(size=17)
    headline=ImageFont.load_default(size=34)
    d.text((45,36),"ARCANA WORLD",font=headline,fill=GLINT)
    d.text((45,81),"OBSIDIAN + AMETHYST / ORIGINAL GUI SPRITES",font=font,fill="#c7a7de")
    positions=[(45,133),(605,133),(45,305),(388,305),(731,305),(45,443),(388,443),(731,443),(45,570),(300,570),(555,570),(810,570)]
    order=["panel","crest","slot_idle","slot_selected","slot_locked","tab_idle","tab_hover","tab_selected","button_idle","button_hover","mana_track","mana_fill"]
    scales={"panel":2,"crest":4}
    for (x,y),key in zip(positions,order):
        im=images[key]; k=scales.get(key,3)
        d.text((x,y),key.replace("_"," ").upper(),font=font,fill="#e4c9ec")
        layer=im.resize((im.width*k,im.height*k),Image.Resampling.NEAREST)
        canvas.paste(layer,(x,y+27),layer)
    path.parent.mkdir(parents=True,exist_ok=True);canvas.save(path)


def main():
    args=ArgumentParser();args.add_argument("--preview",type=Path);args=args.parse_args()
    images={"panel":frame(48,48,"panel"),"crest":crest(),"mana_track":meter(),"mana_fill":meter(True)}
    for kind in ("slot_idle","slot_selected","slot_locked","tab_idle","tab_hover","tab_selected","button_idle","button_hover"):
        size=(32,32) if kind.startswith("slot") else (32,17)
        images[kind]=frame(*size,kind)
    DEST.mkdir(parents=True,exist_ok=True)
    school_crests().save(DEST.parents[1]/"school_crests.png")
    for key,im in images.items():
        im.save(DEST/(key+".png"))
        border=11 if key=="panel" else (7 if key.startswith("slot") else 4)
        if key=="crest":
            scaling={"type":"stretch"}
        else:
            scaling={"type":"nine_slice","width":im.width,"height":im.height,
                     "border":{"top":2,"bottom":2,"left":4,"right":4} if key.startswith("mana_") else border}
        (DEST/(key+".png.mcmeta")).write_text(json.dumps({"gui":{"scaling":scaling}},indent=2)+"\n",encoding="utf-8")
    if args.preview: write_preview(images,args.preview)


if __name__=="__main__":
    main()
