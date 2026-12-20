package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.beam;
import static com.arcanaworld.client.vfx.SpellMesh.kite;

import com.arcanaworld.network.SpellVisualPayload;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Authored prism and shadow silhouettes. Only packet phases and supplied anchors drive them. */
final class LightShadowArt {
    private static final Vec3d UP=new Vec3d(0,1,0);
    private static final int IVORY=0xfff4ce, GOLD=0xf9cb65, PEACH=0xffad76, GLASS=0xa9dcff;
    private static final int VIOLET=0x9b82d8, EDGE=0xdfc1fa, INK=0x302442, DUSK=0x5e3a86;
    private static final double TAU=Math.PI*2;
    private LightShadowArt(){}

    static void draw(BufferBuilder b, Matrix4f m, String id, byte phase, boolean child, Vec3d at,
                     Vec3d forward, Vec3d side, Vec3d dimensions, double age, double t, double alpha, boolean low){
        if(alpha<=0||phase==SpellVisualPayload.END)return;
        var ray=forward.lengthSquared()>1e-8?forward.normalize():new Vec3d(0,0,1);
        var flat=new Vec3d(ray.x,0,ray.z).normalize();
        if(flat.lengthSquared()<1e-8)flat=new Vec3d(0,0,1);
        var right=UP.crossProduct(flat).normalize();
        var cross=side.lengthSquared()>1e-8?side.normalize():right;
        boolean aim=phase==SpellVisualPayload.TELEGRAPH,impact=phase==SpellVisualPayload.IMPACT;
        boolean release=phase==SpellVisualPayload.RELEASE||phase==SpellVisualPayload.UPDATE;
        switch(id){
            case "light_beam_lance" -> lance(b,m,at,ray,cross,dimensions,t,alpha,aim,impact,release,low);
            case "light_purifying_bloom" -> bloom(b,m,at,flat,right,dimensions,t,alpha,aim,impact,release,child,low);
            case "light_solar_flare" -> flare(b,m,at,flat,right,dimensions,t,alpha,aim,impact,release,child,low);
            case "light_divine_retribution" -> pillar(b,m,at,dimensions,t,alpha,aim,impact,release,child,low);
            case "shadow_dagger_strike" -> dagger(b,m,at,ray,right,dimensions,t,alpha,aim,impact,release,low);
            case "shadow_grave_grasp" -> grasp(b,m,at,flat,right,dimensions,t,alpha,aim,impact,release,child,low);
            case "shadow_mirage_slash" -> mirage(b,m,at,flat,right,dimensions,t,alpha,aim,impact,release,child,low);
            case "shadow_eclipse_annihilation" -> eclipse(b,m,at,flat,right,dimensions,t,alpha,aim,impact,release,child,low);
            default -> { }
        }
    }

    private static void lance(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d d,
                              double t,double a,boolean aim,boolean impact,boolean release,boolean low){
        if(impact){
            flecks(b,m,at,IVORY,GLASS,t,a,low);
            return;
        }
        var u=f.crossProduct(s).normalize();
        if(u.lengthSquared()<1e-8)u=UP;
        var focus=aim?at.add(f.multiply(.29)):at;
        double o=aim?.18+.065*t:.21*(1-.55*t);
        var p=focus.add(u.multiply(o));
        var q=focus.add(s.multiply(o)).subtract(u.multiply(o*.44));
        var r=focus.subtract(s.multiply(o)).subtract(u.multiply(o*.44));
        var tip=focus.add(f.multiply(.26));
        beam(b,m,p,q,.018,IVORY,a*.85);
        beam(b,m,q,r,.012,GLASS,a*.7);
        beam(b,m,r,p,.018,GOLD,a*.85);
        // Small lit prism, not a flat reticle over the player’s view.
        if(!low){
            kite(b,m,p,q,tip,tip,GLASS,a*.30);
            kite(b,m,p,tip,r,r,GOLD,a*.23);
        }
        if(!release||d.z<=0)return;
        var end=at.add(f.multiply(d.z));
        double half=Math.clamp(d.x*.23,.036,.14)*(1-.47*t);
        // All bars terminate at the same clipped endpoint. No travelling projectile is fabricated.
        beam(b,m,at,end,half,IVORY,a*.87);
        if(!low){
            var edge=s.multiply(half*1.28);
            beam(b,m,at.add(edge),end,.019,GOLD,a*.70);
            beam(b,m,at.subtract(edge),end,.014,GLASS,a*.70);
        }
    }

    private static void bloom(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d d,
                              double t,double a,boolean aim,boolean impact,boolean release,boolean child,boolean low){
        if(child){
            if(!release||impact)return;
            aid(b,m,at,d.y,t,a,low);
            return;
        }
        if(!aim&&!release)return;
        int petals=low?5:8;
        double open=aim?.18+.29*t:.50+.63*t;
        var center=at.add(0,aim?.15:.10,0);
        for(int i=0;i<petals;i++){
            double ang=(i+(aim?0:.2*t))*TAU/petals;
            var dir=f.multiply(Math.cos(ang)).add(s.multiply(Math.sin(ang)));
            var across=UP.crossProduct(dir);
            var foot=center.add(dir.multiply(.12));
            var hip=center.add(dir.multiply(open*.63)).add(0,.12,0);
            var end=center.add(dir.multiply(open)).add(0,.29*(1-t),0);
            var wing=across.multiply(.13+.10*open);
            kite(b,m,foot,hip.subtract(wing),end,hip.add(wing),i%2==0?IVORY:GOLD,a*.38);
            var crest=hip.add(0,.075,0);
            beam(b,m,foot,crest,.018,GOLD,a*.70);
            beam(b,m,crest,end,.021,IVORY,a*.85);
            if(!low&&!aim)kite(b,m,crest,hip.add(wing),end,end,GLASS,a*.30);
        }
    }

    private static void flare(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d d,
                              double t,double a,boolean aim,boolean impact,boolean release,boolean child,boolean low){
        if(child){
            if(release&&d.y<0)aid(b,m,at,d.y,t,a,low);
            else if(impact)flecks(b,m,at,GOLD,PEACH,t,a,low);
            return;
        }
        if(!aim&&!release&&!impact)return;
        double r=extent(d.x,1,.26)*(aim?.78+.10*t:.91+.20*t);
        var base=at.add(0,.14+(aim?.26:.12),0);
        int n=low?9:15;
        for(int i=0;i<n;i++){
            double ang=i*TAU/n,w=TAU/n;
            var p=ring(base,f,s,ang,r);
            var q=ring(base,f,s,ang+w*.64,r);
            var tooth=ring(base,f,s,ang+w*.30,r*(aim?1.06:1+.20*(1-t)+.065*(i%2)))
                .add(0,aim?.10:.15+.26*(1-t),0);
            beam(b,m,p,q,.024+.012*(1-t),i%3==0?IVORY:GOLD,a*.82);
            if(!aim||i%3==0)kite(b,m,p,tooth,q,q,PEACH,a*(aim?.18:.40));
            if(!aim&&i%3==0){
                // Folded crown teeth tell the pulse from a thin UI-style ring.
                var ridge=p.lerp(q,.48).lerp(tooth,.52).add(0,.07,0);
                beam(b,m,ridge,tooth,.022,IVORY,a*.82);
                if(!low)kite(b,m,p,ridge,tooth,tooth,GOLD,a*.46);
            }
        }
    }

    private static void pillar(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d d,double t,double a,
                               boolean aim,boolean impact,boolean release,boolean child,boolean low){
        if(child){
            if(release&&d.y<=0)aid(b,m,at,d.y,t,a,low);
            else if(impact)flecks(b,m,at,GOLD,IVORY,t,a,low);
            return;
        }
        if(!aim&&!release&&!impact)return;
        double r=extent(d.x,4,1),h=Math.clamp(d.y,2,16);
        int count=low?4:8;
        for(int i=0;i<count;i++){
            double ang=(i+.5)*TAU/count;
            var dir=new Vec3d(Math.cos(ang),0,Math.sin(ang));
            var s=UP.crossProduct(dir).multiply(.19+.07*r);
            var bottom=at.add(dir.multiply(r*.90)).add(0,.10,0);
            beam(b,m,bottom.subtract(s),bottom.add(s),.045,GOLD,a*.79);
            if(aim){
                beam(b,m,bottom,bottom.add(0,.39+.42*t,0),.026,IVORY,a);
                continue;
            }
            double descend=Math.clamp(1-6*t,0,1);
            var foot=bottom.add(0,h*descend,0);
            var top=bottom.add(0,h,0).add(dir.multiply(-.24-.18*t));
            // Narrow descending crystal bevels instead of a contiguous canopy.
            var ridge=foot.lerp(top,.26).add(dir.multiply(-.12));
            beam(b,m,foot,ridge,.082,IVORY,a*.82);
            beam(b,m,ridge,top,.049,GOLD,a*.65);
            if(!low){
                var wing=s.multiply(.54);
                kite(b,m,foot.subtract(wing),foot,ridge,top.subtract(s.multiply(.20)),GOLD,a*.31);
                kite(b,m,foot,foot.add(wing),top.add(s.multiply(.20)),ridge,GLASS,a*.20);
            }
        }
    }

    private static void dagger(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double t,double a,
                               boolean aim,boolean impact,boolean release,boolean low){
        if(impact){
            var n=at.add(0,.17,0);
            beam(b,m,n.subtract(s.multiply(.18)).subtract(UP.multiply(.13)),n.add(s.multiply(.16)).add(0,.10,0),.028,EDGE,a*.8);
            if(!low)flecks(b,m,at,VIOLET,INK,t,a*.58,false);
            return;
        }
        if(!aim&&!release)return;
        var base=at.add(0,aim?.23:.16,0);
        double length=aim?.58:Math.max(.12,d.z);
        var seam=base.add(f.multiply(Math.min(.84,length*.22)));
        beam(b,m,base.subtract(s.multiply(.24)),seam.add(s.multiply(.17)).add(0,.17,0),.046,INK,a*.78);
        var edge=base.add(f.multiply(length));
        var shoulder=base.add(f.multiply(length*(aim?.32:.68)));
        var wing=s.multiply((aim?.12:Math.clamp(d.x*.18,.10,.29))*(1-.54*t));
        kite(b,m,base,shoulder.add(wing),edge,shoulder.subtract(wing),INK,a*.69);
        var bevel=shoulder.add(UP.multiply(.075));
        beam(b,m,base.add(0,.04,0),bevel,.026,EDGE,a*.86);
        beam(b,m,bevel,edge,.026,VIOLET,a*.84);
        if(!low)kite(b,m,base,shoulder.add(wing),edge,bevel,DUSK,a*.50);
    }

    private static void grasp(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double t,double a,
                              boolean aim,boolean impact,boolean release,boolean child,boolean low){
        if(child){
            if(release&&d.y==-4){
                claws(b,m,at,f,s,.30+Math.min(.32,d.x*.15),t,a,low);
            }else if(impact)flecks(b,m,at.add(0,-.34,0),VIOLET,INK,t,a*.69,low);
            return;
        }
        if(!aim&&!release)return;
        double r=extent(d.x,4,.68);
        int n=low?6:10;
        for(int i=0;i<n;i++){
            double ang=i*TAU/n;
            var outer=ring(at.add(0,.065,0),f,s,ang,r);
            var bend=ring(at.add(0,.09,0),f,s,ang+.22,r*.70);
            var middle=ring(at.add(0,.11,0),f,s,ang+.38,r*(aim?.56:.43));
            beam(b,m,outer,bend,.035,DUSK,a*.76);
            var raised=bend.add(0,aim?.05:.13+.09*(1-t),0);
            beam(b,m,bend,raised,.023,DUSK,a*.71);
            beam(b,m,raised,middle,.023,VIOLET,a*.76);
            if(!low&&!aim)kite(b,m,outer,raised,middle,middle,INK,a*.43);
        }
    }

    private static void mirage(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double t,double a,
                               boolean aim,boolean impact,boolean release,boolean child,boolean low){
        if(impact){
            flecks(b,m,at,EDGE,DUSK,t,a*.80,low);
            return;
        }
        if(aim){
            double r=extent(d.x,4.5,1);
            for(int i=0;i<3;i++){
                double ang=i*TAU/3;
                var p=ring(at.add(0,.10,0),f,s,ang,r);
                beam(b,m,p,p.add(0,.32+.22*t,0),.035,EDGE,a*.65);
            }
            return;
        }
        if(!release||!child)return;
        double l=d.z>1.1?d.z:4.5;
        var foot=at.add(f.multiply(.25*t)).add(0,.05,0);
        var waist=foot.add(0,.70,0);
        var shoulder=foot.add(0,1.10,0).add(f.multiply(.15));
        var head=foot.add(0,1.40,0).add(f.multiply(.17));
        kite(b,m,waist.subtract(s.multiply(.21)),waist.add(s.multiply(.21)),shoulder.add(s.multiply(.27)),shoulder.subtract(s.multiply(.27)),INK,a*.57);
        kite(b,m,head.subtract(s.multiply(.12)),head.add(s.multiply(.12)),head.add(0,.24,0).add(s.multiply(.11)),head.add(0,.24,0).subtract(s.multiply(.11)),DUSK,a*.61);
        var cut=foot.add(f.multiply(l)).add(0,.48,0);
        var bend=shoulder.add(f.multiply(l*.55)).add(s.multiply(.33)).add(0,.19,0);
        beam(b,m,shoulder.subtract(s.multiply(.20)),bend,.046,VIOLET,a*.84);
        beam(b,m,bend,cut,.027,EDGE,a*.77);
        if(!low){
            kite(b,m,shoulder,bend,cut,cut.subtract(s.multiply(.21)).add(0,-.03,0),INK,a*.39);
            // Eyes belong to the anchored mirage silhouette, not to a generic impact.
            var brow=head.add(0,.10,0).add(f.multiply(.024));
            for(int sign:new int[]{-1,1}){
                beam(b,m,brow.add(s.multiply(sign*.033)),brow.add(s.multiply(sign*.096)),.012,EDGE,a*.74);
            }
        }
    }

    private static void eclipse(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,Vec3d d,double t,double a,
                                boolean aim,boolean impact,boolean release,boolean child,boolean low){
        if(impact){
            flecks(b,m,at,VIOLET,EDGE,t,a*.60,low);
            return;
        }
        double r=extent(d.x,14,1);
        var base=at.add(0,.08,0);
        if(child&&release){
            var from=base.subtract(f.multiply(r*.91)).add(s.multiply(.32)).add(0,.13,0);
            var knee=base.add(f.multiply(r*.23)).subtract(s.multiply(.35)).add(0,.40,0);
            var to=base.add(f.multiply(r*.94)).add(s.multiply(.75)).add(0,.14,0);
            beam(b,m,from,knee,.073,INK,a*.72);
            beam(b,m,knee,to,.054,VIOLET,a*.81);
            if(!low){
                var bevel=knee.add(0,.18,0);
                kite(b,m,from,bevel,to,knee,DUSK,a*.48);
                beam(b,m,bevel,to,.022,EDGE,a*.73);
            }
            return;
        }
        if(child||!aim&&!release)return;
        int count=low?18:28;
        for(int i=0;i<count;i++){
            // A permanent gap is part of the silhouette, not a fabricated pulse.
            if(i>=count*.36&&i<=count*.59)continue;
            double q=i*TAU/count,w=TAU/count;
            var p=ring(base,f,s,q,r);
            var end=ring(base,f,s,q+w*.85,r);
            // Keep the true perimeter; the facets only occupy the inside lip.
            beam(b,m,p,end,.036,i%3==0?EDGE:VIOLET,a*(aim?.51:.74));
            if(i%3==0){
                var lip=ring(base,f,s,q+w*.35,r*.954).add(0,aim?.12:.24,0);
                beam(b,m,p,lip,.025,DUSK,a*.72);
                if(!low)kite(b,m,p,lip,end,end,INK,a*(aim?.30:.57));
            }
        }
    }

    private static void aid(BufferBuilder b,Matrix4f m,Vec3d at,double event,double t,double a,boolean low){
        if(event==0){
            int n=low?2:4;
            for(int i=0;i<n;i++){
                double ang=i*TAU/n;
                var side=new Vec3d(Math.cos(ang),0,Math.sin(ang));
                var stem=at.add(side.multiply(.25-.12*t)).add(0,.25+.62*t+i*.084,0);
                kite(b,m,stem,stem.add(side.multiply(.16)).add(0,.11,0),stem.add(0,.26,0),stem.subtract(side.multiply(.05)).add(0,.13,0),i%2==0?IVORY:GOLD,a*.75);
            }
        }else if(event==-1){
            // Only an explicit cleanse receipt uses a broken dark fleck.
            flecks(b,m,at.add(0,.47,0),INK,GLASS,t,a*.74,low);
        }else if(event==-2){
            flecks(b,m,at.add(0,.15,0),GOLD,PEACH,t,a*.64,low);
        }else if(event==-3){
            for(int i:new int[]{-1,1}){
                var p=at.add(i*.34,.62,0);
                beam(b,m,p,p.add(0,.31,0),.036,GLASS,a*.82);
                beam(b,m,p,p.add(-i*.21,-.11,0),.033,IVORY,a*.82);
            }
        }
    }

    private static void claws(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d s,double r,double t,double a,boolean low){
        int n=low?3:5;
        for(int i=0;i<n;i++){
            double ang=i*TAU/n;
            var heel=ring(at,f,s,ang,r).add(0,.045,0);
            var knuckle=ring(at,f,s,ang+.10,r*.96).add(0,.22,0);
            var tip=ring(at,f,s,ang+.18,r*(.72+.10*t)).add(0,.39,0);
            beam(b,m,heel,knuckle,.066,INK,a*.83);
            beam(b,m,knuckle,tip,.055,DUSK,a*.87);
            beam(b,m,knuckle.add(0,.04,0),tip.add(0,.04,0),.019,EDGE,a*.74);
        }
    }

    private static void flecks(BufferBuilder b,Matrix4f m,Vec3d at,int color,int trim,double t,double a,boolean low){
        int n=low?3:6;
        for(int i=0;i<n;i++){
            double ang=i*2.399963;
            var f=new Vec3d(Math.cos(ang),0,Math.sin(ang));
            var p=at.add(f.multiply(.13+.37*t)).add(0,.016+i*.058+.20*t,0);
            var q=p.add(f.multiply(.13)).add(0,.11+.10*(i%2),0);
            beam(b,m,p,q,i%2==0?.020:.014,i%2==0?color:trim,a*.68);
        }
    }
    private static Vec3d ring(Vec3d at,Vec3d f,Vec3d s,double ang,double r){
        return at.add(f.multiply(Math.cos(ang)*r)).add(s.multiply(Math.sin(ang)*r));
    }
    private static double extent(double width,double fallback,double factor){
        return width>1.01?Math.clamp(width*.5,.28,16)*factor:fallback*factor;
    }
}
