package com.arcanaworld.client.vfx;

import com.arcanaworld.client.vfx.core.VfxRenderUtils;
import com.arcanaworld.network.BossTelegraphS2CPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Ground warning decals for boss attacks ({@code s2c_boss_telegraph_decal}).
 *
 * <p>Renders CIRCLE / CONE / LINE_BOX outlines that scale with the server-provided
 * dimensions and stay readable independently of the particle LOD budget. This is a
 * contract-level renderer; per-boss authored decal textures arrive in Phase 4.</p>
 */
public final class BossTelegraphRenderer {

    private static final List<Telegraph> ACTIVE = new ArrayList<>();

    private BossTelegraphRenderer() {}

    public static void accept(BossTelegraphS2CPayload payload, long worldTick) {
        if (payload == null || payload.warnTicks() <= 0) {
            return;
        }
        ACTIVE.removeIf(t -> t.bossId == payload.bossId() && t.pos.squaredDistanceTo(payload.pos()) < 0.01);
        ACTIVE.add(new Telegraph(payload.bossId(), payload.shapeType(), payload.pos(),
                payload.yaw(), payload.width(), payload.length(), worldTick, payload.warnTicks()));
    }

    public static void clear() {
        ACTIVE.clear();
    }

    public static void render(WorldRenderContext context) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) {
            return;
        }

        long now = client.world.getTime();
        float tickDelta = context.tickCounter().getTickDelta(false);
        Vec3d camera = context.camera().getPos();
        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLightning());

        Iterator<Telegraph> iterator = ACTIVE.iterator();
        while (iterator.hasNext()) {
            Telegraph telegraph = iterator.next();
            float age = (now - telegraph.startTick) + tickDelta;
            if (age < 0) {
                continue;
            }
            if (age > telegraph.warnTicks + 4) {
                iterator.remove();
                continue;
            }
            float alpha = 0.35f + 0.25f * (float) Math.sin(age * 0.6);
            if (age > telegraph.warnTicks) {
                alpha *= Math.max(0.0f, 1.0f - (age - telegraph.warnTicks) / 4.0f);
            }

            matrices.push();
            matrices.translate(telegraph.pos.x - camera.x, telegraph.pos.y - camera.y, telegraph.pos.z - camera.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();
            draw(vc, mat, telegraph, alpha);
            matrices.pop();
        }
    }

    private static void draw(VertexConsumer vc, Matrix4f mat, Telegraph t, float alpha) {
        Vec3d forward = new Vec3d(-Math.sin(t.yaw), 0, Math.cos(t.yaw));
        Vec3d right = new Vec3d(Math.cos(t.yaw), 0, Math.sin(t.yaw));

        switch (t.shapeType) {
            case BossTelegraphS2CPayload.SHAPE_CONE -> {
                float halfWidth = Math.max(0.4f, t.width * 0.5f);
                Vec3d center = forward.multiply(t.length);
                VfxRenderUtils.drawBeamRibbon(vc, mat, Vec3d.ZERO, center, right, 0.08f, halfWidth,
                        255, 70, 70, alpha);
                VfxRenderUtils.drawBeamRibbon(vc, mat, Vec3d.ZERO, center.add(right.multiply(halfWidth)),
                        forward, 0.08f, 0.08f, 255, 120, 120, alpha);
                VfxRenderUtils.drawBeamRibbon(vc, mat, Vec3d.ZERO, center.subtract(right.multiply(halfWidth)),
                        forward, 0.08f, 0.08f, 255, 120, 120, alpha);
            }
            case BossTelegraphS2CPayload.SHAPE_LINE_BOX -> {
                Vec3d end = forward.multiply(t.length);
                VfxRenderUtils.drawBeamRibbon(vc, mat, Vec3d.ZERO, end, right,
                        Math.max(0.15f, t.width * 0.5f), Math.max(0.15f, t.width * 0.5f),
                        190, 80, 255, alpha);
            }
            default -> {
                float radius = Math.max(0.5f, t.width);
                VfxRenderUtils.drawHorizontalRing(vc, mat, 0.06f, radius * 0.82f, radius,
                        48, 255, 55, 55, alpha);
                VfxRenderUtils.drawHorizontalRing(vc, mat, 0.07f, Math.max(0.1f, radius - 0.12f), radius - 0.08f,
                        48, 255, 160, 160, alpha * 0.7f);
            }
        }
    }

    private record Telegraph(int bossId, byte shapeType, Vec3d pos, float yaw,
                             float width, float length, long startTick, int warnTicks) {}
}
