#!/usr/bin/env python3
"""Original Obsidian / Amethyst Magitech UI kit. No pixels sampled from references."""
from argparse import ArgumentParser
from pathlib import Path
import json

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
DEST = ROOT / "src/main/resources/assets/arcanaworld/textures/gui/sprites/arcana"
GOLD_DARK = "#513654"
GOLD = "#ac764a"
EDGE = "#dfad65"
GLINT = "#ffe1a0"
INK = "#0c0a15"
MID = "#232039"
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
                    d.point((x,y),fill=("#241b33" if grit==0 else "#1e182f"))
    if kind.startswith(("tab","button")):
        band=(("#4a216c","#642d9c","#7738ad") if selected else
              ("#31234b","#453059","#4b3363") if hover else ("#20192d","#2b223a","#322843"))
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
    d.polygon(chamfer(24,8,2,1),fill="#20102d" if not fill else "#7529ad")
    if fill:
        d.line((4,2,19,2),fill="#df9fff")
        d.line((3,3,20,3),fill="#ab59eb")
        d.line((4,5,19,5),fill="#431671")
    else:
        d.line((3,2,20,2),fill="#3a274f")
        d.line((3,5,20,5),fill="#21172f")
    return im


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
