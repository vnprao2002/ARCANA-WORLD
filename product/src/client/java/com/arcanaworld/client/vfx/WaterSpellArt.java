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
            var lower=at.add(0,-.42*t,0);var tip=lower.add(0,-.18,0);
            kite(b,m,lower.add(side.multiply(.055)),lower.add(0,.12,0),lower.subtract(side.multiply(.055)),tip,ICE,alpha);
            return;
        }
        double length=windup?.24:p.dimensions().z;
        if(length<=.04||aim.lengthSquared()==0)return;
        var from=at.add(aim.multiply(windup?0:Math.min(.42,length*.17)));
        var end=at.add(aim.multiply(length));
        beam(b,m,from,end,windup?.023:.036,DEEP,alpha);
        beam(b,m,from,end,windup?.010:.012,FOAM,alpha);
        if(!windup){
            var head=from.lerp(end,Math.clamp(.58+age*.12,0,1));
            kite(b,m,head.subtract(side.multiply(.075)),head.add(aim.multiply(.19)),head.add(side.multiply(.075)),head.subtract(aim.multiply(.20)),ICE,alpha);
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
        var top=at.add(0,dim.y*.56,0);var bottom=at.add(0,-dim.y*.55,0);
        int ribs=low?4:8;
        for(int i=0;i<ribs;i++){
            double a=i*Math.TAU/ribs+.10*Math.sin(age*.12);
            var shoulder=pt(at,a+.11,r*.89,dim.y*.28);
            var hip=pt(at,a-.09,r,-dim.y*.16);
            beam(b,m,top,shoulder,.019,ICE,alpha);
            beam(b,m,shoulder,hip,.021,SURF,alpha*.76);
            beam(b,m,hip,bottom,.014,ICE,alpha*.66);
            if(!low&&i%2==0){
                var near=pt(at,a+.43,r*.87,-dim.y*.17);
                kite(b,m,shoulder,pt(at,a+.40,r*.74,dim.y*.27),near,hip,SURF,alpha*.24);
            }
        }
    }
    private static void wave(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d forward,Vec3d side,Vec3d dim,double age,double t,boolean windup,int alpha,boolean low){
        double half=windup?.58:dim.x*.5;
        double height=windup?.30:Math.max(.35,dim.y*.72);
        int bays=low?5:9;
        Vec3d previous=null;
        for(int i=0;i<=bays;i++){
            double u=i/(double)bays*2-1,arch=1-u*u;
            var crest=at.add(side.multiply(u*half)).add(forward.multiply(.32+.30*arch)).add(0,height*(.36+.64*arch)+.07*Math.sin(age*1.3+i),0);
            if(previous!=null){
                beam(b,m,previous,crest,windup?.024:.063,FOAM,alpha);
                if(!windup&&i%4!=0){
                    var foot=at.add(side.multiply(u*half)).add(forward.multiply(.07)).add(0,.10,0);
                    var other=at.add(side.multiply((u-2.0/bays)*half)).add(0,.10,0);
                    kite(b,m,previous,crest,foot,other,i%2==0?DEEP:SURF,alpha*.48);
                }
            }
            if(!windup&&i%2==0){
                var spill=crest.add(side.multiply(.13*u)).add(forward.multiply(.29)).add(0,-.21,0);
                beam(b,m,crest,spill,.025,ICE,alpha*.78);
            }
            previous=crest;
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
                if(last!=null)beam(b,m,last,point,.018+.028*u,i%2==0?SURF:ICE,alpha*(.38+.48*u));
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
                kite(b,m,front,peak,back,back,DEEP,alpha*.83);
                beam(b,m,front,peak,.049,ICE,alpha*.82);
            }
        }
    }
    private static Vec3d pt(Vec3d center,double a,double r,double y){return center.add(Math.cos(a)*r,y,Math.sin(a)*r);}
    private static void ring(BufferBuilder b,Matrix4f m,Vec3d center,double radius,int steps,double spin,double width,int color,int alpha){
        for(int i=0;i<steps;i++)beam(b,m,pt(center,spin+i*Math.TAU/steps,radius,0),pt(center,spin+(i+.82)*Math.TAU/steps,radius,0),width,color,alpha);
    }
}
