package com.arcanaworld.combat;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;

/** Bounded native queries followed by exact per-shape filtering; no whole-world entity iteration. */
public final class SkillTargets {
    private SkillTargets(){}
    public static List<LivingEntity> oriented(ServerWorld world,OrientedBox volume,int maximum,Predicate<LivingEntity> policy){
        var b=volume.bounds();var bounds=new Box(b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ());
        return select(world,bounds,new Vec3d(volume.centerX(),volume.rearY(),volume.centerZ()),maximum,policy,target->{
            var box=target.getBoundingBox();return volume.intersects(new OrientedBox.Bounds(box.minX,box.minY,box.minZ,box.maxX,box.maxY,box.maxZ));
        });
    }
    public static List<LivingEntity> sphere(ServerWorld world,Vec3d center,double radius,int maximum,Predicate<LivingEntity> policy){
        finite(center);positive(radius);return select(world,new Box(center,center).expand(radius),center,maximum,policy,
            target->target.getBoundingBox().squaredMagnitude(center)<=radius*radius);
    }
    public static List<LivingEntity> cylinder(ServerWorld world,Vec3d bottom,double radius,double height,int maximum,Predicate<LivingEntity> policy){
        finite(bottom);positive(radius);positive(height);
        var bounds=new Box(bottom.x-radius,bottom.y,bottom.z-radius,bottom.x+radius,bottom.y+height,bottom.z+radius);
        return select(world,bounds,bottom.add(0,height/2,0),maximum,policy,target->{
            var box=target.getBoundingBox();double x=Math.clamp(bottom.x,box.minX,box.maxX)-bottom.x,z=Math.clamp(bottom.z,box.minZ,box.maxZ)-bottom.z;
            return box.maxY>=bottom.y&&box.minY<=bottom.y+height&&x*x+z*z<=radius*radius;
        });
    }
    /** Height must come from the skill definition; never silently substitute Spark dimensions. */
    public static List<LivingEntity> cone(ServerWorld world,Vec3d rear,Vec3d horizontalFacing,double range,double fullAngleDegrees,
            double height,int maximum,Predicate<LivingEntity> policy){
        finite(rear);finite(horizontalFacing);positive(range);positive(height);
        if(!Double.isFinite(fullAngleDegrees)||fullAngleDegrees<=0||fullAngleDegrees>180)throw new IllegalArgumentException("Invalid cone angle");
        var direction=new Vec3d(horizontalFacing.x,0,horizontalFacing.z);if(direction.lengthSquared()<1e-12)throw new IllegalArgumentException("Cone needs horizontal direction");
        direction=direction.normalize();final var facing=direction;double half=Math.toRadians(fullAngleDegrees/2);
        var bounds=new Box(rear.x-range,rear.y-height/2,rear.z-range,rear.x+range,rear.y+height/2,rear.z+range);
        return select(world,bounds,rear,maximum,policy,target->{
            var box=target.getBoundingBox();if(box.maxY<bounds.minY||box.minY>bounds.maxY)return false;
            double closestX=Math.clamp(rear.x,box.minX,box.maxX),closestZ=Math.clamp(rear.z,box.minZ,box.maxZ);
            if(inSector(closestX-rear.x,closestZ-rear.z,facing,range,half))return true;
            for(double x:new double[]{box.minX,box.maxX})for(double z:new double[]{box.minZ,box.maxZ})
                if(inSector(x-rear.x,z-rear.z,facing,range,half))return true;
            for(double angle:new double[]{-half,half}){
                double dx=facing.x*Math.cos(angle)-facing.z*Math.sin(angle),dz=facing.x*Math.sin(angle)+facing.z*Math.cos(angle);
                var horizontal=new Box(box.minX,rear.y-.01,box.minZ,box.maxX,rear.y+.01,box.maxZ);
                if(horizontal.contains(rear)||horizontal.raycast(rear,rear.add(dx*range,0,dz*range)).isPresent())return true;
            }
            return false;
        });
    }
    private static boolean inSector(double x,double z,Vec3d facing,double range,double half){
        double length=x*x+z*z;if(length>range*range)return false;if(length==0)return true;
        return (x*facing.x+z*facing.z)/Math.sqrt(length)>=Math.cos(half)-1e-12;
    }
    private static List<LivingEntity> select(ServerWorld world,Box bounds,Vec3d center,int maximum,Predicate<LivingEntity> policy,Predicate<LivingEntity> intersects){
        if(maximum<1||maximum>16)throw new IllegalArgumentException("AoE scan limit must be1..16");
        var targets=world.getEntitiesByClass(LivingEntity.class,bounds,target->target.isAlive()&&!target.isRemoved()&&!target.isSpectator()&&policy.test(target)&&intersects.test(target));
        return nearest(targets,maximum,Comparator.comparingDouble((LivingEntity target)->target.squaredDistanceTo(center)).thenComparing(LivingEntity::getUuid));
    }
    static <T> List<T> nearest(Collection<T> targets,int maximum,Comparator<T> order){
        return targets.stream().filter(NoncombatServiceNpc::canTarget).sorted(order).limit(maximum).toList();
    }
    /** Select the earliest admitted contact; distances come from the caller's terrain-clipped ray. */
    public static <T> Optional<T> firstRayContact(Collection<T> targets,Function<T,Optional<Double>> distance,
            Function<T,UUID> id){
        return targets.stream().filter(NoncombatServiceNpc::canTarget)
            .flatMap(target->distance.apply(target).stream().map(d->Map.entry(target,d)))
            .min(Comparator.<Map.Entry<T,Double>>comparingDouble(Map.Entry::getValue).thenComparing(e->id.apply(e.getKey())))
            .map(Map.Entry::getKey);
    }
    private static void positive(double value){if(!Double.isFinite(value)||value<=0)throw new IllegalArgumentException("Invalid volume dimension");}
    private static void finite(Vec3d value){if(value==null||!Double.isFinite(value.x)||!Double.isFinite(value.y)||!Double.isFinite(value.z))throw new IllegalArgumentException("Invalid targeting vector");}
}
