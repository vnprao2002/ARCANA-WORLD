package com.arcanaworld.combat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Validates global combat caps and diminishing returns per Section 5.2 & Section 6.
 *
 * Rules:
 * - Global Damage Reduction Cap = 60% (0.60).
 * - Global Armor Penetration Cap = 40% (0.40).
 * - Boss Diminishing CC Window:
 *     1st CC: 100% duration
 *     2nd CC: 50% duration
 *     3rd CC: 25% duration
 *     4th CC: Immune for 8.0s (160 ticks)
 * - Boss Freeze Conversion: Freeze on World Bosses is converted to 40% Slow.
 */
public final class GlobalCombatCapValidator {

    public static final float MAX_DAMAGE_REDUCTION = 0.60f; // 60% cap
    public static final float MAX_ARMOR_PENETRATION = 0.40f; // 40% cap
    public static final int CC_IMMUNITY_DURATION_TICKS = 160; // 8.0s

    private static final class BossCcRecord {
        int ccCount = 0;
        long lastCcTick = 0;
        long immuneUntilTick = 0;
    }

    private static final Map<UUID, BossCcRecord> BOSS_CC_TRACKER = new ConcurrentHashMap<>();

    private GlobalCombatCapValidator() {
    }

    public static float clampDamageReduction(float rawReduction) {
        return Math.max(0.0f, Math.min(MAX_DAMAGE_REDUCTION, rawReduction));
    }

    public static float clampArmorPenetration(float rawPenetration) {
        return Math.max(0.0f, Math.min(MAX_ARMOR_PENETRATION, rawPenetration));
    }

    /**
     * Calculates the diminished CC duration factor for a Boss entity (Section 6.2).
     *
     * @return Multiplier between 0.0 and 1.0. If 0.0, the boss is immune.
     */
    public static float evaluateBossCcFactor(UUID bossUuid, long currentTick) {
        if (bossUuid == null) {
            return 1.0f;
        }

        BossCcRecord record = BOSS_CC_TRACKER.computeIfAbsent(bossUuid, k -> new BossCcRecord());

        // Check if currently immune
        if (currentTick < record.immuneUntilTick) {
            return 0.0f; // Immune
        }

        // Reset if 160 ticks passed since last CC
        if (record.lastCcTick > 0 && (currentTick - record.lastCcTick) >= CC_IMMUNITY_DURATION_TICKS) {
            record.ccCount = 0;
        }

        record.ccCount++;
        record.lastCcTick = currentTick;

        return switch (record.ccCount) {
            case 1 -> 1.00f; // 100%
            case 2 -> 0.50f; // 50%
            case 3 -> 0.25f; // 25%
            default -> {
                // 4th or more: trigger 8.0s immunity
                record.immuneUntilTick = currentTick + CC_IMMUNITY_DURATION_TICKS;
                yield 0.0f;
            }
        };
    }

    public static void clearBoss(UUID bossUuid) {
        if (bossUuid != null) {
            BOSS_CC_TRACKER.remove(bossUuid);
        }
    }

    public static void clearAll() {
        BOSS_CC_TRACKER.clear();
    }
}
