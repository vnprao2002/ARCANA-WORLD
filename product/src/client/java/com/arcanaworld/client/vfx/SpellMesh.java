package com.arcanaworld.client.vfx;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Small primitive helper shared by authored procedural silhouettes. */
final class SpellMesh {
    private SpellMesh(){}
    static void beam(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,double width,int color,double alpha){
        if(alpha<=0||a.squaredDistanceTo(z)<1e-8)return;
        var axis=z.subtract(a).normalize();var across=axis.crossProduct(new Vec3d(0,1,0)).normalize();
        if(across.lengthSquared()==0)across=new Vec3d(1,0,0);
        band(b,m,a,z,across.multiply(width),color,alpha);
        band(b,m,a,z,axis.crossProduct(across).multiply(width),color,alpha);
    }
    private static void band(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,Vec3d offset,int color,double alpha){
        kite(b,m,a.subtract(offset),z.subtract(offset),z.add(offset),a.add(offset),color,alpha);
    }
    static void kite(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,Vec3d c,Vec3d d,int color,double alpha){
        for(var v:new Vec3d[]{a,z,c,d})b.vertex(m,(float)v.x,(float)v.y,(float)v.z).color(color>>16&255,color>>8&255,color&255,Math.clamp((int)alpha,0,255));
    }
}
