package com.arcanaworld.client;

import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Small material/particle accents on confirmed events; school meshes own all shape and warnings. */
public final class HybridVfxEngine {
    private static final Identifier CHIP=Identifier.of("arcanaworld","textures/vfx/native/impact_chip.png");
    private static final Identifier BASALT=Identifier.of("arcanaworld","textures/vfx/native/molten_basalt.png");
    private static final String METEOR="arcanaworld:fire_meteor_cataclysm",VORTEX="arcanaworld:fire_thermal_vortex";
    private static final LinkedHashMap<UUID,Visual> ACTIVE=new LinkedHashMap<>();
    private static final LinkedHashMap<UUID,Long> ENDED=new LinkedHashMap<>();
    private static long tick;
    private static Identifier dimension;
    private static int flash,flashRgb;
    private static float shake;

    private static final class Visual {
        final SpellVisualPayload event;
        final long born;
        Vec3d last,at;
        long updated,expires;
        int particles;
        Visual(SpellVisualPayload event,long born){
            this.event=event;this.born=born;updated=born;at=last=event.origin();
            expires=born+(hit(event)?7:Math.clamp(event.duration(),2,120));
        }
        void update(SpellVisualPayload p){
            last=at;at=p.origin();updated=tick;
            expires=tick+Math.clamp(p.duration(),2,120);
        }
    }

    private HybridVfxEngine(){}
    private static boolean primary(SpellVisualPayload e){return e.cast().equals(e.instance());}
    private static boolean hit(SpellVisualPayload e){return e.phase()==SpellVisualPayload.IMPACT&&!primary(e);}
    private static boolean fire(SpellVisualPayload e){return e.skill().getPath().startsWith("fire_");}
    public static void clear(){NativeSpellMotifs.clear();ACTIVE.clear();ENDED.clear();dimension=null;flash=0;shake=0;}

    public static void onVisualPacket(SpellVisualPayload p){
        var mc=MinecraftClient.getInstance();
        if(mc.world==null||!mc.world.getRegistryKey().getValue().equals(p.dimension())
                ||!p.skill().getNamespace().equals("arcanaworld"))return;
        if(!p.dimension().equals(dimension)){clear();dimension=p.dimension();}
        NativeSpellMotifs.accept(p,tick);
        var id=p.instance();
        if(p.phase()==SpellVisualPayload.END){
            ACTIVE.remove(id);ENDED.put(id,tick+120);
            if(ENDED.size()>128)ENDED.remove(ENDED.keySet().iterator().next());
            return;
        }
        if(ENDED.containsKey(id))return;
        var before=ACTIVE.get(id);
        if(p.phase()==SpellVisualPayload.UPDATE){if(before!=null)before.update(p);return;}
        if(before!=null&&before.event.phase()==p.phase())return;
        if(hit(p)||fire(p)&&(p.phase()==SpellVisualPayload.RELEASE||p.phase()==SpellVisualPayload.IMPACT)){
            ACTIVE.put(id,new Visual(p,tick));
            if(ACTIVE.size()>64)ACTIVE.remove(ACTIVE.keySet().iterator().next());
        }
        if(!primary(p)||mc.player==null||!mc.player.getUuid().equals(p.owner()))return;
        var book=ArcanaGrimoire.catalog();
        if(book==null)return;
        var skill=book.schools().values().stream().flatMap(row->row.skills().stream())
            .filter(candidate->candidate.id().equals(p.skill().toString())).findFirst().orElse(null);
        if(skill==null||!skill.ultimate())return;
        if(p.phase()==SpellVisualPayload.TELEGRAPH&&p.direction().lengthSquared()>0&&!fire(p))
            mc.player.playSound(ArcanaSounds.ULTIMATE_CHARGE,.30f,1);
        if(p.phase()==SpellVisualPayload.RELEASE||p.phase()==SpellVisualPayload.IMPACT){
            shake=.24f;flash=4;flashRgb=SchoolTheme.fromSkill(skill.id()).primaryRgb();
        }
    }

    public static void tick(MinecraftClient mc){
        tick++;
        if(mc.world==null||dimension!=null&&!dimension.equals(mc.world.getRegistryKey().getValue())){clear();return;}
        NativeSpellMotifs.tick(mc,tick);
        if(flash>0)flash--;
        shake=Math.max(0,shake*.8f-.03f);
        ACTIVE.values().removeIf(v->tick>=v.expires);
        ENDED.values().removeIf(time->tick>=time);
        if(mc.player==null)return;
        var quality=ClientPreferences.vfxQuality();
        int budget=quality==ClientPreferences.VfxQuality.LOW||mc.getCurrentFps()>0&&mc.getCurrentFps()<45?5:12;
        for(var v:ACTIVE.values()){
            if(budget<=0)break;
            var e=v.event;
            if(!fire(e)||mc.player.squaredDistanceTo(v.at)>32*32)continue;
            long age=tick-v.born;
            boolean meteor=e.skill().toString().equals(METEOR),vortex=e.skill().toString().equals(VORTEX);
            int n=0;
            if(e.phase()==SpellVisualPayload.IMPACT&&age<=1)n=meteor&&primary(e)?8:2;
            else if(e.phase()==SpellVisualPayload.RELEASE&&vortex&&age%4==1)n=2;
            else if(e.phase()==SpellVisualPayload.RELEASE&&!primary(e)&&age%2==1)n=2;
            else if(e.phase()==SpellVisualPayload.RELEASE&&primary(e)&&!meteor&&!vortex&&age<=1)n=2;
            int hardCap=meteor?quality.ultimateCap:quality.normalCap;
            n=Math.min(n,Math.min(budget,Math.max(0,hardCap-v.particles)));
            for(int i=0;i<n;i++){
                double angle=i*2.39996+age*.53,r=vortex?e.dimensions().x*.27:meteor&&primary(e)?.4+.32*i:.16+i*.05;
                var at=v.at.add(Math.cos(angle)*r,.12+i*.04,Math.sin(angle)*r);
                var type=meteor?(i%3==0?ParticleTypes.LAVA:ParticleTypes.SMOKE):ParticleTypes.SMALL_FLAME;
                mc.world.addParticle(type,at.x,at.y,at.z,Math.cos(angle)*.035,.025+i*.012,Math.sin(angle)*.035);
            }
            budget-=n;v.particles+=n;
        }
    }

    public static float[] cameraShakeOffset(float delta){
        if(shake<=.01f||!ClientPreferences.cameraShake())return new float[]{0,0};
        double t=(tick+delta)*2.1;
        return new float[]{(float)Math.sin(t*1.7)*shake,(float)Math.cos(t*2.3)*shake*.7f};
    }
    public static void renderScreenFlash(DrawContext draw){
        if(flash<=0||ClientPreferences.reducedFlash())return;
        int w=draw.getScaledWindowWidth(),h=draw.getScaledWindowHeight(),c=(flash*5<<24)|flashRgb&0xffffff;
        // Tiny edge response; never washes out the world or the HUD.
        draw.fill(0,0,w,2,c);draw.fill(0,h-2,w,h,c);
    }

    public static void renderWorld(WorldRenderContext ctx){
        NativeSpellMotifs.render(ctx,tick);
        if(ACTIVE.isEmpty()||ctx.matrixStack()==null)return;
        var camera=ctx.camera();var eye=camera.getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        float sub=ctx.tickCounter().getTickDelta(false);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();RenderSystem.depthMask(false);RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        try{
            RenderSystem.setShaderTexture(0,BASALT);
            var rock=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
            for(var v:ACTIVE.values()){
                var e=v.event;
                if(!METEOR.equals(e.skill().toString())||primary(e)||e.phase()!=SpellVisualPayload.RELEASE||v.at.squaredDistanceTo(eye)>64*64)continue;
                var at=v.last.lerp(v.at,Math.clamp(tick-v.updated+sub,0,1)).subtract(eye);
                cube(rock,m,at,.80);cube(rock,m,at.add(-.66,.30,.54),.43);
            }
            var built=rock.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
            RenderSystem.setShaderTexture(0,CHIP);
            var sparks=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
            var u=new Vec3d(1,0,0).rotateY((float)Math.toRadians(-camera.getYaw())).multiply(.28);
            var up=new Vec3d(0,.32,0);
            for(var v:ACTIVE.values()){
                double dist=v.at.squaredDistanceTo(eye),age=tick-v.born+sub;
                if(!hit(v.event)||dist<.81||dist>36*36)continue;
                var center=v.at.subtract(eye).add(0,.11+age*.018,0);
                int shade=SchoolTheme.fromSkill(v.event.skill().toString()).highlightRgb();
                quad(sparks,m,center.subtract(u),center.add(u),center.add(u).add(up),center.subtract(u).add(up),
                    shade,(int)(185*(1-Math.clamp(age/7,0,1))));
            }
            built=sparks.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void quad(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d c,Vec3d d,Vec3d e,int color,int alpha){
        Vec3d[] points={a,c,d,e};
        for(int i=0;i<4;i++){
            var v=points[i];
            b.vertex(m,(float)v.x,(float)v.y,(float)v.z).texture(i==1||i==2?1:0,i<2?1:0)
                .color(color>>16&255,color>>8&255,color&255,alpha);
        }
    }
    private static void cube(BufferBuilder b,Matrix4f m,Vec3d center,double s){
        var x=new Vec3d(s,0,0);var y=new Vec3d(0,s,0);var z=new Vec3d(0,0,s);
        Vec3d a=center.subtract(x).subtract(y).subtract(z),c=a.add(z.multiply(2)),
            d=a.add(x.multiply(2)),e=c.add(x.multiply(2)),up=y.multiply(2);
        quad(b,m,a,d,d.add(up),a.add(up),0xc1aea4,255);
        quad(b,m,c,e,e.add(up),c.add(up),0xf2dfcf,255);
        quad(b,m,a,c,c.add(up),a.add(up),0xd2c4bd,255);
        quad(b,m,d,e,e.add(up),d.add(up),0xc9b8ab,255);
        quad(b,m,a.add(up),d.add(up),e.add(up),c.add(up),0xffe6d7,255);
        quad(b,m,a,d,e,c,0xa89489,255);
    }
}
