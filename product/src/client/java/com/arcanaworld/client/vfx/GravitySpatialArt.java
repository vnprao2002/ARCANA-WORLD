package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.beam;
import static com.arcanaworld.client.vfx.SpellMesh.kite;
import static com.arcanaworld.network.SpellVisualPayload.*;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Geometry for the Gravity and Spatial spell kits. All anchors and phase changes come from server snapshots. */
final class GravitySpatialArt {
    private static final Vec3d UP=new Vec3d(0,1,0);
    private static final int VIOLET=0x9484cc, INDIGO=0x514474, DUST=0xaaa1bd, ICE=0xc0b9f4;
    private static final int THREAD=0x76d6d9, SEAM=0x63a4d5, GLASS=0xc0f9ee, VOID=0x426182;
    private static final int BASALT=0x554961, SLATE=0x77668a, DEEP_GLASS=0x29546a;
    private GravitySpatialArt(){}

    static void draw(BufferBuilder b, Matrix4f m, String id, byte phase, boolean child, Vec3d at,
                     Vec3d forward, Vec3d side, Vec3d dimensions, double age, double t, double alpha, boolean low){
        if(alpha<=0||phase==END)return;
        var f=new Vec3d(forward.x,0,forward.z).normalize();
        if(f.lengthSquared()<1e-6)f=new Vec3d(0,0,1);
        var s=new Vec3d(-f.z,0,f.x);
        switch(id){
            case "gravity_pulse_blast"->pulse(b,m,at,f,s,dimensions,phase,child,t,alpha,low);
            case "gravity_zero_field"->zeroField(b,m,at,f,s,dimensions,phase,child,age,t,alpha,low);
            case "gravity_singularity_pull"->singularity(b,m,at,f,s,dimensions,phase,child,age,t,alpha,low);
            case "gravity_event_horizon"->horizon(b,m,at,f,s,dimensions,phase,child,t,alpha,low);
            case "spatial_rift_blade"->rift(b,m,at,f,s,dimensions,phase,child,t,alpha,low);
            case "spatial_swap_matrix"->swap(b,m,at,f,s,dimensions,phase,child,t,alpha);
            case "spatial_gate_barrage"->gate(b,m,at,forward,s,dimensions,phase,child,t,alpha,low);
            case "spatial_reality_severance"->sever(b,m,at,f,s,dimensions,phase,child,t,alpha,low);
            default->{}
        }
    }
    private static boolean hit(byte phase,boolean child){return phase==IMPACT&&child;}
    private static double smooth(double t){return t*t*(3-2*t);}
    private static double clamp(double t){return Math.clamp(t,0,1);}
    private static Vec3d radial(Vec3d at,Vec3d f,Vec3d s,double a,double r,double y){
        return at.add(f.multiply(Math.cos(a)*r)).add(s.multiply(Math.sin(a)*r)).add(0,y,0);
    }
    /** A four-corner chip: flat shaded body, one restrained lit edge; never a detached flash. */
    private static void facet(BufferBuilder b,Matrix4f m,Vec3d p,Vec3d q,Vec3d rise,
                              int body,int edge,double a){
        kite(b,m,p,q,q.add(rise.multiply(.74)),p.add(rise),body,a*.74);
        beam(b,m,p.add(rise),q.add(rise.multiply(.74)),.024,edge,a*.88);
    }

    private static void pulse(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                              byte phase,boolean child,double t,double a,boolean low){
        if(hit(phase,child)){
            for(int i=-1;i<=1;i++){
                var spread=f.add(s.multiply(i*.42));
                var p=at.add(spread.multiply(.40+.86*t)).add(0,.17*(1+t),0);
                beam(b,m,p,p.add(spread.multiply(.23)).add(0,.13,0),.047,DUST,a*(1-t));
            }
            return;
        }
        if(child)return;
        double range=g.z>1?g.z:8;
        boolean aim=phase==TELEGRAPH;
        double crest=range*(aim?.09+.045*t:.10+.90*smooth(t));
        // Ridged pressure front. The gaps and rise are material details, not extra waves.
        int teeth=low?6:10;
        for(int i=0;i<teeth;i++){
            double angle=(i/(double)teeth-.5)*Math.PI/3;
            double end=angle+(i==teeth/2-1?.97:.86)*Math.PI/(3*teeth);
            double central=1-Math.abs((i+.5)*2/teeth-1);
            var p=radial(at,f,s,angle,crest,aim?-.12:-.08);
            var q=radial(at,f,s,end,crest,aim?-.12:-.08);
            facet(b,m,p,q,UP.multiply(aim?.10:.17+.37*central),i%2==0?SLATE:BASALT,
                i%3==0?ICE:DUST,a*(aim?.72:1));
        }
    }
    private static void zeroField(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                                  byte phase,boolean child,double age,double t,double a,boolean low){
        if(hit(phase,child))return; // Damage alone doesn't mean that a target was suspended.
        if(child){
            if(g.z!=0)return;
            double w=Math.max(.27,g.x*.66),h=Math.max(.36,g.y*.65);
            for(int sign:new int[]{-1,1}){
                var toe=at.add(s.multiply(sign*w)).add(0,-h,0);
                var mid=toe.add(0,h*.72,0);
                var cap=toe.add(0,h*1.97,0);
                beam(b,m,toe,mid,.023,ICE,a*.77);
                beam(b,m,mid.add(0,.18,0),cap,.027,VIOLET,a);
                beam(b,m,cap,cap.add(s.multiply(-sign*.14)).add(0,.15,0),.025,ICE,a);
            }
            return;
        }
        boolean aim=phase==TELEGRAPH;
        double r=Math.max(1,g.x*.50);
        int n=low?5:9;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            var base=radial(at,f,s,angle,r*(.68+(i%3)*.105),-.20);
            double lift=aim?(.10+.29*t):(.24+(.29+i%3*.17)*Math.sin(Math.PI*t)+.11*Math.sin(age*.22+i));
            var chip=base.add(0,lift,0);
            var foot=chip.subtract(s.multiply(.14));
            var cap=chip.add(s.multiply(.12)).add(f.multiply(.05));
            facet(b,m,foot,cap,UP.multiply(.18+i%3*.053),SLATE,i%2==0?ICE:DUST,a);
            if(i%2==0)beam(b,m,base.add(0,-.09,0),foot.add(0,-.05,0),.025,VIOLET,a*.60);
            if(!aim&&i%2==0){
                var tick=radial(at,f,s,angle+.11,r,-.19);
                beam(b,m,tick,radial(at,f,s,angle+.11,r*.93,-.16),.034,DUST,a*.75);
            }
        }
    }
    private static void singularity(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                                    byte phase,boolean child,double age,double t,double a,boolean low){
        if(child)return; // Don't show synthetic projectile paths or a second impact core.
        boolean aim=phase==TELEGRAPH;
        double r=Math.max(1,g.x*.5);
        int spins=low?2:3,steps=low?6:11;
        for(int arm=0;arm<spins;arm++){
            Vec3d previous=null;
            double angle=arm*Math.TAU/spins+age*.092;
            for(int j=0;j<=steps;j++){
                double u=j/(double)steps;
                double twist=angle+u*2.7;
                double rr=r*(.075+.80*(1-u)*(1-u))*(aim?.64+.36*t:1);
                var p=at.add(f.multiply(Math.cos(twist)*rr)).add(s.multiply(Math.sin(twist)*rr*.72))
                    .add(0,.18+Math.sin(twist)*rr*.20,0);
                if(previous!=null){
                    beam(b,m,previous,p,.022+.042*u,arm==0?ICE:VIOLET,a*(.46+.48*u));
                    if(j%3==1)facet(b,m,p,previous,UP.multiply(.10+.08*u),BASALT,DUST,a*.79);
                }
                previous=p;
            }
        }
        if(!aim){
            var c=at.add(0,.09,0);double w=.23+.06*Math.sin(age*.30);
            kite(b,m,c.subtract(s.multiply(w)),c.add(0,w,0),c.add(s.multiply(w)),c.add(0,-w,0),INDIGO,a*.84);
            facet(b,m,c.add(f.multiply(.14)).subtract(s.multiply(w)),c.add(f.multiply(.14)).add(s.multiply(w)),
                UP.multiply(w*1.21),BASALT,ICE,a);
            beam(b,m,c.subtract(s.multiply(w)),c.add(0,w,0),.036,VIOLET,a);
        }
    }
    private static void horizon(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                                byte phase,boolean child,double t,double a,boolean low){
        if(hit(phase,child))return;
        if(child&&g.z==-1){
            var chest=at.add(0,g.y*.20,0);
            for(int sign:new int[]{-1,1}){
                var p=chest.add(s.multiply(sign*Math.max(.24,g.x*.56)));
                var toe=p.add(0,-Math.max(.65,g.y*.81),0);
                beam(b,m,p,toe,.033,ICE,a*.92);
                beam(b,m,toe,toe.add(s.multiply(sign*.18)).add(0,.19,0),.029,VIOLET,a);
            }
            return;
        }
        if(child&&g.z!=0)return;
        boolean collapse=phase==IMPACT&&!child||child;
        boolean aim=phase==TELEGRAPH;
        double r=Math.max(2,g.x*.5),h=Math.max(2,g.y);
        var base=at.add(0,-1,0);
        int n=low?6:10;
        if(collapse){
            double in=clamp(t*2.20),out=clamp((t-.35)*1.55);
            for(int i=0;i<n;i++){
                double angle=i*Math.TAU/n,rr=r*(1-.85*smooth(in));
                var start=radial(base,f,s,angle,rr,.13+h*.11*(1-in));
                var end=radial(base,f,s,angle+.12,rr*.72,.10);
                facet(b,m,start,end,UP.multiply(.13+.12*(1-in)),BASALT,ICE,a*(1-in));
                var debris=radial(base,f,s,angle,.55+r*.29*out,.14+.40*out*(1-out));
                if(out>0)beam(b,m,debris,debris.add(s.multiply(.15)).add(0,.15,0),.040,DUST,a*(1-out));
            }
            return;
        }
        int layers=aim?1:low?2:3;
        for(int layer=0;layer<layers;layer++){
            double y=aim?.13:Math.max(.14,h*(.23+.30*layer)*(1-.92*smooth(t)));
            for(int i=0;i<n;i++){
                double angle=i*Math.TAU/n,rad=r*(1-.06*layer);
                var p=radial(base,f,s,angle,rad,y);
                var q=radial(base,f,s,angle+(aim?.26:.34+(i%3)*.10)*Math.TAU/n,rad,y);
                if(aim)beam(b,m,p,q,.033,DUST,a*.79);
                else{
                    double height=(.17+.09*(i%3)+.10*layer)*(1-.55*smooth(t));
                    facet(b,m,p,q,UP.multiply(height),layer==0?SLATE:BASALT,layer==0?ICE:VIOLET,a*(1-layer*.14));
                }
            }
        }
    }
    private static void rift(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                             byte phase,boolean child,double t,double a,boolean low){
        if(hit(phase,child)){
            beam(b,m,at.subtract(s.multiply(.39)).add(0,.21,0),at.add(s.multiply(.42)).add(0,-.15,0),.031,THREAD,a);
            return;
        }
        if(child)return;
        boolean aim=phase==TELEGRAPH;
        double length=g.z>.5?g.z:16,w=g.x>.5?g.x:2.5;
        double reach=aim?.54+.35*t:1,shut=aim?.18:Math.sin(Math.PI*clamp(.14+.86*t));
        int n=low?7:13;
        for(int sign:new int[]{-1,1}){
            Vec3d past=null;
            for(int i=0;i<=n;i++){
                double u=i/(double)n;
                double aperture=Math.sin(Math.PI*u)*w*.32*shut;
                double torn=(i%2==0?.83:1.11)*aperture;
                var point=at.add(f.multiply(length*reach*u)).add(s.multiply(sign*torn))
                    .add(0,.13*sign+.14*Math.sin(u*8+sign*.46)*shut,0);
                if(past!=null){
                    if(aim)beam(b,m,past,point,.027,sign==-1?GLASS:SEAM,a*.81);
                    else{
                        double relief=(.08+shut*(i%3==0?.31:.19))*sign;
                        facet(b,m,past,point,UP.multiply(relief),DEEP_GLASS,sign==-1?GLASS:SEAM,a);
                        if(!low&&i%3==0){
                            var chip=past.lerp(point,.64);
                            beam(b,m,chip,chip.add(s.multiply(-sign*.13*shut)).add(0,relief*.5,0),.034,THREAD,a*.81);
                        }
                    }
                }
                past=point;
            }
        }
    }
    private static void swap(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                             byte phase,boolean child,double t,double a){
        boolean aim=phase==TELEGRAPH;
        if(aim&&child||!aim&&(!child||phase==IMPACT))return;
        boolean source=!aim&&g.z==0;
        if(!aim&&!source&&g.z!=-1)return;
        double h=aim?.34:Math.min(1.14,Math.max(.48,g.y*.42));
        var center=at.add(0,aim?.02:.08,0);
        double reach=aim?.32+.11*t:.55+.11*Math.sin(t*Math.PI);
        for(int sign:new int[]{-1,1}){
            var mid=center.add(s.multiply(sign*reach));
            var top=mid.add(0,h,0);var foot=mid.add(0,-h,0);
            var inset=s.multiply(-sign*(aim?.045:.093));
            kite(b,m,foot,top,top.add(inset),foot.add(inset),DEEP_GLASS,a*.74);
            beam(b,m,top,foot,aim?.032:.043,source?GLASS:THREAD,a);
            if(!aim){
                var rung=mid.add(0,(source?1:-1)*h*.43,0);
                beam(b,m,rung,rung.add(inset.multiply(2.2)),.047,source?THREAD:GLASS,a*.86);
            }
            for(var end:new Vec3d[]{top,foot}){
                var tip=end.add(s.multiply(-sign*(source?.39:.27))).add(f.multiply((source?-1:1)*.07));
                beam(b,m,end,tip,.038,SEAM,a);
            }
        }
        if(source){
            double r=Math.max(.52,g.x*.50)*smooth(t);
            for(int j=0;j<5;j++){
                double angle=j*Math.TAU/5;
                beam(b,m,radial(center,f,s,angle,r,-h*.72),radial(center,f,s,angle+.28,r*.79,-h*.66),
                    .033,GLASS,a*(1-t));
            }
        }
    }
    private static void gate(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                             byte phase,boolean child,double t,double a,boolean low){
        if(hit(phase,child)){
            beam(b,m,at.add(s.multiply(-.20)).add(0,-.13,0),at.add(s.multiply(.20)).add(0,.18,0),.027,THREAD,a);
            return;
        }
        if(!child){
            if(phase!=TELEGRAPH)return;
            frame(b,m,at,s,UP,.26+.18*t,.24+.10*t,GLASS,a*.62);
            return;
        }
        if(g.z==0){
            var normal=f.normalize();
            if(normal.lengthSquared()<1e-6)normal=new Vec3d(0,0,1);
            var up=normal.crossProduct(s).normalize();
            if(up.lengthSquared()<1e-6)up=UP;
            double close=t<.24?Math.min(1,.45+t*2.3):1-.54*smooth(t);
            double w=Math.max(.24,g.x*.50)*close,h=Math.max(.43,g.y*.50)*close;
            frame(b,m,at,s,up,w,h,THREAD,a);
            // Thick jamb cheeks, not a nested second portal or a tint-only rectangle.
            for(int sign:new int[]{-1,1}){
                var foot=at.add(s.multiply(sign*w)).subtract(up.multiply(h*.78));
                var cap=at.add(s.multiply(sign*w)).add(up.multiply(h*.82));
                var inset=s.multiply(-sign*w*.27);
                kite(b,m,foot,cap,cap.add(inset),foot.add(inset),DEEP_GLASS,a*.73);
                beam(b,m,cap.add(inset),cap,.036,GLASS,a*.82);
            }
        }else if(phase==RELEASE||phase==UPDATE){
            Vec3d normal=f.lengthSquared()>0?f.normalize():new Vec3d(0,0,1);
            var nose=at.add(normal.multiply(.21));var tail=at.subtract(normal.multiply(.49));
            var upper=normal.crossProduct(s).normalize();
            if(upper.lengthSquared()<1e-6)upper=UP;
            kite(b,m,nose,at.add(s.multiply(.12)),tail,at.subtract(s.multiply(.095)),SEAM,a*.79);
            kite(b,m,nose,at.add(upper.multiply(.14)),tail,at.subtract(upper.multiply(.08)),DEEP_GLASS,a*.74);
            beam(b,m,tail,nose,.034,GLASS,a*.86);
        }
    }
    private static void frame(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d side,Vec3d up,double w,double h,int color,double a){
        var ul=at.subtract(side.multiply(w)).add(up.multiply(h));
        var ur=at.add(side.multiply(w)).add(up.multiply(h));
        var dl=at.subtract(side.multiply(w)).subtract(up.multiply(h));
        var dr=at.add(side.multiply(w)).subtract(up.multiply(h));
        beam(b,m,ul,ur,.042,color,a);beam(b,m,ur,dr,.033,color,a);
        beam(b,m,dr,dl,.036,color,a);beam(b,m,dl,ul,.035,color,a);
    }
    private static void sever(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d g,
                              byte phase,boolean child,double t,double a,boolean low){
        if(hit(phase,child)){
            for(int sign:new int[]{-1,1}){
                var q=at.add(s.multiply(sign*(.29-.15*t))).add(0,.10,0);
                beam(b,m,q,q.subtract(s.multiply(sign*.12)).add(f.multiply(.19)),.024,GLASS,a*.70);
            }
            return;
        }
        if(child)return;
        boolean aim=phase==TELEGRAPH;
        double l=g.z>1?g.z:22,w=g.x>1?g.x:8,h=Math.max(.9,g.y);
        double open=aim?.11+.08*t:smooth(clamp(t*3.8))*smooth(clamp((1-t)*3.0));
        int steps=low?6:11;
        for(int sign:new int[]{-1,1}){
            Vec3d prior=null,past=null;
            for(int n=0;n<=steps;n++){
                double u=n/(double)steps;
                double half=w*.5*open*(.51+.49*Math.sin(u*Math.PI));
                var spine=at.add(f.multiply(l*u)).add(s.multiply(sign*half)).add(0,-h*.12,.0);
                // Paired low slabs with offset teeth; stay within the existing lateral aperture.
                var far=spine.subtract(s.multiply(sign*(aim?.05:.38*open)))
                    .add(0,h*(n%3==0?.40:.18)*open,0);
                if(prior!=null){
                    beam(b,m,prior,spine,aim?.023:.045,sign<0?GLASS:THREAD,a*.93);
                    if(!aim&&open>.055){
                        kite(b,m,prior,spine,far,past,n%2==0?VOID:DEEP_GLASS,a*.61);
                        if(!low&&n%2==0)beam(b,m,past,far,.031,SEAM,a*.77);
                    }
                }
                prior=spine;past=far;
            }
        }
    }
}
