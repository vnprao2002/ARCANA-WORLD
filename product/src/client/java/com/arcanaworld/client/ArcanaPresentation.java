package com.arcanaworld.client;

import com.arcanaworld.network.*;
import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.render.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.glfw.GLFW;

/** Presentation consumes only confirmed server state; no local Mana/CD/damage prediction. */
public final class ArcanaPresentation {
    private static NbtCompound state = new NbtCompound();
    static NbtCompound stateSnapshot(){return state.copy();}
    private static long ticks, flashUntil, failureTick=Long.MIN_VALUE;
    private static Identifier dimension;
    private record Visual(CastReleasePayload release, long start) {}
    private static final LinkedHashMap<UUID,Visual> VISUALS=new LinkedHashMap<>();
    private static KeyBinding cast;
    private static final KeyBinding[] otherCasts=new KeyBinding[3];
    private static KeyBinding skillBook,stance;
    public static void register() {
        com.arcanaworld.client.vfx.SpellWorldVfx.register();
        // No undocumented default binding: Owner can map this in Vanilla Controls.
        cast=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.cast_skill_1",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.skills"));
        for(int i=0;i<3;i++)otherCasts[i]=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.cast_skill_"+(i+2),InputUtil.Type.KEYSYM,
            i==0?GLFW.GLFW_KEY_R:GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.skills"));
        skillBook=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.skill_interface",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.skills"));
        stance=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.toggle_passive_stance",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.skills"));
        ClientPlayNetworking.registerGlobalReceiver(PlayerSyncPayload.ID,(payload,context)->context.client().execute(()->{
            state.copyFrom(payload.delta()); long failure=state.getLong("failure_tick");
            var local=context.client().player;
            if(local!=null){
                String school=state.getString("active_school");
                boolean alternate=false;
                var schools=state.getList("schools",net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
                for(int i=0;i<schools.size();i++){
                    var row=schools.getCompound(i);
                    if(school.equals(row.getString("id"))){alternate=row.getBoolean("stance_alternate");break;}
                }
                com.arcanaworld.magic.SpellPassives.clientView(local.getUuid(),school,alternate);
            }
            if(failure!=failureTick && state.getString("result").equals("CAST_FAILED_INSUFFICIENT_MANA")) {
                flashUntil=ticks+8;
                if(context.client().player!=null)context.client().player.playSound(com.arcanaworld.presentation.ArcanaSounds.MANA_DEPLETED,.35f,1);
            }
            failureTick=failure;
        }));
        ClientPlayNetworking.registerGlobalReceiver(CastReleasePayload.ID,(payload,context)->context.client().execute(()->{
            if(context.client().world==null || !context.client().world.getRegistryKey().getValue().equals(payload.dimension()))return;
            if(VISUALS.putIfAbsent(payload.cast(),new Visual(payload,ticks))!=null)return;
            var b=payload.box();
            context.client().world.playSound(b.rearX(),b.rearY(),b.rearZ(),com.arcanaworld.presentation.ArcanaSounds.SPARK_RELEASE,net.minecraft.sound.SoundCategory.PLAYERS,.6f,1,false);
            for(var hit:payload.appliedHits())context.client().world.playSound(hit.x,hit.y,hit.z,com.arcanaworld.presentation.ArcanaSounds.SPARK_IMPACT,net.minecraft.sound.SoundCategory.PLAYERS,.2f,1,false);
            var random=new Random(payload.cast().getLeastSignificantBits());
            int embers=context.client().getCurrentFps()<45?4:8;
            for(int i=0;i<embers;i++) {
                double along=(.2+random.nextDouble()*.5)*b.length(),side=(random.nextDouble()-.5)*b.width()*.7;
                context.client().world.addParticle(net.minecraft.particle.ParticleTypes.FLAME,
                    b.rearX()+b.forwardX()*along+b.forwardZ()*side,b.rearY()+random.nextDouble()*.15,b.rearZ()+b.forwardZ()*along-b.forwardX()*side,
                    b.forwardX()*.03,.01,b.forwardZ()*.03);
            }
            if(Boolean.getBoolean("arcanaworld.integrationProbe"))com.arcanaworld.verification.ClientIntegrationProbe.released();
            while(VISUALS.size()>64)VISUALS.remove(VISUALS.keySet().iterator().next());
        }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->clear());
        ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->clear());
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            ticks++;
            Identifier current=client.world==null?null:client.world.getRegistryKey().getValue();
            if(!Objects.equals(current,dimension)){VISUALS.clear();dimension=current;}
            VISUALS.values().removeIf(visual->ticks-visual.start>6);
            while(cast.wasPressed())if(client.player!=null && client.currentScreen==null && ClientPlayNetworking.canSend(CastIntentPayload.ID))
                ClientPlayNetworking.send(new CastIntentPayload(0,client.player.getRotationVec(1),Optional.empty()));
            for(int i=0;i<3;i++)while(otherCasts[i].wasPressed())if(client.player!=null&&client.currentScreen==null&&ClientPlayNetworking.canSend(CastIntentPayload.ID))
                ClientPlayNetworking.send(new CastIntentPayload(i+1,client.player.getRotationVec(1),Optional.empty()));
            while(skillBook.wasPressed())if(client.player!=null&&client.currentScreen==null)client.setScreen(new SkillBookScreen());
            while(stance.wasPressed())if(client.player!=null&&client.currentScreen==null&&ClientPlayNetworking.canSend(ToggleStancePayload.ID))
                ClientPlayNetworking.send(new ToggleStancePayload((byte)1));
        });
        HudRenderCallback.EVENT.register((draw,counter)->{
            var client=MinecraftClient.getInstance();
            if(client.player==null || client.currentScreen!=null || client.options.hudHidden || !state.getBoolean("registered") || client.getDebugHud().shouldShowDebugHud())return;
            int x=8,y=Math.max(8,client.getWindow().getScaledHeight()-160),w=182;
            draw.fill(x,y,x+w,y+66,0xd91c242e);draw.fill(x,y,x+2,y+66,ticks<flashUntil?0xffe64a43:0xffb57949);
            draw.fill(x+4,y+20,x+w-5,y+27,0xff101820);
            int manaWidth=(int)((w-9)*Math.clamp(state.getDouble("mana")/Math.max(1,state.getInt("max_mana")),0,1));
            draw.fill(x+4,y+20,x+4+manaWidth,y+27,ticks<flashUntil?0xffe64a43:0xff389ca4);
            draw.drawText(client.textRenderer,net.minecraft.text.Text.translatable("school."+state.getString("active_school").replace(':','.')).getString()+"  C"+state.getInt("core_realm")+" / E"+state.getInt("elemental_realm")+(state.getBoolean("fixture")?"  [TEST]":""),x+7,y+5,0xffd9be93,false);
            draw.drawText(client.textRenderer,String.format(Locale.ROOT,"Mana %.1f / %d",state.getDouble("mana"),state.getInt("max_mana")),x+7,y+30,0xffe0e6e9,false);
            String progress=state.getInt("mastery_level")==1000?"MAX":String.format(Locale.ROOT,"%.2f / %.0f",state.getLong("mastery_exp")/1000.0,state.getLong("mastery_threshold")/1000.0);
            draw.drawText(client.textRenderer,"Mastery "+state.getInt("mastery_level")+"  "+progress,x+7,y+41,0xff99cbd0,false);
            if(state.getBoolean("damage_known"))draw.drawText(client.textRenderer,String.format(Locale.ROOT,"Dmg %.3f  Cost %d  CD %.1fs",state.getDouble("damage"),state.getInt("mana_cost"),state.getLong("cooldown")/20.0),x+7,y+53,0xffe0e6e9,false);
            String result=state.getString("result");
            if(result.equals("CAST_FAILED_INSUFFICIENT_MANA") || result.equals("INTERRUPTED") || result.equals("STORAGE_ERROR"))
                draw.drawText(client.textRenderer,net.minecraft.text.Text.translatable("cast.arcanaworld."+result.toLowerCase(Locale.ROOT)),x+7,y+71,0xffff8c7c,true);
        });
        WorldRenderEvents.LAST.register(context->{
            if(VISUALS.isEmpty() || context.matrixStack()==null)return;
            var client=MinecraftClient.getInstance(); if(client.world==null)return;
            var matrix=context.matrixStack().peek().getPositionMatrix();var camera=context.camera().getPos();
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0,Identifier.of("arcanaworld","textures/vfx/fire/spark_ribbon.png"));
            var buffer=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
            for(var visual:VISUALS.values()) {
                if(!client.world.getRegistryKey().getValue().equals(visual.release.dimension()))continue;
                var box=visual.release.box();double progress=Math.clamp((ticks-visual.start+context.tickCounter().getTickDelta(false))/6.0,0,1);
                int alpha=(int)(255*(1-progress));
                for(int i=0;i<12;i++) {
                    double a=-1+i/6.0,b=-1+(i+1)/6.0;
                    for(int vertex=0;vertex<4;vertex++) {
                        double across=(vertex==0||vertex==3)?a:b;
                        double halfThickness=.025+.32*(1-Math.pow(Math.abs(across),1.5));
                        double edge=vertex<2?-halfThickness:halfThickness;
                        double along=Math.clamp(box.length()*progress-box.length()*.18*across*across+edge,0,box.length());
                        double right=across*box.width()*.5;
                        double wx=box.rearX()+box.forwardX()*along+box.forwardZ()*right-camera.x;
                        double wz=box.rearZ()+box.forwardZ()*along-box.forwardX()*right-camera.z;
                        buffer.vertex(matrix,(float)wx,(float)(box.rearY()-camera.y),(float)wz).texture((float)((across+1)*.5),vertex<2?0:1).color(255,255,255,alpha);
                    }
                }
            }
            var ribbonMesh=buffer.endNullable();if(ribbonMesh!=null)BufferRenderer.drawWithGlobalProgram(ribbonMesh);
            RenderSystem.setShaderTexture(0,Identifier.of("arcanaworld","textures/vfx/fire/spark_impact.png"));
            var impacts=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
            boolean hasImpacts=false;
            for(var visual:VISUALS.values()) {
                var box=visual.release.box();int frame=(int)Math.min(3,(ticks-visual.start)*4/6);
                for(var hit:visual.release.appliedHits()) {
                    hasImpacts=true;
                    for(int vertex=0;vertex<4;vertex++) {
                        double horizontal=(vertex==0||vertex==3)?-.2:.2;
                        double vertical=vertex<2?-.2:.2;
                        impacts.vertex(matrix,(float)(hit.x+box.forwardZ()*horizontal-camera.x),(float)(hit.y+vertical-camera.y),(float)(hit.z-box.forwardX()*horizontal-camera.z))
                            .texture((vertex==0||vertex==3)?0:1,(frame+(vertex<2?1:0))/4f).color(255,255,255,220);
                    }
                }
            }
            var impactMesh=impacts.endNullable();if(impactMesh!=null)BufferRenderer.drawWithGlobalProgram(impactMesh);
            RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();
        });
    }
    private static void clear(){com.arcanaworld.magic.SpellPassives.clearClient();state=new NbtCompound();VISUALS.clear();dimension=null;flashUntil=0;failureTick=Long.MIN_VALUE;}
}
