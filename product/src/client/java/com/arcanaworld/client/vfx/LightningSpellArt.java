package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import com.arcanaworld.client.ClientPreferences;
import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Lightning topology follows confirmed hit links, confirmed teleport and server skyfall. */
final class LightningSpellArt {
    private enum Art{ JOLT, STEP, PYLON, THUNDER }
    private record Effect(Art art,SpellVisualPayload p,Vec3d previous,long start,long update,long end){}
    private static final int CORE=0xfaf5b7, WIRE=0xebce61, EDGE=0x9987fa;
    private static final int GOLD=0xeab953, HOT=0xffe7a1, ASH=0xb78362;
    private static final Identifier THUNDER_SPALL=Identifier.of("arcanaworld","textures/vfx/native/thunder_spall.png");
    private static final Map<UUID,Effect> LIVE=new LinkedHashMap<>();
    private static final Map<UUID,Long> ENDED=new LinkedHashMap<>();
    private LightningSpellArt(){}
    static void clear(){LIVE.clear();ENDED.clear();}
    static void tick(long tick){LIVE.values().removeIf(e->e.end<=tick);ENDED.values().removeIf(e->e<=tick);}
    static void accept(MinecraftClient client,SpellVisualPayload p,long tick){
        if(!p.skill().getNamespace().equals("arcanaworld"))return;
        var art=switch(p.skill().getPath()){
            case "lightning_jolt"->Art.JOLT;
            case "lightning_flash_step"->Art.STEP;
            case "lightning_pylon_array"->Art.PYLON;
            case "lightning_thunder_lance"->Art.THUNDER;
            default->null;
        };
        if(art==null)return;
        var id=p.instance();var prior=LIVE.get(id);
        if(p.phase()==SpellVisualPayload.END){
            LIVE.remove(id);ENDED.put(id,tick+200);
            if(ENDED.size()>120)ENDED.remove(ENDED.keySet().iterator().next());
            return;
        }
        boolean update=p.phase()==SpellVisualPayload.UPDATE;
        if(ENDED.containsKey(id)||(update&&prior==null)||(prior==null&&LIVE.size()>=30))return;
        if(p.phase()==SpellVisualPayload.IMPACT&&!(art==Art.THUNDER&&p.cast().equals(id)))return;
        boolean keepStart=update||(art==Art.THUNDER&&prior!=null&&prior.p.phase()==SpellVisualPayload.TELEGRAPH
            &&p.phase()==SpellVisualPayload.TELEGRAPH);
        LIVE.put(id,new Effect(art,p,update?prior.p.origin():p.origin(),keepStart?prior.start:tick,tick,tick+Math.max(1,p.duration())));
        if(p.phase()==SpellVisualPayload.RELEASE||p.phase()==SpellVisualPayload.IMPACT){
            var sound=switch(art){
                case JOLT->ArcanaSounds.JOLT_LTG;
                case STEP->ArcanaSounds.STEP_LTG;
                case PYLON->ArcanaSounds.PYLON_LTG;
                case THUNDER->p.phase()==SpellVisualPayload.IMPACT?ArcanaSounds.THUNDER_LTG:null;
            };
            if(sound!=null&&client.world!=null){
                var a=p.origin();
                float volume=art==Art.JOLT?(float)(.25+.8*p.dimensions().x):.49f;
                client.world.playSound(a.x,a.y,a.z,sound,SoundCategory.PLAYERS,volume,art==Art.JOLT?1+(float)(.10-p.dimensions().x):1,false);
            }
        }
    }
    static void render(WorldRenderContext ctx,long time){
        if(LIVE.isEmpty()||ctx.matrixStack()==null)return;
        var client=MinecraftClient.getInstance();var camera=ctx.camera().getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        double now=time+ctx.tickCounter().getTickDelta(false);
        int fps=client.getCurrentFps();
        var quality=ClientPreferences.vfxQuality();
        boolean low=quality==ClientPreferences.VfxQuality.LOW||(fps>0&&fps<45)||LIVE.size()>13;
        boolean rich=!low&&(quality==ClientPreferences.VfxQuality.HIGH||quality==ClientPreferences.VfxQuality.ULTRA);
        boolean soft=ClientPreferences.reducedFlash();
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        try{
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var e:LIVE.values()){
                var p=e.p;if(p.origin().squaredDistanceTo(camera)>4096)continue;
                var pos=e.previous.lerp(p.origin(),Math.clamp((now-e.update)/(e.art==Art.THUNDER?1:2),0,1)).subtract(camera);
                var d=p.direction().normalize();var flat=new Vec3d(d.x,0,d.z).normalize();if(flat.lengthSquared()==0)flat=new Vec3d(0,0,1);
                var side=new Vec3d(-flat.z,0,flat.x);
                double age=Math.max(0,now-e.start),t=Math.clamp(age/Math.max(1,e.end-e.start),0,1);
                boolean aim=p.phase()==SpellVisualPayload.TELEGRAPH,hit=p.phase()==SpellVisualPayload.IMPACT;
                double a=(aim?140:216)*Math.clamp((e.end-now)/2,0,1);
                if(e.art!=Art.THUNDER)SpellAccents.draw(b,m,p,pos,d,side,age,t,a,low);
                switch(e.art){
                    case JOLT->zig(b,m,pos,pos.add(d.multiply(aim?.30:p.dimensions().z)),side,aim?.026:p.dimensions().x,a,t,low);
                    case STEP->{
                        if(!aim){
                            step(b,m,pos,flat,side,-1,t,a);
                            step(b,m,pos.add(flat.multiply(p.dimensions().z)),flat,side,1,t,a);
                        }
                    }
                    case PYLON->grid(b,m,pos,flat,side,p.dimensions(),aim,age,a,low);
                    case THUNDER->{
                        long seed=p.cast().getLeastSignificantBits();
                        if(aim){
                            if(d.lengthSquared()==0)
                                thunderWarning(b,m,pos,p.dimensions().x*.5,seed,age,a,low);
                            // Accepted windup at caster is handled by the native pose/motif.
                        }else if(hit){
                            thunderLanding(b,m,pos,p.dimensions().x*.5,seed,age,a,low,rich,soft);
                        }else if(!p.cast().equals(p.instance())&&d.lengthSquared()>.5){
                            thunderStroke(b,m,pos,d,seed,a,low,rich,soft,false);
                        }
                    }
                }
            }
            var out=b.endNullable();if(out!=null)BufferRenderer.drawWithGlobalProgram(out);
            if(!low&&!soft)renderSpall(m,camera,now,rich);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void zig(BufferBuilder b,Matrix4f m,Vec3d from,Vec3d z,Vec3d side,double width,double a,double t,boolean low){
        int steps=low?5:9;Vec3d last=from;
        for(int i=1;i<=steps;i++){
            double u=i/(double)steps;
            var at=from.lerp(z,u).add(side.multiply(i==steps?0:(i%2==0?-1:1)*width*(2+t))).add(0,i==steps?0:.09*Math.sin(i*2.4),0);
            beam(b,m,last,at,width*.72,EDGE,a*.62);beam(b,m,last,at,width*.27,CORE,a);last=at;
        }
    }
    private static void step(BufferBuilder b,Matrix4f m,Vec3d pos,Vec3d forward,Vec3d side,int sign,double t,double a){
        for(int j=-1;j<=1;j++){
            var start=pos.add(side.multiply(j*.24)).add(0,.24+t*.40,0);
            var elbow=start.add(forward.multiply(.28*sign)).add(0,.33-t*.12,0);
            var end=elbow.add(side.multiply(j*.13)).add(forward.multiply(-.11*sign)).add(0,.37,0);
            beam(b,m,start,elbow,.043,WIRE,a);beam(b,m,elbow,end,.026,CORE,a*.94);
        }
    }
    private static void grid(BufferBuilder b,Matrix4f m,Vec3d pos,Vec3d flat,Vec3d side,Vec3d dim,boolean aim,double age,double a,boolean low){
        var base=pos.add(0,.08,0);double w=dim.x/2,z=dim.z/2;
        int n=aim||low?2:4;
        for(int j=0;j<=n;j++){
            double s=j*2.0/n-1;var x=base.add(side.multiply(w*s));var q=base.add(flat.multiply(z*s));
            double glow=a*(.62+.30*Math.sin(age*.15+j*.89));
            beam(b,m,x.subtract(flat.multiply(z)),x.add(flat.multiply(z)),.026,EDGE,glow);
            beam(b,m,q.subtract(side.multiply(w)),q.add(side.multiply(w)),.031,WIRE,glow);
        }
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            var foot=base.add(side.multiply(i*w)).add(flat.multiply(j*z));
            beam(b,m,foot,foot.add(0,aim?.25:1.00,0),.074,CORE,a*.76);
        }
    }
    // A few ground notches indicate the server's landing envelope without an opaque airborne ring.
    private static void thunderWarning(BufferBuilder b,Matrix4f m,Vec3d center,double r,long seed,double age,double a,boolean low){
        if(r<=0)return;
        double base=sample(seed,0)*Math.TAU;
        int n=low?4:6;
        for(int i=0;i<n;i++){
            double angle=base+i*Math.TAU/n;
            var out=direction(angle);var tangent=direction(angle+Math.PI/2);
            var edge=center.add(out.multiply(r)).add(0,.055,0);
            var heel=edge.subtract(out.multiply(Math.min(.61,r*.18)));
            double light=a*(.49+.23*Math.clamp(age*.15-i*.025,0,1));
            beam(b,m,heel,edge,.039,GOLD,light);
            beam(b,m,edge,heel.add(tangent.multiply(i%2==0?-.38:.38)),.033,HOT,light);
        }
    }

    // The leading tip is the interpolated server child origin. All bends/forks lie behind it.
    private static void thunderStroke(BufferBuilder b,Matrix4f m,Vec3d tip,Vec3d travel,long seed,double a,
                                      boolean low,boolean rich,boolean soft,boolean afterstroke){
        double length=afterstroke?4.25:5.80;
        var back=travel.negate();
        var across=back.crossProduct(new Vec3d(0,0,1)).normalize();
        if(across.lengthSquared()<.1)across=new Vec3d(1,0,0);
        var cross=back.crossProduct(across).normalize();
        var points=new Vec3d[7];
        points[0]=tip;points[1]=tip.add(back.multiply(length/6.0));points[6]=tip.add(back.multiply(length));
        // Keep the end facet perpendicular to travel, so even its visible thickness stops at contact.
        for(int i=2;i<6;i++){
            double u=i/6.0;
            points[i]=tip.add(back.multiply(length*u))
                .add(across.multiply((sample(seed,10+i)-.5)*(.40+u*.88)))
                .add(cross.multiply((sample(seed,20+i)-.5)*(.30+u*.76)));
        }
        for(int i=6;i>0;i--){
            double w=.227*(1-(i-1)*.118);
            lightningEdge(b,m,points[i],points[i-1],w,soft?a*.77:a,soft);
        }
        int forks=low?2:rich?5:3;
        for(int i=0;i<forks;i++){
            int joint=5-i;
            double angle=sample(seed,30+i)*Math.TAU;
            var side=across.multiply(Math.cos(angle)).add(cross.multiply(Math.sin(angle)));
            var root=points[joint];
            double jointHeight=joint*length/6.0;
            double elbowDrop=Math.min(jointHeight*.39,.35+.26*sample(seed,40+i));
            double toeDrop=Math.min(jointHeight*.44,.39+.34*sample(seed,60+i));
            var knuckle=root.add(back.multiply(-elbowDrop)).add(side.multiply(.62+.32*sample(seed,50+i)));
            var stop=knuckle.add(back.multiply(-toeDrop)).add(side.multiply(.48+.58*sample(seed,70+i)))
                .add(cross.multiply((sample(seed,80+i)-.5)*.51));
            // Less than 83% of the joint's distance can be spent bending back toward the tip.
            double glow=a*(.82-i*.073);
            lightningEdge(b,m,root,knuckle,.090-i*.008,glow,soft);
            lightningEdge(b,m,knuckle,stop,.052-i*.005,glow*.72,soft);
            if(rich&&i%2==0){
                var split=knuckle.add(back.multiply(.36)).add(side.multiply(.43)).add(cross.multiply(i%4==0?.37:-.37));
                beam(b,m,knuckle,split,.032,ASH,glow*.65);
            }
        }
    }

    private static void lightningEdge(BufferBuilder b,Matrix4f m,Vec3d from,Vec3d to,double w,double alpha,boolean soft){
        // Reduce geometry crossing the first-person near plane without removing the distant silhouette.
        double fade=Math.clamp((from.lerp(to,.5).length()-.30)/.92,0,1);
        beam(b,m,from,to,w,GOLD,alpha*fade);
        beam(b,m,from,to,w*.47,soft?HOT:CORE,alpha*fade);
    }

    private static void thunderLanding(BufferBuilder b,Matrix4f m,Vec3d contact,double r,long seed,double age,double a,
                                       boolean low,boolean rich,boolean soft){
        if(!soft&&age<3.4){
            thunderStroke(b,m,contact,new Vec3d(0,-1,0),seed,a*(1-age/3.4),low,rich,false,true);
        }
        // Only a confirmed main impact can start these short, outward, asymmetric contact arcs.
        // Keep most of the footprint transparent; arcs describe the discharge, not additional victims.
        int count=low?3:rich?6:4;
        double turn=sample(seed,90)*Math.TAU;
        for(int i=0;i<count;i++){
            double u=Math.clamp((age+1.20-i*.24)/(3.9+i*.24),0,1);
            double glow=a*Math.clamp(1-(age-i*.32)/10.4,0,1)*(.86-i*.052);
            double angle=turn+i*2.39996+(sample(seed,100+i)-.5)*.36;
            double reach=r*(.39+.56*sample(seed,110+i));
            Vec3d last=contact.add(0,.09,0);
            for(int j=1;j<=4;j++){
                double p=j*.25;
                double spread=angle+(sample(seed,120+i*4+j)-.5)*.43*(1-p*.46);
                var next=contact.add(direction(spread).multiply(reach*p)).add(0,.10+Math.sin(p*Math.PI)*(.30+i*.034),0);
                if(u<(j-1)/4.0)break;
                var tip=last.lerp(next,Math.clamp(u*4-j+1,0,1));
                double width=.105*(1-(j-1)*.205);
                lightningEdge(b,m,last,tip,width,glow,soft);
                if(rich&&j==2&&u>=.50){
                    var branch=next.add(direction(spread+(i%2==0?.56:-.56)).multiply(reach*.23)).add(0,-.11,0);
                    beam(b,m,next,branch,.045,ASH,glow*.76);
                }
                last=next;
            }
        }
    }

    // Original transparent nearest-pixel spall, two small crossed facets. Confirmed impact only.
    private static void renderSpall(Matrix4f m,Vec3d camera,double now,boolean rich){
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0,THUNDER_SPALL);
        var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        for(var e:LIVE.values()){
            if(e.art!=Art.THUNDER||e.p.phase()!=SpellVisualPayload.IMPACT)continue;
            double age=Math.max(0,now-e.start);
            if(age>7)continue;
            var contact=e.p.origin().subtract(camera);
            if(contact.lengthSquared()>1600||contact.lengthSquared()<2.25)continue;
            double size=.36+.055*age,turn=sample(e.p.cast().getLeastSignificantBits(),91)*Math.TAU;
            spall(b,m,contact,direction(turn).multiply(size),.45+.049*age,(int)(146*(1-age/7)));
            if(rich)spall(b,m,contact,direction(turn+1.28).multiply(size*.79),.53+.05*age,(int)(111*(1-age/7)));
        }
        var out=b.endNullable();if(out!=null)BufferRenderer.drawWithGlobalProgram(out);
    }

    private static void spall(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d side,double h,int alpha){
        for(int i=0;i<4;i++){
            int x=i==1||i==2?1:0,y=i<2?1:0;
            var p=at.add(side.multiply(x*2-1)).add(0,(1-y)*h+.035,0);
            b.vertex(m,(float)p.x,(float)p.y,(float)p.z).texture((.5f+23*x)/24,(.5f+23*y)/24).color(255,255,255,alpha);
        }
    }

    private static Vec3d direction(double radians){return new Vec3d(Math.cos(radians),0,Math.sin(radians));}

    private static double sample(long seed,int index){
        long v=seed+0x9e3779b97f4a7c15L*(index+1);
        v=(v^(v>>>30))*0xbf58476d1ce4e5b9L;
        v=(v^(v>>>27))*0x94d049bb133111ebL;
        return ((v^(v>>>31))>>>40)/16777216.0;
    }
}
