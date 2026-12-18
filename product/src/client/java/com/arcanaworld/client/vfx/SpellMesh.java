package com.arcanaworld.client.vfx;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Faceted, tapered material strokes. Geometry only: no particles, bloom or gameplay state. */
public final class SpellMesh {
    private static boolean detail;
    private SpellMesh(){}
    static void quality(boolean low){detail=!low;}
    static void beam(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,double width,int color,double alpha){
        if(alpha<=0||width<=0||a.squaredDistanceTo(z)<1e-8)return;
        var axis=z.subtract(a).normalize();var across=axis.crossProduct(new Vec3d(0,1,0)).normalize();
        if(across.lengthSquared()==0)across=new Vec3d(1,0,0);
        var up=axis.crossProduct(across);
        // Dim edge, saturated body and a narrow pale ridge give volume without an opaque wash.
        if(detail)band(b,m,a,z,across.multiply(width*1.45),color,alpha*.11);
        band(b,m,a,z,across.multiply(width),shade(color,.72),alpha*.84);
        band(b,m,a,z,up.multiply(width*.72),color,alpha*.70);
        if(detail)band(b,m,a.lerp(z,.06),a.lerp(z,.93),across.multiply(width*.23),tint(color,.60),alpha*.88);
    }
    private static void band(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,Vec3d offset,int color,double alpha){
        var tip=offset.multiply(.58);
        kite(b,m,a.subtract(offset),z.subtract(tip),z.add(tip),a.add(offset),color,alpha);
    }
    static int tint(int color,double white){
        int r=color>>16&255,g=color>>8&255,b=color&255;
        return ((int)(r+(255-r)*white)<<16)|((int)(g+(255-g)*white)<<8)|(int)(b+(255-b)*white);
    }
    private static int shade(int color,double factor){return ((int)((color>>16&255)*factor)<<16)|((int)((color>>8&255)*factor)<<8)|(int)((color&255)*factor);}
    public static void kite(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,Vec3d c,Vec3d d,int color,double alpha){
        int opacity=Math.clamp((int)alpha,0,255);
        for(var v:new Vec3d[]{a,z,c,d})b.vertex(m,(float)v.x,(float)v.y,(float)v.z).color(color>>16&255,color>>8&255,color&255,opacity);
    }
}
