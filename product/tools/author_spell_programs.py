"""Numeric executable programs from File03 §5, with scoped Owner-delegated missing details."""
import json
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
catalog=json.loads((ROOT/'src/main/resources/data/arcanaworld/magic/catalog.json').read_text(encoding='utf-8'))
def p(range,shape,damage,targets,**values):
    return dict(range=range,shape=shape,damage=damage,max_targets=targets,**values)
# Unspecified vertical extents use an explicit3m ground band; circular columns6m high.
# These and unspecified phase schedules are delegated STARTING_VALUE, never Spark defaults.
KITS={
'fire':[
 p(4,'BOX',8,3,width=1.5,height=1.5,length=4),
 p(8,'SPHERE',0,8,radius=5,dps=4,duration=60,pull=.08),
 p(22,'SERPENT',16,8,radius=4,width=1,secondary=5,burn_dps=2,burn_ticks=60),
 p(30,'SKYFALL',38,16,radius=10,dps=3.5,duration=100,push=3,terrain=1)],
'water':[
 p(20,'RAY_SEQUENCE',2.6,2,width=.3,shots=3,spacing=2,wet_ticks=80),
 p(12,'SINGLE',7,1,radius=1.5,suspend_ticks=50,boss_slow=.4),
 p(16,'WAVE',15,10,width=6,height=3.5,length=16,push=4,cleanse_burn=1),
 p(24,'CYLINDER',34,16,radius=12,height=6,dps=2.5,duration=80,pull=.08,wet_ticks=80)],
'earth':[
 p(14,'ERUPTION_PROJECTILE',8.5,2,width=.8,stagger_ticks=6),
 p(3,'WALL',0,1,width=5,height=3,length=1,duration=100,wall_material=0),
 p(15,'ERUPTION_LINE',17.5,8,width=2,height=3,length=15,lift=2),
 p(14,'SELF_SPHERE',38,16,radius=14,stun_ticks=40)],
'wind':[
 p(18,'PROJECTILE',6.5,3,width=1.8,push=.8),
 p(10,'DASH',5,16,width=1.5,height=1.8,length=10,slow=.25,slow_ticks=40),
 p(16,'RECURSIVE_VORTEX',11,10,radius=3,child_radius=2,children=4,dps=2.5,duration=80),
 p(12,'HEXAGON',2,16,radius=12,shots=20,spacing=4,duration=80,pull=.08)],
'plant':[
 p(16,'ORGANIC_PROJECTILE',7,1,width=.4,heal_on_hit=1),
 p(12,'ROOT_PATCH',6.5,4,radius=3.5,root_ticks=44),
 p(14,'RECTANGLE_ZONE',0,10,width=8,height=3,length=8,dps=4.5,duration=80,slow=.25),
 p(14,'SELF_GROVE',28,16,radius=14,duration=100,ally_heal_fraction=.2,lift=1.5)],
'lightning':[
 p(18,'CHAIN',8,3,bounce_range=5,bounce_multiplier=.75),
 p(11,'BLINK',7.5,4,radius=2.5),
 p(14,'GRID',0,8,width=6,height=3,length=6,dps=5,duration=80,slow=.35),
 p(28,'SKYFALL',44,16,radius=10,stun_ticks=36)],
'ice':[
 p(18,'PROJECTILE_SEQUENCE',2.8,1,width=.4,shots=3,spacing=2,slow=.15,slow_ticks=40),
 p(4,'WALL',6,16,width=5,height=3,length=1,duration=100,wall_material=1),
 p(16,'CONVERGENCE',19,8,radius=5,visual_shards=12,freeze_ticks=24),
 p(12,'SELF_SHATTER',18,16,radius=12,secondary=24,secondary_delay=40,freeze_ticks=40)],
'metal':[
 p(20,'PROJECTILE',8.5,2,width=.5,armor_pen=.15),
 p(10,'CONE',7,5,angle=60,height=3,pull=.08,root_ticks=36,magnetic_ticks=36),
 p(16,'BLADE_STORM',10,10,radius=4.5,secondary=11,duration=60),
 p(10,'SELF_CONE',40,16,width=8,height=3,length=10,angle=43.6028189727,shield_fraction=.15,shield_ticks=80,push=3.5,stun_ticks=24)],
'poison':[
 p(16,'EXPLODING_PROJECTILE',7.5,3,width=.4,radius=1.5,armor_reduction=.1,armor_ticks=60),
 p(12,'CLOUD',0,8,radius=4.5,dps=3,duration=80,slow=.2,vision_reduction=.2),
 p(15,'EPIDEMIC',12,6,radius=5,secondary=9,health_loss_fraction=.15,duration=80),
 p(24,'RAIN',20,16,radius=10,height=6,dps=4.5,duration=100,armor_reduction=.15,armor_ticks=20)],
'light':[
 p(24,'RAY',8,4,width=.5,length=24,undead_multiplier=1.25,glowing_ticks=60),
 p(6,'SELF_HEAL',0,6,radius=6,ally_heal=6,cleanse_one=1),
 p(16,'CONSTELLATION_BURST',18.5,10,radius=5,blind_ticks=40),
 p(25,'PILLAR',38,16,radius=4,height=12,ally_heal=6,resistance=.3,resistance_ticks=60)],
'shadow':[
 p(15,'EMERGENCE',8.5,2,width=1.2,height=3),
 p(12,'ROOT_PATCH',7.5,6,radius=4,root_ticks=40),
 p(14,'CLONE_SEQUENCE',7,6,radius=4.5,shots=3,spacing=2,accuracy_reduction=.15,accuracy_ticks=60),
 p(14,'ECLIPSE',44/6,16,radius=14,shots=6,spacing=10,duration=60,vision_reduction=.5,vision_ticks=70)],
'sound':[
 p(12,'CONE',7.8,4,angle=45,height=3,interrupt=1,stagger_ticks=6),
 p(3.5,'DOME',6,16,radius=3.5,duration=60,projectile_resistance=.5),
 p(16,'RESONANCE_BURST',19.5,8,radius=5,armor_reduction=.12,armor_ticks=80),
 p(14,'SELF_SPHERE',42,16,radius=14,stun_ticks=36)],
'blood':[
 p(18,'PROJECTILE',8.5,2,width=.6,length=2.5,bleed_dps=1,bleed_ticks=40),
 p(12,'TETHER',0,1,dps=3,duration=70,break_range=16,transfer_fraction=.2,transfer_cap=12),
 p(14,'ERUPTION_SPHERE',19,8,radius=5,slow=.4,slow_ticks=50),
 p(24,'DRAGON_RUSH',42,16,width=4.5,height=4.5,length=24,heal_on_hit=6)],
'gravity':[
 p(8,'CONE',8.2,5,angle=60,height=3,push=5),
 p(14,'GRAVITY_FIELD',7,8,radius=5,duration=50,suspend_ticks=50),
 p(18,'SINGULARITY',20,12,radius=6,duration=30,pull=.08,projectile_attraction=1),
 p(24,'HORIZON',14,16,radius=12,height=6,secondary=30,secondary_delay=50,duration=50,grounded_ticks=50)],
'spatial':[
 p(16,'RIFT_LINE',9.2,3,width=2.5,height=.8,length=16,armor_pen=.2),
 p(20,'SWAP',10,16,radius=2.5),
 p(20,'PORTAL_BARRAGE',2.8,8,radius=5,shots=8,spacing=2,slow=.25,slow_ticks=40),
 p(22,'REALITY_CLEAVE',46,16,width=8,height=3,length=22,pull=.08,armor_pen=.3)],
'chrono':[
 p(26,'DELAYED_RAY',9,2,width=.4,length=26),
 p(14,'TIME_FIELD',6,10,radius=6,duration=60,slow=.5,temporal=1),
 p(16,'PARADOX',12,6,radius=5,duration=80,stored_fraction=.25,total_cap=24),
 p(15,'STASIS',0,16,radius=15,duration=60,secondary=42,boss_slow=.5,boss_slow_ticks=40)],
'chaos':[
 p(20,'MORPHING_PROJECTILE',9.5,3,width=.8),
 p(14,'TRAP',11,6,radius=4,duration=60,slow=.3,slow_ticks=60,entropy_ticks=60),
 p(18,'CLUSTER_NOVA',14,12,radius=4,secondary=8,children=8,child_radius=3),
 p(26,'GENESIS',48,16,radius=14,duration=100,pull=.08,terrain=2)]
}
out=ROOT/'src/main/resources/data/arcanaworld/spell_programs';out.mkdir(parents=True,exist_ok=True)
for school in catalog['schools']:
    kit=KITS[school['id'].split(':')[1]]
    for spec,program in zip(school['skills'],kit):
        program=dict(skill_id=spec['id'],parameter_status='STARTING_VALUE',**program)
        (out/(spec['id'].split(':')[1]+'.json')).write_text(json.dumps(program,indent=2)+'\n',encoding='utf-8')
print('Authored68 numeric per-ID programs; execution/presentation acceptance remains separate.')
