package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/** Small server-side water accents; the layered meshes are rendered client-side. */
public final class WaterVfx {
    private WaterVfx() {}

    public static void cast(ServerWorld world, ArcanaSkill skill, Vec3d origin, Vec3d direction) {
        world.playSound(null, origin.x, origin.y, origin.z, SoundEvents.ENTITY_PLAYER_SPLASH,
                SoundCategory.PLAYERS, 0.7f, 1.15f);
        world.spawnParticles(ParticleTypes.BUBBLE, origin.x, origin.y + 0.4, origin.z,
                8, 0.25, 0.35, 0.25, 0.04);
    }

    public static void travel(ServerWorld world, ArcanaSkill skill, Vec3d position, Vec3d direction) {
        world.spawnParticles(ParticleTypes.FALLING_WATER, position.x, position.y, position.z,
                2, 0.08, 0.08, 0.08, 0.01);
    }

    public static void impact(ServerWorld world, ArcanaSkill skill, Vec3d center, Vec3d direction) {
        float r = Math.max(0.7f, Math.min(12.0f, SkillRegistry.tuning(skill).radius()));
        world.playSound(null, center.x, center.y, center.z, SoundEvents.ENTITY_GENERIC_SPLASH,
                SoundCategory.PLAYERS, 1.0f, skill.tier() >= 5 ? 0.72f : 1.1f);
        world.spawnParticles(ParticleTypes.SPLASH, center.x, center.y + 0.15, center.z,
                24, r * 0.35, 0.35, r * 0.35, 0.12);
        world.spawnParticles(ParticleTypes.BUBBLE, center.x, center.y + 0.5, center.z,
                14, r * 0.25, r * 0.35, r * 0.25, 0.04);
    }

    public static void active(ServerWorld world, ArcanaSkill skill, Vec3d center, Vec3d direction) {
        float r = Math.max(1.0f, Math.min(12.0f, SkillRegistry.tuning(skill).radius()));
        world.spawnParticles(ParticleTypes.BUBBLE_COLUMN_UP, center.x, center.y + 0.1, center.z,
                Math.max(4, Math.round(r * 2)), r * 0.35, 0.05, r * 0.35, 0.015);
    }
}
