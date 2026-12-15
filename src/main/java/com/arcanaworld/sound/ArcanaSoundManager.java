package com.arcanaworld.sound;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;

/**
 * Server-side 4-stage audio dispatcher with subtle pitch randomization (0.92..1.08)
 * to prevent repetitive audio fatigue across rapid casts.
 */
public final class ArcanaSoundManager {

    private ArcanaSoundManager() {}

    public static void playStage(ServerWorld world, Vec3d pos, String school,
                                 ArcanaSoundEvents.SoundStage stage, float volume) {
        if (world == null || pos == null || school == null || stage == null) {
            return;
        }
        SoundEvent event = ArcanaSoundEvents.forSkillStage(school, stage);
        if (event == null) {
            return;
        }
        float pitch = 0.92f + world.random.nextFloat() * 0.16f;
        world.playSound(null, pos.x, pos.y, pos.z, event, SoundCategory.PLAYERS, volume, pitch);
    }

    public static void playBossTelegraph(ServerWorld world, Vec3d pos, float volume) {
        if (world == null || pos == null) {
            return;
        }
        float pitch = 0.94f + world.random.nextFloat() * 0.12f;
        world.playSound(null, pos.x, pos.y, pos.z, ArcanaSoundEvents.BOSS_TELEGRAPH_WARN,
                SoundCategory.HOSTILE, volume, pitch);
    }

    public static void playBossImpact(ServerWorld world, Vec3d pos, float volume) {
        if (world == null || pos == null) {
            return;
        }
        float pitch = 0.90f + world.random.nextFloat() * 0.14f;
        world.playSound(null, pos.x, pos.y, pos.z, ArcanaSoundEvents.BOSS_HEAVY_IMPACT,
                SoundCategory.HOSTILE, volume, pitch);
    }

    public static void playUiFeedback(ServerPlayerEntity player, SoundEvent event, float volume, float pitch) {
        if (player == null || event == null) {
            return;
        }
        player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                event, SoundCategory.PLAYERS, volume, pitch);
    }
}
