package com.arcanaworld.skill;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Immutable snapshot of the spatial parameters captured when a skill cast is confirmed.
 *
 * <ul>
 *   <li>{@code worldKey} – the dimension where the cast was initiated.</li>
 *   <li>{@code castOrigin} – the caster's foot position at the exact tick the cast was confirmed.</li>
 *   <li>{@code castEyeOrigin} – the caster's eye position at the exact tick the cast was confirmed.</li>
 *   <li>{@code confirmedTarget} – the locked world-space ground/area target position for ground-targeted spells.</li>
 *   <li>{@code lookDirection} – normalized look vector at confirmation.</li>
 *   <li>{@code moveDirection} – normalized horizontal movement / facing vector at confirmation.</li>
 * </ul>
 */
public record CastTargetContext(
        RegistryKey<World> worldKey,
        Vec3d castOrigin,
        Vec3d castEyeOrigin,
        Vec3d confirmedTarget,
        Vec3d lookDirection,
        Vec3d moveDirection
) {
    /**
     * Returns true if the skill's effect is intentionally attached to and follows the caster
     * (defensive shields, weapon buffs, counter stance).
     */
    public static boolean isPlayerFollowingSkill(ArcanaSkill skill) {
        if (skill == null) {
            return false;
        }
        return switch (skill.behaviorKey()) {
            case "fire_guard_reflect", "fire_weapon_buff", "fire_counter_burst",
                 "water_mirror_barrier", "water_counter_current", "water_liquid_mantle" -> true;
            default -> false;
        };
    }

    /**
     * Returns true if the skill targets a world-space ground location in front of the caster
     * that must be locked at cast confirmation and never dragged by subsequent player movement.
     */
    public static boolean isGroundTargetedSkill(ArcanaSkill skill) {
        if (skill == null) {
            return false;
        }
        return switch (skill.behaviorKey()) {
            case "fire_aoe_telegraph",
                 "fire_heat_burst",
                 "fire_heat_control_release",
                 "earth_projectile",
                 "fire_aoe_instant",
                 "fire_ring_tick",
                 "fire_delayed_ground_impact",
                 "fire_trap_area",
                 "fire_area_tick",
                 "fire_ring_tick_boss_scaled",
                 "fire_delayed_area_tick",
                 "fire_delayed_burst_heat_cost",
                 "fire_barrier_crossing",
                 "water_geyser_knockup", "water_whirlpool_zone", "water_snare_crush",
                 "water_domain_aura", "water_sky_cascade", "water_barrier_wall", "water_ring_pressure",
                 "water_flow_detonate", "water_ocean_heart", "water_maelstrom_cage", "water_cataclysm_tsunami",
                 "water_law_primordial_sea" -> true;
            default -> false;
        };
    }
}
