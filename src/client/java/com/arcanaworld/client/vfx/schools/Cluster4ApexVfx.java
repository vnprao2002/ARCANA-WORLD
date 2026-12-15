package com.arcanaworld.client.vfx.schools;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.client.vfx.core.VfxLifecycleManager;
import com.arcanaworld.client.vfx.core.VfxPerformanceConfig;
import com.arcanaworld.client.vfx.core.VfxRenderUtils;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Per-Skill 3D VFX Renderers for Cluster 4: Apex Schools (12 Canonical Skills).
 * Schools: Spatial (4), Chrono (4), Chaos (4).
 */
public final class Cluster4ApexVfx {

    private static final Vec3d UP = new Vec3d(0, 1, 0);

    private Cluster4ApexVfx() {}

    public static void register() {
        // --- 15. SPATIAL ---
        reg("spatial_rift_blade", Cluster4ApexVfx::renderSpatialRiftBlade);
        reg("spatial_swap_matrix", Cluster4ApexVfx::renderSpatialSwapMatrix);
        reg("spatial_gate_barrage", Cluster4ApexVfx::renderSpatialGateBarrage);
        reg("spatial_reality_severance", Cluster4ApexVfx::renderSpatialRealitySeverance);

        // --- 16. CHRONO ---
        reg("chrono_velocity_arrow", Cluster4ApexVfx::renderChronoVelocityArrow);
        reg("chrono_deceleration_zone", Cluster4ApexVfx::renderChronoDecelerationZone);
        reg("chrono_paradox_reversal", Cluster4ApexVfx::renderChronoParadoxReversal);
        reg("chrono_absolute_stasis", Cluster4ApexVfx::renderChronoAbsoluteStasis);

        // --- 17. CHAOS ---
        reg("chaos_entropy_bolt", Cluster4ApexVfx::renderChaosEntropyBolt);
        reg("chaos_rift_trap", Cluster4ApexVfx::renderChaosRiftTrap);
        reg("chaos_entropy_nova", Cluster4ApexVfx::renderChaosEntropyNova);
        reg("chaos_genesis_collapse", Cluster4ApexVfx::renderChaosGenesisCollapse);
    }

    private static void reg(String path, VfxLifecycleManager.SkillEffectRenderer r) {
        VfxLifecycleManager.registerSkillRenderer(Identifier.of(ArcanaWorld.MOD_ID, path), r);
    }

    private static Vec3d sideOf(Vec3d dir) {
        Vec3d h = new Vec3d(dir.x, 0, dir.z);
        if (h.lengthSquared() < 1e-4) return new Vec3d(1, 0, 0);
        h = h.normalize();
        return new Vec3d(-h.z, 0, h.x);
    }

    // --- SPATIAL ---
    private static void renderSpatialRiftBlade(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        VfxRenderUtils.drawBeamRibbon(vc, mat, right.multiply(-1.8).add(0, 0.3, 0), right.multiply(1.8).add(0, 2.1, 0), fwd, 0.25f, 0.25f, 130, 195, 255, fade);
    }

    private static void renderSpatialSwapMatrix(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        float fade = 1.0f - p;
        float s = 1.2f * (1.0f - p * 0.5f);
        VfxRenderUtils.drawOrientedPrism(vc, mat, new Vec3d(0, 1.2, 0), UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), s, s, s, 115, 175, 255, fade);
    }

    private static void renderSpatialGateBarrage(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int gates = Math.max(4, (int)(8 * lod));
        float fade = 1.0f - p;
        for (int i = 0; i < gates; i++) {
            double ang = (Math.PI * 2.0 * i) / gates;
            Vec3d gPos = new Vec3d(Math.cos(ang) * fx.radius() * 0.7, 2.4, Math.sin(ang) * fx.radius() * 0.7);
            VfxRenderUtils.drawBeamRibbon(vc, mat, gPos, new Vec3d(0, 0.4, 0), UP, 0.18f, 0.05f, 185, 135, 255, fade);
        }
    }

    private static void renderSpatialRealitySeverance(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Colossal 22m-long dimensional katana-rift slicing cleanly across the battlefield
        float len = 11.0f * Math.min(1.0f, p * 2.2f);
        VfxRenderUtils.drawBeamRibbon(vc, mat, fwd.multiply(-len).add(0, 0.4, 0), fwd.multiply(len).add(0, 5.2, 0), right, 0.9f, 0.9f, 205, 125, 255, 0.9f * fade);
        VfxRenderUtils.drawBeamRibbon(vc, mat, fwd.multiply(-len).add(0, 0.4, 0), fwd.multiply(len).add(0, 5.2, 0), right, 0.35f, 0.35f, 255, 255, 255, 0.95f * fade);
    }

    // --- CHRONO ---
    private static void renderChronoVelocityArrow(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        VfxRenderUtils.drawOrientedPrism(vc, mat, fwd.multiply(p * 3.5).add(0, 0.9, 0), fwd, right, UP, 1.4f, 0.15f, 0.15f, 245, 210, 95, 1.0f - p);
    }

    private static void renderChronoDecelerationZone(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        float r = fx.radius();
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.18f, r - 0.35f, r, segs, 245, 200, 85, 0.8f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.25f, r * 0.45f, r * 0.55f, 12, 85, 235, 225, 0.75f * fade);
    }

    private static void renderChronoParadoxReversal(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = 1.0f - p;
        float r = fx.radius() * (1.0f - p * 0.5f);
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.8f, Math.max(0.2f, r - 0.3f), r, 0.5f, -age * 0.22f, segs, 85, 235, 225, fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.8f, Math.max(0.2f, r * 0.6f - 0.2f), r * 0.6f, -0.5f, age * 0.25f, segs, 245, 200, 85, fade);
    }

    private static void renderChronoAbsoluteStasis(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(32, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Giant celestial astrolabe & interlocking clockwork rings enveloping 15m
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.2f, r - 0.4f, r, segs, 245, 200, 85, 0.85f * fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 4.0f, r * 0.65f, r * 0.72f, 0.55f, age * 0.08f, segs, 85, 235, 225, 0.8f * fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 4.0f, r * 0.45f, r * 0.52f, -0.55f, -age * 0.10f, segs, 245, 215, 110, 0.8f * fade);
        // Clock hands locking at 12:00
        VfxRenderUtils.drawBeamRibbon(vc, mat, new Vec3d(0, 0.3, 0), new Vec3d(0, 0.3, r * 0.85f), UP, 0.25f, 0.1f, 255, 245, 180, 0.9f * fade);
    }

    // --- CHAOS ---
    private static void renderChaosEntropyBolt(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        VfxRenderUtils.drawOrientedPrism(vc, mat, fwd.multiply(p * 2.2).add(0, 0.8, 0), fwd, right, UP, 0.95f, 0.3f, 0.3f, 225, 45, 145, fade);
    }

    private static void renderChaosRiftTrap(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.15f, 0.4f, fx.radius(), 7, 215, 45, 145, 0.8f * fade);
    }

    private static void renderChaosEntropyNova(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int rays = Math.max(4, (int)(8 * lod));
        float fade = 1.0f - p;
        for (int i = 0; i < rays; i++) {
            double ang = (Math.PI * 2.0 * i) / rays + Math.sin(age * 0.3 + i) * 0.15;
            Vec3d d = new Vec3d(Math.cos(ang), 0.1, Math.sin(ang));
            VfxRenderUtils.drawBeamRibbon(vc, mat, new Vec3d(0, 0.8, 0), d.multiply(fx.radius() * p), UP, 0.25f, 0.08f, 175, 55, 245, fade);
        }
    }

    private static void renderChaosGenesisCollapse(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(28, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // 14m Primordial Anomaly Grid + Descending Multi-Faceted Chaos Prism
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.18f, r - 0.5f, r, 9, 225, 45, 145, 0.8f * fade);
        float prismY = p < 0.55f ? (12.0f * (1.0f - p / 0.55f) + 1.5f) : 1.5f;
        VfxRenderUtils.drawOrientedPrism(vc, mat, new Vec3d(0, prismY, 0), UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), 2.8f, 1.6f, 1.6f, 185, 55, 245, 0.92f * fade);
        if (p >= 0.55f) {
            float ip = (p - 0.55f) / 0.45f;
            float wr = 0.8f + r * 1.15f * ip;
            VfxRenderUtils.drawHorizontalRing(vc, mat, 0.45f, Math.max(0.1f, wr - 1.1f), wr, segs, 255, 95, 195, (1.0f - ip) * 0.95f);
        }
    }
}
