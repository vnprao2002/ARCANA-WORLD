"""Original editable pixel/box assets for approved canonical content. No external image inputs.

Sources are procedural geometry and pixel instructions here. Generated files are candidates
until inspected in Minecraft; this script does not claim runtime or release acceptance.
"""
from pathlib import Path
from PIL import Image, ImageDraw
import base64, csv, io, json, math, uuid, random, struct, wave, sys

ROOT = Path(__file__).resolve().parents[2]
ASSET = ROOT/'src/main/resources/assets/arcanaworld'
SOURCE = ROOT/'art_source'
protected = {r['Path'].replace('\\', '/') for r in csv.DictReader((ROOT/'docs/remake/baselines/R0-2026-12-15-01/files.csv').open(encoding='utf-8-sig'))}
outputs = []

def save(path, data):
    assert path.relative_to(ROOT).as_posix() not in protected, 'Protected output '+str(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    if isinstance(data, Image.Image): data.save(path)
    else: path.write_text(json.dumps(data, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    outputs.append(path.relative_to(ROOT).as_posix())

def uid(name): return str(uuid.uuid5(uuid.NAMESPACE_URL, 'arcanaworld:authored/'+name))

# Raw Verdant: asymmetric mineral cluster, botanical inclusions and broken teal facets.
verdant = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(verdant)
d.polygon([(1,8),(4,3),(9,1),(13,4),(15,10),(11,14),(5,15),(1,12)], fill='#103E39')
d.polygon([(2,8),(5,4),(9,2),(11,5),(9,10),(4,12)], fill='#32AA7C')
d.polygon([(5,4),(9,2),(8,7),(3,9)], fill='#76D89D')
d.polygon([(10,5),(13,5),(14,10),(11,13),(8,12)], fill='#16816D')
d.line([(4,11),(7,8),(9,9),(12,7)], fill='#B5E66F', width=1)
d.line([(4,5),(6,4)], fill='#D1F4CC'); d.point((11,10), fill='#57C6A0')
save(ASSET/'textures/item/materials/raw_verdant.png', verdant)
save(ASSET/'models/item/materials/raw_verdant.json', {'parent':'minecraft:item/generated','textures':{'layer0':'arcanaworld:item/materials/raw_verdant'}})

# Caustic spore extract: sealed amber-green laboratory ampoule, readable at 16 pixels.
extract=Image.new('RGBA',(16,16));d=ImageDraw.Draw(extract)
d.rectangle((5,1,10,3),fill='#394551');d.line((6,1,9,1),fill='#A0AEB9')
d.polygon([(5,4),(10,4),(10,6),(12,8),(12,13),(10,15),(5,15),(3,13),(3,8),(5,6)],fill='#263F38')
d.polygon([(5,8),(10,8),(11,10),(10,13),(5,13),(4,11)],fill='#8FAA47')
d.line([(5,7),(5,11),(6,12)],fill='#C8DFC0');d.rectangle((7,9,9,11),fill='#D5C565')
d.point((9,7),fill='#CEE681');d.line((6,14,9,14),fill='#53754A')
save(ASSET/'textures/item/materials/caustic_mushroom_extract.png',extract)
save(ASSET/'models/item/materials/caustic_mushroom_extract.json',{'parent':'minecraft:item/generated','textures':{'layer0':'arcanaworld:item/materials/caustic_mushroom_extract'}})
save(ASSET/'models/item/caustic_mushroom_extract.json',{'parent':'arcanaworld:item/materials/caustic_mushroom_extract'})

# Spark icon: directional hot crescent with combustion edge; no magic-circle substitute.
icon = Image.new('RGBA', (16,16)); d=ImageDraw.Draw(icon)
d.polygon([(1,13),(4,7),(10,2),(15,1),(11,5),(8,9),(4,13)], fill='#662D39')
d.polygon([(2,12),(6,6),(12,2),(15,1),(10,6),(7,10)], fill='#E77032')
d.line([(3,12),(7,6),(12,3),(14,2)], fill='#FFE7A0', width=1)
for x,y in [(2,5),(5,2),(11,10),(13,7)]: d.point((x,y), fill='#F4A044')
save(ASSET/'textures/gui/skills/fire_spark_slash.png', icon)
slash=Image.new('RGBA',(32,32)); d=ImageDraw.Draw(slash)
# Tapered blade, not concentric uniform-width rainbow bands. Clear center and broken tail.
d.polygon([(2,28),(4,20),(10,11),(19,5),(29,2),(26,7),(18,11),(12,17),(7,24),(5,29)],fill='#843122')
d.polygon([(3,27),(6,18),(12,10),(21,5),(29,2),(24,7),(17,11),(11,17),(6,25)],fill='#E56A25')
d.polygon([(4,25),(8,16),(14,9),(23,4),(29,2),(23,6),(15,11),(9,18)],fill='#FFB449')
d.line([(5,23),(9,15),(15,9),(24,4),(29,2)],fill='#FFF0BC',width=1)
for points in [[(6,21),(5,17),(9,18)],[(12,13),(13,8),(16,10)],[(19,8),(23,7),(20,11)]]:d.polygon(points,fill='#F48B2E')
for px,py in [(3,19),(9,25),(16,16),(21,12)]:d.point((px,py),fill='#F6A343')
save(ASSET/'textures/particle/spark_slash.png',slash)
# Ribbon material only: geometry supplies the moving blade silhouette, not a stamped picture.
for frame in range(4):
    ribbon=Image.new('RGBA',(32,16))
    for px in range(32):
        edge=[1,3,2,4,1,2,0,3][(px+frame*2)%8]
        for py in range(edge,16-max(1,edge-1)):
            distance=abs(py-7)
            color=(255,246,183,255) if distance<=1 else (255,181,54,250) if distance<=3 else (243,91,24,235) if distance<=5 else (163,42,27,180)
            ribbon.putpixel((px,py),color)
    save(ASSET/f'textures/particle/fire_ribbon_{frame}.png',ribbon)
for frame in range(4):
    impact=Image.new('RGBA',(16,16));d=ImageDraw.Draw(impact)
    radius=3+frame
    for ray in range(7):
        angle=ray*math.tau/7+frame*.14
        tip=(round(8+math.cos(angle)*(radius+1)),round(8+math.sin(angle)*(radius+1)))
        d.polygon([(7,7),tip,(round(8+math.cos(angle+.6)*radius*.55),round(8+math.sin(angle+.6)*radius*.55))],fill=(243,106,29,220-frame*35))
    d.ellipse((6-frame//2,6-frame//2,9+frame//2,9+frame//2),fill=(255,231,145,255-frame*60))
    save(ASSET/f'textures/particle/fire_impact_{frame}.png',impact)

bubble=Image.new('RGBA',(16,16));d=ImageDraw.Draw(bubble)
d.ellipse((2,2,13,13),fill='#35583B');d.ellipse((3,3,12,12),fill='#9FC65B')
d.arc((4,4,11,11),160,280,fill='#E1F0B0',width=2);d.rectangle((9,8,10,10),fill='#6B983F')
save(ASSET/'textures/entity/authored/acid_bubble.png',bubble)

# Spear material sheet: hand-drawn metal bevels, wrapped grip, narrow cyan conductor.
spear=Image.new('RGBA',(32,32),'#252B35'); d=ImageDraw.Draw(spear)
for x,color in [(0,'#434E5D'),(4,'#8796A6'),(8,'#C8D4D8'),(12,'#2B6B7A'),(16,'#3FB6C8'),(20,'#6B526C'),(24,'#B7A273'),(28,'#343A47')]:
    d.rectangle((x,0,x+3,31),fill=color)
    d.line((x,0,x,31),fill='#17212B')
for y in range(2,31,4): d.line((20,y,23,y+2),fill='#B29A89')
save(ASSET/'textures/item/equipment/arcana_spear.png',spear)
elements=[]
def item_box(name,lo,hi,tile):
    # Minecraft item face UVs stay normalized to 0..16 even on a 32px sheet.
    faces={side:{'uv':[tile*2,0,tile*2+2,16],'texture':'#0'} for side in ['north','south','east','west','up','down']}
    elements.append({'name':name,'from':lo,'to':hi,'faces':faces})
item_box('conductor_shaft',[7.25,-10,7.25],[8.75,18,8.75],0)
item_box('wrapped_grip',[7,-5,7],[9,4,9],5)
for y in [-5,-1,3]: item_box('grip_band_'+str(y),[6.9,y,6.9],[9.1,y+.5,9.1],6)
item_box('socket',[6.5,17,6.5],[9.5,20,9.5],3)
item_box('blade_center',[7.5,20,7.5],[8.5,30.5,8.5],2)
item_box('blade_left',[5.4,21,7.65],[7.5,25,8.35],1)
elements[-1]['rotation']={'origin':[8,20,8],'axis':'z','angle':-22.5}
item_box('blade_right',[8.5,21,7.65],[10.6,25,8.35],1)
elements[-1]['rotation']={'origin':[8,20,8],'axis':'z','angle':22.5}
item_box('blade_tip',[7.85,30.5,7.7],[8.15,32,8.3],2)
item_box('core_cage',[6.5,18,7],[9.5,21,9],0)
item_box('focus_crystal',[7.35,18.5,6.8],[8.65,20.5,7.1],4)
item_box('conductor_inlay',[7.7,18,7.35],[8.3,27,7.5],4)
item_box('pommel',[6.75,-12,6.75],[9.25,-10,9.25],3)
displays={'thirdperson_righthand':{'rotation':[0,-90,0],'translation':[0,3,1],'scale':[.65,.65,.65]},'thirdperson_lefthand':{'rotation':[0,90,0],'translation':[0,3,1],'scale':[.65,.65,.65]},'firstperson_righthand':{'rotation':[0,-65,10],'translation':[1,1,-2],'scale':[.6,.6,.6]},'firstperson_lefthand':{'rotation':[0,65,-10],'translation':[1,1,-2],'scale':[.6,.6,.6]},'gui':{'rotation':[10,25,-40],'translation':[0,-1,0],'scale':[.54,.54,.54]},'ground':{'rotation':[0,0,90],'translation':[0,2,0],'scale':[.35,.35,.35]},'fixed':{'rotation':[0,0,-40],'scale':[.4,.4,.4]}}
save(ASSET/'models/item/arcana_spear.json',{'texture_size':[32,32],'textures':{'0':'arcanaworld:item/equipment/arcana_spear','particle':'arcanaworld:item/equipment/arcana_spear'},'elements':elements,'display':displays})
buffer=io.BytesIO();spear.save(buffer,format='PNG')
weapon_cubes=[]
for element in elements:
    rotation=element.get('rotation',{});angles=[0,0,0]
    if rotation:angles['xyz'.index(rotation['axis'])]=rotation['angle']
    weapon_cubes.append({'name':element['name'],'uuid':uid('arcana_spear/'+element['name']),'type':'cube','from':element['from'],'to':element['to'],'origin':rotation.get('origin',[8,8,8]),'rotation':angles,'box_uv':False,'faces':{face:{'uv':[coordinate*2 for coordinate in data['uv']],'texture':0} for face,data in element['faces'].items()}})
save(SOURCE/'models/arcana_spear.bbmodel',{'meta':{'format_version':'4.10','model_format':'java_block','box_uv':False},'name':'arcana_spear','resolution':{'width':32,'height':32},'elements':weapon_cubes,'outliner':[cube['uuid'] for cube in weapon_cubes],'display':displays,'textures':[{'name':'arcana_spear.png','id':'0','uuid':uid('arcana_spear/texture'),'width':32,'height':32,'source':'data:image/png;base64,'+base64.b64encode(buffer.getvalue()).decode()}]})

# Shared authoring schema. Boxes use Java EntityModel coordinates (feet y=24, front z<0).
# Each bone gets its own atlas space. This is original geometry, not a Vanilla model copy.
def entity_asset(name,bones,colors):
    texture=Image.new('RGBA',(128,128),'#202630'); d=ImageDraw.Draw(texture)
    cubes=[]; outliner=[]; cursor_x=cursor_y=row_h=0
    for bone in bones:
        children=[]
        for index,box in enumerate(bone['boxes']):
            x,y,z,w,h,depth=box['box']; uw=2*(w+depth); uh=h+depth
            if cursor_x+uw>128: cursor_x=0;cursor_y+=row_h+1;row_h=0
            assert cursor_y+uh<=128,(name,bone['name'])
            box['uv']=[cursor_x,cursor_y]; color=colors[box.get('material','main')]
            d.rectangle((cursor_x,cursor_y,cursor_x+uw-1,cursor_y+uh-1),fill=color)
            # Shade each box-UV face separately; a one-pixel visor must not become a dark seam.
            faces=[(depth,0,w,depth),(depth+w,0,w,depth),(0,depth,depth,h),(depth,depth,w,h),(depth+w,depth,depth,h),(2*depth+w,depth,w,h)]
            material=box.get('material','main')
            for fx,fy,fw,fh in faces:
                u,v=cursor_x+fx,cursor_y+fy
                if fh>=3:
                    d.line((u,v,u+fw-1,v),fill=colors['highlight'] if material not in ('accent','visor','skin') else color)
                    d.line((u,v+fh-1,u+fw-1,v+fh-1),fill=colors['shadow'])
                if fw>=5 and fh>=4 and material in ('main','shell','coat','trousers'):
                    if name=='caustic_spider':
                        # Broken organic mottling, no rectangular armor-panel outlines.
                        d.line([(u+1,v+fh-2),(u+2,v+fh-3),(u+fw//2,v+2)],fill=colors['highlight'])
                        if fw>=8:d.rectangle((u+fw-3,v+2,u+fw-2,v+3),fill=colors['shadow'])
                    else:d.line((u+1,v+2,u+1,v+fh-2),fill=colors['shadow'])
            if box.get('material')=='accent':
                d.line((cursor_x+1,cursor_y+1,cursor_x+uw-2,cursor_y+1),fill=colors['light'])
            # Blockbench model space is Y-up: convert feet=0; align bone and cuboid pivots.
            origin=bone['pivot']; block_origin=[origin[0],24-origin[1],-origin[2]]
            eid=uid(name+'/'+bone['name']+'/'+str(index)); children.append(eid)
            cubes.append({'name':box.get('name',bone['name']+'_'+str(index)),'uuid':eid,'type':'cube','from':[x,24-y-h,-z-depth],'to':[x+w,24-y,-z],'origin':block_origin,'rotation':[0,0,0],'inflate':box.get('inflate',0),'box_uv':True,'uv_offset':[cursor_x,cursor_y],'faces':{face:{'uv':[cursor_x,cursor_y,cursor_x+w,cursor_y+h],'texture':0} for face in ['north','south','east','west','up','down']}})
            cursor_x+=uw+1;row_h=max(row_h,uh)
        rest=bone.get('rotation',[0,0,0])
        outliner.append({'name':bone['name'],'uuid':uid(name+'/'+bone['name']),'origin':[bone['pivot'][0],24-bone['pivot'][1],-bone['pivot'][2]],'rotation':[rest[0],-rest[1],-rest[2]],'children':children,'export':True,'visibility':True})
    nodes={node['name']:node for node in outliner}
    roots=[]
    for bone in bones:
        if bone.get('parent'): nodes[bone['parent']]['children'].append(nodes[bone['name']])
        else: roots.append(nodes[bone['name']])
    animations=[]
    # Editable visual animation clips. Gameplay cast/attack timing is not changed by these clips.
    for clip,length in [('idle',2),('walk',1),('attack',.4),('hurt',.4),('death',1),('leap',.6),('acid_spit',.8)] if name=='caustic_spider' else [('idle',2),('walk',1),('interact',1)]:
        animators={}
        for bone in bones:
            bname=bone['name']; keys=[]
            if clip=='walk' and ('leg' in bname or 'arm' in bname):
                phase=1 if ('left' in bname)^('_1_' in bname or '_3_' in bname) else -1
                keys=[(0,0),(.25,22*phase),(.5,0),(.75,-22*phase),(1,0)]
            elif clip=='leap' and 'leg' in bname: keys=[(0,0),(.15,-28),(.35,18),(.6,0)]
            elif clip=='acid_spit' and bname=='head': keys=[(0,0),(.2,-18),(.4,12),(.8,0)]
            elif clip=='attack' and bname=='head':keys=[(0,-10),(.08,18),(.2,6),(.4,0)]
            elif clip=='attack' and bname.startswith('mandible'):keys=[(0,-14),(.08,22),(.2,8),(.4,0)]
            elif clip=='hurt' and bname in ('head','abdomen'):keys=[(0,-8),(.1,4),(.4,0)]
            elif clip=='death' and 'leg' in bname:keys=[(0,0),(.25,-32),(.6,-50),(1,-50)]
            elif clip=='interact' and bname=='right_arm': keys=[(0,0),(.25,-35),(.75,-35),(1,0)]
            elif clip=='idle' and bname in ('head','abdomen'): keys=[(0,0),(1,2),(2,0)]
            if keys:
                frames=[]
                for t,angle in keys:
                    rotation=[angle,0,0]
                    if name=='caustic_spider' and bname.endswith('_upper'):
                        rotation=[0,angle*.65,angle*.4*(1 if bname.startswith('left') else -1)] if clip=='walk' else [0,0,-angle*(1 if bname.startswith('left') else -1)]
                    elif name=='caustic_spider' and bname.endswith('_lower'):
                        rotation=[0,0,angle*.3*(1 if bname.startswith('left') else -1)]
                    frames.append({'uuid':uid(name+'/'+clip+'/'+bname+'/'+str(t)),'channel':'rotation','time':t,'interpolation':'linear','data_points':[{'x':str(rotation[0]),'y':str(-rotation[1]),'z':str(-rotation[2])}]})
                animators[uid(name+'/'+bname)]={'name':bname,'type':'bone','keyframes':frames}
        animations.append({'uuid':uid(name+'/'+clip),'name':'animation.'+name+'.'+clip,'loop':'loop' if clip in ('idle','walk') else 'once','length':length,'animators':animators})
    save(ASSET/f'textures/entity/authored/{name}.png',texture)
    clips={}
    for animation in animations:
        clips[animation['name'].rsplit('.',1)[1]]={'length':animation['length'],'loop':animation['loop']=='loop','bones':{a['name']:[{'time':k['time'],'rotation':[float(k['data_points'][0]['x']),-float(k['data_points'][0]['y']),-float(k['data_points'][0]['z'])]} for k in a['keyframes']] for a in animation['animators'].values()}}
    save(ASSET/f'geometry/{name}.json',{'schema':1,'texture_width':128,'texture_height':128,'bones':bones,'clips':clips})
    buffer=io.BytesIO();texture.save(buffer,format='PNG')
    save(SOURCE/f'models/{name}.bbmodel',{'meta':{'format_version':'4.10','model_format':'free','box_uv':True},'name':name,'resolution':{'width':128,'height':128},'elements':cubes,'outliner':roots,'textures':[{'name':name+'.png','id':'0','uuid':uid(name+'/texture'),'width':128,'height':128,'source':'data:image/png;base64,'+base64.b64encode(buffer.getvalue()).decode()}],'animations':animations})

def bone(name,pivot,boxes): return {'name':name,'pivot':pivot,'boxes':[{'box':v[0],'material':v[1]} for v in boxes]}
spider=[bone('abdomen',[0,16,4],[([-4,12,0,8,8,11],'main'),([-5,14,1,10,4,9],'shell'),([-3,11,2,6,2,7],'shell'),([-3,14,10,6,5,2],'main'),([-2,12,3,4,1,4],'accent')]),bone('thorax',[0,17,-3],[([-3,14,-6,6,5,6],'shell')]),bone('head',[0,17,-7],[([-3,15,-10,6,4,4],'main'),([-3,15,-11,1,1,1],'accent'),([2,15,-11,1,1,1],'accent'),([-2,16,-11,1,1,1],'accent'),([1,16,-11,1,1,1],'accent')]),bone('mandible_left',[2,18,-9],[([1,18,-12,1,3,3],'fang'),([0,20,-13,2,1,1],'fang')]),bone('mandible_right',[-2,18,-9],[([-2,18,-12,1,3,3],'fang'),([-2,20,-13,2,1,1],'fang')]),bone('venom_left',[4,17,3],[([3,16,1,3,3,5],'accent')]),bone('venom_right',[-4,17,3],[([-6,16,1,3,3,5],'accent')])]
for side,sign in [('left',1),('right',-1)]:
 for index,z in enumerate([-5,-1,3,7]):
    # Upper/distal segments are independently animated around authored joints.
    x=4 if sign>0 else -10
    upper=bone(f'{side}_leg_{index}_upper',[sign*4,18,z],[([x,17,z,6,2,2],'shell')]);upper['rotation']=[0,sign*[35,12,-12,-35][index],-sign*25];spider.append(upper)
    x=9 if sign>0 else -11
    lower=bone(f'{side}_leg_{index}_lower',[sign*10,18,z],[([x,18,z,2,9,2],'main'),([x,26,z-1,2,1,3],'fang')]);lower['rotation']=[0,0,-sign*15]
    lower['parent']=f'{side}_leg_{index}_upper';spider.append(lower)
entity_asset('caustic_spider',spider,{'main':'#2E4937','shell':'#3E6142','highlight':'#59834D','shadow':'#203727','accent':'#A3D85C','light':'#E4ED9A','fang':'#BAAF85'})
npc=[bone('body',[0,12,0],[([-4,1,-2,8,11,4],'main'),([-4,2,-3,8,6,1],'coat'),([-4,10,-2.5,8,2,5],'belt'),([-3,4,-3.5,2,2,1],'accent'),([2,7,-3.5,1,3,1],'accent')]),bone('head',[0,1,0],[([-4,-7,-4,8,8,8],'skin'),([-4,-7,-4,8,2,8],'hair'),([-4,-5,1,8,4,3],'hair'),([-3,-3,-4.2,6,1,1],'visor')]),bone('left_arm',[5,2,0],[([4,1,-2,3,9,4],'coat'),([4,10,-2,3,2,4],'skin'),([4,1,-2.5,3,2,5],'main')]),bone('right_arm',[-5,2,0],[([-7,1,-2,3,9,4],'coat'),([-7,10,-2,3,2,4],'skin'),([-7,1,-2.5,3,2,5],'main')]),bone('left_leg',[2,12,0],[([0,12,-2,4,10,4],'trousers'),([0,22,-3,4,2,5],'boots')]),bone('right_leg',[-2,12,0],[([-4,12,-2,4,10,4],'trousers'),([-4,22,-3,4,2,5],'boots')])]
for part in npc:
    if part['name']!='body': part['parent']='body'
    for box in part['boxes']:
        if box['material']=='hair':box['inflate']=.15
        if box['material']=='belt' or ('arm' in part['name'] and box['material']=='main'):box['inflate']=.06
# Split coat tails follow the hip joints; the left chest badge is not a new faction crest.
for part in npc:
    if part['name'] in ('left_leg','right_leg'):
        bx=0 if part['name']=='left_leg' else -4
        part['boxes'].append({'box':[bx,12,-2,4,5,4],'material':'coat','inflate':.18,'name':'tailored_coat_tail'})
npc[0]['boxes'] += [
    {'box':[-4,8,-3.4,2,3,1],'material':'belt','name':'document_pouch'},
    {'box':[1,3,-3.8,2,3,1],'material':'visor','name':'registration_reader'},
    {'box':[-1,1,-3.2,2,7,1],'material':'main','name':'coat_placket'},
]
entity_asset('registration_official',npc,{'main':'#303C51','coat':'#59647B','highlight':'#929BAC','shadow':'#242B3C','accent':'#BAA363','light':'#E2D29A','skin':'#B98B72','hair':'#343038','visor':'#60B7C9','belt':'#443D4A','trousers':'#373647','boots':'#262C36'})

# Original sound source: short blade sweep and crackling combustion. WAV is authoring source;
# production Minecraft requires Ogg Vorbis encoding, which is intentionally not mislabelled here.
audio=SOURCE/'audio/spark_slash.wav';audio.parent.mkdir(parents=True,exist_ok=True)
rng=random.Random(4917);rate=44100;duration=.32;previous=0;frames=[]
for i in range(int(rate*duration)):
    t=i/rate;env=math.sin(math.pi*min(1,t/duration))**2*math.exp(-t*8)
    noise=rng.uniform(-1,1);high=noise-previous*.8;previous=noise
    tone=math.sin(2*math.pi*(420*t-360*t*t))
    value=max(-1,min(1,(high*.55+tone*.14)*env))
    frames.append(struct.pack('<h',round(value*28000)))
with wave.open(str(audio),'wb') as wav:
    wav.setnchannels(1);wav.setsampwidth(2);wav.setframerate(rate);wav.writeframes(b''.join(frames))
outputs.append(audio.relative_to(ROOT).as_posix())
sys.path.insert(0,str(ROOT/'build/asset-tools'))
try:
    import soundfile as sf
except ImportError:
    raise RuntimeError('Install build-only audio encoder: python -m pip install --target build/asset-tools soundfile==0.13.1')
sound=ASSET/'sounds/skill/spark_slash.ogg'
assert sound.relative_to(ROOT).as_posix() not in protected
sound.parent.mkdir(parents=True,exist_ok=True)
samples,rate=sf.read(str(audio));sf.write(str(sound),samples,rate,format='OGG',subtype='VORBIS')
outputs.append(sound.relative_to(ROOT).as_posix())

save(SOURCE/'asset_provenance.json',{'source':'scripts/assets/build_first_playable_assets.py','method':'Original procedural pixel and cuboid authoring; no external image inputs or copied Vanilla geometry','status':'CANDIDATE_REQUIRES_MINECRAFT_VISUAL_VALIDATION','outputs':outputs,'protected_files_modified':0})
print(f'Generated {len(outputs)} authored files; runtime visual acceptance remains pending')
