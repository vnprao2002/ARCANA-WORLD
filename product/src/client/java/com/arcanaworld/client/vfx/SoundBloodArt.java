package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import static com.arcanaworld.network.SpellVisualPayload.*;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Eight world-space silhouettes keyed to server events, not client guesses at damage or control. */
final class SoundBloodArt {
    private static final int CYAN=0x8ce9e4, PALE=0xe4ffed, TEAL=0x4195a4, HAZE=0x9ccfd8, INDIGO=0x716ad5;
    private static final int SCARLET=0xe2475b, RUBY=0x941c43, ROSE=0xff92a0, WINE=0x541636, COAL=0x46243a;
    private static final Vec3d UP=new Vec3d(0,1,0);
    private SoundBloodArt(){}

    static void draw(BufferBuilder b,Matrix4f m,String id,byte phase,boolean child,Vec3d at,Vec3d forward,Vec3d side,
                     Vec3d dimensions,double age,double t,double alpha,boolean low){
        if(phase==END)return;
        var v=forward.normalize();
        var f=new Vec3d(v.x,0,v.z).normalize();
        if(f.lengthSquared()<1e-6)f=new Vec3d(0,0,1);
        if(v.lengthSquared()<1e-6)v=f;
        var s=new Vec3d(-f.z,0,f.x);
        var beamSide=new Vec3d(side.x,0,side.z).normalize();
        if(beamSide.lengthSquared()<1e-6)beamSide=s;
        t=Math.clamp(t,0,1);alpha=Math.clamp(alpha,0,255);
        switch(id){
            case "sound_ripple_dart"->ripple(b,m,phase,child,at,f,s,dimensions,t,alpha,low);
            case "sound_barrier_wall"->dome(b,m,phase,child,at,dimensions,age,t,alpha,low);
            case "sound_resonance_shatter"->resonance(b,m,phase,child,at,f,s,dimensions,t,alpha,low);
            case "sound_cacophony_ruin"->cacophony(b,m,phase,child,at,f,s,dimensions,age,t,alpha,low);
            case "blood_spike_lance"->lance(b,m,phase,child,at,v,beamSide,dimensions,age,t,alpha,low);
            case "blood_tether_curse"->tether(b,m,phase,child,at,v,beamSide,dimensions,age,t,alpha,low);
            case "blood_boiling_surge"->surge(b,m,phase,child,at,s,dimensions,age,t,alpha,low);
            case "blood_crimson_dragon"->dragon(b,m,phase,child,at,v,f,s,dimensions,age,t,alpha,low);
            default->{}
        }
    }

    /** Flat pressure fans with an open center; the small broken rune is an explicitly acknowledged interruption. */
    private static void ripple(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double t,double a,boolean low){
        if(child){
            if(statusCue(phase,d)){
                for(int sign:new int[]{-1,1}){
                    var p=at.add(s.multiply(sign*.26)).add(0,.22- .13*t,0);
                    beam(b,m,p.add(s.multiply(sign*.12)).add(0,.22,0),p,.027,PALE,a);
                    beam(b,m,p,p.add(s.multiply(-sign*.11)).add(0,-.12,0),.027,TEAL,a);
                }
            }
            return;
        }
        if(phase!=TELEGRAPH&&phase!=RELEASE&&phase!=UPDATE)return;
        boolean windup=phase==TELEGRAPH;
        double length=Math.clamp(d.z>0?d.z:12,1,14);
        int count=windup?1:2, segments=low?6:12;
        for(int band=0;band<count;band++){
            double reach=windup?.82+.48*t:length*Math.clamp(.12+t*1.03-band*.15,.12,.98);
            for(int i=0;i<segments;i++){
                double u=2.0*i/segments-1,w=2.0*(i+1)/segments-1;
                if(Math.abs(u+w)<.18)continue;
                var p=fan(at,f,s,reach,u,band);
                var q=fan(at,f,s,reach,w,band);
                beam(b,m,p,q,.025+.017*Math.abs(u),band==0?PALE:CYAN,a*(windup?.55:.95-band*.28));
                if(i%2==0)beam(b,m,p,p.subtract(f.multiply(.17+.18*Math.abs(u))),.014,TEAL,a*.65);
            }
        }
    }
    private static Vec3d fan(Vec3d at,Vec3d f,Vec3d s,double reach,double u,int band){
        double x=u*Math.tan(Math.PI/8)*reach;
        return at.add(f.multiply(reach-.13*reach*u*u)).add(s.multiply(x)).add(0,-.31+u*u*.14+band*.20,0);
    }

    /** Thin, open bell ribs: no filled shield surface or false hard collision. */
    private static void dome(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d d,double age,double t,double a,boolean low){
        if(child){
            if(phase!=RELEASE||d.z!=0)return;
            int ticks=low?6:10;
            for(int i=0;i<ticks;i++){
                double q=i*Math.TAU/ticks;
                var p=at.add(Math.cos(q)*(.10+.52*t),.07,Math.sin(q)*(.10+.52*t));
                beam(b,m,p,p.add(Math.cos(q)*.10,.10,Math.sin(q)*.10),.019,PALE,a*(1-t));
            }
            return;
        }
        if(phase==IMPACT)return;
        double r=Math.clamp(d.x>0?d.x*.5:3.5,1,5);
        if(phase==TELEGRAPH)r*=.64+.27*t;
        var base=at.add(0,-.90,0);
        int tiers=low?2:4, segments=low?10:20;
        for(int tier=0;tier<tiers;tier++){
            double lat=(tier+.35)/(tiers+1.4)*1.34;
            double row=r*Math.cos(lat), y=r*Math.sin(lat);
            for(int i=0;i<segments;i++){
                if((i+2*tier)%5==4)continue;
                double q=Math.TAU*i/segments,rq=Math.TAU*(i+.72)/segments;
                beam(b,m,radial(base,q,row,y),radial(base,rq,row,y),tier==0?.026:.017,tier==0?CYAN:HAZE,
                    a*(.38+.12*Math.sin(age*.19+i*.53))*(phase==TELEGRAPH?.70:1));
            }
        }
        if(!low)for(int i=0;i<6;i++){
            double q=i*Math.TAU/6;
            var p=radial(base,q,r,.01);
            beam(b,m,p,p.add(0,.24,0),.022,PALE,a*.55);
        }
    }

    /** Interference opens angular fractures at the selected center. No armor-break icon on a generic hit. */
    private static void resonance(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double t,double a,boolean low){
        if(child){
            if(statusCue(phase,d)){
                var ridge=at.add(0,.72,0);var elbow=ridge.add(s.multiply(.17));
                beam(b,m,ridge.add(s.multiply(-.30)).add(0,.10,0),elbow,.029,PALE,a);
                beam(b,m,elbow,elbow.add(s.multiply(-.09)).add(0,-.21,0),.027,INDIGO,a);
                beam(b,m,elbow.add(0,-.29,0),elbow.add(s.multiply(.10)).add(0,-.34,0),.026,PALE,a);
            }
            return;
        }
        if(phase==IMPACT)return;
        boolean winding=phase==TELEGRAPH;
        double r=Math.clamp(d.x>0?d.x*.5:5,1,6);
        double spread=winding?.27+.41*t:.16+.84*Math.sin(Math.PI*.5*t);
        var base=at.add(0,winding?.1:.19,0);
        int spokes=low?6:10;
        for(int i=0;i<spokes;i++){
            double q=i*Math.TAU/spokes+.16;
            var start=radial(base,q,r*.11*spread,0);
            var knot=radial(base,q+.19*Math.sin(i*2.1),r*.41*spread,.17);
            var tip=radial(base,q-.09*Math.cos(i*1.8),r*spread,(-1+i%3)*.10);
            beam(b,m,start,knot,.030,PALE,a*.87);
            beam(b,m,knot,tip,.037,winding?TEAL:CYAN,a*.80);
            if(!low&&!winding){
                var splinter=radial(base,q+(i%2==0?.19:-.21),r*.71*spread,.12);
                beam(b,m,knot,splinter,.020,INDIGO,a*.70);
            }
        }
        for(int i:new int[]{-1,1}){
            var near=base.add(s.multiply(i*(.38+.32*t))).add(f.multiply(-r*.27));
            var mid=base.add(s.multiply(i*.25)).add(0,.23,0);
            var end=base.add(s.multiply(-i*.70)).add(f.multiply(r*.29));
            beam(b,m,near,mid,.019,INDIGO,a*.83);
            beam(b,m,mid,end,.019,INDIGO,a*.60);
        }
    }

    /** Suspended organ-wing bands fold down in one scored release (never repeated fabricated damage). */
    private static void cacophony(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double age,double t,double a,boolean low){
        if(child||phase==IMPACT)return;
        boolean gather=phase==TELEGRAPH;
        double r=Math.clamp(d.x>0?d.x*.5:14,3,16);
        double fold=gather?0:Math.sin(Math.PI*.5*t);
        int pairs=low?3:5;
        for(int sign:new int[]{-1,1})for(int j=1;j<=pairs;j++){
            double q=j/(double)pairs;
            var foot=at.add(s.multiply(sign*r*q*(.27+.66*fold))).add(f.multiply(r*(.12-.25*q))).add(0,-.74,0);
            var elbow=foot.add(s.multiply(sign*(.32+1.26*q))).add(f.multiply(.58+q)).add(0,(.68+2.39*q)*(1-.74*fold),0);
            var edge=elbow.add(s.multiply(sign*(.50+1.04*q))).add(f.multiply(-.75*q)).add(0,.62*(1-fold),0);
            beam(b,m,foot,elbow,.041,INDIGO,a*(.56+.18*Math.sin(age*.12+j)));
            beam(b,m,elbow,edge,.059,PALE,a*(.80-.17*fold));
            for(int k=1;k<=(low?2:3);k++){
                double h=k*.21;
                beam(b,m,foot.lerp(elbow,h),foot.lerp(elbow,h+.17).add(s.multiply(sign*.48)),.024,CYAN,a*.68);
            }
        }
        if(!gather){
            int steps=low?14:24;
            for(int i=0;i<steps;i++){
                double q=i*Math.TAU/steps;
                double reach=r*(.21+.79*fold);
                beam(b,m,radial(at,q,reach,-.75),radial(at,q+.63*Math.TAU/steps,reach,-.71),.026,CYAN,a*.65*(1-.59*fold));
            }
        }
    }

    /** A triangular cast head, three sharp planes and a sparse geometrical tail. */
    private static void lance(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double age,double t,double a,boolean low){
        if(phase==IMPACT)return; // ordinary hit does not prove Bleed was applied
        if(child&&statusCue(phase,d)){
            var p=at.add(0,.27-.37*t,0);
            diamond(b,m,p,s,UP,.16,.25,RUBY,ROSE,a);
            return;
        }
        boolean cast=phase==TELEGRAPH;
        if(!child&&!cast)return;
        double scale=cast?.35+.26*t:1;
        var u=normal(f,s);
        var nose=at.add(f.multiply(.63*scale));
        var stem=at.subtract(f.multiply(1.84*scale));
        var body=at.subtract(f.multiply(.15*scale));
        var p=body.add(s.multiply(.33*scale));
        var q=body.add(s.multiply(-.18*scale)).add(u.multiply(.25*scale));
        var r=body.add(s.multiply(-.18*scale)).add(u.multiply(-.27*scale));
        tri(b,m,nose,p,q,SCARLET,a*.84);
        tri(b,m,nose,q,r,ROSE,a*.70);
        tri(b,m,nose,r,p,RUBY,a*.78);
        tri(b,m,stem,p,q,WINE,a*.75);
        beam(b,m,nose,stem,.038*scale,ROSE,a*.91);
        int trail=low?4:7;
        for(int i=0;i<trail;i++){
            double x=i/(double)trail,y=(i+1.)/trail;
            var from=tail(stem,f,s,u,x,age,scale);
            var to=tail(stem,f,s,u,y,age,scale);
            beam(b,m,from,to,.034*(1-x)*scale,SCARLET,a*(.63-.55*x));
        }
    }

    /** A link is never inferred from a cast; only a child RELEASE or UPDATE can define endpoints. */
    private static void tether(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double age,double t,double a,boolean low){
        if(!child){
            if(phase==TELEGRAPH){
                var center=at.add(f.multiply(.35)).add(0,.03,0);
                diamond(b,m,center,s,UP,.19+.08*t,.15,COAL,ROSE,a*.78);
            }
            return;
        }
        if(phase==IMPACT||d.z<=.02)return;
        double length=Math.min(d.z,18);
        var u=normal(f,s);
        boolean transfer=d.y>.5;
        if(transfer){
            // Travel on the existing rope only after accepted redirected damage.
            var knot=rope(at,f,s,u,length,Math.clamp(t,0,1),age);
            var trailing=knot.subtract(f.multiply(.36));
            diamond(b,m,knot,s,u,.11,.11,SCARLET,ROSE,a*.96);
            beam(b,m,knot,trailing,.043,ROSE,a*.90);
            return;
        }
        int steps=low?9:17;
        for(int i=0;i<steps;i++){
            var p=rope(at,f,s,u,length,i/(double)steps,age);
            var q=rope(at,f,s,u,length,(i+1.)/steps,age);
            beam(b,m,p,q,.043,RUBY,a*.83);
            if(!low)beam(b,m,p.add(u.multiply(.046)),q.add(u.multiply(.046)),.017,ROSE,a*.73);
        }
        diamond(b,m,at,s,u,.115,.125,WINE,ROSE,a);
        diamond(b,m,at.add(f.multiply(length)),s,u,.125,.145,WINE,ROSE,a);
    }
    private static Vec3d rope(Vec3d at,Vec3d f,Vec3d s,Vec3d u,double length,double v,double age){
        double envelope=Math.sin(Math.PI*v);
        return at.add(f.multiply(length*v)).add(s.multiply(.15*envelope*Math.sin(8*v-age*.14))).add(u.multiply(-.22*envelope));
    }

    /** Vesicles compress, tear open and dissipate as short abstract crimson steam. */
    private static void surge(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d s,Vec3d d,double age,double t,double a,boolean low){
        if(child){
            if(statusCue(phase,d)){
                for(int side:new int[]{-1,1}){
                    var base=at.add(s.multiply(.19*side));
                    beam(b,m,base,base.add(s.multiply(.29*side)).add(0,.15-.12*t,0),.032,RUBY,a);
                }
            }
            return;
        }
        if(phase==IMPACT)return;
        boolean windup=phase==TELEGRAPH;
        double r=Math.clamp(d.x>0?d.x*.5:5,1,6);
        int pockets=low?7:13;
        for(int j=0;j<pockets;j++){
            double theta=j*2.399963, reach=r*(.28+.66*Math.sqrt((j+1.)/pockets))*(windup?1-.26*t:.78+.22*t);
            var p=radial(at,theta,reach,.065);
            var tangential=new Vec3d(-Math.sin(theta),0,Math.cos(theta));
            var outward=new Vec3d(Math.cos(theta),0,Math.sin(theta));
            double breadth=(windup?.28:.38+.17*t)*(1+.16*Math.sin(j*2.7+age*.4));
            var front=p.add(outward.multiply(.75*breadth));var lip=p.add(tangential.multiply(breadth));
            var heel=p.subtract(outward.multiply(.78*breadth));var far=p.subtract(tangential.multiply(breadth));
            kite(b,m,front,lip,heel,far,WINE,a*.42);
            beam(b,m,front,lip,.031,SCARLET,a*.87);beam(b,m,far,front,.027,RUBY,a*.81);
            if(!windup){
                double h=Math.sin(Math.PI*Math.min(1,t*.85))*(.52+.63*(j%3)*.31);
                var fold=p.add(outward.multiply(.083)).add(0,.16+h,0);
                var tip=fold.add(tangential.multiply((j%2==0?1:-1)*(.10+.38*t))).add(0,.16,0);
                tri(b,m,lip,fold,heel,SCARLET,a*.40);
                beam(b,m,heel,fold,.041,RUBY,a*.85);
                beam(b,m,fold,tip,.024,ROSE,a*.79);
            }
        }
    }

    /** Broad rectangular dragon muzzle with paired cheek plates, split jaw and a tapering segmented mane. */
    private static void dragon(BufferBuilder b,Matrix4f m,byte phase,boolean child,Vec3d at,Vec3d f,Vec3d flat,Vec3d s,Vec3d d,double age,double t,double a,boolean low){
        if(child){
            if(phase==RELEASE&&d.y<0){
                var p=at.add(f.multiply(Math.min(24,Math.max(0,d.z))*t));
                diamond(b,m,p,s,UP,.23,.34,ROSE,PALE,a*.92);
                beam(b,m,p,p.subtract(f.multiply(.44)),.040,SCARLET,a*.78);
            }else if(phase==RELEASE&&d.z>.01){
                var from=at.add(f.multiply(.17+.29*t)).add(0,.16,0);
                var tip=from.add(f.multiply(Math.min(2.6,d.z)*(.50+.37*t)));
                beam(b,m,from,tip,.059,ROSE,a*.87);
                beam(b,m,from.add(s.multiply(.22)),tip.add(s.multiply(.32)),.039,SCARLET,a*.68);
                beam(b,m,from.subtract(s.multiply(.19)),tip.subtract(s.multiply(.27)),.032,RUBY,a*.63);
            }
            return;
        }
        if(phase==IMPACT)return;
        double half=Math.clamp(d.x>0?d.x*.5:2.25,1.1,2.5);
        if(phase==TELEGRAPH){
            for(int sign:new int[]{-1,1}){
                var wing=at.add(s.multiply(sign*half*(.64+.20*t))).add(0,.18,0);
                var clasp=at.add(flat.multiply(1+.8*t)).add(s.multiply(sign*.40)).add(0,.37,0);
                beam(b,m,wing,clasp,.040,RUBY,a*.71);
                beam(b,m,clasp,clasp.add(flat.multiply(.36)).add(0,.30,0),.036,ROSE,a*.78);
            }
            return;
        }
        var up=normal(f,s);
        var root=at.add(f.multiply(.22)).add(up.multiply(.06));
        double mouth=.09+.08*Math.sin(age*.47);
        var jawFront=root.add(f.multiply(1.02)).subtract(up.multiply(.38+mouth));
        var jawBack=root.subtract(f.multiply(.62)).subtract(up.multiply(.31));
        var cap=root.add(f.multiply(.94)).add(up.multiply(.40));
        var brow=root.subtract(f.multiply(.29)).add(up.multiply(.72));
        double snout=half*.48,cheek=half*.82;
        kite(b,m,cap.subtract(s.multiply(snout)),cap.add(s.multiply(snout)),brow.add(s.multiply(cheek)),brow.subtract(s.multiply(cheek)),SCARLET,a*.79);
        kite(b,m,jawFront.subtract(s.multiply(snout*.87)),jawFront.add(s.multiply(snout*.87)),
            jawBack.add(s.multiply(cheek*.71)),jawBack.subtract(s.multiply(cheek*.71)),WINE,a*.89);
        for(int sign:new int[]{-1,1}){
            var wing=s.multiply(sign);
            var tip=cap.add(wing.multiply(snout));
            var face=brow.add(wing.multiply(cheek));
            var eye=face.add(f.multiply(.22)).add(up.multiply(-.11));
            kite(b,m,tip,face,jawBack.add(wing.multiply(cheek*.71)),jawFront.add(wing.multiply(snout*.87)),RUBY,a*.81);
            beam(b,m,eye,eye.add(f.multiply(.36)).subtract(up.multiply(.10)),.068,ROSE,a*.95);
            var crest=face.subtract(f.multiply(.88)).add(wing.multiply(.19)).add(up.multiply(.56));
            tri(b,m,face,crest,face.add(wing.multiply(-.20)).subtract(f.multiply(.47)),ROSE,a*.69);
            for(int i=0;i<(low?3:6);i++){
                double u=i/(double)(low?3:6);
                var base=root.subtract(f.multiply(.76+u*3.15)).add(wing.multiply(cheek*(1-.52*u)));
                var hair=base.subtract(f.multiply(.70+.36*u)).add(wing.multiply((.29+.27*Math.sin(age*.45+u*8))*(1-u))).add(up.multiply(.37*(1-u)));
                tri(b,m,base,hair,base.subtract(wing.multiply(.36)).add(up.multiply(.18)),u<.49?SCARLET:WINE,a*(.85-.50*u));
                beam(b,m,base,hair,.030,ROSE,a*(.75-.52*u));
            }
        }
    }

    private static boolean statusCue(byte phase,Vec3d d){
        return (phase==RELEASE||phase==UPDATE)&&(d.y<0||d.z<0);
    }
    private static Vec3d radial(Vec3d at,double angle,double radius,double y){
        return at.add(Math.cos(angle)*radius,y,Math.sin(angle)*radius);
    }
    private static Vec3d tail(Vec3d at,Vec3d f,Vec3d s,Vec3d u,double x,double age,double scale){
        return at.subtract(f.multiply(x*1.43*scale))
            .add(s.multiply(Math.sin(age*.36+x*7)*x*.27*scale))
            .subtract(u.multiply(.32*x*x*scale));
    }
    private static Vec3d normal(Vec3d f,Vec3d s){
        var u=s.crossProduct(f).normalize();
        if(u.lengthSquared()<1e-6)return UP;
        return u.y<0?u.negate():u;
    }
    private static void tri(BufferBuilder b,Matrix4f m,Vec3d p,Vec3d q,Vec3d r,int rgb,double a){
        kite(b,m,p,q,r,r,rgb,a);
    }
    private static void diamond(BufferBuilder b,Matrix4f m,Vec3d p,Vec3d s,Vec3d u,double w,double h,int fill,int highlight,double alpha){
        var l=p.subtract(s.multiply(w));var top=p.add(u.multiply(h));var r=p.add(s.multiply(w));var low=p.subtract(u.multiply(h*.69));
        kite(b,m,l,top,r,low,fill,alpha*.68);
        beam(b,m,l,top,.017,highlight,alpha*.89);
        beam(b,m,top,r,.017,highlight,alpha*.79);
    }
}
