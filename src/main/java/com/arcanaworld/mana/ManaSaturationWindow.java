package com.arcanaworld.mana;

import net.minecraft.nbt.NbtCompound;

/**
 * Tracks the 30.0s Saturation Window and 6.0s Group Cooldown for instant mana capsules (Item 155, IMP-014).
 *
 * Rules:
 * - Group Cooldown = 120 ticks (6.0s).
 * - Saturation Window = 600 ticks (30.0s).
 * - Stepped efficiency:
 *     Use 1: 100% (+60.0 / +69.0)
 *     Use 2: 100% (+60.0 / +69.0)
 *     Use 3: 50% (+30.0 / +34.5)
 *     Use 4: 50% (+30.0 / +34.5)
 *     Use 5+: 25% floor (+15.0 / +17.25)
 * - Window resets automatically after 600 ticks from first use.
 * - Reset on player death/respawn.
 * - Persisted across logout, relog, and dimension changes.
 */
public final class ManaSaturationWindow {

    public static final int WINDOW_DURATION_TICKS = 600; // 30.0s
    public static final int GROUP_COOLDOWN_TICKS = 120; // 6.0s
    public static final float BASE_CAPSULE_MANA = 60.0f;
    public static final float MASTER_APOTHECARY_MULTIPLIER = 1.15f;

    private static final String NBT_WINDOW_START = "ManaCapsuleWindowStart";
    private static final String NBT_USE_COUNT = "ManaCapsuleUseCount";
    private static final String NBT_LAST_USE = "ManaCapsuleLastUse";

    private long windowStartTick = 0;
    private int useCountInWindow = 0;
    private long lastUseTick = -GROUP_COOLDOWN_TICKS;

    public ManaSaturationWindow() {
    }

    public boolean canUse(long currentTick) {
        return (currentTick - lastUseTick) >= GROUP_COOLDOWN_TICKS;
    }

    public long getCooldownRemainingTicks(long currentTick) {
        long elapsed = currentTick - lastUseTick;
        return Math.max(0, GROUP_COOLDOWN_TICKS - elapsed);
    }

    public float getEfficiencyForNextUse(long currentTick) {
        int nextUseIndex = getEffectiveUseCount(currentTick) + 1;
        return getEfficiencyForCount(nextUseIndex);
    }

    public float useCapsule(long currentTick, boolean isMasterApothecary) {
        if (!canUse(currentTick)) {
            return 0.0f;
        }

        // Check if previous window expired
        if (windowStartTick <= 0 || (currentTick - windowStartTick) >= WINDOW_DURATION_TICKS) {
            windowStartTick = currentTick;
            useCountInWindow = 0;
        }

        useCountInWindow++;
        lastUseTick = currentTick;

        float efficiency = getEfficiencyForCount(useCountInWindow);
        float baseAmount = isMasterApothecary ? (BASE_CAPSULE_MANA * MASTER_APOTHECARY_MULTIPLIER) : BASE_CAPSULE_MANA;

        return baseAmount * efficiency;
    }

    public void resetOnDeath() {
        this.windowStartTick = 0;
        this.useCountInWindow = 0;
    }

    public int getUseCountInWindow() {
        return useCountInWindow;
    }

    public long getWindowStartTick() {
        return windowStartTick;
    }

    public long getLastUseTick() {
        return lastUseTick;
    }

    public void writeNbt(NbtCompound nbt) {
        nbt.putLong(NBT_WINDOW_START, windowStartTick);
        nbt.putInt(NBT_USE_COUNT, useCountInWindow);
        nbt.putLong(NBT_LAST_USE, lastUseTick);
    }

    public void readNbt(NbtCompound nbt) {
        if (nbt.contains(NBT_WINDOW_START)) {
            this.windowStartTick = nbt.getLong(NBT_WINDOW_START);
        }
        if (nbt.contains(NBT_USE_COUNT)) {
            this.useCountInWindow = nbt.getInt(NBT_USE_COUNT);
        }
        if (nbt.contains(NBT_LAST_USE)) {
            this.lastUseTick = nbt.getLong(NBT_LAST_USE);
        }
    }

    private int getEffectiveUseCount(long currentTick) {
        if (windowStartTick <= 0 || (currentTick - windowStartTick) >= WINDOW_DURATION_TICKS) {
            return 0;
        }
        return useCountInWindow;
    }

    private static float getEfficiencyForCount(int count) {
        return switch (count) {
            case 1, 2 -> 1.00f;
            case 3, 4 -> 0.50f;
            default -> 0.25f; // 5 or higher: 25% floor
        };
    }
}
