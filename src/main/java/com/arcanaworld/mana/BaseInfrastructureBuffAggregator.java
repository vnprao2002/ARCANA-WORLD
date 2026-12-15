package com.arcanaworld.mana;

/**
 * Aggregates out-of-combat mana regeneration infrastructure bonuses per IMP-014.
 *
 * Rules:
 * - Multiple blocks of the same category (pylons, mats, incense burners) do NOT stack.
 * - Server takes the max() of each group.
 * - Total OOC bonus is hard capped at +150% (+1.50).
 */
public final class BaseInfrastructureBuffAggregator {

    private BaseInfrastructureBuffAggregator() {
    }

    public static double calculateAggregatedOocBonus(double maxPylonBonus,
                                                     double maxMatBonus,
                                                     double maxIncenseBonus,
                                                     double maxFoodBonus) {
        double pylon = Math.max(0.0, maxPylonBonus);
        double mat = Math.max(0.0, maxMatBonus);
        double incense = Math.max(0.0, maxIncenseBonus);
        double food = Math.max(0.0, maxFoodBonus);

        double rawSum = pylon + mat + incense + food;
        return Math.min(ManaEconomyManager.GLOBAL_OOC_REGEN_BONUS_CAP, rawSum);
    }
}
