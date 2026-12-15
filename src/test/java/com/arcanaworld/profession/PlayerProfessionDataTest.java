package com.arcanaworld.profession;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlayerProfessionDataTest {

    @Test
    void testCanonicalProfessionsCountAndIdentity() {
        assertEquals(4, PlayerProfessionData.CANONICAL_PROFESSIONS.size());
        assertTrue(PlayerProfessionData.CANONICAL_PROFESSIONS.contains("arcane_blacksmith"));
        assertTrue(PlayerProfessionData.CANONICAL_PROFESSIONS.contains("apothecary_alchemist"));
        assertTrue(PlayerProfessionData.CANONICAL_PROFESSIONS.contains("magitech_engineer"));
        assertTrue(PlayerProfessionData.CANONICAL_PROFESSIONS.contains("rift_stalker"));
    }

    @Test
    void testExpNextFormulaMatchesSSOT() {
        // SSOT Formula: floor(50 + 15 * L + 1.2 * L^2)
        // L=1: floor(50 + 15 + 1.2) = floor(66.2) = 66
        assertEquals(66L, PlayerProfessionData.getRequiredExpForNextLevel(1));

        // L=2: floor(50 + 30 + 4.8) = floor(84.8) = 84
        assertEquals(84L, PlayerProfessionData.getRequiredExpForNextLevel(2));

        // L=10: floor(50 + 150 + 120) = 320
        assertEquals(320L, PlayerProfessionData.getRequiredExpForNextLevel(10));

        // L=30: floor(50 + 450 + 1080) = 1580
        assertEquals(1580L, PlayerProfessionData.getRequiredExpForNextLevel(30));

        // L=100 (Max Level): 0 required
        assertEquals(0L, PlayerProfessionData.getRequiredExpForNextLevel(100));
    }

    @Test
    void testTierThresholds() {
        // Tier 1: 1..30 (Apprentice)
        assertEquals(1, PlayerProfessionData.calculateTier(1));
        assertEquals(1, PlayerProfessionData.calculateTier(15));
        assertEquals(1, PlayerProfessionData.calculateTier(30));

        // Tier 2: 31..70 (Journeyman)
        assertEquals(2, PlayerProfessionData.calculateTier(31));
        assertEquals(2, PlayerProfessionData.calculateTier(50));
        assertEquals(2, PlayerProfessionData.calculateTier(70));

        // Tier 3: 71..100 (Master)
        assertEquals(3, PlayerProfessionData.calculateTier(71));
        assertEquals(3, PlayerProfessionData.calculateTier(90));
        assertEquals(3, PlayerProfessionData.calculateTier(100));
    }

    @Test
    void testLevelUpsFromExp() {
        PlayerProfessionData data = new PlayerProfessionData();
        assertEquals(1, data.getLevel(PlayerProfessionData.BLACKSMITH));
        assertEquals(0L, data.getExp(PlayerProfessionData.BLACKSMITH));

        // Adding 65 EXP -> Level 1, 65 EXP (needs 66 to level up)
        data.addExp(PlayerProfessionData.BLACKSMITH, 65);
        assertEquals(1, data.getLevel(PlayerProfessionData.BLACKSMITH));
        assertEquals(65L, data.getExp(PlayerProfessionData.BLACKSMITH));

        // Adding 1 EXP -> Level 2, 0 EXP
        data.addExp(PlayerProfessionData.BLACKSMITH, 1);
        assertEquals(2, data.getLevel(PlayerProfessionData.BLACKSMITH));
        assertEquals(0L, data.getExp(PlayerProfessionData.BLACKSMITH));

        // Adding bulk EXP: 84 EXP needed for Lv 2 -> Lv 3
        data.addExp(PlayerProfessionData.BLACKSMITH, 84);
        assertEquals(3, data.getLevel(PlayerProfessionData.BLACKSMITH));
        assertEquals(0L, data.getExp(PlayerProfessionData.BLACKSMITH));
    }

    @Test
    void testLevelClampingAndIndependence() {
        PlayerProfessionData data = new PlayerProfessionData();

        // Level clamping: cannot exceed 100
        data.setLevel(PlayerProfessionData.ENGINEER, 150);
        assertEquals(100, data.getLevel(PlayerProfessionData.ENGINEER));
        assertEquals(3, data.getTier(PlayerProfessionData.ENGINEER));

        // Adding EXP at max level is rejected
        assertFalse(data.addExp(PlayerProfessionData.ENGINEER, 5000));
        assertEquals(100, data.getLevel(PlayerProfessionData.ENGINEER));

        // Cannot drop below 1
        data.setLevel(PlayerProfessionData.ALCHEMIST, -5);
        assertEquals(1, data.getLevel(PlayerProfessionData.ALCHEMIST));

        // Load & serialization
        data.load(Map.of(PlayerProfessionData.RIFT_STALKER, 45), Map.of(PlayerProfessionData.RIFT_STALKER, 300L));
        assertEquals(45, data.getLevel(PlayerProfessionData.RIFT_STALKER));
        assertEquals(300L, data.getExp(PlayerProfessionData.RIFT_STALKER));
        assertEquals(2, data.getTier(PlayerProfessionData.RIFT_STALKER));
    }
}
