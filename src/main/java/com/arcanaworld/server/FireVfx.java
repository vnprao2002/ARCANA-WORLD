package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/**
 * Server-side accent layer: vanilla sounds plus a <i>small</i> number of vanilla particles.
 *
 * <p>The visual identity of every Fire skill lives in the client renderer
 * ({@code FireClientVfxRenderer}) which draws the pixel-art atlas. This class only adds
 * vanilla-compatible accents so effects still "feel" like Minecraft, and it deliberately keeps
 * the number of {@code spawnParticles} calls per event at one or two (each call is a packet).</p>
 */
public final class FireVfx {
    private FireVfx() {
    }

    public static void cast(ServerWorld world, ArcanaSkill skill, Vec3d origin, Vec3d direction) {
        if (skill != null && skill.isWater()) {
            WaterVfx.cast(world, skill, origin, direction);
            return;
        }
        String profile = SkillRegistry.tuning(skill).vfxProfile();
        switch (profile) {
            case "fire_bolt", "ember_volley", "molten_core" -> sound(world, origin, SoundEvents.ENTITY_BLAZE_SHOOT, 0.7f, 1.1f);
            case "ember_needle" -> sound(world, origin, SoundEvents.ENTITY_BLAZE_SHOOT, 0.6f, 1.7f);
            case "ember_step", "blazing_afterimage" -> sound(world, origin, SoundEvents.ITEM_FIRECHARGE_USE, 0.6f, 1.4f);
            case "flame_breath" -> sound(world, origin, SoundEvents.ENTITY_BLAZE_BURN, 0.9f, 0.8f);
            case "flame_guard", "inferno_mantle", "thermal_edge" -> sound(world, origin, SoundEvents.ITEM_FIRECHARGE_USE, 0.7f, 0.7f);
            case "flame_serpent" -> sound(world, origin, SoundEvents.ENTITY_ENDER_DRAGON_SHOOT, 0.6f, 1.3f);
            case "firewall", "flame_domain", "infernal_ring", "infernal_prison", "ember_snare" ->
                    sound(world, origin, SoundEvents.ITEM_FIRECHARGE_USE, 0.8f, 0.6f);
            case "falling_ember", "final_ember", "solar_core", "law_of_flame" ->
                    sound(world, origin, SoundEvents.ENTITY_BLAZE_AMBIENT, 1.0f, 0.5f);
            default -> sound(world, origin, SoundEvents.ITEM_FIRECHARGE_USE, 0.5f, 1.0f);
        }
    }

    /** Projectile travel accents are rendered client-side; no per-tick server particles. */
    public static void travel(ServerWorld world, ArcanaSkill skill, Vec3d origin, Vec3d direction) {
        if (skill != null && skill.isWater()) {
            WaterVfx.travel(world, skill, origin, direction);
        }
    }

    public static void impact(ServerWorld world, ArcanaSkill skill, Vec3d center) {
        impact(world, skill, center, new Vec3d(1, 0, 0));
    }

    public static void impact(ServerWorld world, ArcanaSkill skill, Vec3d center, Vec3d direction) {
        if (!skill.isFire()) {
            if (skill.isWater()) {
                WaterVfx.impact(world, skill, center, direction);
            } else {
                sound(world, center, SoundEvents.BLOCK_STONE_BREAK, 0.8f, 0.7f);
                puff(world, center, ParticleTypes.POOF, 10, 0.6);
            }
            return;
        }
        SkillTuning tuning = SkillRegistry.tuning(skill);
        double r = Math.max(0.6, Math.min(6.0, tuning.radius()));
        String profile = tuning.vfxProfile();
        switch (profile) {
            case "falling_ember" -> {
                sound(world, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.6f, 0.7f);
                sound(world, center, SoundEvents.BLOCK_BASALT_BREAK, 1.2f, 0.8f);
                puff(world, center, ParticleTypes.EXPLOSION, 1, 0.1);
                puff(world, center, ParticleTypes.LAVA, 14, r * 0.45);
                puff(world, center.add(0, 0.5, 0), ParticleTypes.CAMPFIRE_COSY_SMOKE, 12, r * 0.5);
            }
            case "final_ember" -> {
                sound(world, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 2.0f, 0.5f);
                sound(world, center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.4f, 0.6f);
                puff(world, center, ParticleTypes.EXPLOSION_EMITTER, 1, 0.1);
                puff(world, center, ParticleTypes.LAVA, 20, r * 0.6);
                puff(world, center.add(0, 1.2, 0), ParticleTypes.LARGE_SMOKE, 24, r * 0.6);
            }
            case "solar_core" -> {
                sound(world, center, SoundEvents.ITEM_FIRECHARGE_USE, 1.6f, 0.6f);
                sound(world, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.2f, 0.9f);
                puff(world, center, ParticleTypes.FLASH, 1, 0.1);
                puff(world, center, ParticleTypes.FLAME, 25, r * 0.5);
                puff(world, center, ParticleTypes.LAVA, 12, r * 0.4);
            }
            case "law_of_flame" -> {
                sound(world, center, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.5f, 0.7f);
                sound(world, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.5f, 0.75f);
                puff(world, center, ParticleTypes.EXPLOSION_EMITTER, 1, 0.1);
                puff(world, center, ParticleTypes.FLAME, 30, r * 0.6);
                puff(world, center.add(0, 0.8, 0), ParticleTypes.CAMPFIRE_COSY_SMOKE, 16, r * 0.5);
            }
            case "inferno_impact" -> {
                sound(world, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.4f, 0.8f);
                sound(world, center, SoundEvents.BLOCK_LAVA_EXTINGUISH, 1.1f, 1.2f);
                puff(world, center, ParticleTypes.EXPLOSION, 1, 0.1);
                puff(world, center, ParticleTypes.LAVA, 16, r * 0.5);
                puff(world, center.add(0, 0.6, 0), ParticleTypes.LARGE_SMOKE, 12, r * 0.4);
            }
            case "flame_serpent" -> {
                sound(world, center, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.3f);
                sound(world, center, SoundEvents.ITEM_FIRECHARGE_USE, 1.2f, 0.9f);
                puff(world, center, ParticleTypes.FLAME, 18, 1.2);
                puff(world, center, ParticleTypes.LAVA, 8, 0.8);
                puff(world, center.add(0, 0.4, 0), ParticleTypes.SMOKE, 10, 1.0);
            }
            case "blazing_burst", "thermal_overload" -> {
                sound(world, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.2f, 1.1f);
                puff(world, center, ParticleTypes.EXPLOSION, 1, 0.1);
                puff(world, center, ParticleTypes.FLAME, 16, r * 0.4);
                puff(world, center.add(0, 0.4, 0), ParticleTypes.SMOKE, 10, r * 0.4);
            }
            case "cinder_reversal" -> {
                sound(world, center, SoundEvents.ITEM_SHIELD_BLOCK, 1.2f, 1.4f);
                sound(world, center, SoundEvents.ITEM_FIRECHARGE_USE, 1.1f, 1.0f);
                puff(world, center, ParticleTypes.CRIT, 14, 0.8);
                puff(world, center, ParticleTypes.FLAME, 12, 1.0);
            }
            case "ember_needle" -> {
                sound(world, center, SoundEvents.BLOCK_FIRE_EXTINGUISH, 0.8f, 1.8f);
                sound(world, center, SoundEvents.ENTITY_ARROW_HIT, 0.8f, 1.4f);
                puff(world, center, ParticleTypes.CRIT, 8, 0.3);
                puff(world, center, ParticleTypes.FLAME, 6, 0.25);
            }
            case "fire_bolt", "ember_volley" -> {
                sound(world, center, SoundEvents.ENTITY_BLAZE_HURT, 0.7f, 1.3f);
                puff(world, center, ParticleTypes.FLAME, 8, 0.4);
                puff(world, center, ParticleTypes.SMOKE, 6, 0.3);
            }
            case "molten_core" -> {
                sound(world, center, SoundEvents.BLOCK_LAVA_POP, 1.2f, 0.8f);
                sound(world, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.1f, 1.0f);
                puff(world, center, ParticleTypes.LAVA, 12, 1.0);
                puff(world, center, ParticleTypes.LARGE_SMOKE, 8, 0.8);
            }
            case "firewall" -> {
                sound(world, center, SoundEvents.BLOCK_FIRE_AMBIENT, 1.2f, 0.9f);
                puff(world, center, ParticleTypes.LAVA, 8, 0.8);
                puff(world, center.add(0, 0.5, 0), ParticleTypes.CAMPFIRE_COSY_SMOKE, 8, 0.8);
            }
            case "ember_snare", "infernal_ring", "infernal_prison" -> {
                sound(world, center, SoundEvents.BLOCK_CHAIN_FALL, 1.0f, 1.2f);
                sound(world, center, SoundEvents.ITEM_FIRECHARGE_USE, 1.0f, 0.8f);
                puff(world, center, ParticleTypes.FLAME, 16, r * 0.5);
                puff(world, center.add(0, 0.4, 0), ParticleTypes.CAMPFIRE_COSY_SMOKE, 10, r * 0.4);
            }
            default -> {
                sound(world, center, SoundEvents.ENTITY_BLAZE_HURT, 0.6f, 1.4f);
                puff(world, center, ParticleTypes.FLAME, 6, 0.4);
                puff(world, center, ParticleTypes.SMOKE, 6, 0.3);
            }
        }
    }

    public static void active(ServerWorld world, ArcanaSkill skill, Vec3d center) {
    }

    public static void active(ServerWorld world, ArcanaSkill skill, Vec3d center, Vec3d direction) {
    }

    public static void telegraph(ServerWorld world, Vec3d center, double radius) {
        sound(world, center, SoundEvents.BLOCK_BEACON_ACTIVATE, 0.5f, 1.6f);
    }

    public static void mark(ServerWorld world, Vec3d center, ParticleEffect particle) {
        puff(world, center.add(0, 1.0, 0), particle, 3, 0.2);
    }

    public static void afterimage(ServerWorld world, Vec3d origin, Vec3d direction) {
    }

    public static void matrix(ServerWorld world, Vec3d center, double radius) {
        sound(world, center, SoundEvents.BLOCK_BEACON_POWER_SELECT, 1.0f, 0.6f);
    }

    public static void sound(ServerWorld world, Vec3d pos, SoundEvent event, float volume, float pitch) {
        world.playSound(null, pos.x, pos.y, pos.z, event, SoundCategory.PLAYERS, volume, pitch);
    }

    private static void puff(ServerWorld world, Vec3d c, ParticleEffect particle, int count, double spread) {
        world.spawnParticles(particle, c.x, c.y, c.z, count, spread, spread * 0.5, spread, 0.02);
    }
}
