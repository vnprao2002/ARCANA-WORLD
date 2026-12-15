package com.arcanaworld.client.vfx.core;

import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.vfx.VfxBudgetDiagnostics;
import com.arcanaworld.vfx.VfxParticleBudget;
import com.arcanaworld.vfx.VfxSkillClass;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Modular Skill VFX Lifecycle Manager (Phase 1 — Visual Design System).
 *
 * - Dispatches FireVfxPayload events to registered per-skill CinematicSkillRenderer instances.
 * - Enforces MAX_CONCURRENT_EFFECTS, distance culling, FPS-aware LOD, and clean reset on disconnect.
 * - Handles unknown/legacy skill IDs gracefully without throwing.
 */
public final class VfxLifecycleManager {

    @FunctionalInterface
    public interface SkillEffectRenderer {
        void render(VertexConsumer vc, Matrix4f mat, ActiveVfxInstance instance,
                    float ageTicks, float progress, float lodScale);
    }

    public record ActiveVfxInstance(
            Identifier skillId,
            String phase,
            Vec3d origin,
            Vec3d direction,
            float radius,
            long startTick,
            int durationTicks,
            int entityId,
            long instanceId,
            VfxParticleBudget particleBudget
    ) {}

    /** Bounded capture-time snapshot for QA; it is not a gameplay or network contract. */
    public record ActiveVfxDiagnostics(
            Identifier skillId,
            String phase,
            long instanceId,
            int entityId,
            long startTick,
            int durationTicks,
            VfxBudgetDiagnostics budget
    ) {}

    private static final int MAX_CONCURRENT_EFFECTS = 32;
    private static final Map<Identifier, SkillEffectRenderer> SKILL_RENDERERS = new ConcurrentHashMap<>();
    private static final List<ActiveVfxInstance> ACTIVE = new CopyOnWriteArrayList<>();
    private static volatile Object observedWorld;

    private VfxLifecycleManager() {}

    public static void registerSkillRenderer(Identifier skillId, SkillEffectRenderer renderer) {
        if (skillId != null && renderer != null) {
            SKILL_RENDERERS.put(skillId, renderer);
        }
    }

    public static boolean hasCustomRenderer(Identifier skillId) {
        return skillId != null && SKILL_RENDERERS.containsKey(skillId);
    }

    /** Returns the actual client registrations for diagnostics and coverage tooling. */
    public static Set<Identifier> registeredSkillIds() {
        return Collections.unmodifiableSet(Set.copyOf(SKILL_RENDERERS.keySet()));
    }

    public static boolean accept(FireVfxPayload payload, long worldTick) {
        if (payload == null || payload.skillId() == null) return false;
        if (!SKILL_RENDERERS.containsKey(payload.skillId())) {
            return false; // Let legacy fallback renderer handle skills not yet migrated
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (observedWorld == null && client.world != null) {
            // Events can arrive before the first world render (notably the QA preview).
            // Establish the marker before adding the event so the first frame is retained.
            observedWorld = client.world;
        }
        if (isDuplicateEvent(payload)) {
            return true;
        }
        while (ACTIVE.size() >= MAX_CONCURRENT_EFFECTS) {
            ACTIVE.remove(0);
        }
        Vec3d dir = payload.direction() != null && payload.direction().lengthSquared() > 1e-4
                ? payload.direction().normalize()
                : new Vec3d(0, 0, 1);
        ACTIVE.add(new ActiveVfxInstance(
                payload.skillId(),
                payload.phase() == null ? "impact" : payload.phase(),
                payload.position(),
                dir,
                Math.max(0.5f, payload.radius()),
                worldTick,
                Math.max(8, payload.durationTicks()),
                payload.entityId(),
                payload.instanceId(),
                createBudget(payload, worldTick)
        ));
        return true;
    }

    private static VfxParticleBudget createBudget(FireVfxPayload payload, long worldTick) {
        MinecraftClient client = MinecraftClient.getInstance();
        ArcanaSkill skill = SkillRegistry.get(payload.skillId());
        VfxSkillClass skillClass = skill != null && skill.tier() == 4
                ? VfxSkillClass.ULTIMATE : VfxSkillClass.NORMAL;
        int explodingUltimates = activeExplodingUltimateCount()
                + (skillClass == VfxSkillClass.ULTIMATE && isExplodingPhase(payload.phase()) ? 1 : 0);
        long instanceId = payload.instanceId() == 0 ? worldTick : payload.instanceId();
        return new VfxParticleBudget(instanceId, skillClass, VfxPerformanceConfig.qualityPreset(),
                client.getCurrentFps(), explodingUltimates);
    }

    private static boolean isDuplicateEvent(FireVfxPayload payload) {
        if (payload.instanceId() == 0 || payload.skillId() == null) return false;
        String phase = payload.phase() == null ? "impact" : payload.phase();
        for (ActiveVfxInstance existing : ACTIVE) {
            if (existing.instanceId() == payload.instanceId()
                    && existing.skillId().equals(payload.skillId())
                    && existing.phase().equals(phase)
                    && payload.position() != null
                    && existing.origin().squaredDistanceTo(payload.position()) < 0.0625) {
                return true;
            }
        }
        return false;
    }

    private static boolean isExplodingPhase(String phase) {
        if (phase == null) return false;
        return switch (phase) {
            case "impact", "explode", "explosion", "impact_burst", "detonate" -> true;
            default -> false;
        };
    }

    public static int activeExplodingUltimateCount() {
        int count = 0;
        for (ActiveVfxInstance instance : ACTIVE) {
            ArcanaSkill skill = SkillRegistry.get(instance.skillId());
            if (skill != null && skill.tier() == 4 && isExplodingPhase(instance.phase())) {
                count++;
            }
        }
        return count;
    }

    public static void render(WorldRenderContext context) {
        if (ACTIVE.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            clearAll();
            return;
        }
        if (observedWorld != client.world) {
            clearAll();
            observedWorld = client.world;
        }

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        long now = client.world.getTime();
        float tickDelta = context.tickCounter().getTickDelta(false);
        Vec3d cam = context.camera().getPos();
        float fpsScale = VfxPerformanceConfig.fpsDensityScale(client);
        refreshActiveBudgets(client, cam);

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLightning());

        Iterator<ActiveVfxInstance> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveVfxInstance fx = it.next();
            float age = (now - fx.startTick()) + tickDelta;
            if (age < 0) continue;
            if (age >= fx.durationTicks()) {
                ACTIVE.remove(fx);
                continue;
            }
            float distLod = VfxPerformanceConfig.distanceLodScale(fx.origin(), cam);
            if (distLod <= 0.0f) continue;

            SkillEffectRenderer renderer = SKILL_RENDERERS.get(fx.skillId());
            if (renderer == null) {
                ACTIVE.remove(fx);
                continue;
            }
            float progress = Math.min(1.0f, age / fx.durationTicks());
            float qualityScale = Math.min(VfxPerformanceConfig.geometryQualityScale(),
                    VfxPerformanceConfig.trailQualityScale());
            float combinedLod = Math.min(1.25f, Math.min(fpsScale, distLod) * qualityScale);

            matrices.push();
            matrices.translate(fx.origin().x - cam.x, fx.origin().y - cam.y, fx.origin().z - cam.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();
            renderer.render(vc, mat, fx, age, progress, combinedLod);
            matrices.pop();
        }
    }

    /** Re-evaluates policy without replacing any active accounting context. */
    private static void refreshActiveBudgets(MinecraftClient client, Vec3d cameraPos) {
        int explodingUltimates = activeExplodingUltimateCount();
        for (ActiveVfxInstance instance : ACTIVE) {
            float distanceScale = VfxPerformanceConfig.distanceLodScale(instance.origin(), cameraPos)
                    * VfxPerformanceConfig.decorativeDistanceScale();
            instance.particleBudget().updatePolicy(
                    VfxPerformanceConfig.qualityPreset(),
                    client.getCurrentFps(),
                    explodingUltimates,
                    distanceScale);
        }
    }

    public static void clearAll() {
        ACTIVE.clear();
        // Keep the current world marker. Cleanup is also used between QA preview events;
        // resetting it here would make the next accepted event look like a world change
        // and cause render() to discard that event before its first frame.
    }

    public static int activeCount() {
        return ACTIVE.size();
    }

    public static List<VfxBudgetDiagnostics> activeBudgetDiagnostics() {
        return ACTIVE.stream().map(instance -> instance.particleBudget().diagnostics()).toList();
    }

    public static List<ActiveVfxDiagnostics> activeDiagnostics() {
        return ACTIVE.stream().map(instance -> new ActiveVfxDiagnostics(
                instance.skillId(), instance.phase(), instance.instanceId(), instance.entityId(),
                instance.startTick(), instance.durationTicks(), instance.particleBudget().diagnostics()
        )).toList();
    }
}
