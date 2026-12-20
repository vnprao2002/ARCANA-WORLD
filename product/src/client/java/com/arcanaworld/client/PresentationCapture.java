package com.arcanaworld.client;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.magic.*;
import com.arcanaworld.network.CastIntentPayload;
import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.player.*;
import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.gen.*;
import net.minecraft.world.level.LevelInfo;

/** Opt-in framebuffer contact sheet from real screens and real C2S casts in a NEW disposable world.
 * No local visual injection, EULA override, production player or game acceptance assertion.
 */
final class PresentationCapture {
    private static final boolean UI_ONLY=Boolean.getBoolean("arcanaworld.interfaceStudy");
    private static final boolean MOTION=UI_ONLY||Boolean.getBoolean("arcanaworld.motionStudy");
    private static final String WORLD="Arcana-Presentation-"+System.currentTimeMillis();
    private static boolean started,prepared,finished;
    private static int elapsed,scene,age,exitAt;
    private static volatile boolean sceneReady;
    private static boolean waitingForIceShatter,iceShatterSeen,iceShatterCaptured;
    private static int iceFrames;
    private static UUID iceOwner;
    private static long castRequestFeedback;
    // Read and written exclusively on the integrated server thread in the generated test world.
    private static final List<UUID> SCENE_TARGETS=new ArrayList<>();
    private PresentationCapture(){}
    static void register(){
        ClientTickEvents.END_CLIENT_TICK.register(PresentationCapture::tick);
        WorldRenderEvents.END.register(ctx->{if(waitingForIceShatter&&iceShatterSeen&&iceFrames<2)iceFrames++;});
    }
    /** Called only when the native renderer admits the Ice shatter material. */
    static void onIceShatter(SpellVisualPayload event){
        if(waitingForIceShatter&&!iceShatterSeen&&event.owner().equals(iceOwner))iceShatterSeen=true;
    }
    private static void tick(MinecraftClient client){
        elapsed++;
        client.options.getSoundVolumeOption(net.minecraft.sound.SoundCategory.MASTER).setValue(0.0);
        client.options.pauseOnLostFocus=false;
        if(finished){if(elapsed>=exitAt)client.scheduleStop();return;}
        if(elapsed>14000){ArcanaWorld.LOGGER.error("Presentation capture timed out");finish(client);return;}
        if(!started&&client.getOverlay()==null&&(client.currentScreen instanceof TitleScreen
                ||client.currentScreen!=null&&client.currentScreen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen"))){
            started=true;
            client.options.getViewDistance().setValue(3);client.options.getSimulationDistance().setValue(5);
            client.options.getMaxFps().setValue(60);
            var rules=new GameRules();rules.get(GameRules.DO_MOB_SPAWNING).set(false,null);rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false,null);
            var info=new LevelInfo(WORLD,GameMode.SURVIVAL,false,Difficulty.NORMAL,true,rules,DataConfiguration.SAFE_MODE);
            client.createIntegratedServerLoader().createAndStart(WORLD,info,new GeneratorOptions(190195L,false,false),
                registries->registries.get(RegistryKeys.WORLD_PRESET).get(WorldPresets.FLAT).createDimensionsRegistryHolder(),client.currentScreen);
            return;
        }
        if(client.player==null||client.world==null||client.getServer()==null||client.getOverlay()!=null)return;
        if(!prepared){
            prepared=true;
            client.options.getPerspective();client.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
            client.getServer().execute(()->{
                var server=client.getServer();var world=server.getOverworld();world.setTimeOfDay(13000);
                var player=server.getPlayerManager().getPlayerList().getFirst();player.teleport(world,.5,-60,.5,0,9);
                for(int x=-14;x<=14;x++)for(int z=-8;z<=28;z++)world.setBlockState(new BlockPos(x,-61,z),net.minecraft.block.Blocks.POLISHED_DEEPSLATE.getDefaultState());
                resetTargets(world);
                ArcanaServer.update(player,s->PlayerArcana.fullSkillFixture(MagicSchool.FIRE));
                ArcanaServer.syncProgression(player);sceneReady=true;
            });
            return;
        }
        if(!sceneReady)return;
        age++;
        if(scene<6){
            if(age==20){
                switch(scene){
                    case 0->client.setScreen(new ArcanaDashboard());
                    case 1->client.setScreen(new SkillBookScreen());
                    case 2->client.setScreen(new ArcanaGrimoire(null));
                    case 3->client.setScreen(new ArcanaServicesScreen(null,false));
                    case 4->client.setScreen(new CultivationBreakthroughScreen(null));
                    default->client.setScreen(null);
                }
            }
            if(age==35)capture(client,"ui-"+new String[]{"character","skills","grimoire","services","cultivation","hud"}[scene]);
            if(age>=40){client.setScreen(null);age=0;scene++;}
            return;
        }
        int index=scene-6;
        if(MOTION)index=index==0?1:(index-1)*4+3;
        if(index>=68){finish(client);return;}
        var school=MagicSchool.values()[index/4];int slot=index%4;
        var spec=SkillResources.fullCatalog().slot(school,slot+1);
        if(age==1){
            sceneReady=false;
            client.getServer().execute(()->{
                var player=client.getServer().getPlayerManager().getPlayerList().getFirst();
                SpellTasks.cleanup(player.getUuid());TemporaryConstructs.restoreOwner(player.getUuid());
                resetTargets(player.getServerWorld());
                player.teleport(player.getServerWorld(),.5,-60,.5,0,9);
                ArcanaServer.update(player,s->PlayerArcana.fullSkillFixture(school));ArcanaServer.syncProgression(player);
                sceneReady=true;
            });
        }
        if(MOTION&&age>=6&&age<=10&&slot==1){
            client.setScreen(null);
            SpellTargetingPreview.inspect(client,spec.id());
            if(age==10)capture(client,"aim");
        }
        if(UI_ONLY&&age>=11){finish(client);return;}
        if(MOTION&&slot==3){
            String prefix=school.name().toLowerCase(Locale.ROOT)+"-4-";
            if(age==12+spec.castTicks()/2)capture(client,prefix+"chant");
            int offset=age-12-spec.castTicks();
            if(offset==2||offset==10||offset==17)capture(client,prefix+"t"+offset);
        }
        boolean iceUltimate=school==MagicSchool.ICE&&slot==3;
        if(age==12){
            if(iceUltimate){
                waitingForIceShatter=true;iceShatterSeen=false;iceShatterCaptured=false;iceFrames=0;
                iceOwner=client.player.getUuid();
            }
            castRequestFeedback=ArcanaPresentation.stateSnapshot().getLong("cast_feedback_seq");
            client.setScreen(null);ClientPlayNetworking.send(new CastIntentPayload(slot,client.player.getRotationVec(1),Optional.empty()));
        }
        if(age==12+spec.castTicks()+6)capture(client,school.name().toLowerCase(Locale.ROOT)+"-"+(slot+1)+"-release");
        if(slot==3&&age==12+spec.castTicks()+30)capture(client,school.name().toLowerCase(Locale.ROOT)+"-4-followthrough");
        // The child RELEASE happens after the ordinary Motion scene boundary. Keep only this
        // scene open longer and sample the real packet, not an estimate of server tick ordering.
        if(waitingForIceShatter&&iceFrames>=2){
            capture(client,"ice-4-shatter");
            waitingForIceShatter=false;iceShatterCaptured=true;
        }
        if(age>=(MOTION?(iceUltimate?78:50):90)+spec.castTicks()){
            if(iceUltimate&&!iceShatterCaptured)
                ArcanaWorld.LOGGER.warn("Presentation capture: no rendered Ice shatter sample within the scene window");
            waitingForIceShatter=false;iceOwner=null;
            age=0;scene++;
        }
    }
    private static void resetTargets(net.minecraft.server.world.ServerWorld world){
        for(var id:SCENE_TARGETS){
            var target=world.getEntity(id);
            if(target!=null)target.discard();
        }
        SCENE_TARGETS.clear();
        for(int i=0;i<3;i++){
            var mob=EntityType.ZOMBIE.create(world);if(mob==null)continue;
            mob.refreshPositionAndAngles(.5+(i%2)*1.1,-60,3.5+i*5,180,0);
            mob.setAiDisabled(true);mob.setPersistent();
            mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(2048);mob.setHealth(2048);
            if(world.spawnEntity(mob))SCENE_TARGETS.add(mob.getUuid());
        }
    }
    private static void capture(MinecraftClient client,String name){
        if(scene>=6&&age>=12){
            var state=ArcanaPresentation.stateSnapshot();
            String feedback=state.getLong("cast_feedback_seq")>castRequestFeedback
                ?state.getString("cast_feedback"):"NO_NEW_FEEDBACK";
            ArcanaWorld.LOGGER.info("Presentation frame {}: observed cast feedback [{}]; not a hit result",name,feedback);
        }
        ScreenshotRecorder.saveScreenshot(client.runDirectory,(UI_ONLY?"interface-":MOTION?"magitech-":"presentation-")+name+".png",client.getFramebuffer(),
            text->ArcanaWorld.LOGGER.info("Presentation framebuffer {}: {}",name,text.getString()));
    }
    private static void finish(MinecraftClient client){
        finished=true;exitAt=elapsed+40;ArcanaWorld.LOGGER.info("Presentation capture finished at scene {}; image review is separate from gameplay/art acceptance",scene);
        if(client.world!=null)client.world.disconnect();client.disconnect(new TitleScreen());
    }
}
