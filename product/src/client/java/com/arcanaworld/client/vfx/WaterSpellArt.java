package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.sound.*;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Four original silhouettes driven only by confirmed server geometry and lifetime. */
final class WaterSpellArt {
    private enum Art { NEEDLE, PRISON, WAVE, LEVIATHAN }
    private record Effect(Art art,SpellVisualPayload state,Vec3d previous,long started,long updated,long ends){}
    private static final int ICE=0xa4f8f0, FOAM=0xc6fbff, SURF=0x35bed9, DEEP=0x2063a2;
    private static final int LIMIT=28, END_LIMIT=96;
    private static final Map<UUID,Effect> RUNNING=new LinkedHashMap<>();
    private static final Map<UUID,Long> ENDED=new LinkedHashMap<>();
    private WaterSpellArt(){}
    private static Art art(String skill){return switch(skill){
        case "water_jet_needle"->Art.NEEDLE;
        case "water_bubble_prison"->Art.PRISON;
        case "water_tidal_wave"->Art.WAVE;
        case "water_leviathan_maelstrom"->Art.LEVIATHAN;
        default->null;
    };}
    static void clear(){RUNNING.clear();ENDED.clear();}
    static void tick(long time){RUNNING.values().removeIf(e->e.ends<=time);ENDED.values().removeIf(e->e<=time);}
    static void accept(MinecraftClient client,SpellVisualPayload p,long time){
        if(!p.skill().getNamespace().equals("arcanaworld"))return;
        var art=art(p.skill().getPath());if(art==null)return;
        var key=p.instance();var old=RUNNING.get(key);
        if(p.phase()==SpellVisualPayload.END){
            RUNNING.remove(key);
            ENDED.put(key,time+200);
            if(ENDED.size()>END_LIMIT)ENDED.remove(ENDED.keySet().iterator().next());
            return;
        }
        if(ENDED.containsKey(key))return;
        if(p.phase()==SpellVisualPayload.UPDATE&&old==null)return;
        if(p.phase()==SpellVisualPayload.IMPACT&&art!=Art.NEEDLE)return;
        if(old==null&&RUNNING.size()>=LIMIT){
            var first=RUNNING.entrySet().stream().filter(e->e.getValue().state.phase()==SpellVisualPayload.IMPACT).findFirst();
            if(first.isEmpty())return;
            RUNNING.remove(first.get().getKey());
        }
        if(old!=null&&old.state.phase()==p.phase()&&p.phase()!=SpellVisualPayload.UPDATE)return;
        boolean update=p.phase()==SpellVisualPayload.UPDATE;
        long started=update?old.started:time;
        var previous=update?old.state.origin():p.origin();
        RUNNING.put(key,new Effect(art,p,previous,started,time,time+Math.max(1,p.duration())));
        if(p.phase()==SpellVisualPayload.RELEASE){
            var event=switch(art){
                case NEEDLE->ArcanaSounds.NEEDLE_WATER;
                case PRISON->ArcanaSounds.PRISON_WATER;
                case WAVE->ArcanaSounds.WAVE_WATER;
                case LEVIATHAN->ArcanaSounds.LEVIATHAN_WATER;
            };
            play(client,p.origin(),event,art==Art.NEEDLE?.24f:.43f);
        }
    }
    private static void play(MinecraftClient client,Vec3d at,SoundEvent event,float volume){
        if(client.world!=null)client.world.playSound(at.x,at.y,at.z,event,SoundCategory.PLAYERS,volume,1,false);
    }
    static void render(WorldRenderContext ctx,long tick){
        if(RUNNING.isEmpty()||ctx.matrixStack()==null)return;
        var client=MinecraftClient.getInstance();if(client.world==null)return;
        var camera=ctx.camera().getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        double now=tick+ctx.tickCounter().getTickDelta(false);
        boolean low=client.getCurrentFps()<45||RUNNING.size()>14;
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        try{
            var mesh=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var e:RUNNING.values()){
                if(e.state.origin().squaredDistanceTo(camera)>64*64)continue;
                var p=e.state;
                var at=e.previous.lerp(p.origin(),Math.clamp((now-e.updated)/2,0,1)).subtract(camera);
                var dir=p.direction().normalize();
                var forward=new Vec3d(dir.x,0,dir.z).normalize();
                if(forward.lengthSquared()==0)forward=new Vec3d(0,0,1);
                var side=new Vec3d(-forward.z,0,forward.x);
                double age=Math.max(0,now-e.started),time=Math.clamp(age/Math.max(1,e.ends-e.started),0,1);
                boolean windup=p.phase()==SpellVisualPayload.TELEGRAPH;
                int alpha=Math.min(229,(int)((windup?105:217)*Math.min(1,(e.ends-now)/2.5)));
                SpellAccents.draw(mesh,m,p,at,dir,side,age,time,alpha,low);
                switch(e.art){
                    case NEEDLE->needle(mesh,m,at,dir,side,p,age,time,windup,alpha);
                    case PRISON->prison(mesh,m,at,p.dimensions(),age,time,windup,alpha,low);
                    case WAVE->wave(mesh,m,at,forward,side,p.dimensions(),age,time,windup,alpha,low);
                    case LEVIATHAN->leviathan(mesh,m,at,p.dimensions(),age,time,windup,alpha,low);
                }
            }
            var built=mesh.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void needle(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d aim,Vec3d side,SpellVisualPayload p,double age,double t,boolean windup,int alpha){
        if(p.phase()==SpellVisualPayload.IMPACT){
            // A compact falling splash at the confirmed contact, not a ring around the caster.
            var lower=at.add(0,-.34*t,0);
            kite(b,m,lower.add(side.multiply(.065)),lower.add(0,.12,0),lower.subtract(side.multiply(.065)),lower.add(0,-.16,0),ICE,alpha);
            for(int sign:new int[]{-1,1}){
                var tip=lower.add(side.multiply((.16+.19*t)*sign)).add(0,.04-.12*t,0);
                beam(b,m,tip.subtract(side.multiply(.075*sign)).add(0,.055,0),tip,.018,FOAM,alpha*.74);
            }
            return;
        }
        double length=windup?.24:p.dimensions().z;
        if(length<=.04||aim.lengthSquared()==0)return;
        if(windup){
            beam(b,m,at,at.add(aim.multiply(length)),.022,FOAM,alpha*.78);
            return;
        }

        // The server emits one clipped snapshot per pulse. Never manufacture three parallel rays.
        // Time-staggered bright slugs separate consecutive pulses even on the same exact axis.
        double front=length*Math.clamp(.22+age*.19,.22,1);
        double rear=Math.max(0,front-Math.min(1.26,length*.45));
        var nose=at.add(aim.multiply(front));
        var tail=at.add(aim.multiply(rear));
        var shoulder=tail.lerp(nose,.67);
        double w=Math.min(.086,p.dimensions().x*.28);
        beam(b,m,at,nose,.032,DEEP,alpha*.42);
        kite(b,m,tail,shoulder.add(side.multiply(w)),nose,shoulder.subtract(side.multiply(w)),SURF,alpha*.86);
        beam(b,m,tail,nose,.023,FOAM,alpha*.96);
        var up=side.crossProduct(aim).normalize();
        for(int i=0;i<2;i++){
            var drop=at.add(aim.multiply(Math.max(0,rear-.12*(i+1)))).subtract(up.multiply(.044+.032*i));
            beam(b,m,drop,drop.add(aim.multiply(Math.min(.08,length-front))),.014,ICE,alpha*(.58-.16*i));
        }
    }
    private static void prison(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d dim,double age,double t,boolean windup,int alpha,boolean low){
        if(windup){
            double r=.55-.22*t;
            for(int i=0;i<4;i++){
                double a=i*Math.TAU/4+.22;
                beam(b,m,pt(at,a,r,.11),pt(at,a+.34,r*.70,-.08),.018,ICE,alpha);
            }
            return;
        }
        boolean suspended=dim.z>.5;
        double r=Math.max(.28,dim.x*.63);
        var belt=suspended?at.add(0,-dim.y*.17,0):at.add(0,-dim.y*.46+.12,0);
        ring(b,m,belt,r*1.16,low?8:12,0,.032,SURF,alpha);
        if(!suspended)return; // A slowed boss gets only the belt, never a false prison.
        // Wide shoulders and sparse moving glints read as a shell, not a pointed wire cage.
        double shellHeight=Math.max(.25,dim.y*.60);
        int ribs=low?6:10;
        for(int i=0;i<ribs;i++){
            double a=i*Math.TAU/ribs+.17;
            double next=a+Math.TAU/ribs;
            var cap=pt(at,a,r*.44,shellHeight);
            var shoulder=pt(at,a,r*.92,shellHeight*.57);
            var hip=pt(at,a,r,-shellHeight*.23);
            var foot=pt(at,a,r*.54,-shellHeight*.88);
            if(i%2==0||low){
                beam(b,m,cap,shoulder,.018,ICE,alpha*.70);
                beam(b,m,hip,foot,.017,SURF,alpha*.62);
            }
            beam(b,m,cap,pt(at,next,r*.44,shellHeight),.020,FOAM,alpha*.76);
            double veil=Math.clamp((shoulder.lengthSquared()-.48)/3,.15,1);
            if(i%2==0)kite(b,m,shoulder,pt(at,next,r*.92,shellHeight*.57),pt(at,next,r,-shellHeight*.23),hip,
                SURF,alpha*.21*veil);
            if(!low&&i%3==0){
                double rise=(age*.075+i*.13)%1;
                var glint=hip.lerp(shoulder,rise);
                beam(b,m,glint,glint.add(0,.115,0),.028,FOAM,alpha*.78*veil);
            }
        }
    }
    private static void wave(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d forward,Vec3d side,Vec3d dim,double age,double t,boolean windup,int alpha,boolean low){
        double half=windup?.58:dim.x*.5;
        double height=windup?.30:Math.max(.35,dim.y*.72);
        int bays=low?5:8;
        Vec3d previous=null, previousFold=null;
        for(int i=0;i<=bays;i++){
            double u=i/(double)bays*2-1,arch=1-u*u;
            var crest=at.add(side.multiply(u*half)).add(forward.multiply(.27+.26*arch))
                .add(0,height*(.34+.66*arch)+.07*Math.sin(age*1.12+i*.92),0);
            var fold=at.add(side.multiply(u*half)).add(forward.multiply(-.18-.19*arch))
                .add(0,.08+height*(.12+.18*arch),0);
            if(previous!=null){
                beam(b,m,previous,crest,windup?.024:.052,FOAM,alpha);
                if(!windup){
                    double veil=Math.clamp((crest.lengthSquared()-.5)/3.7,.20,1);
                    // An arcing face and a low trailing sheet supply depth without a solid screen.
                    kite(b,m,previous,crest,fold,previousFold,i%3==0?SURF:DEEP,alpha*.42*veil);
                    var near=previous.lerp(previousFold,.78);
                    var far=crest.lerp(fold,.78);
                    if(!low||i%2==0)beam(b,m,near,far,.019,SURF,alpha*.63*veil);
                }
            }
            if(!windup&&i%2==0){
                double spat=.16+.10*Math.sin(age*.9+i);
                var spill=crest.add(forward.multiply(spat)).add(0,-.14-Math.abs(u)*.10,0);
                beam(b,m,crest,spill,.023,ICE,alpha*.76);
            }
            previous=crest;previousFold=fold;
        }
    }
    private static void leviathan(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d dim,double age,double t,boolean windup,int alpha,boolean low){
        double radius=Math.max(.65,dim.x*.5);
        var water=at.add(0,-.91,0);
        ring(b,m,water,radius,low?16:30,0,.040,SURF,alpha);
        int arms=low?3:5, detail=low?9:17;
        for(int i=0;i<arms;i++){
            double turn=i*Math.TAU/arms-age*.085;Vec3d last=null;
            for(int j=0;j<=detail;j++){
                double u=j/(double)detail;
                double r=radius*(.19+.73*u);
                var point=pt(water,turn+u*(windup?1.63:2.58),r,.32*u*u);
                if(last!=null){
                    // Alternating excess foam and dark undertow sharpen the existing vortex.
                    double pulse=.80+.20*Math.cos(age*.36-j*.88+i);
                    beam(b,m,last,point,.018+.028*u,i%2==0?SURF:ICE,alpha*(.38+.48*u)*pulse);
                }
                last=point;
            }
        }
        if(!windup){
            double angle=age*.084;
            for(int i=0;i<(low?3:5);i++){
                double a=angle-i*.23,r=radius*(.67+.028*i);
                var front=pt(water,a+.13,r,.22);
                var back=pt(water,a-.084,r-.28,.13);
                var peak=pt(water,a-.038,r,.38+(i==0?1.42:.79)*(1-i*.11));
                double veil=Math.clamp((peak.lengthSquared()-.5)/4,.18,1);
                kite(b,m,front,peak,back,back,i%2==0?DEEP:SURF,alpha*.77*veil);
                beam(b,m,front,peak,.045,FOAM,alpha*.86);
                if(!low){
                    var edge=back.lerp(peak,.28);
                    beam(b,m,edge,front.lerp(peak,.48),.020,SURF,alpha*.72*veil);
                }
            }
        }
    }
    private static Vec3d pt(Vec3d center,double a,double r,double y){return center.add(Math.cos(a)*r,y,Math.sin(a)*r);}
    private static void ring(BufferBuilder b,Matrix4f m,Vec3d center,double radius,int steps,double spin,double width,int color,int alpha){
        for(int i=0;i<steps;i++)beam(b,m,pt(center,spin+i*Math.TAU/steps,radius,0),pt(center,spin+(i+.82)*Math.TAU/steps,radius,0),width,color,alpha);
    }
}
