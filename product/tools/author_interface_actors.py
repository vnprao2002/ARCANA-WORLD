"""Original pixel textures for the interaction actors, using the native model UVs."""
from pathlib import Path
from PIL import Image, ImageDraw
DEST=Path(__file__).resolve().parents[1]/"src/main/resources/assets/arcanaworld/textures/entity/ui_support"


def officer():
    im=Image.new("RGBA",(64,64))
    d=ImageDraw.Draw(im)
    # Native player UV rectangles; overlays are intentionally transparent.
    for x,y,w,h,c in [(0,0,32,16,"#704937"),(16,16,24,16,"#302545"),
                        (40,16,16,16,"#38274a"),(0,16,16,16,"#242339"),
                        (16,48,16,16,"#242339"),(32,48,16,16,"#38274a")]:
        d.rectangle((x,y,x+w-1,y+h-1),fill=c)
    d.rectangle((8,8,15,15),fill="#b58060")
    d.rectangle((8,8,15,9),fill="#382538")
    d.rectangle((8,3,23,7),fill="#382538")
    d.line((9,12,10,12),fill="#decea5")
    d.line((13,12,14,12),fill="#decea5")
    d.point((10,12),fill="#332536")
    d.point((13,12),fill="#332536")
    d.line((11,15,12,15),fill="#714239")
    for x in (19,20,27,28):
        d.line((x,20,x,31),fill="#745378" if x in (19,28) else "#b48a54")
    d.line((23,23,23,31),fill="#573965")
    d.polygon([(24,22),(26,24),(24,26),(22,24)],fill="#d2a257")
    d.point((24,24),fill="#da8aff")
    for x,y in [(44,26),(36,58)]:
        d.line((x,y,x+3,y),fill="#ae8655")
        d.rectangle((x,y+1,x+3,y+5),fill="#a77559")
    for x,y in [(4,28),(20,60)]:
        d.rectangle((x,y,x+3,y+3),fill="#151421")
        d.line((x,y,x+3,y),fill="#605069")
    return im


def training_spider():
    im=Image.new("RGBA",(64,32),"#2b2332")
    d=ImageDraw.Draw(im)
    for y in range(32):
        for x in range(64):
            if (x*57+y*41+x*y)%19<4:d.point((x,y),fill="#433043")
    d.rectangle((8,8,15,15),fill="#332237")
    for x,y in [(9,10),(13,10),(10,12),(12,12)]:
        d.rectangle((x,y,x+1,y),fill="#b8e969")
    for x in range(26,39,3):
        d.line((x,2,x+7,9),fill="#726348")
    d.line((0,4,13,4),fill="#573640")
    d.line((0,6,13,6),fill="#52344b")
    return im


if __name__=="__main__":
    DEST.mkdir(parents=True,exist_ok=True)
    officer().save(DEST/"official.png")
    training_spider().save(DEST/"caustic_spider.png")
