package com.arcanaworld.client.vfx;

import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.AdvancedSpellSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

/** Lifecycle, ownership, distance and rendering budgets for the remaining independently authored kits. */
final class AdvancedSkillArt {
    private record Art(SpellVisualPayload p,Vec3d previous,long start,long update,long end){}
    private static final Map<UUID,Art> ACTIVE=new LinkedHashMap<>();
    private static final Map<UUID,Long> ENDED=new LinkedHashMap<>(),CUES=new LinkedHashMap<>();
    private AdvancedSkillArt(){}
    static void clear(){ACTIVE.clear();ENDED.clear();CUES.clear();}
    static void tick(long at){ACTIVE.values().removeIf(x->x.end<=at);ENDED.values().removeIf(x->x<=at);CUES.values().removeIf(x->x<=at);}
    static void accept(MinecraftClient client,SpellVisualPayload p,long time){
        if(!p.skill().getNamespace().equals("arcanaworld")||!AdvancedSpellSounds.contains(p.skill().getPath())
                &&!p.skill().getPath().equals("sound_innate_echo"))return;
        var key=p.instance();
        if(p.phase()==SpellVisualPayload.END){
            ACTIVE.remove(key);ENDED.put(key,time+200);
            if(ENDED.size()>200)ENDED.remove(ENDED.keySet().iterator().next());
            return;
        }
        if(ENDED.containsKey(key))return;
        var previous=ACTIVE.get(key);
        boolean update=p.phase()==SpellVisualPayload.UPDATE;
        if(update&&previous==null)return;
        if(previous==null&&ACTIVE.size()>=56){
            if(p.phase()==SpellVisualPayload.IMPACT||p.phase()==SpellVisualPayload.TELEGRAPH)return;
            var replace=ACTIVE.entrySet().stream().filter(e->e.getValue().p.phase()==SpellVisualPayload.IMPACT
                ||e.getValue().p.phase()==SpellVisualPayload.TELEGRAPH).findFirst();
            if(replace.isEmpty())return;
            ACTIVE.remove(replace.get().getKey());
        }
        if(!update&&previous!=null&&previous.p.phase()==p.phase()&&p.phase()!=SpellVisualPayload.TELEGRAPH)return;
        ACTIVE.put(key,new Art(p,update?previous.p.origin():p.origin(),update?previous.start:time,time,time+Math.max(1,p.duration())));
        if(p.phase()==SpellVisualPayload.RELEASE&&client.world!=null&&AdvancedSpellSounds.contains(p.skill().getPath())
                &&CUES.putIfAbsent(p.cast(),time+40)==null){
            var sound=AdvancedSpellSounds.get(p.skill().getPath());var pos=p.origin();
            client.world.playSound(pos.x,pos.y,pos.z,sound,SoundCategory.PLAYERS,.38f,1,false);
        }
    }
    static void render(WorldRenderContext ctx,long tick){
        if(ACTIVE.isEmpty()||ctx.matrixStack()==null)return;
        var camera=ctx.camera().getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        double now=tick+ctx.tickCounter().getTickDelta(false);
        boolean low=MinecraftClient.getInstance().getCurrentFps()<45||ACTIVE.size()>18;
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        try{
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var e:ACTIVE.values()){
                var p=e.p;
                if(p.origin().squaredDistanceTo(camera)>4096)continue;
                var at=e.previous.lerp(p.origin(),Math.clamp((now-e.update)/2,0,1)).subtract(camera);
                var f=p.direction().normalize();if(f.lengthSquared()==0)f=new Vec3d(0,0,1);
                var side=f.crossProduct(new Vec3d(0,1,0)).normalize();if(side.lengthSquared()==0)side=new Vec3d(1,0,0);
                double age=Math.max(0,now-e.start),t=Math.clamp(age/Math.max(1,e.end-e.start),0,1);
                double a=(p.phase()==SpellVisualPayload.TELEGRAPH?130:218)*Math.clamp((e.end-now)/2,0,1);
                SpellAccents.draw(b,m,p,at,f,side,age,t,a,low);
                boolean child=!p.instance().equals(p.cast());
                var id=p.skill().getPath();var g=p.dimensions();int underscore=id.indexOf('_');
                if(id.equals("sound_innate_echo")){
                    drawEcho(b,m,at,f,side,child,t,a);
                    continue;
                }
                if(underscore<0)continue;
                switch(id.substring(0,underscore)){
                    case "metal","poison"->MetalPoisonArt.draw(b,m,id,p.phase(),child,at,f,side,g,age,t,a,low);
                    case "light","shadow"->LightShadowArt.draw(b,m,id,p.phase(),child,at,f,side,g,age,t,a,low);
                    case "sound","blood"->SoundBloodArt.draw(b,m,id,p.phase(),child,at,f,side,g,age,t,a,low);
                    case "gravity","spatial"->GravitySpatialArt.draw(b,m,id,p.phase(),child,at,f,side,g,age,t,a,low);
                    case "chrono","chaos"->ChronoChaosArt.draw(b,m,id,p.phase(),child,at,f,side,g,age,t,a,low);
                    default->{}
                }
            }
            var result=b.endNullable();if(result!=null)BufferRenderer.drawWithGlobalProgram(result);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }

    private static void drawEcho(BufferBuilder b,org.joml.Matrix4f m,Vec3d at,Vec3d forward,Vec3d side,boolean found,double t,double alpha){
        int teal=0x9fdfdc;
        if(found){
            var up=new Vec3d(0,1,0);
            for(int i:new int[]{-1,1}){
                var upper=at.add(side.multiply(i*.21)).add(up.multiply(.18));
                SpellMesh.beam(b,m,upper,upper.add(side.multiply(i*-.08)),.020,teal,alpha);
                SpellMesh.beam(b,m,upper,upper.subtract(up.multiply(.13)),.020,teal,alpha);
                var lower=at.add(side.multiply(i*.21)).subtract(up.multiply(.18));
                SpellMesh.beam(b,m,lower,lower.add(side.multiply(i*-.08)),.020,teal,alpha);
                SpellMesh.beam(b,m,lower,lower.add(up.multiply(.13)),.020,teal,alpha);
            }
            return;
        }
        double r=.6+3.8*t;
        for(int i=0;i<7;i++){
            double f1=Math.toRadians(-50+i*100.0/7),f2=f1+Math.toRadians(9);
            var a=at.add(forward.multiply(Math.cos(f1)*r)).add(side.multiply(Math.sin(f1)*r)).add(0,-.21,0);
            var c=at.add(forward.multiply(Math.cos(f2)*r)).add(side.multiply(Math.sin(f2)*r)).add(0,-.21,0);
            SpellMesh.beam(b,m,a,c,.024,teal,alpha*.72);
        }
    }
}
