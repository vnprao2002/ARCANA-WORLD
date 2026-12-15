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
 * Per-Skill 3D VFX Renderers for Cluster 1: Fundamental Schools (20 Canonical Skills).
 * Schools: Fire (4), Water (4), Earth (4), Wind (4), Plant (4).
 */
public final class Cluster1FundamentalVfx {

    private static final Vec3d UP = new Vec3d(0, 1, 0);

    private Cluster1FundamentalVfx() {}

    public static void register() {
        // --- 1. FIRE ---
        reg("fire_spark_slash", Cluster1FundamentalVfx::renderFireSparkSlash);
        reg("fire_thermal_vortex", Cluster1FundamentalVfx::renderFireThermalVortex);
        reg("fire_serpent_surge", Cluster1FundamentalVfx::renderFireSerpentSurge);
        reg("fire_meteor_cataclysm", Cluster1FundamentalVfx::renderFireMeteorCataclysm);

        // --- 2. WATER ---
        reg("water_jet_needle", Cluster1FundamentalVfx::renderWaterJetNeedle);
        reg("water_bubble_prison", Cluster1FundamentalVfx::renderWaterBubblePrison);
        reg("water_tidal_wave", Cluster1FundamentalVfx::renderWaterTidalWave);
        reg("water_leviathan_maelstrom", Cluster1FundamentalVfx::renderWaterLeviathanMaelstrom);

        // --- 3. EARTH ---
        reg("earth_pebble_burst", Cluster1FundamentalVfx::renderEarthPebbleBurst);
        reg("earth_bulwark_wall", Cluster1FundamentalVfx::renderEarthBulwarkWall);
        reg("earth_spike_line", Cluster1FundamentalVfx::renderEarthSpikeLine);
        reg("earth_continental_fracture", Cluster1FundamentalVfx::renderEarthContinentalFracture);

        // --- 4. WIND ---
        reg("wind_razor_blade", Cluster1FundamentalVfx::renderWindRazorBlade);
        reg("wind_slipstream_dash", Cluster1FundamentalVfx::renderWindSlipstreamDash);
        reg("wind_typhoon_vortex", Cluster1FundamentalVfx::renderWindTyphoonVortex);
        reg("wind_vacuum_tempest", Cluster1FundamentalVfx::renderWindVacuumTempest);

        // --- 5. PLANT ---
        reg("plant_thorn_dart", Cluster1FundamentalVfx::renderPlantThornDart);
        reg("plant_grasping_roots", Cluster1FundamentalVfx::renderPlantGraspingRoots);
        reg("plant_bramble_patch", Cluster1FundamentalVfx::renderPlantBramblePatch);
        reg("plant_primeval_grove", Cluster1FundamentalVfx::renderPlantPrimevalGrove);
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

    // --- FIRE ---
    private static void renderFireSparkSlash(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(18, lod);
        float strike = VfxRenderUtils.easeOutCubic(p);
        float fade = 1.0f - VfxRenderUtils.easeOutCubic(p);
        float sweep = -1.05f + strike * 2.1f;
        float reach = 2.15f + strike * 0.85f;
        // Ignited Crescent: a thick outer combustion shell over a smaller hot core.
        VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, reach, 1.05f,
                sweep - 0.92f, sweep + 0.92f, 0.34f, segs,
                210, 45, 8, 150, 12, 5, fade * 0.82f);
        VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, reach - 0.12f, 0.48f,
                sweep - 0.78f, sweep + 0.78f, 0.34f, segs,
                255, 245, 145, 255, 112, 20, fade);
        // Cooling edge shards preserve the slash direction after the crescent releases.
        for (int i = 0; i < Math.max(2, (int) (5 * lod)); i++) {
            float a = -0.8f + i * 0.4f;
            Vec3d sp = fwd.multiply(Math.cos(a) * (1.7 + strike * 1.5))
                    .add(right.multiply(Math.sin(a) * 1.75))
                    .add(0, 0.25 + i * 0.11, 0);
            VfxRenderUtils.drawOrientedPrism(vc, mat, sp, fwd, right, UP,
                    0.24f, 0.07f, 0.07f, 255, 170, 35, fade * 0.9f);
        }
    }

    private static void renderFireThermalVortex(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float fade = p > 0.75f ? (1.0f - p) / 0.25f : 1.0f;
        float r = fx.radius();
        for (int layer = 0; layer < 3; layer++) {
            float y = 0.25f + layer * 1.1f;
            float ringR = r * (1.0f - layer * 0.22f) * (1.0f - p * 0.35f);
            VfxRenderUtils.drawTiltedRing(vc, mat, y, Math.max(0.2f, ringR - 0.35f), ringR, 0.14f * (layer - 1), age * (0.25f + layer * 0.08f), segs,
                    255, 130 + layer * 40, 20, 0.85f * fade);
        }
    }

    private static void renderFireSerpentSurge(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = 1.0f - p;
        // Weaving serpentine spine ribbons + terminal ring burst
        for (int i = 0; i < 6; i++) {
            float t0 = i / 6.0f;
            float t1 = (i + 1) / 6.0f;
            Vec3d p0 = fwd.multiply(-4.0 + t0 * 4.5).add(right.multiply(Math.sin(age * 0.4 + i) * 0.7)).add(0, 0.6 + Math.cos(i) * 0.3, 0);
            Vec3d p1 = fwd.multiply(-4.0 + t1 * 4.5).add(right.multiply(Math.sin(age * 0.4 + i + 1) * 0.7)).add(0, 0.6 + Math.cos(i + 1) * 0.3, 0);
            VfxRenderUtils.drawBeamRibbon(vc, mat, p0, p1, right, 0.32f, 0.18f, 255, 120, 20, fade);
        }
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.2f, Math.max(0.2f, fx.radius() * p - 0.4f), fx.radius() * p, segs, 255, 190, 50, fade * 0.85f);
    }

    private static void renderFireMeteorCataclysm(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(28, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Atmospheric Cataclysm: the ground telegraph persists while the faceted body descends.
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.12f, Math.max(0.1f, r - 0.3f), r, segs,
                255, 70, 15, 0.7f * fade);
        if (p < 0.58f) {
            float fallP = p / 0.58f;
            float meteorY = 18.0f * (1.0f - fallP * fallP) + 0.8f;
            Vec3d mPos = new Vec3d(0, meteorY, 0);
            Vec3d xAxis = new Vec3d(1, 0, 0);
            Vec3d zAxis = new Vec3d(0, 0, 1);
            VfxRenderUtils.drawOrientedPrism(vc, mat, mPos, UP, xAxis, zAxis,
                    1.8f, 1.4f, 1.4f, 115, 20, 8, 0.92f);
            VfxRenderUtils.drawOrientedPrism(vc, mat, mPos.add(0, -0.08, 0), UP, xAxis, zAxis,
                    1.12f, 0.84f, 0.84f, 255, 155, 35, 0.98f);
            for (int i = 0; i < Math.max(2, (int) (4 * lod)); i++) {
                float angle = age * 0.18f + i * 1.57f;
                Vec3d offset = new Vec3d((float) Math.cos(angle) * 1.15f, 0.4f + i * 0.18f,
                        (float) Math.sin(angle) * 1.15f);
                VfxRenderUtils.drawBeamRibbon(vc, mat, mPos.add(offset).add(0, 2.8, 0),
                        mPos.add(offset), new Vec3d((float) -Math.sin(angle), 0, (float) Math.cos(angle)),
                        0.18f, 0.03f, 255, 90, 18, 0.52f);
            }
        } else {
            // Impact and aftermath are localized: shockwave, hot core, and cooling debris.
            float impP = (p - 0.58f) / 0.42f;
            float waveR = 0.8f + r * 1.1f * impP;
            VfxRenderUtils.drawHorizontalRing(vc, mat, 0.35f, Math.max(0.1f, waveR - 1.1f), waveR, segs, 255, 175, 45, (1.0f - impP) * 0.95f);
            VfxRenderUtils.drawVerticalPillar(vc, mat, 0.0f, 8.0f * (1.0f - impP), r * 0.35f, r * 0.65f, 12, 240, 80, 15, (1.0f - impP) * 0.7f);
            for (int i = 0; i < Math.max(3, (int) (6 * lod)); i++) {
                float angle = i * 1.047f + age * 0.08f;
                float distance = Math.min(r * 0.9f, 0.9f + impP * r);
                Vec3d debris = new Vec3d((float) Math.cos(angle) * distance,
                        0.35f + (float) Math.sin(impP * Math.PI + i) * 0.45f,
                        (float) Math.sin(angle) * distance);
                VfxRenderUtils.drawOrientedPrism(vc, mat, debris, new Vec3d((float) Math.cos(angle), 0.3f, (float) Math.sin(angle)),
                        new Vec3d((float) -Math.sin(angle), 0, (float) Math.cos(angle)), UP,
                        0.32f, 0.18f, 0.18f, 205, 65, 18, (1.0f - impP) * 0.72f);
            }
        }
    }

    // --- WATER ---
    private static void renderWaterJetNeedle(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float launch = VfxRenderUtils.easeOutExpo(p);
        float fade = 1.0f - VfxRenderUtils.easeOutCubic(p);
        for (int i = -1; i <= 1; i++) {
            Vec3d offset = right.multiply(i * 0.45).add(0, 0.4 + Math.abs(i) * 0.15, 0);
            Vec3d source = offset.add(fwd.multiply(-1.5 + launch * 1.2));
            Vec3d tip = source.add(fwd.multiply(2.0 + launch * 2.4));
            // Hydraulic Needle Array: pressure core plus a thin liquid ribbon.
            VfxRenderUtils.drawBeamRibbon(vc, mat, source, tip, right,
                    0.18f - Math.abs(i) * 0.03f, 0.045f, 65, 190, 255, fade * 0.75f);
            VfxRenderUtils.drawOrientedPrism(vc, mat, tip, fwd, right, UP,
                    0.72f, 0.11f, 0.11f, 135, 245, 255, fade);
            Vec3d droplet = tip.subtract(fwd.multiply(0.35f)).add(right.multiply((float) Math.sin(age * 0.35f + i) * 0.08f));
            VfxRenderUtils.drawOrientedPrism(vc, mat, droplet, fwd, right, UP,
                    0.12f, 0.05f, 0.05f, 205, 250, 255, fade * 0.68f);
        }
    }

    private static void renderWaterBubblePrison(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        float r = Math.max(1.2f, fx.radius());
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.2f, r - 0.15f, r, 0.55f, age * 0.2f, segs, 80, 215, 255, 0.85f * fade);
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.2f, r - 0.15f, r, -0.55f, -age * 0.25f, segs, 180, 248, 255, 0.85f * fade);
    }

    private static void renderWaterTidalWave(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(16, lod);
        float fade = 1.0f - p;
        // Sweeping cresting tsunami wall
        VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, 3.2f + p * 1.5f, 1.6f, -1.1f, 1.1f, 0.08f, segs,
                220, 250, 255, 30, 130, 235, fade * 0.9f);
    }

    private static void renderWaterLeviathanMaelstrom(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(28, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        for (int tier = 0; tier < 4; tier++) {
            float y = 0.2f + tier * 1.4f;
            float tr = r * (0.45f + tier * 0.16f);
            VfxRenderUtils.drawTiltedRing(vc, mat, y, Math.max(0.2f, tr - 0.45f), tr, 0.08f, age * (0.28f - tier * 0.04f), segs,
                    30 + tier * 35, 160 + tier * 20, 255, 0.8f * fade);
        }
        if (p >= 0.6f) {
            float gp = (p - 0.6f) / 0.4f;
            VfxRenderUtils.drawVerticalPillar(vc, mat, 0.0f, 11.0f * (1.0f - gp * 0.4f), 1.8f, 0.6f, 12, 180, 245, 255, (1.0f - gp) * 0.9f);
        }
    }

    // --- EARTH ---
    private static void renderEarthPebbleBurst(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        for (int i = 0; i < Math.max(3, (int)(6 * lod)); i++) {
            double ang = (i - 2.5) * 0.35;
            Vec3d pos = fwd.multiply(1.0 + p * 2.5).add(right.multiply(Math.sin(ang) * 1.3)).add(0, 0.4 + Math.cos(i) * 0.4, 0);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, fwd, right, UP, 0.35f, 0.25f, 0.25f, 175, 125, 65, fade);
        }
    }

    private static void renderEarthBulwarkWall(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        float rise = VfxRenderUtils.easeOutCubic(Math.min(1.0f, p * 4.0f));
        float h = 2.8f * rise;
        float footprint = Math.min(3.0f, Math.max(1.6f, fx.radius()));
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.05f, footprint - 0.12f, footprint,
                VfxPerformanceConfig.scaledSegments(14, lod), 125, 90, 52, 0.42f * fade);
        for (int i = -2; i <= 2; i++) {
            float slabHeight = h * (0.78f + (i & 1) * 0.12f);
            Vec3d pos = right.multiply(i * 0.95).add(fwd.multiply((i & 1) * 0.12f)).add(0, slabHeight * 0.5f, 0);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, right, fwd,
                    slabHeight * 0.5f, 0.44f, 0.45f, 125 + (i & 1) * 25, 90 + (i & 1) * 18,
                    52, 0.9f * fade);
        }
        // Ground fractures stay local to the barrier footprint and carry no collision semantics.
        for (int i = -1; i <= 1; i++) {
            Vec3d crackStart = right.multiply(i * 0.8f).add(fwd.multiply(-0.9f)).add(0, 0.06f, 0);
            Vec3d crackEnd = right.multiply(i * 0.8f).add(fwd.multiply(0.9f)).add(0, 0.06f, 0);
            VfxRenderUtils.drawBeamRibbon(vc, mat, crackStart, crackEnd, UP,
                    0.045f, 0.01f, 185, 125, 62, 0.5f * fade);
        }
    }

    private static void renderEarthSpikeLine(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        int count = Math.max(3, (int)(7 * lod));
        for (int i = 0; i < count; i++) {
            double d = -4.0 + i * 1.4;
            float h = 1.2f + (i % 3) * 0.6f;
            Vec3d pos = fwd.multiply(d).add(0, h * 0.5, 0);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, right, fwd, h, 0.35f, 0.35f, 210, 165, 85, fade);
        }
    }

    private static void renderEarthContinentalFracture(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float r = fx.radius();
        float fade = p > 0.8f ? (1.0f - p) / 0.2f : 1.0f;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.14f, r - 0.5f, r, segs, 210, 165, 75, 0.75f * fade);
        // Rising surrounding tectonic pillars
        int pillars = Math.max(4, (int)(8 * lod));
        for (int i = 0; i < pillars; i++) {
            double ang = (Math.PI * 2.0 * i) / pillars;
            float dist = r * 0.72f;
            float h = 4.5f * Math.min(1.0f, p * 2.2f);
            Vec3d pos = new Vec3d(Math.cos(ang) * dist, h * 0.5f, Math.sin(ang) * dist);
            VfxRenderUtils.drawOrientedPrism(vc, mat, pos, UP, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), h * 0.5f, 0.7f, 0.7f, 165, 115, 55, 0.9f * fade);
        }
    }

    // --- WIND ---
    private static void renderWindRazorBlade(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        int segs = VfxPerformanceConfig.scaledSegments(16, lod);
        float fade = 1.0f - p;
        VfxRenderUtils.drawSlashArc(vc, mat, fwd, right, UP, 2.0f + p * 0.8f, 0.55f, -1.0f, 1.0f, -0.45f, segs,
                215, 255, 245, 55, 195, 145, fade);
    }

    private static void renderWindSlipstreamDash(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float travel = VfxRenderUtils.easeOutExpo(p);
        float fade = 1.0f - VfxRenderUtils.easeOutCubic(p);
        int ribbons = Math.max(2, (int) (3 * lod));
        for (int i = 0; i < ribbons; i++) {
            float lane = (i - (ribbons - 1) * 0.5f) * 0.42f;
            Vec3d start = right.multiply(lane).add(0, 0.55f + (i & 1) * 0.18f, 0);
            Vec3d mid = fwd.multiply(-0.8f - travel * 0.8f)
                    .add(right.multiply(lane + (float) Math.sin(age * 0.28f + i) * 0.18f))
                    .add(0, 0.65f + (float) Math.cos(age * 0.2f + i) * 0.12f, 0);
            Vec3d end = fwd.multiply(-2.4f - travel * 1.8f).add(right.multiply(lane * 1.4f)).add(0, 0.72f, 0);
            VfxRenderUtils.drawBeamRibbon(vc, mat, start, mid, right, 0.22f, 0.10f, 130, 245, 210, fade);
            VfxRenderUtils.drawBeamRibbon(vc, mat, mid, end, right, 0.10f, 0.015f, 210, 255, 240, fade * 0.8f);
        }
    }

    private static void renderWindTyphoonVortex(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = 1.0f - p;
        float r = fx.radius();
        VfxRenderUtils.drawTiltedRing(vc, mat, 1.2f, r * 0.4f, r * 0.6f, 0.1f, age * 0.35f, segs, 130, 245, 210, fade);
        for (int i = 0; i < 4; i++) {
            double ang = age * 0.2 + i * Math.PI * 0.5;
            VfxRenderUtils.drawVerticalPillar(vc, mat, 0.1f, 3.2f, 0.35f, 0.85f, 8, 200, 255, 235, fade * 0.7f);
        }
    }

    private static void renderWindVacuumTempest(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = 6; // Intentional Hexagonal Wind-Tunnel Cage!
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.25f, r - 0.35f, r, segs, 130, 245, 210, 0.85f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 3.8f, r - 0.35f, r, segs, 215, 255, 245, 0.75f * fade);
        // Criss-crossing vacuum razor arcs inside hexagon
        for (int i = 0; i < 3; i++) {
            double ang = age * 0.3 + i * 1.05;
            Vec3d d = new Vec3d(Math.cos(ang), 0, Math.sin(ang));
            VfxRenderUtils.drawSlashArc(vc, mat, d, sideOf(d), UP, r * 0.6f, 0.6f, -1.2f, 1.2f, 0.4f * (i - 1), 12,
                    255, 255, 255, 65, 215, 165, 0.85f * fade);
        }
    }

    // --- PLANT ---
    private static void renderPlantThornDart(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        Vec3d fwd = fx.direction().normalize();
        Vec3d right = sideOf(fwd);
        float fade = 1.0f - p;
        VfxRenderUtils.drawOrientedPrism(vc, mat, fwd.multiply(p * 1.5).add(0, 0.5, 0), fwd, right, UP, 0.85f, 0.16f, 0.16f, 145, 245, 110, fade);
    }

    private static void renderPlantGraspingRoots(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(16, lod);
        float fade = 1.0f - p;
        float r = fx.radius();
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.15f, r * 0.6f, r, segs, 65, 185, 75, fade);
        for (int i = 0; i < 4; i++) {
            double ang = i * Math.PI * 0.5 + 0.4;
            Vec3d base = new Vec3d(Math.cos(ang) * r * 0.5, 0, Math.sin(ang) * r * 0.5);
            Vec3d top = new Vec3d(Math.cos(ang + 0.5) * r * 0.15, 2.2 * Math.min(1.0, p * 2.5), Math.sin(ang + 0.5) * r * 0.15);
            VfxRenderUtils.drawBeamRibbon(vc, mat, base, top, new Vec3d(0, 1, 0), 0.25f, 0.08f, 95, 215, 85, fade);
        }
    }

    private static void renderPlantBramblePatch(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(20, lod);
        float fade = p > 0.75f ? (1.0f - p) / 0.25f : 1.0f;
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.15f, 0.5f, fx.radius(), segs, 55, 165, 65, 0.75f * fade);
    }

    private static void renderPlantPrimevalGrove(VertexConsumer vc, Matrix4f mat, VfxLifecycleManager.ActiveVfxInstance fx, float age, float p, float lod) {
        int segs = VfxPerformanceConfig.scaledSegments(24, lod);
        float r = fx.radius();
        float fade = p > 0.82f ? (1.0f - p) / 0.18f : 1.0f;
        // Towering glowing ancient world-tree trunk + emerald-gold canopy rings
        float growth = Math.min(1.0f, p * 2.5f);
        VfxRenderUtils.drawVerticalPillar(vc, mat, 0.0f, 9.5f * growth, 1.4f, 0.75f, 12, 90, 155, 65, 0.9f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 8.5f * growth, 1.0f, r * 0.65f, segs, 145, 255, 110, 0.8f * fade);
        VfxRenderUtils.drawHorizontalRing(vc, mat, 0.2f, r - 0.4f, r, segs, 95, 235, 115, 0.7f * fade);
    }
}
