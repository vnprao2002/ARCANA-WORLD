package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import com.arcanaworld.network.SpellVisualPayload;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Authored clock and fracture silhouettes. Server events decide where they exist and when they stop. */
final class ChronoChaosArt {
    private static final int DIAL=0xbea466, TEAL=0x72e0dd, MILK=0xe7faff;
    private static final int VOID=0x7850a9, VIOLET=0xc49dff, ROSE=0xf17ebb, PEARL=0xf4e1ff;
    private static final int BRONZE=0x8e7248, PATINA=0x428980, AMETHYST=0x725188, FUCHSIA=0xaa5484;
    private static final Vec3d UP=new Vec3d(0,1,0);
    private ChronoChaosArt(){}

    static void draw(BufferBuilder b,Matrix4f m,String id,byte phase,boolean child,Vec3d at,
            Vec3d forward,Vec3d side,Vec3d dims,double age,double t,double alpha,boolean low){
        boolean aim=phase==SpellVisualPayload.TELEGRAPH;
        boolean impact=phase==SpellVisualPayload.IMPACT;
        boolean live=phase==SpellVisualPayload.RELEASE||phase==SpellVisualPayload.UPDATE;
        if(!aim&&!impact&&!live)return;
        Vec3d axis=unit(forward,new Vec3d(0,0,1));
        Vec3d across=unit(side,new Vec3d(1,0,0));
        switch(id){
            case "chrono_velocity_arrow"->{
                if(aim)arrowHeld(b,m,at,axis,across,t,alpha);
                else if(live&&child&&dims.z>0)arrowRay(b,m,at,axis,across,dims.z,t,alpha,low);
                else if(impact&&child)notchImpact(b,m,at,across,alpha,t,TEAL);
            }
            case "chrono_deceleration_zone"->{
                if((aim||live)&&!child&&dims.x>1)clockField(b,m,at,dims.x*.5,age,t,alpha,aim,low);
            }
            case "chrono_paradox_reversal"->{
                if(aim)echoSearch(b,m,at,across,t,alpha);
                else if(live&&child&&dims.z<=0)paradoxMark(b,m,at,dims,age,t,alpha,low);
                else if(live&&child&&dims.z>1)paradoxBurst(b,m,at,dims.x*.5,t,alpha,low);
            }
            case "chrono_absolute_stasis"->{
                if((aim||live)&&!child&&dims.x>1)stasisBoundary(b,m,at,dims.x*.5,age,t,alpha,aim,low);
                else if(live&&child&&dims.z<=0)stasisTarget(b,m,at,dims,t,alpha,low);
                else if(live&&child&&dims.z>1)stasisBreak(b,m,at,dims.x*.5,t,alpha,low);
            }
            case "chaos_entropy_bolt"->{
                if(aim)entropyCore(b,m,at,axis,across,.25,age,alpha,low);
                else if(live&&child&&dims.z>0)entropyCore(b,m,at,axis,across,Math.clamp(dims.x*.58,.23,.60),age,alpha,low);
                else if(impact&&child)boltImpact(b,m,at,axis,across,t,alpha);
            }
            case "chaos_rift_trap"->{
                if((aim||live)&&!child&&dims.x>1)riftTrap(b,m,at,dims.x*.5,age,t,alpha,aim,low);
                else if(live&&child&&dims.x>1)riftSpring(b,m,at,dims.x*.5,t,alpha,low);
            }
            case "chaos_entropy_nova"->{
                if((aim||live)&&!child&&dims.x>1)novaCore(b,m,at,dims.x*.5,t,alpha,aim,low);
                else if(live&&child&&dims.x>1)novaFragment(b,m,at,axis,dims.x*.5,t,alpha,low);
            }
            case "chaos_genesis_collapse"->{
                if((aim||live)&&!child&&dims.x>1)genesis(b,m,at,dims.x*.5,age,t,alpha,aim,low);
                else if(live&&child&&dims.x<=1.01&&dims.z<=1.01)genesisSeal(b,m,at,t,alpha);
            }
            default->{}
        }
    }

    private static void arrowHeld(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double t,double a){
        Vec3d up=unit(side.crossProduct(f),UP);
        Vec3d grip=at.add(f.multiply(.39));
        Vec3d tip=grip.add(f.multiply(.40+.27*t));
        Vec3d tail=grip.subtract(f.multiply(.39));
        beam(b,m,tail,tip,.027,TEAL,a*.79);
        beam(b,m,tip,tip.subtract(f.multiply(.18)).add(side.multiply(.13)),.025,MILK,a);
        beam(b,m,tip,tip.subtract(f.multiply(.18)).subtract(side.multiply(.13)),.025,MILK,a);
        for(int direction:new int[]{-1,1}){
            Vec3d arm=grip.add(up.multiply(direction*.29));
            Vec3d arc=arm.add(f.multiply(.17));
            beam(b,m,grip,arm,.022,DIAL,a*.82);
            beam(b,m,arm,arc,.020,DIAL,a*.82);
            beam(b,m,arc,tail,.013,MILK,a*.57);
        }
    }

    private static void arrowRay(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double length,double t,double a,boolean low){
        double span=Math.clamp(length,0,26);
        if(span<.05)return;
        Vec3d head=at.add(f.multiply(span));
        if(span>.37)at=at.add(f.multiply(.32)); // near camera space, not an extra hit range
        // Patinated shaft and brass fletchings stay legible without painting a second hit-line.
        beam(b,m,at,head,.061,PATINA,a*(1-.56*t));
        beam(b,m,at,head,.026,MILK,a);
        int n=span<.45?0:low?3:6;
        for(int i=1;i<=n;i++){
            Vec3d tick=at.lerp(head,i/(n+1.0));
            Vec3d stem=side.multiply((i%2==0?-1:1)*(.175-.07*t));
            double barb=Math.min(.20,Math.sqrt(tick.squaredDistanceTo(at))*.60);
            kite(b,m,tick.subtract(f.multiply(barb)),tick.add(stem).subtract(f.multiply(barb*.48)),
                tick.add(stem.multiply(.62)),tick,BRONZE,a*.79);
            beam(b,m,tick.add(stem).subtract(f.multiply(barb*.48)),tick,.023,DIAL,a*.89);
        }
        double barb=Math.min(.38,span*.30);
        var throat=head.subtract(f.multiply(barb));
        kite(b,m,head,throat.add(side.multiply(barb*.55)),head.subtract(f.multiply(barb*.69)),
            throat.subtract(side.multiply(barb*.55)),DIAL,a*.86);
        beam(b,m,throat,head,.031,MILK,a);
    }

    private static void notchImpact(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d side,double a,double t,int c){
        double spread=.12+.14*t;
        for(int s:new int[]{-1,1}){
            var off=side.multiply(s*spread);
            beam(b,m,at.add(off).add(0,-.21,0),at.add(off).add(0,.05,0),.019,c,a*(1-t));
            beam(b,m,at.add(off).add(0,.05,0),at.add(off.multiply(.62)).add(0,.18,0),.016,MILK,a*(1-t));
        }
    }

    private static void clockField(BufferBuilder b,Matrix4f m,Vec3d at,double r,double age,double t,double a,boolean aim,boolean low){
        var base=at.add(0,-.60,0);
        int steps=low?12:24;
        for(int i=0;i<steps;i++){
            double angle=i*Math.TAU/steps;
            boolean hour=i%(steps/4)==0;
            double length=hour?.23:i%2==0?.13:.07;
            dialTooth(b,m,base,angle,r,length,aim||!hour?.018:.16,
                a*(aim?.68:hour?1:.78));
        }
        if(aim)return;
        // Square lattice is clipped to the field disc; its sparse marks aren't target trails.
        int lines=low?1:2;
        for(int i=-lines;i<=lines;i++){
            double x=i*r*.28, end=Math.sqrt(Math.max(0,r*r*.76-x*x));
            for(int s:new int[]{-1,1}){
                beam(b,m,base.add(x,.015,s*.30),base.add(x,.015,s*end),.018,TEAL,a*.24);
                beam(b,m,base.add(s*.30,.015,x),base.add(s*end,.015,x),.018,TEAL,a*.24);
            }
        }
        double hand=-age*.031;
        Vec3d k=polar(base,hand,r*.43,.08);
        beam(b,m,base.add(0,.08,0),k,.045,MILK,a*.69);
        beam(b,m,k,polar(base,hand-.10,r*.35,.08),.027,DIAL,a*.79);
    }

    /** Rectangular inlays face inward from the actual field radius, not an extra ring. */
    private static void dialTooth(BufferBuilder b,Matrix4f m,Vec3d at,double angle,double r,
                                  double length,double height,double a){
        var p=polar(at,angle-.024,r,.08);
        var q=polar(at,angle+.024,r,.08);
        var insideA=polar(at,angle-.026,r*(1-length),.08+height);
        var insideB=polar(at,angle+.026,r*(1-length),.08+height);
        kite(b,m,p,q,insideB,insideA,BRONZE,a*.91);
        beam(b,m,insideA,insideB,.031,DIAL,a*.97);
    }

    private static void echoSearch(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d side,double t,double a){
        // A brief broken glyph at the casting point; not an attached mark.
        for(int sign:new int[]{-1,1}){
            var shift=side.multiply(sign*(.24-.07*t));
            var bend=shift.multiply(1.4);
            beam(b,m,at.add(shift).add(0,.11,0),at.add(bend).add(0,.02,0),.024,DIAL,a);
            beam(b,m,at.add(bend).add(0,.02,0),at.add(shift).add(0,-.13,0),.023,TEAL,a*.78);
        }
    }

    private static void paradoxMark(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d dims,double age,double t,double a,boolean low){
        double r=Math.clamp(dims.x*.68,.29,2), height=Math.clamp(dims.y*.24,.19,.65);
        int n=low?2:3;
        for(int i=0;i<n;i++){
            double yaw=i*Math.TAU/n;
            Vec3d center=polar(at,yaw,r,.12);
            Vec3d side=new Vec3d(-Math.sin(yaw),0,Math.cos(yaw));
            Vec3d upper=center.add(side.multiply(-r*.25)).add(0,height,0);
            Vec3d kink=center.add(side.multiply(r*.20)).add(0,.06,0);
            Vec3d lower=center.add(side.multiply(-r*.15)).add(0,-height*.61,0);
            var mid=center.add(0,.035,0);
            kite(b,m,upper,kink,lower,mid,BRONZE,a*.75);
            beam(b,m,upper,kink,.038,DIAL,a*.86);
            beam(b,m,kink,lower,.036,TEAL,a);
            double orbit=(age*.045+i*Math.TAU/n);
            var dot=polar(at,orbit,r*.80,-height*.82+.09*Math.sin(orbit));
            beam(b,m,dot,dot.add(0,.11,0),.021,MILK,a*.77);
        }
    }

    private static void paradoxBurst(BufferBuilder b,Matrix4f m,Vec3d at,double r,double t,double a,boolean low){
        int n=low?5:9;
        for(int i=0;i<n;i++){
            double yaw=i*Math.TAU/n,radius=r*(.12+.86*(1-t));
            var edge=polar(at,yaw,radius,.12+.46*t);
            var bend=polar(at,yaw-.12,radius*.62,.28);
            var reversed=polar(at,yaw-.32,radius*.42,-.04);
            kite(b,m,edge,bend,reversed,bend.add(0,.15,0),PATINA,a*.68);
            beam(b,m,edge,bend,.044,TEAL,a);
            beam(b,m,bend,reversed,.032,DIAL,a*.82);
        }
        if(t>.34){
            double crack=.16+1.10*(1-t);
            beam(b,m,at.add(-crack,.25,0),at.add(.22,-.16,0),.047,MILK,a);
            beam(b,m,at.add(0,.38,crack),at.add(0,-.15,-crack),.030,TEAL,a*.75);
        }
    }

    private static void stasisBoundary(BufferBuilder b,Matrix4f m,Vec3d at,double r,double age,double t,double a,boolean aim,boolean low){
        Vec3d floor=at.add(0,-.70,0); int n=low?8:16;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            boolean cardinal=i%(n/4)==0;
            dialTooth(b,m,floor,angle,r,cardinal?.19:.072,aim?.022:cardinal?.31:.056,a);
            if(cardinal&&!aim){
                // Fixed escapement blocks distinguish stopped time from the ordinary running dial.
                var base=polar(floor,angle,r*.85,.19);
                var left=polar(floor,angle-.043,r*.85,.19);
                var right=polar(floor,angle+.043,r*.85,.19);
                kite(b,m,left,right,right.add(0,.51,0),left.add(0,.51,0),PATINA,a*.90);
                beam(b,m,base.add(0,.52,0),base.add(0,.69,0),.039,TEAL,a*.81);
            }
        }
        double locked=aim?-.75*(1-t):0;
        Vec3d center=polar(floor,locked,r*.08,.30);
        Vec3d far=polar(floor,locked,r*.68,.31),back=polar(floor,locked+Math.PI,r*.18,.31);
        Vec3d left=polar(floor,locked-.18,r*.37,.32),right=polar(floor,locked+.18,r*.37,.32);
        kite(b,m,back,left,far,right,PATINA,a*.78);
        beam(b,m,center,far,.045,TEAL,a*.84);
        beam(b,m,far,left,.034,MILK,a*.83);
        var brokenTip=polar(floor,locked+.69,r*.26,.34);
        beam(b,m,center,brokenTip,.044,DIAL,a*.88);
        beam(b,m,polar(floor,locked+.73,r*.32,.36),polar(floor,locked+.77,r*.39,.38),.034,TEAL,a*.79);
    }

    private static void stasisTarget(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d d,double t,double a,boolean low){
        double radius=Math.clamp(d.x*.76,.32,2.4);
        boolean slow=d.z<0; // boss slow is not shown as a vertical lock
        int n=low?4:6;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            Vec3d lowMark=polar(at,angle,radius,-Math.clamp(d.y*.38,.20,.85));
            Vec3d latch=polar(at,angle+.15,radius*.88,slow?-.18:Math.clamp(d.y*.29,.23,.74));
            beam(b,m,lowMark,latch,slow?.021:.042,slow?DIAL:TEAL,a*.82);
            if(!slow)beam(b,m,latch,latch.add(0,.12,0),.026,MILK,a);
        }
    }

    private static void stasisBreak(BufferBuilder b,Matrix4f m,Vec3d at,double r,double t,double a,boolean low){
        int n=low?6:12;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n, wave=r*(.12+.86*t);
            Vec3d near=polar(at,angle-.09,wave*.25,-.48);
            Vec3d middle=polar(at,angle+.12,wave*.61,-.43);
            Vec3d far=polar(at,angle,wave,-.27+.24*t);
            kite(b,m,near,middle,far,middle.add(0,.20*(1-t),0),BRONZE,a*.78*(1-.66*t));
            beam(b,m,middle,far,.061,TEAL,a*(1-.55*t));
            if(t<.62)beam(b,m,far,polar(at,angle+.12,wave*.81,.03),.027,MILK,a*.71);
        }
    }

    private static void entropyCore(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double r,double age,double a,boolean low){
        Vec3d top=unit(side.crossProduct(f),UP);
        Vec3d head=at.add(f.multiply(r*1.25)),tail=at.subtract(f.multiply(r*.67));
        // Split obsidian crystal. Motion changes which faces are lit, not the projectile collider.
        beam(b,m,tail,head,.042,ROSE,a);
        double wing=.59+.35*Math.sin(age*.41);
        double roll=age*.26;
        for(int s:new int[]{-1,1}){
            Vec3d offset=side.multiply(Math.cos(roll)*r*wing*s).add(top.multiply(Math.sin(roll)*r*wing*s));
            Vec3d shoulder=at.add(offset).add(f.multiply(.12*r));
            Vec3d notch=at.add(offset.multiply(.46)).subtract(f.multiply(.32*r));
            var inner=at.add(top.multiply(r*.30*s)).subtract(f.multiply(r*.17));
            kite(b,m,head,shoulder,notch,inner,s==1?AMETHYST:FUCHSIA,a*.93);
            kite(b,m,inner,notch,tail,at.subtract(top.multiply(r*.15*s)),VOID,a*.86);
            beam(b,m,shoulder,head,.033,s==1?VIOLET:PEARL,a*.88);
            if(!low)beam(b,m,tail,notch,.025,ROSE,a*.81);
        }
    }

    private static void boltImpact(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double t,double a){
        double r=.16+.45*t;
        for(int i=0;i<3;i++){
            var p=at.add(side.multiply((i-1)*r)).add(0,(i%2==0?.27:-.16)*t,0);
            var end=p.add(f.multiply(.17+.22*t)).add(0,.11,0);
            beam(b,m,p,end,.031,i==1?PEARL:ROSE,a*(1-t));
        }
    }

    private static void riftTrap(BufferBuilder b,Matrix4f m,Vec3d at,double r,double age,double t,double a,boolean aim,boolean low){
        var base=at.add(0,.10,0);
        double pulse=aim?.38+.28*t:.70+.11*Math.sin(age*.20);
        // Open brackets, not a detonation disk.
        for(int s:new int[]{-1,1}){
            Vec3d x=base.add(s*r*.79,0,-r*.38),tip=base.add(s*r*.91,0,0),z=base.add(s*r*.79,0,r*.39);
            Vec3d seam=base.add(s*r*.68,.02,0);
            kite(b,m,x,tip,seam,x.add(-s*.23,.02,.10),AMETHYST,a*pulse);
            kite(b,m,tip,z,z.add(-s*.21,.02,-.10),seam,FUCHSIA,a*pulse);
            beam(b,m,x,tip,.053,VIOLET,a*pulse);
            beam(b,m,tip,z,.048,ROSE,a*pulse);
            var key=tip.subtract(new Vec3d(s*.16,0,0));
            beam(b,m,key,key.add(0,aim?.14:.37,0),.042,VIOLET,a*.84*pulse);
            if(!low)beam(b,m,x,x.add(-s*.21,.32,.14),.033,PEARL,a*.68*pulse);
        }
        double pip=.17+.07*Math.sin(age*.255);
        kite(b,m,base.add(-pip,0,0),base.add(0,0,-pip),base.add(pip,0,0),base.add(0,0,pip),VIOLET,a*.47*pulse);
    }

    private static void riftSpring(BufferBuilder b,Matrix4f m,Vec3d at,double r,double t,double a,boolean low){
        var base=at.add(0,.12,0);int n=low?2:4;
        for(int i=0;i<n;i++){
            int sign=i%2==0?1:-1;
            double x=sign*r*(.07+.83*(1-t)),z=(i<2?-.29:.29)*r*(1-t);
            var old=base.add(x,.18+.57*t,z);
            var fold=base.add(x*.65,.39+.75*t,z*.76);
            var hinge=base.add(0,.31,0);
            kite(b,m,old,fold,hinge,old.add(-sign*.12,.08,0),FUCHSIA,a*.77*(1-t));
            beam(b,m,old,fold,.057,ROSE,a*(1-.58*t));
            beam(b,m,fold,hinge,.043,VIOLET,a*.67);
        }
    }

    private static void novaCore(BufferBuilder b,Matrix4f m,Vec3d at,double radius,double t,double a,boolean aim,boolean low){
        int n=low?5:9;
        double r=radius*(aim?.14+.09*t:.13+.78*t);
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            var point=polar(at,angle,r,.21+.34*t);
            var hinge=polar(at,angle+.21,r*.74,.39);
            var end=polar(at,angle+.40,r,.17);
            // Angular flare inside the central release; fragments still spawn only from child packets.
            kite(b,m,point,hinge,end,point.add(0,.13+.18*t,0),i%2==0?FUCHSIA:AMETHYST,a*.68);
            beam(b,m,point,hinge,.049,ROSE,a*.89);
            beam(b,m,hinge,end,.040,VIOLET,a*.83);
        }
    }

    private static void novaFragment(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d facing,double r,double t,double a,boolean low){
        Vec3d direction=unit(new Vec3d(facing.x,0,facing.z),new Vec3d(.707,0,.707));
        Vec3d side=new Vec3d(-direction.z,0,direction.x);
        Vec3d tip=at.add(direction.multiply(r*.75*t)).add(0,.36+.38*(1-t),0);
        var root=at.subtract(direction.multiply(.34+r*.40*t)).add(0,.11,0);
        var left=at.add(side.multiply(.21+r*.16*t)).add(0,.19,0);
        var right=at.subtract(side.multiply(.11+r*.11*t)).add(0,.17,0);
        kite(b,m,root,left,tip,right,FUCHSIA,a*.69*(1-t*.54));
        kite(b,m,root,root.add(0,.19,0),tip,right,AMETHYST,a*.72*(1-t*.54));
        beam(b,m,left,tip,.043,ROSE,a*(1-t*.64));
        if(!low)beam(b,m,right,tip,.018,PEARL,a*.72);
    }

    private static void genesis(BufferBuilder b,Matrix4f m,Vec3d at,double r,double age,double t,double a,boolean aim,boolean low){
        var base=at.add(0,.045,0); int n=low?6:10;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            Vec3d rim=polar(base,angle,r,.13);
            Vec3d rimCut=polar(base,angle+.16,r*.98,.14);
            var tooth=polar(base,angle+.10,r*.93,.15);
            kite(b,m,rim,rimCut,tooth,polar(base,angle,r*.93,.15),AMETHYST,a*.84);
            beam(b,m,rim,rimCut,aim?.028:.043,VIOLET,a*.86);
            if(i%2==0)beam(b,m,tooth,tooth.add(0,aim?.16:.29,0),.034,ROSE,a*.72);
            if(aim)continue;
            double f=(age*.025+i*.173)%1;
            double phase=radiusFall(f);
            Vec3d plate=polar(base,angle+f*.87,r*(.67*phase+.19),.51+2.12*phase);
            Vec3d normal=new Vec3d(Math.cos(angle),0,Math.sin(angle));
            Vec3d lateral=new Vec3d(-normal.z,0,normal.x);
            // Falling voxel plates with separate top and dark underside; never another full halo.
            double width=(.27+.031*r)*phase+.10;
            Vec3d lo=plate.subtract(lateral.multiply(width)).subtract(normal.multiply(width*.55));
            Vec3d hi=lo.add(lateral.multiply(width*1.65));
            Vec3d step=normal.multiply(width*.70).add(0,width*.19,0);
            Vec3d depth=new Vec3d(0,-width*.50,0);
            double opacity=a*Math.sin(Math.PI*f);
            kite(b,m,lo,hi,hi.add(step),lo.add(step),i%3==0?FUCHSIA:AMETHYST,opacity*.88);
            kite(b,m,lo,hi,hi.add(depth),lo.add(depth),VOID,opacity*.84);
            beam(b,m,lo.add(step),hi.add(step),.035,VIOLET,opacity*.86);
        }
    }
    private static double radiusFall(double p){return (1-p)*(1-p);}
    private static void genesisSeal(BufferBuilder b,Matrix4f m,Vec3d at,double t,double a){
        Vec3d base=at.add(0,.05,0);
        for(int s:new int[]{-1,1}){
            var from=base.add(s*.43,0,s*.33);
            var hinge=base.add(s*.19,.15+.15*t,s*.11);
            beam(b,m,from,hinge,.035,ROSE,a*(1-t));
            beam(b,m,hinge,base,.024,PEARL,a*(1-t));
        }
    }

    private static Vec3d polar(Vec3d at,double angle,double radius,double y){
        return at.add(Math.cos(angle)*radius,y,Math.sin(angle)*radius);
    }
    private static Vec3d unit(Vec3d v,Vec3d fallback){
        return v.lengthSquared()>1e-8?v.normalize():fallback;
    }
}
