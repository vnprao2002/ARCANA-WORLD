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
 * Per-Skill 3D VFX Renderers for Cluster 2: Intermediate Schools (20 Canonical Skills).
 * Schools: Lightning (4), Ice (4), Metal (4), Poison (4), Light (4).
 */
public final class Cluster2IntermediateVfx {

    private static final Vec3d UP = new Vec3d(0, 1, 0);

    private Cluster2IntermediateVfx() {}

    public static void register() {
        // --- 6. LIGHTNING ---
        reg("lightning_jolt", Cluster2IntermediateVfx::renderLightningJolt);
        reg("lightning_flash_step", Cluster2IntermediateVfx::renderLightningFlashStep);
        reg("lightning_pylon_array", Cluster2IntermediateVfx::renderLightningPylonArray);
        reg("lightning_thunder_lance", Cluster2IntermediateVfx::renderLightningThunderLance);

        // --- 7. ICE ---
        reg("ice_shard_flurry", Cluster2IntermediateVfx::renderIceShardFlurry);
        reg("ice_glacial_wall", Cluster2IntermediateVfx::renderIceGlacialWall);
        reg("ice_blizzard_nova", Cluster2IntermediateVfx::renderIceBlizzardNova);
        reg("ice_absolute_zero", Cluster2IntermediateVfx::renderIceAbsoluteZero);

        // --- 8. METAL ---
        reg("metal_shrapnel_needle", Cluster2IntermediateVfx::renderMetalShrapnelNeedle);
        reg("metal_magnetic_grasp", Cluster2IntermediateVfx::renderMetalMagneticGrasp);
        reg("metal_sword_storm", Cluster2IntermediateVfx::renderMetalSwordStorm);
        reg("metal_colossus_aegis", Cluster2IntermediateVfx::renderMetalColossusAegis);

        // --- 9. POISON ---
        reg("poison_acid_spit", Cluster2IntermediateVfx::renderPoisonAcidSpit);
        reg("poison_miasma_veil", Cluster2IntermediateVfx::renderPoisonMiasmaVeil);
        reg("poison_epidemic_burst", Cluster2IntermediateVfx::renderPoisonEpidemicBurst);
        reg("poison_plague_deluge", Cluster2IntermediateVfx::renderPoisonPlagueDeluge);

        // --- 10. LIGHT ---
        reg("light_beam_lance", Cluster2IntermediateVfx::renderLightBeamLance);
        reg("light_purifying_bloom", Cluster2IntermediateVfx::renderLightPurifyingBloom);
        reg("light_solar_flare", Cluster2IntermediateVfx::renderLightSolarFlare);
        reg("light_divine_retribution", Cluster2IntermediateVfx::renderLightDivineRetribution);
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

    // --- LIGHTNING ---
    private static void renderLightningJolt(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        Vec3d prev = new Vec3d(0, 0.8, 0);
        for (int i = 1; i <= 4; i++) {
            double zig = (i % 2 == 0 ? 1 : -1) * 0.55;
            Vec3d next = fwd.multiply(i * 0.85).add(right.multiply(zig)).add(0, 0.8 + (i % 2) * 0.3, 0);
            VfxRenderUtils.drawBeamRibbon(vc, mat, prev, next, UP, 0.16f, 0.14f, 120, 235, 255, fade);
            prev = next;
        }
    }

    private static void renderLightningFlashStep(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        VfxRenderUtils.drawBeamRibbon(vc, mat, fwd.multiply(-5.0).add(0, 0.9, 0), new Vec3d(0, 0.9, 0), right, 0.35f, 0.08f, 165, 245, 255, fade);
        VfxRenderUtils.drawVerticalPillar(vc, mat, 0, 2.5f * fade, 0.45f, 0.15f, 8, 255, 245, 140, fade);
    }

    private static void renderLightningPylonArray(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        float half = fx.radius() * 0.55f;
        Vec3d[] corners = {new Vec3d(-half, 0, -half), new Vec3d(half, 0, -half), new Vec3d(half, 0, half), new Vec3d(-half, 0, half)};
        for (int i = 0; i < 4; i++) {
            Vec3d c0 = corners[i].add(0, 2.0, 0);
            Vec3d c1 = corners[(i + 1) % 4].add(0, 2.0, 0);
            VfxRenderUtils.drawOrientedPrism(vc, mat, corners[i].add(0, 1.4, 0), UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), 1.4f, 0.2f, 0.2f, 95, 210, 255, fade);
            VfxRenderUtils.drawBeamRibbon(vc, mat, c0, c1, UP, 0.15f, 0.15f, 245, 240, 140, fade);
        }
    }

    private static void renderLightningThunderLance(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(28, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.15f, r - 0.35f, r, segs, 110, 225, 255, 0.7f * fade);
        // Colossal orbital lightning spear plunging down
        float spearY = p < 0.45f ? 22.0f * (1.0f - p / 0.45f) : 0.0f;
        VfxRenderUtils.drawVerticalPillar(vc, mat, spearY, 18.0f, 0.9f, 0.18f, 10, 255, 250, 180, 0.95f * fade);
        if (p >= 0.45f) {
            float emp = (p - 0.45f) / 0.55f;
            float waveR = 0.8f + r * 1.15f * emp;
            VfxRenderUtils.drawHorizontalRing(vc, mat, 0.45f, Math.max(0.1f, waveR - 0.9f), waveR, segs, 120, 235, 255, (1.0f - emp) * 0.95f);
        }
    }

    // --- ICE ---
    private static void renderIceShardFlurry(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        for (int i = -1; i <= 1; i++) {
            Vec3d pos = right.multiply(i * 0.5).add(fwd.multiply(p * 2.2)).add(0, 0.5 + (i == 0 ? 0.2 : 0), 0);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, fwd, right, UP, 0.95f, 0.18f, 0.18f, 185, 240, 255, fade);
        }
    }

    private static void renderIceGlacialWall(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        for (int i = -2; i <= 2; i++) {
            float h = 2.6f + (Math.abs(i) % 2) * 0.6f;
            Vec3d pos = right.multiply(i * 0.9).add(0, h * 0.5f, 0);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, right, fwd, h * 0.5f, 0.42f, 0.35f, 165, 235, 255, 0.88f * fade);
        }
    }

    private static void renderIceBlizzardNova(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int count = Math.max(4, (int)(12 * lod));
        float fade = 1.0f - p;
        float orbitR = fx.radius() * (1.0f - p * 0.7f);
        for (int i = 0; i < count; i++) {
            double ang = age * 0.18 + (Math.PI * 2.0 * i) / count;
            Vec3d pos = new Vec3d(Math.cos(ang) * orbitR, 1.4, Math.sin(ang) * orbitR);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), 0.55f, 0.22f, 0.22f, 200, 245, 255, fade);
        }
    }

    private static void renderIceAbsoluteZero(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Crystalline frost-cathedral spires + brittle shatter burst
        int spires = Math.max(4, (int)(8 * lod));
        for (int i = 0; i < spires; i++) {
            double ang = (Math.PI * 2.0 * i) / spires;
            Vec3d pos = new Vec3d(Math.cos(ang) * r * 0.55, 2.8, Math.sin(ang) * r * 0.55);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), 3.2f, 0.55f, 0.55f, 175, 238, 255, 0.85f * fade);
        }
        if (p >= 0.6f) {
            float sp = (p - 0.6f) / 0.4f;
            VfxRenderUtils.drawHorizontalRing(vc, mat, 0.4f, Math.max(0.1f, r * sp - 0.8f), r * sp, segs, 235, 252, 255, (1.0f - sp) * 0.95f);
        }
    }

    // --- METAL ---
    private static void renderMetalShrapnelNeedle(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        VfxRenderUtils.drawOrientedPrism(vc, mat, fwd.multiply(p * 2.0).add(0, 0.6, 0), fwd, right, UP, 0.9f, 0.14f, 0.14f, 220, 230, 245, 1.0f - p);
    }

    private static void renderMetalMagneticGrasp(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(16, lod);
        float fade = 1.0f - p;
        VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, fx.radius() * (1.0f - p * 0.4f), 0.45f, -0.9f, 0.9f, 0.0f, segs,
                255, 220, 130, 190, 205, 225, fade);
    }

    private static void renderMetalSwordStorm(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int blades = Math.max(4, (int)(8 * lod));
        float r = fx.radius();
        float fade = 1.0f - p;
        for (int i = 0; i < blades; i++) {
            double ang = age * 0.35 + (Math.PI * 2.0 * i) / blades;
            Vec3d pos = new Vec3d(Math.cos(ang) * r * 0.75, 1.1, Math.sin(ang) * r * 0.75);
            Vec3d tangent = new Vec3d(-Math.sin(ang), 0, Math.cos(ang));
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, tangent, sideOf(tangent), UP, 1.1f, 0.15f, 0.08f, 230, 238, 250, fade);
        }
    }

    private static void renderMetalColossusAegis(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        // Giant colossus greatsword cleave sweep + protective golden aegis ring
        float sweep = -1.4f + Math.min(1.0f, p * 1.8f) * 2.8f;
        VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, fx.radius() * 0.95f, 1.8f, sweep - 0.8f, sweep + 0.8f, 0.22f, segs,
                255, 235, 165, 175, 195, 220, 0.92f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.3f, 2.2f, 2.8f, segs, 255, 215, 105, 0.7f * fade);
    }

    // --- POISON ---
    private static void renderPoisonAcidSpit(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(16, lod);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.25f, 0.2f, fx.radius() * p, segs, 115, 245, 55, 1.0f - p);
    }

    private static void renderPoisonMiasmaVeil(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = p > 0.75f ? (1.0f - p) / 0.25f : 1.0f;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.6f, 0.4f, fx.radius(), segs, 95, 205, 45, 0.55f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 1.6f, 0.8f, fx.radius() * 0.75f, segs, 165, 85, 225, 0.45f * fade);
    }

    private static void renderPoisonEpidemicBurst(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        float fade = 1.0f - p;
        for (int i = 0; i < 6; i++) {
            double ang = (Math.PI * 2.0 * i) / 6.0;
            Vec3d d = new Vec3d(Math.cos(ang), 0.15, Math.sin(ang));
            VfxRenderUtils.drawBeamRibbon(vc, mat, new Vec3d(0, 0.7, 0), d.multiply(fx.radius() * p), UP, 0.2f, 0.05f, 145, 255, 65, fade);
        }
    }

    private static void renderPoisonPlagueDeluge(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Overhead toxic storm canopy + falling acid sheets
        VfxRenderUtils.drawHorizontalRing(vc, mat, 7.5f, 1.2f, r * 0.85f, segs, 130, 235, 55, 0.75f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.15f, r - 0.4f, r, segs, 165, 95, 235, 0.7f * fade);
        int streaks = Math.max(4, (int)(10 * lod));
        for (int i = 0; i < streaks; i++) {
            double ang = i * 2.1;
            double rad = (r * 0.7) * ((i % 3 + 1) / 3.0);
            float dropY = 7.5f * (1.0f - ((p * 3.0f + i * 0.17f) % 1.0f));
            Vec3d pos = new Vec3d(Math.cos(ang) * rad, dropY, Math.sin(ang) * rad);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), 0.75f, 0.1f, 0.1f, 155, 255, 70, 0.85f * fade);
        }
    }

    // --- LIGHT ---
    private static void renderLightBeamLance(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        VfxRenderUtils.drawBeamRibbon(vc, mat, fwd.multiply(-1.0).add(0, 0.9, 0), fwd.multiply(12.0).add(0, 0.9, 0), right, 0.35f, 0.25f, 255, 248, 185, fade);
    }

    private static void renderLightPurifyingBloom(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float fade = 1.0f - p;
        float r = fx.radius() * Math.min(1.0f, p * 1.5f);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.25f, Math.max(0.2f, r - 0.6f), r, segs, 255, 235, 130, fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 1.1f, Math.max(0.1f, r * 0.55f - 0.3f), r * 0.55f, segs, 255, 255, 230, fade * 0.85f);
    }

    private static void renderLightSolarFlare(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = 1.0f - p;
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.6f, 0.5f, fx.radius() * p, 0.45f, age * 0.2f, segs, 255, 235, 110, fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.6f, 0.5f, fx.radius() * p, -0.45f, -age * 0.2f, segs, 255, 255, 225, fade);
    }

    private static void renderLightDivineRetribution(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(28, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Descending triple sky halos + monumental 8m sanctuary light pillar
        for (int h = 0; h < 3; h++) {
            float hy = 12.0f - h * 2.5f - p * 3.0f;
            VfxRenderUtils.drawHorizontalRing(vc, mat, Math.max(1.5f, hy), r * 0.5f, r * 0.65f, segs, 255, 235, 120, 0.8f * fade);
        }
        VfxRenderUtils.drawVerticalPillar(vc, mat, 0.0f, 18.0f, r * 0.42f, r * 0.35f, 16, 255, 252, 200, 0.88f * fade);
        if (p >= 0.45f) {
            float gp = (p - 0.45f) / 0.55f;
            VfxRenderUtils.drawHorizontalRing(vc, mat, 0.3f, Math.max(0.1f, r * gp - 0.8f), r * gp, segs, 255, 245, 165, (1.0f - gp) * 0.95f);
        }
    }
}
