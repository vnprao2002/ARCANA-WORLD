package com.arcanaworld.mana;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ManaEconomyManagerTest {

    @Test
    @DisplayName("TotalMaxMana follows Core Realm baseline table")
    void testTotalMaxManaBaselines() {
        assertEquals(100, ManaEconomyManager.calculateTotalMaxMana(1, 0, 0.0));
        assertEquals(250, ManaEconomyManager.calculateTotalMaxMana(2, 0, 0.0));
        assertEquals(450, ManaEconomyManager.calculateTotalMaxMana(3, 0, 0.0));
        assertEquals(800, ManaEconomyManager.calculateTotalMaxMana(4, 0, 0.0));
        assertEquals(1500, ManaEconomyManager.calculateTotalMaxMana(5, 0, 0.0));
        assertEquals(3000, ManaEconomyManager.calculateTotalMaxMana(6, 0, 0.0));
    }

    @Test
    @DisplayName("Flat mana bonuses are hard capped at +200")
    void testFlatManaBonusCap() {
        // Base C1 = 100. Adding +150 -> 250
        assertEquals(250, ManaEconomyManager.calculateTotalMaxMana(1, 150, 0.0));

        // Adding +500 -> capped at +200 -> 300
        assertEquals(300, ManaEconomyManager.calculateTotalMaxMana(1, 500, 0.0));
    }

    @Test
    @DisplayName("Percentage mana bonuses are hard capped at +50%")
    void testPercentManaBonusCap() {
        // Base C1 = 100. Adding +25% -> 125
        assertEquals(125, ManaEconomyManager.calculateTotalMaxMana(1, 0, 0.25));

        // Adding +100% -> capped at +50% -> 150
        assertEquals(150, ManaEconomyManager.calculateTotalMaxMana(1, 0, 1.00));
    }

    @Test
    @DisplayName("Combined flat and percentage bonuses adhere to formula order and floor rounding")
    void testCombinedBonuses() {
        // C2 base = 250, flat = +100 -> 350. Percent = +20% -> 350 * 1.2 = 420
        assertEquals(420, ManaEconomyManager.calculateTotalMaxMana(2, 100, 0.20));

        // C4 base = 800, flat = 250 (capped to 200) -> 1000. Percent = 80% (capped to 50%) -> 1500
        assertEquals(1500, ManaEconomyManager.calculateTotalMaxMana(4, 250, 0.80));
    }

    @Test
    @DisplayName("Effective mana cost enforces 40% hard cap, 60% floor, and ceil rounding")
    void testEffectiveManaCost() {
        // Base 50 mana skill, 0% reduction -> 50
        assertEquals(50, ManaEconomyManager.calculateEffectiveManaCost(50, 0.0));

        // Base 50 mana skill, 20% reduction -> 40
        assertEquals(40, ManaEconomyManager.calculateEffectiveManaCost(50, 0.20));

        // Base 50 mana skill, 40% reduction -> 30
        assertEquals(30, ManaEconomyManager.calculateEffectiveManaCost(50, 0.40));

        // Base 50 mana skill, 80% reduction -> capped at 40% -> 30
        assertEquals(30, ManaEconomyManager.calculateEffectiveManaCost(50, 0.80));

        // Base 25 mana skill, 15% reduction: 25 * 0.85 = 21.25 -> ceil = 22
        assertEquals(22, ManaEconomyManager.calculateEffectiveManaCost(25, 0.15));

        // Minimum floor: Base 6 mana skill, 40% reduction: 6 * 0.6 = 3.6 -> floor is max(5, ceil(3.6)) = 5
        assertEquals(5, ManaEconomyManager.calculateEffectiveManaCost(6, 0.40));
    }

    @Test
    @DisplayName("In-combat and Out-of-combat mana regen adhere to core realm rates and +150% OOC cap")
    void testManaRegenRates() {
        // In-combat: C1 = 0.5, C6 = 6.0
        assertEquals(0.5, ManaEconomyManager.calculateManaRegenPerSecond(1, true, 0.0), 0.001);
        assertEquals(6.0, ManaEconomyManager.calculateManaRegenPerSecond(6, true, 0.0), 0.001);

        // Out-of-combat base: C1 = 1.5, C6 = 15.0
        assertEquals(1.5, ManaEconomyManager.calculateManaRegenPerSecond(1, false, 0.0), 0.001);
        assertEquals(15.0, ManaEconomyManager.calculateManaRegenPerSecond(6, false, 0.0), 0.001);

        // OOC with +50% bonus: C1 = 1.5 * 1.5 = 2.25
        assertEquals(2.25, ManaEconomyManager.calculateManaRegenPerSecond(1, false, 0.50), 0.001);

        // OOC with +250% bonus -> capped at +150% (+1.50): C1 = 1.5 * 2.5 = 3.75
        assertEquals(3.75, ManaEconomyManager.calculateManaRegenPerSecond(1, false, 2.50), 0.001);
    }
}
