package com.arcanaworld.server;

import com.arcanaworld.combat.GlobalCombatCapValidator;
import com.arcanaworld.entity.ArcanaBossEntity;
import com.arcanaworld.magic.ElementalReactionManager;
import com.arcanaworld.registry.ArcanaStatusEffects;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import com.arcanaworld.sound.ArcanaSoundEvents;
import com.arcanaworld.sound.ArcanaSoundManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;

/**
 * Server-Authoritative Execution Engine for all 17 Canonical Magic Schools
 * (68 Skills: 51 Normal + 17 Cinematic Ultimates per 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md).
 *
 * Enforces:
 * - MaxTargetsPerAoEScan <= 16 (sorted by proximity to impact center)
 * - Boss Diminishing CC via GlobalCombatCapValidator
 * - Canonical Elemental Reactions via ElementalReactionManager
 * - Single lightweight VFX packet dispatch per cast
 */
public final class ArcanaUniversalSkillEngine {

    private ArcanaUniversalSkillEngine() {}

    public static void execute(ServerPlayerEntity player, ArcanaSkill skill, CastTargetContext ctx) {
        if (player == null || skill == null || ctx == null) {
            return;
        }
        ServerWorld world = player.getServerWorld();
        SkillTuning tuning = SkillRegistry.tuning(skill);
        String school = skill.schoolId().getPath();
        String path = skill.id().getPath();
        boolean isUlt = skill.tier() >= 6 || skill.category().startsWith("ultimate");
        Vec3d origin = player.getEyePos();
        Vec3d look = ctx.lookDirection().normalize();
        Vec3d targetPos = ctx.confirmedTarget() != null ? ctx.confirmedTarget() : origin.add(look.multiply(Math.min(14.0, tuning.castRange())));
        int maxTargets = Math.min(16, Math.max(1, skill.maxTargets()));
        double radius = Math.max(1.5, tuning.radius());
        float damage = Math.max(0.0f, tuning.damageHearts());
        DamageSource dmgSource = player.getDamageSources().magic();

        // 1. Mobility & Self-Utility Skills
        if ("wind_slipstream_dash".equals(path) || "lightning_flash_step".equals(path)) {
            double dist = "lightning_flash_step".equals(path) ? 10.0 : 8.5;
            Vec3d dest = origin.add(look.multiply(dist));
            player.requestTeleport(dest.x, Math.max(world.getBottomY() + 2, dest.y), dest.z);
            player.fallDistance = 0.0f;
            ArcanaSoundManager.playStage(world, player.getPos(), school, ArcanaSoundEvents.SoundStage.CAST, 0.95f);
            ArcanaServerState.sendVfx(player, skill, "dash", dest, look, (float) radius, 20, player.getId());
            // Damage enemies passed along path
            applyAreaEffect(player, world, skill, school, path, dest, radius, damage, maxTargets, dmgSource, isUlt);
            return;
        }

        if ("light_purifying_bloom".equals(path)) {
            player.heal(6.0f);
            player.removeStatusEffect(ArcanaStatusEffects.BURN);
            player.removeStatusEffect(ArcanaStatusEffects.ACID_CORROSION);
            player.removeStatusEffect(ArcanaStatusEffects.BLEEDING);
            player.removeStatusEffect(ArcanaStatusEffects.CHILL);
            player.removeStatusEffect(ArcanaStatusEffects.ROOTED);
            ArcanaSoundManager.playStage(world, player.getPos(), school, ArcanaSoundEvents.SoundStage.CAST, 1.0f);
            ArcanaServerState.sendVfx(player, skill, "impact", player.getPos(), look, 6.0f, 30, player.getId());
            return;
        }

        if ("spatial_swap_matrix".equals(path)) {
            List<LivingEntity> candidates = findTargets(world, player, targetPos, 4.0, 1);
            if (!candidates.isEmpty()) {
                LivingEntity swapTarget = candidates.get(0);
                Vec3d oldPlayerPos = player.getPos();
                Vec3d oldTargetPos = swapTarget.getPos();
                player.requestTeleport(oldTargetPos.x, oldTargetPos.y, oldTargetPos.z);
                swapTarget.requestTeleport(oldPlayerPos.x, oldPlayerPos.y, oldPlayerPos.z);
                swapTarget.damage(dmgSource, damage);
            }
            ArcanaSoundManager.playStage(world, player.getPos(), school, ArcanaSoundEvents.SoundStage.CAST, 1.0f);
            ArcanaServerState.sendVfx(player, skill, "impact", targetPos, look, 3.0f, 24, -1);
            return;
        }

        // 2. Dispatch Single Lightweight Cinematic VFX Packet (Tier 1 Ult vs Tier 2 Normal)
        String stage = isUlt ? "ultimate" : "impact";
        int vfxDuration = isUlt ? 70 : 22;
        ArcanaServerState.sendVfx(player, skill, stage, targetPos, look, (float) radius, vfxDuration, -1);

        // Play thematic 4-stage school audio (cast at player + impact at target center)
        ArcanaSoundManager.playStage(world, player.getPos(), school, ArcanaSoundEvents.SoundStage.CAST, isUlt ? 1.25f : 0.95f);
        ArcanaSoundManager.playStage(world, targetPos, school, ArcanaSoundEvents.SoundStage.IMPACT, isUlt ? 1.35f : 1.0f);

        // 3. Apply Self Buffs / Heals for Ultimates
        if ("plant_primeval_grove".equals(path)) {
            player.heal(player.getMaxHealth() * 0.20f);
        } else if ("light_divine_retribution".equals(path)) {
            player.heal(6.0f);
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 1));
        } else if ("blood_crimson_dragon".equals(path)) {
            player.heal(6.0f);
        } else if ("metal_colossus_aegis".equals(path)) {
            player.setAbsorptionAmount(Math.max(player.getAbsorptionAmount(), player.getMaxHealth() * 0.15f));
        } else if ("sound_barrier_wall".equals(path)) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 1));
        }

        // 4. Execute Damage, Status Effects, Pull/Push, and Elemental Reactions
        applyAreaEffect(player, world, skill, school, path, targetPos, radius, damage, maxTargets, dmgSource, isUlt);
    }

    private static void applyAreaEffect(ServerPlayerEntity player, ServerWorld world, ArcanaSkill skill,
                                        String school, String path, Vec3d center, double radius,
                                        float baseDamage, int maxTargets, DamageSource dmgSource, boolean isUlt) {
        List<LivingEntity> targets = findTargets(world, player, center, radius, maxTargets);
        long now = world.getTime();

        for (LivingEntity target : targets) {
            // Apply Damage
            if (baseDamage > 0.0f) {
                target.damage(dmgSource, baseDamage);
            }

            // Plant Skill 1 Sustain on real hostile target
            if ("plant_thorn_dart".equals(path)) {
                player.heal(1.0f);
            }

            // Boss Diminishing CC Factor
            float ccFactor = (target instanceof ArcanaBossEntity)
                    ? GlobalCombatCapValidator.evaluateBossCcFactor(target.getUuid(), now)
                    : 1.0f;

            // School-specific Status Effects & Physics
            switch (school) {
                case "fire" -> {
                    target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.BURN,
                            isUlt ? 120 : 60, isUlt ? 1 : 0));
                    if ("fire_thermal_vortex".equals(path)) {
                        Vec3d pull = center.subtract(target.getPos()).normalize().multiply(0.35);
                        target.addVelocity(pull.x, 0.05, pull.z);
                        target.velocityModified = true;
                    }
                }
                case "water" -> {
                    target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.WET,
                            isUlt ? 80 : 60, 0));
                    if ("water_bubble_prison".equals(path) && ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,
                                (int) (50 * ccFactor), 4));
                    } else if ("water_tidal_wave".equals(path)) {
                        Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(1.0);
                        target.addVelocity(push.x, 0.25, push.z);
                        target.velocityModified = true;
                    } else if (isUlt) {
                        Vec3d pull = center.subtract(target.getPos()).normalize().multiply(0.55);
                        target.addVelocity(pull.x, 0.1, pull.z);
                        target.velocityModified = true;
                    }
                }
                case "earth" -> {
                    if ("earth_spike_line".equals(path) || isUlt) {
                        target.addVelocity(0, 0.55 * ccFactor, 0);
                        target.velocityModified = true;
                    }
                    if (isUlt && ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, (int) (40 * ccFactor), 4));
                    }
                }
                case "wind" -> {
                    if ("wind_pulse".equals(path) || "wind_razor_blade".equals(path)) {
                        Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(0.5);
                        target.addVelocity(push.x, 0.15, push.z);
                        target.velocityModified = true;
                    } else if (isUlt) {
                        Vec3d pull = center.subtract(target.getPos()).normalize().multiply(0.45);
                        target.addVelocity(pull.x, 0.1, pull.z);
                        target.velocityModified = true;
                    }
                }
                case "plant" -> {
                    if (("plant_grasping_roots".equals(path) || isUlt) && ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ROOTED, (int) (44 * ccFactor), 0));
                    }
                }
                case "lightning" -> {
                    if (ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ELECTROCUTED, isUlt ? (int) (36 * ccFactor) : 12, 0));
                    }
                }
                case "ice" -> {
                    if (isUlt || "ice_blizzard_nova".equals(path)) {
                        if (ccFactor > 0) {
                            target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.FREEZE, (int) ((isUlt ? 40 : 24) * ccFactor), 0));
                        }
                    } else {
                        target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.CHILL, 40, 0));
                    }
                }
                case "metal" -> {
                    if ("metal_magnetic_grasp".equals(path)) {
                        Vec3d pull = player.getPos().subtract(target.getPos()).normalize().multiply(0.6);
                        target.addVelocity(pull.x, 0.1, pull.z);
                        target.velocityModified = true;
                    } else if (isUlt) {
                        Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(0.9);
                        target.addVelocity(push.x, 0.25, push.z);
                        target.velocityModified = true;
                    }
                }
                case "poison" -> {
                    target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ACID_CORROSION, isUlt ? 100 : 60, isUlt ? 1 : 0));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, isUlt ? 100 : 60, 0));
                }
                case "light" -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 60, 0));
                    if ("light_solar_flare".equals(path) && ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, (int) (40 * ccFactor), 0));
                    }
                }
                case "shadow" -> {
                    if ("shadow_grave_grasp".equals(path) && ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ROOTED, (int) (40 * ccFactor), 0));
                    } else if (isUlt) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 70, 0));
                    }
                }
                case "sound" -> {
                    if ("sound_resonance_shatter".equals(path) || isUlt) {
                        target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ACID_CORROSION, 80, 0));
                    }
                }
                case "blood" -> {
                    target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.BLEEDING, isUlt ? 70 : 40, 0));
                }
                case "gravity" -> {
                    if ("gravity_pulse_blast".equals(path)) {
                        Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(1.1);
                        target.addVelocity(push.x, 0.25, push.z);
                        target.velocityModified = true;
                    } else if ("gravity_zero_field".equals(path) && ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, (int) (50 * ccFactor), 0));
                    } else if ("gravity_singularity_pull".equals(path)) {
                        Vec3d pull = center.subtract(target.getPos()).normalize().multiply(0.85);
                        target.addVelocity(pull.x, 0.15, pull.z);
                        target.velocityModified = true;
                    } else if (isUlt) {
                        // gravity_event_horizon: Grounded 2.5s + downward crush
                        target.addVelocity(0, -1.2, 0);
                        target.velocityModified = true;
                        if (ccFactor > 0) {
                            target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.GROUNDED, (int) (50 * ccFactor), 0));
                        }
                    }
                }
                case "spatial" -> {
                    if (isUlt) {
                        Vec3d pull = center.subtract(target.getPos()).normalize().multiply(0.6);
                        target.addVelocity(pull.x, 0.05, pull.z);
                        target.velocityModified = true;
                    }
                }
                case "chrono" -> {
                    if (ccFactor > 0) {
                        target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.TEMPORAL_SLOW, (int) ((isUlt ? 60 : 50) * ccFactor), isUlt ? 2 : 0));
                    }
                }
                case "chaos" -> {
                    target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ENTROPY_MARK, 60, 0));
                    if (isUlt) {
                        Vec3d pull = center.subtract(target.getPos()).normalize().multiply(0.8);
                        target.addVelocity(pull.x, 0.15, pull.z);
                        target.velocityModified = true;
                    }
                }
            }

            // Trigger Canonical Elemental Reactions (3.0s per-target ICD)
            ElementalReactionManager.evaluateAndApply(player, target, school, dmgSource);
        }
    }

    private static List<LivingEntity> findTargets(ServerWorld world, ServerPlayerEntity caster, Vec3d center, double radius, int maxTargets) {
        Box box = new Box(center.add(-radius, -radius, -radius), center.add(radius, radius, radius));
        List<LivingEntity> list = world.getEntitiesByClass(
                LivingEntity.class, box, e -> e != caster && e.isAlive() && !e.isSpectator()
        );
        list.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(center)));
        return list.size() > maxTargets ? list.subList(0, maxTargets) : list;
    }
}
