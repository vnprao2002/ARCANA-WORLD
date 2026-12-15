package com.arcanaworld.client.qa;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.client.gui.ArcanaIdCardScreen;
import com.arcanaworld.client.gui.ArcanaProgressionScreen;
import com.arcanaworld.client.gui.ArcanaSkillLoadoutScreen;
import com.arcanaworld.client.hud.RadialSchoolWheelScreen;
import com.arcanaworld.client.vfx.BossTelegraphRenderer;
import com.arcanaworld.client.vfx.core.VfxLifecycleManager;
import com.arcanaworld.client.vfx.core.VfxPerformanceConfig;
import com.arcanaworld.network.BossTelegraphS2CPayload;
import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.network.SyncProgressionS2CPayload;
import com.arcanaworld.skill.SkillRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Automated Visual QA Harness (activated ONLY via -Darcanaworld.visualqa=true).
 * Loads "New World", captures GUIs, HUD/CastBar, Boss/Telegraph, and dynamic 3D Skill VFX,
 * writes PNGs directly to the output directory, and exits cleanly.
 */
public final class VisualQaRunner {

    private static final boolean ENABLED = Boolean.getBoolean("arcanaworld.visualqa");
    private static final boolean VERTICAL_SLICE = Boolean.getBoolean("arcanaworld.visualqa.verticalslice");
    private static final Path OUT_DIR = Paths.get(
            System.getProperty("arcanaworld.visualqa.out", "screenshots_visual_qa"));

    private static int step = 0;
    private static int waitTicks = 0;
    private static boolean worldJoinTriggered = false;
    private static boolean finished = false;

    private VisualQaRunner() {}

    public static boolean isEnabled() {
        return ENABLED;
    }

    public static void tick(MinecraftClient client) {
        if (!ENABLED || finished || client == null) {
            return;
        }
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        // Step 0: Auto-join "New World" from TitleScreen
        if (client.player == null || client.world == null) {
            if (!worldJoinTriggered && client.currentScreen instanceof TitleScreen) {
                worldJoinTriggered = true;
                ArcanaWorld.LOGGER.info("[VisualQA] Auto-launching world 'New World'...");
                client.createIntegratedServerLoader().start("New World", () -> client.setScreen(new TitleScreen()));
                waitTicks = 40;
            }
            return;
        }

        try {
            if (VERTICAL_SLICE) {
                runVerticalSliceStep(client);
            } else {
                runStep(client);
            }
        } catch (Exception e) {
            ArcanaWorld.LOGGER.error("[VisualQA] Error at step {}: {}", step, e.getMessage(), e);
            finished = true;
            client.scheduleStop();
        }
    }

    private static void runStep(MinecraftClient client) throws Exception {
        switch (step) {
            case 0 -> {
                Files.createDirectories(OUT_DIR);
                sendCmd(client, "gamemode creative");
                sendCmd(client, "time set midnight");
                sendCmd(client, "weather clear");
                sendCmd(client, "tp @s 0 -59 0 0 -5");
                sendCmd(client, "arcanadebug setrealm 6");
                sendCmd(client, "arcanadebug awaken fire");
                sendCmd(client, "arcanadebug awaken water");
                sendCmd(client, "arcanadebug awaken lightning");
                sendCmd(client, "arcanadebug awaken gravity");
                step++;
                waitTicks = 35;
            }
            case 1 -> {
                client.inGameHud.getChatHud().clear(false);
                seedClientState();
                ItemStack idCard = new ItemStack(Registries.ITEM.get(Identifier.of(ArcanaWorld.MOD_ID, "arcana_id_card")));
                client.setScreen(new ArcanaIdCardScreen(idCard));
                step++;
                waitTicks = 6;
            }
            case 2 -> {
                capture(client, "01_id_card_screen.png");
                seedClientState();
                client.setScreen(new ArcanaProgressionScreen());
                step++;
                waitTicks = 6;
            }
            case 3 -> {
                capture(client, "02_progression_screen.png");
                seedClientState();
                client.setScreen(new ArcanaSkillLoadoutScreen());
                step++;
                waitTicks = 6;
            }
            case 4 -> {
                capture(client, "03_skill_loadout_screen.png");
                seedClientState();
                client.setScreen(new RadialSchoolWheelScreen());
                step++;
                waitTicks = 6;
            }
            case 5 -> {
                capture(client, "04_radial_school_wheel.png");
                client.setScreen(null);
                client.inGameHud.getChatHud().clear(false);
                seedClientState();
                var ult = SkillRegistry.canonicalSkill("fire", 4);
                if (ult != null) {
                    ArcanaClientState.get().startCastBar(ult);
                }
                step++;
                waitTicks = 12;
            }
            case 6 -> {
                capture(client, "05_combat_hud_and_cast_bar.png");
                ArcanaClientState.get().cancelCastBar();
                spawnVfx(client, "fire_meteor_cataclysm", "ultimate", 10.0, 9.0f, 70);
                step++;
                waitTicks = 28;
            }
            case 7 -> {
                capture(client, "06_vfx_fire_meteor_cataclysm.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "water_leviathan_maelstrom", "ultimate", 8.0, 10.0f, 70);
                step++;
                waitTicks = 16;
            }
            case 8 -> {
                capture(client, "07_vfx_water_leviathan_maelstrom.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "lightning_thunder_lance", "ultimate", 8.0, 9.0f, 70);
                step++;
                waitTicks = 12;
            }
            case 9 -> {
                capture(client, "08_vfx_lightning_thunder_lance.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "gravity_event_horizon", "ultimate", 9.0, 10.0f, 70);
                step++;
                waitTicks = 18;
            }
            case 10 -> {
                capture(client, "09_vfx_gravity_event_horizon.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "spatial_reality_severance", "ultimate", 8.0, 8.0f, 70);
                step++;
                waitTicks = 14;
            }
            case 11 -> {
                capture(client, "10_vfx_spatial_reality_severance.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "chrono_absolute_stasis", "ultimate", 8.0, 10.0f, 70);
                step++;
                waitTicks = 16;
            }
            case 12 -> {
                capture(client, "11_vfx_chrono_absolute_stasis.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "chaos_genesis_collapse", "ultimate", 9.0, 10.0f, 70);
                step++;
                waitTicks = 18;
            }
            case 13 -> {
                capture(client, "12_vfx_chaos_genesis_collapse.png");
                VfxLifecycleManager.clearAll();
                sendCmd(client, "summon arcanaworld:flame_serpent_sovereign ~ ~ ~8");
                Vec3d center = client.player.getPos().add(client.player.getRotationVec(1.0f).normalize().multiply(8.0));
                BossTelegraphRenderer.accept(
                        new BossTelegraphS2CPayload(-1, BossTelegraphS2CPayload.SHAPE_CIRCLE, center, 0.0f, 6.0f, 6.0f, 60),
                        client.world.getTime()
                );
                step++;
                waitTicks = 15;
            }
            case 14 -> {
                capture(client, "13_boss_and_telegraph.png");
                BossTelegraphRenderer.clear();
                sendCmd(client, "kill @e[type=arcanaworld:flame_serpent_sovereign]");
                sendCmd(client, "give @s arcanaworld:arcana_id_card");
                sendCmd(client, "give @s arcanaworld:sound_resonance_tuning_blade");
                step++;
                waitTicks = 10;
            }
            case 15 -> {
                capture(client, "14_items_and_hud.png");
                ArcanaWorld.LOGGER.info("[VisualQA] Completed all 14 visual captures in {}", OUT_DIR.toAbsolutePath());
                finished = true;
                client.scheduleStop();
            }
        }
    }

    /**
     * Cosmetic-only five-skill preview mode. It injects local payloads deliberately and
     * never claims server authority, hitbox alignment, or multiplayer synchronization.
     */
    private static void runVerticalSliceStep(MinecraftClient client) throws Exception {
        switch (step) {
            case 0 -> {
                Files.createDirectories(OUT_DIR);
                sendCmd(client, "gamemode creative");
                sendCmd(client, "time set noon");
                sendCmd(client, "weather clear");
                sendCmd(client, "tp @s 0 80 0 0 0");
                step++;
                waitTicks = 30;
            }
            case 1 -> {
                client.setScreen(null);
                spawnVfx(client, "fire_spark_slash", "impact", 3.5, 4.0f, 12);
                step++;
                waitTicks = 6;
            }
            case 2 -> {
                capture(client, "vertical_01_fire_spark_slash.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "water_jet_needle", "projectile_spawn", 3.5, 4.0f, 12);
                step++;
                waitTicks = 6;
            }
            case 3 -> {
                capture(client, "vertical_02_water_jet_needle.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "earth_bulwark_wall", "area_start", 3.5, 4.0f, 24);
                step++;
                waitTicks = 8;
            }
            case 4 -> {
                capture(client, "vertical_03_earth_bulwark_wall.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "wind_slipstream_dash", "dash", 2.0, 10.0f, 10);
                step++;
                waitTicks = 4;
            }
            case 5 -> {
                capture(client, "vertical_04_wind_slipstream_dash.png");
                VfxLifecycleManager.clearAll();
                spawnVfx(client, "fire_meteor_cataclysm", "ultimate", 4.0, 30.0f, 70);
                step++;
                waitTicks = 24;
            }
            case 6 -> {
                capture(client, "vertical_05_fire_meteor_cataclysm.png");
                VfxLifecycleManager.clearAll();
                ArcanaWorld.LOGGER.info("[VisualQA] Completed five-skill cosmetic vertical-slice preview in {}", OUT_DIR.toAbsolutePath());
                finished = true;
                client.scheduleStop();
            }
        }
    }

    private static void seedClientState() {
        ArcanaClientState state = ArcanaClientState.get();
        state.applyProgressionSync(new SyncProgressionS2CPayload(
                6, 0.5, "fire",
                List.of("fire", "water", "lightning", "gravity", "chrono"),
                Map.of("fire", 5, "water", 4, "lightning", 4, "gravity", 3, "chrono", 3),
                Map.of("fire", 4, "water", 3, "lightning", 3, "gravity", 2, "chrono", 2),
                0, true, "Visual QA Mode", true, true, "Hunter Association"
        ));
        state.loadout().loadFromIdList(List.of(
                "arcanaworld:fire_spark_slash",
                "arcanaworld:fire_thermal_vortex",
                "arcanaworld:fire_serpent_surge",
                "arcanaworld:fire_meteor_cataclysm"
        ));
        state.setMana(165, 220);
    }

    private static void spawnVfx(MinecraftClient client, String skillPath, String stage,
                                 double dist, float radius, int durationTicks) {
        Vec3d look = client.player.getRotationVec(1.0f).normalize();
        Vec3d pos = client.player.getPos().add(look.multiply(dist));
        FireVfxPayload payload = new FireVfxPayload(
                Identifier.of(ArcanaWorld.MOD_ID, skillPath),
                stage, pos, look, radius, durationTicks, client.player.getId(),
                (((long) client.player.getId()) << 32) ^ (client.world.getTime() + step + 1)
        );
        VfxLifecycleManager.accept(payload, client.world.getTime());
    }

    private static void sendCmd(MinecraftClient client, String cmd) {
        if (client.player != null && client.player.networkHandler != null) {
            client.player.networkHandler.sendChatCommand(cmd);
        }
    }

    private static void capture(MinecraftClient client, String filename) throws Exception {
        logVfxDiagnostics(filename);
        try (NativeImage img = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
            Path target = OUT_DIR.resolve(filename);
            img.writeTo(target);
            ArcanaWorld.LOGGER.info("[VisualQA] Saved {}", target.toAbsolutePath());
        }
    }

    private static void logVfxDiagnostics(String captureName) {
        var instances = VfxLifecycleManager.activeDiagnostics();
        var diagnostics = instances.stream().map(VfxLifecycleManager.ActiveVfxDiagnostics::budget).toList();
        int requested = diagnostics.stream().mapToInt(d -> d.requestedParticles()).sum();
        int granted = diagnostics.stream().mapToInt(d -> d.grantedParticles()).sum();
        int emitted = diagnostics.stream().mapToInt(d -> d.emittedParticles()).sum();
        int rejected = diagnostics.stream().mapToInt(d -> d.rejectedParticles()).sum();
        int outstanding = diagnostics.stream().mapToInt(d -> d.outstandingReservations()).sum();
        int released = diagnostics.stream().mapToInt(d -> d.releasedParticles()).sum();
        ArcanaWorld.LOGGER.info(
                "[VisualQA] {} mode=cosmetic_preview quality={} fps={} active={} explodingUltimates={} "
                        + "particleBudget(requested={}, granted={}, emitted={}, rejected={}, outstanding={}, released={})",
                captureName, VfxPerformanceConfig.qualityPreset(), MinecraftClient.getInstance().getCurrentFps(),
                VfxLifecycleManager.activeCount(),
                VfxLifecycleManager.activeExplodingUltimateCount(), requested, granted, emitted, rejected,
                outstanding, released);
        for (var instance : instances) {
            var budget = instance.budget();
            ArcanaWorld.LOGGER.info(
                    "[VisualQA] instance skill={} phase={} instanceId={} entityId={} duration={} "
                            + "hardCap={} effective={} scale={} requested={} granted={} emitted={} rejected={} outstanding={} released={} throttled={}",
                    instance.skillId(), instance.phase(), instance.instanceId(), instance.entityId(), instance.durationTicks(),
                    budget.hardCap(), budget.effectiveBudget(), budget.cosmeticScale(), budget.requestedParticles(),
                    budget.grantedParticles(), budget.emittedParticles(), budget.rejectedParticles(),
                    budget.outstandingReservations(), budget.releasedParticles(), budget.throttled());
        }
    }
}
