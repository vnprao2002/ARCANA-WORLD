"""Deterministic 1x pixel sprites. No text, antialiasing, concept-image crop or protected-file replacement."""
from pathlib import Path
import csv, json
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[2]
P={'background':'#171B24','panel':'#292F3B','border':'#515B6A','primary':'#9575CD','selected':'#D5B35C','success':'#65B879','danger':'#CF5C5C','mana':'#4BAACD','disabled':'#777D87','text':'#E7EAF0','stud':'#A6AFBD','hover':'#62488F','pressed':'#493568','button':'#523A78'}
image=Image.new('RGBA',(256,256));draw=ImageDraw.Draw(image);regions={}
def region(name,x,y,w,h,border=0):
    for other in regions.values():
        assert x+w<=other['x'] or other['x']+other['width']<=x or y+h<=other['y'] or other['y']+other['height']<=y, name
    assert x+w<=256 and y+h<=256
    regions[name]=dict(x=x,y=y,width=w,height=h,border=border);return x,y,w,h
def box(name,x,y,w,h,fill,edge='border',border=2,stud=False):
    region(name,x,y,w,h,border);draw.rectangle((x,y,x+w-1,y+h-1),fill=P['background']);draw.rectangle((x+1,y+1,x+w-2,y+h-2),fill=P[edge]);draw.rectangle((x+2,y+2,x+w-3,y+h-3),fill=P[fill])
    # Directional bevel: cool upper lip, dark lower seam; never a blurred gradient.
    draw.line((x+2,y+1,x+w-3,y+1),fill=P['stud'] if stud else P[edge])
    draw.line((x+1,y+2,x+1,y+h-3),fill=P['border'])
    draw.line((x+2,y+h-2,x+w-2,y+h-2),fill='#0D1119')
    if stud:
        for dx,dy in [(1,1),(w-4,1),(1,h-4),(w-4,h-4)]:
            draw.rectangle((x+dx,y+dy,x+dx+2,y+dy+2),fill='#343E4C')
            draw.line((x+dx,y+dy,x+dx+2,y+dy),fill=P['stud'])
            draw.point((x+dx+1,y+dy+1),fill=P['selected'])
box('panel',0,208,32,32,'panel',border=9,stud=True)
# Machined corner brackets, recessed stone and a thin brass conductor terminate at rivets.
for flip_x,flip_y in [(False,False),(True,False),(False,True),(True,True)]:
    def point(px,py):return (31-px if flip_x else px,208+(31-py if flip_y else py))
    draw.line([point(2,9),point(2,2),point(9,2)],fill='#9AA7B5',width=2)
    draw.line([point(4,9),point(4,4),point(9,4)],fill='#343E4C',width=1)
    draw.line([point(6,9),point(6,6),point(9,6)],fill=P['selected'],width=1)
    draw.point(point(3,3),fill=P['text'])
box('title',16,0,12,12,'background')
for i,state in enumerate(['normal','hover','pressed','disabled']):
    box('button_'+state,i*24,16,20,20,{'normal':'button','hover':'hover','pressed':'pressed','disabled':'panel'}[state],edge='primary' if state!='disabled' else 'border')
    x=100+i*20;y=16;box('close_'+state,x,y,16,16,'panel' if state=='normal' else {'hover':'primary','pressed':'pressed','disabled':'disabled'}[state])
    draw.line((x+5,y+5,x+10,y+10),fill=P['text'],width=1);draw.line((x+10,y+5,x+5,y+10),fill=P['text'],width=1)
for i,state in enumerate(['normal','hover','selected','disabled']):box('tab_'+state,i*24,40,20,20,'background' if state=='selected' else ('panel' if state in ('normal','hover') else state),edge='selected' if state=='selected' else 'border')
box('slot',0,64,18,18,'background',border=2)
region('slot_selected',22,64,18,18);draw.rectangle((22,64,39,81),outline=P['selected'],width=2)
region('slot_locked',44,64,18,18);draw.rectangle((45,65,60,80),fill=(23,27,36,170));draw.rectangle((50,72,56,77),fill=P['disabled']);draw.line((51,72,51,69,55,69,55,72),fill=P['disabled'],width=1)
region('cooldown_overlay',66,64,16,16);draw.rectangle((66,64,81,79),fill=(23,27,36,190))
box('keybind',86,64,12,12,'background')
box('progress_track',0,88,12,8,'background')
for i,color in enumerate(['danger','mana','success','primary','selected']):
    x=16+i*12;region('progress_'+color,x,88,8,4);draw.rectangle((x,88,x+7,91),fill=P[color])
for i,state in enumerate(['off','on','disabled_off','disabled_on']):
    x=i*16;box('checkbox_'+state,x,104,12,12,'background')
    if state.endswith('on'):draw.line((x+3,110,x+5,112,x+9,107),fill=P['disabled'] if state.startswith('disabled') else P['success'],width=2)
box('scroll_track',68,104,8,16,'background');box('scroll_thumb',80,104,8,8,'disabled');box('scroll_hover',92,104,8,8,'primary')
region('separator',0,128,16,2);draw.rectangle((0,128,15,129),fill=P['border'])
box('tooltip',0,136,12,12,'background')
for i,direction in enumerate(['up','down','left','right']):
    x=16+i*12;region('arrow_'+direction,x,136,8,8)
    points={'up':[(x+1,141),(x+4,138),(x+7,141)],'down':[(x+1,138),(x+4,141),(x+7,138)],'left':[(x+5,137),(x+2,140),(x+5,143)],'right':[(x+2,137),(x+5,140),(x+2,143)]}[direction]
    draw.line(points,fill=P['text'],width=1)
region('focus_ring',76,136,18,18);draw.rectangle((76,136,93,153),outline=P['text'],width=1)

# Secondary actions use steel, not the primary-action purple.
for i,state in enumerate(['normal','hover','pressed','disabled']):
    box('secondary_'+state,104+i*24,40,20,20,'background' if state=='pressed' else 'panel',edge='stud' if state=='hover' else 'border')
for i,state in enumerate(['normal','hover','selected']):
    box('card_'+state,104+i*24,64,20,18,'background' if state=='normal' else 'panel',edge='selected' if state=='selected' else 'border',border=3)
box('inset',104,88,16,16,'background',border=3)
region('mana_glyph',128,88,12,12)
draw.polygon([(134,88),(138,94),(138,97),(134,99),(130,97),(130,94)],fill='#234F6C',outline=P['mana'])
draw.line((133,92,132,95,133,96),fill='#B3E8ED')
region('arcana_crest',144,88,16,16)
draw.polygon([(152,88),(158,96),(152,103),(146,96)],fill=P['border'],outline=P['selected'])
draw.polygon([(152,91),(155,96),(152,100),(149,96)],fill=P['mana'])
draw.line((152,92,152,97),fill=P['text'])

# Individual 12px school glyphs: shape, rather than recolor alone, carries identity.
glyphs={
 'fire':('#ED914D',[[(6,0),(9,5),(8,7),(11,5),(10,10),(6,11),(2,9),(2,6),(4,7),(4,3)]]),
 'water':('#4BAACD',[[(6,0),(10,7),(10,9),(6,11),(2,9),(2,7)]]),
 'earth':('#B3936B',[[(1,10),(4,2),(8,2),(11,10)],[(4,7),(8,7)]]),
 'wind':('#9BCFBE',[[(1,3),(8,3),(10,1)],[(2,6),(10,6)],[(1,9),(7,9),(9,11)]]),
 'plant':('#65B879',[[(1,10),(2,5),(6,2),(11,1),(10,6),(6,10),(1,10)],[(2,9),(8,4)]]),
 'lightning':('#F1CB65',[[(7,0),(2,6),(6,6),(4,11),(10,4),(6,4),(7,0)]]),
 'ice':('#A1DDE6',[[(6,0),(6,11)],[(1,2),(10,9)],[(1,9),(10,2)],[(3,0),(6,3),(9,0)],[(3,11),(6,8),(9,11)]]),
 'metal':('#B7C0CB',[[(1,2),(10,2),(8,5),(7,5),(7,8),(10,9),(10,11),(2,11),(2,9),(5,8),(5,5),(2,5),(1,2)]]),
 'poison':('#A5C663',[[(4,1),(8,1),(8,5),(10,8),(10,11),(2,11),(2,8),(4,5),(4,1)],[(3,8),(9,8)]]),
 'light':('#E8DDA0',[[(6,0),(7,4),(11,6),(7,7),(6,11),(5,7),(1,6),(5,4),(6,0)]]),
 'shadow':('#A69CC7',[[(8,1),(4,1),(1,5),(2,9),(6,11),(10,9),(6,8),(5,4),(8,1)]]),
 'sound':('#C1ADD3',[[(1,4),(3,4),(6,1),(6,10),(3,7),(1,7),(1,4)],[(8,3),(10,5),(10,7),(8,9)]]),
 'blood':('#CC6773',[[(6,1),(9,6),(9,9),(6,11),(3,9),(3,6),(6,1)],[(5,6),(4,8)]]),
 'gravity':('#AAA2D4',[[(0,6),(3,3),(8,2),(11,5),(8,8),(3,9),(0,6)],[(4,5),(7,4),(8,6),(5,7),(4,5)]]),
 'spatial':('#92BDD3',[[(2,1),(5,1),(5,4),(8,4),(8,8),(10,8)],[(1,4),(3,4),(3,8),(6,8),(6,11)]]),
 'chrono':('#D5B35C',[[(2,1),(10,1),(3,10),(10,10)],[(3,1),(10,10)],[(6,4),(6,7)]]),
 'chaos':('#CF83BD',[[(1,3),(7,0),(11,6),(8,11),(2,9),(1,3)],[(1,3),(8,7),(7,0)],[(2,9),(8,7),(11,6)]]),
}
for i,(school,(color,paths)) in enumerate(glyphs.items()):
    gx=(i%12)*20;gy=168+(i//12)*20;region('school_'+school,gx,gy,12,12)
    for points in paths:draw.line([(gx+px,gy+py) for px,py in points],fill=color,width=1)

def write(path,data):
    baseline=ROOT/'docs/remake/baselines/R0-2026-12-15-01/files.csv'
    protected={r['Path'].replace('\\','/') for r in csv.DictReader(baseline.open(encoding='utf-8-sig'))}
    assert path.relative_to(ROOT).as_posix() not in protected,'Protected output'
    path.parent.mkdir(parents=True,exist_ok=True);path.write_text(data,encoding='utf-8')
asset=ROOT/'src/main/resources/assets/arcanaworld'
target=asset/'textures/gui/interface_widgets.png'
protected={r['Path'].replace('\\','/') for r in csv.DictReader((ROOT/'docs/remake/baselines/R0-2026-12-15-01/files.csv').open(encoding='utf-8-sig'))}
assert target.relative_to(ROOT).as_posix() not in protected,'Protected texture output'
target.parent.mkdir(parents=True,exist_ok=True);image.save(target)
write(target.with_suffix('.png.mcmeta'),json.dumps({'texture':{'blur':False,'clamp':False}},indent=2)+'\n')
write(asset/'gui/interface_regions.json',json.dumps({'size':[256,256],'palette':P,'regions':regions},indent=2)+'\n')
entries=',\n'.join(f'        Map.entry("{k}",new Region({v["x"]},{v["y"]},{v["width"]},{v["height"]},{v["border"]}))' for k,v in regions.items())
write(ROOT/'src/client/java/com/arcanaworld/client/gui/theme/InterfaceSprites.java','''package com.arcanaworld.client.gui.theme;
import java.util.Map;
/** Generated by scripts/assets/build_interface_atlas.py. */
public final class InterfaceSprites {
    public record Region(int x,int y,int width,int height,int border) {}
    public static final Map<String,Region> REGIONS=Map.ofEntries(
'''+entries+''');
    private InterfaceSprites(){}
}
''')
preview=ROOT/'docs/remake/gui-evidence';preview.mkdir(parents=True,exist_ok=True)
for scale in [2,3,4]:image.resize((256*scale,256*scale),Image.Resampling.NEAREST).save(preview/f'interface_atlas_{scale}x.png')
with (preview/'sprite_coordinates.csv').open('w',newline='',encoding='utf-8') as f:
    writer=csv.DictWriter(f,fieldnames=['Sprite','x','y','width','height','border']);writer.writeheader();writer.writerows(dict(Sprite=k,**v) for k,v in regions.items())
print(f'{len(regions)} sprites;256x256RGBA;nearest previews2x/3x/4x;no baked text')
