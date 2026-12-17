package com.arcanaworld.magic;

import com.arcanaworld.network.SpellVisualPayload;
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
            while(next[0]<count&&age>=next[0]*spacing)emission.accept(next[0]++);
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
        SpellVisuals.send(c,instance,SpellVisualPayload.RELEASE,start,direction,new Vec3d(width,width,range),100);
        add(c,Kind.PROJECTILE,age->{
            SpellFields.gravity(c,flight,position[0]);
            var frame=flight.advance((x,z)->c.world.isChunkLoaded(new BlockPos(x<<4,0,z<<4)),SpellFields.temporal(c,position[0]));
            if(frame.isEmpty())return false;var a=nativeVector(frame.get().start());var b=nativeVector(frame.get().end());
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
            if(age%2==0)SpellVisuals.send(c,instance,SpellVisualPayload.UPDATE,b,direction,new Vec3d(width,width,range),100-age);
            return !stopped&&!frame.get().finalSegment();
        },natural->{SpellVisuals.send(c,instance,SpellVisualPayload.END,position[0],direction,Vec3d.ZERO,0);if(natural)finish.accept(position[0]);});
    }
    public static void force(SpellCast c,LivingEntity target,Vec3d displacement){
        final Vec3d[] remaining={displacement};add(c,Kind.GENERAL,age->{
            if(!target.isAlive()||target.getWorld()!=c.world||age>=20||remaining[0].lengthSquared()<1e-6)return false;
            var step=remaining[0].multiply(Math.min(1,.5/remaining[0].length()));var before=target.getPos();
            target.move(net.minecraft.entity.MovementType.SELF,step);target.velocityModified=true;
            remaining[0]=remaining[0].subtract(target.getPos().subtract(before));return target.getPos().squaredDistanceTo(before)>1e-8;
        },natural->{});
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
