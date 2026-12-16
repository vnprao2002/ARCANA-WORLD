"""Original editable vector concept sheet. Never installed as a game texture or runtime evidence."""
from pathlib import Path
from html import escape
from PIL import Image, ImageDraw, ImageFont
import json

ROOT=Path(__file__).resolve().parents[2]
OUT=ROOT/'art_source/concepts';OUT.mkdir(parents=True,exist_ok=True)
image=Image.new('RGB',(1200,640),'#171B24');draw=ImageDraw.Draw(image)
font=ImageFont.truetype('C:/Windows/Fonts/consola.ttf',17)
svg=['<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="640" viewBox="0 0 1200 640">','<rect width="1200" height="640" fill="#171B24"/>']
def line(points,color,width=2):
    draw.line(points,fill=color,width=width)
    svg.append('<polyline points="'+ ' '.join(f'{x},{y}' for x,y in points)+f'" fill="none" stroke="{color}" stroke-width="{width}"/>')
def poly(points,color):
    draw.polygon(points,fill=color);svg.append('<polygon points="'+' '.join(f'{x},{y}' for x,y in points)+f'" fill="{color}"/>')
def text(x,y,value,color='#E7EAF0'):
    draw.text((x,y),value,font=font,fill=color);svg.append(f'<text x="{x}" y="{y+17}" font-family="monospace" font-size="17" fill="{color}">{escape(value)}</text>')
text(24,20,'ARCANA WORLD / SILHOUETTE STUDY');text(24,46,'Original design proposal - not a production texture or in-game screenshot','#D5B35C')
for x in [16,412,808]:line([(x,90),(x+376,90),(x+376,616),(x,616),(x,90)],'#515B6A')
text(32,106,'ARCANA SPEAR');text(428,106,'CAUSTIC SPIDER');text(824,106,'REGISTRATION OFFICIAL')
# The point narrows continuously; the cage and wrap have different visual weights.
poly([(199,157),(176,235),(187,225),(190,252),(208,252),(211,225),(222,235)],'#899BAA')
poly([(199,157),(197,222),(203,222)],'#D5E2E4')
poly([(191,247),(207,247),(204,274),(194,274)],'#344A55')
poly([(197,250),(203,250),(203,266),(197,266)],'#4BAACD')
poly([(196,273),(203,273),(203,509),(196,509)],'#657581')
poly([(193,366),(206,366),(206,446),(193,446)],'#514552')
for py in range(371,446,12):line([(194,py),(205,py+4)],'#AF9A82',2)
line([(191,510),(208,510)],'#B5A16D',5)
text(32,540,'Piercing point / core cage');text(32,566,'Wrapped grip / counterweight')
# Top-down organic study: eight legs attach to a small thorax around a swollen abdomen.
poly([(560,238),(579,216),(619,216),(639,238),(647,293),(632,329),(572,329),(552,293)],'#3E6142')
poly([(575,240),(588,228),(612,228),(626,242),(632,290),(616,309),(583,309),(567,289)],'#59834D')
poly([(571,327),(629,327),(632,366),(620,391),(579,391),(567,366)],'#2E4937')
poly([(579,390),(620,390),(626,416),(612,435),(587,435),(574,417)],'#3E6142')
for i in range(4):
    z=333+i*14
    for sign in [-1,1]:
        line([(600+sign*27,z),(600+sign*(72+i*5),z-36+i*18),(600+sign*(109+i*5),z+24+i*13)],'#59834D',9)
        line([(600+sign*25,z),(600+sign*(72+i*5),z-36+i*18)],'#7C9861',2)
for px in [580,616]:poly([(px,422),(px+5,443),(px+2,451),(px-2,433)],'#BAAF85')
for px in [576,620]:poly([(px,298),(px+8,304),(px+6,326),(px-2,321)],'#A3D85C')
for px in [584,592,608,616]:line([(px,414),(px+2,414)],'#D5E789',3)
text(428,540,'Eight legs / raised knees');text(428,566,'Swollen abdomen / venom sacs')
# Front-facing administrative uniform; no invented faction emblem.
poly([(966,166),(1010,166),(1015,183),(1015,221),(1003,235),(974,235),(960,221),(960,185)],'#B98B72')
poly([(966,163),(1012,163),(1018,180),(978,180),(963,190)],'#343038')
poly([(961,237),(1016,237),(1036,269),(1023,351),(1034,399),(1001,410),(990,377),(979,410),(946,399),(956,351),(941,269)],'#59647B')
poly([(978,239),(990,253),(1002,239),(1000,352),(981,352)],'#303C51')
poly([(941,259),(956,265),(947,343),(927,341)],'#303C51');poly([(1018,264),(1035,259),(1048,341),(1028,343)],'#303C51')
line([(958,351),(1022,351)],'#443D4A',9)
poly([(950,348),(969,348),(969,377),(950,377)],'#443D4A')
poly([(1004,268),(1018,268),(1018,287),(1004,287)],'#D5B35C');poly([(1009,272),(1013,277),(1009,282),(1005,277)],'#4BAACD')
poly([(956,408),(981,408),(980,483),(953,483)],'#373647');poly([(1000,408),(1026,408),(1029,483),(1002,483)],'#373647')
line([(951,486),(982,486)],'#262C36',15);line([(1001,486),(1032,486)],'#262C36',15)
text(824,540,'Tailored coat / chest badge');text(824,566,'Pouch / registration reader')
svg.append('</svg>')
(OUT/'first_playable_silhouettes.svg').write_text('\n'.join(svg)+'\n',encoding='utf-8')
image.save(OUT/'first_playable_silhouettes.png')
print('Editable SVG and original concept PNG created; no game resources changed')
