package com.arcanaworld.client.vfx;

import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Multi-Layered 3D Procedural Cinematic VFX Renderer for the 15 Canonical Magic Schools.
 *
 * Follows the 4-tier Arcana World VFX hierarchy:
 * - Tier 1 (Ultimates): 4-stage 3D sequence (Telegraph Ring -> Signature 3D Structure -> Horizontal Torus Shockwave -> Aftermath).
 * - Tier 2 (Normal Skills): Fast 2-beat 3D directional arc / impact wave with clean dissolve.
 * - Automatic FPS-aware detail scaling (< 45 FPS reduces segment density by 50%).
 */
public final class UniversalCinematicVfxRenderer {

    private record ActiveEffect(
            String school,
            String stage,
            Vec3d origin,
            Vec3d dir,
            float radius,
            long startTick,
            int durationTicks
    ) {}

    private static final List<ActiveEffect> EFFECTS = new CopyOnWriteArrayList<>();
    private static final int MAX_CONCURRENT_EFFECTS = 24;

    private UniversalCinematicVfxRenderer() {}

    /** Clears fallback effects on resource reload, disconnect, or world replacement. */
    public static void clear() {
        EFFECTS.clear();
    }

    public static void accept(FireVfxPayload payload, long worldTick) {
        if (payload == null) return;
        ArcanaSkill skill = SkillRegistry.get(payload.skillId());
        if (skill == null || skill.isFire() || skill.isWater()) return;

        while (EFFECTS.size() >= MAX_CONCURRENT_EFFECTS) {
            EFFECTS.remove(0);
        }
        EFFECTS.add(new ActiveEffect(
                skill.schoolId().getPath(),
                payload.phase() == null ? "impact" : payload.phase(),
                payload.position(),
                payload.direction().lengthSquared() > 1e-4 ? payload.direction().normalize() : new Vec3d(0, 0, 1),
                Math.max(1.5f, payload.radius()),
                worldTick,
                Math.max(12, payload.durationTicks())
        ));
    }

    public static void render(WorldRenderContext context) {
        if (EFFECTS.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        long now = client.world.getTime();
        float tickDelta = context.tickCounter().getTickDelta(false);
        Vec3d cam = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        boolean lowFps = client.getCurrentFps() > 0 && client.getCurrentFps() < 45;
        int ringSegments = lowFps ? 16 : 32;

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLightning());

        Iterator<ActiveEffect> it = EFFECTS.iterator();
        while (it.hasNext()) {
            ActiveEffect fx = it.next();
            float age = (now - fx.startTick) + tickDelta;
            if (age < 0) continue;
            if (age >= fx.durationTicks) {
                EFFECTS.remove(fx);
                continue;
            }
            float progress = Math.min(1.0f, age / fx.durationTicks);
            int[] palette = schoolPalette(fx.school);

            matrices.push();
            matrices.translate(fx.origin.x - cam.x, fx.origin.y - cam.y, fx.origin.z - cam.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();

            if ("ultimate".equals(fx.stage)) {
                renderCinematicUltimate(vc, mat, fx, progress, age, ringSegments, palette);
            } else {
                renderSnappyNormalSkill(vc, mat, fx, progress, ringSegments, palette);
            }

            matrices.pop();
        }
    }

    private static void renderCinematicUltimate(VertexConsumer vc, Matrix4f mat, ActiveEffect fx,
                                                float p, float age, int segs, int[] pal) {
        float r = fx.radius;
        float fade = p > 0.80f ? (1.0f - (p - 0.80f) / 0.20f) : 1.0f;

        // 1. Ground Telegraph & Containment Ring (always readable)
        float ringR = r * Math.min(1.0f, p * 3.5f);
        drawHorizontalRing(vc, mat, 0.12f, ringR - 0.35f, ringR, segs, pal[0], pal[1], pal[2], 0.65f * fade);
        drawHorizontalRing(vc, mat, 0.16f, ringR * 0.65f, ringR * 0.65f + 0.18f, segs, pal[3], pal[4], pal[5], 0.5f * fade);

        // 2. Signature 3D Geometry per School Archetype
        if ("gravity".equals(fx.school) || "chaos".equals(fx.school)) {
            // Singularity Core + 2 Counter-Rotating Tilted Accretion Discs
            float coreScale = p < 0.55f ? (0.4f + p * 2.2f) : (p < 0.63f ? 0.25f : 1.8f * fade);
            drawVerticalPillar(vc, mat, 3.0f, coreScale, coreScale * 0.7f, 12, pal[0], pal[1], pal[2], 0.85f * fade);
            drawTiltedRing(vc, mat, 3.0f, r * 0.45f, r * 0.62f, 0.48f, age * 0.18f, segs, pal[3], pal[4], pal[5], 0.80f * fade);
            drawTiltedRing(vc, mat, 3.0f, r * 0.30f, r * 0.42f, -0.26f, -age * 0.24f, segs, pal[0], pal[1], pal[2], 0.75f * fade);
        } else if ("spatial".equals(fx.school) || "shadow".equals(fx.school) || "blood".equals(fx.school)) {
            // Vertical Reality Rift / Towering Cleave Blade
            float riftH = 7.0f * Math.min(1.0f, p * 2.5f);
            drawVerticalSlashRibbon(vc, mat, riftH, r * 0.85f, pal[0], pal[1], pal[2], 0.85f * fade);
            drawVerticalSlashRibbon(vc, mat, riftH * 0.7f, r * 0.55f, pal[3], pal[4], pal[5], 0.75f * fade);
        } else {
            // Orbital Skyfall Pillar + Elevated Halo Rings (Lightning, Light, Ice, Chrono, Earth, Wind, Metal, Sound, Plant, Poison)
            float pillarR = (r * 0.28f) * (p < 0.6f ? 1.0f : (1.0f - (p - 0.6f) * 1.6f));
            if (pillarR > 0.08f) {
                drawVerticalPillar(vc, mat, 0.0f, 16.0f, pillarR, 14, pal[0], pal[1], pal[2], 0.75f * fade);
                drawHorizontalRing(vc, mat, 4.5f + p * 3.0f, pillarR * 1.4f, pillarR * 1.8f, segs, pal[3], pal[4], pal[5], 0.7f * fade);
            }
        }

        // 3. Climax Expanding Horizontal Shockwave (starts at p >= 0.55)
        if (p >= 0.55f) {
            float waveP = (p - 0.55f) / 0.45f;
            float waveR = 0.8f + (r * 1.15f) * waveP;
            float waveAlpha = (1.0f - waveP) * 0.90f;
            drawHorizontalRing(vc, mat, 0.45f, Math.max(0.1f, waveR - 0.9f), waveR, segs, pal[3], pal[4], pal[5], waveAlpha);
            drawHorizontalRing(vc, mat, 1.10f, Math.max(0.1f, waveR * 0.85f - 0.5f), waveR * 0.85f, segs, pal[0], pal[1], pal[2], waveAlpha * 0.7f);
        }
    }

    private static void renderSnappyNormalSkill(VertexConsumer vc, Matrix4f mat, ActiveEffect fx,
                                                float p, int segs, int[] pal) {
        float fade = 1.0f - p;
        float sweepR = Math.max(0.6f, fx.radius * (0.35f + 0.65f * p));
        // Clean 2-beat impact ring + short vertical flare
        drawHorizontalRing(vc, mat, 0.25f, Math.max(0.1f, sweepR - 0.45f), sweepR, segs, pal[0], pal[1], pal[2], 0.80f * fade);
        drawHorizontalRing(vc, mat, 0.75f, Math.max(0.1f, sweepR * 0.6f - 0.25f), sweepR * 0.6f, segs, pal[3], pal[4], pal[5], 0.65f * fade);
        if (p < 0.65f) {
            drawVerticalPillar(vc, mat, 0.0f, 2.8f * (1.0f - p), Math.max(0.15f, fx.radius * 0.18f), 10, pal[3], pal[4], pal[5], 0.65f * fade);
        }
    }

    private static void drawHorizontalRing(VertexConsumer vc, Matrix4f mat, float y, float innerR, float outerR,
                                           int segs, int r, int g, int b, float alpha) {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        if (a <= 2) return;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (2.0 * Math.PI * i / segs);
            float a1 = (float) (2.0 * Math.PI * (i + 1) / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

            vc.vertex(mat, c0 * innerR, y, s0 * innerR).color(r, g, b, a);
            vc.vertex(mat, c0 * outerR, y, s0 * outerR).color(r, g, b, a);
            vc.vertex(mat, c1 * outerR, y, s1 * outerR).color(r, g, b, a);
            vc.vertex(mat, c1 * innerR, y, s1 * innerR).color(r, g, b, a);
        }
    }

    private static void drawTiltedRing(VertexConsumer vc, Matrix4f mat, float centerY, float innerR, float outerR,
                                       float tiltRad, float spinRad, int segs, int r, int g, int b, float alpha) {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        if (a <= 2) return;
        float cosT = (float) Math.cos(tiltRad);
        float sinT = (float) Math.sin(tiltRad);
        for (int i = 0; i < segs; i++) {
            float ang0 = spinRad + (float) (2.0 * Math.PI * i / segs);
            float ang1 = spinRad + (float) (2.0 * Math.PI * (i + 1) / segs);

            float x0i = (float) Math.cos(ang0) * innerR, z0i = (float) Math.sin(ang0) * innerR;
            float x0o = (float) Math.cos(ang0) * outerR, z0o = (float) Math.sin(ang0) * outerR;
            float x1i = (float) Math.cos(ang1) * innerR, z1i = (float) Math.sin(ang1) * innerR;
            float x1o = (float) Math.cos(ang1) * outerR, z1o = (float) Math.sin(ang1) * outerR;

            vc.vertex(mat, x0i, centerY + z0i * sinT, z0i * cosT).color(r, g, b, a);
            vc.vertex(mat, x0o, centerY + z0o * sinT, z0o * cosT).color(r, g, b, a);
            vc.vertex(mat, x1o, centerY + z1o * sinT, z1o * cosT).color(r, g, b, a);
            vc.vertex(mat, x1i, centerY + z1i * sinT, z1i * cosT).color(r, g, b, a);
        }
    }

    private static void drawVerticalPillar(VertexConsumer vc, Matrix4f mat, float baseY, float height, float radius,
                                           int segs, int r, int g, int b, float alpha) {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        if (a <= 2) return;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (2.0 * Math.PI * i / segs);
            float a1 = (float) (2.0 * Math.PI * (i + 1) / segs);
            float x0 = (float) Math.cos(a0) * radius, z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, z1 = (float) Math.sin(a1) * radius;

            vc.vertex(mat, x0, baseY, z0).color(r, g, b, a);
            vc.vertex(mat, x0, baseY + height, z0).color(r, g, b, a / 2);
            vc.vertex(mat, x1, baseY + height, z1).color(r, g, b, a / 2);
            vc.vertex(mat, x1, baseY, z1).color(r, g, b, a);
        }
    }

    private static void drawVerticalSlashRibbon(VertexConsumer vc, Matrix4f mat, float height, float halfLen,
                                                int r, int g, int b, float alpha) {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        if (a <= 2) return;
        vc.vertex(mat, -halfLen, 0.2f, 0).color(r, g, b, a);
        vc.vertex(mat, -halfLen * 0.7f, height, 0).color(r, g, b, a / 2);
        vc.vertex(mat, halfLen * 0.7f, height, 0).color(r, g, b, a / 2);
        vc.vertex(mat, halfLen, 0.2f, 0).color(r, g, b, a);
    }

    /** Returns {R1, G1, B1, R2, G2, B2} primary & accent emissive colors per canonical school. */
    private static int[] schoolPalette(String school) {
        return switch (school) {
            case "earth" -> new int[]{185, 130, 65, 235, 195, 110};
            case "wind" -> new int[]{130, 245, 210, 215, 255, 245};
            case "plant" -> new int[]{65, 215, 95, 165, 255, 130};
            case "lightning" -> new int[]{75, 210, 255, 245, 240, 140};
            case "ice" -> new int[]{110, 215, 255, 225, 248, 255};
            case "metal" -> new int[]{190, 205, 225, 255, 220, 130};
            case "poison" -> new int[]{115, 245, 55, 170, 95, 235};
            case "light" -> new int[]{255, 230, 125, 255, 255, 220};
            case "shadow" -> new int[]{85, 35, 135, 185, 70, 235};
            case "sound" -> new int[]{95, 190, 255, 235, 145, 255};
            case "blood" -> new int[]{195, 20, 35, 255, 85, 95};
            case "gravity" -> new int[]{115, 45, 195, 185, 85, 255};
            case "spatial" -> new int[]{75, 145, 255, 205, 125, 255};
            case "chrono" -> new int[]{245, 200, 85, 85, 235, 225};
            case "chaos" -> new int[]{225, 45, 145, 125, 55, 245};
            default -> new int[]{100, 200, 255, 255, 255, 255};
        };
    }
}
