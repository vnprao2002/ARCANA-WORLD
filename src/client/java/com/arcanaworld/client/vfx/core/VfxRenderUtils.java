package com.arcanaworld.client.vfx.core;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Reusable Procedural 3D Geometry Primitives for Arcana World Cinematic VFX.
 *
 * Shared infrastructure ONLY — individual skills compose unique silhouettes, timings,
 * motions, and materials from these primitives rather than sharing a single template.
 */
public final class VfxRenderUtils {

    private VfxRenderUtils() {}

    /** Draws a curved 3D directional slash arc oriented along forward/right vectors. */
    public static void drawSlashArc(VertexConsumer vc, Matrix4f mat,
                                    Vec3d forward, Vec3d right, Vec3d up,
                                    float radius, float width, float startAngleRad, float endAngleRad,
                                    float tiltRad, int segments,
                                    int rCore, int gCore, int bCore,
                                    int rEdge, int gEdge, int bEdge, float alpha) {
        int aCore = clampAlpha(alpha);
        int aEdge = clampAlpha(alpha * 0.45f);
        if (aCore <= 2) return;

        float cosT = (float) Math.cos(tiltRad);
        float sinT = (float) Math.sin(tiltRad);

        for (int i = 0; i < segments; i++) {
            float t0 = (float) i / segments;
            float t1 = (float) (i + 1) / segments;
            float ang0 = startAngleRad + (endAngleRad - startAngleRad) * t0;
            float ang1 = startAngleRad + (endAngleRad - startAngleRad) * t1;

            // Taper width at both ends of the slash crescent
            float taper0 = (float) Math.sin(t0 * Math.PI);
            float taper1 = (float) Math.sin(t1 * Math.PI);
            float w0 = width * (0.25f + 0.75f * taper0);
            float w1 = width * (0.25f + 0.75f * taper1);

            Vec3d p0o = arcPoint(forward, right, up, radius, ang0, cosT, sinT);
            Vec3d p0i = arcPoint(forward, right, up, Math.max(0.1f, radius - w0), ang0, cosT, sinT);
            Vec3d p1o = arcPoint(forward, right, up, radius, ang1, cosT, sinT);
            Vec3d p1i = arcPoint(forward, right, up, Math.max(0.1f, radius - w1), ang1, cosT, sinT);

            vc.vertex(mat, (float) p0i.x, (float) p0i.y, (float) p0i.z).color(rEdge, gEdge, bEdge, aEdge);
            vc.vertex(mat, (float) p0o.x, (float) p0o.y, (float) p0o.z).color(rCore, gCore, bCore, aCore);
            vc.vertex(mat, (float) p1o.x, (float) p1o.y, (float) p1o.z).color(rCore, gCore, bCore, aCore);
            vc.vertex(mat, (float) p1i.x, (float) p1i.y, (float) p1i.z).color(rEdge, gEdge, bEdge, aEdge);
        }
    }

    private static Vec3d arcPoint(Vec3d forward, Vec3d right, Vec3d up, float r, float ang, float cosT, float sinT) {
        double lx = Math.sin(ang) * r;
        double lz = Math.cos(ang) * r;
        double ly = lx * sinT;
        double rx = lx * cosT;
        return forward.multiply(lz).add(right.multiply(rx)).add(up.multiply(ly));
    }

    /** Draws a flat or tilted horizontal shockwave ring. */
    public static void drawHorizontalRing(VertexConsumer vc, Matrix4f mat, float y, float innerR, float outerR,
                                          int segs, int r, int g, int b, float alpha) {
        int a = clampAlpha(alpha);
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

    /** Draws a tilted rotating ring (accretion disc / orbital halo). */
    public static void drawTiltedRing(VertexConsumer vc, Matrix4f mat, float centerY, float innerR, float outerR,
                                      float tiltRad, float spinRad, int segs, int r, int g, int b, float alpha) {
        int a = clampAlpha(alpha);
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

    /** Draws a vertical pillar or tapered cylinder. */
    public static void drawVerticalPillar(VertexConsumer vc, Matrix4f mat, float baseY, float height,
                                          float bottomRadius, float topRadius, int segs,
                                          int r, int g, int b, float alpha) {
        int a = clampAlpha(alpha);
        int aTop = clampAlpha(alpha * 0.5f);
        if (a <= 2) return;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (2.0 * Math.PI * i / segs);
            float a1 = (float) (2.0 * Math.PI * (i + 1) / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

            vc.vertex(mat, c0 * bottomRadius, baseY, s0 * bottomRadius).color(r, g, b, a);
            vc.vertex(mat, c0 * topRadius, baseY + height, s0 * topRadius).color(r, g, b, aTop);
            vc.vertex(mat, c1 * topRadius, baseY + height, s1 * topRadius).color(r, g, b, aTop);
            vc.vertex(mat, c1 * bottomRadius, baseY, s1 * bottomRadius).color(r, g, b, a);
        }
    }

    /** Draws a volumetric beam or blade ribbon between local start and end points. */
    public static void drawBeamRibbon(VertexConsumer vc, Matrix4f mat, Vec3d start, Vec3d end,
                                      Vec3d sideVec, float halfWidthStart, float halfWidthEnd,
                                      int r, int g, int b, float alpha) {
        int a = clampAlpha(alpha);
        if (a <= 2) return;
        Vec3d sL = start.subtract(sideVec.multiply(halfWidthStart));
        Vec3d sR = start.add(sideVec.multiply(halfWidthStart));
        Vec3d eR = end.add(sideVec.multiply(halfWidthEnd));
        Vec3d eL = end.subtract(sideVec.multiply(halfWidthEnd));

        vc.vertex(mat, (float) sL.x, (float) sL.y, (float) sL.z).color(r, g, b, a);
        vc.vertex(mat, (float) sR.x, (float) sR.y, (float) sR.z).color(r, g, b, a);
        vc.vertex(mat, (float) eR.x, (float) eR.y, (float) eR.z).color(r, g, b, a);
        vc.vertex(mat, (float) eL.x, (float) eL.y, (float) eL.z).color(r, g, b, a);
    }

    /** Draws a crisp 3D oriented prism/shard (for blades, needles, crystals, meteor chunks). */
    public static void drawOrientedPrism(VertexConsumer vc, Matrix4f mat, Vec3d center,
                                         Vec3d forward, Vec3d right, Vec3d up,
                                         float halfLen, float halfWidth, float halfHeight,
                                         int r, int g, int b, float alpha) {
        int a = clampAlpha(alpha);
        if (a <= 2) return;
        Vec3d tip = center.add(forward.multiply(halfLen));
        Vec3d tail = center.subtract(forward.multiply(halfLen));
        Vec3d pR = center.add(right.multiply(halfWidth));
        Vec3d pL = center.subtract(right.multiply(halfWidth));
        Vec3d pU = center.add(up.multiply(halfHeight));
        Vec3d pD = center.subtract(up.multiply(halfHeight));

        // Upper two faces
        quad(vc, mat, tail, pU, tip, pR, r, g, b, a);
        quad(vc, mat, tail, pL, tip, pU, r, g, b, a);
        // Lower two faces
        quad(vc, mat, tail, pR, tip, pD, r, g, b, a);
        quad(vc, mat, tail, pD, tip, pL, r, g, b, a);
    }

    private static void quad(VertexConsumer vc, Matrix4f mat, Vec3d a, Vec3d b, Vec3d c, Vec3d d,
                             int r, int g, int bl, int al) {
        vc.vertex(mat, (float) a.x, (float) a.y, (float) a.z).color(r, g, bl, al);
        vc.vertex(mat, (float) b.x, (float) b.y, (float) b.z).color(r, g, bl, al);
        vc.vertex(mat, (float) c.x, (float) c.y, (float) c.z).color(r, g, bl, al);
        vc.vertex(mat, (float) d.x, (float) d.y, (float) d.z).color(r, g, bl, al);
    }

    public static int clampAlpha(float alpha) {
        return Math.max(0, Math.min(255, (int) (alpha * 255.0f)));
    }

    // --- OPT-P3 Easing Curves & Weapon Slash Ribbon Trail ---

    public static float clamp01(float t) {
        return Math.max(0.0f, Math.min(1.0f, t));
    }

    public static float easeOutCubic(float t) {
        float u = 1.0f - clamp01(t);
        return 1.0f - u * u * u;
    }

    public static float easeInBack(float t) {
        float x = clamp01(t);
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        return c3 * x * x * x - c1 * x * x;
    }

    public static float easeOutExpo(float t) {
        float x = clamp01(t);
        return x >= 1.0f ? 1.0f : 1.0f - (float) Math.pow(2.0, -10.0 * x);
    }

    public static float easeInOutSine(float t) {
        float x = clamp01(t);
        return (float) (-(Math.cos(Math.PI * x) - 1.0) / 2.0);
    }

    /**
     * Renders an eased 3D weapon slash ribbon trail matching the archetype's reach and sweep angle.
     */
    public static void drawSlashRibbonTrail(VertexConsumer vc, Matrix4f mat,
                                            Vec3d forward, Vec3d right, Vec3d up,
                                            float reachMeters, float sweepAngleRad, float progress,
                                            int r, int g, int b) {
        float eased = easeOutExpo(progress);
        float alpha = 1.0f - easeOutCubic(progress);
        if (alpha <= 0.02f) {
            return;
        }
        float halfSweep = sweepAngleRad * 0.5f;
        float currentEnd = -halfSweep + sweepAngleRad * eased;
        drawSlashArc(vc, mat, forward, right, up,
                reachMeters, Math.max(0.35f, reachMeters * 0.25f),
                -halfSweep, currentEnd, 0.22f, 14,
                r, g, b, Math.min(255, r + 40), Math.min(255, g + 40), Math.min(255, b + 40), alpha);
    }
}
