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
 * Per-Skill 3D VFX Renderers for Cluster 3: Mutated Schools (16 Canonical Skills).
 * Schools: Shadow (4), Sound (4), Blood (4), Gravity (4).
 */
public final class Cluster3MutatedVfx {

    private static final Vec3d UP = new Vec3d(0, 1, 0);

    private Cluster3MutatedVfx() {}

    public static void register() {
        // --- 11. SHADOW ---
        reg("shadow_dagger_strike", Cluster3MutatedVfx::renderShadowDaggerStrike);
        reg("shadow_grave_grasp", Cluster3MutatedVfx::renderShadowGraveGrasp);
        reg("shadow_mirage_slash", Cluster3MutatedVfx::renderShadowMirageSlash);
        reg("shadow_eclipse_annihilation", Cluster3MutatedVfx::renderShadowEclipseAnnihilation);

        // --- 12. SOUND ---
        reg("sound_ripple_dart", Cluster3MutatedVfx::renderSoundRippleDart);
        reg("sound_barrier_wall", Cluster3MutatedVfx::renderSoundBarrierWall);
        reg("sound_resonance_shatter", Cluster3MutatedVfx::renderSoundResonanceShatter);
        reg("sound_cacophony_ruin", Cluster3MutatedVfx::renderSoundCacophonyRuin);

        // --- 13. BLOOD ---
        reg("blood_spike_lance", Cluster3MutatedVfx::renderBloodSpikeLance);
        reg("blood_tether_curse", Cluster3MutatedVfx::renderBloodTetherCurse);
        reg("blood_boiling_surge", Cluster3MutatedVfx::renderBloodBoilingSurge);
        reg("blood_crimson_dragon", Cluster3MutatedVfx::renderBloodCrimsonDragon);

        // --- 14. GRAVITY ---
        reg("gravity_pulse_blast", Cluster3MutatedVfx::renderGravityPulseBlast);
        reg("gravity_zero_field", Cluster3MutatedVfx::renderGravityZeroField);
        reg("gravity_singularity_pull", Cluster3MutatedVfx::renderGravitySingularityPull);
        reg("gravity_event_horizon", Cluster3MutatedVfx::renderGravityEventHorizon);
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

    // --- SHADOW ---
    private static void renderShadowDaggerStrike(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        VfxRenderUtils.drawOrientedPrism(vc, mat, fwd.multiply(p * 1.4).add(0, 0.7, 0), fwd, right, UP, 1.05f, 0.14f, 0.14f, 155, 55, 225, fade);
    }

    private static void renderShadowGraveGrasp(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(18, lod);
        float fade = 1.0f - p;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.14f, 0.2f, fx.radius(), segs, 75, 25, 125, fade * 0.85f);
        for (int i = 0; i < 4; i++) {
            double ang = i * Math.PI * 0.5;
            Vec3d base = new Vec3d(Math.cos(ang) * fx.radius() * 0.55, 0, Math.sin(ang) * fx.radius() * 0.55);
            Vec3d tip = new Vec3d(0, 2.3 * Math.min(1.0, p * 2.5), 0);
            VfxRenderUtils.drawBeamRibbon(vc, mat, base, tip, UP, 0.22f, 0.04f, 165, 65, 235, fade);
        }
    }

    private static void renderShadowMirageSlash(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(14, lod);
        float fade = 1.0f - p;
        for (int i = 0; i < 3; i++) {
            double ang = i * (Math.PI * 2.0 / 3.0);
            Vec3d d = new Vec3d(Math.cos(ang), 0, Math.sin(ang));
            VfxRenderUtils.drawSlashArc(vc, mat, d, sideOf(d), UP, fx.radius() * 0.65f, 0.6f, -1.0f, 1.0f, (i - 1) * 0.45f, segs,
                    195, 95, 255, 65, 20, 115, fade);
        }
    }

    private static void renderShadowEclipseAnnihilation(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(28, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Total Black-Sun Eclipse orb + 6 rhythmic cross-dimensional shadow slashes
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.15f, r - 0.35f, r, segs, 115, 45, 175, 0.75f * fade);
        VfxRenderUtils.drawVerticalPillar(vc, mat, 4.0f, 3.2f, 1.8f, 1.8f, 14, 30, 10, 50, 0.92f * fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 5.6f, 2.0f, 2.5f, 0.3f, age * 0.15f, segs, 185, 70, 235, 0.9f * fade);
        for (int i = 0; i < 3; i++) {
            double ang = age * 0.25 + i * 1.05;
            Vec3d d = new Vec3d(Math.cos(ang), 0, Math.sin(ang));
            VfxRenderUtils.drawSlashArc(vc, mat, d, sideOf(d), UP, r * 0.75f, 1.1f, -1.2f, 1.2f, (i - 1) * 0.5f, 14,
                    225, 130, 255, 55, 15, 95, 0.88f * fade);
        }
    }

    // --- SOUND ---
    private static void renderSoundRippleDart(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(14, lod);
        float fade = 1.0f - p;
        for (int i = 0; i < 3; i++) {
            float rad = 0.8f + i * 0.9f + p * 1.8f;
            VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, rad, 0.28f, -0.65f, 0.65f, 0.0f, segs,
                    190, 225, 255, 95, 180, 255, fade);
        }
    }

    private static void renderSoundBarrierWall(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        float r = fx.radius();
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.8f, r - 0.2f, r, 6, 95, 190, 255, 0.75f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 2.0f, r * 0.7f, r * 0.85f, 6, 235, 145, 255, 0.7f * fade);
    }

    private static void renderSoundResonanceShatter(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(22, lod);
        float fade = 1.0f - p;
        float r = fx.radius() * p;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.35f, Math.max(0.1f, r - 0.55f), r, segs, 235, 145, 255, fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.85f, Math.max(0.1f, r * 0.65f - 0.35f), r * 0.65f, segs, 95, 190, 255, fade);
    }

    private static void renderSoundCacophonyRuin(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(28, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Floating acoustic organ resonators + standing-wave rings
        int organs = Math.max(4, (int)(8 * lod));
        for (int i = 0; i < organs; i++) {
            double ang = (Math.PI * 2.0 * i) / organs;
            Vec3d pos = new Vec3d(Math.cos(ang) * r * 0.6f, 2.5 + Math.sin(age * 0.3 + i) * 0.4, Math.sin(ang) * r * 0.6f);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), 1.6f, 0.28f, 0.28f, 125, 205, 255, 0.85f * fade);
        }
        for (int w = 0; w < 3; w++) {
            float wp = (p + w * 0.22f) % 1.0f;
            float wr = 0.6f + r * wp;
            VfxRenderUtils.drawHorizontalRing(vc, mat, 0.4f + w * 0.5f, Math.max(0.1f, wr - 0.65f), wr, segs, 235, 145, 255, (1.0f - wp) * 0.85f * fade);
        }
    }

    // --- BLOOD ---
    private static void renderBloodSpikeLance(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        VfxRenderUtils.drawOrientedPrism(vc, mat, fwd.multiply(p * 2.5).add(0, 0.7, 0), fwd, right, UP, 1.35f, 0.18f, 0.18f, 225, 25, 45, 1.0f - p);
    }

    private static void renderBloodTetherCurse(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        VfxRenderUtils.drawBeamRibbon(vc, mat, new Vec3d(0, 0.9, 0), fwd.multiply(4.5).add(0, 0.9, 0), right, 0.2f, 0.2f, 235, 35, 55, 1.0f - p);
    }

    private static void renderBloodBoilingSurge(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = 1.0f - p;
        VfxRenderUtils.drawVerticalPillar(vc, mat, 0.0f, 3.8f * (1.0f - p * 0.4f), fx.radius() * 0.45f, fx.radius() * 0.7f, segs, 195, 20, 35, fade);
    }

    private static void renderBloodCrimsonDragon(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Massive sweeping Crimson Dragon surging 24m along a serpentine path
        for (int i = 0; i < 8; i++) {
            float t0 = i / 8.0f;
            float t1 = (i + 1) / 8.0f;
            Vec3d p0 = fwd.multiply(-3.0 + t0 * 14.0).add(right.multiply(Math.sin(age * 0.35 + i) * 1.4)).add(0, 1.2 + Math.cos(i) * 0.6, 0);
            Vec3d p1 = fwd.multiply(-3.0 + t1 * 14.0).add(right.multiply(Math.sin(age * 0.35 + i + 1) * 1.4)).add(0, 1.2 + Math.cos(i + 1) * 0.6, 0);
            VfxRenderUtils.drawBeamRibbon(vc, mat, p0, p1, right, 0.75f, 0.55f, 215, 20, 40, 0.9f * fade);
        }
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.25f, Math.max(0.2f, fx.radius() * p - 0.5f), fx.radius() * p, segs, 255, 85, 95, fade * 0.8f);
    }

    // --- GRAVITY ---
    private static void renderGravityPulseBlast(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(16, lod);
        float fade = 1.0f - p;
        VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, 1.5f + fx.radius() * p, 0.65f, -0.75f, 0.75f, 0.0f, segs,
                195, 110, 255, 105, 45, 195, fade);
    }

    private static void renderGravityZeroField(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(22, lod);
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        float r = fx.radius();
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.5f, r - 0.25f, r, 0.35f, age * 0.1f, segs, 145, 85, 255, 0.75f * fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 2.2f, r * 0.7f, r * 0.85f, -0.35f, -age * 0.12f, segs, 95, 210, 255, 0.65f * fade);
    }

    private static void renderGravitySingularityPull(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(22, lod);
        float fade = 1.0f - p;
        float r = fx.radius() * (1.0f - p * 0.7f);
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.4f, Math.max(0.2f, r - 0.5f), r, 0.2f, age * 0.28f, segs, 175, 75, 255, fade);
        VfxRenderUtils.drawVerticalPillar(vc, mat, 0.8f, 1.2f, 0.65f, 0.65f, 10, 25, 10, 45, fade);
    }

    private static void renderGravityEventHorizon(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(32, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;

        // Ground Telegraph Ring
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.14f, r - 0.38f, r, segs, 125, 55, 215, 0.7f * fade);

        // Black-Hole Core (grows, then freezes/implodes at p=0.55..0.63) + 2 Counter-Rotating Accretion Discs
        float coreScale = p < 0.55f ? (0.4f + p * 2.2f) : (p < 0.63f ? 0.25f : 1.9f * fade);
        VfxRenderUtils.drawVerticalPillar(vc, mat, 2.8f, coreScale * 1.2f, coreScale * 0.8f, coreScale * 0.8f, 14, 15, 5, 30, 0.95f * fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 3.4f, r * 0.42f, r * 0.60f, 0.48f, age * 0.18f, segs, 195, 95, 255, 0.85f * fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 3.4f, r * 0.28f, r * 0.40f, -0.26f, -age * 0.24f, segs, 115, 45, 215, 0.78f * fade);

        // Climax Horizontal Compression Shockwave (p >= 0.60)
        if (p >= 0.60f) {
            float wp = (p - 0.60f) / 0.40f;
            float wr = 0.8f + r * 1.15f * wp;
            VfxRenderUtils.drawHorizontalRing(vc, mat, 0.45f, Math.max(0.1f, wr - 0.95f), wr, segs, 225, 165, 255, (1.0f - wp) * 0.95f);
            VfxRenderUtils.drawHorizontalRing(vc, mat, 1.05f, Math.max(0.1f, wr * 0.82f - 0.5f), wr * 0.82f, segs, 125, 55, 215, (1.0f - wp) * 0.75f);
        }
    }
}
