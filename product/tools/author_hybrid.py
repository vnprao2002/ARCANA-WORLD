"""Original pixel art. Read the editable spell glyphs, never sample external art.
Run after author_magic_icons.py and author_arcana_gui.py. Requires Pillow.
"""
from pathlib import Path
import json, math
from PIL import Image, ImageDraw, ImageColor
root=Path(__file__).resolve().parents[1]
gui=root/'src/main/resources/assets/arcanaworld/textures/gui'
sprites=gui/'sprites/arcana'
schools=json.loads((root/'src/main/resources/data/arcanaworld/magic/catalog.json').read_text(encoding='utf8'))['schools']
# Per-innate filled silhouette, then the engraved cut through the face.
marks=[
([(5,21),(13,5),(14,15),(23,3),(26,19),(18,29),(11,28)],[(11,23),(16,18),(17,25),(22,16)]),
([(3,17),(11,19),(9,13),(16,2),(23,13),(21,19),(29,17),(23,26),(9,26)],[(8,21),(16,24),(24,21)]),
([(3,22),(9,8),(21,4),(29,20),(24,27),(6,27)],[(11,10),(15,18),(22,17),(19,25)]),
([(2,6),(26,11),(30,17),(17,27),(11,26),(19,20),(8,19),(5,15),(16,15)],[(10,10),(23,15)]),
([(5,4),(16,12),(27,4),(24,19),(18,23),(16,30),(12,22),(7,19)],[(10,12),(16,18),(22,12)]),
([(4,13),(9,7),(18,7),(15,2),(27,3),(22,13),(28,13),(11,30),(14,19),(5,20)],[(9,15),(18,14),(21,8)]),
([(2,15),(10,11),(9,4),(16,9),(24,4),(22,12),(30,16),(22,20),(23,28),(16,23),(9,28),(10,20)],[(10,16),(16,12),(22,16),(16,20),(10,16)]),
([(4,7),(16,3),(28,7),(25,21),(16,29),(7,21)],[(16,6),(16,23),(22,16)]),
([(3,8),(11,12),(16,4),(21,12),(29,8),(24,21),(19,21),(16,29),(13,21),(8,21)],[(10,15),(14,18),(18,18),(22,15)]),
([(2,11),(12,13),(16,2),(20,13),(30,11),(20,19),(16,30),(12,19)],[(13,16),(16,12),(19,16),(16,20),(13,16)]),
([(2,7),(16,13),(30,7),(25,22),(16,28),(7,22)],[(7,14),(13,18),(19,18),(25,14)]),
([(3,9),(9,9),(9,18),(13,18),(13,3),(19,3),(19,18),(23,18),(23,9),(29,9),(26,23),(16,29),(6,23)],[(11,22),(16,25),(21,22)]),
([(3,9),(10,5),(16,10),(23,5),(29,9),(28,17),(16,29),(4,17)],[(6,16),(12,16),(14,11),(18,22),(20,16),(26,16)]),
([(2,17),(11,4),(22,4),(30,15),(21,28),(10,28)],[(7,17),(13,9),(22,11),(23,18),(16,23),(12,17),(17,14)]),
([(3,3),(15,9),(28,3),(28,15),(23,28),(16,23),(8,28),(3,15)],[(8,10),(16,15),(23,10),(16,15),(16,21)]),
([(4,4),(28,4),(20,16),(28,28),(4,28),(12,16)],[(10,8),(22,8),(16,14),(16,21)]),
([(3,12),(12,12),(10,2),(21,10),(29,6),(23,17),(30,24),(18,22),(14,30),(10,21),(2,24),(8,17)],[(11,16),(16,12),(21,16),(16,20),(11,16)])]
sheet=Image.new('RGB',(17*36,5*36),'#101320')
atlas=Image.new('RGBA',(8*48,17*48))
def mix(a,b,t):return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
for i,school in enumerate(schools):
    for j,item in enumerate(school['skills']+[{'id':school['passive_id']}]):
        key=item['id'].split(':')[1]
        source=json.loads((root/'art_source/magic_icons'/(key+'.json')).read_text())
        rgb=ImageColor.getrgb('#'+source['palette']['main'])
        mask=Image.new('L',(32,32))
        d=ImageDraw.Draw(mask)
        if j==4:
            hull,cut=marks[i]
            d.polygon(hull,170);d.line(cut,0,3);d.line(cut,255,1)
        else:
            for op in source['operations']:
                if op['color']=='frame' or op.get('width')==1 and 'points' in op and len(op['points'])==3 and op['points'][0][0] in [2,25]:continue
                color={'main':170,'light':255,'dark':0}[op['color']]
                if op['kind']=='ring':
                    x,y=op['center'];r=op['radius'];d.ellipse((x-r-1,y-r-1,x+r+1,y+r+1),outline=color,width=3)
                elif op['kind']=='line':d.line(list(map(tuple,op['points'])),color,max(2,op['width']+1),joint='curve')
                else:d.polygon(list(map(tuple,op['points'])),color)
        icon=Image.new('RGBA',(32,32))
        for y in range(32):
            for x in range(32):
                v=mask.getpixel((x,y))
                edge=lambda dx,dy:mask.getpixel(((x+dx)%32,(y+dy)%32))
                if v:
                    ink=mix(rgb,(255,252,224),.85 if v==255 or not edge(0,-1) else .27 if x+y<26 else 0)
                    if not edge(0,1) and v<255:ink=mix(rgb,(32,16,58),.52)
                elif edge(0,-2) or edge(-1,0) or edge(1,0) or edge(0,1):ink=(20,12,37)
                else:continue
                icon.putpixel((x,y),ink+(255,))
        icon.save(gui/'skills'/(key+'.png'));sheet.paste(icon,(i*36+2,j*36+2),icon)
    for frame in range(8):
        # Moving ridges, negative space and branching contours across elemental families.
        for y in range(48):
            for x in range(48):
                u,v=(x-23.5)/23,(y-23.5)/23
                r,t=math.hypot(u,v),math.atan2(v,u)
                a=frame*math.tau/8
                if r>1:continue
                f=math.sin(t*(3+i%5)+a+6*r)
                z=math.cos(t*9-a*2+3*r)
                profile=[r-.46-.22*f-.11*z,r-.63-.17*math.cos(3*t+a+9*r),r-.5-.14*round(2*f),
                  r-.56-.32*f,r-.36-.38*abs(f),abs(u-.2*round(2*math.sin(9*v+a)))-.05,
                  r-.32-.53*abs(math.cos(3*t+a)),r-.46-.22*abs(z),r-.54-.17*f*z,
                  r-.24-.62*math.cos(t*2+a)**8,r-.59-.17*z,r-.55-.14*math.cos(12*r+a),
                  r-.32-.35*f,r-.52-.19*math.sin(2*t+a+8*r),abs(u-.17*math.sin(v*6+a))-.12,
                  r-.65-.09*round(f),r-.53-.17*round(f+z)][i]
                if i==15:
                    # Stop-watch with individual minute indices and two hands.
                    hand=t+math.pi/2-a
                    if .82<r<.91 or .63<r<.79 and math.cos(12*t)>.89 or r<.1:
                        profile=0
                    elif r<.68 and abs(math.sin(hand)*r)<.053 and math.cos(hand)>0 or r<.46 and abs(u+v)<.082 and u<0:
                        profile=-.1
                    else:continue
                if i==10:
                    # Umbra with a travelling rim of penumbral light.
                    if r<.59:
                        atlas.putpixel((frame*48+x,i*48+y),(24,10,50,199))
                        continue
                    profile=r-.64-.028*math.sin(t*11+a)
                if profile>.12:continue
                ink=mix(rgb,(255,250,227),.85 if abs(profile)<.055 else .16 if profile<0 else 0)
                atlas.putpixel((frame*48+x,i*48+y),ink+(230 if abs(profile)<.07 else 132 if profile<0 else 65,))
atlas.save(gui.parent/'vfx/element_motion.png')
(root/'build/art').mkdir(exist_ok=True,parents=True)
sheet.resize((1224,360),0).save(root/'build/art/skill-insignia.png')
socket=Image.new('RGBA',(32,32));d=ImageDraw.Draw(socket)
for n,col in enumerate(['#0c0e1a','#d8bb83','#714375','#64ced4','#19162b']):
    d.regular_polygon((15.5,15.5,16-n),8,fill=col)
socket.save(gui/'passive_socket.png')
for kind,face,edge in [('button_pressed','#133347','#5296a4'),('button_disabled','#242230','#474352'),('inscription','#141321','#ce995e')]:
    im=Image.new('RGBA',(32,17));d=ImageDraw.Draw(im)
    d.rounded_rectangle((0,0,31,16),3,'#0b0b14',edge)
    d.rounded_rectangle((2,3,29,15),2,face,'#37394b')
    d.line((4,14,27,14),edge)
    im.save(sprites/(kind+'.png'))
    (sprites/(kind+'.png.mcmeta')).write_bytes((sprites/'button_idle.png.mcmeta').read_bytes())
# Split crystal and rising wings
em=Image.new('RGBA',(32,32));d=ImageDraw.Draw(em)
for s in [-1,1]:
    for k in range(3):
        x=16+s*(15-k);y=3+k*6
        d.polygon([(x,y),(16+s*6,y+6),(16+s*4,y+12),(x,y+5)],['#fff2bb','#d89961','#a077ea'][k])
        d.line((x,y+2,16+s*7,y+7),'#73507a')
    d.polygon([(16,1),(16+s*6,14),(16,30)],'#7dfbfa' if s<0 else '#338de1')
d.polygon([(16,7),(19,14),(16,22),(13,14)],'#211c44')
d.line((16,12,16,16),'white')
em.save(gui/'emblem.png')
mono=Image.new('RGBA',em.size,'white');mono.putalpha(em.getchannel('A'));mono.save(gui/'emblem_mono.png')
letters={'A':[14,17,17,31,17,17,17],'R':[30,17,17,30,20,18,17],'C':[15,16,16,16,16,16,15],'N':[17,25,25,21,19,19,17],'W':[17,17,17,21,21,21,10],'O':[14,17,17,17,17,17,14],'L':[16,16,16,16,16,16,31],'D':[30,17,17,17,17,17,30]}
logo=Image.new('RGBA',(184,32));logo.paste(em);d=ImageDraw.Draw(logo)
for i,ch in enumerate('ARCANA WORLD'):
    for y,row in enumerate(letters.get(ch,[])):
        for x in range(5):
            if row&(16>>x):
                xx=36+12*i+x*2;yy=8+y*2
                d.rectangle((xx,yy,xx+1,yy+3),'#392447')
                d.rectangle((xx,yy,xx+1,yy+1),['#fff8d9','#ffe6ab','#edbc76','#d38d59'][y//2] if i<6 else ['#e4ffff','#98f5ff','#4dc4ee','#758bff'][y//2])
logo.save(gui/'arcana_world.png')
