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
    private static final ClientArcanaState VIEW=new ClientArcanaState();
    static ClientArcanaState state(){return VIEW;}
    static NbtCompound stateView(){return state;}
    static boolean hasSnapshot(){return state.contains("core_realm");}
    static net.minecraft.text.Text schoolName(String id){return net.minecraft.text.Text.translatable("school."+id.replace(':','.'));}
    static NbtCompound activeRow(NbtCompound state){
        String active=state.getString("active_school");
        if(active.isEmpty())return null;
        var rows=state.getList("schools",net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
        for(int i=0;i<rows.size();i++)if(active.equals(rows.getCompound(i).getString("id")))return rows.getCompound(i);
        return null;
    }
    static boolean hudVisible(MinecraftClient client){
        return client.player!=null&&client.world!=null&&client.currentScreen==null&&!client.options.hudHidden
            &&!client.getDebugHud().shouldShowDebugHud()&&!client.player.isSpectator();
    }
    static final ArcanaMap MAP=new ArcanaMap();
    static NbtCompound stateSnapshot(){return state.copy();}
    static String activeSchool(){return state.getString("active_school");}
    private static final SpellHud SPELL_HUD=new SpellHud();
    private static final KeyBinding[] SKILL_KEYS=new KeyBinding[4];
    static String boundKey(int slot){
        if(slot<1||slot>4||SKILL_KEYS[slot-1].isUnbound())return "-";
        return SKILL_KEYS[slot-1].getBoundKeyLocalizedText().getString();
    }
    static String innateKey(){return stance==null||stance.isUnbound()?"-":stance.getBoundKeyLocalizedText().getString();}
    public static void confirmedSpellHit(){SPELL_HUD.hit(ticks);}
    private static long ticks, flashUntil, failureTick=Long.MIN_VALUE;
    private static Identifier dimension;
    private record Visual(CastReleasePayload release, long start) {}
    private static final LinkedHashMap<UUID,Visual> VISUALS=new LinkedHashMap<>();
    private static KeyBinding cast;
    private static final KeyBinding[] otherCasts=new KeyBinding[3];
    private static KeyBinding skillBook,stance,dashboard,wheel;
    public static void register() {
        com.arcanaworld.client.vfx.SpellWorldVfx.register();
        ArcanaUiSettings.load();
        WorldRenderEvents.LAST.register(HybridVfxEngine::renderWorld);
        SpellTargetingPreview.register();
        dashboard=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.dashboard",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_J,"category.arcanaworld.skills"));
        wheel=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.radial_wheel",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_G,"category.arcanaworld.skills"));
        ClientPlayNetworking.registerGlobalReceiver(OpenOfficialPayload.ID,(payload,context)->context.client().execute(()->{
            var client=context.client();
            if(client.world!=null&&client.player!=null&&client.currentScreen==null
                &&client.world.getEntityById(payload.entityId()) instanceof com.arcanaworld.entities.ArcanaNpcEntity)
                client.setScreen(new ArcanaServicesScreen(null,true));
        }));
        // No undocumented default binding: Owner can map this in Vanilla Controls.
        cast=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.cast_skill_1",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.skills"));
        for(int i=0;i<3;i++)otherCasts[i]=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.cast_skill_"+(i+2),InputUtil.Type.KEYSYM,
            i==0?GLFW.GLFW_KEY_R:GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.skills"));
        SKILL_KEYS[0]=cast;System.arraycopy(otherCasts,0,SKILL_KEYS,1,otherCasts.length);
        skillBook=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.skill_interface",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.skills"));
        stance=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.toggle_passive_stance",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_V,"category.arcanaworld.skills"));
        ClientPlayNetworking.registerGlobalReceiver(PlayerSyncPayload.ID,(payload,context)->context.client().execute(()->{
            var previous=VIEW.activeSchoolView();
            state.copyFrom(payload.delta());VIEW.applyDelta(payload.delta());SPELL_HUD.update(state,ticks); long failure=state.getLong("failure_tick");
            var local=context.client().player;
            if(local!=null){
                var active=VIEW.activeSchoolView();
                if(previous!=null&&active!=null&&previous.id().equals(active.id())&&previous.stanceAlternate()!=active.stanceAlternate()
                        &&"STANCE_CHANGED".equals(state.getString("result")))
                    local.playSound(com.arcanaworld.presentation.ArcanaSounds.STANCE_TOGGLE,.4f,1);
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
            ticks++;HybridVfxEngine.tick(client);
            Identifier current=client.world==null?null:client.world.getRegistryKey().getValue();
            if(!Objects.equals(current,dimension)){VISUALS.clear();SpellTargetingPreview.cancel();dimension=current;}
            VISUALS.values().removeIf(visual->ticks-visual.start>6);
            MAP.tick(client,ticks,(client.currentScreen instanceof ArcanaDashboard screen&&screen.wantsMap())
                ||(ArcanaUiSettings.enabled(ArcanaUiSettings.Option.MINIMAP)&&hudVisible(client)));
            while(dashboard.wasPressed())if(client.player!=null&&client.currentScreen==null)client.setScreen(new ArcanaDashboard());
            while(wheel.wasPressed())if(client.player!=null&&client.currentScreen==null)client.setScreen(new SchoolWheelScreen(wheel));
            SpellTargetingPreview.input(client,SKILL_KEYS,state);
            while(skillBook.wasPressed())if(client.player!=null&&client.currentScreen==null)client.setScreen(new SkillBookScreen());
            while(stance.wasPressed())if(client.player!=null&&client.currentScreen==null&&ClientPlayNetworking.canSend(ToggleStancePayload.ID))
                ClientPlayNetworking.send(new ToggleStancePayload((byte)1));
        });
        HudRenderCallback.EVENT.register((draw,counter)->{
            var client=MinecraftClient.getInstance();
            if(hudVisible(client))HybridVfxEngine.renderScreenFlash(draw);
            SPELL_HUD.render(draw,client,state,ticks,SKILL_KEYS,stance,flashUntil);
            ArcanaWorldHud.render(draw,client,state);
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
    private static void clear(){VIEW.clear();HybridVfxEngine.clear();SpellTargetingPreview.cancel();MAP.clear();SPELL_HUD.clear();com.arcanaworld.magic.SpellPassives.clearClient();state=new NbtCompound();VISUALS.clear();dimension=null;flashUntil=0;failureTick=Long.MIN_VALUE;}
}
