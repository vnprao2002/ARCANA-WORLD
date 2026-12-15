package com.arcanaworld.mana;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks player combat state per Section 4.2 & IMP-014.
 *
 * Rules:
 * - Combat timer is 160 ticks (8.0 seconds).
 * - Direct damage dealt or received enters or refreshes COMBAT.
 * - Environmental damage (fall, drown, starvation, cactus, campfire, dryout)
 *   does NOT trigger combat and does NOT refresh combat timer.
 * - Boss Arena sessions enforce ALWAYS COMBAT.
 */
public final class CombatStateTracker {

    public static final int COMBAT_DURATION_TICKS = 160; // 8.0s at 20 TPS

    private static final Map<UUID, Long> LAST_COMBAT_TICKS = new ConcurrentHashMap<>();

    private CombatStateTracker() {
    }

    public static void tagCombat(ServerPlayerEntity player) {
        if (player != null && player.getServerWorld() != null) {
            tagCombat(player.getUuid(), player.getServerWorld().getTime());
        }
    }

    public static void tagCombat(UUID playerUuid, long currentTick) {
        if (playerUuid != null) {
            LAST_COMBAT_TICKS.put(playerUuid, currentTick);
        }
    }

    public static boolean isInCombat(ServerPlayerEntity player) {
        if (player == null || player.getServerWorld() == null) {
            return false;
        }
        return isInCombat(player.getUuid(), player.getServerWorld().getTime());
    }

    public static boolean isInCombat(UUID playerUuid, long currentTick) {
        if (playerUuid == null) {
            return false;
        }
        long lastTick = LAST_COMBAT_TICKS.getOrDefault(playerUuid, -1L);
        if (lastTick < 0) {
            return false;
        }
        return (currentTick - lastTick) < COMBAT_DURATION_TICKS;
    }

    public static int getCombatTicksRemaining(UUID playerUuid, long currentTick) {
        if (playerUuid == null) {
            return 0;
        }
        long lastTick = LAST_COMBAT_TICKS.getOrDefault(playerUuid, -1L);
        if (lastTick < 0) {
            return 0;
        }
        long elapsed = currentTick - lastTick;
        return (int) Math.max(0, COMBAT_DURATION_TICKS - elapsed);
    }

    public static void clear(UUID playerUuid) {
        if (playerUuid != null) {
            LAST_COMBAT_TICKS.remove(playerUuid);
        }
    }

    public static void clearAll() {
        LAST_COMBAT_TICKS.clear();
    }

    /**
     * Determines whether incoming or outgoing damage source is pure environmental damage.
     * Environmental damage does not refresh the 8.0s combat timer.
     */
    public static boolean isPureEnvironmentalDamage(DamageSource source) {
        if (source == null) {
            return true;
        }
        return source.isOf(DamageTypes.FALL)
                || source.isOf(DamageTypes.DROWN)
                || source.isOf(DamageTypes.STARVE)
                || source.isOf(DamageTypes.CACTUS)
                || source.isOf(DamageTypes.CAMPFIRE)
                || source.isOf(DamageTypes.DRY_OUT)
                || source.isOf(DamageTypes.SWEET_BERRY_BUSH)
                || source.isOf(DamageTypes.FREEZE)
                || source.isOf(DamageTypes.IN_WALL);
    }
}
