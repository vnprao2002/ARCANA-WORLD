package com.arcanaworld.client.vfx;

import com.arcanaworld.client.input.SkillInputHandler;
import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Water-only visual renderer.  Water events deliberately do not enter the Fire
 * renderer: their cast language is flowing ribbons, targeted currents and blue
 * formations, never the amber Fire circle fallback.
 */
public final class WaterClientVfxRenderer {
    private static final Identifier FORMATION = Identifier.of("arcanaworld", "textures/vfx/water/water_formation_runes.png");
    private static final Identifier RIBBON = Identifier.of("arcanaworld", "textures/vfx/water/water_ribbon.png");
    /*
     * AFTER_ENTITIES runs after Minecraft may have flushed its shared provider.
     * Water therefore owns two persistent layer buffers and explicitly flushes
     * them, rather than writing to a closed context buffer.
     */
    private static final BufferAllocator VFX_ALLOCATOR = new BufferAllocator(1 << 18);
    private static final VertexConsumerProvider.Immediate VFX_CONSUMERS = createConsumers(VFX_ALLOCATOR);
    private static final List<Event> EVENTS = new CopyOnWriteArrayList<>();
    private static Object renderedWorld;

    private WaterClientVfxRenderer() {}

    /** Clears buffered events before client resources or the observed world are replaced. */
    public static void clear() {
        EVENTS.clear();
        renderedWorld = null;
    }

    public static void accept(FireVfxPayload payload, long now) {
        ArcanaSkill skill = SkillRegistry.get(payload.skillId());
        if (skill == null || !skill.isWater()) return;
        if (payload.phase().startsWith("projectile")) {
            EVENTS.removeIf(event -> event.payload.instanceId() == payload.instanceId()
                    && event.payload.skillId().equals(payload.skillId())
                    && event.payload.phase().startsWith("projectile"));
        }
        EVENTS.add(new Event(payload, now, now + Math.max(4, payload.durationTicks())));
        if (EVENTS.size() > 192) EVENTS.remove(0);
    }

    public static void render(WorldRenderContext context) {
        if (context.world() == null || context.matrixStack() == null) return;
        long now = context.world().getTime();
        if (renderedWorld != context.world()) {
            EVENTS.clear();
            renderedWorld = context.world();
        }
        EVENTS.removeIf(event -> event.expiresAt < now);
        MinecraftClient client = MinecraftClient.getInstance();
        ArcanaSkill preview = SkillInputHandler.activePreviewSkill();
        boolean hasWaterPreview = preview != null && preview.isWater();
        if (EVENTS.isEmpty() && !hasWaterPreview) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider.Immediate consumers = VFX_CONSUMERS;
        Vec3d camera = context.camera().getPos();
        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        try {
            if (hasWaterPreview && client.player != null) drawPreview(client, matrices, consumers, preview, now);
            for (Event event : EVENTS) {
                if (camera.squaredDistanceTo(event.payload.position()) <= 160.0 * 160.0) {
                    drawEvent(matrices, consumers, event, now);
                }
            }
        } finally {
            consumers.draw();
            matrices.pop();
        }
    }

    private static void drawPreview(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider consumers,
                                    ArcanaSkill skill, long now) {
        SkillTuning tuning = SkillRegistry.tuning(skill);
        Vec3d player = client.player.getLerpedPos(client.getRenderTickCounter().getTickDelta(true));
        Vec3d look = client.player.getRotationVec(client.getRenderTickCounter().getTickDelta(true));
        Vec3d flat = horizontal(look);
        VertexConsumer formation = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(FORMATION));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(RIBBON));
        String key = skill.behaviorKey();
        float pulse = 0.62f + 0.16f * (float) Math.sin(now * 0.22f);

        if (CastTargetContext.isGroundTargetedSkill(skill)) {
            Vec3d target = SkillInputHandler.computeClientGroundTarget(client, skill, player, flat);
            if (target != null) {
                float radius = Math.max(1.0f, tuning.radius());
                drawGroundDecal(formation, matrices, target.add(0, 0.035, 0), radius, now * 0.035f, 0xFF36E5FF, pulse);
                if ("water_barrier_wall".equals(key)) drawWallPreview(ribbon, matrices, target, flat, tuning.width(), tuning.height());
            }
            return;
        }

        if (key.equals("water_dash_slipstream") || key.equals("water_decoy_dash")) {
            double distance = Math.max(2.0, tuning.castRange());
            Vec3d end = player.add(flat.multiply(distance));
            drawRibbon(ribbon, matrices, player.add(0, 0.16, 0), end.add(0, 0.16, 0), 0.62f, 0xFF2DDFFF, pulse);
            drawGroundDecal(formation, matrices, end.add(0, 0.035, 0), 0.8f, now * -0.06f, 0xFFB8F8FF, pulse);
            return;
        }

        // Directional non-projectiles preview the actual corridor/cone ahead, never below the caster.
        double range = Math.max(3.0, tuning.castRange());
        for (int lane = -2; lane <= 2; lane++) {
            Vec3d side = new Vec3d(-flat.z, 0, flat.x).multiply(lane * 0.28);
            drawRibbon(ribbon, matrices, player.add(0, 1.15, 0).add(side),
                    player.add(flat.multiply(range)).add(0, 0.45, 0).add(side.multiply(1.5)),
                    0.12f, 0xFF65EFFF, 0.45f * pulse);
        }
    }

    private static void drawEvent(MatrixStack matrices, VertexConsumerProvider consumers, Event event, long now) {
        FireVfxPayload payload = event.payload;
        ArcanaSkill skill = SkillRegistry.get(payload.skillId());
        if (skill == null) return;
        String key = skill.behaviorKey();
        String phase = payload.phase();
        float age = now - event.startTick;
        float fade = MathHelper.clamp((event.expiresAt - now) / 8.0f, 0.0f, 1.0f);
        Vec3d center = payload.position();
        Vec3d dir = payload.direction().lengthSquared() < 1.0E-4 ? new Vec3d(0, 0, 1) : payload.direction().normalize();
        VertexConsumer formation = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(FORMATION));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(RIBBON));

        if (phase.startsWith("projectile") || key.equals("water_crescent_wave") || key.equals("water_dragon_trajectory")) {
            // Projectile trail begins at the hand-origin packet and is aligned to look direction.
            drawRibbon(ribbon, matrices, center.subtract(dir.multiply(1.45)), center.add(dir.multiply(0.45)),
                    Math.max(0.14f, payload.radius() * 0.11f), 0xFF80F6FF, fade);
            drawGroundDecal(formation, matrices, center.add(0, -0.82, 0), Math.max(0.28f, payload.radius() * 0.14f),
                    age * 0.12f, 0xFF2DDFFF, fade * 0.72f);
            return;
        }
        if (key.equals("water_dash_slipstream") || key.equals("water_decoy_dash")) {
            if (phase.equals("dash_start")) drawGroundDecal(formation, matrices, center.add(0, 0.035, 0), 0.72f, age * 0.1f, 0xFF4CEBFF, fade);
            else drawRibbon(ribbon, matrices, center.subtract(dir.multiply(1.8)).add(0, 0.25, 0), center.add(0, 0.25, 0), 0.75f, 0xFFB7FAFF, fade);
            return;
        }
        if (key.equals("water_barrier_wall")) {
            drawWallPreview(ribbon, matrices, center, horizontal(dir), Math.max(3f, payload.radius()), 3.2f);
            return;
        }

        float radius = Math.max(0.75f, payload.radius());
        drawGroundDecal(formation, matrices, center.add(0, 0.035, 0), radius, age * 0.045f, 0xFF39DFFF, fade * 0.78f);
        if (key.equals("water_maelstrom_cage") || key.equals("water_whirlpool_zone")) {
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI * 2.0 / 6.0 + age * 0.11;
                Vec3d start = center.add(Math.cos(a) * radius, 0.16, Math.sin(a) * radius);
                drawRibbon(ribbon, matrices, start, center.add(0, 1.35, 0), 0.2f, 0xFF8CF8FF, fade * 0.72f);
            }
        } else if (phase.equals("impact")) {
            drawGroundDecal(formation, matrices, center.add(0, 0.055, 0), radius * (0.45f + Math.min(1, age / 10f)),
                    -age * 0.09f, 0xFFD5FBFF, fade);
        }
    }

    private static void drawWallPreview(VertexConsumer buffer, MatrixStack matrices, Vec3d center, Vec3d forward, float width, float height) {
        Vec3d side = new Vec3d(-forward.z, 0, forward.x).multiply(Math.max(2.0f, width) * 0.5);
        for (int i = -3; i <= 3; i++) {
            Vec3d base = center.add(side.multiply(i / 3.0));
            drawRibbon(buffer, matrices, base.add(0, 0.05, 0), base.add(0, Math.max(2.2f, height), 0), 0.16f, 0xFF9CF8FF, 0.62f);
        }
    }

    private static Vec3d horizontal(Vec3d direction) {
        Vec3d result = new Vec3d(direction.x, 0, direction.z);
        return result.lengthSquared() < 1.0E-4 ? new Vec3d(0, 0, 1) : result.normalize();
    }

    private static void drawGroundDecal(VertexConsumer buffer, MatrixStack matrices, Vec3d center, float radius,
                                        float rotation, int color, float alpha) {
        float c = (float) Math.cos(rotation) * radius;
        float s = (float) Math.sin(rotation) * radius;
        vertex(buffer, matrices.peek(), (float) center.x - c - s, (float) center.y, (float) center.z - s + c, 0, 0, color, alpha);
        vertex(buffer, matrices.peek(), (float) center.x + c - s, (float) center.y, (float) center.z + s + c, 1, 0, color, alpha);
        vertex(buffer, matrices.peek(), (float) center.x + c + s, (float) center.y, (float) center.z + s - c, 1, 1, color, alpha);
        vertex(buffer, matrices.peek(), (float) center.x - c + s, (float) center.y, (float) center.z - s - c, 0, 1, color, alpha);
    }

    /** A vertical, direction-aligned water sheet used for projectile and dash trajectories. */
    private static void drawRibbon(VertexConsumer buffer, MatrixStack matrices, Vec3d from, Vec3d to,
                                   float width, int color, float alpha) {
        Vec3d forward = horizontal(to.subtract(from));
        Vec3d side = new Vec3d(-forward.z, 0, forward.x).multiply(width);
        MatrixStack.Entry entry = matrices.peek();
        vertex(buffer, entry, (float) (from.x - side.x), (float) (from.y - width), (float) (from.z - side.z), 0, 1, color, alpha);
        vertex(buffer, entry, (float) (from.x + side.x), (float) (from.y + width), (float) (from.z + side.z), 1, 1, color, alpha);
        vertex(buffer, entry, (float) (to.x + side.x), (float) (to.y + width), (float) (to.z + side.z), 1, 0, color, alpha);
        vertex(buffer, entry, (float) (to.x - side.x), (float) (to.y - width), (float) (to.z - side.z), 0, 0, color, alpha);
    }

    private static void vertex(VertexConsumer buffer, MatrixStack.Entry entry, float x, float y, float z,
                               float u, float v, int color, float alpha) {
        buffer.vertex(entry, x, y, z)
                .color((color >>> 16) & 255, (color >>> 8) & 255, color & 255, Math.round(alpha * 255))
                .texture(u, v).overlay(OverlayTexture.DEFAULT_UV)
                .light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(entry, 0, 1, 0);
    }

    private static VertexConsumerProvider.Immediate createConsumers(BufferAllocator allocator) {
        LinkedHashMap<RenderLayer, BufferAllocator> fixedBuffers = new LinkedHashMap<>();
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(FORMATION), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(RIBBON), new BufferAllocator(1 << 16));
        return VertexConsumerProvider.immediate(fixedBuffers, allocator);
    }

    private record Event(FireVfxPayload payload, long startTick, long expiresAt) {}
}
