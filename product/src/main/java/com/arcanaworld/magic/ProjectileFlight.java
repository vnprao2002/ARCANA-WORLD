package com.arcanaworld.magic;

import java.util.*;

/** Straight-flight primitive; serpent transformation, chain and recursive emitters remain distinct executors. */
public final class ProjectileFlight {
    public record Vector(double x,double y,double z){
        public static final Vector ZERO=new Vector(0,0,0);
        public Vector{if(!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(z)||!Double.isFinite(x*x+y*y+z*z))throw new IllegalArgumentException("Invalid flight vector");}
        public double lengthSquared(){return x*x+y*y+z*z;}
        public double length(){return Math.sqrt(lengthSquared());}
        public Vector normalize(){double size=length();return size==0?ZERO:multiply(1/size);}
        public Vector multiply(double value){return new Vector(x*value,y*value,z*value);}
        public Vector add(Vector other){return new Vector(x+other.x,y+other.y,z+other.z);}
        public Vector subtract(Vector other){return new Vector(x-other.x,y-other.y,z-other.z);}
    }
    @FunctionalInterface public interface LoadedChunks{boolean loaded(int chunkX,int chunkZ);}
    public record Snapshot(Vector position,Vector velocity,double remainingRange,int age,UUID gravityZone,boolean ended){
        public Snapshot{finite(position);finite(velocity);if(!Double.isFinite(remainingRange)||remainingRange<0||remainingRange>64||age<0||age>100)throw new IllegalArgumentException("Invalid projectile state");}
    }
    public record Segment(Vector start,Vector end,boolean finalSegment){}
    private Snapshot state;
    public ProjectileFlight(Snapshot state){this.state=Objects.requireNonNull(state);}
    public static ProjectileFlight straight(Vector origin,Vector aim,double range,double allowedSpeedMultiplier){
        finite(origin);finite(aim);
        if(aim.lengthSquared()==0||!Double.isFinite(range)||range<=0||range>64||!Double.isFinite(allowedSpeedMultiplier)||allowedSpeedMultiplier<=0)
            throw new IllegalArgumentException("Invalid projectile launch");
        return new ProjectileFlight(new Snapshot(origin,aim.normalize().multiply(MagicBalance.CURRENT.projectileSpeedBlocksPerTick()*allowedSpeedMultiplier),range,0,null,false));
    }
    public Snapshot snapshot(){return state;}
    /** A friendly gravity zone accelerates once for the entire projectile lifetime. */
    public boolean gravitationalCrossing(UUID zone,Vector center){
        Objects.requireNonNull(zone);finite(center);if(state.ended||state.gravityZone!=null)return false;
        var velocity=state.velocity.multiply(1.25);var toCenter=center.subtract(state.position);
        if(toCenter.lengthSquared()>0)velocity=velocity.add(toCenter.normalize().multiply(MagicBalance.CURRENT.gentlePullBlocksPerTick())).normalize().multiply(velocity.length());
        state=new Snapshot(state.position,velocity,state.remainingRange,state.age,zone,false);return true;
    }
    public double gravityImpactBonus(UUID targetZone){return state.gravityZone!=null&&state.gravityZone.equals(targetZone)?2.5:0;}
    /** Temporal slow scales this frame only; leaving its zone restores the stored flight speed. */
    public Optional<Segment> advance(LoadedChunks chunks,boolean temporalSlow){
        Objects.requireNonNull(chunks);if(state.ended)return Optional.empty();
        var start=state.position;
        if(state.age>=100||state.remainingRange==0){end();return Optional.empty();}
        var delta=state.velocity.multiply(temporalSlow?.50:1);double distance=delta.length();
        if(distance==0){end();return Optional.empty();}
        if(distance>state.remainingRange){delta=delta.multiply(state.remainingRange/distance);distance=state.remainingRange;}
        var destination=start.add(delta);
        if(!loadedSegment(start,destination,chunks)){end();return Optional.empty();}
        int age=state.age+1;double remaining=Math.max(0,state.remainingRange-distance);boolean ended=age>=100||remaining==0;
        state=new Snapshot(destination,state.velocity,remaining,age,state.gravityZone,ended);
        return Optional.of(new Segment(start,destination,ended));
    }
    private void end(){state=new Snapshot(state.position,state.velocity,state.remainingRange,state.age,state.gravityZone,true);}
    /** Visit crossed chunk columns without asking the world to load them. */
    private static boolean loadedSegment(Vector start,Vector end,LoadedChunks chunks){
        int x=(int)Math.floor(start.x/16),z=(int)Math.floor(start.z/16),lastX=(int)Math.floor(end.x/16),lastZ=(int)Math.floor(end.z/16);
        double dx=end.x-start.x,dz=end.z-start.z;int sx=Double.compare(dx,0),sz=Double.compare(dz,0);
        double stepX=dx==0?Double.POSITIVE_INFINITY:16/Math.abs(dx),stepZ=dz==0?Double.POSITIVE_INFINITY:16/Math.abs(dz);
        double nextX=dx==0?Double.POSITIVE_INFINITY:((x+(sx>0?1:0))*16-start.x)/dx;
        double nextZ=dz==0?Double.POSITIVE_INFINITY:((z+(sz>0?1:0))*16-start.z)/dz;
        if(!chunks.loaded(x,z))return false;
        while(x!=lastX||z!=lastZ){
            if(Math.abs(nextX-nextZ)<1e-12){
                if(!chunks.loaded(x+sx,z)||!chunks.loaded(x,z+sz))return false;
                x+=sx;z+=sz;nextX+=stepX;nextZ+=stepZ;
            }else if(nextX<nextZ){x+=sx;nextX+=stepX;}else{z+=sz;nextZ+=stepZ;}
            if(!chunks.loaded(x,z))return false;
        }
        return true;
    }
    private static void finite(Vector value){if(value==null||!Double.isFinite(value.x)||!Double.isFinite(value.y)||!Double.isFinite(value.z)||!Double.isFinite(value.lengthSquared()))throw new IllegalArgumentException("Invalid projectile vector");}
}
