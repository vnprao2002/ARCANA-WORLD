package com.arcanaworld.verification;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.player.ArcanaServer;
import com.arcanaworld.network.CastIntentPayload;
import com.arcanaworld.combat.ControlEffects;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.gen.*;
import net.minecraft.world.level.LevelInfo;

/** Opt-in development-only driver for a fresh normal singleplayer world. Never sets/bypasses EULA. */
public final class ClientIntegrationProbe {
    private static final String WORLD="Arcana-Integration-"+System.currentTimeMillis();
    private static final AtomicInteger SEND=new AtomicInteger();
    private static final Map<String,Object> RESULTS=new LinkedHashMap<>();
    private static final List<ZombieEntity> TARGETS=new ArrayList<>();
    private static volatile int stage;
    private static volatile String capture;
    private static volatile boolean done;
    private static long start,mark;
    private static volatile int sends;
    private static volatile int burst=1;
    private static int captureAfter;
    private static int clientTicks,reconnectAt;
    private static boolean respawnSent;
    private static boolean started;
    private static volatile boolean readyForScene;
    private static final long LAUNCHED=System.nanoTime();
    private static double initialMana;
    private static long savedCooldown;
    public static void register() {
        try {Path report=reportPath();Files.createDirectories(report.getParent());Files.writeString(report,"{\"pass\":false,\"reason\":\"RUNNING\",\"world\":\""+WORLD+"\"}");}
        catch(Exception error){throw new IllegalStateException(error);}
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            clientTicks++;
            if(done)return;
            client.options.getSoundVolumeOption(net.minecraft.sound.SoundCategory.MASTER).setValue(0.0);
            client.options.pauseOnLostFocus=false;
            if(client.currentScreen instanceof net.minecraft.client.gui.screen.GameMenuScreen)client.setScreen(null);
            readyForScene=client.player!=null && client.world!=null && client.currentScreen==null && client.getOverlay()==null;
            if(clientTicks%100==0)ArcanaWorld.LOGGER.info("Probe stage={} screen={} ready={} sends={}",stage,client.currentScreen==null?"none":client.currentScreen.getClass().getSimpleName(),readyForScene,sends);
            if(System.nanoTime()-LAUNCHED>180_000_000_000L){finish(client,false,"Wall-clock timeout stage="+stage);return;}
            if(clientTicks>10000){finish(client,false,"Client timeout");return;}
            if(!started && client.getOverlay()==null && (client.currentScreen instanceof TitleScreen
                    || (client.currentScreen!=null && client.currentScreen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")))) {
                started=true;client.options.pauseOnLostFocus=false;
                client.options.getViewDistance().setValue(2);client.options.getSimulationDistance().setValue(5);
                client.options.getMaxFps().setValue(60);
                var rules=new GameRules();rules.get(GameRules.DO_MOB_SPAWNING).set(false,null);rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false,null);
                var info=new LevelInfo(WORLD,GameMode.SURVIVAL,false,Difficulty.NORMAL,true,rules,DataConfiguration.SAFE_MODE);
                client.createIntegratedServerLoader().createAndStart(WORLD,info,new GeneratorOptions(190195L,false,false),
                    registries->registries.get(RegistryKeys.WORLD_PRESET).get(WorldPresets.FLAT).createDimensionsRegistryHolder(),client.currentScreen);
            }
            if(client.player!=null && client.world!=null && client.currentScreen==null && SEND.get()>sends) {
                sends=SEND.get();int count=burst;burst=1;
                for(int i=0;i<count;i++)ClientPlayNetworking.send(new CastIntentPayload(0,client.player.getRotationVec(1),Optional.empty()));
            }
            if(stage==7 && !respawnSent && client.player!=null && client.player.isDead()) {
                respawnSent=true;client.player.requestRespawn();client.setScreen(null);
            }
            if(stage==11) {
                stage=12;if(client.world!=null)client.world.disconnect();client.disconnect(new TitleScreen());reconnectAt=clientTicks+20;
            } else if(stage==12 && clientTicks>=reconnectAt) {
                stage=13;client.createIntegratedServerLoader().start(WORLD,()->finish(client,false,"Reopen failed"));
            }
        });
        HudRenderCallback.EVENT.register((draw,counter)->{
            if(capture!=null && clientTicks>=captureAfter && readyForScene && MinecraftClient.getInstance().world!=null) {
                String name=capture;capture=null;var client=MinecraftClient.getInstance();
                ScreenshotRecorder.saveScreenshot(client.runDirectory,name+".png",client.getFramebuffer(),text->ArcanaWorld.LOGGER.info("Probe screenshot {}: {}",name,text.getString()));
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(done || server.getPlayerManager().getPlayerList().isEmpty())return;
            var player=server.getPlayerManager().getPlayerList().getFirst();long now=server.getOverworld().getTime();
            try {
                if(stage==0 && readyForScene) {
                    start=now;var world=player.getServerWorld();world.setTimeOfDay(18000);
                    for(int x=-5;x<=5;x++)for(int z=-5;z<=8;z++)world.setBlockState(new BlockPos(x,80,z),net.minecraft.block.Blocks.STONE.getDefaultState());
                    player.teleport(world,.5,81,.5,0,0);
                    player.getInventory().setStack(0,new net.minecraft.item.ItemStack(com.arcanaworld.equipment.ProductItems.SPEAR));
                    MinecraftClient.getInstance().execute(()->{if(MinecraftClient.getInstance().player!=null){MinecraftClient.getInstance().player.setYaw(0);MinecraftClient.getInstance().player.setPitch(20);}});
                    for(double z:new double[]{1.8,2.5,3.2,3.9}) {
                        var zombie=new ZombieEntity(EntityType.ZOMBIE,world);zombie.refreshPositionAndAngles(.5,81,z,180,0);
                        zombie.setAiDisabled(true);zombie.setNoGravity(true);zombie.setPersistent();
                        zombie.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0);
                        world.spawnEntity(zombie);TARGETS.add(zombie);
                    }
                    command(player,"arcana_fixture fire 1 1 10");initialMana=ArcanaServer.stateOf(player).mana();
                    stage=1;mark=now;SEND.incrementAndGet();
                } else if(stage==1 && ArcanaServer.lastResultOf(player).equals("CAST_FAILED_INSUFFICIENT_MANA")) {
                    var state=ArcanaServer.stateOf(player);
                    check(state.cooldowns().isEmpty() && state.mana()>=initialMana && TARGETS.stream().allMatch(t->t.getHealth()==20),"insufficient_mana_atomic_rejection");
                    command(player,"arcana_fixture fire 1 750 100");stage=2;mark=now;burst=20;SEND.incrementAndGet();
                } else if(stage==2 && ArcanaServer.isCasting(player)) {stage=3;mark=now;}
                else if(stage==3 && !ArcanaServer.isCasting(player) && now-mark>=3) {
                    var state=ArcanaServer.stateOf(player);long hits=TARGETS.stream().filter(t->t.getHealth()<20).count();
                    long accepted=state.cooldowns().get("arcanaworld:fire_spark_slash")-24;
                    check(now-accepted==4,"four_tick_startup");
                    check(hits==3,"oriented_scan_three_target_cap");
                    check(TARGETS.stream().filter(t->t.getHealth()<20).allMatch(t->Math.abs(t.getHealth()-10.8)<.01),"mastery_scaled_damage_in_minecraft");
                    check(state.schools().get("arcanaworld:fire").mastery().mastery().experienceMilli()==5000,"confirmed_hit_mastery_once_per_cast");
                    check(state.mana()>=87 && state.mana()<90 && state.cooldowns().get("arcanaworld:fire_spark_slash")>now,"burst_intents_do_not_repeat_mana_debit");
                    capture="integration-cast-hud";stage=4;mark=now;
                } else if(stage==4 && now>=ArcanaServer.stateOf(player).cooldowns().get("arcanaworld:fire_spark_slash")) {
                    player.setYaw(180);MinecraftClient.getInstance().execute(()->{if(MinecraftClient.getInstance().player!=null)MinecraftClient.getInstance().player.setYaw(180);});stage=40;mark=now;
                } else if(stage==40 && now-mark>2) {stage=41;SEND.incrementAndGet();}
                else if(stage==41 && ArcanaServer.isCasting(player)){stage=42;mark=now;}
                else if(stage==42 && !ArcanaServer.isCasting(player) && now-mark>=3) {
                    check(ArcanaServer.stateOf(player).schools().get("arcanaworld:fire").mastery().mastery().experienceMilli()==5000,"missed_cast_no_mastery");
                    stage=43;
                } else if(stage==43 && now>=ArcanaServer.stateOf(player).cooldowns().get("arcanaworld:fire_spark_slash")) {
                    player.setYaw(0);MinecraftClient.getInstance().execute(()->{if(MinecraftClient.getInstance().player!=null)MinecraftClient.getInstance().player.setYaw(0);});
                    stage=5;mark=now;SEND.incrementAndGet();
                }
                else if(stage==5 && ArcanaServer.isCasting(player)) {
                    player.addStatusEffect(new StatusEffectInstance(ControlEffects.FREEZE,10));stage=6;mark=now;
                } else if(stage==6 && now-mark>=12) {
                    var state=ArcanaServer.stateOf(player);
                    check(!ArcanaServer.isCasting(player) && state.cooldowns().get("arcanaworld:fire_spark_slash")>now,"freeze_interrupt_short_cooldown");
                    check(state.schools().get("arcanaworld:fire").mastery().mastery().experienceMilli()==5000,"interrupted_cast_no_mastery");
                    stage=60;mark=now;
                } else if(stage==60 && now>=ArcanaServer.stateOf(player).cooldowns().get("arcanaworld:fire_spark_slash")) {stage=61;SEND.incrementAndGet();mark=now;}
                else if(stage==61 && ArcanaServer.isCasting(player)) {player.kill();stage=7;mark=now;}
                else if(stage==7 && player.isAlive() && now-mark>2) {
                    var state=ArcanaServer.stateOf(player);
                    check(!ArcanaServer.isCasting(player) && !state.cooldowns().containsKey("arcanaworld:fire_spark_slash"),"death_cancel_and_normal_cooldown_reset");
                    check(state.mana()>=50 && state.mana()<55,"respawn_half_max_mana");
                    check(state.schools().get("arcanaworld:fire").mastery().mastery().experienceMilli()==5000,"death_preserves_mastery");
                    player.teleport(server.getOverworld(),.5,81,.5,0,0);stage=8;mark=now;SEND.incrementAndGet();
                } else if(stage==8 && ArcanaServer.isCasting(player)) {
                    savedCooldown=ArcanaServer.stateOf(player).cooldowns().get("arcanaworld:fire_spark_slash");
                    var nether=server.getWorld(World.NETHER);
                    for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++) {
                        nether.setBlockState(new BlockPos(x,89,z),net.minecraft.block.Blocks.STONE.getDefaultState());
                        for(int y=90;y<95;y++)nether.setBlockState(new BlockPos(x,y,z),net.minecraft.block.Blocks.AIR.getDefaultState());
                    }
                    player.teleport(nether,.5,90,.5,0,0);stage=9;mark=now;
                } else if(stage==9 && now-mark>8) {
                    var state=ArcanaServer.stateOf(player);
                    check(!ArcanaServer.isCasting(player) && state.cooldowns().get("arcanaworld:fire_spark_slash")==savedCooldown,"dimension_cancels_keeps_cooldown_deadline");
                    check(state.schools().get("arcanaworld:fire").mastery().mastery().experienceMilli()==5000,"dimension_preserves_mastery");
                    capture="integration-lifecycle-hud";stage=10;mark=now;
                } else if(stage==10 && now-mark>20) stage=11;
                else if(stage==13) {
                    var state=ArcanaServer.stateOf(player);
                    check(state.schools().get("arcanaworld:fire").mastery().mastery().experienceMilli()==5000,"reopen_preserves_mastery_receipts");
                    check(state.cooldowns().get("arcanaworld:fire_spark_slash")==savedCooldown,"reopen_preserves_absolute_cooldown");
                    check(state.schools().get("arcanaworld:fire").elementalExperienceMilli()==0,"mastery_never_credits_elemental_exp");
                    stage=14;mark=now;capture="integration-reopen-hud";
                } else if(stage==14 && now-mark>10 && readyForScene && capture==null) finish(MinecraftClient.getInstance(),true,"singleplayer_packet_combat_lifecycle_reopen");
                if(stage!=0 && now-start>1200)throw new AssertionError("Server scenario timeout stage="+stage+" sends="+sends);
            } catch(Throwable error) {ArcanaWorld.LOGGER.error("Minecraft integration probe failed",error);finish(MinecraftClient.getInstance(),false,error.toString());}
        });
    }
    private static void command(ServerPlayerEntity player,String command) {player.getServer().getCommandManager().executeWithPrefix(player.getCommandSource().withLevel(4),command);}
    public static void released(){
        var client=MinecraftClient.getInstance();if(client.player!=null)client.player.setPitch(25);
        captureAfter=clientTicks+2;capture="integration-confirmed-release";
    }
    private static void check(boolean condition,String name) {RESULTS.put(name,condition);if(!condition)throw new AssertionError(name);ArcanaWorld.LOGGER.info("RUNTIME_CHECK {} PASS",name);}
    private static void finish(MinecraftClient client,boolean pass,String reason) {
        if(done)return;done=true;RESULTS.put("pass",pass);RESULTS.put("reason",reason);RESULTS.put("world",WORLD);RESULTS.put("environment","real singleplayer integrated server, one client; not multiplayer");
        try {Path report=reportPath();Files.createDirectories(report.getParent());Files.writeString(report,new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(RESULTS));}
        catch(Exception error){ArcanaWorld.LOGGER.error("Runtime report write failed",error);}
        client.execute(client::scheduleStop);
    }
    private static Path reportPath(){return MinecraftClient.getInstance().runDirectory.toPath().toAbsolutePath().normalize().getParent().resolve("build/runtime/client-integration.json");}
}
