package com.arcanaworld.mana;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CombatStateTrackerTest {

    private UUID playerUuid;

    @BeforeEach
    void setUp() {
        CombatStateTracker.clearAll();
        playerUuid = UUID.randomUUID();
    }

    @Test
    @DisplayName("Player is not in combat before any combat action")
    void testInitialState() {
        assertFalse(CombatStateTracker.isInCombat(playerUuid, 1000L));
        assertEquals(0, CombatStateTracker.getCombatTicksRemaining(playerUuid, 1000L));
    }

    @Test
    @DisplayName("Tagging combat activates 160-tick window")
    void testCombatTagWindow() {
        long startTick = 1000L;
        CombatStateTracker.tagCombat(playerUuid, startTick);

        // At start: in combat, 160 ticks remaining
        assertTrue(CombatStateTracker.isInCombat(playerUuid, startTick));
        assertEquals(160, CombatStateTracker.getCombatTicksRemaining(playerUuid, startTick));

        // At tick 100: still in combat, 60 ticks remaining
        assertTrue(CombatStateTracker.isInCombat(playerUuid, startTick + 100));
        assertEquals(60, CombatStateTracker.getCombatTicksRemaining(playerUuid, startTick + 100));

        // At tick 159: last tick of combat
        assertTrue(CombatStateTracker.isInCombat(playerUuid, startTick + 159));
        assertEquals(1, CombatStateTracker.getCombatTicksRemaining(playerUuid, startTick + 159));

        // At tick 160: transitioned to OUT_OF_COMBAT
        assertFalse(CombatStateTracker.isInCombat(playerUuid, startTick + 160));
        assertEquals(0, CombatStateTracker.getCombatTicksRemaining(playerUuid, startTick + 160));
    }

    @Test
    @DisplayName("Combat tag refreshes when new action occurs")
    void testCombatTagRefresh() {
        CombatStateTracker.tagCombat(playerUuid, 1000L);
        // At tick 1100, refresh combat
        CombatStateTracker.tagCombat(playerUuid, 1100L);

        // At tick 1200 (which is 200 ticks after original, but only 100 after refresh): still in combat
        assertTrue(CombatStateTracker.isInCombat(playerUuid, 1200L));
        assertEquals(60, CombatStateTracker.getCombatTicksRemaining(playerUuid, 1200L));
    }

    @Test
    @DisplayName("Clear removes combat state immediately")
    void testClear() {
        CombatStateTracker.tagCombat(playerUuid, 1000L);
        assertTrue(CombatStateTracker.isInCombat(playerUuid, 1010L));

        CombatStateTracker.clear(playerUuid);
        assertFalse(CombatStateTracker.isInCombat(playerUuid, 1010L));
    }
}
