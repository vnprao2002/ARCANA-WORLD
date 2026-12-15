package com.arcanaworld.network;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SyncProgressionS2CPayloadTest {

    @Test
    void testPayloadIdMatchesArchitecture() {
        SyncProgressionS2CPayload payload = new SyncProgressionS2CPayload(
                2,
                45.5,
                "fire",
                List.of("fire", "water"),
                Map.of("fire", 250, "water", 100),
                Map.of("fire", 1, "water", 1),
                0,
                true,
                "Active school switched to FIRE"
        );

        assertEquals("arcanaworld", payload.getId().id().getNamespace());
        assertEquals("s2c_sync_progression", payload.getId().id().getPath());
        assertEquals(2, payload.coreRealm());
        assertEquals(45.5, payload.coreRealmProgress());
        assertEquals("fire", payload.activeSchool());
        assertEquals(2, payload.awakenedSchools().size());
        assertTrue(payload.awakenedSchools().contains("fire"));
        assertEquals(250, payload.schoolMastery().get("fire"));
        assertEquals(1, payload.elementalRealms().get("fire"));
        assertEquals(0, payload.cooldownRemainingTicks());
        assertTrue(payload.success());
        assertEquals("Active school switched to FIRE", payload.message());
    }

    @Test
    void testPayloadHandlesZeroAwakenedSchools() {
        SyncProgressionS2CPayload payload = new SyncProgressionS2CPayload(
                1,
                0.0,
                "",
                List.of(),
                Map.of(),
                Map.of(),
                0,
                false,
                "No Arcana Schools Awakened."
        );

        assertEquals(1, payload.coreRealm());
        assertEquals(0.0, payload.coreRealmProgress());
        assertEquals("", payload.activeSchool());
        assertTrue(payload.awakenedSchools().isEmpty());
        assertTrue(payload.schoolMastery().isEmpty());
        assertFalse(payload.success());
        assertEquals("No Arcana Schools Awakened.", payload.message());
    }

    @Test
    void testPayloadHandlesCooldownFeedback() {
        SyncProgressionS2CPayload payload = new SyncProgressionS2CPayload(
                1,
                10.0,
                "fire",
                List.of("fire"),
                Map.of("fire", 50),
                Map.of("fire", 1),
                8,
                false,
                "Switch cooldown active (8 ticks remaining)"
        );

        assertEquals(8, payload.cooldownRemainingTicks());
        assertFalse(payload.success());
        assertEquals("Switch cooldown active (8 ticks remaining)", payload.message());
    }
}
