"""Original nearest-sampled voxel material swatches, no external assets."""
import binascii
import json
from pathlib import Path
import struct
import zlib

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/arcanaworld/textures/vfx/native'
OUT.mkdir(parents=True, exist_ok=True)

def chunk(tag, data):
    return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', binascii.crc32(tag+data)&0xffffffff)

def png(name, pixels):
    data = b''.join(b'\x00'+bytes(n for pixel in row for n in pixel) for row in pixels)
    out = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR',struct.pack('>IIBBBBB',16,16,8,6,0,0,0))
    (OUT/(name+'.png')).write_bytes(out+chunk(b'IDAT',zlib.compress(data,9))+chunk(b'IEND',b''))
    (OUT/(name+'.png.mcmeta')).write_text(json.dumps({'texture':{'blur':False,'clamp':True}})+'\n',encoding='ascii')

chip = [[(0,0,0,0)]*16 for _ in range(16)]
for x,y,w,h,l in [(7,6,2,3,235),(8,8,3,1,255),(4,4,1,2,173),(11,5,2,1,224),
                   (12,10,1,2,163),(5,10,2,2,198),(7,12,1,1,129),(8,3,1,1,145)]:
    for i in range(y,y+h):
        for j in range(x,x+w): chip[i][j]=(l,l,l,255)
png('impact_chip',chip)

palette=[(48,42,42),(66,55,54),(55,48,48),(80,62,56),(43,37,39)]
vein=[11,10,10,9,7,6,7,8,10,11,10,9,6,5,4,3]
rock=[]
for y in range(16):
    row=[]
    for x in range(16):
        v=vein[y]
        c=palette[((x//3)*3+(y//2)*7+x%3+y%3)%len(palette)]
        if x==v or x==v+1 and y%3==0:c=(249,158,52) if (x+y)%3==0 else (176,64,30)
        elif abs(x-v)==1:c=(104,51,36)
        row.append((*c,255))
    rock.append(row)
png('molten_basalt',rock)
