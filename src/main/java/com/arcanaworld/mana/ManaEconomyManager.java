package com.arcanaworld.mana;

/**
 * Authoritative Server Mana Economy Manager (IMP-013, IMP-014).
 *
 * Implements:
 * 1. TotalMaxMana calculation with Core Realm baseline, flat bonus cap (+200), and percent bonus cap (+50%).
 * 2. EffectiveManaCost 4-step calculation with Global Mana Cost Reduction Cap (40%) and Floor at 60% of base.
 * 3. In-Combat vs. Out-of-Combat Mana Regeneration with OOC Bonus Cap (+150%).
 */
public final class ManaEconomyManager {

    public static final double GLOBAL_COST_REDUCTION_CAP = 0.40; // 40% hard cap
    public static final double GLOBAL_OOC_REGEN_BONUS_CAP = 1.50; // +150% hard cap
    public static final int MAX_FLAT_MANA_BONUS = 200;
    public static final double MAX_PERCENT_MANA_BONUS = 0.50; // +50%

    // BaseRealm: C1: 100, C2: 250, C3: 450, C4: 800, C5: 1500, C6: 3000
    private static final int[] BASE_REALM_MANA = {100, 250, 450, 800, 1500, 3000};

    // Base In-Combat Mana Regen (mana/s): C1: 0.5, C2: 1.0, C3: 1.8, C4: 2.8, C5: 4.0, C6: 6.0
    private static final double[] BASE_IN_COMBAT_REGEN = {0.5, 1.0, 1.8, 2.8, 4.0, 6.0};

    // Base Out-Of-Combat Mana Regen (mana/s): C1: 1.5, C2: 2.5, C3: 4.0, C4: 6.5, C5: 10.0, C6: 15.0
    private static final double[] BASE_OOC_REGEN = {1.5, 2.5, 4.0, 6.5, 10.0, 15.0};

    private ManaEconomyManager() {
    }

    public static int getBaseRealmMana(int coreRealm) {
        int idx = Math.max(1, Math.min(6, coreRealm)) - 1;
        return BASE_REALM_MANA[idx];
    }

    public static double getBaseInCombatRegen(int coreRealm) {
        int idx = Math.max(1, Math.min(6, coreRealm)) - 1;
        return BASE_IN_COMBAT_REGEN[idx];
    }

    public static double getBaseOocRegen(int coreRealm) {
        int idx = Math.max(1, Math.min(6, coreRealm)) - 1;
        return BASE_OOC_REGEN[idx];
    }

    /**
     * TotalMaxMana = floor((BaseRealmMana(CoreRealm) + min(200, sum(FlatManaBonuses))) * (1.0 + min(0.50, sum(PercentManaBonuses))))
     */
    public static int calculateTotalMaxMana(int coreRealm, int flatBonuses, double percentBonuses) {
        int base = getBaseRealmMana(coreRealm);
        int clampedFlat = Math.max(0, Math.min(MAX_FLAT_MANA_BONUS, flatBonuses));
        double clampedPct = Math.max(0.0, Math.min(MAX_PERCENT_MANA_BONUS, percentBonuses));
        return (int) Math.floor((base + clampedFlat) * (1.0 + clampedPct));
    }

    /**
     * 4-step Effective Mana Cost calculation (IMP-013 Section 4.1.B):
     * Step 1: BaseManaCost & MinSkillCost = max(5, ceil(0.60 * BaseManaCost))
     * Step 2: Linear sum of reductions
     * Step 3: Hard cap clamping at min(0.40, sum)
     * Step 4: ceil(BaseManaCost * (1.0 - ClampedReduction)), bounded by MinSkillCost
     */
    public static int calculateEffectiveManaCost(int baseCost, double sumReductions) {
        if (baseCost <= 0) {
            return 0;
        }
        int minSkillCost = Math.max(5, (int) Math.ceil(0.60 * baseCost));
        double clampedReduction = Math.min(GLOBAL_COST_REDUCTION_CAP, Math.max(0.0, sumReductions));
        int calculatedCost = (int) Math.ceil(baseCost * (1.0 - clampedReduction));
        return Math.max(minSkillCost, calculatedCost);
    }

    /**
     * Calculates mana regen per second.
     * In-Combat: returns BaseInCombatRegen(coreRealm)
     * Out-of-Combat: BaseOocRegen(coreRealm) * (1.0 + min(1.50, max(0.0, oocBonus)))
     */
    public static double calculateManaRegenPerSecond(int coreRealm, boolean inCombat, double oocBonus) {
        if (inCombat) {
            return getBaseInCombatRegen(coreRealm);
        }
        double clampedBonus = Math.min(GLOBAL_OOC_REGEN_BONUS_CAP, Math.max(0.0, oocBonus));
        return getBaseOocRegen(coreRealm) * (1.0 + clampedBonus);
    }
}
