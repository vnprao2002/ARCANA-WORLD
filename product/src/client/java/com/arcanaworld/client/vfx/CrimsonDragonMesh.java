package com.arcanaworld.client.vfx;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Authored flight mesh for Huyết Long Bộc Phát; not a hitbox or a gameplay entity. */
final class CrimsonDragonMesh {
    private static final int CRIMSON=0xb53c50, RUBY=0x84243b, WINE=0x55223b, COAL=0x311827;
    private static final int RIDGE=0xda6d6f, HORN=0xdca77d, EYE=0xffce82;

    private CrimsonDragonMesh(){}

    static void draw(BufferBuilder b,Matrix4f m,Vec3d anchor,Vec3d f,Vec3d side,double width,double age,double alpha,boolean low){
        var up=side.crossProduct(f).normalize();
        if(up.lengthSquared()<1e-6)return;
        if(up.y<0)up=up.negate();
        double scale=Math.clamp(width/4.5,.64,1);
        boolean rearView=anchor.dotProduct(f)>0;
        // Back-to-front along the flight axis for the shared translucent pass.
        if(rearView)head(b,m,anchor,f,side,up,scale,age,alpha,low);
        int slices=low?5:7;
        for(int j=0;j<slices;j++){
            int i=rearView?j:slices-j-1;
            double u=i/(double)(slices-1);
            double h=.39*(1-u)+.075;
            double wave=(.04+.49*u)*Math.sin(age*.42-6.2*u);
            double heave=(.02+.19*u)*Math.sin(age*.33-5*u);
            double z=-.81-3.37*u;
            double halfLength=1.96/(slices-1)+.04*(1-u);
            var spine=place(anchor,f,side,up,scale,wave,-.06+heave,z);
            box(b,m,spine,f,side,up,h*scale,.70*h*scale,halfLength*scale,i%2==0?RUBY:WINE,alpha*(1-.29*u));
            if(!low||i%2==0){
                var crest=spine.add(up.multiply((h*.71+.09)*scale));
                box(b,m,crest,f,side,up,.29*h*scale,.10*(1-.78*u)*scale,halfLength*.43*scale,
                    i<2?RIDGE:CRIMSON,alpha*(1-.27*u));
            }
        }
        if(!rearView)head(b,m,anchor,f,side,up,scale,age,alpha,low);
    }

    private static void head(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d f,Vec3d s,Vec3d u,double k,double age,double alpha,boolean low){
        piece(b,m,a,f,s,u,k,0,.15,-.28,.55,.39,.43,RUBY,alpha);
        piece(b,m,a,f,s,u,k,0,.12,.30,.42,.23,.35,CRIMSON,alpha);
        // Mouth slit is open; the lower jaw pivots visually without changing the sweep origin.
        double jaw=.23+.045*Math.sin(age*.50);
        piece(b,m,a,f,s,u,k,0,-jaw,.30,.39,.082,.35,WINE,alpha);
        piece(b,m,a,f,s,u,k,0,.38,.16,.32,.10,.37,RIDGE,alpha);
        for(int sign=-1;sign<=1;sign+=2){
            piece(b,m,a,f,s,u,k,.47*sign,.02,-.20,.13,.19,.30,COAL,alpha);
            // Recessed eyes, pale fangs, and short rear-facing stepped horns.
            piece(b,m,a,f,s,u,k,.548*sign,.28,-.065,.033,.122,.18,COAL,alpha);
            piece(b,m,a,f,s,u,k,.577*sign,.27,-.045,.026,.055,.106,EYE,alpha);
            piece(b,m,a,f,s,u,k,.204*sign,.19,.639,.060,.034,.021,WINE,alpha);
            piece(b,m,a,f,s,u,k,.28*sign,-.108,.49,.045,.081,.047,HORN,alpha);
            piece(b,m,a,f,s,u,k,.38*sign,.51,-.48,.107,.15,.124,WINE,alpha);
            piece(b,m,a,f,s,u,k,.42*sign,.64,-.62,.084,.095,.137,HORN,alpha);
            if(!low)piece(b,m,a,f,s,u,k,.46*sign,.722,-.76,.067,.068,.101,HORN,alpha);
        }
    }

    private static void piece(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d f,Vec3d s,Vec3d u,double k,
                              double x,double y,double z,double w,double h,double l,int rgb,double alpha){
        box(b,m,place(a,f,s,u,k,x,y,z),f,s,u,w*k,h*k,l*k,rgb,alpha);
    }

    private static Vec3d place(Vec3d a,Vec3d f,Vec3d s,Vec3d u,double k,double x,double y,double z){
        return a.add(s.multiply(x*k)).add(u.multiply(y*k)).add(f.multiply(z*k));
    }

    private static void box(BufferBuilder b,Matrix4f m,Vec3d c,Vec3d f,Vec3d s,Vec3d u,double w,double h,double l,int rgb,double a){
        // Coordinates are already relative to the camera. Fade oversized close pieces in either view.
        double alpha=a*Math.clamp((c.lengthSquared()-.40)/3.6,.18,1);
        if(alpha<1)return;
        double eyeX=-c.dotProduct(s),eyeY=-c.dotProduct(u),eyeZ=-c.dotProduct(f);
        var dx=s.multiply(w);var dy=u.multiply(h);var dz=f.multiply(l);
        // Only the outward faces visible to the viewer; back faces do not wash through the palette.
        if(eyeX>w)face(b,m,c.add(dx),dy,dz,rgb,alpha);
        else if(eyeX<-w)face(b,m,c.subtract(dx),dy,dz,rgb,alpha);
        if(eyeY>h)face(b,m,c.add(dy),dx,dz,SpellMesh.tint(rgb,.19),alpha);
        else if(eyeY<-h)face(b,m,c.subtract(dy),dx,dz,darken(rgb,.62),alpha);
        if(eyeZ>l)face(b,m,c.add(dz),dx,dy,SpellMesh.tint(rgb,.075),alpha);
        else if(eyeZ<-l)face(b,m,c.subtract(dz),dx,dy,darken(rgb,.79),alpha);
    }

    private static int darken(int c,double factor){
        return ((int)((c>>16&255)*factor)<<16)|((int)((c>>8&255)*factor)<<8)|(int)((c&255)*factor);
    }

    private static void face(BufferBuilder b,Matrix4f m,Vec3d center,Vec3d x,Vec3d y,int rgb,double alpha){
        SpellMesh.kite(b,m,center.subtract(x).subtract(y),center.add(x).subtract(y),
            center.add(x).add(y),center.subtract(x).add(y),rgb,alpha);
    }
}
