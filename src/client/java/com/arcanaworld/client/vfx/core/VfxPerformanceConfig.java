package com.arcanaworld.client.vfx.core;

import com.arcanaworld.vfx.VfxBudgetPolicy;
import com.arcanaworld.vfx.VfxQualityPreset;
import com.arcanaworld.vfx.VfxSkillClass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/**
 * Client-side VFX Performance & LOD Policy (Phase 1 — Visual Design System).
 *
 * - Preserves documented behavior: reduces particle/segment density by 50% when FPS < 45.
 * - Provides distance-based Level of Detail (LOD) and hard culling beyond 96 blocks.
 * - Adds a dependency-free persisted cosmetic quality preset.
 */
public final class VfxPerformanceConfig {

    public static final double FULL_DETAIL_DIST_SQ = 32.0 * 32.0;
    public static final double MEDIUM_DETAIL_DIST_SQ = 64.0 * 64.0;
    public static final double CULL_DIST_SQ = 96.0 * 96.0;

    private static volatile VfxQualityPreset qualityPreset = VfxQualityPreset.HIGH;
    private static volatile boolean cameraShakeEnabled = true;
    private static volatile boolean reducedFlashEnabled;

    private VfxPerformanceConfig() {}

    /** Returns 0.5f when client FPS drops below 45, otherwise 1.0f. */
    public static float fpsDensityScale(MinecraftClient client) {
        if (client == null) return 1.0f;
        int fps = client.getCurrentFps();
        return (fps > 0 && fps < 45) ? 0.5f : 1.0f;
    }

    public static VfxQualityPreset qualityPreset() {
        return qualityPreset;
    }

    public static void setQualityPreset(MinecraftClient client, VfxQualityPreset preset) {
        qualityPreset = preset == null ? VfxQualityPreset.HIGH : preset;
        save(client);
    }

    public static boolean isCameraShakeEnabled() {
        return cameraShakeEnabled;
    }

    public static void setCameraShakeEnabled(MinecraftClient client, boolean enabled) {
        cameraShakeEnabled = enabled;
        save(client);
    }

    public static boolean isReducedFlashEnabled() {
        return reducedFlashEnabled;
    }

    public static void setReducedFlashEnabled(MinecraftClient client, boolean enabled) {
        reducedFlashEnabled = enabled;
        save(client);
    }

    /** Loads optional client settings; absent or malformed values use safe defaults. */
    public static void load(MinecraftClient client) {
        if (client == null) return;
        Path path = configPath(client);
        if (!Files.isRegularFile(path)) return;
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(path)) {
            properties.load(reader);
            qualityPreset = VfxQualityPreset.parse(properties.getProperty("quality"));
            cameraShakeEnabled = Boolean.parseBoolean(properties.getProperty("camera_shake", "true"));
            reducedFlashEnabled = Boolean.parseBoolean(properties.getProperty("reduced_flash", "false"));
        } catch (IOException ignored) {
            // Cosmetic configuration must never prevent the client from starting.
            qualityPreset = VfxQualityPreset.HIGH;
            cameraShakeEnabled = true;
            reducedFlashEnabled = false;
        }
    }

    public static void reload(MinecraftClient client) {
        load(client);
    }

    private static void save(MinecraftClient client) {
        if (client == null) return;
        Path path = configPath(client);
        Properties properties = new Properties();
        properties.setProperty("quality", qualityPreset.name().toLowerCase(Locale.ROOT));
        properties.setProperty("camera_shake", Boolean.toString(cameraShakeEnabled));
        properties.setProperty("reduced_flash", Boolean.toString(reducedFlashEnabled));
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                properties.store(writer, "Arcana World VFX cosmetic settings");
            }
        } catch (IOException ignored) {
            // A read-only run directory is allowed; keep the in-memory setting.
        }
    }

    private static Path configPath(MinecraftClient client) {
        return client.runDirectory.toPath().resolve("config").resolve("arcanaworld-vfx.properties");
    }

    /** Calculates the one combined particle allowance for a new visual instance. */
    public static int particleBudget(VfxSkillClass skillClass, MinecraftClient client,
                                     int simultaneousExplodingUltimates) {
        int fps = client == null ? 0 : client.getCurrentFps();
        return VfxBudgetPolicy.effectiveBudget(skillClass, qualityPreset, fps,
                simultaneousExplodingUltimates);
    }

    public static float geometryQualityScale() {
        return qualityPreset.geometryScale();
    }

    public static float trailQualityScale() {
        return qualityPreset.trailScale();
    }

    public static float decorativeDistanceScale() {
        return qualityPreset.decorativeDistanceScale();
    }

    public static float ambientIntensity() {
        return qualityPreset.ambientIntensity();
    }

    /** Returns 1.0f (close), 0.6f (mid), 0.35f (far), or 0.0f (culled > 96m). */
    public static float distanceLodScale(Vec3d origin, Vec3d cameraPos) {
        if (origin == null || cameraPos == null) return 1.0f;
        double distSq = origin.squaredDistanceTo(cameraPos);
        if (distSq > CULL_DIST_SQ) return 0.0f;
        if (distSq > MEDIUM_DETAIL_DIST_SQ) return 0.35f;
        if (distSq > FULL_DETAIL_DIST_SQ) return 0.65f;
        return 1.0f;
    }

    /** Scales geometry segment counts cleanly with a minimum floor of 6 segments. */
    public static int scaledSegments(int baseSegments, float combinedScale) {
        return Math.max(6, Math.round(baseSegments * Math.max(0.25f, Math.min(1.25f, combinedScale))));
    }
}
