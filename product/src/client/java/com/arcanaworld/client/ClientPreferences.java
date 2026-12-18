package com.arcanaworld.client;

import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Persisted cosmetic & UX preferences (VFX quality, camera shake, reduced flash). */
public final class ClientPreferences {
    public enum VfxQuality {
        LOW(45, 120, 0.55f),
        MEDIUM(90, 240, 0.75f),
        HIGH(150, 400, 1.0f),
        ULTRA(150, 400, 1.25f);
        public final int normalCap, ultimateCap;
        public final float detailScale;
        VfxQuality(int normalCap, int ultimateCap, float detailScale) {
            this.normalCap = normalCap; this.ultimateCap = ultimateCap; this.detailScale = detailScale;
        }
    }

    private static VfxQuality vfxQuality = VfxQuality.HIGH;
    private static boolean cameraShake = true;
    private static boolean reducedFlash = false;
    private static boolean loaded = false;

    private ClientPreferences() {}

    public static void load() {
        if (loaded) return;
        loaded = true;
        Path path = FabricLoader.getInstance().getConfigDir().resolve("arcanaworld-vfx.properties");
        if (!Files.exists(path)) return;
        Properties props = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            props.load(reader);
            vfxQuality = parseEnum(props.getProperty("vfx_quality"), VfxQuality.class, VfxQuality.HIGH);
            cameraShake = Boolean.parseBoolean(props.getProperty("camera_shake", "true"));
            reducedFlash = Boolean.parseBoolean(props.getProperty("reduced_flash", "false"));
        } catch (IOException ignored) {}
    }

    public static void save() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("arcanaworld-vfx.properties");
        Properties props = new Properties();
        props.setProperty("vfx_quality", vfxQuality.name());
        props.setProperty("camera_shake", Boolean.toString(cameraShake));
        props.setProperty("reduced_flash", Boolean.toString(reducedFlash));
        try {
            Files.createDirectories(path.getParent());
            try (var writer = Files.newBufferedWriter(path)) {
                props.store(writer, "ARCANA WORLD client presentation preferences");
            }
        } catch (IOException ignored) {}
    }

    private static <E extends Enum<E>> E parseEnum(String value, Class<E> type, E fallback) {
        if (value == null || value.isBlank()) return fallback;
        try { return Enum.valueOf(type, value.trim().toUpperCase(java.util.Locale.ROOT)); }
        catch (IllegalArgumentException ignored) { return fallback; }
    }

    public static VfxQuality vfxQuality() { load(); return vfxQuality; }
    public static void cycleVfxQuality() { load(); vfxQuality = VfxQuality.values()[(vfxQuality.ordinal() + 1) % VfxQuality.values().length]; save(); }
    public static boolean cameraShake() { load(); return cameraShake; }
    public static void toggleCameraShake() { load(); cameraShake = !cameraShake; save(); }
    public static boolean reducedFlash() { load(); return reducedFlash; }
    public static void toggleReducedFlash() { load(); reducedFlash = !reducedFlash; save(); }
}
