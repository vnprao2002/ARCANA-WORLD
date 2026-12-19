"""Author the original pixel sprites for the early cultivation crafting chain."""
from pathlib import Path
from PIL import Image, ImageDraw
OUT=Path(__file__).resolve().parents[1]/"src/main/resources/assets/arcanaworld/textures"

def save(image,path):
    target=OUT/path
    target.parent.mkdir(parents=True,exist_ok=True)
    image.save(target,optimize=True)

def item(rows,colors,path):
    assert len(rows)==16 and all(len(row)==16 for row in rows)
    image=Image.new("RGBA",(16,16))
    for y,row in enumerate(rows):
        for x,point in enumerate(row):
            if point != ".":
                image.putpixel((x,y),colors[point])
    save(image,path)

def main():
    item([
        "................",".......N........","......NTN.......",".....NTCTN......",
        "....NTCTSN......","....NTTWSNN.....","...NXGTCSQSN....","..NXGSTTQCTSN...",
        "..NXXGTSSTWTN...","..NGGSTXQCSTN...","...NGSSNQSTN....","...NSSNXSTN.....",
        "....NNSSNN......","......NN........","................","................",
    ],{"N":(20,41,53,255),"X":(36,54,79,255),"G":(43,91,108,255),
       "T":(54,159,168,255),"C":(119,231,225,255),"W":(213,255,245,255),
       "S":(74,117,164,255),"Q":(55,104,132,255)},"item/raw_aquamarine.png")

    item([
        "................","..........DD....",".........DTTD...",".........DETD...",
        "........DHTD....","........DHD.....",".......DHTD.....",".......DHD......",
        "......DHTD......","......DHD.......",".....DHTD.......","....DDHD........",
        "..DDGODODD......",".DPOGOPPOD......","..DDPOODD.......","....DDD.........",
    ],{"D":(41,30,45,255),"E":(223,172,100,255),"T":(171,126,88,255),
       "H":(113,67,60,255),"G":(151,118,164,255),"O":(99,72,134,255),
       "P":(77,54,115,255)},"item/qi_gathering_incense.png")

    base=Image.new("RGB",(16,16),"#2b203e")
    d=ImageDraw.Draw(base)
    d.rectangle((1,1,14,14),outline="#916db0",width=2)
    d.rectangle((4,4,11,11),fill="#503755",outline="#ca9b61",width=1)
    for y in range(5,11):
        for x in range(5,11):
            if (x+2*y)%4==0:
                d.point((x,y),fill="#76558d")
    save(base,"block/qi_gathering_incense_base.png")

    for key,palette in {
        "stem":("#87583f","#a6784c","#603c36","#d4a265"),
        "tip":("#55453e","#765e50","#302b30","#ac8068"),
        "ember":("#a8552f","#f68b39","#6c3a36","#ffd87b"),
    }.items():
        image=Image.new("RGB",(16,16),palette[0])
        for y in range(16):
            for x in range(16):
                tile=(x*5+(y//2)*7)%13
                if tile<5:
                    image.putpixel((x,y),tuple(bytes.fromhex(palette[1][1:])))
                elif tile>10:
                    image.putpixel((x,y),tuple(bytes.fromhex(palette[2][1:])))
                elif tile==7:
                    image.putpixel((x,y),tuple(bytes.fromhex(palette[3][1:])))
        save(image,f"block/qi_gathering_incense_{key}.png")

if __name__=="__main__":
    main()
