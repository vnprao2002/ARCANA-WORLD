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
        if(p.id().equals("arcanaworld:fire_meteor_cataclysm")||p.id().equals("arcanaworld:lightning_thunder_lance")){
            SpellTasks.skyfall(c,c.point,p.value("fall_height"),hit->{
                c.point=hit;
                SpellVisuals.main(c,SpellVisualPayload.IMPACT,hit,(int)p.optional("duration",12));
                area(c);
            });
            return;
        }
        if(shape.equals("WALL")){
            if(c.spec.school()==MagicSchool.ICE||c.spec.school()==MagicSchool.EARTH){
                SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);
                TemporaryConstructs.wall(c);
            }else if(TemporaryConstructs.wall(c))SpellVisuals.main(c,SpellVisualPayload.RELEASE,c.point,Math.min(16,duration));
            return;
        }
        if(shape.equals("DRAGON_RUSH"))duration=(int)Math.ceil(p.value("length")/MagicBalance.CURRENT.projectileSpeedBlocksPerTick())+2;
        // Spark's sweep starts at the release origin, not the target or the player's feet.
        // Projectile shapes emit their own release snapshot at the confirmed projectile origin.
        boolean waterOwnRelease=c.spec.school()==MagicSchool.WATER&&c.spec.slot()!=4;
        boolean lightningOwnRelease=c.spec.school()==MagicSchool.LIGHTNING&&(shape.equals("BLINK")||shape.equals("CHAIN"));
        boolean terrainOwnRelease=TerrainSpells.usesOwnRelease(c);
        boolean advanced=AdvancedSpellPresentation.owns(c);
        boolean advancedExplicit=AdvancedSpellPresentation.requiresExplicitRelease(c);
        if(!waterOwnRelease&&!lightningOwnRelease&&!terrainOwnRelease&&!advancedExplicit&&!(c.spec.school()==MagicSchool.ICE&&c.spec.slot()==1)&&!Set.of("SELF_SHATTER","SERPENT","EXPLODING_PROJECTILE","RECURSIVE_VORTEX","PROJECTILE","ORGANIC_PROJECTILE","ERUPTION_PROJECTILE","MORPHING_PROJECTILE").contains(shape)){
            if(advanced)AdvancedSpellPresentation.frame(c,SpellVisualPayload.RELEASE,AdvancedSpellPresentation.origin(c,false),duration);
            else SpellVisuals.main(c,SpellVisualPayload.RELEASE,shape.equals("BOX")?c.origin:c.point,duration);
        }
        if(advancedExplicit&&!Set.of("PILLAR","EPIDEMIC").contains(shape))SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);
        if(waterOwnRelease||lightningOwnRelease||terrainOwnRelease&&!p.shape().equals("SELF_GROVE")&&!p.shape().equals("RECTANGLE_ZONE")
                ||(c.spec.school()==MagicSchool.ICE&&c.spec.slot()==1))
            SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);
        if(shape.equals("SELF_SHATTER"))SpellVisuals.main(c,SpellVisualPayload.RELEASE,c.point,p.ticks("secondary_delay"));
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
                    SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,source,c.point.subtract(source).normalize(),new Vec3d(1,2,c.point.distanceTo(source)),8);
                    SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),index,false);
                }else{
                    double angle=index*2*Math.PI/p.ticks("shots");var source=c.point.add(Math.cos(angle)*p.value("radius"),1.5,Math.sin(angle)*p.value("radius"));
                    if(!c.world.isChunkLoaded(BlockPos.ofFloored(source))||!c.world.getWorldBorder().contains(BlockPos.ofFloored(source))
                            ||!c.world.getBlockState(BlockPos.ofFloored(source)).getCollisionShape(c.world,BlockPos.ofFloored(source)).isEmpty())return;
                    AdvancedSpellPresentation.echo(c,source,c.point.subtract(source).normalize(),new Vec3d(1.45,2.05,0),9);
                    shoot(c,index,source,c.point.subtract(source).normalize(),p.value("damage"),p.targets());
                }
            });
            case "SERPENT","EXPLODING_PROJECTILE","RECURSIVE_VORTEX"->SpellTasks.projectile(c,0,c.origin,c.direction,c.parameter("width",1),p.value("range"),1,target->false,point->{
                c.point=point;SpellCombat.hitMany(c,sphere(c,point,p.value("radius")),p.value("damage"),0,true);
                if(shape.equals("EXPLODING_PROJECTILE")&&advanced)
                    SpellVisuals.send(c,c.id,SpellVisualPayload.IMPACT,point,c.direction,new Vec3d(2*p.value("radius"),.6,2*p.value("radius")),11);
                if(shape.equals("SERPENT")){
                    SpellVisuals.main(c,SpellVisualPayload.IMPACT,point,12);
                    SpellTasks.later(c,2,()->{
                    var ring=sphere(c,point,p.value("radius")).stream().filter(e->e.squaredDistanceTo(point)>=Math.pow(Math.max(0,p.value("radius")-1),2)).toList();
                    SpellCombat.hitMany(c,ring,p.value("secondary"),1,false);
                    });
                }
                if(shape.equals("RECURSIVE_VORTEX"))TerrainSpells.splitTyphoon(c,point);
            });
            case "SINGLE"->{
                var target=SkillTargets.sphere(c.world,c.point,p.value("radius"),1,e->SpellCombat.valid(c,e)&&c.owner.canSee(e)).stream().findFirst();
                target.ifPresent(entity->SpellCombat.hit(c,entity,p.value("damage"),0,false));
            }
            case "CHAIN"->chain(c);
            case "DASH","BLINK"->{
                if(c.spec.school()==MagicSchool.WIND)TerrainSpells.slipstream(c);else mobility(c,shape.equals("BLINK"));
            }
            case "SWAP"->swap(c);
            case "WAVE","ERUPTION_LINE","DRAGON_RUSH","REALITY_CLEAVE"->{
                if(shape.equals("ERUPTION_LINE")&&c.spec.school()==MagicSchool.EARTH)TerrainSpells.spikeLine(c);
                else movingLine(c,shape);
            }
            case "CONE","SELF_CONE"->{
                var center=c.owner.getBoundingBox().getCenter();
                var hit=SpellCombat.hitMany(c,SkillTargets.cone(c.world,center,flat(c),p.value("range"),p.value("angle"),
                    p.value("height"),p.targets(),target->SpellCombat.valid(c,target)),p.value("damage"),0,false);
                if(p.has("pull"))for(var target:hit)SpellCombat.pull(c,target,center);
            }
            case "ROOT_PATCH","ERUPTION_SPHERE","EMERGENCE"->{
                if(shape.equals("EMERGENCE")){
                    var end=rayEnd(c,c.origin,c.direction,p.value("range"));
                    if(advanced)AdvancedSpellPresentation.echo(c,c.origin,c.direction,new Vec3d(p.value("width"),p.optional("height",2),c.origin.distanceTo(end)),8);
                    SpellCombat.hitMany(c,rayContacts(c,c.origin,end,p.value("width")),p.value("damage"),0,false);
                }else{
                    c.point=ground(c,c.point);
                    if(c.spec.school()==MagicSchool.PLANT)TerrainSpells.groundFlash(c,c.point,11,0);
                    SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
                }
            }
            case "SELF_SPHERE","CONVERGENCE","CONSTELLATION_BURST","RESONANCE_BURST"->{
                if(c.spec.school()==MagicSchool.EARTH)TerrainSpells.groundFlash(c,c.owner.getPos(),16,0);
                SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
            }
            case "PILLAR"->{
                var base=ground(c,c.point);
                if(advanced)AdvancedSpellPresentation.frame(c,SpellVisualPayload.RELEASE,base,14);
                SpellCombat.hitMany(c,SkillTargets.cylinder(c.world,base,p.value("radius"),p.value("height"),p.targets(),
                    target->SpellCombat.valid(c,target)),p.value("damage"),0,false);
                SpellCombat.supportAllies(c,SkillTargets.cylinder(c.world,base,p.value("radius"),p.value("height"),p.targets(),
                    target->SpellCombat.allied(c,target)));
            }
            case "SELF_HEAL"->SpellCombat.allies(c,c.point,p.value("radius"));
            case "SELF_GROVE"->{
                // The real damage volume remains centred on the caster; only the drawn roots sit on the ground.
                SpellVisuals.main(c,SpellVisualPayload.RELEASE,c.owner.getPos(),p.ticks("duration"));
                SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
                SpellCombat.allies(c,c.point,p.value("radius"));
                SpellTasks.zone(c,p.ticks("duration"),age->{});
            }
            case "SELF_SHATTER"->{
                SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
                SpellTasks.zone(c,p.ticks("secondary_delay"),age->{
                    if(age==p.ticks("secondary_delay")){
                        var targets=sphere(c,c.point,p.value("radius"));
                        double diameter=2*p.value("radius");
                        // A child release is an area animation, not a confirmed target hit for the HUD.
                        SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,c.point,c.direction,new Vec3d(diameter,.8,diameter),12);
                        for(var target:targets)EntityCombatStatuses.removeFromCast(target,StatusKey.FREEZE,c.id);
                        SpellCombat.shatter(c,targets,p.value("secondary"),1);
                    }
                });
            }
            case "SPHERE","CYLINDER","RECTANGLE_ZONE","GRID","CLOUD","RAIN","SKYFALL","BLADE_STORM","HEXAGON","ECLIPSE","HORIZON","GENESIS","TIME_FIELD","GRAVITY_FIELD","SINGULARITY","STASIS","TRAP","DOME"->{
                if(c.spec.school()==MagicSchool.PLANT&&shape.equals("RECTANGLE_ZONE")){
                    c.point=ground(c,c.point);
                    SpellVisuals.main(c,SpellVisualPayload.RELEASE,c.point,p.ticks("duration"));
                }
                area(c);
            }
            case "EPIDEMIC"->{var list=rayTargets(c,c.origin,c.direction,p.value("range"),.5);if(!list.isEmpty()){
                var target=list.getFirst();if(SpellCombat.hit(c,target,p.value("damage"),0,false))SpellLinks.epidemic(c,target);}}
            case "TETHER"->{var list=rayTargets(c,c.origin,c.direction,p.value("range"),.5);if(!list.isEmpty())SpellLinks.tether(c,list.getFirst());}
            case "PARADOX"->{var list=rayTargets(c,c.origin,c.direction,p.value("range"),.5);if(!list.isEmpty())SpellLinks.paradox(c,list.getFirst());}
            case "CLUSTER_NOVA"->{
                SpellCombat.hitMany(c,sphere(c,c.point,p.value("radius")),p.value("damage"),0,false);
                SpellTasks.later(c,2,()->{if(!c.ownerPresent())return;var union=new LinkedHashSet<LivingEntity>();for(int i=0;i<p.ticks("children");i++){
                    double angle=i*2*Math.PI/p.ticks("children");var center=c.point.add(Math.cos(angle)*p.value("radius"),0,Math.sin(angle)*p.value("radius"));
                    if(!c.world.isChunkLoaded(BlockPos.ofFloored(center)))continue;
                    AdvancedSpellPresentation.burst(c,center,p.value("child_radius"),8);
                    union.addAll(sphere(c,center,p.value("child_radius")));
                }SpellCombat.hitMany(c,union.stream().limit(p.targets()).toList(),p.value("secondary"),1,false);});
            }
            default->throw new IllegalArgumentException("Unimplemented distinct spell shape: "+p.id()+" / "+shape);
        }
        if(p.has("shield_fraction")){
            CombatConditions.apply(c.owner,c.id,CombatConditions.Kind.SHIELD,c.owner.getMaxHealth()*p.value("shield_fraction"),p.ticks("shield_ticks"));
            if(c.spec.school()==MagicSchool.METAL)AdvancedSpellPresentation.condition(c,c.owner,CombatConditions.Kind.SHIELD,0);
        }
    }
    private static void shoot(SpellCast c,int phase,Vec3d start,Vec3d aim,double damage,int contacts){
        SpellTasks.projectile(c,phase,start,aim,c.parameter("width",.4),c.program.value("range"),contacts,target->SpellCombat.hit(c,target,damage,phase,true),point->{});
    }
    private static void ray(SpellCast c,int phase,double damage){
        double width=c.program.value("width");
        var end=rayEnd(c,c.origin,c.direction,c.program.value("range"));
        if(c.spec.school()==MagicSchool.WATER||AdvancedSpellPresentation.owns(c)){
            var delta=end.subtract(c.origin);
            if(delta.lengthSquared()>.0001)SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,c.origin,c.direction,new Vec3d(width,width,delta.length()),6);
        }
        SpellCombat.hitMany(c,rayContacts(c,c.origin,end,width),damage,phase,true);
    }
    private static List<LivingEntity> rayTargets(SpellCast c,Vec3d origin,Vec3d direction,double range,double width){
        return rayContacts(c,origin,rayEnd(c,origin,direction,range),width);
    }
    private static Vec3d rayEnd(SpellCast c,Vec3d origin,Vec3d direction,double range){
        double loaded=0;
        for(double d=0;d<=range;d+=.5){if(!c.world.isChunkLoaded(BlockPos.ofFloored(origin.add(direction.multiply(d)))))break;loaded=d;}
        var end=origin.add(direction.multiply(loaded));var block=c.world.raycast(new RaycastContext(origin,end,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,c.owner));
        return block.getType()==HitResult.Type.MISS?end:block.getPos();
    }
    private static List<LivingEntity> rayContacts(SpellCast c,Vec3d origin,Vec3d finish,double width){
        if(origin.squaredDistanceTo(finish)<1e-6)return List.of();
        return c.world.getEntitiesByClass(LivingEntity.class,new Box(origin,finish).expand(width/2),e->SpellCombat.valid(c,e)
            &&(e.getBoundingBox().expand(width/2).contains(origin)||e.getBoundingBox().expand(width/2).raycast(origin,finish).isPresent()))
            .stream().sorted(Comparator.comparingDouble(e->e.squaredDistanceTo(origin))).limit(c.program.targets()).toList();
    }
    private static void chain(SpellCast c){
        var first=rayTargets(c,c.origin,c.direction,c.program.value("range"),.3);if(first.isEmpty())return;
        var seen=new HashSet<UUID>();LivingEntity current=first.getFirst();double amount=c.program.value("damage");
        var from=c.origin;
        for(int bounce=0;bounce<c.program.targets()&&current!=null;bounce++){
            seen.add(current.getUuid());var contact=current.getBoundingBox().getCenter();
            if(!SpellCombat.hit(c,current,amount,bounce,false))break;
            var delta=contact.subtract(from);
            if(delta.lengthSquared()>.0001)SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,from,delta.normalize(),
                new Vec3d(.10-bounce*.023,0,delta.length()),7-bounce);
            amount*=c.program.value("bounce_multiplier");from=contact;
            var next=SkillTargets.sphere(c.world,contact,c.program.value("bounce_range"),1,
                e->SpellCombat.valid(c,e)&&!seen.contains(e.getUuid())&&unobstructed(c,contact,e));
            current=next.isEmpty()?null:next.getFirst();
        }
    }
    private static void mobility(SpellCast c,boolean blink){
        double distance=c.program.value("range");var direction=flat(c);var origin=c.owner.getPos();
        var destination=origin;
        for(double d=.25;d<=distance;d+=.25){var candidate=origin.add(direction.multiply(d));if(!safe(c,c.owner,candidate))break;destination=candidate;}
        if(blink){
            if(destination.squaredDistanceTo(origin)<1e-6)return;
            c.owner.requestTeleport(destination.x,destination.y,destination.z);
            var length=origin.distanceTo(destination);
            SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,origin,direction,new Vec3d(.58,0,length),8);
        }else SpellTasks.force(c,c.owner,destination.subtract(origin));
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
        var from=c.owner.getBoundingBox().getCenter();var to=target.getBoundingBox().getCenter();
        c.owner.requestTeleport(b.x,b.y,b.z);target.requestTeleport(a.x,a.y,a.z);c.point=a;
        if(AdvancedSpellPresentation.owns(c)){
            AdvancedSpellPresentation.echo(c,from,c.direction,new Vec3d(2*c.program.value("radius"),c.owner.getHeight(),0),10);
            AdvancedSpellPresentation.echo(c,to,c.direction,new Vec3d(target.getWidth(),target.getHeight(),-1),10);
        }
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
            var targets=box(c,start,c.direction,p.value("width"),p.value("height"),length);
            if(kind.equals("REALITY_CLEAVE"))targets=targets.stream().filter(c.owner::canSee).toList();
            var hit=SpellCombat.hitMany(c,targets,p.value("damage"),0,false);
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
        if(kind.equals("WAVE")&&c.spec.school()==MagicSchool.WATER){tidalWave(c);return;}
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
                    if(offset!=0)SpellTasks.force(c,target,side.multiply(offset),travel->{
                        if(travel.horizontalLengthSquared()>.02)
                            AdvancedSpellPresentation.echo(c,target.getBoundingBox().getCenter().subtract(travel),
                                travel.normalize(),new Vec3d(.32,.6,travel.horizontalLength()),6);
                    });
                }
            }
            if(kind.equals("DRAGON_RUSH")&&age%2==0)
                SpellVisuals.main(c,SpellVisualPayload.UPDATE,rear,Math.max(2,(int)Math.ceil(length-advanced)+2));
            return advanced<length;
        },natural->SpellVisuals.main(c,SpellVisualPayload.END,c.point,0));
    }
    static boolean canStartWaterWave(SpellCast c){
        var feet=c.owner.getPos();return waterBase(c,feet,feet.y)!=null;
    }
    /** Every presentation snapshot uses the same ground sample and direction as the contact slice. */
    private static void tidalWave(SpellCast c){
        var p=c.program;var facing=flat(c);var ownerFeet=c.owner.getPos();
        var steps=MagicBalance.CURRENT.projectileSpeedBlocksPerTick();
        double length=p.value("length"),height=p.value("height"),width=p.value("width");
        var dim=new Vec3d(width,height,length);
        var instance=UUID.randomUUID();var cleansed=new HashSet<UUID>();
        var first=waterBase(c,ownerFeet,ownerFeet.y);
        if(first==null)return;
        var live=new Vec3d[]{first};
        int ticks=(int)Math.ceil(length/steps);
        SpellVisuals.send(c,instance,SpellVisualPayload.RELEASE,first,facing,dim,ticks+2);
        SpellTasks.add(c,SpellTasks.Kind.PROJECTILE,age->{
            if(age>ticks)return false;
            double travel=Math.min(length,age*steps);
            var desired=ownerFeet.add(facing.multiply(travel));
            var at=waterBase(c,desired,live[0].y);
            if(at==null||Math.abs(at.y-live[0].y)>1.001)return false;
            // Use the waist-high centre ray to stop at elevation changes/walls; sides cannot hit through walls.
            if(c.world.raycast(new RaycastContext(live[0].add(0,1.15,0),at.add(0,1.15,0),RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,c.owner)).getType()!=HitResult.Type.MISS)return false;
            live[0]=at;
            double sliceLength=Math.min(1,Math.max(.03,length-travel));
            var slice=volume(at.add(0,height*.5,0),facing,width,height,sliceLength);
            var forwardCenter=at.add(0,.8,0).add(facing.multiply(.20));
            var hits=SkillTargets.oriented(c.world,slice,p.targets(),e->SpellCombat.valid(c,e)&&unobstructed(c,forwardCenter,e));
            c.point=at.subtract(facing.multiply(.8)); // Push outward from behind the crest, never downwards.
            SpellCombat.hitMany(c,hits,p.value("damage"),0,true);
            for(var ally:SkillTargets.oriented(c.world,slice,p.targets(),e->e!=c.owner&&SpellCombat.allied(c,e)
                    &&!cleansed.contains(e.getUuid())&&unobstructed(c,forwardCenter,e))){
                cleansed.add(ally.getUuid());
                if(SpellCombat.cleanseTidalWave(ally))
                    c.world.spawnParticles(net.minecraft.particle.ParticleTypes.CLOUD,ally.getX(),ally.getY()+.22,ally.getZ(),7,.24,.08,.24,.01);
            }
            if(age%2==0)SpellVisuals.send(c,instance,SpellVisualPayload.UPDATE,at,facing,dim,Math.max(2,ticks+2-age));
            return travel<length;
        },natural->SpellVisuals.send(c,instance,SpellVisualPayload.END,live[0],facing,Vec3d.ZERO,0));
    }
    private static Vec3d waterBase(SpellCast c,Vec3d sample,double previousY){
        var from=new Vec3d(sample.x,previousY+1.08,sample.z);
        if(!c.world.isChunkLoaded(BlockPos.ofFloored(from))||!c.world.getWorldBorder().contains(BlockPos.ofFloored(from)))return null;
        var hit=c.world.raycast(new RaycastContext(from,from.add(0,-2.18,0),RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.ANY,c.owner));
        return hit.getType()==HitResult.Type.MISS?null:hit.getPos();
    }
    static boolean unobstructed(SpellCast c,Vec3d from,LivingEntity target){
        return c.world.raycast(new RaycastContext(from,target.getBoundingBox().getCenter(),RaycastContext.ShapeType.COLLIDER,
            RaycastContext.FluidHandling.NONE,c.owner)).getType()==HitResult.Type.MISS;
    }
    static void waterPrisonVisual(SpellCast c,LivingEntity target){
        boolean boss=target instanceof BossControlTarget;
        var effect=boss?CombatConditions.Kind.SLOW:CombatConditions.Kind.SUSPEND;
        int remaining=CombatConditions.remainingFromCast(target,c.id,effect);
        if(remaining<=0)return;
        var id=UUID.randomUUID();
        var dim=new Vec3d(target.getWidth(),target.getHeight(),boss?0:1);
        var center=target.getBoundingBox().getCenter();
        SpellVisuals.send(c,id,SpellVisualPayload.RELEASE,center,Vec3d.ZERO,dim,remaining);
        SpellTasks.add(c,SpellTasks.Kind.GENERAL,age->{
            if(!target.isAlive()||target.getWorld()!=c.world)return false;
            int left=CombatConditions.remainingFromCast(target,c.id,effect);
            if(left<=0)return false;
            if(age%2==0)SpellVisuals.send(c,id,SpellVisualPayload.UPDATE,target.getBoundingBox().getCenter(),Vec3d.ZERO,dim,left);
            return true;
        },natural->{
            if(natural&&target.isAlive()&&target.getWorld()==c.world)
                c.world.spawnParticles(net.minecraft.particle.ParticleTypes.SPLASH,target.getX(),target.getBodyY(.45),target.getZ(),7,.23,.18,.23,.03);
            SpellVisuals.send(c,id,SpellVisualPayload.END,target.getBoundingBox().getCenter(),Vec3d.ZERO,Vec3d.ZERO,0);
        });
    }
    private static void area(SpellCast c){
        var p=c.program;String kind=p.shape();boolean fireBurn=c.spec.school()==MagicSchool.FIRE&&p.has("dps");
        if(p.value("damage")>0&&!Set.of("HEXAGON","ECLIPSE","DOME","TRAP").contains(kind))SpellCombat.hitMany(c,targets(c),p.value("damage"),0,false);
        if(p.has("terrain"))TemporaryConstructs.terrain(c);
        if(kind.equals("TIME_FIELD")&&p.optional("temporal",0)>0)SpellFields.add(c,c.point,p.value("radius"),p.ticks("duration"),true);
        if(kind.equals("GRAVITY_FIELD")||kind.equals("SINGULARITY"))SpellFields.add(c,c.point,p.value("radius"),p.ticks("duration"),false);
        boolean bramble=p.id().equals("arcanaworld:plant_bramble_patch");
        if(bramble)SpellFields.addBramble(c,rectangularArea(c),p.ticks("duration"));
        int duration=(int)p.optional("duration",0);if(duration==0)return;
        if(kind.equals("DOME"))AdvancedSpellPresentation.bindDome(c);
        final boolean[] sprung={false};
        var controlled=new HashSet<UUID>();
        var occupancy=new HashMap<UUID,LivingEntity>();
        var gridOccupancy=new HashMap<UUID,LivingEntity>();
        var gridCrossers=new HashSet<UUID>();
        SpellTasks.zone(c,duration,age->{
            if(kind.equals("DOME")){
                c.point=c.owner.getBoundingBox().getCenter();
                if(age%2==0&&age<duration)AdvancedSpellPresentation.frame(c,SpellVisualPayload.UPDATE,c.point,duration-age);
            }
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
            // A Bramble slow is leased only while inside. Grid has the extra crossing gate.
            if(kind.equals("GRID")||bramble){
                var inside=new HashMap<UUID,LivingEntity>();
                for(var target:list){
                    var id=target.getUuid();inside.put(id,target);
                    boolean crossed=!bramble&&age>0&&!gridOccupancy.containsKey(id)&&gridCrossers.add(id);
                    if(remaining>0&&(bramble||gridCrossers.contains(id))){
                        CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,
                            Math.min(1,p.value("slow")*c.effectScale),Math.min(2,remaining));
                        if(crossed)c.world.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                            target.getX(),target.getY()+.14,target.getZ(),4,.14,.08,.14,.021);
                    }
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
                                if(status==StatusKey.GROUNDED){
                                    EntityCombatStatuses.gravityZone(target,c.id,true);
                                    AdvancedSpellPresentation.status(c,target,status,-1);
                                }
                                occupancy.put(target.getUuid(),target);
                            }
                        }
                    }else if(kind.equals("GRAVITY_FIELD")&&target instanceof net.minecraft.entity.mob.HostileEntity
                            &&!(target instanceof BossControlTarget)&&controlled.add(target.getUuid())){
                        CombatConditions.apply(target,c.id,CombatConditions.Kind.SUSPEND,0,Math.min(remaining,p.ticks("suspend_ticks")));
                        if(CombatConditions.remainingFromCast(target,c.id,CombatConditions.Kind.SUSPEND)>0){
                            target.move(net.minecraft.entity.MovementType.SELF,new Vec3d(0,.64,0));
                            target.velocityModified=true;
                            AdvancedSpellPresentation.condition(c,target,CombatConditions.Kind.SUSPEND,0);
                        }
                    }else if(kind.equals("STASIS")&&controlled.add(target.getUuid())){
                        if(target instanceof BossControlTarget)
                            CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,p.value("boss_slow"),Math.min(remaining,p.ticks("boss_slow_ticks")));
                        else CombatConditions.apply(target,c.id,CombatConditions.Kind.STASIS,0,remaining);
                        boolean boss=target instanceof BossControlTarget;
                        AdvancedSpellPresentation.condition(c,target,boss?CombatConditions.Kind.SLOW:CombatConditions.Kind.STASIS,boss?-1:0);
                    }
                }
            }
            if(kind.equals("TRAP")){
                if(!sprung[0]&&!list.isEmpty()){
                    sprung[0]=true;SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);
                    AdvancedSpellPresentation.burst(c,c.point,p.value("radius"),10);
                    SpellCombat.hitMany(c,list,p.value("damage"),0,false);
                }
                return;
            }
            if(kind.equals("DOME")){
                CombatConditions.apply(c.owner,c.id,CombatConditions.Kind.PROJECTILE_RESISTANCE,p.value("projectile_resistance"),2);
                for(var target:list)if(target.squaredDistanceTo(c.point)<=Math.pow(p.value("radius"),2))SpellCombat.hit(c,target,p.value("damage"),0,false);return;
            }
            if(age>0&&p.has("shots")&&age%p.ticks("spacing")==0&&age/p.ticks("spacing")<=p.ticks("shots")){
                if(kind.equals("HEXAGON"))TerrainSpells.groundFlash(c,c.point,4,0);
                if(kind.equals("ECLIPSE")){
                    double d=p.value("radius")*2;double angle=age*Math.TAU/duration;
                    AdvancedSpellPresentation.echo(c,c.point,new Vec3d(Math.cos(angle),0,Math.sin(angle)),new Vec3d(d,0,d),6);
                }
                SpellCombat.hitMany(c,list,p.value("damage"),age/p.ticks("spacing"),false);
            }
            int pulse=TimedDamage.pulseTicks(age,duration);
            if(pulse>0&&p.has("dps")&&!fireBurn)SpellCombat.hitMany(c,list,p.value("dps")*pulse/20,100+age,false);
            if(kind.equals("BLADE_STORM")){
                int slice=TimedDamage.pulseTicks(age,duration,p.ticks("secondary_spacing"));
                if(slice>0){
                    double d=p.value("radius")*2;
                    AdvancedSpellPresentation.echo(c,c.point,c.direction,new Vec3d(d,0,d),5);
                    SpellCombat.hitMany(c,list,p.value("secondary")*slice/duration,age,false);
                }
            }
            if(kind.equals("HORIZON")&&age==p.ticks("secondary_delay")){
                AdvancedSpellPresentation.echo(c,c.point,c.direction,new Vec3d(2*p.value("radius"),p.value("height"),0),12);
                SpellCombat.hitMany(c,list,p.value("secondary"),1,false);
            }
            if(kind.equals("STASIS")&&age==duration){
                AdvancedSpellPresentation.burst(c,c.point,p.value("radius"),12);
                SpellCombat.hitMany(c,list,p.value("secondary"),1,false);
            }
            if(age%5==0)for(var target:list){
                if(fireBurn&&remaining>0)SpellCombat.burn(c,target,p.value("dps"),remaining);
                if(p.has("slow")&&!bramble&&!Set.of("TIME_FIELD","GRID").contains(kind))CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,Math.min(1,p.value("slow")*c.effectScale),6);
                if(p.has("vision_reduction")&&target instanceof net.minecraft.entity.mob.MobEntity){
                    int ticks=kind.equals("ECLIPSE")?Math.max(0,p.ticks("vision_ticks")-age):6;
                    CombatConditions.apply(target,c.id,CombatConditions.Kind.VISION,p.value("vision_reduction"),ticks);
                }
                if(p.has("wet_ticks"))EntityCombatStatuses.applySpell(target,StatusKey.WET,p.ticks("wet_ticks"),0,c.owner.getUuid(),c.spec.id(),c.id,false);
                if(p.has("armor_reduction")&&SpellCombat.biological(target))EntityCombatStatuses.applySpell(target,StatusKey.ACID_CORROSION,p.ticks("armor_ticks"),p.value("armor_reduction"),c.owner.getUuid(),c.spec.id(),c.id,false);
            }
        },()->{
            if(kind.equals("DOME")){
                AdvancedSpellPresentation.unbindDome(c);
                CombatConditions.removeFromCast(c.owner,c.id,CombatConditions.Kind.PROJECTILE_RESISTANCE);
            }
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
    static Vec3d flat(SpellCast c){var result=new Vec3d(c.direction.x,0,c.direction.z);return result.lengthSquared()==0?new Vec3d(0,0,1):result.normalize();}
    private static List<LivingEntity> sphere(SpellCast c,Vec3d center,double radius){return SkillTargets.sphere(c.world,center,radius,c.program.targets(),e->SpellCombat.valid(c,e));}
    private static List<LivingEntity> box(SpellCast c,Vec3d rear,Vec3d direction,double width,double height,double length){
        if(length<=0)return List.of();
        return SkillTargets.oriented(c.world,volume(rear,direction,width,height,length),c.program.targets(),e->SpellCombat.valid(c,e));
    }
    static OrientedBox volume(Vec3d rear,Vec3d direction,double width,double height,double length){
        var horizontal=new Vec3d(direction.x,0,direction.z);
        if(horizontal.lengthSquared()==0)horizontal=new Vec3d(0,0,1);
        return new OrientedBox(rear.x,rear.y,rear.z,horizontal.x,horizontal.z,width,height,length);
    }
    public static Vec3d ground(SpellCast c,Vec3d point){
        return groundAt(c.world,point);
    }
    public static Vec3d groundAt(net.minecraft.world.World world,Vec3d point){
        var pos=BlockPos.ofFloored(point);for(int y=0;y<6;y++){var sample=pos.down(y);if(!world.isChunkLoaded(sample))break;
            if(world.getBlockState(sample).isSideSolidFullSquare(world,sample,Direction.UP))return Vec3d.ofBottomCenter(sample.up());}
        return point;
    }
}
