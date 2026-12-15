package com.arcanaworld.combat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GlobalCombatCapValidatorTest {

    private UUID bossUuid;

    @BeforeEach
    void setUp() {
        GlobalCombatCapValidator.clearAll();
        bossUuid = UUID.randomUUID();
    }

    @Test
    @DisplayName("Global combat damage reduction and armor penetration caps are enforced")
    void testCombatCaps() {
        // Damage reduction capped at 60% (0.60)
        assertEquals(0.00f, GlobalCombatCapValidator.clampDamageReduction(-0.10f), 0.001f);
        assertEquals(0.35f, GlobalCombatCapValidator.clampDamageReduction(0.35f), 0.001f);
        assertEquals(0.60f, GlobalCombatCapValidator.clampDamageReduction(0.60f), 0.001f);
        assertEquals(0.60f, GlobalCombatCapValidator.clampDamageReduction(0.95f), 0.001f);

        // Armor penetration capped at 40% (0.40)
        assertEquals(0.00f, GlobalCombatCapValidator.clampArmorPenetration(-0.05f), 0.001f);
        assertEquals(0.25f, GlobalCombatCapValidator.clampArmorPenetration(0.25f), 0.001f);
        assertEquals(0.40f, GlobalCombatCapValidator.clampArmorPenetration(0.40f), 0.001f);
        assertEquals(0.40f, GlobalCombatCapValidator.clampArmorPenetration(0.80f), 0.001f);
    }

    @Test
    @DisplayName("Boss diminishing CC follows 100% -> 50% -> 25% -> 8.0s immunity")
    void testBossDiminishingCc() {
        long t = 10_000L;

        // 1st CC: 100% duration
        float factor1 = GlobalCombatCapValidator.evaluateBossCcFactor(bossUuid, t);
        assertEquals(1.00f, factor1, 0.001f);

        // 2nd CC: 50% duration
        t += 20;
        float factor2 = GlobalCombatCapValidator.evaluateBossCcFactor(bossUuid, t);
        assertEquals(0.50f, factor2, 0.001f);

        // 3rd CC: 25% duration
        t += 20;
        float factor3 = GlobalCombatCapValidator.evaluateBossCcFactor(bossUuid, t);
        assertEquals(0.25f, factor3, 0.001f);

        // 4th CC: Triggers 8.0s (160 ticks) immunity
        t += 20;
        float factor4 = GlobalCombatCapValidator.evaluateBossCcFactor(bossUuid, t);
        assertEquals(0.00f, factor4, 0.001f);

        // Still immune within the 160-tick window
        t += 100;
        assertEquals(0.00f, GlobalCombatCapValidator.evaluateBossCcFactor(bossUuid, t), 0.001f);

        // After 160 ticks pass: immunity expires and CC resets
        t += 80; // Total 180 ticks after trigger
        float resetFactor = GlobalCombatCapValidator.evaluateBossCcFactor(bossUuid, t);
        assertEquals(1.00f, resetFactor, 0.001f);
    }
}
