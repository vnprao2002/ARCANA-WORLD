package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.SkillGeometry;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Server-authoritative implementation of the 24 Water behavior keys. */
public final class WaterSkillEngine {
    private WaterSkillEngine() {}

    public static void execute(ServerPlayerEntity player, ArcanaSkill skill, CastTargetContext ctx) {
        SkillTuning t = SkillRegistry.tuning(skill);
        Vec3d origin = SkillGeometry.handOrigin(player);
        Vec3d dir = ctx.lookDirection().normalize();
        Vec3d target = ctx.confirmedTarget();
        if (target == null) target = player.getPos().add(dir.multiply(Math.max(2, t.castRange())));
        switch (skill.behaviorKey()) {
            case "water_projectile_pierce", "water_projectile_splash" -> projectile(player, skill, origin, dir, t);
            case "water_dash_slipstream" -> dash(player, skill, ctx.moveDirection(), t);
            case "water_whip_sweep" -> whip(player, skill, origin, dir, t);
            case "water_purify_aura" -> purify(player, skill, t);
            case "water_crescent_wave" -> crescent(player, skill, origin, dir, t);
            case "water_mirror_barrier" -> mirror(player, skill, t);
            case "water_geyser_knockup" -> geyser(player, skill, target, t);
            case "water_cone_push" -> conePush(player, skill, origin, dir, t);
            case "water_whirlpool_zone" -> zone(player, skill, target, t, 6, 20);
            case "water_snare_crush" -> snare(player, skill, target, t);
            case "water_liquid_mantle" -> liquidArmor(player, skill, t);
            case "water_counter_current" -> ArcanaServerState.startCounter(player, skill, t);
            case "water_domain_aura" -> zone(player, skill, target, t, 8, 20);
            case "water_dragon_trajectory" -> dragon(player, skill, origin, dir, t);
            case "water_sky_cascade" -> cascade(player, skill, target, t);
            case "water_barrier_wall" -> vaporWall(player, skill, target, dir, t);
            case "water_decoy_dash" -> afterimage(player, skill, ctx.moveDirection(), t);
            case "water_ring_pressure" -> ring(player, skill, target, t);
            case "water_flow_detonate" -> overload(player, skill, target, t);
            case "water_ocean_heart" -> sanctuary(player, skill, target, t);
            case "water_maelstrom_cage" -> maelstrom(player, skill, target, t);
            case "water_cataclysm_tsunami" -> cataclysm(player, skill, target, dir, t);
            case "water_law_primordial_sea" -> law(player, skill, target, t);
            default -> {
                FireSkillSupport.aoeFalloff(player, skill, target, Math.max(1.5f, t.radius()),
                        t.damageHearts(), t.damageHearts() * 0.65f, skill.maxTargets());
                WaterVfx.impact(player.getServerWorld(), skill, target, dir);
            }
        }
        flow(player, skill, skill.tier() >= 5 ? 8 : 4);
    }

    private static void projectile(ServerPlayerEntity p, ArcanaSkill s, Vec3d origin, Vec3d dir, SkillTuning t) {
        WaterVfx.cast(p.getServerWorld(), s, origin, dir);
        ArcanaServerState.sendVfx(p, s, "cast", origin, dir, 0.3f, 5);
        ArcanaServerState.scheduleProjectile(p, s, origin, dir, 0);
    }

    private static void dash(ServerPlayerEntity p, ArcanaSkill s, Vec3d move, SkillTuning t) {
        Vec3d dir = move.lengthSquared() > 0.01 ? move.normalize() : FireSkillSupport.horizontalFacing(p);
        FireSkillSupport.DashResult dash = FireSkillSupport.dash(p, t.castRange(), dir);
        Set<UUID> hits = FireSkillSupport.contactAlongDash(p, s, dash, t.damageHearts(), 0.9);
        ArcanaServerState.spawnDashTrail(p, s, dash, t.damageHearts(), 0.9, 18, hits);
        FireSkillSupport.applyDash(p, dash);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 40, 0, false, false, true));
        ArcanaServerState.sendVfx(p, s, "dash_start", dash.start(), dir, 1.1f, 12);
        ArcanaServerState.sendVfx(p, s, "dash_end", dash.end(), dir, 1.5f, 18);
    }

    private static void whip(ServerPlayerEntity p, ArcanaSkill s, Vec3d origin, Vec3d dir, SkillTuning t) {
        for (LivingEntity e : FireSkillSupport.inCone(p, origin, dir, t.castRange(), t.width(), s.maxTargets())) {
            FireSkillEngine.applyHit(p, s, e, t.damageHearts(), false);
            pull(e, p.getPos(), 0.35);
            soaked(e, 50);
        }
        ArcanaServerState.sendVfx(p, s, "impact", origin.add(dir.multiply(3)), dir, t.radius(), 16);
    }

    private static void purify(ServerPlayerEntity p, ArcanaSkill s, SkillTuning t) {
        ArcanaServerState.purgeHarmfulEffects(p);
        for (LivingEntity e : FireSkillSupport.inRadius(p, p.getPos(), t.radius(), s.maxTargets())) {
            ArcanaServerState.purgeHarmfulEffects(e instanceof ServerPlayerEntity sp ? sp : p);
            e.heal(2.0f);
        }
        ArcanaServerState.sendVfx(p, s, "cast", p.getPos(), p.getRotationVec(1), t.radius(), 100, p.getId());
    }

    private static void crescent(ServerPlayerEntity p, ArcanaSkill s, Vec3d origin, Vec3d dir, SkillTuning t) {
        for (LivingEntity e : FireSkillSupport.alongLine(p, origin, dir, t.projectileRange(), t.width(), s.maxTargets())) {
            FireSkillEngine.applyHit(p, s, e, t.damageHearts(), false);
            soaked(e, 60);
        }
        ArcanaServerState.sendVfx(p, s, "projectile_spawn", origin, dir, t.width(), 8);
    }

    private static void mirror(ServerPlayerEntity p, ArcanaSkill s, SkillTuning t) {
        ArcanaServerState.activateGuard(p, s, 120, 0.35f, t.damageHearts(), 8);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120, 1, false, false, true));
        ArcanaServerState.sendVfx(p, s, "cast", p.getPos(), p.getRotationVec(1), 2.2f, 120, p.getId());
    }

    private static void geyser(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        FireSkillSupport.aoeFalloff(p, s, c, t.radius(), t.damageHearts(), t.damageHearts() * 0.65f, s.maxTargets());
        for (LivingEntity e : FireSkillSupport.inRadius(p, c, t.radius(), s.maxTargets())) {
            e.addVelocity(0, 0.85, 0); e.velocityModified = true; soaked(e, 80);
        }
        WaterVfx.impact(p.getServerWorld(), s, c, p.getRotationVec(1));
        ArcanaServerState.sendVfx(p, s, "impact", c, p.getRotationVec(1), t.radius(), 24);
    }

    private static void conePush(ServerPlayerEntity p, ArcanaSkill s, Vec3d origin, Vec3d dir, SkillTuning t) {
        for (LivingEntity e : FireSkillSupport.inCone(p, origin, dir, t.castRange(), t.width(), s.maxTargets())) {
            FireSkillEngine.applyHit(p, s, e, t.damageHearts(), false);
            push(e, dir, 0.8); soaked(e, 70);
        }
        ArcanaServerState.sendVfx(p, s, "impact", origin.add(dir.multiply(3)), dir, t.width(), 18);
    }

    private static void zone(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t, int pulses, int interval) {
        ArcanaServerState.startTickZone(p, s, c, p.getRotationVec(1), t, pulses, interval, 0.35f);
    }

    private static void snare(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        for (LivingEntity e : FireSkillSupport.inRadius(p, c, Math.max(1.2f, t.radius()), 1)) {
            FireSkillEngine.applyHit(p, s, e, t.damageHearts(), false);
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 4, false, false, true));
            soaked(e, 120);
        }
        ArcanaServerState.sendVfx(p, s, "impact", c, p.getRotationVec(1), t.radius(), 30);
    }

    private static void liquidArmor(ServerPlayerEntity p, ArcanaSkill s, SkillTuning t) {
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 240, 1, false, false, true));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 240, 0, false, false, true));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 240, 1, false, false, true));
        ArcanaServerState.sendVfx(p, s, "cast", p.getPos(), p.getRotationVec(1), 2.2f, 240, p.getId());
    }

    private static void dragon(ServerPlayerEntity p, ArcanaSkill s, Vec3d origin, Vec3d dir, SkillTuning t) {
        for (LivingEntity e : FireSkillSupport.alongLine(p, origin, dir, t.projectileRange(), t.width(), s.maxTargets())) {
            FireSkillEngine.applyHit(p, s, e, t.damageHearts(), false); push(e, dir, 0.55); soaked(e, 100);
        }
        ArcanaServerState.sendVfx(p, s, "projectile_spawn", origin, dir, t.width(), 16);
    }

    private static void cascade(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        ArcanaServerState.scheduleDelayedArea(p, s, c, p.getRotationVec(1), 20, t.damageHearts(), t.damageHearts() * 0.65f);
    }

    private static void vaporWall(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, Vec3d dir, SkillTuning t) {
        ArcanaServerState.placeFirewall(p, s, c, dir, t);
    }

    private static void afterimage(ServerPlayerEntity p, ArcanaSkill s, Vec3d move, SkillTuning t) {
        dash(p, s, move, t);
        ArcanaServerState.scheduleAfterimageBurst(p, s, p.getPos(), t);
    }

    private static void ring(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        ArcanaServerState.startRingZone(p, s, t, c, t.damageHearts() * 0.5f, 3, 20);
    }

    private static void overload(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        int spent = p.isCreative() ? 100 : ArcanaServerState.consumeWaterFlow(p, 100);
        float radius = t.radius() + spent * 0.035f;
        FireSkillSupport.aoeFalloff(p, s, c, radius, t.damageHearts() + spent * 0.04f,
                t.damageHearts() * 0.65f, s.maxTargets());
        ArcanaServerState.sendVfx(p, s, "impact", c, p.getRotationVec(1), radius, 32);
    }

    private static void sanctuary(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        ArcanaServerState.startTickZone(p, s, c, p.getRotationVec(1), t, 10, 20, 0);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 220, 1, false, false, true));
    }

    private static void maelstrom(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        ArcanaServerState.startTickZone(p, s, c, p.getRotationVec(1), t, 9, 20, 0.55f);
        for (LivingEntity e : FireSkillSupport.inRadius(p, c, t.radius(), s.maxTargets())) pull(e, c, 0.45);
    }

    private static void cataclysm(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, Vec3d dir, SkillTuning t) {
        for (LivingEntity e : FireSkillSupport.inCone(p, c, dir, t.castRange(), t.width(), s.maxTargets())) push(e, dir, 1.4);
        FireSkillSupport.aoeFalloff(p, s, c, t.radius(), t.damageHearts(), t.damageHearts() * 0.7f, s.maxTargets());
        ArcanaServerState.sendVfx(p, s, "impact", c, dir, t.radius(), 36);
    }

    private static void law(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, SkillTuning t) {
        ArcanaServerState.startTickZone(p, s, c, p.getRotationVec(1), t, 12, 20, 0.4f);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 260, 0, false, false, true));
        ArcanaServerState.sendVfx(p, s, "cast", c, p.getRotationVec(1), t.radius(), 240);
    }

    public static void projectileHit(ServerPlayerEntity p, ArcanaSkill s, LivingEntity target) {
        SkillTuning t = SkillRegistry.tuning(s);
        FireSkillEngine.applyHit(p, s, target, t.damageHearts(), "water_projectile_pierce".equals(s.behaviorKey()));
        soaked(target, 60);
        if ("water_projectile_splash".equals(s.behaviorKey())) {
            Vec3d c = target.getPos();
            FireSkillSupport.aoeFalloff(p, s, c, t.radius(), t.damageHearts() * 0.7f, t.damageHearts() * 0.35f, s.maxTargets());
        }
        target.extinguish();
        WaterVfx.impact(p.getServerWorld(), s, target.getPos().add(0, target.getHeight() * 0.5, 0), p.getRotationVec(1));
    }

    public static void tickZonePulse(ServerPlayerEntity p, ArcanaSkill s, Vec3d c, float damage) {
        SkillTuning t = SkillRegistry.tuning(s);
        if ("water_ocean_heart".equals(s.behaviorKey()) || "water_law_primordial_sea".equals(s.behaviorKey())) {
            p.heal(1.5f);
        }
        FireSkillSupport.aoeFalloff(p, s, c, t.radius(), damage, damage * 0.75f, s.maxTargets());
        for (LivingEntity e : FireSkillSupport.inRadius(p, c, t.radius(), s.maxTargets())) soaked(e, 30);
        WaterVfx.active(p.getServerWorld(), s, c, p.getRotationVec(1));
        ArcanaServerState.sendVfx(p, s, "active", c, p.getRotationVec(1), t.radius(), 8);
    }

    public static void counterBurst(ServerPlayerEntity p, ArcanaSkill s, Vec3d c) {
        SkillTuning t = SkillRegistry.tuning(s);
        FireSkillSupport.aoeFalloff(p, s, c, t.radius(), t.damageHearts(), t.damageHearts() * 0.7f, s.maxTargets());
        for (LivingEntity e : FireSkillSupport.inRadius(p, c, t.radius(), s.maxTargets())) push(e, e.getPos().subtract(c), 0.8);
        ArcanaServerState.sendVfx(p, s, "impact", c, p.getRotationVec(1), t.radius(), 20);
    }

    private static void flow(ServerPlayerEntity p, ArcanaSkill s, int amount) { ArcanaServerState.addWaterFlow(p, amount); }
    private static void soaked(LivingEntity e, int ticks) {
        e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, 0, false, false, true));
        e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ticks, 0, false, false, true));
    }
    private static void push(LivingEntity e, Vec3d dir, double amount) { Vec3d d = dir.normalize().multiply(amount); e.addVelocity(d.x, 0.08, d.z); e.velocityModified = true; }
    private static void pull(LivingEntity e, Vec3d center, double amount) { Vec3d d = center.subtract(e.getPos()); if (d.lengthSquared() > 0.01) { d = d.normalize().multiply(amount); e.addVelocity(d.x, 0.05, d.z); e.velocityModified = true; } }
}
