package com.arcanaworld.magic;

import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.player.ArcanaServer;
import java.util.*;
import java.util.function.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;

/** Bounded effect ownership. Different executors compose these tasks without sharing a fake attack. */
public final class SpellTasks {
    public enum Kind{PROJECTILE,ZONE,SEQUENCE,MARK,GENERAL}
    private static final List<Task> ACTIVE=new ArrayList<>();
    private static final class Task{
        final SpellCast cast;final Kind kind;final long born;final IntPredicate update;final Consumer<Boolean> finish;boolean ended;
        Task(SpellCast cast,Kind kind,IntPredicate update,Consumer<Boolean> finish){this.cast=cast;this.kind=kind;this.update=update;this.finish=finish;born=clock(cast);}
        void end(boolean natural){if(!ended){ended=true;finish.accept(natural);}}
    }
    private SpellTasks(){}
    private static long clock(SpellCast c){return c.world.getServer().getOverworld().getTime();}
    public static void add(SpellCast c,Kind kind,IntPredicate update,Consumer<Boolean> finish){
        int cap=kind==Kind.PROJECTILE?12:kind==Kind.ZONE?2:Integer.MAX_VALUE;
        var old=ACTIVE.stream().filter(t->!t.ended&&t.kind==kind&&t.cast.owner.getUuid().equals(c.owner.getUuid())).toList();
        for(int i=0;i<=old.size()-cap;i++)old.get(i).end(false);
        ACTIVE.add(new Task(c,kind,update,finish));
    }
    public static void later(SpellCast c,int ticks,Runnable action){add(c,Kind.GENERAL,age->{if(age<ticks)return true;action.run();return false;},natural->{});}
    public static void sequence(SpellCast c,int count,int spacing,IntConsumer emission){
        final int[] next={0};add(c,Kind.SEQUENCE,age->{
            if(c.lifecycle.phase()==CastLifecycle.Phase.CANCELLED)return false;
            while(next[0]<count&&age>=next[0]*spacing){
                if(!ArcanaServer.storageAvailable(c.owner)){
                    SpellRuntime.cancelForUnavailableStorage(c.owner);
                    return false;
                }
                emission.accept(next[0]++);
                // An authoritative hit can lock storage during the emission callback.
                if(!ArcanaServer.storageAvailable(c.owner)){
                    SpellRuntime.cancelForUnavailableStorage(c.owner);
                    return false;
                }
            }
            if(next[0]>=count){c.lifecycle.finishEmission();return false;}return true;
        },natural->{});
    }
    public static void zone(SpellCast c,int duration,IntConsumer tick){
        zone(c,duration,tick,()->{});
    }
    public static void zone(SpellCast c,int duration,IntConsumer tick,Runnable cleanup){
        add(c,Kind.ZONE,age->{if(age>duration)return false;tick.accept(age);return age<duration;},natural->{
            cleanup.run();SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);
        });
    }
    public static void projectile(SpellCast c,int phase,Vec3d start,Vec3d direction,double width,double range,int maximumContacts,
            Predicate<LivingEntity> hit,Consumer<Vec3d> finish){
        var flight=ProjectileFlight.straight(v(start),v(direction),range,c.projectileSpeed);var instance=UUID.randomUUID();var contacts=new HashSet<UUID>();
        final Vec3d[] position={start};
        final boolean[] discarded={false};
        var dimensions=new Vec3d(width,c.spec.school()==MagicSchool.ICE&&c.spec.slot()==1?phase+1:width,range);
        SpellVisuals.send(c,instance,SpellVisualPayload.RELEASE,start,direction,dimensions,100);
        add(c,Kind.PROJECTILE,age->{
            SpellFields.gravity(c,flight,position[0]);
            var frame=flight.advance((x,z)->c.world.isChunkLoaded(new BlockPos(x<<4,0,z<<4)),SpellFields.temporal(c,position[0]));
            if(frame.isEmpty()){discarded[0]=true;return false;}
            var a=nativeVector(frame.get().start());var b=nativeVector(frame.get().end());
            var block=c.world.raycast(new RaycastContext(a,b,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,c.owner));
            boolean stopped=block.getType()!=HitResult.Type.MISS;if(stopped)b=block.getPos();final Vec3d end=b;
            var targets=c.world.getEntitiesByClass(LivingEntity.class,new Box(a,b).expand(width/2),e->SpellCombat.valid(c,e)&&!contacts.contains(e.getUuid())
                &&(e.getBoundingBox().expand(width/2).contains(a)||e.getBoundingBox().expand(width/2).raycast(a,end).isPresent()));
            targets.sort(Comparator.comparingDouble(e->e.squaredDistanceTo(a)));
            for(var target:targets){
                if(contacts.size()>=maximumContacts)break;
                contacts.add(target.getUuid());position[0]=target.getBoundingBox().getCenter();
                if(hit.test(target)){
                    var zone=SpellFields.gravityZone(c,flight.snapshot().gravityZone(),position[0]);
                    SpellCombat.gravityProjectileBonus(c,target,flight.gravityImpactBonus(zone));
                }
            }
            if(contacts.size()>=maximumContacts)return false;position[0]=b;
            if(age%2==0){
                var heading=b.subtract(a).normalize();
                SpellVisuals.send(c,instance,SpellVisualPayload.UPDATE,b,heading.lengthSquared()==0?direction:heading,dimensions,100-age);
            }
            return !stopped&&!frame.get().finalSegment();
        },natural->{SpellVisuals.send(c,instance,SpellVisualPayload.END,position[0],direction,Vec3d.ZERO,0);if(natural&&!discarded[0])finish.accept(position[0]);});
    }
    public static void skyfall(SpellCast c,Vec3d target,double height,Consumer<Vec3d> impact){
        double speed=MagicBalance.CURRENT.projectileSpeedBlocksPerTick();
        int duration=(int)Math.ceil(height/speed);
        var direction=new Vec3d(0,-1,0);
        var dimensions=new Vec3d(c.program.value("radius")*2,height,c.program.value("radius")*2);
        var visualId=UUID.randomUUID();
        var position=new Vec3d[]{target.add(0,height,0)};
        // The landing marker stays up during descent, without replaying the windup.
        SpellVisuals.send(c,c.id,SpellVisualPayload.TELEGRAPH,target,Vec3d.ZERO,dimensions,duration+1);
        SpellVisuals.send(c,visualId,SpellVisualPayload.RELEASE,position[0],direction,dimensions,duration);
        add(c,Kind.PROJECTILE,age->{
            if(!c.world.isChunkLoaded(BlockPos.ofFloored(target)))return false;
            if(age==0)return true;
            var next=target.add(0,Math.max(0,height-age*speed),0);
            var collision=c.world.raycast(new RaycastContext(position[0],next,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,c.owner));
            if(collision.getType()!=HitResult.Type.MISS){
                position[0]=collision.getPos();impact.accept(position[0]);return false;
            }
            position[0]=next;
            if(age>=duration){impact.accept(next);return false;}
            SpellVisuals.send(c,visualId,SpellVisualPayload.UPDATE,next,direction,dimensions,duration-age);
            return true;
        },natural->SpellVisuals.send(c,visualId,SpellVisualPayload.END,position[0],direction,Vec3d.ZERO,0));
    }
    public static void force(SpellCast c,LivingEntity target,Vec3d displacement){force(c,target,displacement,travel->{});}
    public static void force(SpellCast c,LivingEntity target,Vec3d displacement,Consumer<Vec3d> actual){
        final Vec3d[] remaining={displacement};final Vec3d[] travelled={Vec3d.ZERO};
        add(c,Kind.GENERAL,age->{
            if(!target.isAlive()||target.getWorld()!=c.world||age>=20||remaining[0].lengthSquared()<1e-6)return false;
            var step=remaining[0].multiply(Math.min(1,.5/remaining[0].length()));var before=target.getPos();
            target.move(net.minecraft.entity.MovementType.SELF,step);target.velocityModified=true;
            var stepDone=target.getPos().subtract(before);travelled[0]=travelled[0].add(stepDone);
            remaining[0]=remaining[0].subtract(stepDone);return stepDone.lengthSquared()>1e-8;
        },natural->{if(natural&&target.isAlive()&&target.getWorld()==c.world)actual.accept(travelled[0]);});
    }
    public static void tick(){for(var task:new ArrayList<>(ACTIVE)){
        if(task.ended)continue;
        if((task.kind==Kind.ZONE&&!task.cast.ownerPresent())||(task.kind==Kind.SEQUENCE&&(!task.cast.ownerPresent()||task.cast.lifecycle.phase()==CastLifecycle.Phase.CANCELLED))){task.end(false);continue;}
        try{if(!task.update.test((int)(clock(task.cast)-task.born)))task.end(true);}
        catch(RuntimeException error){task.end(false);com.arcanaworld.ArcanaWorld.LOGGER.error("Spell effect stopped safely: {}",task.cast.spec.id(),error);}
    }ACTIVE.removeIf(t->t.ended);}
    public static void cleanup(UUID owner){for(var task:new ArrayList<>(ACTIVE))if(task.cast.owner.getUuid().equals(owner)&&(task.kind==Kind.ZONE||task.kind==Kind.SEQUENCE))task.end(false);}
    public static void stop(){for(var task:new ArrayList<>(ACTIVE))task.end(false);ACTIVE.clear();}
    private static ProjectileFlight.Vector v(Vec3d p){return new ProjectileFlight.Vector(p.x,p.y,p.z);}
    private static Vec3d nativeVector(ProjectileFlight.Vector p){return new Vec3d(p.x(),p.y(),p.z());}
}
