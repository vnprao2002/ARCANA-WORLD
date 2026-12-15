package com.arcanaworld.combat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LifesavingPriorityResolverTest {

    private UUID playerUuid;

    @BeforeEach
    void setUp() {
        playerUuid = UUID.randomUUID();
        LifesavingPriorityResolver.clear(playerUuid);
    }

    @Test
    @DisplayName("Constants follow Section 6.2 specifications")
    void testLifesavingConstants() {
        assertEquals(200, LifesavingPriorityResolver.LOCKOUT_TICKS); // 10.0s lockout
        assertEquals(18_000L, LifesavingPriorityResolver.LIGHT_BASTION_ICD_TICKS); // 900s
        assertEquals(3_600L, LifesavingPriorityResolver.LAST_STAND_ICD_TICKS); // 180s
        assertEquals(18_000L, LifesavingPriorityResolver.PHOENIX_CHARM_ICD_TICKS); // 900s
    }

    @Test
    @DisplayName("Cooldown remaining calculators return accurate remaining time")
    void testCooldownCalculators() {
        long currentTick = 50_000L;
        assertEquals(0, LifesavingPriorityResolver.getLightBastionCooldownRemaining(playerUuid, currentTick));
        assertEquals(0, LifesavingPriorityResolver.getLastStandCooldownRemaining(playerUuid, currentTick));
        assertEquals(0, LifesavingPriorityResolver.getPhoenixCharmCooldownRemaining(playerUuid, currentTick));
    }
}
