package com.arcanaworld.client.vfx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import static com.arcanaworld.client.vfx.SpellMesh.beam;
import static com.arcanaworld.client.vfx.SpellMesh.kite;

/** Client-only Continental Fracture art. None of these pieces places a block or represents a new hit. */
final class EarthRuptureMesh {
    private static final int DARK=0x493738, ROCK=0x75645c, FACE=0x9a8168, LIP=0xc5a47a;
    record Fault(Vec3d inner,Vec3d bend,Vec3d outer,Vec3d fork,Vec3d chipped,double angle){}
    private EarthRuptureMesh(){}
    static List<Fault> sample(ClientWorld world,Vec3d center,double radius){
        if(world==null)return List.of();
        var result=new ArrayList<Fault>();
        for(int i=0;i<10;i++){
            double angle=i*Math.TAU/10+(i%3-1)*.052;
            var inner=surface(world,radial(center,angle-.045,radius*.14,0));
            var bend=surface(world,radial(center,angle+.11,radius*(.39+.027*(i%3)),0));
            var outer=surface(world,radial(center,angle-.04,radius*.89,0));
            var fork=surface(world,radial(center,angle+.23,radius*.70,0));
            var chip=surface(world,radial(center,angle+.05,radius*.65,0));
            result.add(new Fault(inner,bend,outer,fork,chip,angle));
        }
        return List.copyOf(result);
    }
    private static Vec3d surface(ClientWorld world,Vec3d pos){
        var cell=BlockPos.ofFloored(pos);
        if(!world.getChunkManager().isChunkLoaded(cell.getX()>>4,cell.getZ()>>4))return null;
        for(int n=0;n<=3;n++){
            var at=cell.down(n);
            if(at.getY()<world.getBottomY())break;
            var shape=world.getBlockState(at).getCollisionShape(world,at);
            if(shape.isEmpty())continue;
            double y=at.getY()+shape.getMax(Direction.Axis.Y);
            if(y<=pos.y+.22)return new Vec3d(pos.x,y+.035,pos.z);
        }
        return null;
    }
    static void draw(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d eye,double radius,List<Fault> faults,
                     boolean aim,double t,double a,boolean low){
        if(aim){
            int steps=low?18:30;
            for(int i=0;i<steps;i++){
                double angle=i*Math.TAU/steps;
                var center=at.add(0,-.78,0);
                beam(b,m,radial(center,angle,radius,0),radial(center,angle+.045,radius,0),.022,LIP,a);
            }
            return;
        }
        for(int i=0;i<faults.size();i+=low?2:1){
            var fault=faults.get(i);
            double front=Math.clamp((t-i%3*.016)*2.65,0,1);
            segment(b,m,eye,fault.inner,fault.bend,Math.min(1,front*2.05),a);
            if(front>.46)segment(b,m,eye,fault.bend,fault.outer,Math.min(1,(front-.46)*1.86),a*.85);
            if(!low&&front>.56)segment(b,m,eye,fault.bend,fault.fork,Math.min(1,(front-.56)*2.28),a*.58);
            if(fault.chipped==null)continue;
            var base=fault.chipped.subtract(eye);
            double view=Math.clamp((Math.hypot(base.x,base.z)-1.25)/2.9,0,1);
            double pulse=Math.sin(Math.PI*Math.clamp((t-i%3*.028)*1.40,0,1));
            if(view<=0||pulse<=.03)continue;
            var f=new Vec3d(Math.cos(fault.angle),0,Math.sin(fault.angle));
            var side=new Vec3d(-f.z,0,f.x);
            double scale=.59+.13*(i%3);
            plate(b,m,base,f,side,scale,.64*pulse,a*view*.87);
            if(!low){
                var split=base.subtract(f.multiply(.31)).add(side.multiply(i%2==0?.49:-.49)).add(0,.12*pulse,0);
                plate(b,m,split,f,side,scale*.43,.32*pulse,a*view*.66);
            }
        }
    }
    private static void segment(BufferBuilder b,Matrix4f m,Vec3d eye,Vec3d from,Vec3d to,double t,double alpha){
        if(from==null||to==null||Math.abs(from.y-to.y)>.56||t<=0)return;
        var src=from.subtract(eye);var end=from.lerp(to,t).subtract(eye);
        var axis=end.subtract(src).normalize();
        var side=new Vec3d(-axis.z,0,axis.x).normalize();
        var elbow=src.lerp(end,.56).add(side.multiply(.095));
        flatStroke(b,m,src,elbow,.057,DARK,alpha*.86);
        flatStroke(b,m,elbow,end,.044,DARK,alpha*.81);
        var rim=side.multiply(.033).add(0,.012,0);
        flatStroke(b,m,src.add(rim),elbow.add(rim),.018,LIP,alpha*.88);
        flatStroke(b,m,elbow.add(rim),end.add(rim),.012,FACE,alpha*.68);
    }
    private static void plate(BufferBuilder b,Matrix4f m,Vec3d p,Vec3d f,Vec3d side,double width,double h,double a){
        // An asymmetrical, bevelled slate wedge with a visible fault line, not a glowing column.
        var a0=p.add(f.multiply(-width*.52)).add(side.multiply(-width*.56));
        var a1=p.add(f.multiply(width*.61)).add(side.multiply(-width*.44));
        var a2=p.add(f.multiply(width*.45)).add(side.multiply(width*.55));
        var a3=p.add(f.multiply(-width*.62)).add(side.multiply(width*.34));
        var z0=a0.lerp(p,.14).add(0,h*.77,0);
        var z1=a1.lerp(p,.20).add(0,h,0);
        var z2=a2.lerp(p,.29).add(0,h*.83,0);
        var z3=a3.lerp(p,.07).add(0,h*.53,0);
        kite(b,m,a0,a1,z1,z0,ROCK,a);
        kite(b,m,a1,a2,z2,z1,FACE,a);
        kite(b,m,a2,a3,z3,z2,ROCK,a);
        kite(b,m,a3,a0,z0,z3,DARK,a);
        var creaseA=z0.lerp(z1,.43);
        var creaseB=z3.lerp(z2,.59);
        kite(b,m,z0,creaseA,creaseB,z3,FACE,a);
        kite(b,m,creaseA,z1,z2,creaseB,LIP,a*.89);
        flatStroke(b,m,creaseA.add(0,.012,0),creaseB.add(0,.012,0),.022,DARK,a*.88);
    }
    private static void flatStroke(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,double width,int color,double alpha){
        var d=z.subtract(a);
        var side=new Vec3d(-d.z,0,d.x).normalize().multiply(width);
        kite(b,m,a.subtract(side),z.subtract(side),z.add(side),a.add(side),color,alpha);
    }
    private static Vec3d radial(Vec3d center,double angle,double r,double y){
        return center.add(Math.cos(angle)*r,y,Math.sin(angle)*r);
    }
}
