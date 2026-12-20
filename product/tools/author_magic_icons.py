"""Original pixel-vector skill/passive icon sources. No copied textures or legacy assets."""
from pathlib import Path
import json
import math
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/arcanaworld'
SOURCE = ROOT / 'art_source/magic_icons'
catalog = json.loads((ROOT / 'src/main/resources/data/arcanaworld/magic/catalog.json').read_text(encoding='utf-8'))
# Original per-school palettes, copper framing and restrained luminous centers.
COLORS = ['ee8141', '54bcd6', 'bd9568', '8cdcc7', '7fc46c', 'dcd675', '9fdce9', 'b8cbd1',
          'a8bd53', 'f7e0a3', 'a58fc3', 'b7a5dc', 'd76779', 'a88ada', '6dc9c6', 'dfc38d', 'c282b9']
SCHOOL_VI = ['Hỏa','Thủy','Thổ','Phong','Mộc','Lôi','Băng','Kim','Độc','Quang','Ám','Âm thanh','Huyết mạch','Trọng lực','Không gian','Thời gian','Hỗn mang']
STATUS_VI = ['Cháy','Ướt','Lạnh','Đóng băng','Trói chân','Điện giật','Ăn mòn giáp','Chảy máu','Ghì xuống đất','Trì hoãn thời gian','Dấu ấn hỗn mang']

def line(*xy, color='main', width=2):
    return dict(kind='line', points=[list(xy[i:i+2]) for i in range(0, len(xy), 2)], color=color, width=width)

def ring(x, y, radius, color='main'):
    return dict(kind='ring', center=[x, y], radius=radius, color=color)

def poly(*xy, color='main'):
    return dict(kind='polygon', points=[list(xy[i:i+2]) for i in range(0, len(xy), 2)], color=color)

# Four separately authored compositions in canonical slot order for every school.
GLYPHS = {
'fire': [[poly(8,24,13,12,16,6,18,15,25,9,21,23,15,26),line(10,23,23,10,color='light')],
         [ring(16,16,9),line(10,13,15,9,23,12,23,20,17,24,10,20,12,15,18,14,20,18,16,20)],
         [line(7,24,13,22,12,17,18,17,17,11,24,9,width=4),poly(20,7,27,8,24,15),line(22,10,24,10,color='light',width=1)],
         [poly(7,12,13,7,19,12,17,19,10,21),line(19,12,26,5),line(20,17,27,11),line(8,25,16,25,21,23,color='light')]],
'water': [[line(6,10,25,10),line(6,16,24,16),line(6,22,22,22),poly(22,7,27,10,22,13)],
          [ring(16,15,9),ring(13,12,2,color='light'),line(10,26,22,26)],
          [line(5,22,9,16,13,16,12,11,17,8,22,10,23,16,27,19,width=3),line(7,26,25,26,color='light')],
          [ring(16,16,10),line(8,16,12,10,20,10,24,16,20,22,13,21,12,16,16,14,19,17,16,19,width=2)]],
'earth': [[poly(8,12,17,7,24,13,21,23,12,25,6,19),line(10,14,17,11,21,14,color='light')],
          [poly(6,10,25,10,25,25,6,25),line(6,17,25,17,color='dark'),line(14,10,14,17,color='dark'),line(19,18,19,25,color='dark')],
          [poly(5,25,9,17,12,25),poly(12,23,17,11,21,23),poly(21,21,25,6,28,21)],
          [ring(16,16,10),line(6,15,14,17,11,23,color='dark',width=3),line(17,6,16,14,24,19,color='dark',width=3)]],
'wind': [[line(6,23,12,13,25,8,21,16,11,24),line(13,15,26,5,color='light')],
         [line(5,10,20,10,16,6),line(6,16,27,16,22,11),line(6,22,20,22,16,26)],
         [line(7,8,25,8,9,13,23,14,11,18,20,19,15,25,width=3)],
         [line(16,5,26,11,26,22,16,27,6,22,6,11,16,5),line(12,12,22,14,11,18,18,22,color='light')]],
'plant': [[line(7,25,24,8),poly(14,15,8,9,17,10),poly(17,12,18,6,25,7),line(8,25,5,20)],
          [line(16,6,16,17,9,24),line(16,16,23,24),line(13,20,5,21),line(20,21,27,19),line(16,13,10,10)],
          [line(6,10,25,24),line(6,24,25,10),line(9,8,10,25),line(21,7,21,25),poly(13,13,16,6,19,13)],
          [poly(5,17,5,12,8,12,8,9,12,9,12,6,19,6,19,8,24,8,24,11,27,11,27,17,23,17,23,20,9,20,9,17),
           line(16,25,16,15,20,12,color='dark',width=4),line(16,19,12,15,9,15,color='dark',width=2),
           line(16,23,16,16,color='light',width=1),line(16,25,12,27,8,27,color='main',width=2),
           line(16,25,20,27,24,27,color='main',width=2),line(13,8,17,8,color='light',width=1)]],
'lightning': [[poly(18,5,8,17,15,17,12,27,25,12,18,12)],
              [line(5,23,11,23,16,16,21,16,27,7),poly(16,6,10,14,17,14,15,21,24,10,18,10)],
              [line(7,7,25,7,25,25,7,25,7,7),line(7,16,25,16),line(16,7,16,25),poly(18,11,12,18,17,18,14,23,22,15,17,15,color='light')],
              [line(16,5,16,22,width=4),poly(10,18,16,27,22,18),line(7,7,10,12,6,14),line(25,7,22,12,26,14)]],
'ice': [[poly(6,9,12,13,8,24),poly(14,6,19,12,15,23),poly(22,11,27,16,22,26)],
        [poly(6,24,7,10,12,7,16,11,21,6,25,10,26,24),line(11,12,12,23,color='light'),line(21,11,21,23,color='light')],
        [line(16,5,16,27),line(6,10,26,22),line(6,22,26,10),ring(16,16,5)],
        [ring(16,16,10),line(16,6,13,13,6,16,13,19,16,26,19,19,26,16,19,13,16,6,color='light')]],
'metal': [[poly(7,24,20,7,25,7,25,12,11,26),line(11,22,22,10,color='light')],
          [line(8,7,8,20,12,25,20,25,24,20,24,7,width=4),line(7,11,10,11,color='light'),line(22,11,25,11,color='light')],
          [ring(16,16,6),line(16,5,16,13),line(27,16,19,16),line(16,27,16,19),line(5,16,13,16),line(8,8,12,12),line(24,24,20,20)],
          [poly(6,7,11,7,11,11,15,11,15,7,20,7,20,11,25,11,25,23,16,28,6,23),line(16,14,16,23,color='light')]],
'poison': [[poly(8,13,15,6,23,10,26,18,20,24,10,23,6,18),ring(14,14,2,color='light'),ring(21,18,2,color='dark')],
           [ring(10,18,5),ring(16,13,7),ring(23,19,5),line(8,25,23,25,color='light')],
           [ring(16,16,4),ring(7,7,2),ring(25,8,2),ring(24,25,2),line(10,10,13,13),line(20,12,23,10),line(20,20,23,23)],
           [line(6,10,11,6,20,6,26,11),line(9,14,7,21),line(16,13,14,23),line(24,15,22,25),line(5,27,27,27,color='light')]],
'light': [[line(5,24,25,6,width=4),line(6,15,12,15,color='light'),line(18,24,18,19,color='light')],
          [ring(16,16,4),ring(16,8,4),ring(24,16,4),ring(16,24,4),ring(8,16,4),line(16,12,16,20,color='light')],
          [ring(16,16,6),line(16,4,16,8),line(16,24,16,28),line(4,16,8,16),line(24,16,28,16),line(7,7,10,10),line(22,22,25,25)],
          [line(13,6,13,23,width=3),line(19,6,19,23,width=3),ring(16,25,8),line(8,11,24,11,color='light')]],
'shadow': [[poly(7,25,12,14,23,6,25,11,17,21),line(6,21,12,27,color='light')],
           [ring(16,24,10),line(8,24,8,14,11,17,11,10),line(24,24,24,14,21,17,21,10),line(16,22,16,6)],
           [line(8,10,8,22),line(16,6,16,26,width=3),line(24,10,24,22),line(5,19,11,19),line(12,22,20,22),line(21,19,27,19)],
           [ring(16,16,10),poly(16,6,13,12,13,20,16,26,9,24,5,16,9,8,color='light'),line(12,16,25,16,color='dark',width=3)]],
'sound': [[line(7,12,7,20,width=3),line(12,9,15,12,15,20,12,23),line(20,6,25,12,25,20,20,26)],
          [line(5,25,6,16,10,9,16,6,22,9,26,16,27,25),line(9,25,10,18,13,13,19,13,22,18,23,25,color='light')],
          [ring(16,16,9),line(6,15,12,15,15,10,17,23,21,16,26,16,color='light')],
          [line(6,8,6,24),line(11,12,11,20),line(16,5,16,27),line(21,10,21,22),line(26,7,26,25),ring(16,16,10,color='light')]],
'blood': [[poly(8,26,14,12,15,5,20,12,19,17),line(11,21,21,11,color='light')],
          [ring(8,16,4),ring(24,16,4),line(12,16,20,16,width=3),line(16,11,16,21,color='light')],
          [poly(6,26,8,17,13,21,16,8,20,19,25,13,27,26),ring(9,9,2),ring(23,6,2)],
          [line(6,24,12,22,11,16,17,17,18,11,25,9,width=4),poly(21,6,28,9,24,15),line(19,10,17,6,color='light')]],
'gravity': [[ring(10,16,4),line(16,16,27,16,23,12),line(27,16,23,20),line(11,8,16,4),line(11,24,16,28)],
            [ring(16,16,10),ring(16,16,4),line(16,10,16,5),line(16,22,16,27)],
            [ring(16,16,3),ring(16,16,9),line(5,7,12,12),line(27,7,20,12),line(5,25,12,20),line(27,25,20,20)],
            [ring(16,16,7),line(5,14,10,10,22,10,27,14,27,18,22,22,10,22,5,18,5,14),line(16,6,16,26,color='dark',width=4)]],
'spatial': [[line(7,25,25,7,width=3),line(6,20,11,20,11,25,color='light'),line(21,6,21,11,26,11,color='light')],
            [ring(8,17,5),ring(24,15,5),line(10,7,22,7,19,4),line(22,25,10,25,13,28)],
            [ring(7,8,3),ring(25,8,3),ring(7,24,3),ring(25,24,3),line(10,11,22,21),line(22,11,10,21),ring(16,16,3,color='light')],
            [line(6,25,12,18,10,14,21,8,26,5,width=4),line(11,27,18,20,16,16,26,11,color='light')]],
'chrono': [[line(5,24,24,7,18,7),line(24,7,24,14),ring(11,16,6),line(11,12,11,16,14,18,color='light')],
           [line(8,6,24,6,19,14,13,18,8,26,24,26,19,18,13,14,8,6),line(13,23,19,23,color='light')],
           [line(23,8,15,5,7,10,5,18,10,25,19,27,26,22),line(23,8,23,16,16,12),line(16,11,16,18,21,18,color='light')],
           [ring(16,16,11),line(16,8,16,16,21,19,color='light'),line(8,10,8,22,width=3),line(24,10,24,22,width=3)]],
'chaos': [[poly(7,24,12,13,10,8,20,11,25,6,22,20,15,26),line(11,22,21,13,color='light')],
          [line(16,5,27,23,5,23,16,5),ring(16,17,4),line(16,23,16,28,color='light')],
          [ring(16,16,5),line(16,4,16,9),line(23,7,20,11),line(28,16,23,16),line(23,25,20,21),line(16,28,16,23),line(7,25,11,21),line(4,16,9,16),line(7,7,11,11)],
          [line(16,4,27,10,27,22,16,28,5,22,5,10,16,4),poly(16,9,23,21,9,21),ring(16,16,3,color='dark')]],
}

def rgb(value):
    return tuple(int(value[i:i+2], 16) for i in (0, 2, 4)) + (255,)

def export(identity, main, operations):
    SOURCE.mkdir(parents=True, exist_ok=True)
    palette = dict(main=main, light='f1e4c9', dark='26313c', frame='a77349')
    source = dict(size=32, palette=palette, operations=operations, status='CANDIDATE_NOT_ART_ACCEPTED')
    (SOURCE / (identity + '.json')).write_text(json.dumps(source, indent=2)+'\n', encoding='utf-8')
    pixels = [[(0, 0, 0, 0)] * 32 for _ in range(32)]
    def dot(x, y, color):
        if 0 <= x < 32 and 0 <= y < 32:
            pixels[y][x] = color
    for op in operations:
        color = rgb(palette[op['color']])
        if op['kind'] == 'ring':
            x, y = op['center']; radius = op['radius']
            for py in range(32):
                for px in range(32):
                    if abs(math.hypot(px-x, py-y)-radius) < .8:
                        dot(px, py, color)
        elif op['kind'] == 'line':
            for (x1,y1),(x2,y2) in zip(op['points'], op['points'][1:]):
                steps = max(abs(x2-x1), abs(y2-y1), 1)
                for i in range(steps+1):
                    x, y = round(x1+(x2-x1)*i/steps), round(y1+(y2-y1)*i/steps)
                    for dx in range(-(op['width']//2), (op['width']+1)//2):
                        for dy in range(-(op['width']//2), (op['width']+1)//2):
                            dot(x+dx, y+dy, color)
        else:
            points=op['points']
            for y in range(32):
                for x in range(32):
                    inside=False
                    for (ax,ay),(bx,by) in zip(points,points[1:]+points[:1]):
                        if (ay>y)!=(by>y) and x<(bx-ax)*(y-ay)/(by-ay)+ax:
                            inside=not inside
                    if inside: dot(x,y,color)
    def chunk(kind, data):
        return struct.pack('>I',len(data))+kind+data+struct.pack('>I',zlib.crc32(kind+data)&0xffffffff)
    data=b''.join(b'\0'+bytes(c for pixel in row for c in pixel) for row in pixels)
    png=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',32,32,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(data))+chunk(b'IEND',b'')
    output=ASSETS/'textures/gui/skills'/f'{identity}.png'
    output.parent.mkdir(parents=True,exist_ok=True);output.write_bytes(png)

for school, color in zip(catalog['schools'], COLORS):
    key=school['id'].split(':')[1]
    for index, skill in enumerate(school['skills']):
        frame=[line(2,7,2,2,7,2,color='frame',width=1),line(25,29,29,29,29,25,color='frame',width=1)]
        if index==3: frame += [line(25,2,29,2,29,7,color='light',width=1),line(2,25,2,29,7,29,color='light',width=1)]
        export(skill['id'].split(':')[1],color,frame+GLYPHS[key][index])
    export(school['passive_id'].split(':')[1],color,[ring(16,16,14,color='frame')]+GLYPHS[key][0])
STATUS_GLYPHS = dict(burn=('fire',0),wet=('water',1),chill=('ice',0),freeze=('ice',3),rooted=('plant',1),
    electrocuted=('lightning',0),acid_corrosion=('poison',0),bleeding=('blood',0),grounded=('gravity',3),
    temporal_slow=('chrono',1),entropy_mark=('chaos',1))
for status,(school,index) in STATUS_GLYPHS.items():
    color=COLORS[list(GLYPHS).index(school)]
    export('status_'+status,color,GLYPHS[school][index])
    target=ASSETS/'textures/mob_effect'/f'{status}.png';target.parent.mkdir(parents=True,exist_ok=True)
    target.write_bytes((ASSETS/'textures/gui/skills'/f'status_{status}.png').read_bytes())
for locale in ('vi_vn','en_us'):
    path=ASSETS/'lang'/f'{locale}.json'
    labels=json.loads(path.read_text(encoding='utf-8')) if path.exists() else {}
    labels.update({
        'key.arcanaworld.cast_skill_2':'Kỹ năng 2' if locale=='vi_vn' else 'Cast skill 2',
        'key.arcanaworld.cast_skill_3':'Kỹ năng 3' if locale=='vi_vn' else 'Cast skill 3',
        'key.arcanaworld.cast_skill_4':'Kỹ năng tối thượng' if locale=='vi_vn' else 'Cast ultimate',
        'key.arcanaworld.skill_interface':'Bảng kỹ năng' if locale=='vi_vn' else 'Skill interface',
        'key.arcanaworld.toggle_passive_stance':'Chuyển trạng thái nội tại' if locale=='vi_vn' else 'Toggle passive stance',
        'screen.arcanaworld.skills':'Kỹ năng và Thông thạo' if locale=='vi_vn' else 'Skills and Mastery',
        'screen.arcanaworld.mastery':'Thông thạo %s · EXP %s' if locale=='vi_vn' else 'Mastery %s · EXP %s',
        'screen.arcanaworld.skill_cost':'Mana %s · Còn hồi %ss' if locale=='vi_vn' else 'Mana %s · Remaining cooldown %ss',
        'screen.arcanaworld.skill_locked':'Chưa mở: cần ô Core và bậc hệ tương ứng' if locale=='vi_vn' else 'Locked: requires corresponding Core slot and school stage',
        'screen.arcanaworld.no_school':'Chưa thức tỉnh hệ ma pháp' if locale=='vi_vn' else 'No awakened school',
    })
    for status,vi_name in zip(STATUS_GLYPHS,STATUS_VI):
        labels['effect.arcanaworld.'+status]=vi_name if locale=='vi_vn' else status.replace('_',' ').title()
    for school,vi_name in zip(catalog['schools'],SCHOOL_VI):
        labels['school.'+school['id'].replace(':','.')]=vi_name if locale=='vi_vn' else school['id'].split(':')[1].title()
        labels['passive.'+school['passive_id'].replace(':','.')]='Nội tại '+vi_name if locale=='vi_vn' else school['passive_id'].split(':')[1].replace('_',' ').title()
        for skill in school['skills']:
            labels['skill.'+skill['id'].replace(':','.')]=skill['name_vi'] if locale=='vi_vn' else skill['id'].split(':')[1].replace('_',' ').title()
        damage_type=school['id'].split(':')[1]+'_magic'
        labels['death.attack.arcanaworld.'+damage_type]='%1$s bị hạ gục bởi ma pháp' if locale=='vi_vn' else '%1$s was overcome by arcane power'
        labels['death.attack.arcanaworld.'+damage_type+'.player']='%1$s bị ma pháp của %2$s hạ gục' if locale=='vi_vn' else "%1$s was overcome by %2$s's arcane power"
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(labels,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
(SOURCE/'provenance.json').write_text(json.dumps(dict(authoring='Original hand-authored pixel-vector compositions in product/tools/author_magic_icons.py',
    inputs='Current on-disk File03 identities and descriptions; no copied images/Vanilla/legacy textures',
    outputs='68 active icons +17 passive compositions +11 status compositions, editable32px JSON sources and PNG exports',
    status='CANDIDATE_NOT_ART_ACCEPTED', limitations='Icons only; not in-game appearance, model/animation/VFX/audio or Owner art acceptance'),indent=2)+'\n',encoding='utf-8')
print('Authored 68 individual skill glyphs and17 passive compositions; editable sources + PNG, art review pending.')
