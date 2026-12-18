"""Original editable asset authoring; no legacy/Vanilla images or geometry are inputs."""
from pathlib import Path
import json, struct, zlib, base64
root=Path(__file__).resolve().parents[1]
assets=root/"src/main/resources/assets/arcanaworld"
def save(path, value):
    path.parent.mkdir(parents=True,exist_ok=True)
    if path.parent.name == 'lang' and path.exists():
        value = {**json.loads(path.read_text(encoding='utf-8')), **value}
    path.write_text(json.dumps(value,indent=2)+"\n",encoding="utf-8")
def chunk(kind,data):
    return struct.pack(">I",len(data))+kind+data+struct.pack(">I",zlib.crc32(kind+data)&0xffffffff)
# Authored steel/copper/teal 16x16 material atlas, deliberately non-emissive.
palette=[(44,51,61),(113,131,140),(174,105,59),(42,142,150)]
rows=bytearray()
for y in range(16):
    rows.append(0)
    for x in range(16):
        c=palette[(x//8)+2*(y//8)]
        shade=((x*7+y*11)%5-2)*3
        rows.extend(tuple(max(0,min(255,v+shade)) for v in c)+(255,))
png=b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">IIBBBBB",16,16,8,6,0,0,0))+chunk(b"IDAT",zlib.compress(bytes(rows)))+chunk(b"IEND",b"")
texture=assets/"textures/item/arcana_spear.png"
texture.parent.mkdir(parents=True,exist_ok=True);texture.write_bytes(png)
# Original cuboid geometry; editable Blockbench Java block/item project.
boxes=[
 ("haft",[7.5,0,7.5],[8.5,11,8.5],[0,0,8,8]),
 ("grip",[7.25,2,7.25],[8.75,6,8.75],[0,0,8,8]),
 ("guard",[5.5,10,7],[10.5,11,9],[0,8,8,16]),
 ("conductor",[7,11,7],[9,13,9],[8,8,16,16]),
 ("blade",[7.25,13,7.5],[8.75,19,8.5],[8,0,16,8]),
]
elements=[];bb=[]
for i,(name,lo,hi,uv) in enumerate(boxes):
    faces={side:{"uv":uv,"texture":"#0"} for side in ("north","south","east","west","up","down")}
    elements.append({"from":lo,"to":hi,"faces":faces})
    bb.append({"name":name,"type":"cube","uuid":f"00000000-0000-4000-8000-{i+1:012d}","from":lo,"to":hi,"origin":[8,8,8],"faces":{k:{**v,"texture":0} for k,v in faces.items()}})
save(assets/"models/item/arcana_spear.json",{
 "textures":{"0":"arcanaworld:item/arcana_spear","particle":"arcanaworld:item/arcana_spear"},
 "elements":elements,
 "display":{"thirdperson_righthand":{"rotation":[0,0,0],"translation":[0,2,0],"scale":[.6,.6,.6]},"firstperson_righthand":{"rotation":[0,-20,0],"translation":[1,1,0],"scale":[.65,.65,.65]},"gui":{"rotation":[0,0,-35],"translation":[0,-1,0],"scale":[.7,.7,.7]}}})
save(root/"art_source/models/arcana_spear.bbmodel",{
 "meta":{"format_version":"4.10","model_format":"java_block","box_uv":False},
 "name":"arcana_spear","resolution":{"width":16,"height":16},"elements":bb,
 "outliner":[v["uuid"] for v in bb],
 "textures":[{"name":"arcana_spear.png","id":"0","uuid":"00000000-0000-4000-9000-000000000001","source":"data:image/png;base64,"+base64.b64encode(png).decode(),"width":16,"height":16,"uv_width":16,"uv_height":16}]})
save(assets/"lang/en_us.json",{
 "item.arcanaworld.arcana_spear":"Tactical Arcane Spear",
 "item.arcanaworld.arcana_spear.anti_charge":"+25% damage against a charge or pounce aimed at you",
 "item.arcanaworld.arcana_spear.close_range":"-20% damage at less than 1.8 m",
 "key.arcanaworld.cast_skill_1":"Cast skill 1",
 "category.arcanaworld.skills":"Arcana World skills",
 "cast.arcanaworld.cast_failed_insufficient_mana":"Not enough Mana",
 "cast.arcanaworld.interrupted":"Cast interrupted",
 "cast.arcanaworld.storage_error":"Progress could not be saved",
 "death.attack.arcanaworld.fire_magic":"%1$s was consumed by arcane flame",
 "death.attack.arcanaworld.fire_magic.player":"%1$s was consumed by %2$s's arcane flame"})
save(assets/"lang/vi_vn.json",{
 "item.arcanaworld.arcana_spear":"Thương Dẫn Ma Chiến Thuật",
 "item.arcanaworld.arcana_spear.anti_charge":"+25% sát thương khi mục tiêu đang lao tấn công hoặc vồ về phía bạn",
 "item.arcanaworld.arcana_spear.close_range":"-20% sát thương ở cự ly dưới 1,8 m",
 "key.arcanaworld.cast_skill_1":"Thi triển kỹ năng 1",
 "category.arcanaworld.skills":"Kỹ năng Arcana World",
 "cast.arcanaworld.cast_failed_insufficient_mana":"Không đủ Mana",
 "cast.arcanaworld.interrupted":"Thi triển bị gián đoạn",
 "cast.arcanaworld.storage_error":"Không thể lưu tiến trình",
 "death.attack.arcanaworld.fire_magic":"%1$s bị thiêu rụi bởi hỏa thuật",
 "death.attack.arcanaworld.fire_magic.player":"%1$s bị thiêu rụi bởi hỏa thuật của %2$s"})
save(root/"art_source/provenance.json",{
 "status":"CANDIDATE_NOT_ART_ACCEPTED","generator":"product/tools/author_assets.py",
 "inputs":"Original authored palette and cuboid geometry; no legacy or Vanilla asset copied",
 "concept":"product/art_source/concepts/magitech_direction.png",
 "concept_method":"Built-in imagegen; original modern magitech pixel-art HUD/spear/biological spider/official concept",
 "limitations":"Spear model/material candidate only; no spider/NPC production rig or animation yet; Minecraft visual acceptance not run"})
print("Original spear model/material and editable bbmodel authored.")
