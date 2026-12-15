package com.arcanaworld.network;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SyncProgressionPrivacyTest {

    @Test
    void testUndiagnosedMaskingState() {
        // When undiagnosed, client payload must receive empty awakened schools and active school
        SyncProgressionS2CPayload payload = new SyncProgressionS2CPayload(
                1,
                0.0,
                "", // masked
                List.of(), // masked
                Map.of(),
                Map.of(),
                0,
                true,
                "Loaded progression",
                false, // unregistered
                false, // undiagnosed
                ""
        );

        assertFalse(payload.isDiagnosed(), "Player must be flagged as undiagnosed");
        assertFalse(payload.isRegistered(), "Player must be flagged as unregistered");
        assertTrue(payload.awakenedSchools().isEmpty(), "Awakened schools must be completely hidden before diagnosis");
        assertEquals("", payload.activeSchool(), "Active school must be empty before diagnosis");
        assertEquals("", payload.registeredOrganization());
    }

    @Test
    void testDiagnosedAndRegisteredPayload() {
        SyncProgressionS2CPayload payload = new SyncProgressionS2CPayload(
                2,
                55.0,
                "fire",
                List.of("fire", "lightning"),
                Map.of("fire", 150),
                Map.of("fire", 1),
                0,
                true,
                "Diagnosed & Registered",
                true,
                true,
                "hunter_association"
        );

        assertTrue(payload.isDiagnosed());
        assertTrue(payload.isRegistered());
        assertEquals("hunter_association", payload.registeredOrganization());
        assertEquals("fire", payload.activeSchool());
        assertEquals(2, payload.awakenedSchools().size());
        assertTrue(payload.awakenedSchools().contains("lightning"));
    }

    @Test
    void testConvenienceConstructorBackwardCompatibility() {
        SyncProgressionS2CPayload legacyCall = new SyncProgressionS2CPayload(
                1,
                10.0,
                "fire",
                List.of("fire"),
                Map.of("fire", 10),
                Map.of("fire", 1),
                0,
                true,
                "Legacy test packet"
        );

        assertTrue(legacyCall.isRegistered());
        assertTrue(legacyCall.isDiagnosed());
        assertEquals("hunter_association", legacyCall.registeredOrganization());
    }
}
