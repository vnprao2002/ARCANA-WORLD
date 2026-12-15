package com.arcanaworld.magic;

import com.arcanaworld.combat.GlobalCombatCapValidator;
import com.arcanaworld.registry.ArcanaStatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Authoritative Elemental Reaction Manager (TASK-P3-01, Section 6.1).
 *
 * Implements the 6 canonical elemental reactions:
 * 1. reaction_conductive_arc (wet + lightning)
 * 2. reaction_permafrost_snap (wet + ice)
 * 3. reaction_wildfire_bloom (rooted + fire)
 * 4. reaction_septic_hemorrhage (bleeding + poison)
 * 5. reaction_gravitational_slingshot (gravity acceleration)
 * 6. reaction_harmonic_shatter (sound + shield / freeze)
 *
 * Enforces per-target reaction ICD = 60 ticks (3.0 seconds).
 */
public final class ElementalReactionManager {

    public static final int REACTION_ICD_TICKS = 60; // 3.0s at 20 TPS

    public enum ReactionType {
        NONE,
        CONDUCTIVE_ARC,
        PERMAFROST_SNAP,
        WILDFIRE_BLOOM,
        SEPTIC_HEMORRHAGE,
        GRAVITATIONAL_SLINGSHOT,
        HARMONIC_SHATTER
    }

    private static final Map<UUID, Long> LAST_REACTION_TICKS = new ConcurrentHashMap<>();
    private static final java.util.Set<UUID> SLINGSHOT_BOOSTED_PROJECTILES = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private ElementalReactionManager() {
    }

    public static boolean canTriggerReaction(LivingEntity target, long currentTick) {
        if (target == null) {
            return false;
        }
        long lastTick = LAST_REACTION_TICKS.getOrDefault(target.getUuid(), -1L);
        return lastTick < 0 || (currentTick - lastTick) >= REACTION_ICD_TICKS;
    }

    public static void tagReaction(LivingEntity target, long currentTick) {
        if (target != null) {
            LAST_REACTION_TICKS.put(target.getUuid(), currentTick);
        }
    }

    /**
     * Evaluates incoming skill element against current target statuses and triggers elemental reactions.
     */
    public static ReactionType evaluateAndApply(ServerPlayerEntity attacker, LivingEntity target, String skillElement, DamageSource damageSource) {
        if (attacker == null || target == null || skillElement == null || target.getServer() == null) {
            return ReactionType.NONE;
        }

        long currentTick = attacker.getServerWorld().getTime();
        String element = skillElement.toLowerCase(java.util.Locale.ROOT);

        // Natural cancellations (no ICD consumed):
        // Fire skill on wet target: evaporates wet
        if ("fire".equals(element) && target.hasStatusEffect(ArcanaStatusEffects.WET)) {
            target.removeStatusEffect(ArcanaStatusEffects.WET);
            return ReactionType.NONE;
        }
        // Water skill on burning target: extinguishes burn
        if ("water".equals(element) && (target.hasStatusEffect(ArcanaStatusEffects.BURN) || target.isOnFire())) {
            target.removeStatusEffect(ArcanaStatusEffects.BURN);
            target.extinguish();
            return ReactionType.NONE;
        }

        // Check 3.0s ICD
        if (!canTriggerReaction(target, currentTick)) {
            return ReactionType.NONE;
        }

        // 1. reaction_conductive_arc: wet + lightning
        if ("lightning".equals(element) && target.hasStatusEffect(ArcanaStatusEffects.WET)) {
            tagReaction(target, currentTick);
            target.removeStatusEffect(ArcanaStatusEffects.WET);
            target.damage(damageSource, 4.0f);
            target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ELECTROCUTED, 8, 0)); // 0.4s micro-stun

            // Chain to up to 2 other enemies in 3.5m radius
            Box searchBox = target.getBoundingBox().expand(3.5);
            List<LivingEntity> nearby = attacker.getServerWorld().getEntitiesByClass(
                    LivingEntity.class, searchBox, e -> e != target && e != attacker && e.isAlive()
            );
            int chained = 0;
            for (LivingEntity chainTarget : nearby) {
                if (chained >= 2) break;
                chainTarget.damage(damageSource, 3.0f);
                chainTarget.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ELECTROCUTED, 8, 0));
                chained++;
            }
            return ReactionType.CONDUCTIVE_ARC;
        }

        // 2. reaction_permafrost_snap: wet + ice
        if ("ice".equals(element) && target.hasStatusEffect(ArcanaStatusEffects.WET)) {
            tagReaction(target, currentTick);
            target.removeStatusEffect(ArcanaStatusEffects.WET);
            target.removeStatusEffect(ArcanaStatusEffects.CHILL);
            target.damage(damageSource, 3.0f);

            // Boss check: Apply boss diminishing CC or convert to 35% slow
            float bossFactor = GlobalCombatCapValidator.evaluateBossCcFactor(target.getUuid(), currentTick);
            if (bossFactor > 0.0f) {
                int freezeDuration = (int) (24 * bossFactor); // 1.2s base
                target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.FREEZE, freezeDuration, 0));
            } else {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 1)); // 35% slow
            }
            return ReactionType.PERMAFROST_SNAP;
        }

        // 3. reaction_wildfire_bloom: rooted + fire (or plant on burning target)
        if (("fire".equals(element) && target.hasStatusEffect(ArcanaStatusEffects.ROOTED))
                || ("plant".equals(element) && (target.hasStatusEffect(ArcanaStatusEffects.BURN) || target.isOnFire()))) {
            tagReaction(target, currentTick);
            // 3.0m AoE explosion dealing 5.0 Fire Dmg to up to 5 targets
            Box aoe = target.getBoundingBox().expand(3.0);
            List<LivingEntity> aoeTargets = attacker.getServerWorld().getEntitiesByClass(
                    LivingEntity.class, aoe, e -> e != attacker && e.isAlive()
            );
            int hitCount = 0;
            for (LivingEntity t : aoeTargets) {
                if (hitCount >= 5) break;
                t.damage(damageSource, 5.0f);
                t.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.BURN, 60, 1)); // 2.0 Fire Dmg/s for 3.0s
                hitCount++;
            }
            // Shorten root by 0.5s (10 ticks)
            StatusEffectInstance existingRoot = target.getStatusEffect(ArcanaStatusEffects.ROOTED);
            if (existingRoot != null) {
                int remaining = existingRoot.getDuration() - 10;
                target.removeStatusEffect(ArcanaStatusEffects.ROOTED);
                if (remaining > 0) {
                    target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ROOTED, remaining, existingRoot.getAmplifier()));
                }
            }
            return ReactionType.WILDFIRE_BLOOM;
        }

        // 4. reaction_septic_hemorrhage: bleeding + poison (or acid_corrosion + blood)
        if (("poison".equals(element) && target.hasStatusEffect(ArcanaStatusEffects.BLEEDING))
                || ("blood".equals(element) && target.hasStatusEffect(ArcanaStatusEffects.ACID_CORROSION))) {
            tagReaction(target, currentTick);
            target.damage(damageSource, 4.5f);
            // Reduces healing by 25% (simulated via weakness / hunger or custom effect)
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0)); // 4.0s
            return ReactionType.SEPTIC_HEMORRHAGE;
        }

        // 6. reaction_harmonic_shatter: sound + shield (absorption) or freeze
        if ("sound".equals(element)) {
            boolean hasShield = target.getAbsorptionAmount() > 0.0f;
            boolean isFrozen = target.hasStatusEffect(ArcanaStatusEffects.FREEZE);

            if (hasShield || isFrozen) {
                tagReaction(target, currentTick);
                if (isFrozen) {
                    target.removeStatusEffect(ArcanaStatusEffects.FREEZE);
                    target.damage(damageSource, 5.5f);
                    target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ACID_CORROSION, 60, 0)); // -12% armor for 3.0s

                    // 2.5m mini AoE
                    Box shatterAoe = target.getBoundingBox().expand(2.5);
                    List<LivingEntity> aoeTargets = attacker.getServerWorld().getEntitiesByClass(
                            LivingEntity.class, shatterAoe, e -> e != target && e != attacker && e.isAlive()
                    );
                    for (LivingEntity t : aoeTargets) {
                        t.damage(damageSource, 3.0f);
                    }
                } else {
                    // +50% damage against absorption shield
                    float bonusShieldDmg = Math.min(target.getAbsorptionAmount(), 6.0f);
                    target.setAbsorptionAmount(Math.max(0.0f, target.getAbsorptionAmount() - bonusShieldDmg));
                    target.damage(damageSource, 4.0f);
                }
                return ReactionType.HARMONIC_SHATTER;
            }
        }

        return ReactionType.NONE;
    }

    /**
     * 5. reaction_gravitational_slingshot:
     * Accelerates projectile velocity by +25% and curves toward gravity center (max 1 boost per projectile).
     */
    public static Vec3d tryApplyGravitationalSlingshot(UUID projectileId, Vec3d currentVelocity, Vec3d projectilePos, Vec3d gravityCenter) {
        if (projectileId == null || currentVelocity == null || projectilePos == null || gravityCenter == null) {
            return currentVelocity;
        }
        if (!SLINGSHOT_BOOSTED_PROJECTILES.add(projectileId)) {
            return currentVelocity; // Already boosted once in lifetime
        }
        double speed = currentVelocity.length() * 1.25;
        Vec3d toCenter = gravityCenter.subtract(projectilePos);
        Vec3d baseDir = currentVelocity.lengthSquared() > 1e-6 ? currentVelocity.normalize() : new Vec3d(0, 0, 1);
        Vec3d steerDir = toCenter.lengthSquared() > 1e-6 ? baseDir.multiply(0.65).add(toCenter.normalize().multiply(0.35)).normalize() : baseDir;
        return steerDir.multiply(speed);
    }

    public static void clear(UUID targetUuid) {
        if (targetUuid != null) {
            LAST_REACTION_TICKS.remove(targetUuid);
            SLINGSHOT_BOOSTED_PROJECTILES.remove(targetUuid);
        }
    }

    public static void clearAll() {
        LAST_REACTION_TICKS.clear();
        SLINGSHOT_BOOSTED_PROJECTILES.clear();
    }
}
