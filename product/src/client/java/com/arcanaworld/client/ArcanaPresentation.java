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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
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
            // Legacy compatibility only; the product renders its authoritative SpellVisualPayload.
            if(Boolean.getBoolean("arcanaworld.integrationProbe"))com.arcanaworld.verification.ClientIntegrationProbe.released();
        }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->clear());
        ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->clear());
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            ticks++;HybridVfxEngine.tick(client);
            Identifier current=client.world==null?null:client.world.getRegistryKey().getValue();
            if(!Objects.equals(current,dimension)){SpellTargetingPreview.cancel();dimension=current;}
            MAP.tick(client,ticks,(client.currentScreen instanceof ArcanaDashboard screen&&screen.wantsMap())
                ||(ArcanaUiSettings.enabled(ArcanaUiSettings.Option.MINIMAP)&&hudVisible(client)));
            while(dashboard.wasPressed())if(client.player!=null&&client.currentScreen==null)client.setScreen(new ArcanaDashboard());
            while(wheel.wasPressed())if(client.player!=null&&client.currentScreen==null)client.setScreen(state.contains("yin_yang")?new YinYangBook(null):new SchoolWheelScreen(wheel));
            SpellTargetingPreview.input(client,SKILL_KEYS,state);
            while(skillBook.wasPressed())if(client.player!=null&&client.currentScreen==null)client.setScreen(state.contains("yin_yang")?new YinYangBook(null):new SkillBookScreen());
            while(stance.wasPressed())if(client.player!=null&&client.currentScreen==null&&ClientPlayNetworking.canSend(ToggleStancePayload.ID))
                ClientPlayNetworking.send(new ToggleStancePayload((byte)1));
        });
        HudRenderCallback.EVENT.register((draw,counter)->{
            var client=MinecraftClient.getInstance();
            if(!hudVisible(client))return;
            HybridVfxEngine.renderScreenFlash(draw);
            var clearance=HudClearance.sample(client);
            var occupied=SPELL_HUD.render(draw,client,state,ticks,clearance);
            ArcanaWorldHud.render(draw,client,state,clearance,occupied);
        });
    }
    private static void clear(){VIEW.clear();HybridVfxEngine.clear();SpellTargetingPreview.cancel();MAP.clear();SPELL_HUD.clear();com.arcanaworld.magic.SpellPassives.clearClient();state=new NbtCompound();dimension=null;flashUntil=0;failureTick=Long.MIN_VALUE;}
}
