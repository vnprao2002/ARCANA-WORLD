package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import static com.arcanaworld.network.SpellVisualPayload.*;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Metal's facets and Poison's organic silhouettes never add local hit or status state. */
final class MetalPoisonArt {
    private static final double TAU = Math.PI * 2;
    private static final int STEEL = 0x73839d, SILVER = 0xd1e4ec, EDGE = 0xf3f7e8, BRONZE = 0xd8a778;
    private static final int MOSS = 0x669749, CITRINE = 0xc1d86e, ACID = 0x9cc442, PURPLE = 0x807483, RIND = 0x4c6539;
    private static final Vec3d UP = new Vec3d(0, 1, 0);

    private MetalPoisonArt() {}

    static void draw(BufferBuilder b, Matrix4f m, String id, byte phase, boolean child, Vec3d at,
                     Vec3d forward, Vec3d side, Vec3d d, double age, double t, double alpha, boolean low) {
        if (phase == END || alpha <= 0) return;
        switch (id) {
            case "metal_shrapnel_needle" -> shrapnel(b,m,at,forward,side,phase,child,age,t,alpha);
            case "metal_magnetic_grasp" -> magnetic(b,m,at,forward,side,d,phase,child,age,t,alpha,low);
            case "metal_sword_storm" -> storm(b,m,at,d,phase,child,age,t,alpha,low);
            case "metal_colossus_aegis" -> aegis(b,m,at,forward,side,d,phase,child,t,alpha,low);
            case "poison_acid_spit" -> acid(b,m,at,forward,side,d,phase,child,age,t,alpha,low);
            case "poison_miasma_veil" -> veil(b,m,at,d,phase,child,age,t,alpha,low);
            case "poison_epidemic_burst" -> epidemic(b,m,at,forward,side,d,phase,child,age,t,alpha,low);
            case "poison_plague_deluge" -> deluge(b,m,at,d,phase,child,age,t,alpha,low);
            default -> { }
        }
    }

    private static void shrapnel(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d side,
                                 byte phase, boolean child, double age, double t, double a) {
        if (phase == IMPACT) {
            // The spark points along the piercing line. It doesn't imply an explosion or armor failure.
            for (int i=-1;i<=1;i++) {
                var tip=p.add(f.multiply(.25+.43*t)).add(side.multiply(i*(.13+.16*t))).add(0,.06*t,0);
                beam(b,m,p.subtract(f.multiply(.17)),tip,.016,BRONZE,a*(1-t));
            }
            return;
        }
        if (!child && phase != TELEGRAPH) return;
        var point=phase==TELEGRAPH?p.add(f.multiply(.37)).add(0,-.24,0):p;
        var wing=side.multiply(Math.cos(age*.22)).add(UP.multiply(Math.sin(age*.22)*.32));
        var tip=point.add(f.multiply(.59)); var tail=point.subtract(f.multiply(.46));
        var l=point.add(wing.multiply(.14)); var r=point.subtract(wing.multiply(.14));
        var ridge=point.add(0,.045,0);
        kite(b,m,tip,l,tail,ridge,STEEL,a);
        kite(b,m,tip,ridge,tail,r,SILVER,a);
        beam(b,m,tip,r,.018,EDGE,a);
        for (int i=0;i<2;i++) {
            var tooth=point.subtract(f.multiply(.15+.17*i));
            kite(b,m,tooth.add(wing.multiply(.13)),tooth.add(f.multiply(.105)).add(wing.multiply(.22)),
                 tooth.subtract(f.multiply(.12)).add(wing.multiply(.10)),tooth.subtract(f.multiply(.12)).add(wing.multiply(.10)),STEEL,a*.8);
        }
        if (child) beam(b,m,tail,tail.subtract(f.multiply(.52)),.012,BRONZE,a*.59);
    }

    private static void magnetic(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d side, Vec3d d,
                                 byte phase, boolean child, double age, double t, double a, boolean low) {
        if (phase==IMPACT) return; // A confirmed hit alone is not a confirmed bind.
        if (child) {
            if (d.z>0 || phase==TELEGRAPH) return;
            double r=Math.max(.25,d.x*.60), y=-Math.max(.13,d.y*.33);
            for (int sign : new int[]{-1,1}) {
                var heel=p.add(0,y,0).add(side.multiply(sign*r));
                var arm=heel.add(f.multiply(.26));
                var clip=arm.add(side.multiply(-sign*.14)).add(0,.12,0);
                beam(b,m,heel,arm,.048,STEEL,a);
                beam(b,m,arm,clip,.043,SILVER,a);
            }
            return;
        }
        double half=Math.toRadians(d.x>=20?d.x:60)*.5;
        double range=d.z>0?d.z:10;
        int lines=low?3:5, divisions=low?6:11;
        double y=-Math.max(.35,Math.min(.83,d.y*.28));
        for(int i=0;i<lines;i++){
            double bend=half*(i*2.0/(lines-1)-1);
            Vec3d prev=null;
            for(int j=0;j<=divisions;j++){
                double u=.11+.89*j/divisions;
                double ang=bend*Math.pow(u,1.25);
                var point=p.add(f.multiply(range*u*Math.cos(ang))).add(side.multiply(range*u*Math.sin(ang)))
                    .add(0,y+(phase==TELEGRAPH?.06:.29)*Math.sin(u*Math.PI),0);
                if(prev!=null){
                    double pulse=phase==TELEGRAPH?.36:.48+.33*Math.sin(u*12+age*.87+i*.57);
                    beam(b,m,prev,point,.028,i==lines/2?BRONZE:SILVER,a*pulse);
                    if(!low&&phase==RELEASE&&j%3==0)beam(b,m,point,point.subtract(f.multiply(.14)).add(0,.09,0),.039,STEEL,a*.72);
                }
                prev=point;
            }
        }
    }

    private static void storm(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d d, byte phase, boolean child,
                              double age, double t, double a, boolean low) {
        if (phase==IMPACT) return;
        double r=Math.max(.7,d.x*.5);
        if (child) {
            if(phase!=RELEASE || d.y>0)return;
            for(int i=0;i<(low?3:6);i++){
                double theta=i*TAU/(low?3:6);
                var start=ring(p,theta,r*(.66+.24*t),.07);
                var last=ring(p,theta+.27,r*(.70+.27*t),.26);
                beam(b,m,start,last,.044,EDGE,a*(1-t));
            }
            return;
        }
        if(phase==TELEGRAPH){
            for(int i=0;i<4;i++){
                double ang=i*TAU/4;
                beam(b,m,ring(p,ang,r,.06),ring(p,ang+.12,r*.89,.08),.031,STEEL,a*.72);
            }
            return;
        }
        int blades=low?5:9;
        double descent=Math.min(1,(1-t)*8);
        for(int i=0;i<blades;i++){
            double ang=i*TAU/blades+age*.136;
            double y=.30+(.4+.70*Math.sin(ang))*descent;
            var mid=ring(p,ang,r*.83,y);
            var tangent=new Vec3d(-Math.sin(ang),0,Math.cos(ang));
            var across=new Vec3d(Math.cos(ang),0,Math.sin(ang));
            var top=mid.add(tangent.multiply(i%3==1?.75:.55)).add(0,.34*descent,0);
            var tail=mid.subtract(tangent.multiply(i%3==2?.57:.40)).add(0,-.18,0);
            var edge=mid.add(across.multiply(i%3==0?.19:.13));
            kite(b,m,tail,mid.subtract(across.multiply(.09)),top,edge,STEEL,a);
            beam(b,m,top,edge,.028,SILVER,a*.94);
            beam(b,m,tail.subtract(across.multiply(.17)),tail.add(across.multiply(.19)),.026,BRONZE,a);
            if(!low)beam(b,m,mid,ring(p,ang-.23,r*.81,y-.09),.023,EDGE,a*.39);
        }
    }

    private static void aegis(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d side, Vec3d d, byte phase,
                              boolean child, double t, double a, boolean low) {
        if(phase==IMPACT)return;
        if(child){
            if(d.z>0||phase==TELEGRAPH)return;
            double radius=Math.max(.47,d.x*.71),h=Math.max(.29,d.y*.39);
            for(int i=-1;i<=1;i++){
                var center=p.add(f.multiply(.27-.14*Math.abs(i))).add(side.multiply(i*radius*.73));
                var upL=center.add(side.multiply(-.15)).add(0,h,0);
                var upR=center.add(side.multiply(.15)).add(0,h,0);
                var down=center.add(0,-h*.83,0);
                var edge=center.add(f.multiply(.16));
                kite(b,m,upL,upR,down,edge,STEEL,a*.43);
                beam(b,m,upL,upR,.030,BRONZE,a*.81);
                beam(b,m,upR,down,.021,SILVER,a*.65);
            }
            return;
        }
        double half=Math.toRadians(d.x>=20?d.x:43.6028189727)*.5;
        double range=d.z>0?d.z:10;
        int stone=low?6:10;
        for(int i=0;i<stone;i++){
            double u=i/(double)stone,v=(i+.80)/stone;
            double ang=(u*2-1)*half, next=(v*2-1)*half;
            double r=phase==TELEGRAPH?range:range*(.25+.75*Math.min(1,2.2*t));
            var q=sector(p,f,side,ang,r,-.68);
            var s=sector(p,f,side,next,r,-.68);
            if(phase==TELEGRAPH)beam(b,m,q,s,.046,BRONZE,a*.65);
            else {
                var front=q.add(0,.36+Math.sin(t*Math.PI)*.65,0);
                var lip=s.add(0,.33+Math.sin(t*Math.PI)*.57,0);
                kite(b,m,q,front,lip,s,STEEL,a*.41);
                beam(b,m,front,lip,.049,SILVER,a*(1-.68*t));
            }
        }
    }

    private static void acid(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d side, Vec3d d, byte phase,
                             boolean child, double age, double t, double a, boolean low) {
        if(phase==IMPACT){
            // The main impact is the projectile's physical burst. Target impacts remain small, local spatters.
            double r=child?.39:Math.max(.4,d.x*.5);
            for(int i=0;i<(low?5:9);i++){
                double ang=i*2.399963;
                var tip=ring(p,ang,r*(.12+.87*t),Math.sin(Math.PI*t)*.27);
                var tail=ring(p,ang+.07,r*(.12+.64*t),.045);
                var l=tip.add(side.multiply(.045));var rgt=tip.subtract(side.multiply(.045));
                kite(b,m,tail,l,tip.add(0,.052,0),rgt,ACID,a*(1-t));
                if(!low&&i%2==0)beam(b,m,tip,tip.add(0,.065,0),.029,CITRINE,a*(1-t));
            }
            return;
        }
        if(!child&&phase!=TELEGRAPH)return;
        var mid=phase==TELEGRAPH?p.add(f.multiply(.39)).add(0,-.22,0):p;
        double jiggle=Math.sin(age*.54),w=.14+jiggle*.025;
        glob(b,m,mid,side,f,w,.20,.35,ACID,CITRINE,a*.97);
        var residue=mid.subtract(f.multiply(.36+jiggle*.09)).add(0,-.085,0);
        beam(b,m,mid.subtract(f.multiply(.12)),residue,.034,MOSS,a*.56);
        if(!low)glob(b,m,residue.subtract(f.multiply(.09)),side,f,.053,.066,.095,RIND,ACID,a*.55);
    }

    private static void veil(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d d, byte phase,
                             boolean child, double age, double t, double a, boolean low) {
        if(child||phase==IMPACT)return;
        double r=Math.max(.6,d.x*.5);
        int n=low?11:18;
        for(int i=0;i<n;i++){
            double theta=i*TAU/n;
            double edge=r*(.92+.022*Math.sin(theta*5+age*.08));
            // Split, low outline instead of a screen-filling or occlusion-free fog wall.
            beam(b,m,ring(p,theta,edge,-.25),ring(p,theta+.19,edge,-.24),.037,MOSS,a*(phase==TELEGRAPH?.34:.61));
            if(phase==TELEGRAPH)continue;
            var mid=ring(p,theta+age*.018,r*(.64+.15*Math.sin(i*1.72)),.41+.20*Math.sin(age*.11+i));
            var l=ring(p,theta-.16,r*.74,.57);
            var rgt=ring(p,theta+.14,r*.86,.40);
            kite(b,m,l,mid.add(0,.34,0),rgt,mid.subtract(0,.17,0),i%2==0?MOSS:PURPLE,a*.18);
            if(!low&&i%3==0) {
                var dot=ring(p,theta+age*.023,r*.72,1.13+.27*Math.sin(i+age*.21));
                beam(b,m,dot,dot.add(.012,.065,0),.034,CITRINE,a*.36);
            }
        }
    }

    private static void epidemic(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d side, Vec3d d, byte phase,
                                 boolean child, double age, double t, double a, boolean low) {
        if(phase==TELEGRAPH&&!child){
            var center=p.add(f.multiply(.42)).add(0,-.23,0);
            for(int i=-1;i<=1;i++){
                var dot=center.add(side.multiply(i*.10)).add(0,i==0?.07:0,0);
                glob(b,m,dot,side,f,.052,.067,.061,MOSS,CITRINE,a*.64);
            }
            return;
        }
        if(phase==IMPACT){
            if(child)return; // A damaged target is not necessarily marked. Never infer the mark or spread from this.
            double radius=Math.max(.8,d.x*.5);
            for(int i=0;i<(low?7:12);i++){
                double theta=i*TAU/(low?7:12),reach=radius*(.26+.66*t);
                var l=ring(p,theta-.12,reach,.12);
                var rgt=ring(p,theta+.09,reach,.16);
                var crest=ring(p,theta,reach*.86,.48*Math.sin(Math.PI*t));
                kite(b,m,l,crest,rgt,rgt,ACID,a*(1-t));
                beam(b,m,crest,ring(p,theta+.04,reach*.68,.22),.025,PURPLE,a*(1-t));
            }
            return;
        }
        if(!child||d.z>0)return;
        double radius=Math.max(.24,d.x*.56);
        for(int i=0;i<3;i++){
            double theta=i*TAU/3;
            var dot=ring(p,theta,radius,.15+.10*i+.045*Math.sin(age*.17+i));
            glob(b,m,dot,side,f,.082,.097,.10,MOSS,CITRINE,a*.74);
        }
    }

    private static void deluge(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d d, byte phase,
                               boolean child, double age, double t, double a, boolean low) {
        if(child||phase==IMPACT)return;
        double r=Math.max(.8,d.x*.5), height=Math.max(1,d.y), base=-1, roof=base+height;
        int sectors=low?9:15;
        for(int i=0;i<sectors;i++){
            double theta=i*TAU/sectors;
            var l=ring(p,theta,r,base+.10);var rgt=ring(p,theta+.28,r,base+.10);
            beam(b,m,l,rgt,.044,ACID,a*(phase==TELEGRAPH?.45:.66));
            if(phase==TELEGRAPH){
                if(i%3==0)beam(b,m,l,ring(p,theta,r,base+.65),.037,CITRINE,a*.59);
                continue;
            }
            var awning=ring(p,theta,r*.91,roof);
            var notch=ring(p,theta+.12,r*.78,roof+.09);
            var lip=ring(p,theta+.30,r*.92,roof);
            var tile=ring(p,theta+.19,r*.68,roof+.15);
            kite(b,m,awning,notch,lip,tile,i%2==0?MOSS:PURPLE,a*.23);
            beam(b,m,awning,notch,.046,RIND,a*.75);beam(b,m,notch,lip,.049,MOSS,a*.78);
        }
        if(phase==TELEGRAPH)return;
        for(int i=0;i<(low?13:29);i++){
            double cycle=(age*.202+i*.631)%1;
            double theta=i*2.399963;
            double u=(i*.6180339+.34)%1;
            double radial=r*Math.sqrt(u)*.93;
            var tip=ring(p,theta,radial,roof-cycle*(height-.04));
            var tail=tip.add(-.15,Math.min(.86,cycle*height),.04);
            beam(b,m,tip,tail,.029,i%3==0?CITRINE:ACID,a*.62*Math.min(1,(1-cycle)*7));
            if(!low&&cycle>.84){
                var stain=ring(p,theta,radial,base+.08);
                beam(b,m,stain,stain.add(.14,.018,.12),.029,CITRINE,a*.42*(1-cycle)*6);
            }
        }
    }

    private static void glob(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d side, Vec3d f, double w,double h,double len,
                             int dark,int light,double a){
        var nose=p.add(f.multiply(len*.59));var tail=p.subtract(f.multiply(len*.41));
        var left=p.subtract(side.multiply(w));var right=p.add(side.multiply(w));var top=p.add(0,h,0);var low=p.add(0,-h*.57,0);
        kite(b,m,nose,left,tail,top,dark,a);kite(b,m,nose,top,tail,right,light,a*.85);
        kite(b,m,nose,right,tail,low,dark,a*.69);kite(b,m,nose,low,tail,left,dark,a*.76);
    }
    private static Vec3d ring(Vec3d p,double theta,double r,double y){return p.add(Math.cos(theta)*r,y,Math.sin(theta)*r);}
    private static Vec3d sector(Vec3d p,Vec3d f,Vec3d side,double angle,double range,double y){
        return p.add(f.multiply(range*Math.cos(angle))).add(side.multiply(range*Math.sin(angle))).add(0,y,0);
    }
}
