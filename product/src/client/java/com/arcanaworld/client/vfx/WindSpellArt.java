package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Shaped wind, drawn from spell snapshots. No particles, target selection, or collision here. */
final class WindSpellArt {
    private static final Vec3d UP=new Vec3d(0,1,0);
    private static final int AIR=0xdaf8ed, MINT=0x77c0b4, JADE=0x3e7886, FROST=0xbacfe0;
    private WindSpellArt(){}

    static void razor(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d forward,Vec3d side,Vec3d g,
                      double t,double a,boolean windup,boolean impact,boolean low){
        var up=forward.crossProduct(side).normalize();
        if(up.lengthSquared()<1e-8)up=UP;
        if(impact){
            for(int i=0;i<(low?2:4);i++){
                double angle=.45+i*Math.PI/2,rad=.10+.54*t;
                var away=side.multiply(Math.cos(angle)).add(up.multiply(Math.sin(angle)));
                var p=at.add(away.multiply(rad)).subtract(forward.multiply(.18*t));
                bevel(b,m,p,away,forward,.12*(1-t),.094,.035,.035,AIR,a*.94*(1-t));
            }
            return;
        }
        double width=windup?.56:g.x>0?g.x*.5:.90;
        int steps=low?4:6;
        // Thick, stepped blade with swept-back tips rather than two parallel lines.
        for(int i=0;i<steps;i++){
            double start=2.0*i/steps-1,end=2.0*(i+1)/steps-1,mid=(start+end)*.5;
            double step=Math.floor(Math.abs(mid)*3+.5)/3;
            double reach=.22*(1-step), rise=mid*.12, half=(end-start)*width*.47;
            var p=at.add(side.multiply(mid*width)).add(forward.multiply(reach)).add(up.multiply(rise));
            bevel(b,m,p,side,forward,half,windup?.060:.118,.066*(1-.35*step),.032,
                    i==steps/2||i==steps/2-1?AIR:MINT,a*(windup?.70:.93));
        }
    }

    static void wake(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d facing,Vec3d side,Vec3d g,
                     double age,double a,boolean windup){
        // RELEASE and UPDATE are based on Minecraft's actual resolved move, never a predicted dash.
        double step=windup?.56:Math.max(0,g.z);
        if(step<.025)return;
        double flank=Math.min(.64,Math.max(.28,g.x*.40));
        for(int sign=-1;sign<=1;sign+=2){
            var root=at.add(side.multiply(sign*flank)).add(0,.24,0);
            var out=side.multiply(sign);
            for(int i=0;i<3;i++){
                double portion=(i+.5)/3, ripple=.046*Math.sin(age*.72+i);
                var p=root.subtract(facing.multiply(step*portion)).add(out.multiply(.047*i))
                        .add(0,portion*.26+ripple,0);
                bevel(b,m,p,facing,out,step*.153,.065,.052,.026,
                        i==0?AIR:i==1?MINT:FROST,a*(.93-.17*i));
            }
        }
    }

    static void typhoon(BufferBuilder b,Matrix4f m,Vec3d at,double radius,double age,double a,
                        boolean windup,boolean low){
        double r=windup?.55:radius;
        if(r<=0)return;
        // Each of the server's four children keeps its own center and spirals upward in a tight screw.
        // Gaps break the contour so a grouped vortex doesn't look like four opaque cylinders.
        int steps=low?5:8;
        for(int i=0;i<steps;i++){
            double u=(i+.45)/steps,angle=age*.27+u*5.35;
            var normal=radial(angle);
            var tangent=tangent(normal);
            var p=at.add(normal.multiply(r*(.17+u*.63))).add(0,-.13+u*(windup?.70:1.62),0);
            bevel(b,m,p,tangent,normal,Math.min(.42,r*.28),Math.min(.15,r*.10),
                    (windup?.07:.12)+.054*u,-.072,i%4==0?AIR:MINT,a*(.59+.31*u));
            if(!low&&!windup&&i%2==0){
                var rear=p.subtract(tangent.multiply(.38)).add(0,-.08,0);
                bevel(b,m,rear,tangent,normal,.10,.047,.055,0,JADE,a*.42);
            }
        }
    }

    static void tempest(BufferBuilder b,Matrix4f m,Vec3d at,double r,double age,double t,double a,
                        boolean windup,boolean pulse,boolean low){
        if(r<=0)return;
        if(pulse){
            suction(b,m,at,r,t,a,low);
            return;
        }
        // The server selects a hexagon with its first face normal on +X. The outlines never rotate
        // with the air; interruptions and expiry still remove them through the packet lifecycle.
        edge(b,m,at,r,a,windup,low);
        if(windup){
            int count=low?3:6;
            for(int i=0;i<count;i++){
                var n=radial(i*Math.TAU/count-age*.14);
                var p=at.add(n.multiply(Math.min(2.5,r*(.22-.12*t)))).add(0,.55+.5*t,0);
                bevel(b,m,p,tangent(n),n,.23,.079,.09,.07,MINT,a*.85);
            }
            return;
        }
        double opening=Math.min(1,.34+age*.15), closing=1-.40*Math.clamp((t-.77)/.23,0,1);
        double scale=Math.min(1,r/6);
        int count=low?6:9,steps=low?3:4;
        for(int j=0;j<count;j++){
            double orbit=j*Math.TAU/count+age*.114;
            double pitch=.32*Math.sin(orbit*2.0+age*.105);
            for(int k=0;k<steps;k++){
                // Air climbs and banks inward in a stepped crest. Its bright tip has a dark
                // side wall, so the lapse from flat sheet to physical shape reads even head-on.
                double u=k/(double)(steps-1), ang=orbit+.20*u;
                var n=radial(ang);
                var p=at.add(n.multiply(r*(.72-.18*u))).add(0,.68+scale*opening*
                        ((.14+pitch)+2.12*u+.36*Math.sin(j*.91)),0);
                bevel(b,m,p,tangent(n),n,scale*(.40+.29*Math.sin(u*Math.PI)),scale*(.15-.053*u),
                        scale*(.14+.17*u)*opening,scale*(.15+.052*u),
                        k==steps-1?AIR:k%2==0?MINT:FROST,a*closing*(.60+.22*u));
            }
        }
    }

    private static void edge(BufferBuilder b,Matrix4f m,Vec3d at,double r,double a,boolean windup,boolean low){
        for(int j=0;j<6;j++){
            var v=at.add(radial((j+.5)*Math.TAU/6).multiply(r)).add(0,.13,0);
            var w=at.add(radial((j+1.5)*Math.TAU/6).multiply(r)).add(0,.13,0);
            var line=w.subtract(v).normalize();
            double length=Math.min(r*.18,1.15);
            tick(b,m,v,at,v.add(line.multiply(length)),a*(windup?.95:.77),windup?.024:.032);
            tick(b,m,w,at,w.subtract(line.multiply(length)),a*(windup?.95:.77),windup?.024:.032);
            if(!low&&r>3)tick(b,m,v.lerp(w,.43),at,v.lerp(w,.57),a*.45,.022);
        }
    }

    private static void tick(BufferBuilder b,Matrix4f m,Vec3d start,Vec3d inside,Vec3d end,double a,double width){
        // Suppress only the segments nearest the camera, not an entire sector or spell.
        var d=end.subtract(start);
        double u=Math.clamp(-start.dotProduct(d)/Math.max(d.lengthSquared(),1e-9),0,1);
        double fade=clearance(start.add(d.multiply(u)),.12);
        if(fade<=0)return;
        // Thin ground strokes, with no transparent sheet joining them through the center.
        var midpoint=start.lerp(end,.5);
        var to=inside.subtract(midpoint).normalize().multiply(width);
        if(to.lengthSquared()<1e-10)to=tangent(d.normalize()).multiply(width);
        kite(b,m,start,end,end.add(to),start.add(to),MINT,a*fade);
    }

    private static void suction(BufferBuilder b,Matrix4f m,Vec3d at,double r,double t,double a,boolean low){
        int count=low?4:6;
        double scale=Math.min(1,r/6), shrink=1-Math.pow(1-t,2);
        double energy=Math.min(1,.45+3*t)*(1-t);
        for(int j=0;j<count;j++){
            var n=radial((j+.27)*Math.TAU/count+.26*shrink);
            for(int k=0;k<(low?2:3);k++){
                double u=k*.12,rad=.67-.48*shrink+u;
                var p=at.add(n.multiply(r*rad)).add(tangent(n).multiply(scale*u*.55))
                        .add(0,.52+scale*(1.02*shrink-.86*u),0);
                // Only the server's short pull/damage beats spawn this inward streak; it is
                // a field cue for the whole attack, not a marker claiming any entity was hit.
                bevel(b,m,p,n,tangent(n),scale*(.29+.66*u),scale*.079,scale*.095,-scale*.11,
                        k==0?AIR:MINT,a*energy*(.94-u));
            }
        }
    }

    /** A six-faced air vane. Wider bright side, shadowed base, narrow crown and real depth. */
    private static void bevel(BufferBuilder b,Matrix4f m,Vec3d p,Vec3d along,Vec3d across,
                              double half,double depth,double height,double lean,int color,double a){
        a*=clearance(p,Math.sqrt(half*half+depth*depth)+Math.max(height,Math.abs(lean))*.65);
        if(a<2)return;
        var x=along.multiply(half);var z=across.multiply(depth);
        var x1=along.multiply(half*.82);
        var shift=across.multiply(lean).add(0,height,0);var z1=z.multiply(.52);
        var n=p.subtract(x).subtract(z);var e=p.add(x).subtract(z);
        var s=p.add(x).add(z);var w=p.subtract(x).add(z);
        var c=p.add(shift);
        var topN=c.subtract(x1).subtract(z1);var topE=c.add(x1).subtract(z1);
        var topS=c.add(x1).add(z1);var topW=c.subtract(x1).add(z1);
        kite(b,m,n,e,topE,topN,JADE,a*.53);
        kite(b,m,e,s,topS,topE,color,a*.76);
        kite(b,m,s,w,topW,topS,color,a*.70);
        kite(b,m,w,n,topN,topW,MINT,a*.56);
        kite(b,m,topN,topE,topS,topW,tint(color,.25),a);
        kite(b,m,w,s,e,n,JADE,a*.37);
    }
    private static double clearance(Vec3d p,double bound){
        // Per-piece 1P trim keeps the center/crosshair legible even when standing in the storm.
        return Math.clamp((p.length()-bound-.47)/.96,0,1);
    }
    private static Vec3d radial(double a){return new Vec3d(Math.cos(a),0,Math.sin(a));}
    private static Vec3d tangent(Vec3d radial){return new Vec3d(-radial.z,0,radial.x);}
}
