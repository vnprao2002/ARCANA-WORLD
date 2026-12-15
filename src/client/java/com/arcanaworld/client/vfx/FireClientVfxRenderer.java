package com.arcanaworld.client.vfx;

import com.arcanaworld.client.input.SkillInputHandler;
import com.arcanaworld.client.vfx.core.VfxLifecycleManager;
import com.arcanaworld.client.vfx.core.VfxPerformanceConfig;
import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import com.arcanaworld.vfx.VfxParticleBudget;
import com.arcanaworld.vfx.VfxSkillClass;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Premium stylized Minecraft fantasy VFX renderer for all 24 Arcana World Fire skills.
 * Features textured meshes, ground decals, billboard sprites, multi-layered formations,
 * articulated serpent meshes, body-hugging armor auras, and smooth interpolation.
 */
public final class FireClientVfxRenderer {
    private static final List<Event> EVENTS = new CopyOnWriteArrayList<>();
    /** Live Flame Serpent trajectories (head path history) rebuilt from server travel packets. */
    private static final List<SerpentTrail> SERPENTS = new CopyOnWriteArrayList<>();
    private static final int SERPENT_SEGMENTS = 18;
    private static final double SERPENT_SPACING = 0.62;
    // Reused scratch buffers for the serpent spine (render thread only) to avoid per-frame allocation.
    private static final Vec3d[] SPINE_SCRATCH = new Vec3d[SERPENT_SEGMENTS + 1];
    private static final float[] RADII_SCRATCH = new float[SERPENT_SEGMENTS + 1];
    private static final float[] CORE_RADII_SCRATCH = new float[SERPENT_SEGMENTS + 1];
    private static final double[][][] RING_SCRATCH = new double[SERPENT_SEGMENTS + 2][17][6];
    private static final double[] ARC_SCRATCH = new double[SERPENT_SEGMENTS + 2];
    private static final Vec3d[] BOX_VERTS_SCRATCH = new Vec3d[8];
    private static final Vec3d[] BOX_NORMS_SCRATCH = new Vec3d[6];
    private static final double[] UNIT_COS_32 = new double[33];
    private static final double[] UNIT_SIN_32 = new double[33];
    private static float currentTickDelta = 0.0f;
    private static float eventOpacity = 1.0f;
    private static Object renderedWorld;

    static {
        for (int i = 0; i <= 32; i++) {
            double a = i * Math.PI * 2.0 / 32.0;
            UNIT_COS_32[i] = Math.cos(a);
            UNIT_SIN_32[i] = Math.sin(a);
        }
    }

    /** Clears render-thread state when the world or client resources are replaced. */
    public static void clear() {
        EVENTS.clear();
        SERPENTS.clear();
        renderedWorld = null;
        eventOpacity = 1.0f;
    }

    // 30 Custom Stylized Minecraft Fantasy VFX Textures (including 256px Blockbench Flame Serpent Atlas)
    private static final Identifier TEX_FORMATION_RUNES = id("magic_formation_runes");
    private static final Identifier TEX_FORMATION_CORE = id("magic_formation_core");
    private static final Identifier TEX_SERPENT_ATLAS = id("flame_serpent_atlas");
    private static final Identifier TEX_SERPENT_HEAD = id("flame_serpent_head");
    private static final Identifier TEX_SERPENT_BODY = id("flame_serpent_body");
    private static final Identifier TEX_INFERNO_MANTLE = id("inferno_mantle");
    private static final Identifier TEX_FLAME_GUARD = id("flame_guard");
    private static final Identifier TEX_FIRE_PROJECTILE = id("fire_projectile");
    private static final Identifier TEX_EMBER_NEEDLE = id("ember_needle");
    private static final Identifier TEX_FLAME_BREATH = id("flame_breath");
    private static final Identifier TEX_FIREWALL = id("firewall");
    private static final Identifier TEX_EMBER_SNARE = id("ember_snare");
    private static final Identifier TEX_SOLAR_CORE = id("solar_core");
    private static final Identifier TEX_FLAME_SLASH = id("flame_slash");
    private static final Identifier TEX_IMPACT_SHOCKWAVE = id("impact_shockwave");
    private static final Identifier TEX_FIRE_TRAIL = id("fire_trail");
    private static final Identifier TEX_FIRE_SPARK = id("fire_spark");
    private static final Identifier TEX_HEAT_DISTORTION = id("heat_distortion");
    private static final Identifier TEX_IMPACT_FLASH = id("impact_flash");
    private static final Identifier TEX_GROUND_TELEGRAPH = id("ground_telegraph");
    private static final Identifier TEX_RUNE_ATLAS = id("rune_atlas");
    private static final Identifier TEX_BURN_STATUS = id("burn_status");
    private static final Identifier TEX_FLAME_RIBBON = id("flame_ribbon");
    private static final Identifier TEX_AFTERIMAGE_SILHOUETTE = id("afterimage_silhouette");
    private static final Identifier TEX_METEOR_CORE = id("meteor_core");
    private static final Identifier TEX_EXPLOSION_BURST = id("explosion_burst");
    private static final Identifier TEX_ENERGY_BEAM = id("energy_beam");
    private static final Identifier TEX_FIRE_DISSIPATION = id("fire_dissipation");
    private static final Identifier TEX_INFERNAL_RING = id("infernal_ring");
    private static final Identifier TEX_INFERNAL_PRISON_CAGE = id("infernal_prison_cage");
    /** Vanilla Water layers used by Water skills must have fixed buffers: Immediate flushes a dynamic layer when another is requested. */
    private static final Identifier TEX_WATER_STILL = Identifier.ofVanilla("textures/block/water_still.png");
    private static final Identifier TEX_WATER_BUBBLE = Identifier.ofVanilla("textures/particle/bubble.png");
    /** Water owns its spell materials; it must never fall back to Fire's rune or ribbon textures. */
    private static final Identifier TEX_WATER_FORMATION = waterId("water_formation_runes");
    private static final Identifier TEX_WATER_RIBBON = waterId("water_ribbon");

    /**
     * Every VFX layer gets its own persistent BufferBuilder.  The default
     * Immediate provider only keeps one active layer and flushes it when another
     * layer is requested, but skill renderers intentionally hold several
     * consumers at once (projectile + trail + impact, etc.).
     */
    private static final BufferAllocator VFX_ALLOCATOR = new BufferAllocator(1 << 20);
    private static final VertexConsumerProvider.Immediate VFX_CONSUMERS = createVfxConsumers(VFX_ALLOCATOR);

    private static Identifier id(String name) {
        return Identifier.of("arcanaworld", "textures/vfx/fire/" + name + ".png");
    }

    private static Identifier waterId(String name) {
        return Identifier.of("arcanaworld", "textures/vfx/water/" + name + ".png");
    }

    private FireClientVfxRenderer() {
    }

    public static void accept(FireVfxPayload payload, long worldTime) {
        long expiresAt = worldTime + Math.max(1, payload.durationTicks());
        String skillPath = payload.skillId().getPath();
        String phase = payload.phase();
        boolean travelPhase = "projectile_spawn".equals(phase) || "projectile_update".equals(phase);
        // Vanilla Minecraft particles are emitted once per authoritative impact event,
        // not from the render loop, so they cannot multiply every frame.
        if ("impact".equals(phase)) {
            ArcanaSkill skill = SkillRegistry.get(payload.skillId());
            if (skill != null && skill.isFire()) spawnVanillaImpactAccents(payload, worldTime);
        }

        // Flame Serpent travel packets feed a persistent trajectory tracker instead of spawning
        // a full dragon per packet (which previously stacked 2+ overlapping dragons every frame).
        if ("flame_serpent".equals(skillPath)) {
            if (travelPhase) {
                Vec3d dir = payload.direction().lengthSquared() < 1.0E-4 ? new Vec3d(0, 0, 1) : payload.direction().normalize();
                SerpentTrail trail = findSerpent(payload.position(), dir, payload.instanceId());
                if (trail == null) {
                    trail = new SerpentTrail(payload.position(), worldTime, payload.instanceId());
                    SERPENTS.add(trail);
                }
                trail.push(payload.position(), dir, worldTime);
                return;
            }
            // The final (end-of-flight) impact uses a 20-tick duration; per-target hits use 12.
            if ("impact".equals(phase) && payload.durationTicks() >= 20) {
                SerpentTrail trail = findSerpent(payload.position(), payload.direction(), payload.instanceId());
                if (trail != null) {
                    trail.deathTick = worldTime;
                }
            }
        }

        // Generic projectiles: a newer travel packet replaces the previous one for the same projectile
        // so only one projectile body is drawn at a time (no ghost duplicates / brightness stacking).
        if ("impact".equals(phase)) {
            EVENTS.removeIf(e -> e.payload.instanceId() == payload.instanceId() && e.payload.skillId().equals(payload.skillId()) && e.payload.phase().startsWith("projectile"));
        }
        if (travelPhase) {
            EVENTS.removeIf(existing -> existing.payload.instanceId() == payload.instanceId() && existing.payload.skillId().equals(payload.skillId())
                    && ("projectile_update".equals(existing.payload.phase()) || "projectile_spawn".equals(existing.payload.phase()))
                    && existing.payload.position().squaredDistanceTo(payload.position()) < 20.0);
        }
        if ("area_end".equals(phase)) {
            EVENTS.removeIf(existing ->
                    existing.payload.skillId().equals(payload.skillId())
                            && existing.payload.instanceId() == payload.instanceId()
                            && existing.payload.position().squaredDistanceTo(payload.position()) < 4.0);
            EVENTS.add(new Event(new FireVfxPayload(payload.skillId(), "dissipate", payload.position(),
                    payload.direction(), payload.radius(), 24, -1, payload.instanceId()), worldTime, worldTime + 24, null));
            return;
        }
        // Deduplicate entity-attached or sustained buff/aura events so periodic "active"
        // updates or re-casts refresh the existing event in place rather than stacking
        // duplicate draws of the same skill or evicting other coexisting buffs.
        if (isSustainedOrAttachedEvent(skillPath, phase)) {
            if (payload.entityId() != -1) {
                EVENTS.removeIf(existing ->
                        existing.payload.entityId() == payload.entityId()
                                && existing.payload.instanceId() == payload.instanceId()
                                && existing.payload.skillId().equals(payload.skillId())
                                && isSustainedOrAttachedEvent(existing.payload.skillId().getPath(), existing.payload.phase()));
            } else {
                // Stationary world zone: deduplicate only at the same world-space center (within 2.0m),
                // and preserve the original locked position when an "active" pulse arrives.
                for (int i = 0; i < EVENTS.size(); i++) {
                    Event existing = EVENTS.get(i);
                    if (existing.payload.instanceId() == payload.instanceId() && existing.payload.entityId() == -1
                            && existing.payload.skillId().equals(payload.skillId())
                            && isSustainedOrAttachedEvent(existing.payload.skillId().getPath(), existing.payload.phase())
                            && existing.payload.position().squaredDistanceTo(payload.position()) <= 4.0) {
                        FireVfxPayload anchoredPayload = new FireVfxPayload(
                                payload.skillId(),
                                payload.phase(),
                                existing.payload.position(),
                                existing.payload.direction(),
                                payload.radius() > 0 ? payload.radius() : existing.payload.radius(),
                                payload.durationTicks(),
                                -1, payload.instanceId()
                        );
                        EVENTS.set(i, new Event(anchoredPayload, existing.startTick, Math.max(existing.expiresAt, expiresAt), existing.patches));
                        return;
                    }
                }
            }
        }
        // When Molten Core detonates on a marked entity, remove the floating mark event on that location
        if ("molten_core".equals(skillPath) && "impact".equals(phase)) {
            EVENTS.removeIf(existing -> "molten_core".equals(existing.payload.skillId().getPath())
                    && "cast".equals(existing.payload.phase()) && existing.payload.position().squaredDistanceTo(payload.position()) < 4);
        }
        // Law of Flame stage transitions: clear prepare when cast/active starts, and clear sustained formation on impact
        if ("law_of_flame".equals(skillPath)) {
            if ("cast".equals(phase) || "active".equals(phase) || "area_start".equals(phase)) {
                EVENTS.removeIf(existing -> existing.payload.instanceId() == payload.instanceId() && "law_of_flame".equals(existing.payload.skillId().getPath())
                        && "prepare".equals(existing.payload.phase()));
            } else if ("impact".equals(phase)) {
                EVENTS.removeIf(existing -> existing.payload.instanceId() == payload.instanceId() && "law_of_flame".equals(existing.payload.skillId().getPath())
                        && !"impact".equals(existing.payload.phase())
                        && existing.payload.position().squaredDistanceTo(payload.position()) <= 256.0);
            }
        }
        // Skill renderers own their silhouettes.  Do not attach a generic ring of
        // ground patches to every impact; it made unrelated skills read as the
        // same fire-circle effect and multiplied the amount of geometry rendered.
        EVENTS.add(new Event(payload, worldTime, expiresAt, null));
        if (EVENTS.size() > 512) {
            EVENTS.remove(0);
        }
    }

    /**
     * Synchronizes active self-buff visuals with the authoritative server buff list,
     * immediately removing expired buff visuals from the local player when a buff ends.
     */
    public static void syncActiveBuffs(List<String> activeBuffIds) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || activeBuffIds == null) {
            return;
        }
        int selfId = client.player.getId();
        Set<String> activeSet = new HashSet<>(activeBuffIds);
        EVENTS.removeIf(event -> {
            String idStr = event.payload.skillId().toString();
            String path = event.payload.skillId().getPath();
            String phase = event.payload.phase();
            if (event.payload.entityId() != selfId) {
                return false;
            }
            if (("flame_guard".equals(path) || "inferno_mantle".equals(path)
                    || "thermal_edge".equals(path) || "cinder_reversal".equals(path))
                    && ("cast".equals(phase) || "active".equals(phase))) {
                return !activeSet.contains(path) && !activeSet.contains(idStr);
            }
            return false;
        });
    }

    private static boolean isSustainedOrAttachedEvent(String skillPath, String phase) {
        if ("burn".equals(phase)) {
            return true;
        }
        if ("cast".equals(phase) || "active".equals(phase) || "area_start".equals(phase)) {
            return "flame_guard".equals(skillPath)
                    || "inferno_mantle".equals(skillPath)
                    || "thermal_edge".equals(skillPath)
                    || "cinder_reversal".equals(skillPath)
                    || "molten_core".equals(skillPath)
                    || "law_of_flame".equals(skillPath)
                    || "flame_domain".equals(skillPath)
                    || "firewall".equals(skillPath)
                    || "ember_snare".equals(skillPath)
                    || "infernal_ring".equals(skillPath)
                    || "infernal_prison".equals(skillPath)
                    || "solar_core".equals(skillPath);
        }
        return false;
    }

    public static void render(WorldRenderContext context) {
        if (context.world() == null || context.matrixStack() == null || context.consumers() == null) {
            return;
        }
        long now = context.world().getTime();
        if (renderedWorld != context.world()) {
            if (renderedWorld != null) { EVENTS.clear(); SERPENTS.clear(); }
            renderedWorld = context.world();
        }
        EVENTS.removeIf(event -> event.expiresAt < now);
        SERPENTS.removeIf(trail -> trail.isExpired(now));
        MinecraftClient client = MinecraftClient.getInstance();
        ArcanaSkill previewSkill = SkillInputHandler.activePreviewSkill();
        // Water previews are rendered exclusively by WaterClientVfxRenderer.
        // This guard preserves Fire rendering while preventing its amber fallback
        // circle from being drawn for an otherwise valid Water hold-preview.
        if (previewSkill != null && previewSkill.isWater()) {
            previewSkill = null;
        }
        if (EVENTS.isEmpty() && SERPENTS.isEmpty() && previewSkill == null) {
            return;
        }
        float tickDelta = client.getRenderTickCounter().getTickDelta(true);
        currentTickDelta = tickDelta;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider.Immediate consumers = VFX_CONSUMERS;
        Camera camera = context.camera();
        Vec3d camPos = camera.getPos();

        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        try {
            if (previewSkill != null && client.player != null) {
                drawHoldPreview(client, matrices, consumers, previewSkill, now);
            }
            for (Event event : EVENTS) {
                if (camera.getPos().squaredDistanceTo(event.payload.position()) > 160 * 160) continue;
                long age = Math.max(0L, now - event.startTick);
                String phase = event.payload.phase();
                boolean travel = phase.startsWith("projectile");
                eventOpacity = travel ? 1 : MathHelper.clamp((event.expiresAt - now - tickDelta) / 8f, 0, 1);
                drawEvent(client, matrices, consumers, camera, event.payload, age, event.patches);
            }
            eventOpacity = 1;
            for (SerpentTrail trail : SERPENTS) {
                drawSerpentTrail(matrices, consumers, trail, now, tickDelta);
            }
        } finally {
            eventOpacity = 1;
            consumers.draw();
            matrices.pop();
        }
    }

    /**
     * Renders the live 3D Area-of-Effect / Corridor / Cone / Barrier preview while the player
     * holds down a non-ray skill key, before releasing to cast.
     */
    private static void drawHoldPreview(MinecraftClient client, MatrixStack matrices,
                                        VertexConsumerProvider consumers, ArcanaSkill skill, long now) {
        SkillTuning tuning = SkillRegistry.tuning(skill);
        float tickDelta = client.getRenderTickCounter().getTickDelta(true);
        Vec3d playerPos = client.player.getLerpedPos(tickDelta);
        Vec3d look = client.player.getRotationVec(tickDelta).normalize();
        Vec3d flatLook = new Vec3d(look.x, 0, look.z);
        if (flatLook.lengthSquared() < 1.0E-4) {
            flatLook = new Vec3d(0, 0, 1);
        } else {
            flatLook = flatLook.normalize();
        }

        VertexConsumer teleBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer waveBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer beamBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));

        if (com.arcanaworld.skill.CastTargetContext.isGroundTargetedSkill(skill)) {
            Vec3d target = SkillInputHandler.computeClientGroundTarget(client, skill, playerPos, flatLook);
            if (target == null) return;
            if ("firewall".equals(skill.id().getPath())) {
                draw3DVoxelBox(teleBuf, matrices, target.add(0, tuning.height() * 0.5, 0),
                        tuning.width() * 0.5f, tuning.height() * 0.5f,
                        com.arcanaworld.skill.FireBalance.firewallHalfThickness(),
                        (float) Math.atan2(flatLook.x, flatLook.z), 0, 0, 0xFFFF9B26, 0.25f);
            } else {
                draw3DTorusRing(waveBuf, matrices, target.add(0, 0.06, 0), tuning.radius(),
                        0.045f, 32, 0, 0xFFFFB333, 0.5f);
            }
            return;
        }
        String key = skill.behaviorKey();
        float pulse = 0.85f + 0.15f * (float) Math.sin(now * 0.35);

        switch (key) {
            case "fire_line_projectile" -> {
                // Corridor indicator for Flame Serpent
                double range = Math.max(10.0, tuning.projectileRange());
                float halfW = Math.max(1.2f, tuning.width() * 0.5f);
                int steps = 6;
                for (int i = 1; i <= steps; i++) {
                    Vec3d stepPos = playerPos.add(flatLook.multiply(range * i / steps));
                    drawGroundDecal(teleBuf, matrices, stepPos.add(0, 0.05, 0), halfW, (float) Math.atan2(flatLook.x, flatLook.z), 0xFFFFB333, 0.72f * pulse);
                }
                Vec3d endPos = playerPos.add(flatLook.multiply(range));
                draw3DTorusRing(waveBuf, matrices, endPos.add(0, 0.25, 0), halfW, 0.28f, 16, now * 0.12f, 0xFFFF3D2E, 0.9f);
                drawVerticalCylinder(beamBuf, matrices, endPos, 0.45f, 3.5f, 8, 0xFFFFD700, 0.8f);
            }
            case "fire_cone_channel" -> {
                // 3D Cone preview for Flame Breath
                Vec3d eye = playerPos.add(0, client.player.getStandingEyeHeight() - 0.25, 0);
                Vec3d end = eye.add(look.multiply(Math.max(4.5, tuning.castRange())));
                draw3DTaperedTube(teleBuf, matrices, eye.add(look.multiply(0.8)), end,
                        0.35f, Math.max(1.8f, tuning.width() * 0.55f), 12, now * 0.08f,
                        0xFFFFE066, 0xFFFF3D2E, 0.65f * pulse, 0.45f * pulse);
            }
            case "fire_dash_contact", "fire_dash_delayed_burst" -> {
                // Dash path + destination indicator (follows WASD or camera facing)
                Vec3d flatRight = new Vec3d(-flatLook.z, 0, flatLook.x);
                float fwd = client.player.input != null ? client.player.input.movementForward : 0f;
                float side = client.player.input != null ? client.player.input.movementSideways : 0f;
                Vec3d moveDir = flatLook.multiply(fwd).add(flatRight.multiply(side));
                moveDir = moveDir.lengthSquared() > 0.01 ? moveDir.normalize() : flatLook;
                double dist = Math.max(4.0, tuning.castRange());
                Vec3d dest = playerPos.add(moveDir.multiply(dist));
                for (int i = 1; i <= 4; i++) {
                    Vec3d p = playerPos.lerp(dest, i / 4.0);
                    drawGroundDecal(teleBuf, matrices, p.add(0, 0.05, 0), 0.95f, (float) Math.atan2(moveDir.x, moveDir.z), 0xFFFF9B26, 0.7f);
                }
                float endR = "fire_dash_delayed_burst".equals(key) ? Math.max(2.0f, tuning.radius()) : 1.5f;
                draw3DTorusRing(waveBuf, matrices, dest.add(0, 0.2, 0), endR, 0.25f, 16, now * 0.15f, 0xFFFFE066, 0.9f);
                drawVerticalCylinder(beamBuf, matrices, dest, 0.35f, 2.8f, 8, 0xFFFFD700, 0.8f);
            }
            case "fire_barrier_crossing" -> {
                // Firewall placement preview
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, Math.max(1.5, tuning.width() * 0.5));
                float half = Math.max(2.8f, tuning.width() * 0.5f);
                float yaw = (float) Math.atan2(flatLook.x, flatLook.z);
                draw3DVoxelBox(teleBuf, matrices, center.add(0, 1.2, 0), half, 1.2f, 0.38f, yaw, 0f, 0f, 0xFFFF9B26, 0.55f * pulse);
                drawGroundDecal(runesBuf, matrices, center.add(0, 0.05, 0), half * 0.85f, now * 0.04f, 0xFFFFD700, 0.75f);
            }
            case "fire_aoe_instant" -> {
                Vec3d center = SkillInputHandler.computeClientGroundTarget(client, skill, playerPos, flatLook);
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(2.5f, tuning.radius()), now, pulse);
            }
            case "fire_aoe_telegraph" -> {
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, Math.max(1.5, tuning.castRange() * 0.85));
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(2.5f, tuning.radius()), now, pulse);
            }
            case "fire_trap_area" -> {
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, Math.max(1.5, tuning.castRange() * 0.4));
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(2.0f, tuning.radius()), now, pulse);
            }
            case "fire_area_tick" -> {
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, Math.max(1.5, tuning.castRange() * 0.5));
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(3.0f, tuning.radius()), now, pulse);
            }
            case "fire_ring_tick" -> {
                Vec3d center = SkillInputHandler.computeClientGroundTarget(client, skill, playerPos, flatLook);
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(3.0f, tuning.radius()), now, pulse);
            }
            case "fire_ring_tick_boss_scaled" -> {
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, Math.max(1.5, tuning.castRange() * 0.5));
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(3.0f, tuning.radius()), now, pulse);
            }
            case "fire_delayed_ground_impact" -> {
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, Math.max(1.5, tuning.castRange() * 0.85));
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(2.5f, tuning.radius()), now, pulse);
            }
            case "fire_delayed_area_tick" -> {
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, tuning.castRange());
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(4.0f, tuning.radius()), now, pulse);
            }
            case "fire_delayed_burst_heat_cost" -> {
                Vec3d center = clientGroundPoint(client, playerPos, flatLook, tuning.castRange());
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, center, Math.max(4.0f, tuning.radius()), now, pulse);
            }
            case "fire_heat_burst" -> {
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, playerPos, Math.max(2.5f, tuning.radius()), now, pulse);
            }
            case "fire_heat_control_release" -> {
                // Grand 32-block Law of Flame 6-tier 3D domain preview
                float r = Math.max(5.0f, tuning.radius());
                VertexConsumer coreBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
                drawGroundDecal(runesBuf, matrices, playerPos.add(0, 0.02, 0), r, now * 0.02f, 0xFFFFB333, 0.78f * pulse);
                draw3DTorusRing(waveBuf, matrices, playerPos.add(0, 0.02, 0), r * 0.96f, 0.42f, 32, now * 0.02f, 0xFFFF9B26, 0.85f * pulse);
                drawGroundDecal(runesBuf, matrices, playerPos.add(0, 0.35, 0), r * 0.68f, -now * 0.032f, 0xFFFF8A22, 0.74f * pulse);
                draw3DTorusRing(waveBuf, matrices, playerPos.add(0, 0.35, 0), r * 0.68f, 0.32f, 28, -now * 0.032f, 0xFFF2541B, 0.80f * pulse);
                drawGroundDecal(runesBuf, matrices, playerPos.add(0, 0.75, 0), r * 0.36f, now * 0.048f, 0xFFFF6A2F, 0.78f * pulse);
                draw3DTorusRing(waveBuf, matrices, playerPos.add(0, 0.75, 0), r * 0.36f, 0.26f, 24, now * 0.048f, 0xFFFFD700, 0.82f * pulse);
                draw3DSphere(coreBuf, matrices, playerPos.add(0, 3.2, 0), 1.45f * pulse, 10, 14, now * 0.08f, 0f, 0xFFFFE066, 0.82f);
                drawVerticalCylinder(beamBuf, matrices, playerPos, 0.60f, 3.2f, 8, 0xFFFFF4B8, 0.78f * pulse);
            }
            default -> {
                drawAoECirclePreview(matrices, teleBuf, runesBuf, waveBuf, beamBuf, playerPos, Math.max(2.2f, tuning.radius()), now, pulse);
            }
        }
    }

    private static void drawSpikeNovaPreview(VertexConsumer spikes, VertexConsumer sparks, MatrixStack matrices,
                                              Vec3d center, float radius, long now, float pulse) {
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI * 2.0 / 12.0 + now * 0.015;
            Vec3d start = center.add(Math.cos(angle) * 0.22, 0.10, Math.sin(angle) * 0.22);
            Vec3d tip = center.add(Math.cos(angle) * radius, 0.26 + (i % 3) * 0.08, Math.sin(angle) * radius);
            draw3DTaperedTube(spikes, matrices, start, tip, 0.34f, 0.025f, 6,
                    (float) angle, 0xFFFFE28A, 0xFFFF4A18, 0.92f * pulse, 0.16f * pulse);
        }
        for (int i = 0; i < 4; i++) {
            double angle = i * Math.PI * 0.5 + 0.2;
            Vec3d start = center.add(Math.cos(angle) * 0.3, 0.08, Math.sin(angle) * 0.3);
            Vec3d end = center.add(Math.cos(angle) * radius * 0.82, 0.09, Math.sin(angle) * radius * 0.82);
            draw3DTaperedTube(sparks, matrices, start, end, 0.07f, 0.01f, 4,
                    (float) angle, 0xFFFF7A24, 0xFFFF2E16, 0.7f * pulse, 0.05f);
        }
    }

    private static void drawMagmaEruptionPreview(VertexConsumer fissures, VertexConsumer vents, MatrixStack matrices,
                                                   Vec3d center, float radius, long now, float pulse) {
        for (int axis = 0; axis < 2; axis++) {
            Vec3d dir = axis == 0 ? new Vec3d(1, 0, 0) : new Vec3d(0, 0, 1);
            draw3DTaperedTube(fissures, matrices, center.subtract(dir.multiply(radius)), center.add(dir.multiply(radius)),
                    0.16f, 0.025f, 5, now * 0.02f, 0xFFFF5A1D, 0xFFFFD05B, 0.82f * pulse, 0.18f);
        }
        for (int i = 0; i < 5; i++) {
            double angle = i * Math.PI * 2.0 / 5.0 + now * 0.01;
            Vec3d base = center.add(Math.cos(angle) * radius * (0.25 + i * 0.1), 0.20, Math.sin(angle) * radius * (0.25 + i * 0.1));
            draw3DVoxelBox(vents, matrices, base, 0.32f, 0.45f + i * 0.08f, 0.32f,
                    (float) angle, now * 0.015f, i * 0.1f, 0xFF8C321E, 0.86f * pulse);
            draw3DTaperedTube(vents, matrices, base, base.add(0, 1.4f + i * 0.16f, 0),
                    0.28f, 0.04f, 6, (float) angle, 0xFFFFB52D, 0xFFFF4018, 0.82f * pulse, 0.12f);
        }
    }

    private static void drawSnarePreview(VertexConsumer hooks, VertexConsumer chains, MatrixStack matrices,
                                          Vec3d center, float radius, long now, float pulse) {
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.PI / 3.0 + now * 0.01;
            Vec3d base = center.add(Math.cos(angle) * radius * 0.72, 0.12, Math.sin(angle) * radius * 0.72);
            Vec3d hook = center.add(Math.cos(angle) * radius * 0.18, 0.32, Math.sin(angle) * radius * 0.18);
            draw3DTaperedTube(hooks, matrices, base, hook, 0.22f, 0.045f, 5, (float) angle,
                    0xFFFFC24A, 0xFFFF3B19, 0.88f * pulse, 0.38f * pulse);
            draw3DTaperedTube(chains, matrices, base.add(0, 0.28, 0), center.add(0, 1.0, 0),
                    0.09f, 0.02f, 5, (float) -angle, 0xFFFFF0A1, 0xFFFF4B1C, 0.62f * pulse, 0.12f);
        }
    }

    private static void drawLavaFieldPreview(VertexConsumer slabs, VertexConsumer tongues, MatrixStack matrices,
                                              Vec3d center, float radius, long now, float pulse) {
        int grid = 5;
        for (int x = -grid; x <= grid; x++) {
            for (int z = -grid; z <= grid; z++) {
                if ((x * 3 + z * 5 + (int) now) % 4 != 0) continue;
                float px = x * radius / (grid * 2.4f);
                float pz = z * radius / (grid * 2.4f);
                float wobble = 0.12f + 0.06f * (float) Math.sin(now * 0.12 + x * 1.7 + z);
                draw3DVoxelBox(slabs, matrices, center.add(px, wobble, pz), 0.42f, 0.06f, 0.42f,
                        now * 0.01f + x, 0, z, 0xFFFF6922, 0.64f * pulse);
            }
        }
        for (int i = 0; i < 7; i++) {
            double angle = now * 0.03 + i * Math.PI * 2.0 / 7.0;
            Vec3d base = center.add(Math.cos(angle) * radius * 0.65, 0.1, Math.sin(angle) * radius * 0.65);
            Vec3d tip = base.add(Math.cos(angle + 0.7) * 0.7, 0.8 + 0.25 * (float) Math.sin(now * 0.16 + i), Math.sin(angle + 0.7) * 0.7);
            draw3DTaperedTube(tongues, matrices, base, tip, 0.18f, 0.025f, 5, (float) angle,
                    0xFFFFD05B, 0xFFFF3B16, 0.86f * pulse, 0.12f);
        }
    }

    private static void drawMeteorPreview(VertexConsumer meteor, VertexConsumer trail, MatrixStack matrices,
                                           Vec3d center, float radius, long now, float pulse) {
        Vec3d sky = center.add(0, 7.0 + 1.5 * (float) Math.sin(now * 0.08), 0);
        draw3DVoxelBox(meteor, matrices, sky, 0.72f, 0.72f, 0.72f, now * 0.04f, now * 0.03f, 0, 0xFF8C2F20, 0.94f * pulse);
        draw3DTaperedTube(trail, matrices, sky, center.add(0, 0.12, 0),
                0.58f, 0.04f, 8, now * 0.08f, 0xFFFFFFFF, 0xFFFF4C18, 0.82f * pulse, 0.08f);
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI * 0.5 + now * 0.02;
            Vec3d crack = center.add(Math.cos(a) * radius * 0.82, 0.10, Math.sin(a) * radius * 0.82);
            draw3DTaperedTube(trail, matrices, center.add(0, 0.1, 0), crack,
                    0.11f, 0.015f, 4, (float) a, 0xFFFFA63A, 0xFFFF3A18, 0.66f * pulse, 0.04f);
        }
    }

    private static void drawTornadoPreview(VertexConsumer flame, VertexConsumer sparks, MatrixStack matrices,
                                            Vec3d center, float radius, long now, float pulse) {
        for (int strand = 0; strand < 4; strand++) {
            Vec3d previous = center.add(0, 0.12, 0);
            for (int step = 1; step <= 8; step++) {
                float t = step / 8.0f;
                double angle = now * 0.07 + strand * Math.PI * 0.5 + t * Math.PI * 4.0;
                float r = radius * (0.38f + 0.55f * t);
                Vec3d next = center.add(Math.cos(angle) * r, 0.2 + t * 3.6, Math.sin(angle) * r);
                draw3DTaperedTube(flame, matrices, previous, next, 0.20f, 0.035f, 5,
                        (float) angle, 0xFFFFD65B, 0xFFFF3C18, 0.78f * pulse, 0.12f);
                previous = next;
            }
        }
        draw3DSphere(sparks, matrices, center.add(0, 1.3, 0), 0.28f, 6, 8, now * 0.1f, 0, 0xFFFFF0A0, 0.7f * pulse);
    }

    private static void drawCagePreview(VertexConsumer bars, VertexConsumer chains, MatrixStack matrices,
                                         Vec3d center, float radius, long now, float pulse) {
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI * 2.0 / 8.0;
            Vec3d base = center.add(Math.cos(a) * radius * 0.72, 0.1, Math.sin(a) * radius * 0.72);
            draw3DTaperedTube(bars, matrices, base, base.add(0, 3.8, 0), 0.24f, 0.06f, 5,
                    (float) a, 0xFFFFC83D, 0xFFFF4218, 0.84f * pulse, 0.12f);
            if ((i & 1) == 0) {
                Vec3d opposite = center.add(-Math.cos(a) * radius * 0.72, 2.0, -Math.sin(a) * radius * 0.72);
                draw3DTaperedTube(chains, matrices, base.add(0, 2.3, 0), opposite, 0.10f, 0.02f, 5,
                        (float) -a, 0xFFFFF0A0, 0xFFFF4A1B, 0.7f * pulse, 0.08f);
            }
        }
    }

    private static void drawThermalPreview(VertexConsumer vents, VertexConsumer beams, MatrixStack matrices,
                                            Vec3d playerPos, Vec3d flatLook, float radius, long now, float pulse) {
        Vec3d side = new Vec3d(-flatLook.z, 0, flatLook.x);
        for (int i = -1; i <= 1; i += 2) {
            Vec3d base = playerPos.add(flatLook.multiply(-0.45)).add(side.multiply(i * 0.55)).add(0, 1.0, 0);
            draw3DTaperedTube(vents, matrices, base, base.add(flatLook.multiply(-1.4)).add(0, 0.45, 0),
                    0.28f, 0.035f, 6, now * 0.08f, 0xFFFFFFFF, 0xFFFF5120, 0.9f * pulse, 0.08f);
        }
        for (int i = 0; i < 8; i++) {
            double angle = now * 0.05 + i * Math.PI / 4.0;
            Vec3d end = playerPos.add(Math.cos(angle) * radius, 0.7 + 0.35 * Math.sin(now * 0.15 + i), Math.sin(angle) * radius);
            draw3DTaperedTube(beams, matrices, playerPos.add(0, 0.8, 0), end, 0.18f, 0.025f, 5,
                    (float) angle, 0xFFFFFFFF, 0xFFFF3D1B, 0.72f * pulse, 0.08f);
        }
    }

    private static void drawSolarPreview(VertexConsumer sun, VertexConsumer rays, MatrixStack matrices,
                                          Vec3d center, float radius, long now, float pulse) {
        Vec3d sunPos = center.add(0, 5.0 + 0.35 * Math.sin(now * 0.08), 0);
        draw3DSphere(sun, matrices, sunPos, 1.25f * pulse, 10, 14, now * 0.08f, 0, 0xFFFFD52B, 0.9f * pulse);
        for (int i = 0; i < 6; i++) {
            double a = now * 0.03 + i * Math.PI / 3.0;
            Vec3d target = center.add(Math.cos(a) * radius * 0.9, 0.15, Math.sin(a) * radius * 0.9);
            draw3DTaperedTube(rays, matrices, sunPos, target, 0.22f, 0.035f, 6, (float) a,
                    0xFFFFFFFF, 0xFFFF6A20, 0.82f * pulse, 0.1f);
        }
    }

    private static void drawSingularityPreview(VertexConsumer singularity, VertexConsumer disk, MatrixStack matrices,
                                                Vec3d center, float radius, long now, float pulse) {
        Vec3d point = center.add(0, 1.6, 0);
        draw3DSphere(singularity, matrices, point, 0.55f + 0.08f * (float) Math.sin(now * 0.12), 10, 14,
                now * 0.1f, 0, 0xFF080910, 0.92f * pulse);
        draw3DOrientedTorusRing(disk, matrices, point, new Vec3d(0.2, 1, 0.1), radius * 0.42f,
                0.045f, 28, now * 0.06f, 0xFFFFFFFF, 0.78f * pulse);
        for (int i = 0; i < 2; i++) {
            Vec3d end = point.add(0, (i == 0 ? 1 : -1) * radius * 0.9, 0);
            draw3DTaperedTube(disk, matrices, point, end, 0.12f, 0.01f, 5, i * 1.57f,
                    0xFFFFFFFF, 0xFF5E6A8A, 0.72f * pulse, 0.04f);
        }
    }

    private static void drawGuardPreview(VertexConsumer guard, MatrixStack matrices, Vec3d playerPos,
                                         Vec3d flatLook, long now, float pulse) {
        Vec3d side = new Vec3d(-flatLook.z, 0, flatLook.x);
        for (int i = -1; i <= 1; i++) {
            Vec3d start = playerPos.add(flatLook.multiply(0.25)).add(side.multiply(i * 0.55)).add(0, 0.35 + Math.abs(i) * 0.18, 0);
            Vec3d end = start.add(flatLook.multiply(0.2)).add(side.multiply(-i * 0.4)).add(0, 0.35, 0);
            draw3DTaperedTube(guard, matrices, start, end, 0.15f, 0.015f, 5, now * 0.05f + i,
                    0xFFFFF0A0, 0xFFFF6A20, 0.7f * pulse, 0.2f);
        }
    }

    private static void drawAoECirclePreview(MatrixStack matrices, VertexConsumer teleBuf, VertexConsumer runesBuf,
                                             VertexConsumer waveBuf, VertexConsumer beamBuf,
                                             Vec3d center, float radius, long now, float pulse) {
        drawGroundDecal(teleBuf, matrices, center.add(0, 0.05, 0), radius, now * 0.05f, 0xFFFF6A2F, 0.82f * pulse);
        drawGroundDecal(runesBuf, matrices, center.add(0, 0.07, 0), radius * 0.68f, -now * 0.08f, 0xFFFFD700, 0.78f * pulse);
        draw3DTorusRing(waveBuf, matrices, center.add(0, 0.22, 0), radius, 0.28f, 24, now * 0.06f, 0xFFFFB333, 0.88f * pulse);
        drawVerticalCylinder(beamBuf, matrices, center, 0.35f, 4.0f, 8, 0xFFFFF4B8, 0.7f * pulse);
    }

    private static Vec3d clientGroundPoint(MinecraftClient client, Vec3d playerPos, Vec3d flatDir, double distance) {
        Vec3d point = new Vec3d(playerPos.x + flatDir.x * distance, playerPos.y, playerPos.z + flatDir.z * distance);
        if (client.world == null) {
            return point;
        }
        BlockPos base = BlockPos.ofFloored(point);
        for (int offset = -2; base.getY() - offset >= client.world.getBottomY(); offset++) {
            BlockPos floor = base.down(offset);
            if (!client.world.getBlockState(floor).isAir() && client.world.getBlockState(floor.up()).isAir()) {
                return new Vec3d(point.x, floor.getY() + 1.0, point.z);
            }
        }
        return point;
    }

    private static VertexConsumerProvider.Immediate createVfxConsumers(BufferAllocator allocator) {
        LinkedHashMap<RenderLayer, BufferAllocator> fixedBuffers = new LinkedHashMap<>();
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_SERPENT_ATLAS), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_SERPENT_HEAD), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_SERPENT_BODY), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_INFERNO_MANTLE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_GUARD), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_PROJECTILE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_EMBER_NEEDLE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_BREATH), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FIREWALL), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_EMBER_SNARE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_SOLAR_CORE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_SLASH), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_TRAIL), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_HEAT_DISTORTION), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_RUNE_ATLAS), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_BURN_STATUS), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_AFTERIMAGE_SILHOUETTE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_METEOR_CORE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_INFERNAL_RING), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_INFERNAL_PRISON_CAGE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_STILL), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_BUBBLE), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_FORMATION), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_RIBBON), new BufferAllocator(1 << 16));
        fixedBuffers.put(RenderLayer.getLines(), new BufferAllocator(1 << 16));
        return VertexConsumerProvider.immediate(fixedBuffers, allocator);
    }

    /** Layered moving flame tongues: motion and silhouette, not concentric rune textures. */
    private static void flameTongue(MatrixStack matrices, VertexConsumer buffer, Vec3d base,
                                    Vec3d axis, float height, float width, double time, double seed, float alpha) {
        Vec3d direction = axis.normalize();
        Vec3d side = direction.crossProduct(Math.abs(direction.y) > 0.9 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0)).normalize();
        Vec3d last = base;
        for (int j = 1; j <= 4; j++) {
            float t = j / 4f;
            Vec3d next = base.add(direction.multiply(height * t))
                    .add(side.multiply(Math.sin(time * 0.24 - t * 5 + seed) * width * t));
            draw3DTaperedTube(buffer, matrices, last, next, width * (1 - (j - 1) / 4f),
                    Math.max(0.008f, width * (1 - t)), 5, (float) seed,
                    lerpColor(0xFFFFE895, 0xFFFF7320, t), 0xFFB82713,
                    alpha * (1 - t * 0.35f), alpha * (1 - t * 0.8f));
            last = next;
        }
    }

    private static boolean drawElementalSequence(MatrixStack m, VertexConsumerProvider consumers,
                                                 Camera camera, FireVfxPayload p, long age) {
        ArcanaSkill skill = SkillRegistry.get(p.skillId());
        if (skill == null || "burn".equals(p.phase())) return false;
        String id = p.skillId().getPath(), phase = p.phase();
        SkillTuning tuning = SkillRegistry.tuning(skill);
        Vec3d c = p.position(), dir = p.direction().normalize();
        if (dir.lengthSquared() < 0.01) dir = new Vec3d(0, 0, 1);
        float t = MathHelper.clamp(smoothAge(age) / Math.max(1, p.durationTicks()), 0, 1);
        double time = smoothWorldTime(age);
        boolean charge = "prepare".equals(phase);
        boolean impact = "impact".equals(phase);
        boolean end = "dissipate".equals(phase);
        boolean travel = phase.startsWith("projectile");
        VertexConsumer flame = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        float r = Math.max(0.2f, p.radius());
        int detail = camera.getPos().squaredDistanceTo(c) > 64 * 64 ? 8 : 16;

        if (skill.isWater()) {
            drawWaterSequence(m, consumers, p, skill, c, dir, t, time, r, detail);
            return true;
        }

        if ("water_bolt".equals(id)) {
            // Liquid spindle, trailing droplets, then an anisotropic splash. No fire mesh/texture.
            VertexConsumer water = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(
                    Identifier.ofVanilla("textures/block/water_still.png")));
            if (impact || end) {
                for (int i = 0; i < detail; i++) {
                    double a = i * Math.PI * 2 / detail;
                    Vec3d drop = c.add(Math.cos(a) * t * 1.3, Math.sin(t * Math.PI) * (0.4 + i % 3 * 0.2), Math.sin(a) * t * 1.3);
                    draw3DSphere(water, m, drop, 0.09f * (1 - t), 3, 5, 0, 0, 0xFF6DBCE8, 0.75f * (1 - t));
                }
            } else {
                draw3DTaperedTube(water, m, c.add(dir.multiply(0.25)), c.subtract(dir.multiply(1.2)),
                        0.05f, 0.18f, 8, (float) time * 0.1f, 0xFFDBF8FF, 0xFF3A8FCE, 0.85f, 0.2f);
                for (int i = 1; i <= 4; i++) draw3DSphere(water, m,
                        c.subtract(dir.multiply(i * 0.38)).add(0, -i * i * 0.012, 0),
                        0.12f / i, 4, 6, 0, 0, 0xFFB9E8FF, 0.6f);
            }
            return true;
        }
        if ("stone_spike".equals(id)) {
            VertexConsumer rock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(
                    Identifier.ofVanilla("textures/block/stone.png")));
            float growth = charge ? 0.1f + t * 0.18f : end ? 1 - t : Math.min(1, smoothAge(age) / 4f);
            for (int i = 0; i < 5; i++) {
                double a = i * 2.39996;
                Vec3d root = c.add(Math.cos(a) * r * 0.55, 0, Math.sin(a) * r * 0.55);
                draw3DTaperedTube(rock, m, root, root.add(Math.cos(a) * 0.3, (2.2 - i * 0.15) * growth, Math.sin(a) * 0.3),
                        0.45f, 0.01f, 5, (float) a, 0xFF8F897B, 0xFFD3CAB9, 1, 1);
                if (impact) draw3DVoxelBox(rock, m, root.add(Math.cos(a) * t, Math.sin(t * Math.PI), Math.sin(a) * t),
                        0.12f, 0.08f, 0.16f, t * 5, (float) a, t, 0xFFB2A796, 1 - t);
            }
            return true;
        }
        if (end) {
            // Sustained formations lose heat from their locked anchor, without another damaging explosion.
            for (int i = 0; i < detail; i++) {
                double a = i * 2.39996;
                double d = r * Math.sqrt((i + 0.5) / detail);
                Vec3d base = "firewall".equals(id)
                        ? c.add(new Vec3d(-dir.z, 0, dir.x).normalize().multiply(tuning.width() * ((i + 0.5) / detail - 0.5))).add(0, t * 0.8, 0)
                        : c.add(Math.cos(a) * d, t * 0.8, Math.sin(a) * d);
                flameTongue(m, flame, base, new Vec3d(0, 1, 0), (1 - t) * (0.6f + skill.tier() * 0.12f), 0.12f, time, i, 1 - t);
            }
            return true;
        }
        if ("solar_core".equals(id)) {
            VertexConsumer sun = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_SOLAR_CORE));
            Vec3d star = c.add(0, charge ? 1 + t * 4 : 5, 0);
            float size = charge ? 0.3f + t * 2 : 2.3f;
            draw3DSphere(sun, m, star, size, 8, 12, (float) time * 0.02f, 0, 0xFFFFCC62, 0.8f);
            for (int i = 0; i < detail; i++) {
                double a = i * Math.PI * 2 / detail;
                Vec3d axis = new Vec3d(Math.cos(a), Math.sin(time * 0.07 + i) * 0.4, Math.sin(a));
                Vec3d base = star.add(axis.multiply(size * 0.9));
                flameTongue(m, flame, base, axis, charge ? t * 1.5f : impact ? 3 * (1 - t) : 1.2f,
                        0.22f, time, i, 0.7f);
                Vec3d foot = c.add(Math.cos(a) * r * 0.9, 0.05, Math.sin(a) * r * 0.9);
                flameTongue(m, flame, foot, new Vec3d(0, 1, 0), charge ? 0.2f : 0.8f,
                        0.22f, time, i, 0.65f);
            }
            return true;
        }
        if ("thermal_edge".equals(id) && !impact) {
            var world = MinecraftClient.getInstance().world;
            Entity entity = world == null ? null : world.getEntityById(p.entityId());
            if (entity instanceof LivingEntity living) {
                Vec3d hand = com.arcanaworld.skill.SkillGeometry.handOrigin(living);
                Vec3d axis = living.getRotationVec(currentTickDelta).add(0, 0.4, 0).normalize();
                flameTongue(m, flame, hand, axis, charge ? 0.3f + t * 0.8f : 1.1f, 0.13f, time, 0, 0.8f);
            }
            return true;
        }
        if ("law_of_flame".equals(id)) {
            // A field of controlled fire, then a coordinated outward release; no stacked mandalas.
            for (int i = 0; i < detail * 2; i++) {
                double a = i * 2.39996;
                double radial = impact ? r * Math.min(1, t * 2) : r * Math.sqrt((i + 0.5) / (detail * 2));
                Vec3d root = c.add(Math.cos(a) * radial, 0.03, Math.sin(a) * radial);
                float height = charge ? 0.2f + t * 0.5f : impact ? 4 * (1 - t) : 1.5f;
                flameTongue(m, flame, root, new Vec3d(Math.cos(a) * (impact ? 0.6 : 0.1), 1, Math.sin(a) * (impact ? 0.6 : 0.1)),
                        height, 0.38f, time, i, impact ? 1 - t : 0.72f);
            }
            return true;
        }
        if (charge && !com.arcanaworld.skill.CastTargetContext.isGroundTargetedSkill(skill)
                && !com.arcanaworld.skill.CastTargetContext.isPlayerFollowingSkill(skill)) {
            // Needle gathers into a line; volley has three sparks; a bolt condenses at the hand.
            int count = "ember_volley".equals(id) ? 3 : "ember_needle".equals(id) ? 1 : 5;
            for (int i = 0; i < count; i++) {
                double a = time * 0.1 + i * Math.PI * 2 / count;
                Vec3d base = c.add(Math.cos(a) * 0.18 * (1 - t), Math.sin(a) * 0.18 * (1 - t), 0);
                flameTongue(m, flame, base, dir, 0.2f + t * ("ember_needle".equals(id) ? 1.0f : 0.35f), 0.045f + t * 0.04f, time, i, 0.8f);
            }
            return true;
        }
        if ("flame_breath".equals(id) && !impact) {
            // The same cone dimensions used by server inCone, with streams leaving open sightlines.
            Vec3d side = dir.crossProduct(Math.abs(dir.y) > 0.9 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0)).normalize();
            Vec3d up = side.crossProduct(dir).normalize();
            for (int i = 0; i < detail; i++) {
                double f = ((time * 0.12 + i / (double) detail) % 1);
                double a = i * 2.39996 + Math.sin(time * 0.11 + i) * 0.3;
                double spread = tuning.width() * 0.5 * f * 0.8;
                Vec3d base = c.add(dir.multiply(tuning.castRange() * f))
                        .add(side.multiply(Math.cos(a) * spread)).add(up.multiply(Math.sin(a) * spread));
                flameTongue(m, flame, base, dir, (float) Math.min(1.6, tuning.castRange() * (1 - f)),
                        0.12f + (float) f * 0.25f, time, i, (float) (0.85 * (1 - f * 0.4)));
            }
            return true;
        }
        if (impact && ("fire_bolt".equals(id) || "ember_needle".equals(id) || "ember_volley".equals(id)
                || "flame_breath".equals(id) || "molten_core".equals(id) || "thermal_edge".equals(id))) {
            // Directional puncture/splash stays compact for single-target skills.
            int count = "ember_needle".equals(id) ? 5 : "thermal_edge".equals(id) ? 9 : 12;
            for (int i = 0; i < count; i++) {
                double a = i * 2.39996;
                Vec3d outward = "ember_needle".equals(id) ? dir.add(Math.cos(a) * 0.15, Math.sin(a) * 0.15, 0).normalize()
                        : new Vec3d(Math.cos(a), 0.3 + i % 3 * 0.2, Math.sin(a)).normalize();
                Vec3d base = c.add(outward.multiply(t * 0.85));
                flameTongue(m, flame, base, outward, 0.55f * (1 - t), 0.09f * (1 - t), time, i, 1 - t);
                draw3DVoxelBox(spark, m, base.add(0, t * t * 0.4, 0), 0.025f, 0.05f, 0.025f, (float) a, t, 0, 0xFFFFC35B, 1 - t);
            }
            return true;
        }
        if ("flame_domain".equals(id) || "blazing_burst".equals(id) || "inferno_impact".equals(id)
                || "thermal_overload".equals(id) || "infernal_ring".equals(id) || "firewall".equals(id)) {
            Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();
            for (int i = 0; i < detail; i++) {
                double a = i * 2.39996;
                double distance = r * Math.sqrt((i + 0.5) / detail);
                float height = charge ? 0.15f + 0.3f * t : 0.8f + skill.tier() * 0.25f;
                Vec3d root;
                if ("firewall".equals(id)) {
                    root = c.add(side.multiply(tuning.width() * ((i + 0.5) / detail - 0.5)));
                    height = charge ? 0.25f : tuning.height();
                } else if ("infernal_ring".equals(id)) {
                    a = i * Math.PI * 2 / detail;
                    distance = r * (impact ? 0.2 + 0.8 * t : 0.96);
                    root = c.add(Math.cos(a) * distance, 0.05, Math.sin(a) * distance);
                } else if ("blazing_burst".equals(id)) {
                    a = i * Math.PI * 2 / detail;
                    distance = r * (charge ? 0.12 : Math.min(1, t * 2.5));
                    root = c.add(Math.cos(a) * distance, 0.04, Math.sin(a) * distance);
                } else {
                    root = c.add(Math.cos(a) * distance, 0.04, Math.sin(a) * distance);
                    if ("inferno_impact".equals(id)) height *= 1.6f * (0.6f + 0.4f * (float) Math.sin(i + time * 0.2));
                    if ("thermal_overload".equals(id)) height *= 1.4f + (float) Math.sin(time * 0.3 + i) * 0.4f;
                }
                float alpha = impact ? 1 - t : 0.7f;
                flameTongue(m, flame, root, new Vec3d(Math.sin(time * 0.11 + i) * 0.15, 1, 0),
                        height, "firewall".equals(id) ? tuning.width() / detail * 0.55f : 0.22f + skill.tier() * 0.045f,
                        time, i, alpha);
            }
            return true;
        }
        return false; // Keep authored meteor, serpent, armor, trap, prison and ultimate silhouettes.
    }

    private static void drawEvent(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider consumers,
                                  Camera camera, FireVfxPayload payload, long age, GroundFirePatch[] patches) {
        String id = payload.skillId().getPath();
        String phase = payload.phase();
        Vec3d center = payload.position();
        Vec3d direction = payload.direction().lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : payload.direction().normalize();
        if (drawElementalSequence(matrices, consumers, camera, payload, age)) return;

        // 1. Burn Status Effect on an entity
        if ("burn".equals(phase)) {
            drawBurnStatus(client, matrices, consumers, camera, payload, age);
            return;
        }

        // 2. Entity-attached defensive skills (Inferno Mantle, Flame Guard, Thermal Edge)
        if ("inferno_mantle".equals(id)) {
            drawInfernoMantle(client, matrices, consumers, camera, payload, age);
            return;
        }
        if ("flame_guard".equals(id)) {
            drawFlameGuard(client, matrices, consumers, camera, payload, age);
            return;
        }
        if ("thermal_edge".equals(id)) {
            drawThermalEdge(client, matrices, consumers, camera, payload, age);
            return;
        }

        // 3. Dash skills (Ember Step, Blazing Afterimage)
        if ("ember_step".equals(id) || "blazing_afterimage".equals(id)) {
            drawDashSkill(matrices, consumers, camera, center, direction, payload, phase, id, age);
            return;
        }

        // 4. Flame Serpent
        if ("flame_serpent".equals(id)) {
            drawFlameSerpent(matrices, consumers, camera, center, direction, payload, phase, age);
            return;
        }

        // 5. Law of Flame
        if ("law_of_flame".equals(id)) {
            drawLawOfFlame(matrices, consumers, camera, center, payload.radius(), age, phase);
            return;
        }

        // 6. Remaining 19 skills
        switch (id) {
            case "fire_bolt" -> drawFireBolt(matrices, consumers, camera, center, direction, phase, age);
            case "ember_needle" -> drawEmberNeedle(matrices, consumers, camera, center, direction, phase, age);
            case "ember_volley" -> drawEmberVolley(matrices, consumers, camera, center, direction, phase, age);
            case "flame_breath" -> drawFlameBreath(matrices, consumers, camera, center, direction, payload.radius(), phase, age);
            case "blazing_burst" -> drawBlazingBurst(matrices, consumers, camera, center, payload.radius(), phase, age);
            case "molten_core" -> drawMoltenMark(client, matrices, consumers, camera, payload, center, direction, age, phase);
            case "cinder_reversal" -> drawCinderReversal(client, matrices, consumers, camera, payload, center, payload.radius(), age, phase);
            case "flame_domain" -> drawFlameDomain(matrices, consumers, camera, center, payload.radius(), age, phase);
            case "falling_ember" -> drawFallingEmber(matrices, consumers, camera, center, direction, payload.radius(), phase, age);
            case "inferno_impact" -> drawInfernoImpact(matrices, consumers, camera, center, payload.radius(), phase, age);
            case "firewall" -> drawFirewall(matrices, consumers, camera, center, direction, payload.radius(), phase, age);
            case "ember_snare" -> drawEmberSnare(matrices, consumers, camera, center, payload.radius(), phase, age);
            case "infernal_ring" -> drawInfernalRing(matrices, consumers, camera, center, payload.radius(), age, phase);
            case "thermal_overload" -> drawThermalOverload(matrices, consumers, camera, center, payload.radius(), age, phase);
            case "solar_core" -> drawSolarCore(matrices, consumers, camera, center, payload.radius(), age, phase);
            case "infernal_prison" -> drawInfernalPrison(matrices, consumers, camera, center, payload.radius(), age, phase);
            case "final_ember" -> drawFinalEmber(matrices, consumers, camera, center, payload.radius(), phase, age);
            default -> drawFallback(matrices, consumers, camera, center, payload.radius(), id, phase);
        }
    }

    // =========================================================================
    // 24. LAW OF FLAME — HỎA CHI PHÁP TẮC (Tier VI Ultimate — Multi-Stage 3D Sovereign Domain & 20m/22m Cataclysm)
    // =========================================================================
    private static void drawWaterSequence(MatrixStack matrices, VertexConsumerProvider consumers,
                                          FireVfxPayload payload, ArcanaSkill skill, Vec3d center,
                                          Vec3d direction, float t, double time, float radius, int detail) {
        VertexConsumer water = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_STILL));
        VertexConsumer bubble = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_BUBBLE));
        VertexConsumer formation = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_FORMATION));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_WATER_RIBBON));
        String key = skill.behaviorKey();
        String phase = payload.phase();
        boolean impact = "impact".equals(phase);
        boolean active = "active".equals(phase) || "area_start".equals(phase);
        boolean prepare = "prepare".equals(phase);
        float pulse = 0.75f + 0.25f * (float) Math.sin(time * 0.22);
        int pale = 0xFFB8F5FF, blue = 0xFF20A9D8;

        if (key.contains("projectile") || key.contains("trajectory") || key.contains("crescent") || key.contains("whip")) {
            // Water attacks begin as a narrow current at the hand, travel as a visibly fluid ribbon,
            // then resolve into an impact crest. This intentionally avoids Fire's magic-circle language.
            float tail = key.contains("trajectory") ? 2.3f : key.contains("whip") ? 1.8f : 1.15f;
            float head = key.contains("crescent") ? 0.44f : key.contains("trajectory") ? 0.52f : 0.28f;
            draw3DTaperedTube(ribbon, matrices, center.subtract(direction.multiply(tail)), center.add(direction.multiply(0.75)),
                    0.05f, head, 10, (float) time * 0.12f, pale, blue, 0.95f, 0.35f);
            draw3DTaperedTube(water, matrices, center.subtract(direction.multiply(tail * 0.55)), center.add(direction.multiply(0.55)),
                    0.04f, head * 0.48f, 8, (float) -time * 0.14f, 0xFFFFFFFF, blue, 0.70f, 0.22f);
            for (int i = 0; i < Math.min(8, detail); i++) {
                double a = i * Math.PI * 2 / Math.min(8, detail) + time * 0.08;
                draw3DSphere(bubble, matrices, center.add(direction.multiply(0.65))
                                .add(Math.cos(a) * 0.35, Math.sin(a) * 0.35, Math.sin(a) * 0.35),
                        0.07f, 4, 5, 0, 0, pale, 0.7f);
            }
            if (impact) {
                float impactRadius = Math.max(0.8f, radius);
                drawGroundDecal(formation, matrices, center.add(0, 0.025, 0), impactRadius,
                        (float) time * 0.018f, pale, 0.78f * (1.0f - t));
                draw3DTorusRing(water, matrices, center, impactRadius * (0.2f + 0.8f * t), 0.10f, 24,
                        (float) time * 0.16f, pale, 0.8f * (1.0f - t));
            }
            return;
        }
        if (key.contains("dash") || key.contains("decoy")) {
            // A wake is directional and follows the dash path; it is not a stationary casting circle.
            draw3DTaperedTube(ribbon, matrices, center.subtract(direction.multiply(1.6)), center.add(direction.multiply(0.45)),
                    0.11f, 0.42f, 10, (float) time * 0.18f, blue, pale, 0.78f, 0.28f);
            draw3DTorusRing(water, matrices, center.add(0, 0.25, 0), Math.max(0.65f, radius * 0.6f), 0.07f, 18,
                    (float) time * 0.20f, pale, 0.66f);
            return;
        }
        if (key.contains("whirlpool") || key.contains("maelstrom")) {
            float ring = Math.max(1.4f, radius) * (prepare ? 0.25f + 0.75f * t : 1.0f);
            drawGroundDecal(formation, matrices, center.add(0, 0.02, 0), ring, (float) -time * 0.04f, blue, 0.70f);
            for (int i = 0; i < 3; i++) {
                float h = 0.45f + i * 0.58f;
                draw3DOrientedTorusRing(ribbon, matrices, center.add(0, h, 0), new Vec3d(0.18, 1, -0.12),
                        ring * (1.0f - i * 0.16f), 0.09f, 28, (float) (time * 0.18 + i), pale, 0.65f);
            }
            return;
        }
        if (key.contains("sky_cascade") || key.contains("cataclysm")) {
            float waveWidth = Math.max(2.5f, radius * 1.5f);
            Vec3d side = new Vec3d(-direction.z, 0, direction.x).normalize();
            for (int i = 0; i < Math.min(9, detail); i++) {
                double offset = waveWidth * (i / (double) (Math.min(9, detail) - 1) - 0.5);
                Vec3d crest = center.add(side.multiply(offset)).add(0, 0.7 + (i & 1) * 0.28, 0);
                draw3DTaperedTube(ribbon, matrices, crest.subtract(direction.multiply(0.8)), crest.add(direction.multiply(1.4)),
                        0.16f, 0.46f, 8, (float) (time * 0.11 + i), blue, pale, 0.85f, 0.55f);
            }
            if (impact) drawGroundDecal(formation, matrices, center.add(0, 0.02, 0), Math.max(2.0f, radius),
                    (float) time * 0.01f, pale, 0.72f * (1.0f - t));
            return;
        }
        if (active || prepare || impact) {
            float ring = Math.max(1.0f, radius) * (prepare ? 0.35f + t * 0.65f : 0.75f + 0.25f * pulse);
            drawGroundDecal(formation, matrices, center.add(0, 0.02, 0), ring, (float) time * 0.025f, pale,
                    (impact ? 1.0f - t : 0.74f) * pulse);
            draw3DTorusRing(ribbon, matrices, center.add(0, 0.11, 0), ring, 0.10f, 32,
                    (float) time * 0.08f, blue, 0.72f);
            draw3DTorusRing(water, matrices, center.add(0, 0.32, 0), ring * 0.64f, 0.08f, 24,
                    (float) -time * 0.12f, pale, 0.62f);
            float pillar = key.contains("geyser") ? Math.max(2.5f, radius * 0.7f) : Math.max(0.7f, Math.min(5.0f, radius * 0.28f));
            drawVerticalCylinder(ribbon, matrices, center.add(0, pillar * 0.5, 0),
                    0.18f + pillar * 0.07f, pillar, 10, pale, 0.48f * pulse);
            for (int i = 0; i < Math.min(12, detail); i++) {
                double a = i * Math.PI * 2 / Math.min(12, detail) + time * 0.04;
                draw3DSphere(bubble, matrices, center.add(Math.cos(a) * ring,
                                0.25 + (i % 3) * 0.35, Math.sin(a) * ring),
                        0.055f, 4, 5, 0, 0, pale, 0.55f);
            }
            return;
        }
        draw3DSphere(water, matrices, center.add(0, 0.5, 0), Math.max(0.35f, radius * 0.22f),
                8, 10, (float) time * 0.08f, 0, pale, 0.7f);
    }

    private static void drawLawOfFlame(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                      Vec3d center, float radius, long age, String phase) {
        float r = Math.max(5.0f, radius);
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer coreBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
        VertexConsumer waveBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer beamBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer burstBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flashBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer smokeBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));
        VertexConsumer sparkBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        float exactAge = smoothAge(age);
        float wTime = (float) smoothWorldTime(age);

        // =====================================================================
        // STAGE 3: KÍCH NỔ PHÁP TẮC (impact — Apocalyptic 20m Supernova Dome + 3D Tidal Torus + 12x 22.0m Heaven Pillars)
        // =====================================================================
        if ("impact".equals(phase)) {
            float t = Math.min(1.0f, exactAge / 26.0f);
            float easeOut = 1.0f - (1.0f - t) * (1.0f - t);
            float fade = Math.max(0.05f, 1.0f - t * 0.90f);

            // 1. Scorched 32m Grand Formation Aftermath Seals & 3D Star Spokes
            drawGroundDecal(runesBuf, matrices, center.add(0, 0.02, 0), r * 1.02f, exactAge * 0.03f, 0xFFFF6A2F, 0.90f * fade);
            drawGroundDecal(runesBuf, matrices, center.add(0, 0.35, 0), r * 0.68f, -exactAge * 0.05f, 0xFFFFB333, 0.85f * fade);
            drawGroundDecal(coreBuf, matrices, center.add(0, 0.08, 0), Math.min(14.0f, r * 0.42f), -exactAge * 0.06f, 0xFFFFF4B8, 0.96f * fade);

            // 2. Sóng đại hồng thủy lửa Torus 3D (3-Layer Colossal Tidal Fire Torus Waves sweeping across 32m radius)
            draw3DTorusRing(waveBuf, matrices, center.add(0, 0.45, 0),
                    r * (0.12f + 0.92f * easeOut), 1.65f, 36, exactAge * 0.14f, 0xFFFFF4B8, 0.98f * fade);
            draw3DTorusRing(waveBuf, matrices, center.add(0, 1.85, 0),
                    r * (0.08f + 0.82f * easeOut), 1.15f, 32, -exactAge * 0.18f, 0xFFFF6A2F, 0.92f * fade);
            draw3DTorusRing(coreBuf, matrices, center.add(0, 3.60, 0),
                    r * (0.06f + 0.70f * easeOut), 0.78f, 28, exactAge * 0.22f, 0xFFFFD700, 0.88f * fade);

            // 3. Vòm cầu siêu tân tinh rộng tới 20m (TEX_EXPLOSION_BURST + TEX_IMPACT_FLASH)
            Vec3d novaCenter = center.add(0, 3.2, 0);
            float domeRadius = Math.min(20.0f, 6.5f + 13.5f * easeOut);
            if (exactAge <= 8.0f) {
                float flashFade = 1.0f - exactAge / 8.5f;
                draw3DSphere(flashBuf, matrices, novaCenter, Math.min(16.0f, domeRadius * 0.80f),
                        14, 18, -exactAge * 0.25f, exactAge * 0.15f, 0xFFFFFFFF, 1.0f * flashFade);
            }
            draw3DSphere(flashBuf, matrices, novaCenter, domeRadius * 0.86f,
                    14, 18, -exactAge * 0.18f, exactAge * 0.10f, 0xFFFFF4B8, 0.92f * fade);
            draw3DSphere(burstBuf, matrices, novaCenter, domeRadius,
                    16, 20, exactAge * 0.15f, -exactAge * 0.09f, 0xFFFF8A22, 0.95f * fade);
            draw3DSphere(coreBuf, matrices, novaCenter, domeRadius * 0.94f,
                    12, 16, -exactAge * 0.20f, -exactAge * 0.12f, 0xFFFFD700, 0.78f * fade);
            draw3DSphere(smokeBuf, matrices, center.add(0, 3.8, 0), Math.min(22.0f, domeRadius * 1.10f),
                    12, 16, exactAge * 0.08f, -exactAge * 0.06f, 0xFF8C1D22, 0.48f * fade);

            // Intersecting 3D Gyroscopic Supernova Shock Rings slicing around the 20m dome
            draw3DOrientedTorusRing(waveBuf, matrices, novaCenter, new Vec3d(0.38, 1.0, -0.25),
                    domeRadius * 1.08f, 0.72f, 32, exactAge * 0.22f, 0xFFFFF4B8, 0.92f * fade);
            draw3DOrientedTorusRing(coreBuf, matrices, novaCenter, new Vec3d(-0.32, 1.0, 0.42),
                    domeRadius * 1.16f, 0.54f, 30, -exactAge * 0.26f, 0xFFFF9B26, 0.88f * fade);

            // Central Heaven-Piercing Sovereign Pillar (22.0m) + Ascending Crown Halo
            drawTaperedColumn(beamBuf, matrices, center, 2.85f, 22.0f, 14, 0xFFFFB333, 0.94f * fade);
            drawVerticalCylinder(beamBuf, matrices, center, 1.45f, 22.0f, 10, 0xFFFFFFFF, 0.98f * fade);
            draw3DTorusRing(waveBuf, matrices, center.add(0, 12.0 + 8.0 * easeOut, 0),
                    Math.min(18.0f, 5.0f + 11.0f * easeOut), 0.65f, 28, -exactAge * 0.20f, 0xFFFFE066, 0.90f * fade);

            // 4. 12 cột thiên trụ cao 22.0m (TEX_ENERGY_BEAM) bùng lên dọc theo đại trận
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6.0 + exactAge * 0.03;
                double ringRatio = (i % 2 == 0) ? (0.32 + 0.58 * easeOut) : (0.18 + 0.48 * easeOut);
                double dist = r * ringRatio;
                Vec3d p = center.add(Math.cos(a) * dist, 0, Math.sin(a) * dist);

                // Radial ground magma-law fissure beam from center to each erupting pillar
                draw3DTaperedTube(beamBuf, matrices, center.add(0, 0.25, 0), p.add(0, 0.25, 0),
                        0.62f, 0.35f, 6, exactAge * 0.2f + i, 0xFFFFFFFF, 0xFFFF6A2F, 0.90f * fade, 0.82f * fade);

                // 22.0m Heaven-Piercing Pillar (Outer Blaze Sheath + White-Hot Core + Crown Sphere)
                drawTaperedColumn(beamBuf, matrices, p, 1.65f, 22.0f, 10, 0xFFFF9B26, 0.92f * fade);
                drawVerticalCylinder(beamBuf, matrices, p, 0.82f, 22.0f, 8, 0xFFFFFFFF, 0.96f * fade);
                draw3DTorusRing(waveBuf, matrices, p.add(0, 0.25, 0),
                        2.8f * (0.4f + 0.6f * easeOut), 0.38f, 16, (float) a + exactAge * 0.25f, 0xFFFFF4B8, 0.92f * fade);
                draw3DSphere(burstBuf, matrices, p.add(0, 21.5, 0), 1.45f * fade, 8, 10, exactAge * 0.2f, 0f, 0xFFFFE066, 0.88f * fade);

                // Erupting 3D Voxel Rune Monolith Shards spiraling up each 22m pillar
                double shardY1 = 1.8 + 16.5 * easeOut + (i % 3) * 1.2;
                double shardY2 = 0.8 + 11.0 * easeOut + ((i + 1) % 3) * 1.5;
                draw3DVoxelBox(coreBuf, matrices, p.add(Math.cos(a + exactAge * 0.2) * 1.2, shardY1, Math.sin(a + exactAge * 0.2) * 1.2),
                        0.58f, 0.95f, 0.58f, exactAge * 0.32f + i, (float) a, exactAge * 0.22f, 0xFFFFF4B8, 0.94f * fade);
                draw3DVoxelBox(runesBuf, matrices, p.add(-Math.cos(a) * 0.9, shardY2, -Math.sin(a) * 0.9),
                        0.45f, 0.75f, 0.45f, -exactAge * 0.28f, (float) a, exactAge * 0.18f, 0xFFFF9B26, 0.90f * fade);
            }
            return;
        }

        // =====================================================================
        // STAGE 1 & 2: ĐẠI TRẬN 6 TẦNG (prepare = 5s Cast Awakening / cast & active = 5s Active Law Domain)
        // =====================================================================
        boolean isPrepare = "prepare".equals(phase);
        float prepProg = isPrepare ? Math.min(1.0f, Math.max(0.08f, exactAge / 100.0f)) : 1.0f;
        // Smooth ease-out curve for the 100-tick (5.0s) cast unfolding
        float unfold = isPrepare ? (1.0f - (1.0f - prepProg) * (1.0f - prepProg)) : 1.0f;
        float alpha = isPrepare ? (0.72f + 0.26f * prepProg) : 0.96f;
        float pulse = 1.0f + 0.09f * (float) Math.sin(wTime * 0.25);

        // Opening Activation Shockwave when the 5s cast completes and the domain locks in (first 18 ticks of cast/active)
        if (!isPrepare && exactAge <= 18.0f) {
            float openT = exactAge / 18.0f;
            float openFade = 1.0f - openT;
            draw3DTorusRing(waveBuf, matrices, center.add(0, 0.35, 0),
                    r * (0.08f + 0.92f * openT), 1.15f, 36, exactAge * 0.18f, 0xFFFFFFFF, 0.95f * openFade);
            draw3DTorusRing(coreBuf, matrices, center.add(0, 1.40, 0),
                    r * (0.05f + 0.78f * openT), 0.75f, 30, -exactAge * 0.22f, 0xFFFFD700, 0.90f * openFade);
            if (exactAge <= 6.0f) {
                draw3DSphere(flashBuf, matrices, center.add(0, 3.2, 0), 5.5f * (1.0f - exactAge / 6.5f),
                        12, 16, exactAge * 0.2f, 0f, 0xFFFFFFFF, 0.96f);
            }
        }

        // ---------------------------------------------------------------------
        // TẦNG 1, 2, 3: 3 tầng vòng đại cổ ngữ (TEX_FORMATION_RUNES) và vành Torus 3D (TEX_IMPACT_SHOCKWAVE)
        // xếp chồng ở độ cao 0.02m, 0.35m, 0.75m xoay ngược chiều nhau + Mạch Pháp Tắc 3D nối các đỉnh.
        // ---------------------------------------------------------------------
        float spinBoost = isPrepare ? (1.0f + 1.5f * (1.0f - prepProg)) : 1.0f;
        float outerRot = wTime * 0.018f * spinBoost;
        float midRot   = -wTime * 0.032f * spinBoost;
        float innerRot = wTime * 0.048f * spinBoost;

        float rTier1 = r * (isPrepare ? (0.25f + 0.75f * unfold) : 1.0f);
        float rTier2 = r * 0.68f * (isPrepare ? (0.20f + 0.80f * unfold) : 1.0f);
        float rTier3 = r * 0.36f * (isPrepare ? (0.15f + 0.85f * unfold) : 1.0f);

        // Tier 1 (y + 0.02m — Outer 32m Grand Perimeter Ring, clockwise)
        drawGroundDecal(runesBuf, matrices, center.add(0, 0.02, 0), rTier1, outerRot, 0xFFFFB333, alpha * 0.92f);
        draw3DTorusRing(waveBuf, matrices, center.add(0, 0.02, 0), rTier1 * 0.97f, 0.68f, 36, outerRot, 0xFFFF9B26, alpha * 0.94f);
        draw3DTorusRing(coreBuf, matrices, center.add(0, 0.02, 0), rTier1 * 0.88f, 0.36f, 32, -outerRot * 0.8f, 0xFFFFE066, alpha * 0.88f);

        // Tier 2 (y + 0.35m — Middle Sovereign Law Ring, counter-clockwise)
        drawGroundDecal(runesBuf, matrices, center.add(0, 0.35, 0), rTier2, midRot, 0xFFFF8A22, alpha * 0.90f);
        draw3DTorusRing(waveBuf, matrices, center.add(0, 0.35, 0), rTier2, 0.52f, 32, midRot, 0xFFF2541B, alpha * 0.90f);
        draw3DTorusRing(coreBuf, matrices, center.add(0, 0.35, 0), rTier2 * 0.78f, 0.28f, 28, -midRot * 1.2f, 0xFFFFB333, alpha * 0.84f);

        // Tier 3 (y + 0.75m — Inner Sanctum Ring, clockwise)
        drawGroundDecal(runesBuf, matrices, center.add(0, 0.75, 0), rTier3, innerRot, 0xFFFF6A2F, alpha * 0.94f);
        draw3DTorusRing(waveBuf, matrices, center.add(0, 0.75, 0), rTier3, 0.42f, 28, innerRot, 0xFFFFD700, alpha * 0.92f);
        draw3DTorusRing(coreBuf, matrices, center.add(0, 0.75, 0), rTier3 * 0.65f, 0.24f, 24, -innerRot * 1.3f, 0xFFFFFFFF, alpha * 0.88f);

        // 3D Octagram Star Conduits on Tier 1 & Tier 3 so the formation has true 3D glowing geometry on any terrain
        for (int i = 0; i < 8; i++) {
            double a0 = outerRot + i * Math.PI / 4.0;
            double a1 = outerRot + ((i + 3) % 8) * Math.PI / 4.0;
            Vec3d p0 = center.add(Math.cos(a0) * (rTier1 * 0.88), 0.14, Math.sin(a0) * (rTier1 * 0.88));
            Vec3d p1 = center.add(Math.cos(a1) * (rTier1 * 0.88), 0.14, Math.sin(a1) * (rTier1 * 0.88));
            draw3DTaperedTube(beamBuf, matrices, p0, p1, 0.22f, 0.22f, 5, wTime * 0.1f + i,
                    0xFFFFD700, 0xFFFF6A2F, alpha * 0.82f, alpha * 0.82f);

            // Inner sanctum radial law spokes (y + 0.75m -> y + 0.08m Mandala)
            double ia = innerRot + i * Math.PI / 4.0;
            Vec3d inRim = center.add(Math.cos(ia) * rTier3, 0.75, Math.sin(ia) * rTier3);
            Vec3d inHub = center.add(Math.cos(ia) * (rTier3 * 0.32), 0.18, Math.sin(ia) * (rTier3 * 0.32));
            draw3DTaperedTube(beamBuf, matrices, inRim, inHub, 0.18f, 0.26f, 5, -wTime * 0.15f + i,
                    0xFFFFE066, 0xFFFFFFFF, alpha * 0.88f, alpha * 0.94f);
        }

        // ---------------------------------------------------------------------
        // TẦNG 4: Quả cầu Thái Dương Pháp Tắc 3D (TEX_FORMATION_CORE) lơ lửng ở y + 3.2m trên tâm Mandala
        // ---------------------------------------------------------------------
        float coreRot = -wTime * 0.065f;
        double coreHeight = isPrepare ? (1.1 + 2.1 * unfold) : 3.2;
        Vec3d apexPos = center.add(0, coreHeight, 0);
        float coreScale = (isPrepare ? (0.45f + 0.55f * unfold) : 1.0f) * pulse;

        // Ground Sacred Mandala directly beneath the Sovereign Sphere
        float mandalaRadius = Math.min(9.5f, r * 0.26f) * coreScale;
        drawGroundDecal(coreBuf, matrices, center.add(0, 0.08, 0), mandalaRadius, coreRot, 0xFFFFE066, 0.98f);
        drawGroundDecal(runesBuf, matrices, center.add(0, 0.11, 0), mandalaRadius * 0.72f, -coreRot * 1.4f, 0xFFFFFFFF, 0.94f);
        draw3DTorusRing(waveBuf, matrices, center.add(0, 0.16, 0), mandalaRadius * 0.92f, 0.34f, 24, coreRot, 0xFFFF9B26, 0.94f * alpha);

        // Central Sovereign Conduit Pillar linking Mandala (y + 0.05m) through the y + 3.2m Core up to y + 9.5m
        drawTaperedColumn(beamBuf, matrices, center.add(0, 0.05, 0), 0.95f * coreScale, (float) (coreHeight + 6.2f * unfold), 10, 0xFFFFB333, 0.88f * alpha);
        drawVerticalCylinder(beamBuf, matrices, center.add(0, 0.05, 0), 0.42f * coreScale, (float) (coreHeight + 6.5f * unfold), 8, 0xFFFFFFFF, 0.95f * alpha);

        // 4 Nested 3D Spheres at y + 3.2m (White Law Nucleus -> Energy Photosphere -> Thái Dương Pháp Tắc Core -> Crimson Corona)
        draw3DSphere(flashBuf, matrices, apexPos, 1.05f * coreScale, 10, 14, wTime * 0.18f, -wTime * 0.12f, 0xFFFFFFFF, 0.99f);
        draw3DSphere(beamBuf, matrices, apexPos, 1.65f * coreScale, 12, 16, wTime * 0.12f, wTime * 0.08f, 0xFFFFF4B8, 0.96f);
        draw3DSphere(coreBuf, matrices, apexPos, 2.45f * coreScale, 14, 18, -wTime * 0.09f, wTime * 0.05f, 0xFFFFB333, 0.92f);
        draw3DSphere(burstBuf, matrices, apexPos, 2.95f * coreScale, 12, 16, wTime * 0.06f, -wTime * 0.06f, 0xFFFF6A2F, 0.58f * alpha);
        draw3DSphere(smokeBuf, matrices, apexPos, 3.45f * coreScale, 10, 14, -wTime * 0.04f, wTime * 0.04f, 0xFF8C1D22, 0.38f * alpha);

        // 3 Tilted 3D Gyroscopic Armillary Law Rings + 1 Horizontal Sovereign Halo around y + 3.2m
        Vec3d axis1 = new Vec3d(Math.sin(wTime * 0.07) * 0.52, 1.0, Math.cos(wTime * 0.07) * 0.52);
        Vec3d axis2 = new Vec3d(1.0, Math.sin(wTime * 0.08) * 0.60, -Math.cos(wTime * 0.08) * 0.60);
        Vec3d axis3 = new Vec3d(-Math.cos(wTime * 0.06) * 0.70, 0.75, Math.sin(wTime * 0.06) * 0.70);
        draw3DOrientedTorusRing(coreBuf, matrices, apexPos, axis1, 3.65f * coreScale, 0.26f, 24, wTime * 0.16f, 0xFFFFFFFF, 0.95f * alpha);
        draw3DOrientedTorusRing(runesBuf, matrices, apexPos, axis2, 4.35f * coreScale, 0.24f, 24, -wTime * 0.14f, 0xFFFFE066, 0.90f * alpha);
        draw3DOrientedTorusRing(waveBuf, matrices, apexPos, axis3, 5.05f * coreScale, 0.22f, 24, wTime * 0.12f, 0xFFFF6A2F, 0.86f * alpha);
        draw3DTorusRing(coreBuf, matrices, apexPos, 5.85f * coreScale, 0.20f, 28, -wTime * 0.08f, 0xFFFFD700, 0.84f * alpha);

        // 8 Orbiting 3D Voxel Law Seals revolving around the y + 3.2m Thái Dương Pháp Tắc Sphere
        for (int i = 0; i < 8; i++) {
            double sa = -wTime * 0.09 + i * Math.PI / 4.0;
            double sy = Math.sin(wTime * 0.18 + i) * 0.55;
            Vec3d sealPos = apexPos.add(Math.cos(sa) * (5.85 * coreScale), sy, Math.sin(sa) * (5.85 * coreScale));
            draw3DVoxelBox(coreBuf, matrices, sealPos, 0.32f * coreScale, 0.52f * coreScale, 0.32f * coreScale,
                    (float) -sa, wTime * 0.15f, 0f, 0xFFFFF4B8, 0.95f * alpha);
        }

        // ---------------------------------------------------------------------
        // TẦNG 5: 8 cột trụ Pháp Tắc vòng ngoài kèm 8 bia đá cổ ngữ 3D (draw3DVoxelBox) bay lên xuống
        //       + 6 cột trụ vòng trong (TEX_ENERGY_BEAM) + Mạng lưới xích năng lượng Pháp Tắc
        // ---------------------------------------------------------------------
        float pillarHeight = Math.max(8.0f, r * 0.48f) * unfold;
        Vec3d[] outerNodes = new Vec3d[8];
        for (int i = 0; i < 8; i++) {
            double angle = outerRot + i * Math.PI / 4.0;
            outerNodes[i] = center.add(Math.cos(angle) * (rTier1 * 0.88), 0.05, Math.sin(angle) * (rTier1 * 0.88));
        }

        for (int i = 0; i < 8; i++) {
            double angle = outerRot + i * Math.PI / 4.0;
            Vec3d nodePos = outerNodes[i];
            Vec3d nextNode = outerNodes[(i + 1) % 8];

            // Pillar base rune seal & 3D Torus pedestal
            drawGroundDecal(runesBuf, matrices, nodePos.add(0, 0.02, 0), 2.85f, -outerRot * 2.0f + i, 0xFFFFD700, 0.92f * alpha);
            draw3DTorusRing(waveBuf, matrices, nodePos.add(0, 0.18, 0), 1.85f, 0.28f, 16, wTime * 0.10f + i, 0xFFFF9B26, 0.90f * alpha);

            // Colossal Outer Law Pillar (Outer Golden Sheath + White-Hot Core Cylinder)
            drawTaperedColumn(beamBuf, matrices, nodePos, 1.18f, pillarHeight, 10, 0xFFFFB333, 0.88f * alpha);
            drawVerticalCylinder(beamBuf, matrices, nodePos, 0.56f, pillarHeight * 1.04f, 8, 0xFFFFFFFF, 0.94f * alpha);

            // 8 Sculpted 3D Voxel Rune Steles (Bia đá cổ ngữ 3D — Multi-block Monolith) bobbing up and down
            double bobOffset = 2.6 + Math.sin(wTime * 0.2 + i) * 0.55;
            Vec3d stelePos = nodePos.add(0, bobOffset, 0);
            float steleYaw = (float) -angle;
            float stelePitch = (float) Math.sin(wTime * 0.12 + i) * 0.12f;
            // Main monolith tablet body
            draw3DVoxelBox(coreBuf, matrices, stelePos,
                    0.78f, 1.55f, 0.42f, steleYaw, stelePitch, 0f, 0xFFFFE066, 0.96f * alpha);
            // Upper & lower carved rune capitals
            draw3DVoxelBox(runesBuf, matrices, stelePos.add(0, 1.38, 0),
                    0.96f, 0.24f, 0.56f, steleYaw, stelePitch, 0f, 0xFFFF6A2F, 0.94f * alpha);
            draw3DVoxelBox(runesBuf, matrices, stelePos.subtract(0, 1.38, 0),
                    0.96f, 0.24f, 0.56f, steleYaw, stelePitch, 0f, 0xFFFF6A2F, 0.94f * alpha);
            // Glowing white-hot inner law tablet core
            draw3DVoxelBox(flashBuf, matrices, stelePos,
                    0.42f, 1.15f, 0.50f, steleYaw, stelePitch, 0f, 0xFFFFFFFF, 0.92f * alpha);

            // Overhead Energy Tether linking each Outer Stele/Pillar to the central y + 3.2m Thái Dương Pháp Tắc Core
            Vec3d pillarCrown = nodePos.add(0, pillarHeight * 0.72, 0);
            draw3DTaperedTube(beamBuf, matrices, pillarCrown, apexPos, 0.34f, 0.18f, 6, wTime * 0.2f + i,
                    0xFFFF9B26, 0xFFFFFFFF, 0.80f * alpha, 0.94f * alpha);

            // Perimeter Law Barrier Beam connecting adjacent outer pillars at mid-height
            draw3DTaperedTube(beamBuf, matrices, stelePos, nextNode.add(0, 2.6 + Math.sin(wTime * 0.2 + ((i + 1) % 8)) * 0.55, 0),
                    0.22f, 0.22f, 5, wTime * 0.15f, 0xFFFFD700, 0xFFFF6A2F, 0.78f * alpha, 0.78f * alpha);

            // Rising 3D voxel ember sparks spiraling up each outer pillar
            for (int s = 0; s < 2; s++) {
                double cyc = ((wTime * 0.045 + i * 0.125 + s * 0.5) % 1.0);
                double spAngle = angle + cyc * Math.PI * 2.0;
                Vec3d sparkPos = nodePos.add(Math.cos(spAngle) * 1.35, 0.6 + cyc * pillarHeight * 0.90, Math.sin(spAngle) * 1.35);
                draw3DVoxelBox(sparkBuf, matrices, sparkPos,
                        0.18f, 0.18f, 0.18f, wTime * 0.28f + i, i + s, 0f, 0xFFFFF4B8, (float) (0.95 * (1.0 - cyc)));
            }
        }

        // 6 Inner Law Conduit Pillars (TEX_ENERGY_BEAM) at r * 0.52 counter-rotating with Tier 2
        float innerPillarH = pillarHeight * 0.74f;
        Vec3d[] innerNodes = new Vec3d[6];
        for (int i = 0; i < 6; i++) {
            double angle = midRot + i * Math.PI / 3.0;
            innerNodes[i] = center.add(Math.cos(angle) * (r * 0.52 * (isPrepare ? (0.20f + 0.80f * unfold) : 1.0f)),
                    0.05, Math.sin(angle) * (r * 0.52 * (isPrepare ? (0.20f + 0.80f * unfold) : 1.0f)));
        }
        for (int i = 0; i < 6; i++) {
            double angle = midRot + i * Math.PI / 3.0;
            Vec3d innerNode = innerNodes[i];
            Vec3d nextInner = innerNodes[(i + 1) % 6];

            drawGroundDecal(coreBuf, matrices, innerNode.add(0, 0.03, 0), 1.95f, midRot * 2.0f - i, 0xFFFFE066, 0.88f * alpha);
            drawTaperedColumn(beamBuf, matrices, innerNode, 0.82f, innerPillarH, 8, 0xFFFF8A22, 0.85f * alpha);
            drawVerticalCylinder(beamBuf, matrices, innerNode, 0.38f, innerPillarH * 1.04f, 6, 0xFFFFF4B8, 0.92f * alpha);

            // Floating 3D Voxel Obelisk Node on each inner pillar + Hexagram Law Conduit to the central core
            Vec3d innerStele = innerNode.add(0, 1.85 + Math.cos(wTime * 0.22 + i) * 0.42, 0);
            draw3DVoxelBox(coreBuf, matrices, innerStele,
                    0.52f, 0.98f, 0.52f, (float) -angle, -wTime * 0.10f, 0f, 0xFFFFD700, 0.94f * alpha);
            draw3DTaperedTube(beamBuf, matrices, innerStele, apexPos, 0.26f, 0.15f, 5, -wTime * 0.22f + i,
                    0xFFFFE066, 0xFFFFFFFF, 0.82f * alpha, 0.92f * alpha);
            draw3DTaperedTube(beamBuf, matrices, innerStele, nextInner.add(0, 1.85 + Math.cos(wTime * 0.22 + ((i + 1) % 6)) * 0.42, 0),
                    0.18f, 0.18f, 5, -wTime * 0.15f, 0xFFFF9B26, 0xFFFFE066, 0.75f * alpha, 0.75f * alpha);
        }

        // ---------------------------------------------------------------------
        // TẦNG 6: Sóng xung kích Torus 3D quét định kỳ từ tâm ra rìa 32 blocks mỗi 30 ticks
        // ---------------------------------------------------------------------
        float waveProgress = (wTime % 30.0f) / 30.0f;
        float waveRadius = Math.max(0.5f, r * waveProgress);
        float waveAlpha = (1.0f - waveProgress * 0.82f) * alpha * 0.94f;
        draw3DTorusRing(waveBuf, matrices, center.add(0, 0.28, 0), waveRadius, 0.62f, 32, wTime * 0.06f, 0xFFFF6A2F, waveAlpha);
        draw3DTorusRing(coreBuf, matrices, center.add(0, 0.58, 0), waveRadius * 0.96f, 0.34f, 28, -wTime * 0.08f, 0xFFFFF4B8, waveAlpha * 0.85f);

        // Secondary harmonic pulse wave offset by 15 ticks so the 32m domain continuously ripples with fire law
        float secondWaveProg = ((wTime + 15.0f) % 30.0f) / 30.0f;
        float secondWaveRadius = Math.max(0.5f, r * secondWaveProg);
        float secondWaveAlpha = (1.0f - secondWaveProg * 0.85f) * alpha * 0.78f;
        draw3DTorusRing(waveBuf, matrices, center.add(0, 0.42, 0), secondWaveRadius, 0.44f, 28, -wTime * 0.06f, 0xFFFFB333, secondWaveAlpha);
    }

    // =========================================================================
    // B. FLAME SERPENT (Blockbench 5.0 Articulated 242-Cube Dragon + Launch/Travel/Impact/Dissipate Animations)
    // =========================================================================
    private static void drawFlameSerpent(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                        Vec3d center, Vec3d direction, FireVfxPayload payload, String phase, long age) {
        VertexConsumer sparkBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer teleBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer waveBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer beamBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));

        Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
        Vec3d refUp = Math.abs(dir.y) > 0.92 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d side = dir.crossProduct(refUp).normalize();
        Vec3d up = side.crossProduct(dir).normalize();
        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        if ("prepare".equals(phase)) {
            // Summoning Dragon Gate Portal during cast wind-up: 3D Vertical Gate Rings + Coiling Pre-Emerge Neck
            drawGroundDecal(runesBuf, matrices, center.add(0, 0.05, 0), 2.8f, (float) (worldTime * 0.12), 0xFFFFD700, 0.92f);
            draw3DOrientedTorusRing(waveBuf, matrices, center.add(0, 1.2, 0), dir, 2.35f, 0.28f, 22, (float) (worldTime * 0.22), 0xFFFFD700, 0.95f);
            draw3DOrientedTorusRing(runesBuf, matrices, center.add(dir.multiply(0.45)).add(0, 1.2, 0), dir, 1.65f, 0.20f, 20, (float) (-worldTime * 0.28), 0xFFFF6A2F, 0.90f);
            drawTaperedColumn(beamBuf, matrices, center, 1.15f, 4.8f, 10, 0xFFFF6A2F, 0.85f);
            return;
        }

        if ("impact".equals(phase)) {
            // Flame Serpent Impact Choreography:
            // - Per-target hit (<20 ticks): X-shaped fang cleave arcs oriented along the dragon's flight vector + searing bite flash + flying scale embers.
            // - Final detonation (>=20 ticks): Dragon head lunges through (via SerpentTrail Impact->Dissipate animation), while a 3-ring dragon-breath shockwave,
            //   fang slash arcs, central fire geyser, and corridor ground fire patches erupt across the impact zone!
            VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
            VertexConsumer slash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_SLASH));
            VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
            VertexConsumer smoke = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));
            boolean finalBlow = payload.durationTicks() >= 20;
            float rScale = Math.max(1.8f, payload.radius()) * (finalBlow ? 1.15f : 0.85f);
            float maxAge = finalBlow ? 26.0f : 16.0f;
            float t = Math.min(1.0f, exactAge / maxAge);
            float fade = 1.0f - t;
            int hot = lerpColor(0xFFFFF4B8, 0xFFFF6A2F, Math.min(1.0f, t * 1.8f));

            if (exactAge <= 4.0f) {
                draw3DSphere(flash, matrices, center, rScale * 0.42f, 8, 12, 0f, 0f, 0xFFFFFFFF, 0.96f * (1.0f - exactAge / 4.5f));
            }
            // Twin crossing Dragon-Fang Slash Arcs along the flight direction
            float slashR = rScale * (0.55f + 0.65f * t);
            draw3DOrientedTorusRing(slash, matrices, center, dir.add(side.add(up).normalize().multiply(0.42)), slashR, 0.22f, 20, exactAge * 0.25f + 0.6f, hot, 0.92f * fade);
            draw3DOrientedTorusRing(slash, matrices, center, dir.add(side.subtract(up).normalize().multiply(0.42)), slashR, 0.22f, 20, -exactAge * 0.25f - 0.6f, hot, 0.92f * fade);
            // Forward directional sonic-fire ring punched by the dragon's jaws
            draw3DOrientedTorusRing(waveBuf, matrices, center.add(dir.multiply(0.8 * t)), dir, rScale * (0.45f + 0.75f * t), 0.24f, 20, exactAge * 0.3f, 0xFFFFE066, 0.90f * fade);

            if (finalBlow) {
                double groundY = resolveGroundY(center.x, center.y - 1.0, center.z);
                Vec3d ground = new Vec3d(center.x, groundY, center.z);
                drawGroundDecal(runesBuf, matrices, ground.add(0, 0.04, 0), rScale * 1.35f, exactAge * 0.04f, 0xFFFF9B26, 0.85f * fade);
                drawGroundDecal(teleBuf, matrices, ground.add(0, 0.03, 0), rScale * 1.55f, -0.3f, 0xFF8C1D22, 0.72f * fade);
                draw3DTorusRing(waveBuf, matrices, ground.add(0, 0.22, 0), rScale * (0.45f + 1.45f * t), 0.36f, 26, exactAge * 0.15f, 0xFFFF9B26, 0.92f * fade);
                draw3DTorusRing(waveBuf, matrices, ground.add(0, 1.15, 0), rScale * (0.35f + 1.05f * t), 0.26f, 22, -exactAge * 0.2f, 0xFFFF3D2E, 0.84f * fade);
                draw3DSphere(burst, matrices, center, rScale * (0.48f + 0.45f * t), 10, 14, exactAge * 0.2f, 0f, 0xFFFF6A2F, 0.88f * fade);
                drawTaperedColumn(beamBuf, matrices, ground, rScale * 0.38f, 6.2f * (0.55f + 0.45f * fade), 10, hot, 0.88f * fade);
                // 8 dispersing dragon-scale ember shards spiraling outward
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI * 0.25 + exactAge * 0.12;
                    double dist = rScale * (0.3 + 1.25 * t);
                    double arcY = 0.5 + 3.2 * t * (1.0 - t) * (1.0 + (i & 1) * 0.35);
                    draw3DVoxelBox(sparkBuf, matrices, ground.add(Math.cos(a) * dist, arcY, Math.sin(a) * dist),
                            0.14f, 0.14f, 0.22f, (float) a, exactAge * 0.35f, i, 0xFFFFF4B8, fade);
                }
            } else {
                for (int i = 0; i < 5; i++) {
                    double a = i * (Math.PI * 2.0 / 5.0) + exactAge * 0.18;
                    Vec3d sp = center.add(dir.multiply(0.5 * t)).add(side.multiply(Math.cos(a) * rScale * 0.7 * t)).add(up.multiply(Math.sin(a) * rScale * 0.7 * t));
                    draw3DVoxelBox(sparkBuf, matrices, sp, 0.11f, 0.11f, 0.16f, exactAge * 0.4f, (float) a, 0f, 0xFFFFF4B8, fade);
                }
            }
            draw3DSphere(smoke, matrices, center.add(0, 0.65 * t, 0), rScale * (0.52f + 0.65f * t), 8, 12, exactAge * 0.06f, 0f, 0xFF8C1D22, 0.38f * fade);
            return;
        }
    }

    /** Finds the live serpent whose head is closest to {@code pos} and moving the same way. */
    private static SerpentTrail findSerpent(Vec3d pos, Vec3d dir, long instanceId) {
        SerpentTrail best = null;
        double bestDist = 25.0;
        Vec3d nd = dir == null || dir.lengthSquared() < 1.0E-4 ? null : dir.normalize();
        for (SerpentTrail trail : SERPENTS) {
            if (trail.instanceId != instanceId || trail.deathTick >= 0 || trail.points.isEmpty()) {
                continue;
            }
            double d = trail.head().squaredDistanceTo(pos);
            if (d < bestDist && (nd == null || trail.dir.dotProduct(nd) > 0.85)) {
                bestDist = d;
                best = trail;
            }
        }
        return best;
    }

    /**
     * FLAME SERPENT travel & impact follow-through phase using the Blockbench 5.0 model
     * ({@link FlameSerpentBbModel}).
     * <ul>
     *   <li>First 10 ticks: {@code Launch} animation blended with {@code Travel} as the dragon uncoils out of the summon gate.</li>
     *   <li>Flight: Looping {@code Travel} animation while the 18 body segments, 18 inner cores, flame layers, head, horns, jaws, and tail bend along the recorded world-space trajectory ({@link SerpentTrail}).</li>
     *   <li>Impact ({@code trail.deathTick >= 0}): Plays {@code Impact} (head lunges forward +4.3 units, jaws snap, inner core flares) followed by {@code Dissipate} as the body disperses into embers.</li>
     * </ul>
     */
    private static void drawSerpentTrail(MatrixStack matrices, VertexConsumerProvider consumers,
                                         SerpentTrail trail, long now, float tickDelta) {
        if (trail.points.isEmpty()) {
            return;
        }
        VertexConsumer atlasBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_SERPENT_ATLAS));
        VertexConsumer trailBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_TRAIL));
        VertexConsumer sparkBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer waveBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));

        float time = now + tickDelta;
        float lifeAge = Math.max(0.0f, time - trail.spawnTick);
        float deathAge = trail.deathTick >= 0 ? Math.max(0.0f, time - trail.deathTick) : -1.0f;
        float dissolve = deathAge >= 0.0f ? Math.max(0.0f, 1.0f - deathAge / 24.0f) : 1.0f;
        if (dissolve <= 0.01f) {
            return;
        }
        Vec3d dir = trail.dir;
        Vec3d refUp = Math.abs(dir.y) > 0.92 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d side = dir.crossProduct(refUp).normalize();
        Vec3d up = side.crossProduct(dir).normalize();

        // 1. Summon gate (prepare -> emergence): two counter-rotating rune rings at the cast origin.
        if (lifeAge < 12.0f) {
            float g = lifeAge / 12.0f;
            Vec3d gate = trail.origin.add(dir.multiply(0.4));
            draw3DOrientedTorusRing(runesBuf, matrices, gate, dir, 1.85f * (1.0f - 0.25f * g), 0.14f, 24, time * 0.25f, 0xFFFFD700, 0.88f * (1.0f - g));
            draw3DOrientedTorusRing(waveBuf, matrices, gate.add(dir.multiply(0.25)), dir, 1.25f, 0.10f, 20, -time * 0.32f, 0xFFFF6A2F, 0.75f * (1.0f - g));
        }

        // 2. Interpolated head position (smooth between 20 Hz server packets; lunges forward on impact).
        Vec3d last = trail.head();
        Vec3d head = last;
        if (trail.deathTick < 0) {
            double extrap = Math.max(0.0, Math.min(1.0, time - trail.lastTick));
            head = last.add(dir.multiply(trail.speed * extrap));
        } else {
            // Subtle follow-through forward momentum during Impact -> Dissipate
            double follow = Math.min(1.6, deathAge * 0.11);
            head = last.add(dir.multiply(follow));
        }

        // 3. Arc-length sample the spine along the recorded path: head -> history (newest..oldest) -> origin.
        int count = sampleSpine(trail, head, SPINE_SCRATCH);
        if (count < 2) {
            // If just spawned and only 1 point is available, synthesize a short initial spine behind the head along -dir
            SPINE_SCRATCH[0] = head;
            SPINE_SCRATCH[1] = head.subtract(dir.multiply(SERPENT_SPACING));
            count = 2;
        }

        // Apply subtle travelling wave along the world spine so the trajectory itself breathes with the Blockbench animation
        float wavePhase = time * 0.42f;
        for (int i = 0; i < count; i++) {
            float f = i / (float) SERPENT_SEGMENTS;
            double amp = 0.16 * Math.min(1.0, f * 1.8);
            double w = wavePhase - i * 0.65;
            SPINE_SCRATCH[i] = SPINE_SCRATCH[i]
                    .add(side.multiply(Math.sin(w) * amp))
                    .add(up.multiply(Math.cos(w) * amp * 0.35));
            RADII_SCRATCH[i] = 0.45f * (1.0f - f * 0.55f) * dissolve;
        }

        // 4. Select & blend Blockbench animations (Launch -> Travel -> Impact -> Dissipate)
        String primaryAnim;
        float primaryTimeSec;
        String secondaryAnim = null;
        float secondaryTimeSec = 0.0f;
        float secondaryWeight = 0.0f;
        float coreFlash = 0.0f;

        if (deathAge >= 0.0f) {
            float deathSec = deathAge / 20.0f;
            if (deathSec < 0.45f) {
                primaryAnim = "Impact";
                primaryTimeSec = deathSec * (0.8f / 0.45f);
                coreFlash = 1.0f - (deathSec / 0.45f) * 0.5f;
            } else {
                primaryAnim = "Dissipate";
                primaryTimeSec = (deathSec - 0.45f) * (1.15f / 0.75f);
                secondaryAnim = "Impact";
                secondaryTimeSec = 0.8f;
                secondaryWeight = Math.max(0.0f, 1.0f - (deathSec - 0.45f) / 0.35f);
                coreFlash = 0.35f * dissolve;
            }
        } else if (lifeAge < 14.0f) {
            primaryAnim = "Launch";
            primaryTimeSec = (lifeAge / 14.0f) * 1.05f;
            secondaryAnim = "Travel";
            secondaryTimeSec = lifeAge / 20.0f;
            secondaryWeight = MathHelper.clamp(lifeAge / 14.0f, 0.15f, 1.0f);
            coreFlash = (1.0f - lifeAge / 14.0f) * 0.7f;
        } else {
            primaryAnim = "Travel";
            primaryTimeSec = lifeAge / 20.0f;
        }

        // 5. Render the articulated 242-cube Blockbench Flame Serpent along SPINE_SCRATCH
        final int spineCount = count;
        final float modelScale = 1.65f;
        final float blocksPerModelUnit = (1.0f / 16.0f) * modelScale;
        FlameSerpentBbModel bbModel = FlameSerpentBbModel.get();
        if (bbModel.isValid()) {
            bbModel.renderAlongSpine(
                    matrices,
                    atlasBuf,
                    (modelZ, outPose) -> sampleSpineAtModelZ(SPINE_SCRATCH, spineCount, dir, blocksPerModelUnit, modelZ, outPose),
                    modelScale,
                    primaryAnim,
                    primaryTimeSec,
                    secondaryAnim,
                    secondaryTimeSec,
                    secondaryWeight,
                    dissolve,
                    coreFlash
            );
        }

        // 6. Supplementary trailing flame wake & peeling ember motes along the trajectory
        Vec3d tailEnd = SPINE_SCRATCH[count - 1];
        Vec3d tailDir = tailEnd.subtract(SPINE_SCRATCH[count - 2]);
        if (tailDir.lengthSquared() > 1.0E-6) {
            draw3DTaperedTube(trailBuf, matrices, tailEnd, tailEnd.add(tailDir.normalize().multiply(1.6)),
                    0.26f * dissolve, 0.02f, 6, -time * 0.2f, 0xFFF2541B, 0xFF8C1D22, 0.68f * dissolve, 0.0f);
        }
        for (int e = 0; e < 8; e++) {
            float cycle = ((time * 0.09f + e * 0.31f) % 1.0f);
            int idx = Math.min(count - 1, 1 + (int) (cycle * (count - 1)));
            double ang = e * 1.57 + time * 0.22;
            Vec3d drift = side.multiply(Math.cos(ang)).add(up.multiply(Math.sin(ang))).multiply(0.32 + cycle * 0.55);
            Vec3d p = SPINE_SCRATCH[idx].add(drift).subtract(dir.multiply(cycle * 0.75));
            float s = 0.055f + 0.045f * (1.0f - cycle);
            draw3DVoxelBox(sparkBuf, matrices, p, s, s, s, time * 0.3f + e, e, 0f, 0xFFFFE066, (1.0f - cycle) * 0.9f * dissolve);
        }
    }

    /**
     * Maps a Blockbench model Z coordinate ({@code +13} at Head down to {@code -20} at Tail)
     * onto the recorded world-space {@code spine} polyline, outputting {@code [x, y, z, yawRad, pitchRad]}.
     */
    private static void sampleSpineAtModelZ(Vec3d[] spine, int count, Vec3d fallbackDir,
                                            float blocksPerUnit, float modelZ, float[] outPose) {
        // Head pivot is at modelZ = +13.0. Distance behind head in blocks:
        double distBehindHead = (13.0 - modelZ) * blocksPerUnit;
        if (distBehindHead <= 0.0) {
            Vec3d tan = count >= 2 ? spine[0].subtract(spine[1]) : fallbackDir;
            if (tan.lengthSquared() < 1.0E-6) {
                tan = fallbackDir;
            } else {
                tan = tan.normalize();
            }
            Vec3d pos = spine[0].add(tan.multiply(-distBehindHead));
            outPose[0] = (float) pos.x;
            outPose[1] = (float) pos.y;
            outPose[2] = (float) pos.z;
            outPose[3] = (float) Math.atan2(tan.x, tan.z);
            outPose[4] = (float) -Math.asin(MathHelper.clamp(tan.y, -1.0, 1.0));
            return;
        }

        double segIdx = distBehindHead / SERPENT_SPACING;
        int i0 = (int) Math.floor(segIdx);
        double frac = segIdx - i0;
        if (i0 >= count - 1) {
            Vec3d tail = spine[count - 1];
            Vec3d prev = spine[Math.max(0, count - 2)];
            Vec3d tan = prev.subtract(tail);
            if (tan.lengthSquared() < 1.0E-6) {
                tan = fallbackDir;
            } else {
                tan = tan.normalize();
            }
            double extra = (segIdx - (count - 1)) * SERPENT_SPACING;
            Vec3d pos = tail.subtract(tan.multiply(extra));
            outPose[0] = (float) pos.x;
            outPose[1] = (float) pos.y;
            outPose[2] = (float) pos.z;
            outPose[3] = (float) Math.atan2(tan.x, tan.z);
            outPose[4] = (float) -Math.asin(MathHelper.clamp(tan.y, -1.0, 1.0));
            return;
        }

        Vec3d a = spine[i0];
        Vec3d b = spine[i0 + 1];
        Vec3d pos = a.lerp(b, frac);
        Vec3d tan = a.subtract(b);
        if (tan.lengthSquared() < 1.0E-6) {
            tan = fallbackDir;
        } else {
            tan = tan.normalize();
        }
        outPose[0] = (float) pos.x;
        outPose[1] = (float) pos.y;
        outPose[2] = (float) pos.z;
        outPose[3] = (float) Math.atan2(tan.x, tan.z);
        outPose[4] = (float) -Math.asin(MathHelper.clamp(tan.y, -1.0, 1.0));
    }

    private static int sampleSpine(SerpentTrail trail, Vec3d head, Vec3d[] out) {
        out[0] = head;
        int count = 1;
        double need = SERPENT_SPACING;
        Vec3d prev = head;
        int idx = trail.points.size() - 1;
        while (count <= SERPENT_SEGMENTS) {
            Vec3d next = idx >= 0 ? trail.points.get(idx) : (idx == -1 ? trail.origin : null);
            if (next == null) {
                break;
            }
            double len = prev.distanceTo(next);
            if (len < 1.0E-4 || len < need) {
                need -= len;
                prev = next;
                idx--;
                continue;
            }
            prev = prev.add(next.subtract(prev).multiply(need / len));
            out[count++] = prev;
            need = SERPENT_SPACING;
        }
        return count;
    }

    /**
     * Continuous tube along a polyline using parallel-transport frames, per-vertex outward normals and
     * arc-length V coordinates, so the texture flows across segment joints without seams or restarts.
     */
    private static void drawSpineTube(VertexConsumer buffer, MatrixStack matrices, Vec3d[] pts, float[] radii,
                                      int count, int sides, float vPerBlock, float vOffset,
                                      int c0, int c1, float a0, float a1) {
        if (count < 2) {
            return;
        }
        sides = Math.min(16, Math.max(3, sides));
        Vec3d prevNormal = null;
        double arc = 0.0;
        for (int i = 0; i < count; i++) {
            Vec3d tan = (i == 0 ? pts[1].subtract(pts[0]) : (i == count - 1 ? pts[i].subtract(pts[i - 1]) : pts[i + 1].subtract(pts[i - 1])));
            if (tan.lengthSquared() < 1.0E-8) {
                tan = new Vec3d(0, 0, 1);
            }
            tan = tan.normalize();
            Vec3d n;
            if (prevNormal == null) {
                Vec3d ref = Math.abs(tan.y) > 0.92 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
                n = ref.subtract(tan.multiply(ref.dotProduct(tan))).normalize();
            } else {
                n = prevNormal.subtract(tan.multiply(prevNormal.dotProduct(tan)));
                n = n.lengthSquared() < 1.0E-8 ? prevNormal : n.normalize();
            }
            prevNormal = n;
            Vec3d b = tan.crossProduct(n);
            if (i > 0) {
                arc += pts[i].distanceTo(pts[i - 1]);
            }
            ARC_SCRATCH[i] = arc;
            for (int j = 0; j <= sides; j++) {
                double ang = j * Math.PI * 2.0 / sides;
                double ox = n.x * Math.cos(ang) + b.x * Math.sin(ang);
                double oy = n.y * Math.cos(ang) + b.y * Math.sin(ang);
                double oz = n.z * Math.cos(ang) + b.z * Math.sin(ang);
                double[] v = RING_SCRATCH[i][j];
                v[0] = pts[i].x + ox * radii[i];
                v[1] = pts[i].y + oy * radii[i];
                v[2] = pts[i].z + oz * radii[i];
                v[3] = ox;
                v[4] = oy;
                v[5] = oz;
            }
        }
        MatrixStack.Entry entry = matrices.peek();
        for (int i = 0; i < count - 1; i++) {
            float f0 = i / (float) (count - 1);
            float f1 = (i + 1) / (float) (count - 1);
            int col0 = lerpColor(c0, c1, f0);
            int col1 = lerpColor(c0, c1, f1);
            int al0 = Math.round((a0 + (a1 - a0) * f0) * 255.0f);
            int al1 = Math.round((a0 + (a1 - a0) * f1) * 255.0f);
            float v0 = (float) (ARC_SCRATCH[i] * vPerBlock) + vOffset;
            float v1 = (float) (ARC_SCRATCH[i + 1] * vPerBlock) + vOffset;
            for (int j = 0; j < sides; j++) {
                float u0 = j / (float) sides;
                float u1 = (j + 1) / (float) sides;
                vertexN(buffer, entry, RING_SCRATCH[i][j], u0, v0, col0, al0);
                vertexN(buffer, entry, RING_SCRATCH[i][j + 1], u1, v0, col0, al0);
                vertexN(buffer, entry, RING_SCRATCH[i + 1][j + 1], u1, v1, col1, al1);
                vertexN(buffer, entry, RING_SCRATCH[i + 1][j], u0, v1, col1, al1);
            }
        }
    }

    /** Vertical flame column whose radius tapers toward the top (main fire pillars, not thin beams). */
    private static void drawTaperedColumn(VertexConsumer buffer, MatrixStack matrices, Vec3d base, float radius,
                                          float height, int segments, int color, float alpha) {
        draw3DTaperedTube(buffer, matrices, base, base.add(0, height, 0), radius, radius * 0.15f, segments, 0f,
                color, color, alpha, 0.0f);
    }

    private static void vertexN(VertexConsumer buffer, MatrixStack.Entry entry, double[] v, float u, float tv,
                                int color, int alpha) {
        buffer.vertex(entry, (float) v[0], (float) v[1], (float) v[2])
                .color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, alpha)
                .texture(u, tv)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                .normal(entry, (float) v[3], (float) v[4], (float) v[5]);
    }

    private static int lerpColor(int c0, int c1, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int r = Math.round(((c0 >> 16) & 0xFF) + (((c1 >> 16) & 0xFF) - ((c0 >> 16) & 0xFF)) * t);
        int g = Math.round(((c0 >> 8) & 0xFF) + (((c1 >> 8) & 0xFF) - ((c0 >> 8) & 0xFF)) * t);
        int b = Math.round((c0 & 0xFF) + ((c1 & 0xFF) - (c0 & 0xFF)) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** Client-side record of one Flame Serpent's head path. */
    private static final class SerpentTrail {
        private final long instanceId;
        private final Vec3d origin;
        private final long spawnTick;
        private final java.util.ArrayList<Vec3d> points = new java.util.ArrayList<>();
        private Vec3d dir = new Vec3d(0, 0, 1);
        private long lastTick;
        private long deathTick = -1;
        private double speed = 1.2;

        private SerpentTrail(Vec3d origin, long spawnTick, long instanceId) {
            this.instanceId = instanceId;
            this.origin = origin;
            this.spawnTick = spawnTick;
            this.lastTick = spawnTick;
        }

        private Vec3d head() {
            return points.isEmpty() ? origin : points.get(points.size() - 1);
        }

        private void push(Vec3d pos, Vec3d direction, long tick) {
            if (!points.isEmpty()) {
                double d = head().distanceTo(pos);
                if (d > 0.01) {
                    speed = d / Math.max(1, tick - lastTick);
                }
            }
            points.add(pos);
            if (points.size() > 48) {
                points.remove(0);
            }
            dir = direction;
            lastTick = tick;
        }

        private boolean isExpired(long now) {
            if (deathTick >= 0) {
                return now - deathTick > 12;
            }
            return now - lastTick > 8;
        }
    }

    // =========================================================================
    // C. INFERNO MANTLE (True 3D Voxel Armor Plates & 3D Torus Rings on Player)
    // =========================================================================
    private static void drawInfernoMantle(MinecraftClient client, MatrixStack matrices,
                                         VertexConsumerProvider consumers, Camera camera,
                                         FireVfxPayload payload, long age) {
        Entity target = client.world != null && payload.entityId() != -1
                ? client.world.getEntityById(payload.entityId()) : client.player;

        Vec3d pos = target != null ? target.getLerpedPos(client.getRenderTickCounter().getTickDelta(true)) : payload.position();
        float bodyYaw = target instanceof LivingEntity living ? living.bodyYaw : (target != null ? target.getYaw() : 0f);
        boolean isLocal = client.player != null && target == client.player;
        boolean firstPerson = isLocal && client.options.getPerspective().isFirstPerson();

        VertexConsumer mantleBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_INFERNO_MANTLE));
        VertexConsumer waveBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));

        if (firstPerson) {
            Vec3d eye = camera.getPos();
            Vec3d look = client.player.getRotationVec(1.0f);
            Vec3d side = new Vec3d(-look.z, 0, look.x).normalize();
            float fpYaw = (float) Math.atan2(look.x, look.z);

            Vec3d leftArm = eye.add(look.multiply(0.55)).subtract(side.multiply(0.38)).subtract(0, 0.24, 0);
            Vec3d rightArm = eye.add(look.multiply(0.55)).add(side.multiply(0.38)).subtract(0, 0.24, 0);

            draw3DVoxelBox(mantleBuf, matrices, leftArm, 0.12f, 0.14f, 0.28f, fpYaw, 0.2f, 0.15f, 0xFFFFB347, 0.82f);
            draw3DVoxelBox(mantleBuf, matrices, rightArm, 0.12f, 0.14f, 0.28f, fpYaw, 0.2f, -0.15f, 0xFFFFB347, 0.82f);
            return;
        }

        double yawRad = Math.toRadians(bodyYaw);
        float modelYaw = (float) -yawRad;
        Vec3d bodyForward = new Vec3d(-Math.sin(yawRad), 0, Math.cos(yawRad));
        Vec3d bodyRight = new Vec3d(Math.cos(yawRad), 0, Math.sin(yawRad));
        float wTime = (float) smoothWorldTime(age);

        double breathe = 0.04 * Math.sin(wTime * 0.2);
        double shoulderHeight = 1.36 + breathe;

        // Layer 5 (Environment): Ground ember sigil beneath the wearer
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        drawGroundDecal(runesBuf, matrices, pos.add(0, 0.03, 0), 1.35f, wTime * 0.04f, 0xFFFF6A2F, 0.65f);

        if ("impact".equals(payload.phase())) {
            float exactAge = smoothAge(age);
            float t = Math.min(1.0f, exactAge / 16.0f);
            float fade = 1.0f - t * 0.65f;
            draw3DTorusRing(waveBuf, matrices, pos.add(0, 0.8, 0), 1.8f * (0.8f + 1.1f * t), 0.35f, 22, exactAge * 0.25f, 0xFFFFD700, fade);
            draw3DSphere(mantleBuf, matrices, pos.add(0, 1.1, 0), 1.4f * (0.8f + 0.7f * t), 10, 14, -exactAge * 0.2f, 0f, 0xFFFF6A2F, fade * 0.9f);
            return;
        }

        // Layer 1 & 2: 3D Sculpted Voxel Shoulder Pauldrons + Chest Core Gem + Back Sovereign Plate
        Vec3d leftShoulder = pos.add(bodyRight.multiply(-0.44)).add(0, shoulderHeight, 0);
        Vec3d rightShoulder = pos.add(bodyRight.multiply(0.44)).add(0, shoulderHeight, 0);
        draw3DVoxelBox(mantleBuf, matrices, leftShoulder, 0.22f, 0.20f, 0.26f, modelYaw, 0f, 0.32f, 0xFFFFD700, 0.95f);
        draw3DVoxelBox(mantleBuf, matrices, rightShoulder, 0.22f, 0.20f, 0.26f, modelYaw, 0f, -0.32f, 0xFFFFD700, 0.95f);

        Vec3d chest = pos.add(bodyForward.multiply(0.20)).add(0, 1.15 + breathe, 0);
        Vec3d back = pos.subtract(bodyForward.multiply(0.20)).add(0, 1.18 + breathe, 0);
        draw3DVoxelBox(mantleBuf, matrices, chest, 0.28f, 0.32f, 0.10f, modelYaw, 0.08f, 0f, 0xFFFF6A2F, 0.92f);
        draw3DSphere(mantleBuf, matrices, chest.add(bodyForward.multiply(0.06)), 0.11f, 5, 8, wTime * 0.3f, 0f, 0xFFFFFFFF, 0.98f);
        draw3DVoxelBox(mantleBuf, matrices, back, 0.26f, 0.30f, 0.09f, modelYaw, -0.08f, 0f, 0xFFFF8A22, 0.88f);

        // Layer 1: 3D Revolving Sovereign Crown Ring above Head
        Vec3d helm = pos.add(0, 2.08 + breathe, 0);
        draw3DTorusRing(mantleBuf, matrices, helm, 0.34f, 0.07f, 12, wTime * 0.1f, 0xFFFFF4B8, 0.95f);

        // Layer 3: 3D Encircling Torso Flame Torus Rings
        draw3DTorusRing(waveBuf, matrices, pos.add(0, 0.75 + breathe, 0), 0.72f, 0.09f, 14, wTime * 0.12f, 0xFFFF8A22, 0.72f);
        draw3DTorusRing(waveBuf, matrices, pos.add(0, 1.15 - breathe, 0), 0.82f, 0.08f, 14, -wTime * 0.15f, 0xFFFFB347, 0.62f);
    }

    // =========================================================================
    // D. EMBER STEP & BLAZING AFTERIMAGE (3D Dash Tunnel + 3D Voxel Clone + Trail)
    // =========================================================================
    private static void drawDashSkill(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                      Vec3d center, Vec3d direction, FireVfxPayload payload, String phase,
                                      String id, long age) {
        VertexConsumer ribbonBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer shockBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer afterimageBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_AFTERIMAGE_SILHOUETTE));
        VertexConsumer burnBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_BURN_STATUS));
        VertexConsumer sparkBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        double distance = Math.max(1.0, payload.radius());
        Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
        float yaw = (float) Math.atan2(dir.x, dir.z);
        float exactAge = smoothAge(age);

        if ("dash_start".equals(phase)) {
            draw3DTorusRing(shockBuf, matrices, center.add(0, 0.15, 0), 1.25f, 0.20f, 16, exactAge * 0.15f, 0xFFFFD700, 0.95f);
            draw3DTaperedTube(ribbonBuf, matrices, center.add(0, 0.9, 0), center.add(dir.multiply(2.4)).add(0, 0.9, 0),
                    0.95f, 0.25f, 8, exactAge * 0.25f, 0xFFFFF4B8, 0xFFFF6A2F, 0.92f, 0.18f);
            return;
        }

        if ("dash_update".equals(phase)) {
            float fade = Math.max(0.12f, 1.0f - (exactAge / 30.0f));
            float flicker = 0.85f + 0.15f * (float) Math.sin(exactAge * 0.65 + center.x * 2.0);
            drawGroundDecal(ribbonBuf, matrices, center.add(0, 0.04, 0), 0.95f, yaw, 0xFFFF8A22, fade * 0.85f);
            drawTaperedColumn(burnBuf, matrices, center, 0.42f * flicker, 1.25f * flicker, 6, 0xFFFFB333, fade * 0.88f);
            double rise = ((exactAge * 0.08) % 1.0) * 1.1;
            draw3DVoxelBox(sparkBuf, matrices, center.add(0, 0.35 + rise, 0),
                    0.09f, 0.09f, 0.09f, exactAge * 0.3f, exactAge * 0.2f, 0f, 0xFFFFF37A, fade * (float) (1.0 - rise / 1.2));
            return;
        }

        if ("impact".equals(phase)) {
            VertexConsumer burstBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
            VertexConsumer flashBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
            VertexConsumer smokeBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));
            float r = Math.max(1.8f, payload.radius());
            float t = Math.min(1.0f, exactAge / 12.0f);
            float fade = 1.0f - t;
            draw3DTorusRing(shockBuf, matrices, center.add(0, 0.2, 0), r * (0.45f + 0.65f * t), 0.28f, 18, exactAge * 0.15f, 0xFFFFE066, 0.95f * fade);
            if (exactAge <= 3.5f) {
                draw3DSphere(flashBuf, matrices, center.add(0, 1.0, 0), r * 0.35f, 6, 10, -exactAge * 0.3f, 0f, 0xFFFFFFFF, 0.95f * (1.0f - exactAge / 4.0f));
            }
            draw3DSphere(burstBuf, matrices, center.add(0, 1.0, 0), r * (0.45f + 0.35f * t), 8, 12, exactAge * 0.25f, 0f, 0xFFFF6A2F, 0.9f * fade);
            draw3DSphere(smokeBuf, matrices, center.add(0, 1.1, 0), r * (0.55f + 0.45f * t), 8, 10, -exactAge * 0.12f, 0f, 0xFF8C1D22, 0.4f * fade);
            return;
        }

        draw3DTorusRing(shockBuf, matrices, center.add(0, 0.12, 0), 1.45f, 0.18f, 16, exactAge * 0.1f, 0xFFFF6A2F, 0.92f);

        // Blazing Afterimage: True 3D Voxel Humanoid Fire Clone (Head + Torso + Core + Arms + Legs)
        if ("blazing_afterimage".equals(id)) {
            Vec3d clonePos = "prepare".equals(phase) ? center : center.subtract(dir.multiply(distance));
            float ghostAlpha = Math.max(0.25f, 1.0f - (exactAge / 15.0f));
            float pulse = 1.0f + 0.08f * (float) Math.sin(exactAge * 0.5);
            Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();

            // 3D Head, Torso + White Core Heart, Left/Right Arms, Left/Right Legs
            draw3DVoxelBox(afterimageBuf, matrices, clonePos.add(0, 1.62, 0), 0.25f * pulse, 0.25f * pulse, 0.25f * pulse, yaw, 0f, 0f, 0xFFFFF4B8, ghostAlpha);
            draw3DVoxelBox(afterimageBuf, matrices, clonePos.add(0, 1.05, 0), 0.26f * pulse, 0.36f * pulse, 0.15f * pulse, yaw, 0f, 0f, 0xFFFFD147, ghostAlpha);
            draw3DSphere(sparkBuf, matrices, clonePos.add(0, 1.12, 0), 0.14f * pulse, 5, 8, exactAge * 0.3f, 0f, 0xFFFFFFFF, ghostAlpha);
            draw3DVoxelBox(afterimageBuf, matrices, clonePos.add(side.multiply(0.36)).add(0, 1.08, 0), 0.12f, 0.34f, 0.12f, yaw, 0.35f, 0f, 0xFFFF9B26, ghostAlpha);
            draw3DVoxelBox(afterimageBuf, matrices, clonePos.subtract(side.multiply(0.36)).add(0, 1.08, 0), 0.12f, 0.34f, 0.12f, yaw, -0.35f, 0f, 0xFFFF9B26, ghostAlpha);
            draw3DVoxelBox(afterimageBuf, matrices, clonePos.add(side.multiply(0.14)).add(0, 0.38, 0), 0.13f, 0.36f, 0.13f, yaw, -0.2f, 0f, 0xFFF2541B, ghostAlpha);
            draw3DVoxelBox(afterimageBuf, matrices, clonePos.subtract(side.multiply(0.14)).add(0, 0.38, 0), 0.13f, 0.36f, 0.13f, yaw, 0.2f, 0f, 0xFFF2541B, ghostAlpha);
            draw3DTorusRing(shockBuf, matrices, clonePos.add(0, 0.1, 0), 1.35f * pulse, 0.16f, 16, exactAge * 0.18f, 0xFFFF3D2E, ghostAlpha);
        }
    }

    // =========================================================================
    // 01. FIRE BOLT (True 3D Volumetric Sphere Core + 3D Tapered Jet Cone Wake)
    // =========================================================================
    private static void drawFireBolt(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                    Vec3d center, Vec3d direction, String phase, long age) {
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        float exactAge = smoothAge(age);

        if ("impact".equals(phase)) {
            float progress = Math.min(1.0f, exactAge / 8.0f);
            float expand = 0.65f + progress * 0.95f;
            float fade = Math.max(0.08f, 1.0f - progress * 0.88f);
            draw3DTorusRing(shock, matrices, center.add(0, 0.1, 0), 1.15f * expand, 0.20f, 16, exactAge * 0.2f, 0xFFFF9B1A, fade);
            draw3DSphere(burst, matrices, center, 0.78f * expand, 7, 10, exactAge * 0.35f, exactAge * 0.2f, 0xFFFF8A22, fade * 0.9f);
            if (exactAge <= 3.0f) {
                draw3DSphere(flash, matrices, center, 0.42f, 6, 8, -exactAge * 0.4f, 0f, 0xFFFFFFFF, 0.95f * (1.0f - exactAge / 3.5f));
            }
            return;
        }

        VertexConsumer proj = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_PROJECTILE));
        VertexConsumer trail = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_TRAIL));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
        Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();
        double worldTime = smoothWorldTime(age);

        // Layer 1 & 2: Compact White-Hot Core + Volumetric Golden-Orange Flame Body
        float corePulse = 0.26f + 0.04f * (float) Math.sin(worldTime * 0.75);
        draw3DSphere(proj, matrices, center, corePulse, 6, 10, (float) (worldTime * 0.45), (float) (worldTime * 0.3), 0xFFFFFFFF, 1.0f);
        draw3DSphere(proj, matrices, center, corePulse * 1.55f, 7, 10, (float) (-worldTime * 0.35), (float) (-worldTime * 0.25), 0xFFFF9B1A, 0.85f);

        // Layer 3 & 4: Tapered Flame Cone Wake + Coherent Drag-Back Embers
        Vec3d tailEnd = center.subtract(dir.multiply(2.05));
        draw3DTaperedTube(trail, matrices, center, tailEnd, corePulse * 1.35f, 0.03f,
                8, (float) (worldTime * 0.35), 0xFFFFF37A, 0xFFC8231E, 0.90f, 0.05f);

        for (int s = 0; s < 3; s++) {
            double spiralAngle = worldTime * 0.65 + s * (Math.PI * 2.0 / 3.0);
            double radius = 0.22 + 0.07 * s;
            Vec3d sparkPos = center.subtract(dir.multiply(0.35 + s * 0.48))
                    .add(side.multiply(Math.cos(spiralAngle) * radius))
                    .add(0, Math.sin(spiralAngle) * radius, 0);
            draw3DVoxelBox(spark, matrices, sparkPos, 0.08f, 0.08f, 0.08f, (float) (worldTime * 0.4), (float) (worldTime * 0.3), 0f, 0xFFFFF37A, 0.92f - s * 0.22f);
        }
    }

    // =========================================================================
    // 02. EMBER NEEDLE (True 3D Piercing Javelin Cone + 3D Diamond Tip)
    // =========================================================================
    private static void drawEmberNeedle(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                      Vec3d center, Vec3d direction, String phase, long age) {
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        float exactAge = smoothAge(age);
        if ("impact".equals(phase)) {
            float t = Math.min(1.0f, exactAge / 6.0f);
            float fade = 1.0f - t;
            draw3DSphere(flash, matrices, center, 0.38f * (1.0f - 0.3f * t), 6, 8, exactAge * 0.5f, 0f, 0xFFFFFFFF, 0.95f * fade);
            draw3DVoxelBox(spark, matrices, center, 0.26f * (1.0f + 0.4f * t), 0.26f, 0.26f, exactAge * 0.4f, exactAge * 0.4f, 0f, 0xFFFFF37A, 0.9f * fade);
            return;
        }
        VertexConsumer needle = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EMBER_NEEDLE));
        Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
        double worldTime = smoothWorldTime(age);

        // Fast, sleek, needle-sharp white-gold lance tip + crimson tail streak
        Vec3d tip = center.add(dir.multiply(0.52));
        Vec3d tail = center.subtract(dir.multiply(1.38));
        draw3DTaperedTube(needle, matrices, tip, center, 0.01f, 0.16f, 6, (float) (worldTime * 0.65), 0xFFFFFFFF, 0xFFFFF37A, 1.0f, 0.95f);
        draw3DTaperedTube(needle, matrices, center, tail, 0.16f, 0.015f, 6, (float) (-worldTime * 0.65), 0xFFFFF37A, 0xFFF2541B, 0.95f, 0.08f);
    }

    // =========================================================================
    // 04. FLAME BREATH (Colossal 3D Triple-Layer Dragonfire Cone + Muzzle Sigil + Helical Ribbons +Scorched Fan)
    // =========================================================================
    private static void drawFlameBreath(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                       Vec3d origin, Vec3d direction, float width, String phase, long age) {
        VertexConsumer breath = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_BREATH));
        VertexConsumer trail = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_TRAIL));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer tele = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        VertexConsumer diss = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));

        Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
        Vec3d refUp = Math.abs(dir.y) > 0.92 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d side = dir.crossProduct(refUp).normalize();
        Vec3d up = side.crossProduct(dir).normalize();
        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        if ("impact".equals(phase)) {
            // Target Hit Splash: Searing Flame Burst + Oriented Splash Ring + Flying Sparks
            VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
            VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
            float t = Math.min(1.0f, exactAge / 10.0f);
            float fade = Math.max(0.1f, 1.0f - t * 0.75f);
            draw3DOrientedTorusRing(shock, matrices, origin, dir, 1.35f * (0.5f + 0.7f * t), 0.22f, 16, exactAge * 0.35f, 0xFFFFE066, fade);
            draw3DSphere(burst, matrices, origin, 0.88f * (0.6f + 0.5f * t), 8, 12, exactAge * 0.4f, 0f, 0xFFFF6A2F, fade);
            if (exactAge <= 3.0f) {
                draw3DSphere(flash, matrices, origin, 0.45f, 6, 10, -exactAge * 0.45f, 0f, 0xFFFFFFFF, fade);
            }
            return;
        }

        double length = Math.max(9.0, width * 1.55);
        Vec3d muzzle = origin.add(dir.multiply(0.55));
        Vec3d end = origin.add(dir.multiply(length));
        float endRadius = Math.max(2.8f, width * 0.68f);

        // 1. Muzzle Dragon-Mouth Rune Ring & Core Sphere at Caster's Hand/Mouth
        draw3DOrientedTorusRing(runes, matrices, muzzle, dir, 0.68f, 0.14f, 16, (float) (worldTime * 0.35), 0xFFFFD700, 0.95f);
        draw3DSphere(beam, matrices, muzzle, 0.32f, 6, 10, (float) (-worldTime * 0.5), 0f, 0xFFFFFFFF, 0.98f);

        // 2. Three Nested Counter-Rotating 3D Flame Vortex Cones (Core White Jet -> Mid Solar Vortex -> Outer Smoke Cone)
        draw3DTaperedTube(beam, matrices, muzzle, origin.add(dir.multiply(length * 0.68)),
                0.15f, endRadius * 0.35f, 8, (float) (worldTime * 0.65), 0xFFFFFFFF, 0xFFFFF4B8, 0.96f, 0.55f);
        draw3DTaperedTube(trail, matrices, muzzle, origin.add(dir.multiply(length * 0.88)),
                0.26f, endRadius * 0.72f, 10, (float) (-worldTime * 0.48), 0xFFFFF4B8, 0xFFFF9B26, 0.92f, 0.48f);
        draw3DTaperedTube(breath, matrices, muzzle, end,
                0.38f, endRadius, 12, (float) (worldTime * 0.36), 0xFFFFD147, 0xFFF2541B, 0.88f, 0.32f);
        draw3DTaperedTube(diss, matrices, origin.add(dir.multiply(length * 0.35)), end.add(dir.multiply(1.2)),
                endRadius * 0.45f, endRadius * 1.18f, 12, (float) (-worldTime * 0.25), 0xFF8C1D22, 0xFF5A1A14, 0.48f, 0.08f);

        // 3. Four Animated Pressure Rings traveling forward along the cone axis
        for (int i = 0; i < 4; i++) {
            double f = ((worldTime * 0.08 + i * 0.25) % 1.0);
            Vec3d ringPos = muzzle.lerp(end, f);
            float r = (float) (0.38 + (endRadius * 0.95 - 0.38) * f);
            float alpha = (float) Math.sin(f * Math.PI) * 0.82f;
            draw3DOrientedTorusRing(shock, matrices, ringPos, dir, r, 0.18f, 16, (float) (worldTime * 0.3 + i), 0xFFFFE066, alpha);
        }

        // 4. Twin Helical Flame Ribbons + 8 Turbulence Voxel Sparks + Scorched Ground Fan
        int steps = 8;
        for (int s = 0; s < steps; s++) {
            double f0 = s / (double) steps;
            double f1 = (s + 1) / (double) steps;
            double a0 = worldTime * 0.45 + s * 0.75;
            double a1 = worldTime * 0.45 + (s + 1) * 0.75;
            double rad0 = 0.35 + f0 * endRadius * 0.85;
            double rad1 = 0.35 + f1 * endRadius * 0.85;
            Vec3d c0 = muzzle.lerp(end, f0);
            Vec3d c1 = muzzle.lerp(end, f1);
            Vec3d p0 = c0.add(side.multiply(Math.cos(a0) * rad0)).add(up.multiply(Math.sin(a0) * rad0));
            Vec3d p1 = c1.add(side.multiply(Math.cos(a1) * rad1)).add(up.multiply(Math.sin(a1) * rad1));
            draw3DTaperedTube(ribbon, matrices, p0, p1, 0.16f, 0.12f, 5, 0f, 0xFFFFF4B8, 0xFFFF3D2E, 0.86f, 0.68f);

            // Turbulence Voxel Embers spiraling outward
            if ((s & 1) == 0) {
                Vec3d sparkPos = c0.subtract(side.multiply(Math.cos(a0) * rad0 * 0.9)).subtract(up.multiply(Math.sin(a0) * rad0 * 0.9));
                draw3DVoxelBox(spark, matrices, sparkPos, 0.11f, 0.11f, 0.11f, (float) a0, (float) worldTime * 0.3f, 0f, 0xFFFFF4B8, 0.90f);
            }
        }

        // 5. Scorched Ground Fan Decals underneath the breath cone
        for (int g = 1; g <= 3; g++) {
            Vec3d gPos = origin.add(dir.multiply(length * (g / 3.2))).subtract(0, 1.35, 0);
            drawGroundDecal(tele, matrices, gPos, (float) (endRadius * (g / 3.2) * 0.85), (float) (worldTime * 0.05 * g), 0xFFFF6A2F, 0.62f);
        }
    }

    // =========================================================================
    // 05. BLAZING BURST (Colossal 3D Expanding Fire Nova Dome + Erupting Pillars & Twin Shockwaves)
    // =========================================================================
    private static void drawBlazingBurst(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                        Vec3d center, float radius, String phase, long age) {
        float r = Math.max(3.5f, radius);
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer tele = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer smoke = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        float exactAge = smoothAge(age);
        if ("prepare".equals(phase)) {
            drawGroundDecal(tele, matrices, center.add(0, 0.05, 0), r * 0.85f, exactAge * 0.12f, 0xFFFF3D2E, 0.9f);
            draw3DTorusRing(shock, matrices, center.add(0, 0.2, 0), r * 0.75f, 0.24f, 18, exactAge * 0.2f, 0xFFFF6A2F, 0.85f);
            return;
        }
        float t = Math.min(1.0f, exactAge / 20.0f);
        float expand = 0.45f + 0.75f * t;
        float fade = Math.max(0.08f, 1.0f - t * 0.75f);
        drawGroundDecal(tele, matrices, center.add(0, 0.04, 0), r * 1.05f, exactAge * 0.05f, 0xFFFF6A2F, fade * 0.82f);
        draw3DTorusRing(shock, matrices, center.add(0, 0.25, 0), r * expand, 0.42f, 22, exactAge * 0.18f, 0xFFFFD700, fade);
        draw3DTorusRing(shock, matrices, center.add(0, 0.85, 0), r * expand * 0.72f, 0.30f, 18, -exactAge * 0.22f, 0xFFFF3D2E, fade * 0.88f);
        if (exactAge <= 4.0f) {
            draw3DSphere(flash, matrices, center.add(0, 1.2, 0), r * 0.32f, 8, 12, -exactAge * 0.35f, 0f, 0xFFFFFFFF, 0.95f * (1.0f - exactAge / 4.5f));
        }
        draw3DSphere(burst, matrices, center.add(0, 1.2, 0), r * (0.42f + 0.38f * t), 10, 14, exactAge * 0.3f, exactAge * 0.2f, 0xFFFF6A2F, fade * 0.92f);
        draw3DSphere(smoke, matrices, center.add(0, 1.4, 0), r * (0.55f + 0.48f * t), 10, 12, -exactAge * 0.14f, 0f, 0xFF8C1D22, fade * 0.42f);
        drawTaperedColumn(beam, matrices, center, r * 0.35f, 7.2f, 10, 0xFFFFF4B8, fade * 0.88f);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0 + exactAge * 0.08;
            double dist = r * (0.25 + 0.75 * t);
            draw3DVoxelBox(spark, matrices, center.add(Math.cos(a) * dist, 0.6 + 2.2 * t * (1.0 - t), Math.sin(a) * dist),
                    0.12f, 0.12f, 0.12f, exactAge * 0.3f + i, i, 0f, 0xFFFFF4B8, fade);
        }
    }

    // =========================================================================
    // 06. FLAME GUARD (4 Orbiting 3D Voxel Aegis Shields + Twin 3D Barrier Rings)
    // =========================================================================
    private static void drawFlameGuard(MinecraftClient client, MatrixStack matrices,
                                      VertexConsumerProvider consumers, Camera camera,
                                      FireVfxPayload payload, long age) {
        Entity target = client.world != null && payload.entityId() != -1
                ? client.world.getEntityById(payload.entityId()) : client.player;
        Vec3d pos = target != null ? target.getLerpedPos(client.getRenderTickCounter().getTickDelta(true)) : payload.position();
        double worldTime = smoothWorldTime(age);

        VertexConsumer guardBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_GUARD));
        VertexConsumer waveBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));

        drawGroundDecal(runesBuf, matrices, pos.add(0, 0.03, 0), 2.05f, (float) (worldTime * 0.04), 0xFFFFB333, 0.80f);
        if ("impact".equals(payload.phase())) {
            float exactAge = smoothAge(age);
            float t = Math.min(1.0f, exactAge / 14.0f);
            float fade = 1.0f - t * 0.7f;
            draw3DTorusRing(waveBuf, matrices, pos.add(0, 1.0, 0), 1.4f * (0.8f + 0.9f * t), 0.28f, 20, exactAge * 0.3f, 0xFFFFF4B8, fade);
            draw3DSphere(guardBuf, matrices, pos.add(0, 1.0, 0), 1.2f * (0.8f + 0.6f * t), 8, 12, -exactAge * 0.25f, 0f, 0xFFFFB333, fade * 0.85f);
            return;
        }
        for (int i = 0; i < 4; i++) {
            double angle = worldTime * 0.11 + i * (Math.PI * 0.5);
            Vec3d shieldPos = pos.add(Math.cos(angle) * 1.38, 1.05 + 0.08 * Math.sin(worldTime * 0.2 + i), Math.sin(angle) * 1.38);
            float shieldYaw = (float) -angle + (float) (Math.PI * 0.5);
            draw3DVoxelBox(guardBuf, matrices, shieldPos, 0.46f, 0.66f, 0.09f, shieldYaw, 0.12f, 0f, 0xFFFFE0A3, 0.94f);
        }
        draw3DTorusRing(waveBuf, matrices, pos.add(0, 0.92, 0), 1.44f, 0.14f, 20, (float) (-worldTime * 0.08), 0xFFFF9B26, 0.82f);
    }

    // =========================================================================
    // 07. THERMAL EDGE (3D Blazing Sword Halo + 2 Orbiting Flame Blades + Slash Impact)
    // =========================================================================
    private static void drawThermalEdge(MinecraftClient client, MatrixStack matrices,
                                       VertexConsumerProvider consumers, Camera camera,
                                       FireVfxPayload payload, long age) {
        Entity target = client.world != null && payload.entityId() != -1
                ? client.world.getEntityById(payload.entityId()) : client.player;
        Vec3d pos = target != null ? target.getLerpedPos(client.getRenderTickCounter().getTickDelta(true)) : payload.position();
        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        VertexConsumer slash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_SLASH));
        VertexConsumer needle = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EMBER_NEEDLE));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));

        if ("impact".equals(payload.phase())) {
            float t = Math.min(1.0f, exactAge / 10.0f);
            float fade = 1.0f - t * 0.65f;
            draw3DOrientedTorusRing(slash, matrices, pos, new Vec3d(0.35, 1.0, 0.25), 1.85f * (0.6f + 0.6f * t), 0.28f, 18, exactAge * 0.45f, 0xFFFFF4B8, fade);
            draw3DSphere(burst, matrices, pos, 1.15f * (0.5f + 0.5f * t), 8, 12, -exactAge * 0.35f, 0f, 0xFFFF3D2E, 0.9f * fade);
            return;
        }

        // Outer high-speed crimson-gold blade ring at y + 1.52m, r = 1.68m (non-overlapping with Flame Guard or Inferno Mantle)
        draw3DTorusRing(slash, matrices, pos.add(0, 1.52, 0), 1.68f, 0.18f, 18, (float) (worldTime * 0.26), 0xFFFFD700, 0.90f);
        for (int i = 0; i < 2; i++) {
            double a = -worldTime * 0.22 + i * Math.PI;
            Vec3d bladeCenter = pos.add(Math.cos(a) * 1.68, 1.52, Math.sin(a) * 1.68);
            Vec3d tangent = new Vec3d(-Math.sin(a), 0.18, Math.cos(a)).normalize();
            draw3DTaperedTube(needle, matrices, bladeCenter.subtract(tangent.multiply(0.55)),
                    bladeCenter.add(tangent.multiply(0.75)), 0.15f, 0.02f, 6, (float) a, 0xFFFFF4B8, 0xFFFF3D2E, 0.96f, 0.85f);
        }
    }

    // =========================================================================
    // 08. EMBER VOLLEY (Tri-Star Formation 3D Bolts + Spiral Ribbon Wake)
    // =========================================================================
    private static void drawEmberVolley(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                       Vec3d center, Vec3d direction, String phase, long age) {
        if ("impact".equals(phase)) {
            drawFireBolt(matrices, consumers, camera, center, direction, phase, age);
            return;
        }
        VertexConsumer proj = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_PROJECTILE));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
        Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();
        double worldTime = smoothWorldTime(age);

        // Sharp spinning 3D crimson-gold diamond bolt + twin helical ribbon wake
        draw3DVoxelBox(proj, matrices, center, 0.26f, 0.26f, 0.44f, (float) Math.atan2(dir.x, dir.z), (float) -Math.asin(dir.y), (float) (worldTime * 0.55), 0xFFFFE066, 1.0f);
        draw3DTaperedTube(ribbon, matrices, center, center.subtract(dir.multiply(1.55)), 0.30f, 0.03f,
                6, (float) (-worldTime * 0.45), 0xFFFFB333, 0xFFC8231E, 0.92f, 0.10f);
        for (int i = 0; i < 3; i++) {
            double a = worldTime * 0.7 + i * (Math.PI * 2.0 / 3.0);
            Vec3d sp = center.subtract(dir.multiply(0.25 + i * 0.35)).add(side.multiply(Math.cos(a) * 0.26)).add(0, Math.sin(a) * 0.26, 0);
            draw3DVoxelBox(spark, matrices, sp, 0.08f, 0.08f, 0.08f, (float) a, 0f, 0f, 0xFFFFFFFF, 0.92f);
        }
    }

    // =========================================================================
    // 09. INFERNO IMPACT (Colossal 3D Erupting Magma Geyser + 3D Blast Dome & Multi-Rings)
    // =========================================================================
    private static void drawInfernoImpact(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                         Vec3d center, float radius, String phase, long age) {
        float r = Math.max(3.8f, radius);
        VertexConsumer tele = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer smoke = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));

        float exactAge = smoothAge(age);
        if ("prepare".equals(phase)) {
            float contract = Math.max(0.42f, 1.0f - (exactAge / 16.0f));
            drawGroundDecal(tele, matrices, center.add(0, 0.05, 0), r, exactAge * 0.15f, 0xFFFF3D2E, 0.95f);
            drawGroundDecal(runes, matrices, center.add(0, 0.07, 0), r * contract, -exactAge * 0.22f, 0xFFFFD700, 0.9f);
            draw3DTorusRing(shock, matrices, center.add(0, 0.22, 0), r * contract, 0.24f, 20, -exactAge * 0.25f, 0xFFFFB333, 0.9f);
            return;
        }
        float t = Math.min(1.0f, exactAge / 22.0f);
        float fade = Math.max(0.08f, 1.0f - t * 0.68f);
        drawGroundDecal(runes, matrices, center.add(0, 0.04, 0), r * 1.05f, 0f, 0xFFFF6A2F, fade * 0.88f);
        draw3DTorusRing(shock, matrices, center.add(0, 0.3, 0), r * (0.55f + 0.65f * t), 0.48f, 24, exactAge * 0.15f, 0xFFFFE066, fade);
        draw3DTorusRing(shock, matrices, center.add(0, 1.6, 0), r * (0.4f + 0.45f * t), 0.35f, 20, -exactAge * 0.2f, 0xFFFF3D2E, fade * 0.88f);
        if (exactAge <= 4.0f) {
            draw3DSphere(flash, matrices, center.add(0, 1.5, 0), r * 0.38f, 8, 12, -exactAge * 0.3f, 0f, 0xFFFFFFFF, 0.95f * (1.0f - exactAge / 4.5f));
        }
        draw3DSphere(burst, matrices, center.add(0, 1.5, 0), r * (0.50f + 0.35f * t), 10, 14, exactAge * 0.25f, 0f, 0xFFFF6A2F, fade * 0.92f);
        draw3DSphere(smoke, matrices, center.add(0, 1.8, 0), r * (0.62f + 0.45f * t), 10, 12, -exactAge * 0.12f, 0f, 0xFF8C1D22, fade * 0.42f);
        drawTaperedColumn(beam, matrices, center, r * 0.52f, 10.5f, 12, 0xFFFFD700, fade * 0.92f);
    }

    // =========================================================================
    // 10. EMBER SNARE (3D Cage Trap Ring + 3D Rising Binding Pillars)
    // =========================================================================
    private static void drawEmberSnare(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                      Vec3d center, float radius, String phase, long age) {
        float r = Math.max(2.6f, radius);
        VertexConsumer snare = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EMBER_SNARE));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));

        float exactAge = smoothAge(age);
        float wTime = (float) smoothWorldTime(age);
        if ("impact".equals(phase)) {
            float t = Math.min(1.0f, exactAge / 14.0f);
            float fade = 1.0f - t * 0.55f;
            draw3DTorusRing(shock, matrices, center.add(0, 0.35, 0), r * 1.02f, 0.35f, 20, exactAge * 0.2f, 0xFFFFD700, fade);
            draw3DTorusRing(shock, matrices, center.add(0, 2.2, 0), r * 0.82f, 0.28f, 18, -exactAge * 0.25f, 0xFFFF3D2E, fade * 0.92f);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4.0 + exactAge * 0.06;
                Vec3d p = center.add(Math.cos(a) * (r * 0.78), 0, Math.sin(a) * (r * 0.78));
                drawTaperedColumn(beam, matrices, p, 0.34f, 4.2f, 8, 0xFFFF9B26, fade * 0.92f);
                draw3DTaperedTube(ribbon, matrices, p.add(0, 2.1, 0), center.add(0, 1.1, 0), 0.14f, 0.08f, 5, exactAge * 0.2f, 0xFFFFF4B8, 0xFFFF3D2E, fade * 0.85f, fade * 0.9f);
            }
            return;
        }
        drawGroundDecal(snare, matrices, center.add(0, 0.04, 0), r, wTime * 0.04f, 0xFFFF8A22, 0.90f);
        draw3DTorusRing(snare, matrices, center.add(0, 0.16, 0), r * 0.92f, 0.20f, 20, -wTime * 0.06f, 0xFFFFB333, 0.85f);
    }

    // =========================================================================
    // 11. MOLTEN CORE (3D Revolving Magma Cube & Sphere Mark + Colossal 3D Detonation)
    // =========================================================================
    private static void drawMoltenMark(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider consumers,
                                      Camera camera, FireVfxPayload payload, Vec3d center, Vec3d direction, long age, String phase) {
        Entity tracked = client.world != null && payload.entityId() != -1
                ? client.world.getEntityById(payload.entityId()) : null;
        Vec3d basePos = tracked != null && !"projectile_spawn".equals(phase) && !"projectile_update".equals(phase)
                ? tracked.getLerpedPos(client.getRenderTickCounter().getTickDelta(true)) : center;
        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        if ("impact".equals(phase)) {
            VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
            VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
            VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
            VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
            VertexConsumer smoke = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));
            float t = Math.min(1.0f, exactAge / 14.0f);
            float fade = 1.0f - t * 0.65f;
            draw3DTorusRing(shock, matrices, basePos.add(0, 0.25, 0), 4.8f * (0.45f + 0.65f * t), 0.42f, 22, exactAge * 0.2f, 0xFFFF8A22, 0.95f * fade);
            if (exactAge <= 3.5f) {
                draw3DSphere(flash, matrices, basePos.add(0, 1.2, 0), 1.65f, 8, 12, -exactAge * 0.3f, 0f, 0xFFFFFFFF, 0.95f * (1.0f - exactAge / 4.0f));
            }
            draw3DSphere(burst, matrices, basePos.add(0, 1.2, 0), 3.0f * (0.55f + 0.5f * t), 10, 14, exactAge * 0.25f, exactAge * 0.15f, 0xFFFF3D2E, 0.92f * fade);
            draw3DSphere(smoke, matrices, basePos.add(0, 1.4, 0), 3.6f * (0.6f + 0.55f * t), 10, 12, -exactAge * 0.14f, 0f, 0xFF8C1D22, 0.42f * fade);
            drawTaperedColumn(beam, matrices, basePos, 1.05f, 7.5f, 10, 0xFFFFD700, 0.88f * fade);
            return;
        }
        if ("projectile_spawn".equals(phase) || "projectile_update".equals(phase)) {
            VertexConsumer meteor = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_METEOR_CORE));
            VertexConsumer trail = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_TRAIL));
            Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
            draw3DVoxelBox(meteor, matrices, center, 0.42f, 0.42f, 0.42f, (float) (worldTime * 0.35), (float) (worldTime * 0.25), (float) (worldTime * 0.15), 0xFFFF6A2F, 1.0f);
            draw3DTaperedTube(trail, matrices, center, center.subtract(dir.multiply(2.1)), 0.42f, 0.04f, 8, (float) (worldTime * 0.3), 0xFFFF8A22, 0xFFC8231E, 0.90f, 0.10f);
            return;
        }
        VertexConsumer core = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
        VertexConsumer meteor = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_METEOR_CORE));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        float pulse = 1.0f + 0.14f * (float) Math.sin(worldTime * 0.45);
        Vec3d markPos = basePos.add(0, 2.38, 0);
        // Inner white-hot core + cracked outer magma cube + revolving pressure ring + 3 orbiting embers
        draw3DSphere(core, matrices, markPos, 0.34f * pulse, 6, 10, (float) (-worldTime * 0.3), 0f, 0xFFFFFFFF, 1.0f);
        draw3DVoxelBox(meteor, matrices, markPos, 0.44f * pulse, 0.44f * pulse, 0.44f * pulse,
                (float) (worldTime * 0.22), (float) (worldTime * 0.18), (float) (worldTime * 0.12), 0xFFFF6A2F, 0.94f);
        draw3DTorusRing(core, matrices, markPos, 0.86f * pulse, 0.13f, 16, (float) (-worldTime * 0.28), 0xFFFFD700, 0.90f);
        for (int i = 0; i < 3; i++) {
            double a = worldTime * 0.35 + i * (Math.PI * 2.0 / 3.0);
            Vec3d sp = markPos.add(Math.cos(a) * 0.95, 0.18 * Math.sin(worldTime * 0.4 + i), Math.sin(a) * 0.95);
            draw3DVoxelBox(spark, matrices, sp, 0.10f, 0.10f, 0.10f, (float) a, 0f, 0f, 0xFFFFF4B8, 0.95f);
        }
    }

    // =========================================================================
    // 12. CINDER REVERSAL (3D Counter Barrier Cylinder + Colossal 3D Flash Burst)
    // =========================================================================
    private static void drawCinderReversal(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider consumers,
                                          Camera camera, FireVfxPayload payload, Vec3d center, float radius, long age, String phase) {
        Entity tracked = client.world != null && payload.entityId() != -1
                ? client.world.getEntityById(payload.entityId()) : null;
        Vec3d basePos = tracked != null ? tracked.getLerpedPos(client.getRenderTickCounter().getTickDelta(true)) : center;
        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        float r = Math.max(3.2f, radius);
        if ("impact".equals(phase)) {
            float t = Math.min(1.0f, exactAge / 14.0f);
            float fade = 1.0f - t * 0.65f;
            draw3DTorusRing(shock, matrices, basePos.add(0, 0.3, 0), r * (0.45f + 0.85f * t), 0.42f, 22, exactAge * 0.2f, 0xFFFFF4B8, fade);
            if (exactAge <= 3.5f) {
                draw3DSphere(flash, matrices, basePos.add(0, 1.1, 0), r * 0.45f, 8, 12, -exactAge * 0.3f, 0f, 0xFFFFFFFF, 0.98f * (1.0f - exactAge / 4.0f));
            }
            draw3DSphere(burst, matrices, basePos.add(0, 1.1, 0), r * (0.55f + 0.35f * t), 10, 14, exactAge * 0.25f, 0f, 0xFFFF6A2F, 0.92f * fade);
            drawTaperedColumn(beam, matrices, basePos, 0.88f, 7.5f, 10, 0xFFFFE066, 0.88f * fade);
            return;
        }
        drawGroundDecal(runes, matrices, basePos.add(0, 0.04, 0), 1.95f, (float) (worldTime * 0.12), 0xFFFFD700, 0.85f);
        draw3DTorusRing(shock, matrices, basePos.add(0, 0.35, 0), 1.85f, 0.18f, 18, (float) (-worldTime * 0.18), 0xFFFFD700, 0.88f);
        draw3DTorusRing(shock, matrices, basePos.add(0, 1.65, 0), 1.72f, 0.15f, 18, (float) (worldTime * 0.22), 0xFFFF9B26, 0.84f);
    }

    // =========================================================================
    // 13. FLAME DOMAIN (3D Arena Perimeter Torus + 6 Towering 3D Erupting Pillars)
    // =========================================================================
    private static void drawFlameDomain(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                       Vec3d center, float radius, long age, String phase) {
        float r = Math.max(4.5f, radius);
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer core = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer wave = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        float wTime = (float) smoothWorldTime(age);
        drawGroundDecal(runes, matrices, center.add(0, 0.04, 0), r, wTime * 0.03f, 0xFFFF6A2F, 0.90f);
        drawGroundDecal(core, matrices, center.add(0, 0.07, 0), r * 0.58f, -wTime * 0.05f, 0xFFFFF4B8, 0.86f);
        draw3DTorusRing(wave, matrices, center.add(0, 0.26, 0), r * 0.96f, 0.38f, 24, -wTime * 0.04f, 0xFFFF9B26, 0.88f);

        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0 + wTime * 0.025;
            Vec3d p = center.add(Math.cos(a) * (r * 0.86), 0, Math.sin(a) * (r * 0.86));
            drawTaperedColumn(beam, matrices, p, 0.68f, 6.0f, 8, 0xFFFFB333, 0.86f);
            double cyc = ((wTime * 0.06 + i * 0.17) % 1.0);
            draw3DVoxelBox(spark, matrices, p.add(0, 0.5 + cyc * 4.5, 0),
                    0.10f, 0.10f, 0.10f, wTime * 0.25f + i, i, 0f, 0xFFFFF4B8, (float) (0.9 * (1.0 - cyc)));
        }
    }

    // =========================================================================
    // 15. FALLING EMBER (Sky Telegraph -> Colossal 3D Voxel Meteor -> Giant 3D Crater Detonation)
    // =========================================================================
    private static void drawFallingEmber(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                        Vec3d center, Vec3d direction, float radius, String phase, long age) {
        float r = Math.max(4.5f, radius);
        VertexConsumer tele = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer meteor = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_METEOR_CORE));
        VertexConsumer solar = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_SOLAR_CORE));
        VertexConsumer trail = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_TRAIL));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        float exactAge = smoothAge(age);
        double worldTime = smoothWorldTime(age);

        if ("prepare".equals(phase)) {
            drawGroundDecal(tele, matrices, center.add(0, 0.05, 0), r, exactAge * 0.14f, 0xFFFF3D2E, 0.95f);
            drawGroundDecal(runes, matrices, center.add(0, 0.07, 0), r * 0.68f, -exactAge * 0.22f, 0xFFFFB333, 0.9f);
            float closing = Math.max(0.35f, 1.0f - exactAge / 20.0f);
            draw3DTorusRing(shock, matrices, center.add(0, 0.12, 0), r * closing, 0.18f, 24, 0f, 0xFFFF6A2F, 0.85f);
            drawVerticalCylinder(beam, matrices, center, 0.18f, 18.0f, 6, 0xFFFF9B26, 0.35f);
            return;
        }

        if ("projectile_spawn".equals(phase) || "projectile_update".equals(phase)) {
            Vec3d flightDir = direction.lengthSquared() > 1.0E-4 ? direction.normalize() : new Vec3d(0.0, -1.0, 0.0);

            // 1. Dark volcanic rock body (texture = obsidian crust + lava veins) - solid, readable silhouette.
            float spin = (float) (worldTime * 0.18);
            draw3DVoxelBox(meteor, matrices, center, 1.05f, 0.95f, 1.15f, spin, spin * 0.7f, spin * 0.4f, 0xFFFFFFFF, 1.0f);
            draw3DVoxelBox(meteor, matrices, center.add(flightDir.multiply(-0.3)), 0.75f, 1.1f, 0.8f, -spin * 0.6f, spin, 0.4f, 0xFFE0C0A0, 1.0f);
            // Thin heated leading edge on the front only, not a full bright sphere.
            draw3DSphere(solar, matrices, center.add(flightDir.multiply(0.35)), 1.45f, 8, 12, spin, 0f, 0xFFFFB333, 0.38f);

            // 2. Long directional fire trail (inner hot core) + wider dark smoke shell behind it.
            VertexConsumer smoke = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));
            draw3DTaperedTube(beam, matrices, center, center.subtract(flightDir.multiply(5.0)), 0.55f, 0.05f, 8, (float) (worldTime * 0.3), 0xFFFFF4B8, 0xFFFF9B26, 0.8f, 0.0f);
            draw3DTaperedTube(trail, matrices, center, center.subtract(flightDir.multiply(10.0)), 1.35f, 0.4f, 10, (float) (-worldTime * 0.2), 0xFFFF9B26, 0xFFC8231E, 0.85f, 0.0f);
            draw3DTaperedTube(smoke, matrices, center.subtract(flightDir.multiply(1.5)), center.subtract(flightDir.multiply(16.0)), 1.2f, 2.6f, 10, (float) (worldTime * 0.05), 0xFF5A1A14, 0xFF2A0E0C, 0.45f, 0.0f);

            for (int s = 0; s < 5; s++) {
                double cyc = (worldTime * 0.12 + s * 0.2) % 1.0;
                double sa = s * 1.3 + worldTime * 0.2;
                Vec3d sp = center.subtract(flightDir.multiply(1.5 + cyc * 7.0)).add(Math.cos(sa) * (1.0 + cyc), 0, Math.sin(sa) * (1.0 + cyc));
                draw3DVoxelBox(spark, matrices, sp, 0.12f, 0.12f, 0.12f, (float) sa, (float) (worldTime * 0.3), 0f, 0xFFFFD27A, (float) (0.9 * (1.0 - cyc)));
            }
            return;
        }

        // Impact: brief white flash -> expanding ground shockwave -> flying rock debris -> lingering scorch.
        float t = Math.min(1.0f, exactAge / 18.0f);
        float fade = 1.0f - t;
        drawGroundDecal(runes, matrices, center.add(0, 0.04, 0), r * 1.1f, 0f, 0xFF3A0E0C, 0.85f);
        drawGroundDecal(tele, matrices, center.add(0, 0.05, 0), r * 0.6f, 0.4f, 0xFFFF6A2F, 0.8f * fade);
        draw3DTorusRing(shock, matrices, center.add(0, 0.2, 0), r * (0.3f + 1.1f * t), 0.35f, 28, 0f, lerpColor(0xFFFFF4B8, 0xFFFF3D2E, t), 0.9f * fade);
        if (exactAge <= 4.0f) {
            draw3DSphere(flash, matrices, center.add(0, 1.0, 0), r * 0.45f, 8, 12, 0f, 0f, 0xFFFFFFFF, 0.95f * (1.0f - exactAge / 4.5f));
        }
        draw3DSphere(burst, matrices, center.add(0, 0.8 + 1.5 * t, 0), r * (0.35f + 0.35f * t), 10, 14, exactAge * 0.1f, 0f, 0xFFFF6A2F, 0.8f * fade);
        drawTaperedColumn(beam, matrices, center, r * 0.3f, 6.0f * (0.5f + 0.5f * fade), 10, 0xFFFFC23A, 0.75f * fade);
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI * 0.2 + 0.3;
            double dist = r * (0.2 + 0.9 * t);
            double y = 0.4 + 4.0 * t * (1.0 - t) * (1.0 + (i % 3) * 0.4);
            draw3DVoxelBox(meteor, matrices, center.add(Math.cos(a) * dist, y, Math.sin(a) * dist),
                    0.22f, 0.22f, 0.22f, exactAge * 0.3f + i, i, 0f, 0xFFFFFFFF, fade);
        }
    }

    // =========================================================================
    // 16. FIREWALL (Colossal 3D Animated Volumetric Rampart Wall + Flickering Flame Columns & Crossing Burst)
    // =========================================================================
    private static void drawFirewall(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                    Vec3d center, Vec3d direction, float width, String phase, long age) {
        VertexConsumer wallBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIREWALL));
        VertexConsumer beamBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer sparkBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        VertexConsumer teleBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer shockBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        Vec3d dir = direction.lengthSquared() < 0.01 ? new Vec3d(0, 0, 1) : direction.normalize();
        float exactAge = smoothAge(age);

        if ("impact".equals(phase)) {
            // Barrier Crossing Punishment Burst on the enemy that crossed the Firewall
            VertexConsumer burstBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
            float t = Math.min(1.0f, exactAge / 12.0f);
            float fade = Math.max(0.1f, 1.0f - t * 0.7f);
            draw3DOrientedTorusRing(shockBuf, matrices, center, dir, 1.65f * (0.5f + 0.6f * t), 0.26f, 18, exactAge * 0.3f, 0xFFFFD700, fade);
            draw3DSphere(burstBuf, matrices, center, 1.05f * (0.6f + 0.5f * t), 8, 12, exactAge * 0.35f, 0f, 0xFFFF3D2E, fade);
            drawTaperedColumn(beamBuf, matrices, center.subtract(0, 0.8, 0), 0.58f, 4.5f, 8, 0xFFFFF4B8, fade);
            return;
        }

        Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();
        float half = (float) Math.max(4.5, width * 0.5);
        float yaw = (float) Math.atan2(dir.x, dir.z);
        double worldTime = smoothWorldTime(age);

        // 1. Scorched ground line + continuous two-layer wall of flame (outer body + brighter inner core).
        //    (Sustained events are refreshed in place, so no age-based grow animation here.)
        float span = half;
        for (int i = -2; i <= 2; i++) {
            drawGroundDecal(teleBuf, matrices, center.add(side.multiply(span * i / 2.5)).add(0, 0.04, 0), 1.2f, yaw, 0xFF8C1D22, 0.6f);
        }
        drawFlameWall(wallBuf, matrices, center, side, span, 2.6f, 16, (float) worldTime, 0.0f, 0xFFFFE7A0, 0xFFC8231E, 0.92f);
        drawFlameWall(beamBuf, matrices, center.add(dir.multiply(0.02)), side, span * 0.96f, 1.2f, 12, (float) worldTime * 1.3f, 1.7f, 0xFFFFFFFF, 0xFFFFB333, 0.55f);
        // 2. Embers rising off the crest at staggered positions.
        for (int i = -3; i <= 3; i++) {
            Vec3d segPos = center.add(side.multiply(span * (i / 3.2)));
            double cyc = (worldTime * 0.06 + Math.abs(i) * 0.31) % 1.0;
            draw3DVoxelBox(sparkBuf, matrices, segPos.add(0, 1.2 + cyc * 2.8, 0).add(dir.multiply(Math.sin(i + worldTime * 0.1) * 0.3)),
                    0.07f, 0.07f, 0.07f, (float) (worldTime * 0.25), (float) i, 0f, 0xFFFFD27A, (float) (0.9 * (1.0 - cyc)));
        }
    }

    /**
     * Continuous vertical flame curtain along {@code side}, two-sided, with per-column animated
     * crest height so the top edge flickers like real flame tongues. Texture V runs ground->tip.
     */
    private static void drawFlameWall(VertexConsumer buffer, MatrixStack matrices, Vec3d center, Vec3d side,
                                      float halfLength, float baseHeight, int columns, float time, float seed,
                                      int baseColor, int tipColor, float alpha) {
        MatrixStack.Entry entry = matrices.peek();
        int br = (baseColor >> 16) & 0xFF, bg = (baseColor >> 8) & 0xFF, bb = baseColor & 0xFF;
        int tr = (tipColor >> 16) & 0xFF, tg = (tipColor >> 8) & 0xFF, tb = tipColor & 0xFF;
        int aBase = Math.round(alpha * 255.0f);
        int aTip = Math.round(alpha * 90.0f);
        float nx = (float) -side.z;
        float nz = (float) side.x;
        for (int c = 0; c < columns; c++) {
            float f0 = c / (float) columns;
            float f1 = (c + 1) / (float) columns;
            Vec3d p0 = center.add(side.multiply((f0 * 2.0 - 1.0) * halfLength));
            Vec3d p1 = center.add(side.multiply((f1 * 2.0 - 1.0) * halfLength));
            float edge0 = (float) Math.sin(f0 * Math.PI) * 0.35f + 0.65f;
            float edge1 = (float) Math.sin(f1 * Math.PI) * 0.35f + 0.65f;
            float h0 = baseHeight * edge0 * (0.8f + 0.25f * (float) Math.sin(time * 0.35f + c * 1.1f + seed));
            float h1 = baseHeight * edge1 * (0.8f + 0.25f * (float) Math.sin(time * 0.35f + (c + 1) * 1.1f + seed));
            float u0 = f0 * 2.0f;
            float u1 = f1 * 2.0f;
            float x0 = (float) p0.x, z0 = (float) p0.z, x1 = (float) p1.x, z1 = (float) p1.z;
            float y = (float) center.y;
            // front
            vertexNormal(buffer, entry, x0, y, z0, u0, 1f, br, bg, bb, aBase, nx, 0f, nz);
            vertexNormal(buffer, entry, x1, y, z1, u1, 1f, br, bg, bb, aBase, nx, 0f, nz);
            vertexNormal(buffer, entry, x1, y + h1, z1, u1, 0f, tr, tg, tb, aTip, nx, 0f, nz);
            vertexNormal(buffer, entry, x0, y + h0, z0, u0, 0f, tr, tg, tb, aTip, nx, 0f, nz);
            // back
            vertexNormal(buffer, entry, x1, y, z1, u1, 1f, br, bg, bb, aBase, -nx, 0f, -nz);
            vertexNormal(buffer, entry, x0, y, z0, u0, 1f, br, bg, bb, aBase, -nx, 0f, -nz);
            vertexNormal(buffer, entry, x0, y + h0, z0, u0, 0f, tr, tg, tb, aTip, -nx, 0f, -nz);
            vertexNormal(buffer, entry, x1, y + h1, z1, u1, 0f, tr, tg, tb, aTip, -nx, 0f, -nz);
        }
    }

    // =========================================================================
    // 18. INFERNAL RING (Colossal 3D Volumetric Torus Ring + 6 Orbiting 3D Fire Spheres, Conduits & Central Convergence)
    // =========================================================================
    private static void drawInfernalRing(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                        Vec3d center, float radius, long age, String phase) {
        float r = Math.max(5.5f, radius);
        VertexConsumer ringBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_INFERNAL_RING));
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer coreBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
        VertexConsumer proj = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_PROJECTILE));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer spark = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        if ("impact".equals(phase)) {
            float t = Math.min(1.0f, exactAge / 14.0f);
            float fade = Math.max(0.12f, 1.0f - t * 0.75f);
            draw3DTorusRing(shock, matrices, center.add(0, 0.45, 0), r * (0.4f + 0.65f * t), 0.42f, 24, exactAge * 0.2f, 0xFFFFE066, fade);
            draw3DTorusRing(shock, matrices, center.add(0, 1.25, 0), r * (0.75f + 0.25f * t), 0.28f, 20, -exactAge * 0.25f, 0xFFFF6A2F, fade * 0.85f);
            return;
        }

        // Layer 5 (Environment): Ground Magic Formation + Central Convergence Core + Volumetric Torus Perimeter
        float pulse = 1.0f + 0.08f * (float) Math.sin(worldTime * 0.25);
        drawGroundDecal(ringBuf, matrices, center.add(0, 0.05, 0), r, (float) (worldTime * 0.04), 0xFFFF8A22, 0.92f);
        drawGroundDecal(runesBuf, matrices, center.add(0, 0.07, 0), r * 0.62f, (float) (-worldTime * 0.06), 0xFFFFD700, 0.84f);
        drawGroundDecal(coreBuf, matrices, center.add(0, 0.09, 0), r * 0.22f * pulse, (float) (worldTime * 0.12), 0xFFFFF4B8, 0.94f);
        draw3DSphere(coreBuf, matrices, center.add(0, 0.65, 0), 0.42f * pulse, 6, 10, (float) (worldTime * 0.25), 0f, 0xFFFFFFFF, 0.95f);
        draw3DTorusRing(ringBuf, matrices, center.add(0, 0.35, 0), r * 0.95f, 0.42f, 26, (float) (-worldTime * 0.05), 0xFFFF6A2F, 0.90f);

        // Layer 1, 2, 4: Six Orbiting Dual-Layer Fire Orbs + Radial Convergence Conduits + Rising Columns + Embers
        for (int i = 0; i < 6; i++) {
            double a = worldTime * 0.14 + i * Math.PI / 3.0;
            Vec3d orbPos = center.add(Math.cos(a) * (r * 0.88), 0.95 + 0.12 * Math.sin(worldTime * 0.22 + i), Math.sin(a) * (r * 0.88));
            draw3DSphere(beam, matrices, orbPos, 0.36f, 6, 10, (float) (-worldTime * 0.35), 0f, 0xFFFFFFFF, 0.98f);
            draw3DSphere(proj, matrices, orbPos, 0.66f, 8, 12, (float) (worldTime * 0.3), (float) (worldTime * 0.2), 0xFFFF9B26, 0.88f);
            drawTaperedColumn(beam, matrices, center.add(Math.cos(a) * (r * 0.92), 0, Math.sin(a) * (r * 0.92)),
                    0.46f, 3.8f, 8, 0xFFFFB333, 0.82f);
            // Energy ribbon linking each perimeter orb to the central convergence core
            if ((i & 1) == 0) {
                draw3DTaperedTube(ribbon, matrices, orbPos, center.add(0, 0.65, 0), 0.22f, 0.10f, 5, (float) (worldTime * 0.2),
                        0xFFFF9B26, 0xFFFFF4B8, 0.72f, 0.88f);
            }
            double cyc = ((worldTime * 0.08 + i * 0.16) % 1.0);
            draw3DVoxelBox(spark, matrices, orbPos.add(0, 0.3 + cyc * 1.8, 0),
                    0.09f, 0.09f, 0.09f, (float) (worldTime * 0.3 + i), i, 0f, 0xFFFFF4B8, (float) (0.9 * (1.0 - cyc)));
        }
    }

    // =========================================================================
    // 20. THERMAL OVERLOAD (Colossal 3D Expanding Heat Nova Dome + Triple 3D Torus Waves & Pillar)
    // =========================================================================
    private static void drawThermalOverload(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                           Vec3d center, float radius, long age, String phase) {
        float r = Math.max(4.5f, radius);
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer heat = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_HEAT_DISTORTION));
        VertexConsumer smoke = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));

        float exactAge = smoothAge(age);
        float t = Math.min(1.0f, exactAge / 20.0f);
        float fade = Math.max(0.08f, 1.0f - t * 0.68f);

        drawGroundDecal(runes, matrices, center.add(0, 0.04, 0), r * 1.08f, exactAge * 0.04f, 0xFFFF6A2F, fade * 0.85f);
        draw3DTorusRing(shock, matrices, center.add(0, 0.3, 0), r * (0.55f + 0.68f * t), 0.52f, 24, exactAge * 0.15f, 0xFFFF3D2E, fade);
        draw3DTorusRing(shock, matrices, center.add(0, 1.8, 0), r * (0.42f + 0.52f * t), 0.38f, 20, -exactAge * 0.2f, 0xFFFFD700, fade * 0.88f);
        if (exactAge <= 4.0f) {
            draw3DSphere(flash, matrices, center.add(0, 1.5, 0), r * 0.38f, 8, 12, -exactAge * 0.3f, 0f, 0xFFFFFFFF, 0.96f * (1.0f - exactAge / 4.5f));
        }
        draw3DSphere(burst, matrices, center.add(0, 1.5, 0), r * (0.58f + 0.35f * t), 12, 16, exactAge * 0.22f, exactAge * 0.14f, 0xFFFF6A2F, fade * 0.92f);
        draw3DSphere(heat, matrices, center.add(0, 1.5, 0), r * (0.76f + 0.38f * t), 10, 14, -exactAge * 0.18f, -exactAge * 0.12f, 0xFFFFD700, fade * 0.68f);
        draw3DSphere(smoke, matrices, center.add(0, 1.7, 0), r * (0.88f + 0.45f * t), 10, 12, exactAge * 0.1f, 0f, 0xFF8C1D22, fade * 0.42f);
        drawTaperedColumn(beam, matrices, center, r * 0.42f, 13.5f, 12, 0xFFFFF4B8, fade * 0.90f);
    }

    // =========================================================================
    // 21. SOLAR CORE (Tier VI Ultimate — 3D Miniature Star + Gyroscopic Armillary Rings + Prominence Flares + Pulse Waves)
    // =========================================================================
    private static void drawSolarCore(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                     Vec3d center, float radius, long age, String phase) {
        float r = Math.max(7.5f, radius);
        VertexConsumer solar = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_SOLAR_CORE));
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer core = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
        VertexConsumer tele = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer heat = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_HEAT_DISTORTION));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer proj = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_PROJECTILE));

        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        if ("prepare".equals(phase)) {
            // 30-tick Solar Ascension: Sun rises from ground center to y+5.2m while 6 energy beams converge into it
            float prog = Math.min(1.0f, exactAge / 30.0f);
            double sunY = 1.2 + 4.0 * prog;
            Vec3d risingSun = center.add(0, sunY, 0);
            float coreScale = 0.45f + 0.55f * prog;

            drawGroundDecal(tele, matrices, center.add(0, 0.05, 0), r, (float) (worldTime * 0.08), 0xFFFFD700, 0.92f);
            drawGroundDecal(runes, matrices, center.add(0, 0.08, 0), r * (1.0f - 0.35f * prog), (float) (-worldTime * 0.14), 0xFFFFF4B8, 0.95f);
            draw3DTorusRing(shock, matrices, center.add(0, 0.3, 0), r * 0.92f, 0.42f, 24, (float) (-worldTime * 0.12), 0xFFFF6A2F, 0.9f);

            // Rising 3D Solar Sphere + Gyroscopic Ring
            draw3DSphere(beam, matrices, risingSun, 1.85f * coreScale, 10, 14, (float) (worldTime * 0.18), 0f, 0xFFFFFFFF, 1.0f);
            draw3DSphere(solar, matrices, risingSun, 2.75f * coreScale, 12, 16, (float) (worldTime * 0.15), (float) (worldTime * 0.1), 0xFFFFD700, 0.92f);
            draw3DSphere(heat, matrices, risingSun, 3.65f * coreScale, 12, 16, (float) (-worldTime * 0.12), 0f, 0xFFFF6A2F, 0.72f);
            draw3DOrientedTorusRing(core, matrices, risingSun, new Vec3d(Math.sin(worldTime * 0.1), 1.0, Math.cos(worldTime * 0.1)),
                    4.4f * coreScale, 0.32f, 22, (float) (worldTime * 0.2), 0xFFFFE066, 0.92f);

            // 6 Perimeter Convergence Beams feeding the rising Solar Core
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3.0 + worldTime * 0.06;
                Vec3d baseAnchor = center.add(Math.cos(a) * (r * 0.85), 0.1, Math.sin(a) * (r * 0.85));
                draw3DTaperedTube(beam, matrices, baseAnchor, risingSun, 0.42f, 0.18f, 6, (float) (worldTime * 0.25 + i),
                        0xFFFF9B26, 0xFFFFFFFF, 0.88f, 0.96f);
            }
            return;
        }

        if ("impact".equals(phase)) {
            // Periodic Solar Flare Pulse Detonation: Expanding Helical Shockwave + Downward Solar Pillar + 8 Radial Prominence Rays
            VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
            VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
            float t = Math.min(1.0f, exactAge / 14.0f);
            float fade = Math.max(0.10f, 1.0f - t * 0.7f);
            Vec3d sunPos = center.add(0, 5.2, 0);

            draw3DTorusRing(shock, matrices, center.add(0, 0.35, 0), r * (0.25f + 0.85f * t), 0.56f, 26, exactAge * 0.22f, 0xFFFFF4B8, fade);
            draw3DTorusRing(shock, matrices, center.add(0, 1.8, 0), r * (0.2f + 0.68f * t), 0.38f, 22, -exactAge * 0.28f, 0xFFFF6A2F, fade * 0.9f);
            draw3DSphere(burst, matrices, sunPos, 4.6f * (0.8f + 0.4f * t), 12, 16, exactAge * 0.25f, 0f, 0xFFFFD700, fade * 0.88f);
            if (exactAge <= 4.0f) {
                draw3DSphere(flash, matrices, center.add(0, 1.2, 0), r * 0.35f, 10, 14, -exactAge * 0.3f, 0f, 0xFFFFFFFF, 0.95f * (1.0f - exactAge / 4.5f));
            }

            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4.0 + exactAge * 0.05;
                Vec3d groundRayEnd = center.add(Math.cos(a) * (r * (0.4 + 0.6 * t)), 0.2, Math.sin(a) * (r * (0.4 + 0.6 * t)));
                draw3DTaperedTube(beam, matrices, sunPos, groundRayEnd, 0.52f, 0.20f, 6, exactAge * 0.3f, 0xFFFFFFFF, 0xFFFF6A2F, fade, fade * 0.7f);
            }
            return;
        }

        // Active Sustained State: Colossal 3D Levitating Star + 3 Nested Spheres + 3 Tilted 3D Gyroscopic Armillary Rings + 6 Orbiting Solar Satellites + 6 Ground Light Pillars
        Vec3d sunPos = center.add(0, 5.2, 0);
        float pulse = 1.0f + 0.08f * (float) Math.sin(worldTime * 0.25);

        // Ground Astrolabe Dial & Perimeter Torus
        drawGroundDecal(tele, matrices, center.add(0, 0.04, 0), r, (float) (-worldTime * 0.03), 0xFFFFB333, 0.92f);
        drawGroundDecal(runes, matrices, center.add(0, 0.07, 0), r * 0.72f, (float) (worldTime * 0.05), 0xFFFFF4B8, 0.88f);
        draw3DTorusRing(shock, matrices, center.add(0, 0.32, 0), r * 0.96f, 0.48f, 28, (float) (worldTime * 0.05), 0xFFFF8A22, 0.90f);

        // Triple-layered 3D Sun (White Photosphere + Golden Chromosphere + Shimmering Outer Corona)
        draw3DSphere(beam, matrices, sunPos, 2.15f * pulse, 10, 14, (float) (worldTime * 0.14), (float) (worldTime * 0.09), 0xFFFFFFFF, 1.0f);
        draw3DSphere(solar, matrices, sunPos, 3.15f * pulse, 12, 16, (float) (-worldTime * 0.09), (float) (worldTime * 0.06), 0xFFFFD700, 0.90f);
        draw3DSphere(heat, matrices, sunPos, 4.25f * pulse, 12, 16, (float) (worldTime * 0.06), (float) (-worldTime * 0.05), 0xFFFF6A2F, 0.65f);

        // 3 Tilted 3D Gyroscopic Armillary Rings rotating around the Sun on independent 3D axes
        Vec3d axis1 = new Vec3d(Math.sin(worldTime * 0.07) * 0.55, 1.0, Math.cos(worldTime * 0.07) * 0.55);
        Vec3d axis2 = new Vec3d(1.0, Math.sin(worldTime * 0.09) * 0.65, -Math.cos(worldTime * 0.09) * 0.65);
        Vec3d axis3 = new Vec3d(-Math.cos(worldTime * 0.06) * 0.75, 0.75, Math.sin(worldTime * 0.06));
        draw3DOrientedTorusRing(core, matrices, sunPos, axis1, 5.1f * pulse, 0.30f, 24, (float) (worldTime * 0.16), 0xFFFFF4B8, 0.94f);
        draw3DOrientedTorusRing(runes, matrices, sunPos, axis2, 5.8f * pulse, 0.25f, 24, (float) (-worldTime * 0.14), 0xFFFFB333, 0.88f);
        draw3DOrientedTorusRing(shock, matrices, sunPos, axis3, 6.4f * pulse, 0.22f, 24, (float) (worldTime * 0.12), 0xFFFF6A2F, 0.82f);

        // Central Sun-to-Ground Conduit Pillar + 6 Orbiting Solar Satellites & Diagonal Sunbeams
        drawTaperedColumn(beam, matrices, center, 1.35f, 11.2f, 12, 0xFFFFF4B8, 0.85f);
        for (int i = 0; i < 6; i++) {
            double a = worldTime * 0.08 + i * Math.PI / 3.0;
            Vec3d satPos = sunPos.add(Math.cos(a) * 5.6, Math.sin(worldTime * 0.15 + i) * 0.85, Math.sin(a) * 5.6);
            draw3DSphere(proj, matrices, satPos, 0.54f, 6, 10, (float) (worldTime * 0.3), 0f, 0xFFFFFFFF, 0.98f);
            Vec3d groundAnchor = center.add(Math.cos(a) * (r * 0.82), 0.15, Math.sin(a) * (r * 0.82));
            draw3DTaperedTube(ribbon, matrices, satPos, groundAnchor, 0.30f, 0.52f, 6, (float) (worldTime * 0.2 + i),
                    0xFFFFF4B8, 0xFFFF6A2F, 0.84f, 0.72f);
            drawTaperedColumn(beam, matrices, groundAnchor, 0.52f, 3.2f, 8, 0xFFFFD700, 0.80f);
        }
    }

    // =========================================================================
    // 22. INFERNAL PRISON (Tier VI Ultimate — 12 Sculpted 3D Obelisk Pillars + Escape Gate + Diagonal Chains + Spire)
    // =========================================================================
    private static void drawInfernalPrison(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                          Vec3d center, float radius, long age, String phase) {
        float r = Math.max(7.5f, radius);
        VertexConsumer ringBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_INFERNAL_RING));
        VertexConsumer cageBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_INFERNAL_PRISON_CAGE));
        VertexConsumer runesBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer coreBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
        VertexConsumer ribbonBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer beamBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer shockBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));

        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        if ("impact".equals(phase)) {
            // Inward Constriction Warden Pulse every tick-zone pulse
            float t = Math.min(1.0f, exactAge / 14.0f);
            float contract = 1.0f - 0.65f * t;
            float fade = Math.max(0.12f, 1.0f - t * 0.7f);
            draw3DTorusRing(shockBuf, matrices, center.add(0, 0.5, 0), r * contract, 0.48f, 26, -exactAge * 0.25f, 0xFFFF3D2E, fade);
            draw3DTorusRing(shockBuf, matrices, center.add(0, 3.6, 0), r * contract, 0.38f, 24, exactAge * 0.25f, 0xFFFFD700, fade * 0.9f);
            return;
        }

        // Slam-down emergence animation over first 10 ticks
        float slam = Math.min(1.0f, Math.max(0.25f, exactAge / 10.0f));
        float cageHeight = 7.6f * slam;

        // 1. Multi-layer Prison Floor Seal + 3 Tiered 3D Collar Rings (Base, Mid-Ward, Crown)
        drawGroundDecal(ringBuf, matrices, center.add(0, 0.05, 0), r * 1.04f, (float) (worldTime * 0.025), 0xFFFF3D2E, 0.94f);
        drawGroundDecal(runesBuf, matrices, center.add(0, 0.08, 0), r * 0.76f, (float) (-worldTime * 0.04), 0xFFFFB333, 0.86f);
        draw3DTorusRing(ringBuf, matrices, center.add(0, 0.35, 0), r, 0.48f, 28, (float) (worldTime * 0.03), 0xFFFF6A2F, 0.94f);
        draw3DTorusRing(ringBuf, matrices, center.add(0, cageHeight * 0.48, 0), r, 0.38f, 28, (float) (-worldTime * 0.04), 0xFFFF9B26, 0.90f);
        draw3DTorusRing(ringBuf, matrices, center.add(0, cageHeight * 0.92, 0), r, 0.45f, 28, (float) (worldTime * 0.03), 0xFFFFD700, 0.92f);

        // 2. Central Overhead Warden Eye Core suspended at y + 8.6m
        Vec3d wardenApex = center.add(0, cageHeight + 1.2, 0);
        draw3DSphere(coreBuf, matrices, wardenApex, 1.25f, 8, 12, (float) (worldTime * 0.18), 0f, 0xFFFFFFFF, 0.96f);
        draw3DVoxelBox(cageBuf, matrices, wardenApex, 1.02f, 1.02f, 1.02f, (float) (-worldTime * 0.14), (float) (worldTime * 0.12), 0f, 0xFFFF3D2E, 0.92f);

        // 3. Twelve Sculpted 3D Prison Obelisks + Diagonal Binding Chains + Converging Spire Ribs
        // (Index 0 leaves a visual Escape Gate Archway per Infernal Prison's design!)
        Vec3d[] pillarBases = new Vec3d[12];
        Vec3d[] pillarTops = new Vec3d[12];
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            pillarBases[i] = center.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            pillarTops[i] = pillarBases[i].add(0, cageHeight, 0);
        }

        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            float yaw = (float) -a;
            Vec3d base = pillarBases[i];
            Vec3d top = pillarTops[i];

            if (i == 0) {
                // Escape Route Threshold Gate: shorter glowing threshold pylons & overhead lintel beam instead of full prison bar
                draw3DVoxelBox(coreBuf, matrices, base.add(0, 0.6, 0), 0.55f, 0.6f, 0.55f, yaw, 0f, 0f, 0xFF65E58A, 0.92f);
                drawTaperedColumn(beamBuf, matrices, base, 0.35f, 2.2f, 6, 0xFFFFF4B8, 0.75f);
                continue;
            }

            // Sculpted 3D Obelisk Pedestal + Core Bar Cylinder + Rotating Voxel Lock Cuffs + Crown Spike
            draw3DVoxelBox(cageBuf, matrices, base.add(0, 0.75, 0), 0.68f, 0.75f, 0.68f, yaw, 0f, 0f, 0xFFFF6A2F, 0.96f);
            drawVerticalCylinder(cageBuf, matrices, base, 0.76f, cageHeight, 10, 0xFFFFD700, 0.94f);
            drawVerticalCylinder(beamBuf, matrices, base, 0.34f, cageHeight + 0.8f, 6, 0xFFFFFFFF, 0.88f);
            draw3DVoxelBox(coreBuf, matrices, base.add(0, cageHeight * 0.48, 0), 0.62f, 0.38f, 0.62f,
                    (float) (worldTime * 0.15 + i), 0f, 0f, 0xFFFFE066, 0.95f);
            draw3DTaperedTube(cageBuf, matrices, top, top.add(0, 1.65, 0), 0.65f, 0.04f, 6, 0f, 0xFFFFF4B8, 0xFFFF3D2E, 0.98f, 0.9f);

            // Converging Apex Spire Rib from pillar top to the central Warden Eye
            if ((i & 1) == 1) {
                draw3DTaperedTube(ribbonBuf, matrices, top, wardenApex, 0.28f, 0.16f, 6, (float) (worldTime * 0.15),
                        0xFFFFD700, 0xFFFF3D2E, 0.90f, 0.95f);
            }

            // Diagonal Cross-Bracing Flame Chains between adjacent pillars (skipping the Escape Gate gap at 0)
            int next = (i + 1) % 12;
            if (next != 0) {
                Vec3d pA1 = base.add(0, cageHeight * 0.22, 0);
                Vec3d pB2 = pillarBases[next].add(0, cageHeight * 0.78, 0);
                Vec3d pA2 = base.add(0, cageHeight * 0.78, 0);
                Vec3d pB1 = pillarBases[next].add(0, cageHeight * 0.22, 0);
                draw3DTaperedTube(ribbonBuf, matrices, pA1, pB2, 0.16f, 0.16f, 5, (float) (worldTime * 0.25), 0xFFFFB333, 0xFFFF3D2E, 0.86f, 0.86f);
                draw3DTaperedTube(ribbonBuf, matrices, pA2, pB1, 0.16f, 0.16f, 5, (float) (-worldTime * 0.25), 0xFFFF3D2E, 0xFFFFB333, 0.86f, 0.86f);
            }
        }
    }

    // =========================================================================
    // 23. FINAL EMBER (Tier VI Ultimate — Imploding Dying Star -> Apocalyptic 3D Supernova Cataclysm)
    // =========================================================================
    private static void drawFinalEmber(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                      Vec3d center, float radius, String phase, long age) {
        float r = Math.max(7.0f, radius);
        VertexConsumer meteor = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_METEOR_CORE));
        VertexConsumer solar = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_SOLAR_CORE));
        VertexConsumer runes = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_RUNES));
        VertexConsumer core = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FORMATION_CORE));
        VertexConsumer tele = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));
        VertexConsumer ribbon = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer diss = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_DISSIPATION));

        double worldTime = smoothWorldTime(age);
        float exactAge = smoothAge(age);

        if ("prepare".equals(phase)) {
            // 30-Tick Singularity Implosion: Outer rings & 8 Vacuum Streams collapse inward into a hyper-dense Dying Ember Star
            float prog = Math.min(1.0f, exactAge / 30.0f);
            // Compresses from 1.0 down to 0.18 right before detonation
            float implosion = Math.max(0.18f, 1.0f - 0.82f * (prog * prog));
            float spinSpeed = (float) (worldTime * (0.18 + 0.45 * prog));
            Vec3d singularityPos = center.add(0, 3.2 - 1.4 * prog, 0);

            drawGroundDecal(tele, matrices, center.add(0, 0.05, 0), r, spinSpeed * 0.4f, 0xFFFF3D2E, 0.95f);
            drawGroundDecal(runes, matrices, center.add(0, 0.08, 0), r * implosion, -spinSpeed * 0.8f, 0xFFFFF4B8, 0.96f);
            draw3DTorusRing(shock, matrices, center.add(0, 0.3, 0), r * implosion, 0.45f, 24, -spinSpeed, 0xFFFF3D2E, 0.95f);
            draw3DTorusRing(core, matrices, singularityPos, r * 0.72f * implosion, 0.28f, 22, spinSpeed, 0xFFFFD700, 0.92f);

            // Hyper-dense Dying Star Core + Tumbling Cracked Magma Shell
            float starRadius = 2.65f * Math.max(0.32f, 1.0f - 0.65f * prog);
            draw3DSphere(flash, matrices, singularityPos, starRadius * 0.72f, 10, 14, spinSpeed, -spinSpeed, 0xFFFFFFFF, 1.0f);
            draw3DSphere(meteor, matrices, singularityPos, starRadius, 12, 16, -spinSpeed, spinSpeed * 0.7f, 0xFFFF6A2F, 0.94f);
            draw3DVoxelBox(meteor, matrices, singularityPos, starRadius * 0.85f, starRadius * 0.85f, starRadius * 0.85f,
                    spinSpeed * 1.2f, -spinSpeed, spinSpeed * 0.5f, 0xFFFFE066, 0.90f);

            // 8 Inward-Sucking Vacuum Energy Streams & Orbiting Ember Shards pulled into the Singularity
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4.0 + prog * 2.4;
                double pullDist = r * (1.05 - 0.85 * prog);
                Vec3d outerPoint = center.add(Math.cos(a) * pullDist, 0.4 + (i % 2) * 2.2 * (1.0 - prog), Math.sin(a) * pullDist);
                draw3DTaperedTube(ribbon, matrices, outerPoint, singularityPos, 0.38f, 0.10f, 6, spinSpeed,
                        0xFFFF3D2E, 0xFFFFFFFF, 0.85f, 0.98f);
                draw3DVoxelBox(core, matrices, outerPoint, 0.28f, 0.28f, 0.28f, spinSpeed, (float) a, 0f, 0xFFFFF4B8, 0.95f);
            }
            drawTaperedColumn(beam, matrices, center, 1.25f * implosion, 20.0f, 10, 0xFFFFF4B8, 0.90f);
            return;
        }

        // Supernova Cataclysm Release: Triple Shockwaves + Nested Blast Domes + Mushroom Plume + 8 Radial Magma Spires + Scorched Crater
        float t = Math.min(1.0f, exactAge / 24.0f);
        float fade = Math.max(0.08f, 1.0f - t * 0.62f);

        // 1. Scorched Apocalyptic Crater Decal
        drawGroundDecal(runes, matrices, center.add(0, 0.05, 0), r * 1.15f, exactAge * 0.02f, 0xFFFF6A2F, fade * 0.95f);
        drawGroundDecal(core, matrices, center.add(0, 0.08, 0), r * 0.75f, -exactAge * 0.04f, 0xFFFFF4B8, fade * 0.92f);

        // 2. Three Expanding 3D Shockwave Rings (Ground Wave, Mid-Air Wave, Tilted Equatorial Nova Ring)
        draw3DTorusRing(shock, matrices, center.add(0, 0.45, 0), r * (0.55f + 0.85f * t), 0.72f, 28, exactAge * 0.15f, 0xFFFFF4B8, fade);
        draw3DTorusRing(shock, matrices, center.add(0, 3.4, 0), r * (0.42f + 0.65f * t), 0.54f, 24, -exactAge * 0.2f, 0xFFFF3D2E, fade * 0.92f);
        draw3DOrientedTorusRing(core, matrices, center.add(0, 2.6, 0), new Vec3d(0.35, 1.0, -0.25),
                r * (0.5f + 0.75f * t), 0.42f, 24, exactAge * 0.25f, 0xFFFFD700, fade * 0.90f);

        // 3. Three Nested 3D Supernova Domes (White Singularity Flash -> Solar Gold Fireball -> Crimson Dissipation Shell)
        if (exactAge <= 5.0f) {
            draw3DSphere(flash, matrices, center.add(0, 2.4, 0), r * 0.42f, 10, 14, -exactAge * 0.25f, 0f, 0xFFFFFFFF, 0.98f * (1.0f - exactAge / 5.5f));
        }
        draw3DSphere(burst, matrices, center.add(0, 2.6, 0), r * (0.62f + 0.45f * t), 12, 16, exactAge * 0.2f, exactAge * 0.12f, 0xFFFF6A2F, fade * 0.94f);
        draw3DSphere(diss, matrices, center.add(0, 2.8, 0), r * (0.78f + 0.52f * t), 12, 16, -exactAge * 0.14f, -exactAge * 0.08f, 0xFF8C1D22, fade * 0.48f);

        // 4. Heaven-Piercing 24m Cataclysm Pillar + Ascending 3D Mushroom Cloud Cap & Crown Torus
        drawTaperedColumn(beam, matrices, center, r * 0.45f, 24.0f, 14, 0xFFFFF4B8, fade * 0.92f);
        double plumeY = 7.5 + 6.5 * t;
        Vec3d plumeCenter = center.add(0, plumeY, 0);
        draw3DSphere(solar, matrices, plumeCenter, r * (0.42f + 0.28f * t), 10, 14, exactAge * 0.15f, 0f, 0xFFFF9B26, fade * 0.86f);
        draw3DTorusRing(shock, matrices, plumeCenter, r * (0.55f + 0.35f * t), 0.48f, 22, -exactAge * 0.18f, 0xFFFFD700, fade * 0.88f);

        // 5. Eight Radial Erupting Magma Spires & Flying Voxel Meteor Boulders
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0 + exactAge * 0.03;
            double dist = r * (0.35 + 0.62 * t);
            Vec3d spirePos = center.add(Math.cos(a) * dist, 0, Math.sin(a) * dist);
            Vec3d spireTip = spirePos.add(Math.cos(a) * 1.8, 5.5 * (1.0 - t * 0.3), Math.sin(a) * 1.8);
            draw3DTaperedTube(meteor, matrices, spirePos, spireTip, 0.72f, 0.12f, 6, (float) a, 0xFFFFD700, 0xFFFF3D2E, fade * 0.95f, fade * 0.85f);

            // Ejected 3D Voxel Magma Boulders arcing outward
            double arcY = 1.5 + 5.5 * Math.sin(t * Math.PI);
            Vec3d boulderPos = center.add(Math.cos(a + 0.35) * (dist * 1.05), arcY, Math.sin(a + 0.35) * (dist * 1.05));
            draw3DVoxelBox(meteor, matrices, boulderPos, 0.45f, 0.45f, 0.45f, exactAge * 0.35f, (float) a, exactAge * 0.25f, 0xFFFFF4B8, fade * 0.94f);
        }
    }

    // =========================================================================
    // Burn Status Aura (3D Revolving Flame Ring + Rising 3D Voxel Embers)
    // =========================================================================
    private static void drawBurnStatus(MinecraftClient client, MatrixStack matrices,
                                      VertexConsumerProvider consumers, Camera camera,
                                      FireVfxPayload payload, long age) {
        Entity target = client.world != null && payload.entityId() != -1
                ? client.world.getEntityById(payload.entityId()) : null;
        Vec3d pos = target != null ? target.getLerpedPos(client.getRenderTickCounter().getTickDelta(true)) : payload.position();
        float wTime = (float) smoothWorldTime(age);

        VertexConsumer burnBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_BURN_STATUS));
        VertexConsumer sparkBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));
        draw3DTorusRing(burnBuf, matrices, pos.add(0, 0.85, 0), 0.55f, 0.10f, 12, wTime * 0.22f, 0xFFFF8A22, 0.85f);
        for (int i = 0; i < 2; i++) {
            double cyc = ((wTime * 0.08 + i * 0.5) % 1.0);
            double a = wTime * 0.25 + i * Math.PI;
            draw3DVoxelBox(sparkBuf, matrices, pos.add(Math.cos(a) * 0.42, 0.4 + cyc * 1.2, Math.sin(a) * 0.42),
                    0.07f, 0.07f, 0.07f, wTime * 0.3f, i, 0f, 0xFFFFF4B8, (float) (0.9 * (1.0 - cyc)));
        }
    }

    // =========================================================================
    // Fallback
    // =========================================================================
    private static void drawFallback(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera,
                                    Vec3d center, float radius, String id, String phase) {
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        drawGroundDecal(shock, matrices, center.add(0, 0.05, 0), Math.max(1.0f, radius), 0f, 0xFFFF6A2F, 0.85f);
    }

    // =========================================================================
    // RENDERING PRIMITIVES
    // =========================================================================

    /** Continuous world time (ticks + tickDelta) for 60+ FPS smooth rotations and oscillations. */
    private static double smoothWorldTime(long fallbackAge) {
        MinecraftClient client = MinecraftClient.getInstance();
        return (client.world != null ? client.world.getTime() : fallbackAge) + currentTickDelta;
    }

    /** Continuous event age (ticks + tickDelta) for smooth burst/expansion interpolations. */
    private static float smoothAge(long age) {
        return Math.max(0.0f, age + currentTickDelta);
    }

    /** Camera-facing 2D billboard in 3D world space. */
    private static void drawBillboard(VertexConsumer buffer, MatrixStack matrices, Camera camera,
                                     Vec3d pos, float size, float rotAngle, int color, float alpha) {
        Vector3f right = camera.getHorizontalPlane();
        Vector3f up = camera.getVerticalPlane();
        if (right == null || up == null) {
            return;
        }

        float half = size * 0.5f;
        float cos = (float) Math.cos(rotAngle);
        float sin = (float) Math.sin(rotAngle);

        float rx = (right.x * cos - up.x * sin) * half;
        float ry = (right.y * cos - up.y * sin) * half;
        float rz = (right.z * cos - up.z * sin) * half;

        float ux = (right.x * sin + up.x * cos) * half;
        float uy = (right.y * sin + up.y * cos) * half;
        float uz = (right.z * sin + up.z * cos) * half;

        Vector3f look = camera.getHorizontalPlane().cross(camera.getVerticalPlane(), new Vector3f());
        float nx = -look.x, ny = -look.y, nz = -look.z;

        MatrixStack.Entry entry = matrices.peek();
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = Math.round(alpha * 255.0f);

        vertexNormal(buffer, entry, (float) (pos.x - rx - ux), (float) (pos.y - ry - uy), (float) (pos.z - rz - uz), 0f, 1f, r, g, b, a, nx, ny, nz);
        vertexNormal(buffer, entry, (float) (pos.x + rx - ux), (float) (pos.y + ry - uy), (float) (pos.z + rz - uz), 1f, 1f, r, g, b, a, nx, ny, nz);
        vertexNormal(buffer, entry, (float) (pos.x + rx + ux), (float) (pos.y + ry + uy), (float) (pos.z + rz + uz), 1f, 0f, r, g, b, a, nx, ny, nz);
        vertexNormal(buffer, entry, (float) (pos.x - rx + ux), (float) (pos.y - ry + uy), (float) (pos.z - rz + uz), 0f, 0f, r, g, b, a, nx, ny, nz);
    }

    /** Ground-aligned planar square decal (e.g. magic circles, formation runes, telegraphs). */
    private static void drawGroundDecal(VertexConsumer buffer, MatrixStack matrices,
                                       Vec3d center, float radius, float rotAngle, int color, float alpha) {
        MatrixStack.Entry entry = matrices.peek();
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = Math.round(alpha * 255.0f);

        float cos = (float) Math.cos(rotAngle) * radius;
        float sin = (float) Math.sin(rotAngle) * radius;

        float x0 = (float) center.x + (-cos - sin);
        float z0 = (float) center.z + (-sin + cos);

        float x1 = (float) center.x + (cos - sin);
        float z1 = (float) center.z + (sin + cos);

        float x2 = (float) center.x + (cos + sin);
        float z2 = (float) center.z + (sin - cos);

        float x3 = (float) center.x + (-cos + sin);
        float z3 = (float) center.z + (-sin - cos);

        float y = (float) center.y;

        vertexNormal(buffer, entry, x0, y, z0, 0f, 0f, r, g, b, a, 0f, 1f, 0f);
        vertexNormal(buffer, entry, x1, y, z1, 1f, 0f, r, g, b, a, 0f, 1f, 0f);
        vertexNormal(buffer, entry, x2, y, z2, 1f, 1f, r, g, b, a, 0f, 1f, 0f);
        vertexNormal(buffer, entry, x3, y, z3, 0f, 1f, r, g, b, a, 0f, 1f, 0f);
    }

    /** Vertical translucent cylinder (pillars of light, prison bars, etc.) with radial outward normals. */
    private static void drawVerticalCylinder(VertexConsumer buffer, MatrixStack matrices,
                                            Vec3d base, float radius, float height,
                                            int segments, int color, float alpha) {
        MatrixStack.Entry entry = matrices.peek();
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = Math.round(alpha * 255.0f);

        for (int i = 0; i < segments; i++) {
            double a0 = i * Math.PI * 2 / segments;
            double a1 = (i + 1) * Math.PI * 2 / segments;
            float nx0 = (float) Math.cos(a0);
            float nz0 = (float) Math.sin(a0);
            float nx1 = (float) Math.cos(a1);
            float nz1 = (float) Math.sin(a1);

            float x0 = (float) base.x + nx0 * radius;
            float z0 = (float) base.z + nz0 * radius;
            float x1 = (float) base.x + nx1 * radius;
            float z1 = (float) base.z + nz1 * radius;

            float y0 = (float) base.y;
            float y1 = (float) (base.y + height);

            float u0 = (float) i / segments;
            float u1 = (float) (i + 1) / segments;

            vertexNormal(buffer, entry, x0, y0, z0, u0, 1f, r, g, b, a, nx0, 0f, nz0);
            vertexNormal(buffer, entry, x1, y0, z1, u1, 1f, r, g, b, a, nx1, 0f, nz1);
            vertexNormal(buffer, entry, x1, y1, z1, u1, 0f, r, g, b, 0, nx1, 0f, nz1); // Fades out at top
            vertexNormal(buffer, entry, x0, y1, z0, u0, 0f, r, g, b, 0, nx0, 0f, nz0);
        }
    }

    /**
     * True 3D UV-sphere / polyhedron mesh for volumetric fireballs, solar cores, and explosions.
     */
    private static void draw3DSphere(VertexConsumer buffer, MatrixStack matrices,
                                     Vec3d center, float radius, int rings, int sectors,
                                     float yawRot, float pitchRot, int color, float alpha) {
        MatrixStack.Entry entry = matrices.peek();
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = Math.round(alpha * 255.0f);

        double cy = Math.cos(yawRot), sy = Math.sin(yawRot);
        double cp = Math.cos(pitchRot), sp = Math.sin(pitchRot);

        for (int i = 0; i < rings; i++) {
            double lat0 = Math.PI * (-0.5 + (double) i / rings);
            double lat1 = Math.PI * (-0.5 + (double) (i + 1) / rings);
            double y0 = Math.sin(lat0) * radius;
            double zr0 = Math.cos(lat0) * radius;
            double y1 = Math.sin(lat1) * radius;
            double zr1 = Math.cos(lat1) * radius;

            float v0 = (float) i / rings;
            float v1 = (float) (i + 1) / rings;

            for (int j = 0; j < sectors; j++) {
                double lng0 = 2.0 * Math.PI * (double) j / sectors;
                double lng1 = 2.0 * Math.PI * (double) (j + 1) / sectors;

                Vec3d p00 = rotate3D(Math.cos(lng0) * zr0, y0, Math.sin(lng0) * zr0, cy, sy, cp, sp).add(center);
                Vec3d p10 = rotate3D(Math.cos(lng1) * zr0, y0, Math.sin(lng1) * zr0, cy, sy, cp, sp).add(center);
                Vec3d p11 = rotate3D(Math.cos(lng1) * zr1, y1, Math.sin(lng1) * zr1, cy, sy, cp, sp).add(center);
                Vec3d p01 = rotate3D(Math.cos(lng0) * zr1, y1, Math.sin(lng0) * zr1, cy, sy, cp, sp).add(center);

                float u0 = (float) j / sectors;
                float u1 = (float) (j + 1) / sectors;

                vertexS(buffer, entry, p00, center, radius, u0, v0, r, g, b, a);
                vertexS(buffer, entry, p10, center, radius, u1, v0, r, g, b, a);
                vertexS(buffer, entry, p11, center, radius, u1, v1, r, g, b, a);
                vertexS(buffer, entry, p01, center, radius, u0, v1, r, g, b, a);
            }
        }
    }

    /** Sphere vertex with a true outward normal (centre -> vertex). */
    private static void vertexS(VertexConsumer buffer, MatrixStack.Entry entry, Vec3d p, Vec3d center, float radius,
                                float u, float v, int red, int green, int blue, int alpha) {
        float inv = radius > 1.0E-4f ? 1.0f / radius : 0f;
        buffer.vertex(entry, (float) p.x, (float) p.y, (float) p.z)
                .color(red, green, blue, Math.round(alpha * eventOpacity))
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                .normal(entry, (float) (p.x - center.x) * inv, (float) (p.y - center.y) * inv, (float) (p.z - center.z) * inv);
    }

    private static final double[][] LOCAL_BOX_SIGNS = {
            {-1, -1, -1}, {1, -1, -1}, {1, 1, -1}, {-1, 1, -1},
            {-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}
    };
    private static final double[][] LOCAL_BOX_NORMALS = {
            {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, -1, 0}
    };
    private static final int[][] BOX_FACES = {
            {0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7},
            {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}
    };

    /**
     * True 3D Minecraft-style Voxel Box rotated along all 3 axes with per-face rotated normals
     * and zero per-frame array allocations.
     */
    private static void draw3DVoxelBox(VertexConsumer buffer, MatrixStack matrices,
                                       Vec3d center, float rx, float ry, float rz,
                                       float yawRot, float pitchRot, float rollRot,
                                       int color, float alpha) {
        MatrixStack.Entry entry = matrices.peek();
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = Math.round(alpha * 255.0f);

        double cy = Math.cos(yawRot), sy = Math.sin(yawRot);
        double cp = Math.cos(pitchRot), sp = Math.sin(pitchRot);
        double cr = Math.cos(rollRot), sr = Math.sin(rollRot);

        for (int i = 0; i < 8; i++) {
            double lx = LOCAL_BOX_SIGNS[i][0] * rx;
            double ly = LOCAL_BOX_SIGNS[i][1] * ry;
            double lz = LOCAL_BOX_SIGNS[i][2] * rz;
            double x1 = lx * cr - ly * sr;
            double y1 = lx * sr + ly * cr;
            BOX_VERTS_SCRATCH[i] = rotate3D(x1, y1, lz, cy, sy, cp, sp).add(center);
        }
        for (int fIdx = 0; fIdx < 6; fIdx++) {
            double nx0 = LOCAL_BOX_NORMALS[fIdx][0];
            double ny0 = LOCAL_BOX_NORMALS[fIdx][1];
            double nz0 = LOCAL_BOX_NORMALS[fIdx][2];
            double nx1 = nx0 * cr - ny0 * sr;
            double ny1 = nx0 * sr + ny0 * cr;
            Vec3d fn = rotate3D(nx1, ny1, nz0, cy, sy, cp, sp);
            float fnx = (float) fn.x, fny = (float) fn.y, fnz = (float) fn.z;
            int[] f = BOX_FACES[fIdx];
            Vec3d v0 = BOX_VERTS_SCRATCH[f[0]];
            Vec3d v1 = BOX_VERTS_SCRATCH[f[1]];
            Vec3d v2 = BOX_VERTS_SCRATCH[f[2]];
            Vec3d v3 = BOX_VERTS_SCRATCH[f[3]];
            vertexNormal(buffer, entry, (float) v0.x, (float) v0.y, (float) v0.z, 0f, 1f, r, g, b, a, fnx, fny, fnz);
            vertexNormal(buffer, entry, (float) v1.x, (float) v1.y, (float) v1.z, 1f, 1f, r, g, b, a, fnx, fny, fnz);
            vertexNormal(buffer, entry, (float) v2.x, (float) v2.y, (float) v2.z, 1f, 0f, r, g, b, a, fnx, fny, fnz);
            vertexNormal(buffer, entry, (float) v3.x, (float) v3.y, (float) v3.z, 0f, 0f, r, g, b, a, fnx, fny, fnz);
        }
    }

    /**
     * 3D Oriented Tapered Tube / Cone along a direction vector with radial outward/inward normals.
     */
    private static void draw3DTaperedTube(VertexConsumer buffer, MatrixStack matrices,
                                          Vec3d start, Vec3d end, float startRadius, float endRadius,
                                          int segments, float rollOffset, int startColor, int endColor,
                                          float startAlpha, float endAlpha) {
        Vec3d axis = end.subtract(start);
        if (axis.lengthSquared() < 1.0E-5) {
            return;
        }
        Vec3d dir = axis.normalize();
        Vec3d refUp = Math.abs(dir.y) > 0.92 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d right = dir.crossProduct(refUp).normalize();
        Vec3d up = right.crossProduct(dir).normalize();

        MatrixStack.Entry entry = matrices.peek();
        int r0 = (startColor >> 16) & 0xFF, g0 = (startColor >> 8) & 0xFF, b0 = startColor & 0xFF;
        int r1 = (endColor >> 16) & 0xFF, g1 = (endColor >> 8) & 0xFF, b1 = endColor & 0xFF;
        int a0 = Math.round(startAlpha * 255.0f), a1 = Math.round(endAlpha * 255.0f);

        for (int i = 0; i < segments; i++) {
            double ang0 = rollOffset + (i * Math.PI * 2.0 / segments);
            double ang1 = rollOffset + ((i + 1) * Math.PI * 2.0 / segments);

            Vec3d n0 = right.multiply(Math.cos(ang0)).add(up.multiply(Math.sin(ang0)));
            Vec3d n1 = right.multiply(Math.cos(ang1)).add(up.multiply(Math.sin(ang1)));

            Vec3d p00 = start.add(n0.multiply(startRadius));
            Vec3d p01 = start.add(n1.multiply(startRadius));
            Vec3d p11 = end.add(n1.multiply(endRadius));
            Vec3d p10 = end.add(n0.multiply(endRadius));

            float u0 = (float) i / segments;
            float u1 = (float) (i + 1) / segments;
            float nx0 = (float) n0.x, ny0 = (float) n0.y, nz0 = (float) n0.z;
            float nx1 = (float) n1.x, ny1 = (float) n1.y, nz1 = (float) n1.z;

            // Outer surface with radial outward normals
            vertexNormal(buffer, entry, (float) p00.x, (float) p00.y, (float) p00.z, u0, 0f, r0, g0, b0, a0, nx0, ny0, nz0);
            vertexNormal(buffer, entry, (float) p01.x, (float) p01.y, (float) p01.z, u1, 0f, r0, g0, b0, a0, nx1, ny1, nz1);
            vertexNormal(buffer, entry, (float) p11.x, (float) p11.y, (float) p11.z, u1, 1f, r1, g1, b1, a1, nx1, ny1, nz1);
            vertexNormal(buffer, entry, (float) p10.x, (float) p10.y, (float) p10.z, u0, 1f, r1, g1, b1, a1, nx0, ny0, nz0);

            // Inner surface so cylinder/cone is visible from inside and all angles
            vertexNormal(buffer, entry, (float) p01.x, (float) p01.y, (float) p01.z, u1, 0f, r0, g0, b0, a0, -nx1, -ny1, -nz1);
            vertexNormal(buffer, entry, (float) p00.x, (float) p00.y, (float) p00.z, u0, 0f, r0, g0, b0, a0, -nx0, -ny0, -nz0);
            vertexNormal(buffer, entry, (float) p10.x, (float) p10.y, (float) p10.z, u0, 1f, r1, g1, b1, a1, -nx0, -ny0, -nz0);
            vertexNormal(buffer, entry, (float) p11.x, (float) p11.y, (float) p11.z, u1, 1f, r1, g1, b1, a1, -nx1, -ny1, -nz1);
        }
    }

    /**
     * True 3D Volumetric Tubular Torus Ring with closed 4-sided cross-section (inner, top, outer, bottom)
     * and accurate per-vertex outward normals.
     */
    private static void draw3DTorusRing(VertexConsumer buffer, MatrixStack matrices,
                                        Vec3d center, float majorRadius, float tubeRadius,
                                        int segments, float rotAngle, int color, float alpha) {
        draw3DOrientedTorusRing(buffer, matrices, center, new Vec3d(0, 1, 0), majorRadius, tubeRadius, segments, rotAngle, color, alpha);
    }

    /**
     * True 3D Volumetric Oriented Torus Ring aligned to an arbitrary 3D axis vector with a closed
     * 4-facet tubular cross-section (outer, top crest, inner, bottom crest) and outward normals.
     */
    private static void draw3DOrientedTorusRing(VertexConsumer buffer, MatrixStack matrices,
                                                Vec3d center, Vec3d axisDir, float majorRadius, float tubeRadius,
                                                int segments, float rotAngle, int color, float alpha) {
        Vec3d normal = axisDir.lengthSquared() < 1.0E-5 ? new Vec3d(0, 1, 0) : axisDir.normalize();
        Vec3d ref = Math.abs(normal.y) > 0.92 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d basisU = normal.crossProduct(ref).normalize();
        Vec3d basisV = basisU.crossProduct(normal).normalize();

        MatrixStack.Entry entry = matrices.peek();
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = Math.round(alpha * 255.0f);
        int aEdge = Math.max(0, Math.round(alpha * 170.0f));

        float rIn = Math.max(0.04f, majorRadius - tubeRadius);
        float rOut = majorRadius + tubeRadius;
        Vec3d crestTop = normal.multiply(tubeRadius * 0.72);
        Vec3d crestBot = normal.multiply(-tubeRadius * 0.72);
        float nTopX = (float) normal.x, nTopY = (float) normal.y, nTopZ = (float) normal.z;

        for (int i = 0; i < segments; i++) {
            double a0 = rotAngle + i * Math.PI * 2.0 / segments;
            double a1 = rotAngle + (i + 1) * Math.PI * 2.0 / segments;
            Vec3d radial0 = basisU.multiply(Math.cos(a0)).add(basisV.multiply(Math.sin(a0)));
            Vec3d radial1 = basisU.multiply(Math.cos(a1)).add(basisV.multiply(Math.sin(a1)));

            float u0 = (float) i / segments;
            float u1 = (float) (i + 1) / segments;

            Vec3d out0 = center.add(radial0.multiply(rOut));
            Vec3d out1 = center.add(radial1.multiply(rOut));
            Vec3d top0 = center.add(radial0.multiply(majorRadius)).add(crestTop);
            Vec3d top1 = center.add(radial1.multiply(majorRadius)).add(crestTop);
            Vec3d in0 = center.add(radial0.multiply(rIn));
            Vec3d in1 = center.add(radial1.multiply(rIn));
            Vec3d bot0 = center.add(radial0.multiply(majorRadius)).add(crestBot);
            Vec3d bot1 = center.add(radial1.multiply(majorRadius)).add(crestBot);

            float rx0 = (float) radial0.x, ry0 = (float) radial0.y, rz0 = (float) radial0.z;
            float rx1 = (float) radial1.x, ry1 = (float) radial1.y, rz1 = (float) radial1.z;

            // 1. Upper-outer face (out -> top)
            vertexNormal(buffer, entry, (float) out0.x, (float) out0.y, (float) out0.z, u0, 1f, r, g, b, aEdge, rx0, ry0, rz0);
            vertexNormal(buffer, entry, (float) out1.x, (float) out1.y, (float) out1.z, u1, 1f, r, g, b, aEdge, rx1, ry1, rz1);
            vertexNormal(buffer, entry, (float) top1.x, (float) top1.y, (float) top1.z, u1, 0.5f, r, g, b, a, nTopX, nTopY, nTopZ);
            vertexNormal(buffer, entry, (float) top0.x, (float) top0.y, (float) top0.z, u0, 0.5f, r, g, b, a, nTopX, nTopY, nTopZ);

            // 2. Upper-inner face (top -> in)
            vertexNormal(buffer, entry, (float) top0.x, (float) top0.y, (float) top0.z, u0, 0.5f, r, g, b, a, nTopX, nTopY, nTopZ);
            vertexNormal(buffer, entry, (float) top1.x, (float) top1.y, (float) top1.z, u1, 0.5f, r, g, b, a, nTopX, nTopY, nTopZ);
            vertexNormal(buffer, entry, (float) in1.x, (float) in1.y, (float) in1.z, u1, 0f, r, g, b, aEdge, -rx1, -ry1, -rz1);
            vertexNormal(buffer, entry, (float) in0.x, (float) in0.y, (float) in0.z, u0, 0f, r, g, b, aEdge, -rx0, -ry0, -rz0);

            // 3. Lower-inner face (in -> bot)
            vertexNormal(buffer, entry, (float) in0.x, (float) in0.y, (float) in0.z, u0, 0f, r, g, b, aEdge, -rx0, -ry0, -rz0);
            vertexNormal(buffer, entry, (float) in1.x, (float) in1.y, (float) in1.z, u1, 0f, r, g, b, aEdge, -rx1, -ry1, -rz1);
            vertexNormal(buffer, entry, (float) bot1.x, (float) bot1.y, (float) bot1.z, u1, 0.5f, r, g, b, a, -nTopX, -nTopY, -nTopZ);
            vertexNormal(buffer, entry, (float) bot0.x, (float) bot0.y, (float) bot0.z, u0, 0.5f, r, g, b, a, -nTopX, -nTopY, -nTopZ);

            // 4. Lower-outer face (bot -> out)
            vertexNormal(buffer, entry, (float) bot0.x, (float) bot0.y, (float) bot0.z, u0, 0.5f, r, g, b, a, -nTopX, -nTopY, -nTopZ);
            vertexNormal(buffer, entry, (float) bot1.x, (float) bot1.y, (float) bot1.z, u1, 0.5f, r, g, b, a, -nTopX, -nTopY, -nTopZ);
            vertexNormal(buffer, entry, (float) out1.x, (float) out1.y, (float) out1.z, u1, 1f, r, g, b, aEdge, rx1, ry1, rz1);
            vertexNormal(buffer, entry, (float) out0.x, (float) out0.y, (float) out0.z, u0, 1f, r, g, b, aEdge, rx0, ry0, rz0);
        }
    }

    private static Vec3d rotate3D(double x, double y, double z, double cy, double sy, double cp, double sp) {
        double y1 = y * cp - z * sp;
        double z1 = y * sp + z * cp;
        double x2 = x * cy + z1 * sy;
        double z2 = -x * sy + z1 * cy;
        return new Vec3d(x2, y1, z2);
    }

    /** Emissive textured vertex with explicit 3D normal vector and full lightmap coordinates. */
    private static void vertexNormal(VertexConsumer buffer, MatrixStack.Entry entry,
                                     float x, float y, float z,
                                     float u, float v,
                                     int red, int green, int blue, int alpha,
                                     float nx, float ny, float nz) {
        buffer.vertex(entry, x, y, z)
                .color(red, green, blue, Math.round(alpha * eventOpacity))
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                .normal(entry, nx, ny, nz);
    }

    /** Emissive textured vertex with full lightmap coordinates. */
    private static void vertex(VertexConsumer buffer, MatrixStack.Entry entry,
                              float x, float y, float z,
                              float u, float v,
                              int red, int green, int blue, int alpha) {
        vertexNormal(buffer, entry, x, y, z, u, v, red, green, blue, alpha, 0f, 1f, 0f);
    }

    /** Wireframe segment for auxiliary effects. */
    private static void segment(MatrixStack matrices, VertexConsumer lines, Vec3d a, Vec3d b,
                                int color, float alpha) {
        MatrixStack.Entry entry = matrices.peek();
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        int alphaByte = Math.round(alpha * 255.0f);
        lines.vertex(entry, (float) a.x, (float) a.y, (float) a.z)
                .color(red, green, blue, alphaByte)
                .normal(entry, 0, 1, 0);
        lines.vertex(entry, (float) b.x, (float) b.y, (float) b.z)
                .color(red, green, blue, alphaByte)
                .normal(entry, 0, 1, 0);
    }

    private static double resolveGroundY(double x, double baseY, double z) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return baseY;
        }
        BlockPos base = BlockPos.ofFloored(x, baseY, z);
        for (int dy = 2; dy >= -4; dy--) {
            BlockPos pos = base.add(0, dy, 0);
            if (!client.world.getBlockState(pos).isAir()
                    && !client.world.getBlockState(pos.up()).isOpaqueFullCube(client.world, pos.up())) {
                return pos.getY() + 1.0;
            }
        }
        return baseY;
    }

    public static final class GroundFirePatch {
        public final double x, y, z;
        public final float radius;
        public final float yaw;
        public final float igniteDelay;
        public final float fadeStart;
        public final float flickerSpeed;
        public final int color;
        public final float maxAlpha;

        public GroundFirePatch(double x, double y, double z, float radius, float yaw,
                               float igniteDelay, float fadeStart, float flickerSpeed,
                               int color, float maxAlpha) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
            this.yaw = yaw;
            this.igniteDelay = igniteDelay;
            this.fadeStart = fadeStart;
            this.flickerSpeed = flickerSpeed;
            this.color = color;
            this.maxAlpha = maxAlpha;
        }
    }


    /**
     * Per-skill impact choreography. Shared geometry helpers are reused, but each skill
     * gets its own movement pattern and silhouette; there is intentionally no universal
     * "fire explosion" fallback for known skills.
     */
    private static void drawImpactSignature(MatrixStack matrices, VertexConsumerProvider consumers,
                                            FireVfxPayload payload, long age) {
        String skill = payload.skillId().getPath();
        float tick = smoothAge(age);
        float progress = Math.min(1.0f, tick / 12.0f);
        float fade = Math.max(0.0f, 1.0f - progress);
        float radius = Math.max(0.8f, payload.radius());
        Vec3d center = payload.position();
        Vec3d dir = payload.direction().lengthSquared() < 1.0E-4
                ? new Vec3d(0, 0, 1) : payload.direction().normalize();
        Vec3d horizontal = new Vec3d(dir.x, 0, dir.z);
        if (horizontal.lengthSquared() < 1.0E-4) horizontal = new Vec3d(0, 0, 1);
        horizontal = horizontal.normalize();
        Vec3d side = new Vec3d(-horizontal.z, 0, horizontal.x);
        VertexConsumer shock = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_SHOCKWAVE));
        VertexConsumer burst = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_EXPLOSION_BURST));
        VertexConsumer flash = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_IMPACT_FLASH));
        VertexConsumer trail = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FLAME_RIBBON));
        VertexConsumer beam = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_ENERGY_BEAM));

        switch (skill) {
            // Fast, narrow projectile: a directional spear-like hit, not an area explosion.
            case "fire_bolt" -> {
                Vec3d a = center.subtract(horizontal.multiply(0.30)).add(0, 0.30, 0);
                Vec3d b = center.add(horizontal.multiply(1.25 + progress * 0.45)).add(0, 0.30, 0);
                draw3DTaperedTube(trail, matrices, a, b, 0.25f, 0.025f, 6,
                        tick * 0.18f, 0xFFFFE17A, 0xFFFF4A19, fade, fade * 0.65f);
                draw3DSphere(flash, matrices, center.add(0, 0.3, 0), 0.28f + 0.18f * fade,
                        5, 7, tick * 0.1f, 0, 0xFFFFF4C2, fade);
                for (int i = -2; i <= 2; i++) {
                    Vec3d p = center.add(horizontal.multiply(0.35)).add(side.multiply(i * 0.18)).add(0, 0.2, 0);
                    draw3DSphere(burst, matrices, p, 0.07f + 0.04f * fade, 4, 5,
                            i * 0.3f, 0, 0xFFFF8A22, fade);
                }
            }
            // Precision needle: one thin piercing line and a sharp four-point hit.
            case "ember_needle" -> {
                Vec3d a = center.subtract(horizontal.multiply(0.75)).add(0, 0.45, 0);
                Vec3d b = center.add(horizontal.multiply(0.95)).add(0, 0.45, 0);
                draw3DTaperedTube(beam, matrices, a, b, 0.13f, 0.012f, 5,
                        tick * 0.25f, 0xFFFFF3D0, 0xFFFF5A22, fade, fade);
                for (int i = 0; i < 4; i++) {
                    double angle = i * Math.PI * 0.5 + tick * 0.04;
                    Vec3d end = center.add(Math.cos(angle) * (0.32 + progress * 0.18), 
                            0.35 + Math.sin(angle) * 0.24, Math.sin(angle) * (0.32 + progress * 0.18));
                    draw3DTaperedTube(trail, matrices, center.add(0, 0.35, 0), end,
                            0.075f, 0.008f, 4, (float) angle, 0xFFFFDFA0, 0xFFFF5B24, fade, fade * 0.4f);
                }
            }
            // Volley: separate little impacts in a staggered fan.
            case "ember_volley" -> {
                for (int i = 0; i < 5; i++) {
                    float delay = i * 1.4f;
                    float local = Math.max(0, Math.min(1, (tick - delay) / 7.0f));
                    double lateral = (i - 2) * 0.42;
                    Vec3d p = center.add(horizontal.multiply(0.25 + local * (0.8 + i * 0.06)))
                            .add(side.multiply(lateral)).add(0, 0.12 + local * 0.16, 0);
                    float alpha = Math.max(0, 1.0f - Math.max(0, tick - delay) / 12.0f);
                    draw3DSphere(burst, matrices, p, 0.12f + 0.09f * alpha, 5, 6,
                            (float) (i * 0.7 + tick * 0.08), 0, 0xFFFF8C26, alpha);
                }
            }
            // Breath: a widening fan of short flame jets.
            case "flame_breath" -> {
                for (int i = -4; i <= 4; i++) {
                    double spread = i * (0.12 + 0.055 * progress);
                    Vec3d start = center.add(0, 0.24, 0).add(side.multiply(i * 0.06));
                    Vec3d end = center.add(horizontal.multiply(1.0 + progress * 1.8))
                            .add(side.multiply(spread * radius)).add(0, 0.18 + Math.abs(i) * 0.025, 0);
                    draw3DTaperedTube(trail, matrices, start, end, 0.18f, 0.018f, 5,
                            tick * 0.12f + i, 0xFFFFD46B, 0xFFFF4D16, fade * 0.9f, fade * 0.5f);
                }
            }
            // Burst: a quick outward shock ring with chunky fragments.
            case "blazing_burst" -> {
                draw3DTorusRing(shock, matrices, center.add(0, 0.16, 0),
                        0.45f + radius * 0.75f * progress, 0.22f * fade + 0.04f,
                        28, tick * 0.12f, 0xFFFF9A27, fade);
                for (int i = 0; i < 10; i++) {
                    double a = Math.PI * 2 * i / 10.0;
                    double d = radius * (0.22 + 0.68 * progress);
                    Vec3d p = center.add(Math.cos(a) * d, 0.15 + Math.sin(a * 2 + tick * 0.2) * 0.2,
                            Math.sin(a) * d);
                    draw3DSphere(burst, matrices, p, 0.11f + 0.08f * fade, 5, 6,
                            (float) a, 0, 0xFFFF5720, fade);
                }
            }
            // Molten Core: a marked target implodes into a glowing core before the pulse.
            case "molten_core" -> {
                float inward = 1.0f - progress * 0.72f;
                draw3DTorusRing(shock, matrices, center.add(0, 0.32, 0),
                        Math.max(0.35f, radius * inward), 0.16f, 24, -tick * 0.18f, 0xFFFF6B22, fade);
                draw3DTorusRing(shock, matrices, center.add(0, 0.72, 0),
                        Math.max(0.2f, radius * inward * 0.62f), 0.10f, 20, tick * 0.22f, 0xFFFFD76B, fade);
                draw3DSphere(flash, matrices, center.add(0, 0.48, 0),
                        0.18f + progress * 0.5f, 7, 9, tick * 0.1f, 0, 0xFFFFE6A1, fade);
            }
            // Counter: several energy strokes converge, then recoil outward.
            case "cinder_reversal" -> {
                float converge = 1.0f - progress * 0.75f;
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI * 2 * i / 6.0 + tick * 0.035;
                    Vec3d outer = center.add(Math.cos(a) * radius * converge, 0.35 + Math.sin(a * 2) * 0.18,
                            Math.sin(a) * radius * converge);
                    draw3DTaperedTube(trail, matrices, outer, center.add(0, 0.35, 0),
                            0.16f, 0.025f, 5, (float) a, 0xFFFFD96B, 0xFFFF5421, fade, fade * 0.7f);
                }
                draw3DTorusRing(shock, matrices, center.add(0, 0.25, 0),
                        radius * (0.25f + progress * 0.35f), 0.12f, 20, -tick * 0.16f, 0xFFFFF1B0, fade);
            }
            // Ember Step: short dash slash along the travel path.
            case "ember_step" -> {
                Vec3d a = center.subtract(horizontal.multiply(1.8)).add(0, 0.12, 0);
                Vec3d b = center.add(horizontal.multiply(0.8)).add(0, 0.65, 0);
                draw3DTaperedTube(trail, matrices, a, b, 0.42f, 0.02f, 6,
                        tick * 0.15f, 0xFFFFF1A0, 0xFFFF4D1A, fade, fade * 0.2f);
                draw3DTorusRing(shock, matrices, center.add(0, 0.15, 0),
                        0.25f + progress * 0.8f, 0.10f, 18, tick * 0.18f, 0xFFFFA32B, fade);
            }
            // Afterimage: two delayed ghost slashes, not an explosion.
            case "blazing_afterimage" -> {
                for (int i = 0; i < 3; i++) {
                    float shift = i * 0.28f;
                    Vec3d a = center.subtract(horizontal.multiply(1.2 + shift)).add(0, 0.18 + i * 0.22, 0);
                    Vec3d b = center.add(horizontal.multiply(0.65 - shift * 0.2)).add(0, 0.18 + i * 0.22, 0);
                    draw3DTaperedTube(trail, matrices, a, b, 0.26f - i * 0.045f, 0.012f, 5,
                            tick * 0.12f + i, 0xFFFFC55C, 0xFFFF4D23, fade * (1 - i * 0.22f), fade * 0.15f);
                }
            }
            // Breath/serpent attack: long sweeping arc and a bite-point flash.
            case "flame_serpent" -> {
                for (int i = 0; i < 3; i++) {
                    Vec3d a = center.subtract(horizontal.multiply(0.5 + i * 0.18)).add(0, 0.25 + i * 0.24, 0);
                    Vec3d b = center.add(horizontal.multiply(1.25 + progress * 0.4))
                            .add(side.multiply((i - 1) * 0.35)).add(0, 0.1, 0);
                    draw3DTaperedTube(trail, matrices, a, b, 0.30f - i * 0.06f, 0.025f, 6,
                            tick * 0.16f + i, 0xFFFFE07A, 0xFFFF4B19, fade, fade * 0.7f);
                }
                draw3DSphere(flash, matrices, center.add(horizontal.multiply(0.85)).add(0, 0.35, 0),
                        0.35f + fade * 0.18f, 7, 9, tick * 0.1f, 0, 0xFFFFD16A, fade);
            }
            // Flame Domain: layered ground circles and staggered pillars around the domain.
            case "flame_domain" -> {
                for (int i = 0; i < 3; i++) {
                    draw3DTorusRing(shock, matrices, center.add(0, 0.12 + i * 0.08, 0),
                            radius * (0.35f + i * 0.23f + progress * 0.12f), 0.10f + i * 0.025f,
                            28, (i % 2 == 0 ? 1 : -1) * tick * (0.06f + i * 0.02f),
                            i == 1 ? 0xFFFFD14B : 0xFFFF6B22, fade * (1.0f - i * 0.15f));
                }
                for (int i = 0; i < 7; i++) {
                    double a = Math.PI * 2 * i / 7.0 + tick * 0.02;
                    Vec3d base = center.add(Math.cos(a) * radius * 0.72, 0.1, Math.sin(a) * radius * 0.72);
                    Vec3d top = base.add(0, 0.8 + 1.5 * (float) Math.sin(progress * Math.PI), 0);
                    draw3DTaperedTube(beam, matrices, base, top, 0.18f, 0.05f, 5, (float) a,
                            0xFFFF8B26, 0xFFFFF0A0, fade * 0.85f, fade * 0.45f);
                }
            }
            // Falling Ember: vertical meteor column, ground ring, and radial ejecta.
            case "falling_ember" -> {
                Vec3d sky = center.add(0, 4.0 * (1.0 - progress) + 0.35, 0);
                draw3DTaperedTube(beam, matrices, sky, center.add(0, 0.15, 0),
                        0.65f, 0.08f, 7, tick * 0.12f, 0xFFFFE9A0, 0xFFFF4B1D, fade, fade * 0.8f);
                draw3DTorusRing(shock, matrices, center.add(0, 0.13, 0),
                        radius * (0.2f + 0.85f * progress), 0.22f, 28, tick * 0.08f, 0xFFFF8125, fade);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    Vec3d p = center.add(Math.cos(a) * radius * progress * 0.75, 0.12 + 0.18 * fade,
                            Math.sin(a) * radius * progress * 0.75);
                    draw3DSphere(burst, matrices, p, 0.18f + fade * 0.1f, 5, 6, (float) a, 0, 0xFFFF4A1A, fade);
                }
            }
            // Inferno Impact: four long ground fissures plus a delayed center pulse.
            case "inferno_impact" -> {
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8.0;
                    Vec3d end = center.add(Math.cos(a) * radius * (0.25 + 0.7 * progress),
                            0.10, Math.sin(a) * radius * (0.25 + 0.7 * progress));
                    draw3DTaperedTube(trail, matrices, center.add(0, 0.1, 0), end,
                            0.16f, 0.025f, 5, (float) a, 0xFFFFB92E, 0xFFFF3B1C, fade, fade * 0.6f);
                }
                if (tick > 3) draw3DTorusRing(shock, matrices, center.add(0, 0.2, 0),
                        radius * progress, 0.20f, 26, -tick * 0.1f, 0xFFFFD45D, fade);
            }
            // Firewall: a row of vertical flame columns aligned to the actual wall direction.
            case "firewall" -> {
                for (int i = -5; i <= 5; i++) {
                    double along = (i / 5.0) * radius * 0.9;
                    Vec3d base = center.add(side.multiply(along)).add(0, 0.05, 0);
                    float height = 1.0f + (float) (0.75 * Math.sin(tick * 0.45 + i * 1.7));
                    Vec3d top = base.add(0, height * (0.5f + 0.5f * progress), 0);
                    draw3DTaperedTube(trail, matrices, base, top, 0.22f, 0.035f, 5,
                            tick * 0.08f + i, 0xFFFF9D2D, 0xFFFF4D1B, fade * 0.95f, fade * 0.5f);
                }
                draw3DTorusRing(shock, matrices, center.add(0, 0.12, 0), radius * 0.92f,
                        0.08f, 24, 0, 0xFFFFC34A, fade * 0.6f);
            }
            // Ember Snare: multiple inward tethers closing around the trapped center.
            case "ember_snare" -> {
                float contraction = 1.0f - 0.65f * progress;
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8.0 + tick * 0.025;
                    Vec3d p = center.add(Math.cos(a) * radius * contraction, 0.35 + (i % 2) * 0.2,
                            Math.sin(a) * radius * contraction);
                    draw3DTaperedTube(trail, matrices, p, center.add(0, 0.35, 0),
                            0.11f, 0.018f, 5, (float) a, 0xFFFFD65B, 0xFFFF5B22, fade, fade * 0.65f);
                }
                draw3DTorusRing(shock, matrices, center.add(0, 0.2, 0), radius * contraction,
                        0.12f, 24, -tick * 0.1f, 0xFFFF7D25, fade);
            }
            // Infernal Ring: an expanding perimeter pulse, with heat nodes around the rim.
            case "infernal_ring" -> {
                draw3DTorusRing(shock, matrices, center.add(0, 0.15, 0),
                        radius * (0.35f + 0.65f * progress), 0.28f, 32, tick * 0.05f, 0xFFFF5C22, fade);
                draw3DTorusRing(shock, matrices, center.add(0, 0.28, 0),
                        radius * (0.28f + 0.55f * progress), 0.10f, 28, -tick * 0.08f, 0xFFFFD54B, fade * 0.8f);
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI / 6.0;
                    Vec3d p = center.add(Math.cos(a) * radius * (0.35 + 0.65 * progress),
                            0.18 + 0.12 * Math.sin(tick * 0.4 + i), Math.sin(a) * radius * (0.35 + 0.65 * progress));
                    draw3DSphere(burst, matrices, p, 0.10f + 0.06f * fade, 4, 6, (float) a, 0, 0xFFFFA52B, fade);
                }
            }
            // Thermal Overload: two fast pulses followed by a brief vertical pressure column.
            case "thermal_overload" -> {
                float pulse = (float) Math.abs(Math.sin(tick * 0.35));
                draw3DTorusRing(shock, matrices, center.add(0, 0.18, 0),
                        radius * (0.3f + 0.7f * progress), 0.16f + pulse * 0.1f, 28,
                        tick * 0.16f, 0xFFFFE36B, fade);
                draw3DTorusRing(shock, matrices, center.add(0, 0.6, 0),
                        radius * (0.18f + 0.48f * progress), 0.10f, 24,
                        -tick * 0.20f, 0xFFFF4D21, fade * 0.8f);
                draw3DTaperedTube(beam, matrices, center.add(0, 0.15, 0),
                        center.add(0, 1.4 + pulse, 0), 0.35f, 0.08f, 6, tick * 0.1f,
                        0xFFFFD56A, 0xFFFF4A1D, fade, fade * 0.7f);
            }
            // Solar Core: a vertical energy lance and horizontal orbital rings.
            case "solar_core" -> {
                Vec3d top = center.add(0, 3.5 * (1.0 - progress) + 0.8, 0);
                draw3DTaperedTube(beam, matrices, top, center.add(0, 0.15, 0),
                        0.8f, 0.12f, 8, tick * 0.07f, 0xFFFFFFFF, 0xFFFF7B22, fade, fade * 0.85f);
                draw3DTorusRing(shock, matrices, center.add(0, 0.25, 0),
                        radius * (0.25f + 0.72f * progress), 0.30f, 32, tick * 0.08f, 0xFFFFF1A3, fade);
                draw3DTorusRing(shock, matrices, center.add(0, 1.0, 0),
                        radius * (0.18f + 0.52f * progress), 0.18f, 28, -tick * 0.11f, 0xFFFF6A28, fade * 0.9f);
            }
            // Infernal Prison: closing cage bars with three distinct horizontal bands.
            case "infernal_prison" -> {
                float cageRadius = radius * (1.0f - 0.22f * progress);
                for (int i = 0; i < 10; i++) {
                    double a = i * Math.PI * 2 / 10.0;
                    Vec3d bottom = center.add(Math.cos(a) * cageRadius, 0.12, Math.sin(a) * cageRadius);
                    Vec3d top = bottom.add(0, 2.0 + 0.5 * Math.sin(tick * 0.2 + i), 0);
                    draw3DTaperedTube(trail, matrices, bottom, top, 0.14f, 0.04f, 5,
                            (float) a, 0xFFFFA12B, 0xFFFF4D25, fade, fade * 0.7f);
                }
                for (int i = 0; i < 3; i++) {
                    draw3DTorusRing(shock, matrices, center.add(0, 0.25 + i * 0.75, 0),
                            cageRadius, 0.14f, 28, (i % 2 == 0 ? 1 : -1) * tick * 0.08f,
                            0xFFFFD35B, fade * (1 - i * 0.12f));
                }
            }
            // Final Ember: delayed multi-ring cataclysm with a bright center and outer fragments.
            case "final_ember" -> {
                draw3DTorusRing(shock, matrices, center.add(0, 0.15, 0),
                        radius * (0.25f + 0.75f * progress), 0.42f, 36, tick * 0.06f, 0xFFFF4B20, fade);
                draw3DTorusRing(shock, matrices, center.add(0, 1.0, 0),
                        radius * (0.15f + 0.58f * progress), 0.24f, 30, -tick * 0.08f, 0xFFFFD45D, fade * 0.9f);
                if (tick < 5) draw3DSphere(flash, matrices, center.add(0, 0.6, 0),
                        radius * (0.12f + 0.08f * tick), 8, 12, tick * 0.04f, 0, 0xFFFFFFFF, fade);
                for (int i = 0; i < 14; i++) {
                    double a = i * Math.PI * 2 / 14.0 + tick * 0.02;
                    Vec3d p = center.add(Math.cos(a) * radius * progress, 0.2 + (i % 3) * 0.18,
                            Math.sin(a) * radius * progress);
                    draw3DSphere(burst, matrices, p, 0.16f + fade * 0.08f, 5, 7, (float) a, 0, 0xFFFF6A22, fade);
                }
            }
            // Law of Flame already owns a dedicated multi-stage renderer; avoid overlaying a generic signature.
            case "law_of_flame" -> {
                return;
            }
            // Defensive aura skills: a short parry arc instead of an area blast.
            case "flame_guard", "inferno_mantle", "thermal_edge" -> {
                for (int i = 0; i < 3; i++) {
                    double a = Math.PI * (0.15 + i * 0.35) + tick * 0.025;
                    Vec3d start = center.add(Math.cos(a) * 0.8, 0.45 + i * 0.25, Math.sin(a) * 0.8);
                    Vec3d end = center.add(Math.cos(a + 0.85) * 1.1, 0.35 + i * 0.22, Math.sin(a + 0.85) * 1.1);
                    draw3DTaperedTube(trail, matrices, start, end, 0.14f, 0.015f, 5,
                            (float) a, 0xFFFFD45F, 0xFFFF5420, fade, fade * 0.5f);
                }
            }
            default -> {
                // Unknown future profiles get a restrained directional spark, never a full generic blast.
                Vec3d a = center.subtract(horizontal.multiply(0.25)).add(0, 0.25, 0);
                Vec3d b = center.add(horizontal.multiply(0.55)).add(0, 0.25, 0);
                draw3DTaperedTube(trail, matrices, a, b, 0.10f, 0.01f, 4,
                        tick * 0.12f, 0xFFFFD45F, 0xFFFF5420, fade, fade * 0.35f);
            }
        }
    }

    /**
     * Adds a restrained vanilla-particle accent once when the impact packet arrives.
     * Positions are deterministic per event and spread across the affected area.
     */
    private static void spawnVanillaImpactAccents(FireVfxPayload payload, long worldTime) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        String skill = payload.skillId().getPath();
        Vec3d center = payload.position();
        float radius = Math.max(0.8f, payload.radius());
        long seed = Double.doubleToLongBits(center.x * 31.0 + center.z * 17.0)
                ^ payload.skillId().hashCode() * 0x9E3779B97F4A7C15L ^ worldTime;
        Random random = new Random(seed);
        Vec3d dir = payload.direction().lengthSquared() < 1.0E-4
                ? new Vec3d(0, 0, 1) : payload.direction().normalize();
        Vec3d flatDir = new Vec3d(dir.x, 0, dir.z);
        if (flatDir.lengthSquared() < 1.0E-4) flatDir = new Vec3d(0, 0, 1);
        flatDir = flatDir.normalize();
        Vec3d side = new Vec3d(-flatDir.z, 0, flatDir.x);
        int count = Math.max(5, Math.min(32, (int) (radius * 1.35f)));

        // Choose accents by mechanics. Most skills intentionally do NOT spawn a vanilla
        // explosion; their identity comes from their custom geometry and movement.
        boolean projectile = "fire_bolt".equals(skill) || "ember_needle".equals(skill);
        boolean volley = "ember_volley".equals(skill);
        boolean meteor = "falling_ember".equals(skill);
        boolean wall = "firewall".equals(skill);
        boolean directional = "flame_breath".equals(skill) || "flame_serpent".equals(skill)
                || "ember_step".equals(skill) || "blazing_afterimage".equals(skill);
        boolean heavyBlast = "blazing_burst".equals(skill) || "inferno_impact".equals(skill)
                || "final_ember".equals(skill);
        boolean implosion = "molten_core".equals(skill) || "ember_snare".equals(skill)
                || "cinder_reversal".equals(skill);
        boolean areaPulse = "flame_domain".equals(skill) || "infernal_ring".equals(skill)
                || "thermal_overload".equals(skill);
        boolean ultimateBeam = "solar_core".equals(skill);
        boolean cage = "infernal_prison".equals(skill);
        boolean defensive = "flame_guard".equals(skill) || "inferno_mantle".equals(skill)
                || "thermal_edge".equals(skill);

        if (projectile) count = 7;
        else if (volley) count = 12;
        else if (wall) count = 22;
        else if (defensive) count = 6;

        ArcanaSkill canonicalSkill = SkillRegistry.get(payload.skillId());
        VfxSkillClass skillClass = canonicalSkill != null && canonicalSkill.tier() == 4
                ? VfxSkillClass.ULTIMATE : VfxSkillClass.NORMAL;
        VfxParticleBudget particleBudget = new VfxParticleBudget(
                payload.instanceId(), skillClass, VfxPerformanceConfig.qualityPreset(),
                client.getCurrentFps(), VfxLifecycleManager.activeExplodingUltimateCount());

        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double distance = Math.sqrt(random.nextDouble()) * radius;
            double x;
            double z;

            if (wall) {
                double along = (random.nextDouble() - 0.5) * radius * 1.9;
                double thickness = (random.nextDouble() - 0.5) * 0.45;
                x = center.x + side.x * along + flatDir.x * thickness;
                z = center.z + side.z * along + flatDir.z * thickness;
            } else if (directional) {
                double forward = random.nextDouble() * Math.min(radius, 4.0);
                double lateral = (random.nextDouble() - 0.5) * Math.min(radius * 0.9, 3.2);
                x = center.x + flatDir.x * forward + side.x * lateral;
                z = center.z + flatDir.z * forward + side.z * lateral;
            } else if (volley) {
                double lane = (i % 5 - 2) * 0.38;
                double forward = 0.35 + (i / 5) * 0.55 + random.nextDouble() * 0.25;
                x = center.x + flatDir.x * forward + side.x * lane;
                z = center.z + flatDir.z * forward + side.z * lane;
            } else {
                x = center.x + Math.cos(angle) * distance;
                z = center.z + Math.sin(angle) * distance;
            }

            double y = center.y + 0.08 + random.nextDouble() * (meteor || ultimateBeam ? 1.2 : 0.35);
            double vx = (random.nextDouble() - 0.5) * 0.16;
            double vy = 0.025 + random.nextDouble() * 0.16;
            double vz = (random.nextDouble() - 0.5) * 0.16;

            if (projectile) {
                // A precise hit is a short spark and a tiny flame mark.
                addBudgetedParticle(client, particleBudget, ParticleTypes.CRIT, x, y, z, vx * 1.8, vy, vz * 1.8);
                if (i < 3) addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, vx, vy * 0.5, vz);
            } else if (volley) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, vx, vy, vz);
                if (i % 3 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.CRIT, x, y, z, vx, vy, vz);
            } else if (meteor) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.LAVA, x, y, z, vx * 0.45, vy * 0.2, vz * 0.45);
                if (i % 2 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.LARGE_SMOKE, x, y + 0.2, z,
                        vx * 0.2, 0.04 + random.nextDouble() * 0.05, vz * 0.2);
            } else if (wall) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, flatDir.x * 0.015, vy * 0.5, flatDir.z * 0.015);
                if (i % 4 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.25, z,
                        0, 0.035, 0);
            } else if (directional) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, flatDir.x * 0.08 + vx * 0.25, vy, flatDir.z * 0.08 + vz * 0.25);
                if (i % 4 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.CRIT, x, y, z, flatDir.x * 0.12, vy, flatDir.z * 0.12);
            } else if (heavyBlast) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, vx * 1.4, vy * 1.2, vz * 1.4);
                if (i % 3 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.LAVA, x, y, z, vx, vy * 0.4, vz);
                if (i % 4 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.LARGE_SMOKE, x, y, z, vx * 0.3, 0.05, vz * 0.3);
            } else if (implosion) {
                // Inward visual movement is handled by Java geometry; vanilla sparks stay restrained.
                double inwardX = center.x - x;
                double inwardZ = center.z - z;
                double len = Math.max(0.001, Math.sqrt(inwardX * inwardX + inwardZ * inwardZ));
                addBudgetedParticle(client, particleBudget, ParticleTypes.CRIT, x, y, z, inwardX / len * 0.08, 0.035, inwardZ / len * 0.08);
                if (i % 4 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, inwardX / len * 0.035, 0.02, inwardZ / len * 0.035);
            } else if (areaPulse) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, vx * 0.5, vy * 0.5, vz * 0.5);
                if (i % 5 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.2, z, 0, 0.025, 0);
            } else if (ultimateBeam) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.FLASH, x, y, z, 0, 0, 0);
                if (i % 3 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.LAVA, x, y, z, vx * 0.3, vy * 0.3, vz * 0.3);
            } else if (cage) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.CRIT, x, y + random.nextDouble(), z,
                        vx * 0.25, 0.02 + vy * 0.2, vz * 0.25);
            } else if (defensive) {
                addBudgetedParticle(client, particleBudget, ParticleTypes.CRIT, x, y, z, vx, vy, vz);
            } else if ("law_of_flame".equals(skill)) {
                // Its dedicated renderer owns the large spectacle; only subtle floating sparks here.
                if (i % 2 == 0) addBudgetedParticle(client, particleBudget, ParticleTypes.END_ROD, x, y + 0.4, z, 0, 0.035, 0);
            } else {
                addBudgetedParticle(client, particleBudget, ParticleTypes.FLAME, x, y, z, vx, vy, vz);
            }
        }

        // Only genuinely explosive skills receive a vanilla explosion particle.
        if (heavyBlast) {
            addBudgetedParticle(client, particleBudget,
                    "final_ember".equals(skill) ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION,
                    center.x, center.y + 0.25, center.z, 0.0, 0.0, 0.0);
        }
    }

    private static void addBudgetedParticle(MinecraftClient client, VfxParticleBudget budget,
                                            net.minecraft.particle.ParticleEffect particle,
                                            double x, double y, double z,
                                            double velocityX, double velocityY, double velocityZ) {
        if (client.world != null && budget.tryEmit(1) > 0) {
            client.world.addParticle(particle, x, y, z, velocityX, velocityY, velocityZ);
        }
    }


    private static GroundFirePatch[] generateGroundFirePatches(FireVfxPayload payload, long worldTime) {
        String phase = payload.phase();
        String skill = payload.skillId().getPath();
        boolean isImpact = "impact".equals(phase) || "active".equals(phase) || "area_start".equals(phase);
        if (!isImpact) {
            return null;
        }
        float r = payload.radius();
        if (r <= 0.4f && !"fire_bolt".equals(skill) && !"ember_needle".equals(skill)) {
            return null;
        }

        // Deterministic seed per event from position, skill, and worldTime
        long seed = (long) (payload.position().x * 3129871)
                ^ (long) (payload.position().z * 116129781L)
                ^ (long) (payload.position().y * 1000)
                ^ payload.skillId().hashCode()
                ^ (worldTime & ~15L);
        Random rng = new Random(seed);

        int baseCount;
        if ("firewall".equals(skill)) {
            baseCount = 22;
        } else if ("flame_breath".equals(skill)) {
            baseCount = 24;
        } else if ("solar_core".equals(skill) || "final_ember".equals(skill) || "law_of_flame".equals(skill)) {
            baseCount = 42;
        } else if ("infernal_ring".equals(skill) || "infernal_prison".equals(skill)) {
            baseCount = 30;
        } else if ("inferno_impact".equals(skill) || "falling_ember".equals(skill)
                || "thermal_overload".equals(skill) || "flame_domain".equals(skill)) {
            baseCount = 26;
        } else if ("blazing_burst".equals(skill) || "flame_serpent".equals(skill)
                || "cinder_reversal".equals(skill) || "blazing_afterimage".equals(skill)
                || "molten_core".equals(skill)) {
            baseCount = 20;
        } else if ("fire_bolt".equals(skill) || "ember_needle".equals(skill)
                || "ember_volley".equals(skill) || "ember_step".equals(skill)) {
            baseCount = 7;
        } else {
            baseCount = Math.max(8, Math.min(34, (int) (r * 4.0f)));
        }
        // Larger areas need more patches to avoid a lonely ring of fire around the center.
        int count = Math.max(baseCount, Math.min(56, (int) (r * 2.6f)));
        count = Math.min(56, count);

        GroundFirePatch[] patches = new GroundFirePatch[count];
        Vec3d center = payload.position();
        Vec3d dir = payload.direction().lengthSquared() < 1.0E-4 ? new Vec3d(0, 0, 1) : payload.direction().normalize();
        Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();

        for (int i = 0; i < count; i++) {
            double px, pz;
            float igniteDelay = 0.0f;
            float patchRadius = 0.28f + rng.nextFloat() * 0.38f;

            if ("firewall".equals(skill)) {
                // Linear / wall distribution along side vector
                double span = (rng.nextDouble() * 2.0 - 1.0) * (r * 0.95);
                double thickness = (rng.nextDouble() - 0.5) * 0.85;
                px = center.x + side.x * span + dir.x * thickness;
                pz = center.z + side.z * span + dir.z * thickness;
                igniteDelay = (float) (Math.abs(span) / Math.max(1.0, r) * 3.0);
            } else if ("flame_breath".equals(skill)) {
                // Sector / cone distribution along forward direction
                double dist = Math.sqrt(rng.nextDouble()) * r;
                double coneHalfAngle = 0.38;
                double angleOffset = (rng.nextDouble() - 0.5) * 2.0 * coneHalfAngle * (dist / Math.max(0.1, r));
                double forward = dist * Math.cos(angleOffset);
                double lateral = dist * Math.sin(angleOffset);
                px = center.x + dir.x * forward + side.x * lateral;
                pz = center.z + dir.z * forward + side.z * lateral;
                igniteDelay = (float) (dist * 0.45);
            } else if ("infernal_ring".equals(skill) || "infernal_prison".equals(skill)) {
                // Annular ring distribution between rMin and rMax
                double rMin = r * 0.72;
                double rMax = r * 0.98;
                double dist = Math.sqrt(rMin * rMin + rng.nextDouble() * (rMax * rMax - rMin * rMin));
                double ang = rng.nextDouble() * Math.PI * 2.0;
                px = center.x + Math.cos(ang) * dist;
                pz = center.z + Math.sin(ang) * dist;
                igniteDelay = rng.nextFloat() * 3.5f;
            } else {
                // Uniform disk area sampling: r = R * sqrt(u), angle = 2*PI*v
                double dist = Math.sqrt(rng.nextDouble()) * r;
                double ang = rng.nextDouble() * Math.PI * 2.0;
                px = center.x + Math.cos(ang) * dist;
                pz = center.z + Math.sin(ang) * dist;
                if ("inferno_impact".equals(skill) || "blazing_burst".equals(skill) || "final_ember".equals(skill)) {
                    // Center-out ignition delay
                    igniteDelay = (float) (dist / Math.max(0.1, r) * 5.0);
                } else {
                    igniteDelay = rng.nextFloat() * 2.5f;
                }
            }

            double py = resolveGroundY(px, center.y, pz);
            float yaw = rng.nextFloat() * 360.0f;
            float totalDuration = Math.max(8.0f, (float) payload.durationTicks());
            float fadeStart = igniteDelay + Math.max(4.0f, totalDuration * (0.45f + rng.nextFloat() * 0.35f));
            float flickerSpeed = 0.45f + rng.nextFloat() * 0.45f;
            int col = (rng.nextFloat() > 0.45f) ? 0xFFFFB333 : 0xFFFF6A2F;
            float maxAlpha = 0.85f + rng.nextFloat() * 0.14f;

            patches[i] = new GroundFirePatch(px, py, pz, patchRadius, yaw, igniteDelay, fadeStart, flickerSpeed, col, maxAlpha);
        }
        return patches;
    }

    private static void drawGroundFirePatches(MatrixStack matrices, VertexConsumerProvider consumers,
                                              GroundFirePatch[] patches, float age, int durationTicks) {
        if (patches == null) {
            return;
        }
        VertexConsumer teleBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_GROUND_TELEGRAPH));
        VertexConsumer burnBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_BURN_STATUS));
        VertexConsumer sparkBuf = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEX_FIRE_SPARK));

        for (GroundFirePatch patch : patches) {
            if (age < patch.igniteDelay) {
                continue;
            }
            float patchAge = age - patch.igniteDelay;
            float maxLife = Math.max(4.0f, durationTicks - patch.igniteDelay);
            if (patchAge > maxLife) {
                continue;
            }
            float alpha;
            if (patchAge < 3.0f) {
                alpha = (patchAge / 3.0f) * patch.maxAlpha;
            } else if (patchAge > patch.fadeStart) {
                alpha = Math.max(0.0f, (1.0f - (patchAge - patch.fadeStart) / Math.max(1.0f, maxLife - patch.fadeStart)) * patch.maxAlpha);
            } else {
                alpha = patch.maxAlpha;
            }
            if (alpha <= 0.01f) {
                continue;
            }

            float flicker = 0.85f + 0.15f * (float) Math.sin(patchAge * patch.flickerSpeed + patch.x * 3.0);
            Vec3d patchPos = new Vec3d(patch.x, patch.y, patch.z);

            // 1. Ground scorched glowing ember decal
            drawGroundDecal(teleBuf, matrices, patchPos.add(0, 0.03, 0), patch.radius * 1.1f, patch.yaw, 0xFF8C1D22, alpha * 0.80f);
            drawGroundDecal(burnBuf, matrices, patchPos.add(0, 0.04, 0), patch.radius * 0.65f, -patch.yaw * 0.5f, patch.color, alpha * 0.92f);

            // 2. Low-profile crossed 3D flame tongues
            float flameH = patch.radius * 1.6f * flicker;
            drawTaperedColumn(burnBuf, matrices, patchPos, patch.radius * 0.45f, flameH, 6, patch.color, alpha * 0.88f);

            // 3. Occasional rising ember mote
            double cycle = ((patchAge * 0.08 + patch.x * 0.2) % 1.0);
            draw3DVoxelBox(sparkBuf, matrices, patchPos.add(0, 0.2 + cycle * flameH * 1.5, 0),
                    0.06f, 0.06f, 0.06f, patchAge * 0.3f, 0f, 0f, 0xFFFFF4B8, (float) (alpha * (1.0 - cycle)));
        }
    }

    private record Event(FireVfxPayload payload, long startTick, long expiresAt, GroundFirePatch[] patches) {
    }
}
