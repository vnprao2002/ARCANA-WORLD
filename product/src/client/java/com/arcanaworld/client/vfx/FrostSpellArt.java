package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Ice: three asymmetric shards, actual placed blocks, convergence and two-beat shatter. */
final class FrostSpellArt {
    private enum Art { FLURRY,WALL,NOVA,ZERO }
    private record Effect(Art art,SpellVisualPayload p,Vec3d previous,long onset,long update,long end){}
    private static final int CLEAR=0xe5f8ff, FACET=0x7bd2ee, SHADE=0x598ec1;
    private static final int CAP=44, END_CAP=128;
    private static final Map<UUID,Effect> LIVE=new LinkedHashMap<>();
    private static final Map<UUID,Long> END=new LinkedHashMap<>();
    private static final Map<UUID,Long> WALL_SOUND=new LinkedHashMap<>();
    private FrostSpellArt(){}
    static void clear(){LIVE.clear();END.clear();WALL_SOUND.clear();}
    static void tick(long time){
        LIVE.values().removeIf(e->e.end<=time);END.values().removeIf(e->e<=time);WALL_SOUND.values().removeIf(e->e<=time);
    }
    static void accept(MinecraftClient client,SpellVisualPayload p,long time){
        if(!p.skill().getNamespace().equals("arcanaworld"))return;
        Art art=switch(p.skill().getPath()){
            case "ice_shard_flurry"->Art.FLURRY;
            case "ice_glacial_wall"->Art.WALL;
            case "ice_blizzard_nova"->Art.NOVA;
            case "ice_absolute_zero"->Art.ZERO;
            default->null;
        };
        if(art==null)return;
        var key=p.instance();
        var old=LIVE.get(key);
        if(p.phase()==SpellVisualPayload.END){
            LIVE.remove(key);END.put(key,time+180);
            if(END.size()>END_CAP)END.remove(END.keySet().iterator().next());
            return;
        }
        if(END.containsKey(key)||p.phase()==SpellVisualPayload.UPDATE&&old==null)return;
        if(p.phase()==SpellVisualPayload.IMPACT&&art!=Art.FLURRY)return;
        if(old!=null&&old.p.phase()==p.phase()&&p.phase()!=SpellVisualPayload.UPDATE)return;
        if(old==null&&LIVE.size()>=CAP)return;
        boolean update=p.phase()==SpellVisualPayload.UPDATE;
        LIVE.put(key,new Effect(art,p,update?old.p.origin():p.origin(),update?old.onset:time,time,time+p.duration()));
        if(p.phase()==SpellVisualPayload.RELEASE){
            if(art==Art.WALL&&WALL_SOUND.putIfAbsent(p.cast(),time+12)!=null)return;
            var sound=switch(art){
                case FLURRY->ArcanaSounds.FLURRY_ICE;
                case WALL->ArcanaSounds.WALL_ICE;
                case NOVA->ArcanaSounds.NOVA_ICE;
                case ZERO->!p.instance().equals(p.cast())?ArcanaSounds.SHATTER_ICE:ArcanaSounds.ZERO_ICE;
            };
            if(client.world!=null){var a=p.origin();client.world.playSound(a.x,a.y,a.z,sound,SoundCategory.PLAYERS,art==Art.FLURRY?.22f:.47f,1,false);}
        }
    }
    static void render(WorldRenderContext ctx,long tick){
        if(LIVE.isEmpty()||ctx.matrixStack()==null)return;
        var client=MinecraftClient.getInstance();if(client.world==null)return;
        var eye=ctx.camera().getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        double now=tick+ctx.tickCounter().getTickDelta(false);
        boolean low=client.getCurrentFps()<45||LIVE.size()>18;
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        try{
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var e:LIVE.values()){
                var p=e.p;if(p.origin().squaredDistanceTo(eye)>64*64)continue;
                double age=Math.max(0,now-e.onset),t=Math.clamp(age/Math.max(1,e.end-e.onset),0,1);
                boolean aim=p.phase()==SpellVisualPayload.TELEGRAPH,hit=p.phase()==SpellVisualPayload.IMPACT;
                double alpha=(aim?140:215)*Math.clamp((e.end-now)/2.3,0,1);
                var pos=e.previous.lerp(p.origin(),Math.clamp((now-e.update)/2,0,1)).subtract(eye);
                var f=p.direction().normalize();if(f.lengthSquared()==0)f=new Vec3d(0,0,1);
                var side=f.crossProduct(new Vec3d(0,1,0)).normalize();if(side.lengthSquared()==0)side=new Vec3d(1,0,0);
                SpellAccents.draw(b,m,p,pos,f,side,age,t,alpha,low);
                switch(e.art){
                    case FLURRY->{
                        if(hit){for(int i=0;i<5;i++){
                            double a=i*Math.TAU/5;
                            beam(b,m,polar(pos,a,.18*t,0),polar(pos,a,.33+.32*t,.14*(1-t)),.027,FACET,alpha);
                        }}else crystal(b,m,pos,f,side,aim?.32:.53,aim?.07:.11,aim?1:(int)p.dimensions().y,alpha);
                    }
                    case WALL->{
                        if(!aim){
                            // Coordinates are actual successfully installed blocks.
                            var a=pos.add(0,.06,0);var left=a.subtract(side.multiply(.43));var right=a.add(side.multiply(.43));
                            double h=.35+.57*Math.min(1,age/5);
                            kite(b,m,left,right,right.add(0,h*.82,0),left.add(0,h,0),FACET,alpha*.35);
                            beam(b,m,left.add(0,h,0),right.add(0,h*.82,0),.046,CLEAR,alpha);
                        }
                    }
                    case NOVA->nova(b,m,pos,Math.max(.55,p.dimensions().x*.5),(int)p.dimensions().y,t,aim,alpha,low);
                    case ZERO->zero(b,m,pos.add(0,-.74,0),p.dimensions().x*.5,t,aim,!p.instance().equals(p.cast()),alpha,low);
                }
            }
            var built=b.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void crystal(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double length,double width,int shape,double a){
        var up=side.crossProduct(f).normalize();
        var nose=at.add(f.multiply(length));
        var back=at.subtract(f.multiply(length*(shape==2?.28:.67))).add(up.multiply(shape==2?.12:-.035));
        var edge=at.add(side.multiply(width*(shape==2?1.55:1)));
        var rim=at.subtract(side.multiply(width));
        var ridge=at.add(up.multiply(width*.70));
        kite(b,m,nose,edge,back,ridge,FACET,a);
        kite(b,m,nose,ridge,back,rim,SHADE,a);
        beam(b,m,nose,ridge,.022,CLEAR,a);
        if(shape==3)beam(b,m,ridge,at.subtract(f.multiply(length*.46)).add(up.multiply(width*1.8)),.041,FACET,a);
    }
    private static void nova(BufferBuilder b,Matrix4f m,Vec3d pos,double radius,int authored,double t,boolean aim,double a,boolean low){
        int n=Math.clamp(authored,3,16);
        for(int i=0;i<n;i+=low?2:1){
            double theta=i*Math.TAU/n;
            double r=radius*(aim?(.66+.08*Math.sin(i)):(.08+.70*Math.min(1,Math.max(0,(t-.18)*1.34))));
            double y=(aim?.25:0)+.22*(i%3)+(aim?.35*t:.15*t);
            var at=polar(pos,theta,r,y);
            var inward=pos.subtract(at).normalize();if(inward.lengthSquared()==0)continue;
            var cross=new Vec3d(-Math.sin(theta),0,Math.cos(theta));
            if(aim)crystal(b,m,at,inward,cross,.41,.12,i%3+1,a);
            else if(t>.12)beam(b,m,at,at.add(inward.multiply(.38)),.029,ICE_COLOR(i),a*(1-t));
        }
    }
    private static int ICE_COLOR(int n){return n%3==0?CLEAR:FACET;}
    private static void zero(BufferBuilder b,Matrix4f m,Vec3d pos,double radius,double t,boolean aim,boolean hit,double a,boolean low){
        int n=low?12:23;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            var rim=polar(pos,angle,radius,.08);
            if(aim){beam(b,m,rim,polar(pos,angle+.044,radius,.13),.031,FACET,a);continue;}
            // The rim stays fixed through the second pulse. Only fracture fragments move.
            var seam=polar(pos,angle+.079,radius*(.42+.21*(i%3)),.12);
            beam(b,m,rim,seam,hit?.037:.025,ICE_COLOR(i),a*(hit?.81*(1-t):.60));
            if(!hit){
                if(!low)beam(b,m,seam,polar(pos,angle-.10,radius*(.37+.24*t),.11),.023,FACET,a*.61);
                continue;
            }
            if(i%(low?3:2)!=0)continue;
            double wave=.33+.57*t;
            double jump=(.26+.16*(i%4))*Math.sin(Math.PI*t);
            var at=polar(pos,angle+.10,radius*wave,.14+jump);
            // Do not draw large flakes against the camera; hazard seams remain visible.
            double visible=Math.clamp((Math.hypot(at.x,at.z)-1.1)/2.0,0,1);
            if(visible<=.01)continue;
            var out=new Vec3d(Math.cos(angle),0,Math.sin(angle));
            var across=new Vec3d(-out.z,0,out.x);
            crystal(b,m,at,out,across,.12+.045*(i%4),.066,i%3+1,a*visible*(1-t)*.88);
        }
    }
    private static Vec3d polar(Vec3d pos,double angle,double radius,double y){
        return pos.add(Math.cos(angle)*radius,y,Math.sin(angle)*radius);
    }
}
