package com.arcanaworld;

import com.arcanaworld.progression.CultivationRules;
import com.arcanaworld.progression.CultivationRules.Axis;
import com.arcanaworld.progression.CultivationRules.Award;
import com.arcanaworld.progression.CultivationRules.Source;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CultivationRulesTest {
    @Test void coreThresholdsMatchCatalogExactlyAndThereIsNoC0OrC7() {
        long[] expected = {1_000_000L, 2_800_000L, 7_840_000L, 21_952_000L, 61_465_000L};
        for (int i=0; i<expected.length; i++) {
            assertEquals(expected[i], CultivationRules.coreThresholdMilli(i + 1));
        }
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.coreThresholdMilli(0));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.coreThresholdMilli(6));
    }

    @Test void elementalFloorsWholeExpAfterBothExplicitFactorsBeforeScalingToMilli() {
        assertEquals(800_000, CultivationRules.elementalThresholdMilli(1, 1, 1));
        assertEquals(2_000_000, CultivationRules.elementalThresholdMilli(2, 1, 1));
        assertEquals(5_000_000, CultivationRules.elementalThresholdMilli(3, 1, 1));
        assertEquals(1_200_000, CultivationRules.elementalThresholdMilli(1, 1.5, 1));
        assertEquals(666_000, CultivationRules.elementalThresholdMilli(1,
            new BigDecimal("1.5"), new BigDecimal("0.5555")));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.elementalThresholdMilli(4, 1, 1));
    }

    @Test void invalidAndUnrepresentableFactorsFailClosed() {
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.elementalThresholdMilli(1, Double.NaN, 1));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.elementalThresholdMilli(1, BigDecimal.ONE, null));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.elementalThresholdMilli(1, .000001, 1));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.elementalThresholdMilli(1, 1e20, 1));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.elementalThresholdMilli(1, new BigDecimal("1E+1000000"), BigDecimal.ONE));
    }

    @Test void awardsCannotOverflowNorSilentlyCarryOrDeleteStoredProgress() {
        assertEquals(new Award(100, 9, 91), CultivationRules.award(91, 100, 100));
        assertEquals(new Award(150, 0, 10), CultivationRules.award(150, 10, 100));
        assertEquals(new Award(Long.MAX_VALUE, 11, Long.MAX_VALUE - 11),
            CultivationRules.award(Long.MAX_VALUE - 11, Long.MAX_VALUE, Long.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.award(0, -1, 100));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.award(0, 0, 0));
    }

    @Test void proofAndSourceMustMatchTheSelectedCultivationAxis() {
        assertEquals(new Award(25, 25, 0), CultivationRules.award(Source.MEDITATION, Axis.CORE, 0, 25, 100));
        assertEquals(new Award(25, 25, 0), CultivationRules.award(Source.SAME_SCHOOL_CAST, Axis.ELEMENTAL, 0, 25, 100));
        assertThrows(IllegalArgumentException.class,
            () -> CultivationRules.award(Source.MATCHED_ENVIRONMENT, Axis.CORE, 0, 25, 100));
        assertFalse(CultivationRules.canAdvance(999, 1_000, true, true));
        assertFalse(CultivationRules.canAdvance(1_000, 1_000, false, true));
        assertFalse(CultivationRules.canAdvance(1_000, 1_000, true, false));
        assertTrue(CultivationRules.canAdvance(1_000, 1_000, true, true));
    }

    @Test void trueDeathUsesFloorLossInMilliAndHonorsOnlyConfirmedInsurance() {
        assertEquals(901, CultivationRules.coreAfterDeath(1001, false));
        assertEquals(951, CultivationRules.elementalAfterDeath(1001, false));
        assertEquals(9, CultivationRules.coreAfterDeath(9, false));
        assertEquals(19, CultivationRules.elementalAfterDeath(19, false));
        assertEquals(1001, CultivationRules.coreAfterDeath(1001, true));
        assertEquals(1001, CultivationRules.elementalAfterDeath(1001, true));
        assertEquals(0, CultivationRules.coreAfterDeath(0, false));
        assertEquals(Long.MAX_VALUE - Long.MAX_VALUE / 20, CultivationRules.elementalAfterDeath(Long.MAX_VALUE, false));
        assertThrows(IllegalArgumentException.class, () -> CultivationRules.coreAfterDeath(-1, true));
    }
}
