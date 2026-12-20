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
            case "metal_shrapnel_needle" -> shrapnel(b,m,at,forward,side,phase,child,age,t,alpha,low);
            case "metal_magnetic_grasp" -> magnetic(b,m,at,forward,d,phase,child,t,alpha,low);
            case "metal_sword_storm" -> storm(b,m,at,d,phase,child,age,t,alpha,low);
            case "metal_colossus_aegis" -> aegis(b,m,at,forward,d,phase,child,age,t,alpha,low);
            case "poison_acid_spit" -> acid(b,m,at,forward,side,d,phase,child,age,t,alpha,low);
            case "poison_miasma_veil" -> veil(b,m,at,d,phase,child,age,t,alpha,low);
            case "poison_epidemic_burst" -> epidemic(b,m,at,forward,side,d,phase,child,age,t,alpha,low);
            case "poison_plague_deluge" -> deluge(b,m,at,d,phase,child,age,t,alpha,low);
            default -> { }
        }
    }

    private static void shrapnel(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d side,
                                 byte phase, boolean child, double age, double t, double a, boolean low) {
        if (phase == IMPACT) {
            // Confirmed contact gives a short glancing spark, not an explosion or inferred armor break.
            for (int i=-1;i<=1;i++) {
                var tip=p.add(f.multiply(.16+.37*t)).add(side.multiply(i*(.08+.16*t))).add(0,.07*t,0);
                beam(b,m,p.subtract(f.multiply(.12)),tip,.024,BRONZE,a*(1-t));
            }
            return;
        }
        if (!child && phase != TELEGRAPH) return;
        var point=phase==TELEGRAPH?p.add(f.multiply(.50)).add(0,-.31,0):p;
        if(point.lengthSquared()<.32)return; // A point-blank moving child must not cross the near plane.
        var up=f.crossProduct(side).normalize();
        var wing=side.multiply(Math.cos(age*.34)).add(up.multiply(Math.sin(age*.34)));
        var spine=f.crossProduct(wing).normalize();
        var nose=point.add(f.multiply(.60));var tail=point.subtract(f.multiply(.44));
        var shoulder=point.subtract(f.multiply(.03));
        var left=shoulder.subtract(wing.multiply(.165));var right=shoulder.add(wing.multiply(.165));
        var ridge=shoulder.add(spine.multiply(.074));var keel=shoulder.subtract(spine.multiply(.045));
        kite(b,m,nose,ridge,tail,left,STEEL,a*.91);
        kite(b,m,nose,right,tail,ridge,SILVER,a*.91);
        kite(b,m,nose,keel,tail,right,STEEL,a*.76);
        kite(b,m,nose,left,tail,keel,EDGE,a*.72);
        beam(b,m,nose,ridge,.019,EDGE,a*.96);
        if(!low){
            // Three aft-barbed facets distinguish this needle from the swords in Vạn Kiếm.
            for(int i=-1;i<=1;i++){
                var root=tail.add(f.multiply(.22)).add(wing.multiply(i*.10));
                var barb=root.subtract(f.multiply(.29)).add(wing.multiply(i*.076)).subtract(spine.multiply(.048));
                kite(b,m,root,tail.add(f.multiply(.06)),barb,barb,i==0?BRONZE:STEEL,a*.83);
            }
        }
        if(child){
            var wake=tail.subtract(f.multiply(.61));
            if(wake.lengthSquared()>.25)beam(b,m,tail,wake,.016,SILVER,a*.57);
        }
    }

    private static void magnetic(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d d,
                                 byte phase, boolean child, double t, double a, boolean low) {
        if(phase==IMPACT)return; // A damage receipt alone is not a confirmed ROOTED receipt.
        var flat=flat(f);var across=flat.crossProduct(UP);
        if(child){
            if(d.z!=0||phase==TELEGRAPH||p.lengthSquared()<.85)return;
            double r=Math.clamp(d.x*.61,.25,.90), y=-Math.max(.13,d.y*.37);
            for(int sign=-1;sign<=1;sign+=2){
                var heel=p.add(0,y,0).add(across.multiply(sign*r));
                var jaw=heel.add(flat.multiply(.29)).add(0,.10,0);
                var hook=jaw.add(across.multiply(-sign*.19)).add(0,.12,0);
                var lip=heel.add(flat.multiply(.12)).add(0,.16,0);
                kite(b,m,heel,jaw,hook,lip,STEEL,a*.87);
                beam(b,m,jaw,hook,.031,SILVER,a*.90);
                if(!low)beam(b,m,heel,lip,.024,BRONZE,a*.78);
            }
            return;
        }
        if(d.z<=0||d.x<=0)return;
        double half=Math.toRadians(d.x)*.5;
        double y=-Math.max(.35,Math.min(.83,d.y*.28));
        if(phase==TELEGRAPH){
            // A thin compass fan describes the cone without showing a successful pull or bind.
            for(int i=-2;i<=2;i++){
                double angle=half*i*.48;
                var edge=sector(p,flat,across,angle,d.z*.987,y);
                var inside=sector(p,flat,across,angle,d.z*(i==0?.86:.91),y);
                beam(b,m,inside,edge,.028,i==0?BRONZE:STEEL,a*.79);
            }
            return;
        }
        // Broken dogleg flux lanes with steel fragments pulled toward the caster, not toward a mock target.
        int lanes=low?3:5;
        for(int i=0;i<lanes;i++){
            double angle=half*(i*2.0/(lanes-1)-1)*.91;
            for(int j=0;j<(low?2:4);j++){
                double u=1-(.22+t*1.34+j*.229+i*.063)%1;
                double r=d.z*(.14+u*.81);
                var at=sector(p,flat,across,angle*(.72+u*.28),r,y+.11+.26*u);
                var next=sector(p,flat,across,angle*(.70+u*.26),r*.89,y+.14+.17*u);
                if(next.lengthSquared()<.80||at.lengthSquared()<.80)continue;
                var hook=next.add(across.multiply(i<lanes/2?.11:-.11)).add(0,.09,0);
                double brightness=(.49+.40*(1-u))*Math.min(1,(1-t)*5);
                beam(b,m,at,next,.035,STEEL,a*brightness);
                kite(b,m,at.lerp(next,.56),next,hook,hook.add(0,.067,0),i==lanes/2?BRONZE:SILVER,a*brightness);
            }
        }
    }

    private static void storm(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d d, byte phase, boolean child,
                              double age, double t, double a, boolean low) {
        if(phase==IMPACT||d.x<=0)return;
        double r=d.x*.5;
        if(child){
            if(phase!=RELEASE||d.y!=0)return;
            // Only the server's true scheduled blade-storm pulse goes through here.
            int cuts=low?4:8;
            for(int i=0;i<cuts;i++){
                double theta=i*TAU/cuts+.15, reach=r*(.55+.32*t);
                var guard=ring(p,theta-.15,reach,.12);
                var tip=ring(p,theta+.20,reach,.40);
                if(tip.lengthSquared()<.65||guard.lengthSquared()<.65)continue;
                var bend=ring(p,theta+.065,reach*.93,.08);
                kite(b,m,guard,bend,tip,ring(p,theta+.095,reach*.98,.27),SILVER,a*(1-t)*.79);
                if(!low)beam(b,m,bend,tip,.023,BRONZE,a*(1-t)*.82);
            }
            return;
        }
        if(phase==TELEGRAPH){
            for(int i=0;i<6;i++){
                double ang=i*TAU/6;
                beam(b,m,ring(p,ang-.03,r*.985,.08),ring(p,ang+.08,r*.985,.08),.029,STEEL,a*.75);
            }
            return;
        }
        int blades=low?4:8;
        for(int i=0;i<blades;i++){
            double theta=i*TAU/blades+age*.16;
            double launch=smooth((age-i%3*.9)/5);
            double fade=Math.min(1,(1-t)*6);
            double sweep=.34*Math.sin(age*.27+i*1.3);
            var at=ring(p,theta,r*(.77+.072*Math.cos(age*.18+i)),.48+sweep+(1-launch)*.63);
            if(at.lengthSquared()<1.4)continue;
            var tangent=new Vec3d(-Math.sin(theta),0,Math.cos(theta));
            var across=new Vec3d(Math.cos(theta),0,Math.sin(theta));
            var axis=tangent.add(0,.54*Math.cos(theta+age*.09),0).normalize();
            double life=a*launch*fade;
            var guard=at.subtract(axis.multiply(.27));
            var point=at.add(axis.multiply(Math.min(.80,r*.21)));
            var handle=guard.subtract(axis.multiply(.24));
            var l=at.subtract(across.multiply(.126));var right=at.add(across.multiply(.126));
            var fuller=at.add(0,.061,0);
            kite(b,m,guard,l,point,fuller,STEEL,life*.94);
            kite(b,m,guard,fuller,point,right,SILVER,life*.89);
            beam(b,m,guard.subtract(across.multiply(.19)),guard.add(across.multiply(.19)),.035,BRONZE,life);
            beam(b,m,guard,handle,.027,STEEL,life);
            if(!low)beam(b,m,point,fuller,.016,EDGE,life*.82);
        }
    }

    private static void aegis(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d f, Vec3d d, byte phase,
                              boolean child, double age, double t, double a, boolean low) {
        if(phase==IMPACT)return; // Never animate a block or armor strike from a damage-only receipt.
        if(child){
            if(d.z!=0||phase==TELEGRAPH||d.x<=0||d.y<=0||p.lengthSquared()<1.55)return;
            // The child is a verified, tracked shield buff with a center but no facing. Four discrete
            // world-axis facets leave gaps, carry no block angle and never rise above the bearer's neck.
            double width=Math.clamp(d.x,.38,1.15),height=Math.clamp(d.y,.65,2.7);
            for(int i=0;i<4;i++){
                double theta=TAU*(.125+i*.25);
                double lock=smooth((age-2*(i%2)-(i>=2?3:0))/5);
                if(lock<=0)continue;
                var normal=new Vec3d(Math.cos(theta),0,Math.sin(theta));
                var tangent=normal.crossProduct(UP);
                double radius=width*(.76+(1-lock)*.66);
                double y=height*(i%2==0?.13:-.065);
                var at=p.add(normal.multiply(radius)).add(0,y+(1-lock)*height*.13,0);
                if(at.lengthSquared()<.66)continue;
                shellPlate(b,m,at,normal,tangent,width*(i%2==0?.34:.31),height*(i%2==0?.137:.113),
                    a*lock,low);
                if(!low&&i%2==0&&lock>.42){
                    var lower=at.add(0,-height*.275,0).subtract(normal.multiply(width*.055));
                    shellPlate(b,m,lower,normal,tangent,width*.25,height*.072,a*lock*.80,true);
                }
            }
            return;
        }
        if(d.z<=0||d.x<=0)return;
        // Gameplay selects a horizontal SELF_CONE. These low metal strokes mark it, never imply cover.
        var flat=flat(f);var across=flat.crossProduct(UP);
        double half=Math.toRadians(d.x)*.5;
        int count=low?5:9;
        for(int i=0;i<count;i++){
            double u=(i+.14)/count,v=(i+.86)/count;
            double angle=(u*2-1)*half,next=(v*2-1)*half;
            double radius=d.z*.987*(phase==TELEGRAPH?1:.32+.68*smooth(t*2.65-i%3*.085));
            var left=sector(p,flat,across,angle,radius,-.74);
            var right=sector(p,flat,across,next,radius,-.74);
            if(Math.min(left.lengthSquared(),right.lengthSquared())<1.2)continue;
            if(phase==TELEGRAPH){
                beam(b,m,left,right,.031,BRONZE,a*.74);
            }else{
                var inside=sector(p,flat,across,angle+.019,radius*.91,-.64+.14*Math.sin(t*Math.PI));
                var lip=sector(p,flat,across,next-.019,radius*.92,-.65+.14*Math.sin(t*Math.PI));
                kite(b,m,left,inside,lip,right,STEEL,a*(1-t)*.76);
                beam(b,m,inside,lip,.050,SILVER,a*(1-t)*.88);
            }
        }
    }

    private static void shellPlate(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d out,Vec3d side,double w,double h,
                                   double a,boolean low){
        // Square shoulders, stepped lower corners and a protruding folded ridge, not glass triangles.
        var tl=platePoint(at,out,side,-w,h*.62,0);
        var tr=platePoint(at,out,side,w,h*.62,0);
        var bl=platePoint(at,out,side,-w*.67,-h*.67,0);
        var br=platePoint(at,out,side,w*.67,-h*.67,0);
        var crest=platePoint(at,out,side,0,h,w*.35);
        var keel=platePoint(at,out,side,0,-h*.90,w*.26);
        kite(b,m,tl,crest,keel,bl,STEEL,a*.88);
        kite(b,m,crest,tr,br,keel,SILVER,a*.79);
        beam(b,m,tl,crest,.027,BRONZE,a*.91);
        beam(b,m,crest,tr,.027,BRONZE,a*.91);
        if(!low){
            kite(b,m,bl,keel,br,platePoint(at,out,side,0,-h*.84,-w*.16),STEEL,a*.77);
            var rivet=crest.lerp(keel,.32);
            beam(b,m,rivet,rivet.add(0,-h*.22,0),.026,EDGE,a*.86);
        }
    }

    private static Vec3d platePoint(Vec3d p,Vec3d out,Vec3d side,double x,double y,double depth){
        return p.add(side.multiply(x)).add(out.multiply(depth)).add(0,y,0);
    }

    private static Vec3d flat(Vec3d f){
        var v=new Vec3d(f.x,0,f.z).normalize();
        return v.lengthSquared()==0?new Vec3d(0,0,1):v;
    }

    private static double smooth(double x){
        double u=Math.clamp(x,0,1);
        return u*u*(3-2*u);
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
