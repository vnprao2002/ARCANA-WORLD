package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import com.arcanaworld.network.SpellVisualPayload;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.HitResult;

/** Distinct executable compositions for the complete File03 catalog. Numeric behavior is per ID. */
public final class SpellShapes {
    private SpellShapes(){}
    public static void execute(SpellCast c){
        var p=c.program;String shape=p.shape();int duration=(int)c.parameter("duration",Math.max(12,c.parameter("shots",1)*c.parameter("spacing",2)));
        if(shape.startsWith("SELF")||Set.of("BOX","DASH","BLINK","DOME","DRAGON_RUSH","REALITY_CLEAVE","RIFT_LINE","CONE").contains(shape))c.point=c.owner.getBoundingBox().getCenter();
        if(p.id().equals("arcanaworld:fire_meteor_cataclysm")){
            SpellTasks.skyfall(c,c.point,p.value("fall_height"),hit->{
                c.point=hit;
                SpellVisuals.main(c,SpellVisualPayload.IMPACT,hit,p.ticks("duration"));
                area(c);
            });
            return;
        }
        if(shape.equals("WALL")){
            if(TemporaryConstructs.wall(c))SpellVisuals.main(c,SpellVisualPayload.RELEASE,c.point,Math.min(16,duration));
            return;
        }
        if(shape.equals("DRAGON_RUSH"))duration=(int)Math.ceil(p.value("length")/MagicBalance.CURRENT.projectileSpeedBlocksPerTick())+2;
        // Spark's sweep starts at the release origin, not the target or the player's feet.
        // Projectile shapes emit their own release snapshot at the confirmed projectile origin.
        if(!Set.of("SERPENT","EXPLODING_PROJECTILE","RECURSIVE_VORTEX","PROJECTILE","ORGANIC_PROJECTILE","ERUPTION_PROJECTILE","MORPHING_PROJECTILE").contains(shape))
            SpellVisuals.main(c,SpellVisualPayload.RELEASE,shape.equals("BOX")?c.origin:c.point,duration);
        switch(shape){
            case "BOX"->SpellCombat.hitMany(c,box(c,c.origin,c.direction,p.value("width"),p.value("height"),p.value("length")),p.value("damage"),0,false);
            case "PROJECTILE","ORGANIC_PROJECTILE","ERUPTION_PROJECTILE","MORPHING_PROJECTILE"->{
                var start=c.origin;if(shape.equals("ORGANIC_PROJECTILE")||shape.equals("ERUPTION_PROJECTILE"))start=ground(c,c.owner.getPos()).add(0,.4,0);
                shoot(c,0,start,c.direction,p.value("damage"),p.targets());
            }
            case "RAY","DELAYED_RAY"->ray(c,0,p.value("damage"));
            case "RIFT_LINE"->{
                var cut=volume(c.origin,c.direction,p.value("width"),p.value("height"),p.value("length"));
                SpellCombat.hitMany(c,SkillTargets.oriented(c.world,cut,p.targets(),
                    target->SpellCombat.valid(c,target)&&c.owner.canSee(target)),p.value("damage"),0,false);
            }
            case "RAY_SEQUENCE","PROJECTILE_SEQUENCE","CLONE_SEQUENCE","PORTAL_BARRAGE"->SpellTasks.sequence(c,p.ticks("shots"),p.ticks("spacing"),index->{
                if(shape.equals("RAY_SEQUENCE"))ray(c,index,p.value("damage"));
                else if(shape.equals("PROJECTILE_SEQUENCE"))shoot(c,index,c.origin,c.direction,p.value("damage"),p.targets());
                else if(shape.equals("CLONE_SEQUENCE")){
                    double angle=index*2*Math.PI/3;var source=c.point.add(Math.cos(angle)*p.value("radius"),0,Math.sin(angle)*p.value("radius"));
                    SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,source,c.point.subtract(source).normalize(),new Vec3d(1,2,1),8);
                    SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),index,false);
                }else{
                    double angle=index*2*Math.PI/p.ticks("shots");var source=c.point.add(Math.cos(angle)*p.value("radius"),1.5,Math.sin(angle)*p.value("radius"));
                    shoot(c,index,source,c.point.subtract(source).normalize(),p.value("damage"),p.targets());
                }
            });
            case "SERPENT","EXPLODING_PROJECTILE","RECURSIVE_VORTEX"->SpellTasks.projectile(c,0,c.origin,c.direction,c.parameter("width",1),p.value("range"),1,target->false,point->{
                c.point=point;SpellCombat.hitMany(c,sphere(c,point,p.value("radius")),p.value("damage"),0,true);
                if(shape.equals("SERPENT")){
                    SpellVisuals.main(c,SpellVisualPayload.IMPACT,point,12);
                    SpellTasks.later(c,2,()->{
                    var ring=sphere(c,point,p.value("radius")).stream().filter(e->e.squaredDistanceTo(point)>=Math.pow(Math.max(0,p.value("radius")-1),2)).toList();
                    SpellCombat.hitMany(c,ring,p.value("secondary"),1,false);
                    });
                }
                if(shape.equals("RECURSIVE_VORTEX"))SpellTasks.zone(c,p.ticks("duration"),age->{
                    var union=new LinkedHashSet<LivingEntity>();for(int i=0;i<p.ticks("children");i++){
                        double angle=age*2*Math.PI/p.ticks("duration")+i*2*Math.PI/p.ticks("children");
                        union.addAll(sphere(c,point.add(Math.cos(angle)*p.value("radius"),0,Math.sin(angle)*p.value("radius")),p.value("child_radius")));
                    }
                    if(age>0&&age%20==0)SpellCombat.hitMany(c,union.stream().limit(p.targets()).toList(),p.value("dps"),age/20,false);
                });
            });
            case "SINGLE"->{var targets=sphere(c,c.point,p.value("radius"));if(!targets.isEmpty())SpellCombat.hit(c,targets.getFirst(),p.value("damage"),0,false);}
            case "CHAIN"->chain(c);
            case "DASH","BLINK"->mobility(c,shape.equals("BLINK"));
            case "SWAP"->swap(c);
            case "WAVE","ERUPTION_LINE","DRAGON_RUSH","REALITY_CLEAVE"->movingLine(c,shape);
            case "CONE","SELF_CONE"->{
                var center=c.owner.getBoundingBox().getCenter();
                var hit=SpellCombat.hitMany(c,SkillTargets.cone(c.world,center,c.direction,p.value("range"),p.value("angle"),
                    p.value("height"),p.targets(),target->SpellCombat.valid(c,target)),p.value("damage"),0,false);
                if(p.has("pull"))for(var target:hit)SpellCombat.pull(c,target,center);
            }
            case "ROOT_PATCH","ERUPTION_SPHERE","EMERGENCE"->{
                c.point=ground(c,c.point);var targets=shape.equals("EMERGENCE")?rayTargets(c,c.origin,c.direction,p.value("range"),p.value("width")):sphere(c,c.point,p.value("radius"));
                SpellCombat.hitMany(c,targets,p.value("damage"),0,false);
            }
            case "SELF_SPHERE","CONVERGENCE","CONSTELLATION_BURST","RESONANCE_BURST"->
                SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
            case "PILLAR"->{
                var base=ground(c,c.point);
                SpellCombat.hitMany(c,SkillTargets.cylinder(c.world,base,p.value("radius"),p.value("height"),p.targets(),
                    target->SpellCombat.valid(c,target)),p.value("damage"),0,false);
                SpellCombat.supportAllies(c,SkillTargets.cylinder(c.world,base,p.value("radius"),p.value("height"),p.targets(),
                    target->SpellCombat.allied(c,target)));
            }
            case "SELF_HEAL"->SpellCombat.allies(c,c.point,p.value("radius"));
            case "SELF_GROVE"->{SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);SpellCombat.allies(c,c.point,p.value("radius"));
                SpellTasks.zone(c,p.ticks("duration"),age->{});}
            case "SELF_SHATTER"->{
                SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
                SpellTasks.zone(c,p.ticks("secondary_delay"),age->{
                    if(age==p.ticks("secondary_delay")){
                        var targets=sphere(c,c.point,p.value("radius"));
                        for(var target:targets)EntityCombatStatuses.removeFromCast(target,StatusKey.FREEZE,c.id);
                        SpellCombat.shatter(c,targets,p.value("secondary"),1);
                    }
                });
            }
            case "SPHERE","CYLINDER","RECTANGLE_ZONE","GRID","CLOUD","RAIN","SKYFALL","BLADE_STORM","HEXAGON","ECLIPSE","HORIZON","GENESIS","TIME_FIELD","GRAVITY_FIELD","SINGULARITY","STASIS","TRAP","DOME"->area(c);
            case "EPIDEMIC"->{var list=rayTargets(c,c.origin,c.direction,p.value("range"),.5);if(!list.isEmpty()){
                var target=list.getFirst();if(SpellCombat.hit(c,target,p.value("damage"),0,false))SpellLinks.epidemic(c,target);}}
            case "TETHER"->{var list=rayTargets(c,c.origin,c.direction,p.value("range"),.5);if(!list.isEmpty())SpellLinks.tether(c,list.getFirst());}
            case "PARADOX"->{var list=rayTargets(c,c.origin,c.direction,p.value("range"),.5);if(!list.isEmpty())SpellLinks.paradox(c,list.getFirst());}
            case "CLUSTER_NOVA"->{
                SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
                SpellTasks.later(c,2,()->{var union=new LinkedHashSet<LivingEntity>();for(int i=0;i<p.ticks("children");i++){
                    double angle=i*2*Math.PI/p.ticks("children");var center=c.point.add(Math.cos(angle)*p.value("radius"),0,Math.sin(angle)*p.value("radius"));union.addAll(sphere(c,center,p.value("child_radius")));
                }SpellCombat.hitMany(c,union.stream().limit(p.targets()).toList(),p.value("secondary"),1,false);});
            }
            default->throw new IllegalArgumentException("Unimplemented distinct spell shape: "+p.id()+" / "+shape);
        }
        if(p.has("shield_fraction"))CombatConditions.apply(c.owner,c.id,CombatConditions.Kind.SHIELD,c.owner.getMaxHealth()*p.value("shield_fraction"),p.ticks("shield_ticks"));
    }
    private static void shoot(SpellCast c,int phase,Vec3d start,Vec3d aim,double damage,int contacts){
        SpellTasks.projectile(c,phase,start,aim,c.parameter("width",.4),c.program.value("range"),contacts,target->SpellCombat.hit(c,target,damage,phase,true),point->{});
    }
    private static void ray(SpellCast c,int phase,double damage){SpellCombat.hitMany(c,rayTargets(c,c.origin,c.direction,c.program.value("range"),c.program.value("width")),damage,phase,true);}
    private static List<LivingEntity> rayTargets(SpellCast c,Vec3d origin,Vec3d direction,double range,double width){
        var end=origin.add(direction.normalize().multiply(range));double loaded=0;
        for(double d=0;d<=range;d+=.5){if(!c.world.isChunkLoaded(BlockPos.ofFloored(origin.add(direction.multiply(d)))))break;loaded=d;}
        end=origin.add(direction.multiply(loaded));var block=c.world.raycast(new RaycastContext(origin,end,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,c.owner));
        if(block.getType()!=HitResult.Type.MISS)end=block.getPos();final Vec3d finish=end;
        return c.world.getEntitiesByClass(LivingEntity.class,new Box(origin,end).expand(width/2),e->SpellCombat.valid(c,e)
            &&(e.getBoundingBox().expand(width/2).contains(origin)||e.getBoundingBox().expand(width/2).raycast(origin,finish).isPresent()))
            .stream().sorted(Comparator.comparingDouble(e->e.squaredDistanceTo(origin))).limit(c.program.targets()).toList();
    }
    private static void chain(SpellCast c){
        var first=rayTargets(c,c.origin,c.direction,c.program.value("range"),.3);if(first.isEmpty())return;
        var seen=new HashSet<UUID>();LivingEntity current=first.getFirst();double amount=c.program.value("damage");
        for(int bounce=0;bounce<c.program.targets()&&current!=null;bounce++){
            seen.add(current.getUuid());SpellCombat.hit(c,current,amount,bounce,false);amount*=c.program.value("bounce_multiplier");
            var next=SkillTargets.sphere(c.world,current.getBoundingBox().getCenter(),c.program.value("bounce_range"),1,e->SpellCombat.valid(c,e)&&!seen.contains(e.getUuid()));current=next.isEmpty()?null:next.getFirst();
        }
    }
    private static void mobility(SpellCast c,boolean blink){
        double distance=c.program.value("range");var direction=flat(c);var origin=c.owner.getPos();
        var destination=origin;
        for(double d=.25;d<=distance;d+=.25){var candidate=origin.add(direction.multiply(d));if(!safe(c,c.owner,candidate))break;destination=candidate;}
        if(blink)c.owner.requestTeleport(destination.x,destination.y,destination.z);else SpellTasks.force(c,c.owner,destination.subtract(origin));
        c.point=origin;var targets=box(c,origin.add(0,c.owner.getHeight()/2,0),direction,c.parameter("width",2*c.parameter("radius",1)),c.parameter("height",1.8),origin.distanceTo(destination));
        SpellCombat.hitMany(c,targets,c.program.value("damage"),0,false);
        if(blink){
            c.owner.removeStatusEffect(ControlEffects.entry(StatusKey.ROOTED));
            EntityCombatStatuses.ledger(c.owner).remove(StatusKey.ROOTED);
        }
    }
    private static void swap(SpellCast c){
        var targets=rayTargets(c,c.origin,c.direction,c.program.value("range"),.25);if(targets.isEmpty())return;var target=targets.getFirst();
        if(target instanceof BossControlTarget||!c.owner.canSee(target))return;var a=c.owner.getPos();var b=target.getPos();
        if(!safe(c,c.owner,b)||!safe(c,target,a))return;
        c.owner.requestTeleport(b.x,b.y,b.z);target.requestTeleport(a.x,a.y,a.z);c.point=a;
        c.owner.removeStatusEffect(ControlEffects.entry(StatusKey.ROOTED));EntityCombatStatuses.ledger(c.owner).remove(StatusKey.ROOTED);
        SpellCombat.hitMany(c,sphere(c,a,c.program.value("radius")),c.program.value("damage"),0,false);
    }
    private static boolean safe(SpellCast c,LivingEntity entity,Vec3d position){
        if(!c.world.isChunkLoaded(BlockPos.ofFloored(position))||!c.world.getWorldBorder().contains(BlockPos.ofFloored(position)))return false;
        return c.world.isSpaceEmpty(entity,entity.getBoundingBox().offset(position.subtract(entity.getPos())));
    }
    private static void movingLine(SpellCast c,String kind){
        var p=c.program;double length=p.value("length");var start=c.origin;
        if(kind.equals("REALITY_CLEAVE")||kind.equals("ERUPTION_LINE")){
            var hit=SpellCombat.hitMany(c,box(c,start,c.direction,p.value("width"),p.value("height"),length),p.value("damage"),0,false);
            if(kind.equals("REALITY_CLEAVE")&&p.has("pull")){
                var forward=flat(c);
                for(var target:hit){
                    var current=target.getBoundingBox().getCenter();
                    double along=Math.clamp(current.subtract(start).dotProduct(forward),0,length);
                    SpellCombat.pull(c,target,new Vec3d(start.x,current.y,start.z).add(forward.multiply(along)));
                }
            }
            return;
        }
        boolean cleansesBurn=kind.equals("WAVE")&&p.has("cleanse_burn");
        Set<UUID> cleansed=new HashSet<>();
        SpellTasks.add(c,SpellTasks.Kind.PROJECTILE,age->{
            double advanced=age*MagicBalance.CURRENT.projectileSpeedBlocksPerTick();
            if(advanced>length)return false;
            var rear=start.add(c.direction.multiply(advanced));c.point=rear;
            var slice=volume(rear,c.direction,p.value("width"),p.value("height"),Math.min(1,length-advanced+.001));
            var hit=SpellCombat.hitMany(c,SkillTargets.oriented(c.world,slice,p.targets(),target->SpellCombat.valid(c,target)),p.value("damage"),0,true);
            if(kind.equals("DRAGON_RUSH")){
                var forward=flat(c);var side=new Vec3d(-forward.z,0,forward.x);
                for(var target:hit){
                    double lateral=target.getBoundingBox().getCenter().subtract(start).dotProduct(side);
                    double offset=SweepMotion.lateralEjection(lateral,p.value("width"),target.getWidth());
                    if(offset!=0)SpellTasks.force(c,target,side.multiply(offset));
                }
            }
            if(cleansesBurn){
                for(var ally:SkillTargets.oriented(c.world,slice,p.targets(),
                        target->target!=c.owner&&SpellCombat.allied(c,target)&&!cleansed.contains(target.getUuid()))){
                    SpellCombat.cleanseTidalWave(ally);
                    cleansed.add(ally.getUuid());
                }
            }
            if(kind.equals("DRAGON_RUSH")&&age%2==0)
                SpellVisuals.main(c,SpellVisualPayload.UPDATE,rear,Math.max(2,(int)Math.ceil(length-advanced)+2));
            return advanced<length;
        },natural->SpellVisuals.main(c,SpellVisualPayload.END,c.point,0));
    }
    private static void area(SpellCast c){
        var p=c.program;String kind=p.shape();boolean fireBurn=c.spec.school()==MagicSchool.FIRE&&p.has("dps");
        if(p.value("damage")>0&&!Set.of("HEXAGON","ECLIPSE","DOME","TRAP").contains(kind))SpellCombat.hitMany(c,targets(c),p.value("damage"),0,false);
        if(p.has("terrain"))TemporaryConstructs.terrain(c);
        if(kind.equals("TIME_FIELD"))SpellFields.add(c,c.point,p.value("radius"),p.ticks("duration"),true);
        if(kind.equals("GRAVITY_FIELD")||kind.equals("SINGULARITY"))SpellFields.add(c,c.point,p.value("radius"),p.ticks("duration"),false);
        if(p.id().equals("arcanaworld:plant_bramble_patch"))SpellFields.addBramble(c,rectangularArea(c),p.ticks("duration"));
        int duration=(int)p.optional("duration",0);if(duration==0)return;
        final boolean[] sprung={false};
        var controlled=new HashSet<UUID>();
        var occupancy=new HashMap<UUID,LivingEntity>();
        var gridOccupancy=new HashMap<UUID,LivingEntity>();
        var gridCrossers=new HashSet<UUID>();
        SpellTasks.zone(c,duration,age->{
            if(kind.equals("DOME"))c.point=c.owner.getBoundingBox().getCenter();
            var list=targets(c);
            if(kind.equals("TIME_FIELD")||kind.equals("HORIZON")){
                var inside=new HashSet<UUID>();
                for(var target:list)inside.add(target.getUuid());
                occupancy.entrySet().removeIf(entry->{
                    if(inside.contains(entry.getKey()))return false;
                    leaveField(c,kind,entry.getValue());return true;
                });
            }
            int remaining=duration-age;
            if(kind.equals("GRID")){
                var inside=new HashMap<UUID,LivingEntity>();
                for(var target:list){
                    var id=target.getUuid();inside.put(id,target);
                    if(age>0&&!gridOccupancy.containsKey(id))gridCrossers.add(id);
                    if(remaining>0&&gridCrossers.contains(id))CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,
                        Math.min(1,p.value("slow")*c.effectScale),Math.min(2,remaining));
                }
                for(var old:gridOccupancy.entrySet())if(!inside.containsKey(old.getKey())){
                    gridCrossers.remove(old.getKey());
                    CombatConditions.removeFromCast(old.getValue(),c.id,CombatConditions.Kind.SLOW);
                }
                gridOccupancy.clear();gridOccupancy.putAll(inside);
            }
            if(remaining>0){
                for(var target:list){
                    if(p.has("pull"))SpellCombat.pull(c,target,c.point);
                    if(kind.equals("TIME_FIELD")||kind.equals("HORIZON")){
                        if(controlled.add(target.getUuid())){
                            var status=kind.equals("TIME_FIELD")?StatusKey.TEMPORAL_SLOW:StatusKey.GROUNDED;
                            int ticks=kind.equals("TIME_FIELD")?remaining:Math.min(remaining,p.ticks("grounded_ticks"));
                            double strength=kind.equals("TIME_FIELD")?p.value("slow"):0;
                            if(EntityCombatStatuses.applySpell(target,status,ticks,strength,c.owner.getUuid(),c.spec.id(),c.id,false)>0){
                                if(status==StatusKey.GROUNDED)EntityCombatStatuses.gravityZone(target,c.id,true);
                                occupancy.put(target.getUuid(),target);
                            }
                        }
                    }else if(kind.equals("GRAVITY_FIELD")&&controlled.add(target.getUuid())){
                        CombatConditions.apply(target,c.id,CombatConditions.Kind.SUSPEND,0,Math.min(remaining,p.ticks("suspend_ticks")));
                    }else if(kind.equals("STASIS")&&controlled.add(target.getUuid())){
                        if(target instanceof BossControlTarget)
                            CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,p.value("boss_slow"),Math.min(remaining,p.ticks("boss_slow_ticks")));
                        else CombatConditions.apply(target,c.id,CombatConditions.Kind.STASIS,0,remaining);
                    }
                }
            }
            if(kind.equals("TRAP")){if(!sprung[0]&&!list.isEmpty()){sprung[0]=true;SpellCombat.hitMany(c,list,p.value("damage"),0,false);}return;}
            if(kind.equals("DOME")){
                CombatConditions.apply(c.owner,c.id,CombatConditions.Kind.PROJECTILE_RESISTANCE,p.value("projectile_resistance"),2);
                for(var target:list)if(target.squaredDistanceTo(c.point)<=Math.pow(p.value("radius"),2))SpellCombat.hit(c,target,p.value("damage"),0,false);return;
            }
            if(age>0&&p.has("shots")&&age%p.ticks("spacing")==0&&age/p.ticks("spacing")<=p.ticks("shots"))SpellCombat.hitMany(c,list,p.value("damage"),age/p.ticks("spacing"),false);
            int pulse=TimedDamage.pulseTicks(age,duration);
            if(pulse>0&&p.has("dps")&&!fireBurn)SpellCombat.hitMany(c,list,p.value("dps")*pulse/20,100+age,false);
            if(kind.equals("BLADE_STORM")){
                int slice=TimedDamage.pulseTicks(age,duration,p.ticks("secondary_spacing"));
                if(slice>0)SpellCombat.hitMany(c,list,p.value("secondary")*slice/duration,age,false);
            }
            if(kind.equals("HORIZON")&&age==p.ticks("secondary_delay"))SpellCombat.hitMany(c,list,p.value("secondary"),1,false);
            if(kind.equals("STASIS")&&age==duration)SpellCombat.hitMany(c,list,p.value("secondary"),1,false);
            if(age%5==0)for(var target:list){
                if(fireBurn&&remaining>0)SpellCombat.burn(c,target,p.value("dps"),remaining);
                if(p.has("slow")&&!Set.of("TIME_FIELD","GRID").contains(kind))CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,Math.min(1,p.value("slow")*c.effectScale),6);
                if(p.has("vision_reduction")&&target instanceof net.minecraft.entity.mob.MobEntity){
                    int ticks=kind.equals("ECLIPSE")?Math.max(0,p.ticks("vision_ticks")-age):6;
                    CombatConditions.apply(target,c.id,CombatConditions.Kind.VISION,p.value("vision_reduction"),ticks);
                }
                if(p.has("wet_ticks"))EntityCombatStatuses.applySpell(target,StatusKey.WET,p.ticks("wet_ticks"),0,c.owner.getUuid(),c.spec.id(),c.id,false);
                if(p.has("armor_reduction")&&SpellCombat.biological(target))EntityCombatStatuses.applySpell(target,StatusKey.ACID_CORROSION,p.ticks("armor_ticks"),p.value("armor_reduction"),c.owner.getUuid(),c.spec.id(),c.id,false);
            }
        },()->{
            occupancy.values().forEach(target->leaveField(c,kind,target));
            gridOccupancy.values().forEach(target->CombatConditions.removeFromCast(target,c.id,CombatConditions.Kind.SLOW));
            SpellFields.remove(c);
        });
    }
    private static void leaveField(SpellCast c,String kind,LivingEntity target){
        if(kind.equals("HORIZON"))EntityCombatStatuses.gravityZone(target,c.id,false);
        EntityCombatStatuses.removeFromCast(target,kind.equals("HORIZON")?StatusKey.GROUNDED:StatusKey.TEMPORAL_SLOW,c.id);
    }
    private static List<LivingEntity> targets(SpellCast c){
        var p=c.program;return switch(p.shape()){
            case "RECTANGLE_ZONE","GRID"->SkillTargets.oriented(c.world,rectangularArea(c),p.targets(),e->SpellCombat.valid(c,e));
            case "CYLINDER","RAIN","HORIZON"->SkillTargets.cylinder(c.world,c.point.add(0,-1,0),p.value("radius"),p.value("height"),p.targets(),e->SpellCombat.valid(c,e));
            case "HEXAGON"->SkillTargets.sphere(c.world,c.point,p.value("radius"),p.targets(),e->SpellCombat.valid(c,e)&&hexContains(c,e));
            default->sphere(c,c.point,p.value("radius"));
        };
    }
    private static OrientedBox rectangularArea(SpellCast c){
        var p=c.program;var facing=flat(c);
        var rear=c.point.add(0,p.value("height")/2,0).subtract(facing.multiply(p.value("length")/2));
        return volume(rear,facing,p.value("width"),p.value("height"),p.value("length"));
    }
    private static boolean hexContains(SpellCast c,LivingEntity entity){
        var delta=entity.getPos().subtract(c.point);double angle=Math.atan2(delta.z,delta.x),sector=Math.PI/3;
        double boundary=c.program.value("radius")*Math.cos(Math.PI/6)/Math.cos(((angle+Math.PI/6)%sector+sector)%sector-Math.PI/6);
        return delta.horizontalLengthSquared()<=boundary*boundary;
    }
    private static Vec3d flat(SpellCast c){var result=new Vec3d(c.direction.x,0,c.direction.z);return result.lengthSquared()==0?new Vec3d(0,0,1):result.normalize();}
    private static List<LivingEntity> sphere(SpellCast c,Vec3d center,double radius){return SkillTargets.sphere(c.world,center,radius,c.program.targets(),e->SpellCombat.valid(c,e));}
    private static List<LivingEntity> box(SpellCast c,Vec3d rear,Vec3d direction,double width,double height,double length){
        if(length<=0)return List.of();
        return SkillTargets.oriented(c.world,volume(rear,direction,width,height,length),c.program.targets(),e->SpellCombat.valid(c,e));
    }
    private static OrientedBox volume(Vec3d rear,Vec3d direction,double width,double height,double length){
        var horizontal=new Vec3d(direction.x,0,direction.z);
        if(horizontal.lengthSquared()==0)horizontal=new Vec3d(0,0,1);
        return new OrientedBox(rear.x,rear.y,rear.z,horizontal.x,horizontal.z,width,height,length);
    }
    public static Vec3d ground(SpellCast c,Vec3d point){
        var pos=BlockPos.ofFloored(point);for(int y=0;y<6;y++){var sample=pos.down(y);if(!c.world.isChunkLoaded(sample))break;
            if(c.world.getBlockState(sample).isSideSolidFullSquare(c.world,sample,Direction.UP))return Vec3d.ofBottomCenter(sample.up());}
        return point;
    }
}
