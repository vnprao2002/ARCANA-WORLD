"""Check real resource and editable-model contracts; does not certify appearance or motion."""
from pathlib import Path
import base64, hashlib, json, struct

ROOT=Path(__file__).resolve().parents[2]
ASSET=ROOT/'src/main/resources/assets/arcanaworld'
errors=[]
def check(value,message):
    if not value:errors.append(message)
weapon=json.loads((ASSET/'models/item/arcana_spear.json').read_text(encoding='utf-8'))
for element in weapon['elements']:
    for face in element['faces'].values():check(all(0<=v<=16 for v in face['uv']),'Normalized item UV out of bounds: '+element['name'])
check(set(weapon['display'])>=set(['gui','ground','fixed','firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand']),'Missing spear display transform')
for name in ('caustic_spider','registration_official'):
    geometry=json.loads((ASSET/f'geometry/{name}.json').read_text(encoding='utf-8'))
    names=[bone['name'] for bone in geometry['bones']];check(len(set(names))==len(names),'Duplicate bone '+name)
    parents={bone['name']:bone.get('parent') for bone in geometry['bones']}
    for bone in geometry['bones']:
        seen=set();cursor=bone['name']
        while cursor:
            if cursor in seen:errors.append('Bone cycle '+name);break
            if cursor not in parents:errors.append('Missing parent '+cursor);break
            seen.add(cursor);cursor=parents[cursor]
        for box in bone['boxes']:
            _,_,_,w,h,d=box['box'];u,v=box['uv']
            check(min(w,h,d)>0 and u>=0 and v>=0 and u+2*(w+d)<=128 and v+h+d<=128,'Invalid geometry/UV '+name+'/'+bone['name'])
    required={'idle','walk','attack','hurt','death','leap','acid_spit'} if name=='caustic_spider' else {'idle','walk','interact'}
    check(required<=set(geometry['clips']),'Missing animation '+name)
    if name=='caustic_spider':
        check(sum(n.endswith('_upper') and '_leg_' in n for n in names)==8,'Spider needs eight upper leg bones')
        check(sum(n.endswith('_lower') and '_leg_' in n for n in names)==8,'Spider needs eight distal leg bones')
for name,texture in [('caustic_spider','textures/entity/authored/caustic_spider.png'),('registration_official','textures/entity/authored/registration_official.png'),('arcana_spear','textures/item/equipment/arcana_spear.png')]:
    model=json.loads((ROOT/f'art_source/models/{name}.bbmodel').read_text(encoding='utf-8'))
    embedded=base64.b64decode(model['textures'][0]['source'].split(',',1)[1])
    check(hashlib.sha256(embedded).digest()==hashlib.sha256((ASSET/texture).read_bytes()).digest(),'Editable and runtime texture differ: '+name)
    ids=[element['uuid'] for element in model['elements']];check(len(ids)==len(set(ids)),'Duplicate editable element '+name)
particle_frames=0
for name,dimensions in [('spark_slash',(32,16)),('spark_slash_hit',(16,16))]:
    definition=json.loads((ASSET/f'particles/{name}.json').read_text(encoding='utf-8'))
    check(len(definition['textures'])==4,'Expected four authored animation frames: '+name)
    for identifier in definition['textures']:
        check(identifier.startswith('arcanaworld:') and '..' not in identifier,'Invalid particle resource reference')
        sprite=ASSET/'textures/particle'/(identifier.split(':',1)[-1]+'.png')
        check(sprite.is_file(),'Missing particle frame: '+identifier)
        if not sprite.is_file():continue
        data=sprite.read_bytes()
        check(data[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',data[16:24])==dimensions and data[25]==6,'Particle frame must match RGBA size contract: '+identifier)
        particle_frames+=1
report={'scope':'STATIC_ASSET_CONTRACTS_ONLY_NOT_ART_ACCEPTANCE','errors':errors,'particleFramesChecked':particle_frames,'artAcceptance':'PENDING'}
(ROOT/'docs/remake/gui-evidence/authored-asset-validation.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
print(json.dumps(report,indent=2));raise SystemExit(bool(errors))
