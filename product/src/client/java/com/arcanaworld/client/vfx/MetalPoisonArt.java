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
            // The primary event is the physical projectile burst; child events are confirmed target contacts.
            double radius=child?.38:d.x*.5;
            if(radius>0)acidSplash(b,m,p,radius,t,a,low,child);
            return;
        }
        if(!child&&phase!=TELEGRAPH)return;
        var mid=phase==TELEGRAPH?p.add(f.multiply(.39)).add(0,-.22,0):p;
        double wobble=Math.sin(age*.54), width=.115+wobble*.026;
        var up=f.crossProduct(side).normalize();
        if(up.lengthSquared()==0)up=UP;
        var nose=mid.add(f.multiply(.245));var shoulder=mid.add(f.multiply(.09));
        var tail=mid.subtract(f.multiply(.36));
        var down=shoulder.subtract(up.multiply(width*.91));
        var crest=shoulder.add(up.multiply(width*.96));
        var left=shoulder.subtract(side.multiply(width));var right=shoulder.add(side.multiply(width));
        kite(b,m,nose,crest,tail,left,CITRINE,a*.89);
        kite(b,m,nose,right,tail,crest,ACID,a*.95);
        kite(b,m,nose,down,tail,right,RIND,a*.90);
        kite(b,m,nose,left,tail,down,MOSS,a*.78);
        if(!low)beam(b,m,crest.lerp(nose,.20),nose,.018,0xf0ef9b,a*.81);
        if(child){
            var end=tail.subtract(f.multiply(.26)).subtract(up.multiply(.055));
            beam(b,m,tail,end,.021,MOSS,a*.65);
            if(!low)glob(b,m,end,side,f,.043,.053,.081,RIND,CITRINE,a*.64);
        }
    }

    private static void acidSplash(BufferBuilder b,Matrix4f m,Vec3d p,double radius,double t,double a,boolean low,boolean local){
        int count=local?6:12;
        double expand=1-(1-t)*(1-t), fade=(1-t)*(1-t);
        for(int i=0;i<count;i+=low?2:1){
            double angle=i*Math.TAU/count;
            double reach=radius*(.16+expand*(.53+.21*(i%3)/2));
            double height=(local?.12:.30)*Math.sin(Math.PI*expand)*(1+i%3*.13);
            var base=ring(p,angle,reach*.67,.013);
            var tip=ring(p,angle,reach,height);
            var l=ring(p,angle-.14,reach*.82,height*.63);
            var r=ring(p,angle+.14,reach*.83,height*.57);
            kite(b,m,base,l,tip,r,i%3==0?CITRINE:ACID,a*fade*.88);
            if(!low&&i%2==0)beam(b,m,tip,ring(p,angle,reach*1.07,height+.058),.013,CITRINE,a*fade*.57);
        }
    }

    private static void veil(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d d, byte phase,
                             boolean child, double age, double t, double a, boolean low) {
        if(child||phase==IMPACT||d.x<=0)return;
        double radius=d.x*.5;
        int spokes=20;
        for(int i=0;i<spokes;i+=low?2:1){
            double angle=i*Math.TAU/spokes;
            double edge=radius*.966;
            beam(b,m,ring(p,angle-.06,edge,-.36),ring(p,angle+.08,edge,-.36),.024,MOSS,
                a*(phase==TELEGRAPH?.46:.53));
        }
        if(phase==TELEGRAPH)return;
        // Broken low baffles show the silhouette without hiding players or painting a solid fog wall.
        double fade=Math.min(1,(1-t)*5);
        for(int i=0;i<16;i+=low?2:1){
            double angle=i*2.399963+age*.014;
            double r=radius*(.27+.56*Math.sqrt((.54+i*.6180339)%1));
            double drift=Math.sin(age*.079+i*1.13);
            var c=ring(p,angle,r,.13+.24*drift);
            // Don't put translucent geometry directly in front of a camera already inside the veil.
            if(c.lengthSquared()<2.6)continue;
            double length=Math.min(.64,radius*.105), width=Math.min(.39,radius*.075);
            var across=new Vec3d(-Math.sin(angle),0,Math.cos(angle));
            var along=new Vec3d(Math.cos(angle),0,Math.sin(angle));
            var lowEdge=c.subtract(across.multiply(length)).subtract(0,.13,0);
            var fold=c.add(along.multiply(width)).add(0,.24+drift*.07,0);
            var hi=c.add(across.multiply(length*.86)).add(0,.18,0);
            var inner=c.subtract(along.multiply(width*.83));
            kite(b,m,lowEdge,fold,hi,inner,i%2==0?MOSS:PURPLE,a*fade*.19);
            if(!low){
                beam(b,m,fold,hi,.017,CITRINE,a*fade*.28);
                if(i%3==0){
                    var dot=c.add(0,.31+.21*(.5+.5*drift),0);
                    glob(b,m,dot,across,along,.022,.037,.027,MOSS,CITRINE,a*.48);
                }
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
        if(phase==IMPACT){
            // SpellCombat/SpellVisuals provide real target contacts. Falling decorative streaks never splash.
            if(child)rainContact(b,m,p,t,a,low);
            return;
        }
        if(child||d.x<=0||d.y<=0)return;
        // Matches SpellShapes.targets: c.point+(0,-1,0), packet-defined radius and height.
        double radius=d.x*.5,base=-1,roof=base+d.y;
        int spokes=20;
        for(int i=0;i<spokes;i+=low?2:1){
            double angle=i*Math.TAU/spokes,r=radius*.992;
            var start=ring(p,angle,r,base+.036);
            beam(b,m,start,ring(p,angle+.115,r,base+.036),.026,MOSS,a*(phase==TELEGRAPH?.51:.54));
            if(i%5==0)beam(b,m,start,ring(p,angle,r,base+(phase==TELEGRAPH?.36:.23)),.021,CITRINE,a*.73);
        }
        if(phase==TELEGRAPH)return;

        double swell=Math.min(1,age/9)*Math.min(1,(1-t)*5);
        // A suspended cluster of offset spore caps. Each cap has crossed facets and a narrow rib;
        // no camera-facing atlas plane, no opaque roof, no geometry outside the resolved cylinder.
        for(int i=0;i<10;i+=low?2:1){
            double angle=i*2.399963 + age*.008;
            double radial=radius*(.17+.58*Math.sqrt((.39+i*.6180339)%1));
            double bob=.5+.5*Math.sin(age*.072+i*1.06);
            var center=ring(p,angle,radial,roof-Math.min(.30+d.y*.12,d.y*.36)*(.55+.37*bob));
            if(center.lengthSquared()<3.6)continue;
            double span=Math.min(.86,radius*.12)*(.72+.28*bob);
            double rise=Math.min(.34,d.y*.095),deep=Math.min(.21,d.y*.067);
            var across=new Vec3d(-Math.sin(angle),0,Math.cos(angle));
            var along=new Vec3d(Math.cos(angle),0,Math.sin(angle));
            var left=center.subtract(across.multiply(span)).subtract(0,deep,0);
            var right=center.add(across.multiply(span)).subtract(0,deep*.78,0);
            var crest=center.add(0,rise,0);
            var rib=center.add(along.multiply(span*.56)).add(0,-deep*.36,0);
            kite(b,m,left,crest,right,rib,MOSS,a*swell*.36);
            kite(b,m,left,center.subtract(along.multiply(span*.67)),right,crest,PURPLE,a*swell*.27);
            beam(b,m,rib,crest,.024,CITRINE,a*swell*.68);
            if(!low){
                var husk=center.subtract(along.multiply(span*.54)).subtract(0,deep*1.29,0);
                beam(b,m,crest,husk,.023,RIND,a*swell*.66);
                var seed=center.add(across.multiply(span*.28)).subtract(0,deep*1.7,0);
                glob(b,m,seed,across,along,.037,.056,.050,RIND,CITRINE,a*swell*.72);
            }
        }

        // Narrow individual drops fall inside the same 3D volume. They fade at its base, never leaving
        // a false floor-impact mark or tagging a mob that did not receive a server hit.
        for(int i=0;i<26;i+=low?2:1){
            double cycle=(age*(.144+(i%4)*.012)+i*.6180339)%1;
            double angle=i*2.399963;
            double radial=radius*Math.sqrt((i*.6180339+.21)%1)*.925;
            double y=roof-cycle*d.y;
            var tip=ring(p,angle,radial,y);
            var tail=tip.add((i%2==0?.055:-.038),Math.min(roof-y,.29+d.y*.04),.026);
            if(Math.min(tip.lengthSquared(),tail.lengthSquared())<1.5)continue;
            double clarity=Math.min(1,cycle*9)*Math.min(1,(1-cycle)*8);
            beam(b,m,tail,tip,low?.022:.017,i%4==0?CITRINE:ACID,a*swell*clarity*.86);
        }
    }

    private static void rainContact(BufferBuilder b,Matrix4f m,Vec3d point,double t,double a,boolean low){
        if(point.lengthSquared()<1)return;
        double lift=Math.sin(Math.PI*t), fade=(1-t)*(1-t);
        for(int i=0;i<8;i+=low?2:1){
            double angle=i*Math.TAU/8;
            var source=ring(point,angle,.073,-.18);
            var edge=ring(point,angle,.15+.47*t,-.18+.26*lift);
            beam(b,m,source,edge,.019,i%2==0?CITRINE:ACID,a*fade);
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
