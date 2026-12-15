package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.FireBalance;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.Set;
import java.util.UUID;

/** Server-authoritative handlers for the 24 Fire behavior keys. */
public final class FireSkillEngine {
    private FireSkillEngine() {
    }

    public static void execute(ServerPlayerEntity player, ArcanaSkill skill) {
        execute(player, skill, player.getRotationVec(1.0f).normalize(), FireSkillSupport.horizontalFacing(player));
    }

    public static void execute(ServerPlayerEntity player, ArcanaSkill skill, Vec3d look, Vec3d move) {
        CastTargetContext ctx = FireSkillSupport.captureTargetContext(player, skill, look, move, false, Vec3d.ZERO);
        execute(player, skill, ctx);
    }

    public static void execute(ServerPlayerEntity player, ArcanaSkill skill, CastTargetContext ctx) {
        if (skill != null && skill.isWater()) {
            WaterSkillEngine.execute(player, skill, ctx);
            return;
        }
        SkillTuning tuning = SkillRegistry.tuning(skill);
        Vec3d effectiveLook = ctx.lookDirection();
        Vec3d effectiveMove = ctx.moveDirection();
        Vec3d confirmedTarget = ctx.confirmedTarget();
        Vec3d hand = handOrigin(player);
        Vec3d projectileAim = confirmedTarget.subtract(hand).normalize();

        switch (skill.behaviorKey()) {
            case "fire_projectile_single", "fire_projectile_precision", "fire_mark_detonate" ->
                    projectile(player, skill, hand, projectileAim, tuning);
            case "fire_dash_contact" -> emberStep(player, skill, effectiveMove, tuning);
            case "fire_cone_channel" -> ArcanaServerState.startBreathChannel(player, skill);
            case "fire_aoe_instant" -> blazingBurst(player, skill, tuning, confirmedTarget);
            case "fire_aoe_telegraph" -> telegraphedAoE(player, skill, confirmedTarget, effectiveLook, tuning, 10, 4.0f, 2.0f);
            case "fire_trap_area" -> ArcanaServerState.placeSnare(player, skill, confirmedTarget, effectiveLook, tuning);
            case "fire_counter_burst" -> ArcanaServerState.startCounter(player, skill, tuning);
            case "fire_area_tick" -> ArcanaServerState.startTickZone(player, skill, confirmedTarget, effectiveLook, tuning, 4, 20, 0.15f);
            case "fire_ring_tick" -> ArcanaServerState.startRingZone(player, skill, tuning, confirmedTarget, 2.0f, 3, 20);
            case "fire_ring_tick_boss_scaled" -> ArcanaServerState.startPrisonRing(player, skill, confirmedTarget, effectiveLook, tuning);
            case "fire_heat_burst" -> {
                thermalOverloadAt(player, skill, confirmedTarget, tuning);
                vfxImpact(player, skill, confirmedTarget, tuning);
            }
            case "fire_guard_reflect" -> guard(player, skill, tuning);
            case "fire_weapon_buff" -> weaponBuff(player, tuning);
            case "fire_projectile_volley" -> ArcanaServerState.startVolley(player, skill, hand, projectileAim);
            case "fire_line_projectile" -> flameSerpent(player, skill, projectileAim, tuning);
            case "fire_barrier_crossing" -> ArcanaServerState.placeFirewall(player, skill, confirmedTarget, effectiveLook, tuning);
            case "fire_dash_delayed_burst" -> blazingAfterimage(player, skill, effectiveMove, tuning);
            case "fire_delayed_ground_impact" ->
                    ArcanaServerState.scheduleMeteor(player, skill, confirmedTarget, effectiveLook, tuning);
            case "fire_delayed_area_tick" ->
                    ArcanaServerState.scheduleSolarCore(player, skill, confirmedTarget, effectiveLook, tuning);
            case "fire_delayed_burst_heat_cost" ->
                    ArcanaServerState.scheduleFinalEmber(player, skill, confirmedTarget, effectiveLook, tuning);
            case "fire_heat_control_release" -> ArcanaServerState.startLawOfFlame(player, skill, confirmedTarget, effectiveLook, tuning);
            case "water_projectile" -> ArcanaServerState.scheduleProjectile(player, skill, hand, projectileAim, 0);
            case "earth_projectile" -> {
                ArcanaServerState.scheduleDelayedArea(player, skill, confirmedTarget, effectiveLook, 10,
                        tuning.damageHearts(), tuning.damageHearts());
            }
            default -> instantSelfAoE(player, skill, tuning);
        }
    }

    private static Vec3d handOrigin(ServerPlayerEntity player) {
        return com.arcanaworld.skill.SkillGeometry.handOrigin(player);
    }

    public static void delayedAreaImpact(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center) {
        SkillTuning tuning = SkillRegistry.tuning(skill);
        String key = skill.behaviorKey();
        if ("fire_delayed_ground_impact".equals(key)) {
            FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), 5.5f, 2.5f, skill.maxTargets());
        } else if ("fire_aoe_telegraph".equals(key)) {
            FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), 4.0f, 2.0f, skill.maxTargets());
        } else if ("fire_delayed_burst_heat_cost".equals(key)) {
            if (!player.isCreative()) {
                ArcanaServerState.playerState(player).heat = Math.max(0,
                        ArcanaServerState.playerState(player).heat - 70);
            }
            FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), 12.0f, 6.0f, skill.maxTargets());
        } else if ("fire_heat_burst".equals(key)) {
            thermalOverloadAt(player, skill, center, tuning);
        } else {
            FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(),
                    tuning.damageHearts(), tuning.damageHearts() * 0.65f, skill.maxTargets());
        }
        vfxImpact(player, skill, center, tuning);
    }

    public static void triggerCounterBurst(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center) {
        if (skill != null && skill.isWater()) {
            WaterSkillEngine.counterBurst(player, skill, center);
            return;
        }
        SkillTuning tuning = SkillRegistry.tuning(skill);
        FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), tuning.damageHearts(),
                tuning.damageHearts() * 0.8f, skill.maxTargets());
        vfxImpact(player, skill, center, tuning);
    }

    public static void breathPulse(ServerPlayerEntity player, ArcanaSkill skill) {
        SkillTuning tuning = SkillRegistry.tuning(skill);
        Vec3d origin = handOrigin(player);
        Vec3d direction = player.getRotationVec(1.0f).normalize();
        for (LivingEntity target : FireSkillSupport.inCone(player, origin, direction,
                tuning.castRange(), tuning.width(), skill.maxTargets())) {
            applyHit(player, skill, target, tuning.damageHearts(), false);
            ArcanaServerState.sendVfx(player, skill, "impact",
                    target.getPos().add(0, target.getHeight() * 0.5, 0),
                    direction, 1.35f, 10, -1);
        }
        FireVfx.cast(player.getServerWorld(), skill, origin, direction);
        ArcanaServerState.sendVfx(player, skill, "cast", origin, direction, tuning.width(), 7, -1);
    }

    public static void tickZonePulse(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center, float damage) {
        if (skill != null && skill.isWater()) {
            WaterSkillEngine.tickZonePulse(player, skill, center, damage);
            return;
        }
        SkillTuning tuning = SkillRegistry.tuning(skill);
        FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), damage, damage * 0.85f, skill.maxTargets());
        Vec3d dir = player.getRotationVec(1.0f).normalize();
        FireVfx.active(player.getServerWorld(), skill, center, dir);
        ArcanaServerState.sendVfx(player, skill, "active", center, dir, tuning.radius(), 8, -1);
        String id = skill.id().getPath();
        if ("solar_core".equals(id) || "infernal_prison".equals(id) || "flame_domain".equals(id) || "infernal_ring".equals(id)) {
            ArcanaServerState.sendVfx(player, skill, "impact", center, dir, tuning.radius(), 14, -1);
        }
    }

    public static void projectileHit(ServerPlayerEntity player, ArcanaSkill skill, LivingEntity target) {
        if (skill != null && skill.isWater()) {
            WaterSkillEngine.projectileHit(player, skill, target);
            return;
        }
        SkillTuning tuning = SkillRegistry.tuning(skill);
        boolean precision = "fire_projectile_precision".equals(skill.behaviorKey());
        applyHit(player, skill, target, tuning.damageHearts(), precision);
        grantHeatOnHit(player, skill);
        if ("fire_mark_detonate".equals(skill.behaviorKey())) {
            ArcanaServerState.armMoltenMark(player, skill, target);
        }
    }

    public static void applyHit(ServerPlayerEntity player, ArcanaSkill skill, LivingEntity target,
                              float damageHearts, boolean armorPierce) {
        if (target == player || !target.isAlive() || damageHearts <= 0) {
            return;
        }
        float multiplier = FireBalance.damageMultiplier(skill);
        float amount = damageHearts * multiplier * 2.0f;
        if (armorPierce) {
            amount *= 1.25f;
        }
        if (skill.isFire() && ArcanaServerState.hasLawState(player)) {
            amount *= 1.08f;
        }
        boolean damaged = target.damage(player.getServerWorld().getDamageSources().indirectMagic(player, player), amount);
        if (damaged) {
            if (skill.isFire()) ArcanaServerState.applyBurn(player, target, skill.tier());
            if ("water_projectile".equals(skill.behaviorKey())) {
                target.extinguish();
                Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(0.35);
                target.addVelocity(push.x, 0.08, push.z);
                target.velocityModified = true;
            }
            ArcanaServerState.addCultivationProgress(player, 0.015f);
        }
    }

    private static void grantHeatOnHit(ServerPlayerEntity player, ArcanaSkill skill) {
        if (player.isCreative() || skill.heatGain() <= 0) {
            return;
        }
        int gain = skill.heatGain();
        if (ArcanaServerState.hasLawState(player)) {
            gain = Math.round(gain * 1.15f);
        }
        ArcanaServerState.playerState(player).heat = Math.min(100,
                ArcanaServerState.playerState(player).heat + gain);
    }

    private static void projectile(ServerPlayerEntity player, ArcanaSkill skill, Vec3d origin,
                                   Vec3d direction, SkillTuning tuning) {
        FireVfx.cast(player.getServerWorld(), skill, origin, direction);
        ArcanaServerState.sendVfx(player, skill, "cast", origin, direction, 0.2f, 4);
        ArcanaServerState.scheduleProjectile(player, skill, origin, direction, 0);
    }

    private static void emberStep(ServerPlayerEntity player, ArcanaSkill skill, Vec3d moveVec, SkillTuning tuning) {
        Vec3d direction = (moveVec != null && moveVec.lengthSquared() > 0.01) ? moveVec.normalize() : FireSkillSupport.horizontalFacing(player);
        double distance = Math.max(1.0, tuning.castRange());
        FireSkillSupport.DashResult dash = FireSkillSupport.dash(player, distance, direction);
        ArcanaServerState.sendVfx(player, skill, "dash_start", dash.start(), dash.direction(), (float) distance, 14);
        int trailSamples = Math.max(3, (int) Math.ceil(dash.traveled() / 0.75));
        for (int step = 1; step <= trailSamples; step++) {
            Vec3d sample = dash.start().lerp(dash.end(), step / (double) trailSamples);
            ArcanaServerState.sendVfx(player, skill, "dash_update", sample, dash.direction(), 0.55f, 30);
        }
        FireSkillSupport.applyDash(player, dash);
        Set<UUID> initialHits = FireSkillSupport.contactAlongDash(player, skill, dash, tuning.damageHearts(), 0.9);
        ArcanaServerState.spawnDashTrail(player, skill, dash, tuning.damageHearts(), 0.85, 30, initialHits);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 30, 0, false, false, true));
        ArcanaServerState.sendVfx(player, skill, "dash_end", dash.end(), dash.direction(), (float) dash.traveled(), 16);
        FireVfx.cast(player.getServerWorld(), skill, dash.end(), dash.direction());
    }

    private static void blazingBurst(ServerPlayerEntity player, ArcanaSkill skill, SkillTuning tuning, Vec3d center) {
        FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), 3.0f, 1.75f, skill.maxTargets());
        vfxImpact(player, skill, center, tuning);
    }

    private static void telegraphedAoE(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedCenter, Vec3d direction,
                                       SkillTuning tuning, int delayTicks, float centerDmg, float edgeDmg) {
        ArcanaServerState.scheduleDelayedArea(player, skill, confirmedCenter, direction, delayTicks, centerDmg, edgeDmg);
    }

    private static void thermalOverload(ServerPlayerEntity player, ArcanaSkill skill, Vec3d direction,
                                        SkillTuning tuning) {
        Vec3d center = player.getPos();
        thermalOverloadAt(player, skill, center, tuning);
        vfxImpact(player, skill, center, tuning);
    }

    private static void thermalOverloadAt(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center,
                                          SkillTuning tuning) {
        int spent = Math.min(50, ArcanaServerState.lastCastHeat(player));
        float bonus = Math.min(3.0f, spent * 0.06f);
        float centerDmg = tuning.damageHearts() + bonus;
        FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), centerDmg, centerDmg * 0.7f, skill.maxTargets());
        if (!player.isCreative() && spent > 0) {
            ArcanaServerState.playerState(player).heat = Math.max(0,
                    ArcanaServerState.playerState(player).heat - spent);
        }
    }

    private static void blazingAfterimage(ServerPlayerEntity player, ArcanaSkill skill, Vec3d moveVec, SkillTuning tuning) {
        Vec3d direction = (moveVec != null && moveVec.lengthSquared() > 0.01) ? moveVec.normalize() : FireSkillSupport.horizontalFacing(player);
        FireSkillSupport.DashResult dash = FireSkillSupport.dash(player, tuning.castRange(), direction);
        ArcanaServerState.sendVfx(player, skill, "dash_start", dash.start(), dash.direction(),
                tuning.castRange(), 16);
        int trailSamples = Math.max(3, (int) Math.ceil(dash.traveled() / 0.75));
        for (int step = 1; step <= trailSamples; step++) {
            Vec3d sample = dash.start().lerp(dash.end(), step / (double) trailSamples);
            ArcanaServerState.sendVfx(player, skill, "dash_update", sample, dash.direction(), 0.65f, 30);
        }
        Set<UUID> initialHits = FireSkillSupport.contactAlongDash(player, skill, dash, 1.5f, 1.0);
        ArcanaServerState.spawnDashTrail(player, skill, dash, 1.5f, 0.95, 30, initialHits);
        FireSkillSupport.applyDash(player, dash);
        ArcanaServerState.sendVfx(player, skill, "dash_end", dash.end(), dash.direction(),
                (float) dash.traveled(), 16);
        // Per doc section 11.5 #17: afterimage clone stands at the departure/arrival and detonates after 0.7s (14 ticks)
        ArcanaServerState.scheduleAfterimageBurst(player, skill, dash.start(), tuning);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 40, 0, false, false, true));
        FireVfx.afterimage(player.getServerWorld(), dash.start(), direction);
    }

    private static void flameSerpent(ServerPlayerEntity player, ArcanaSkill skill, Vec3d direction, SkillTuning tuning) {
        Vec3d origin = handOrigin(player);
        ArcanaServerState.startSerpent(player, skill, origin, direction);
    }

    public static void serpentHit(ServerPlayerEntity player, ArcanaSkill skill,
                                  LivingEntity target, boolean firstTarget) {
        serpentHit(player, skill, target, firstTarget, player.getRotationVec(1.0f).normalize());
    }

    public static void serpentHit(ServerPlayerEntity player, ArcanaSkill skill,
                                  LivingEntity target, boolean firstTarget, Vec3d flightDirection) {
        applyHit(player, skill, target, firstTarget ? 4.5f : 2.5f, false);
        Vec3d hitPos = target.getPos().add(0, target.getHeight() * 0.5, 0);
        Vec3d dir = flightDirection != null && flightDirection.lengthSquared() > 1.0E-4
                ? flightDirection.normalize()
                : player.getRotationVec(1.0f).normalize();
        ArcanaServerState.sendVfx(player, skill, "impact", hitPos,
                dir, firstTarget ? 2.6f : 1.8f, 16, -1);
    }

    private static void guard(ServerPlayerEntity player, ArcanaSkill skill, SkillTuning tuning) {
        float reduction = skill.tier() >= 5 ? 0.35f : 0.25f;
        float reflect = tuning.damageHearts();
        int duration = FireBalance.BUFF_DURATION_TICKS;
        int reflects = skill.tier() >= 5 ? 12 : 6;
        ArcanaServerState.activateGuard(player, skill, duration, reduction, reflect, reflects);
        ArcanaServerState.purgeHarmfulEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, duration,
                skill.tier() >= 5 ? 1 : 0, false, false, true));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, duration,
                0, false, false, true));
        if (skill.tier() >= 5) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, duration, 1, false, false, true));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, duration, 0, false, false, true));
        }
        FireVfx.cast(player.getServerWorld(), skill, player.getPos(), player.getRotationVec(1.0f));
        ArcanaServerState.sendVfx(player, skill, "cast", player.getPos(), player.getRotationVec(1.0f),
                tuning.radius() > 0 ? tuning.radius() : 1.8f, duration, player.getId());
        ArcanaServerState.scheduleVfx(player, skill, player.getPos(), true);
    }

    private static void weaponBuff(ServerPlayerEntity player, SkillTuning tuning) {
        int duration = FireBalance.BUFF_DURATION_TICKS;
        ArcanaServerState.activateWeaponBuff(player, duration);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH,
                duration, 1, false, false, true));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE,
                duration, 0, false, false, true));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE,
                duration, 0, false, false, true));
        FireVfx.cast(player.getServerWorld(), skillOrEdge(), player.getPos(), player.getRotationVec(1.0f));
        ArcanaServerState.sendVfx(player, SkillRegistry.THERMAL_EDGE, "cast", player.getPos(),
                player.getRotationVec(1.0f), 1.8f, duration, player.getId());
        ArcanaServerState.scheduleVfx(player, SkillRegistry.THERMAL_EDGE, player.getPos(), true);
    }

    private static ArcanaSkill skillOrEdge() {
        return SkillRegistry.THERMAL_EDGE;
    }

    private static void instantSelfAoE(ServerPlayerEntity player, ArcanaSkill skill, SkillTuning tuning) {
        Vec3d center = player.getPos();
        FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), tuning.damageHearts(),
                tuning.damageHearts() * 0.7f, skill.maxTargets());
        vfxImpact(player, skill, center, tuning);
    }

    private static void vfxImpact(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center, SkillTuning tuning) {
        ServerWorld world = player.getServerWorld();
        Vec3d direction = player.getRotationVec(1.0f).normalize();
        FireBlockInteractionPolicy.applyImpact(player, skill, center);
        FireVfx.impact(world, skill, center, direction);
        ArcanaServerState.sendVfx(player, skill, "impact", center, direction, tuning.radius(), 24);
    }
}
