package com.arcanaworld.network;

import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SelectActiveSchoolC2SPayloadTest {

    @Test
    void testPayloadIdMatchesArchitecture() {
        SelectActiveSchoolC2SPayload payload = new SelectActiveSchoolC2SPayload(Identifier.of("arcanaworld", "fire"));
        assertEquals("arcanaworld", payload.getId().id().getNamespace());
        assertEquals("c2s_select_active_school", payload.getId().id().getPath());
        assertEquals("fire", payload.getCleanSchoolName());
    }

    @Test
    void testServerSideValidationAuthorizedSchool() {
        SelectActiveSchoolC2SPayload payload = new SelectActiveSchoolC2SPayload(Identifier.of("arcanaworld", "water"));
        Set<String> playerAwakened = Set.of("fire", "water", "wind");

        // Player has awakened water -> valid
        assertTrue(payload.isValidForPlayer(playerAwakened));
    }

    @Test
    void testServerSideValidationRejectsUnawakenedSchool() {
        SelectActiveSchoolC2SPayload payload = new SelectActiveSchoolC2SPayload(Identifier.of("arcanaworld", "lightning"));
        Set<String> playerAwakened = Set.of("fire", "water");

        // Player has NOT awakened lightning -> must be rejected server-side
        assertFalse(payload.isValidForPlayer(playerAwakened));
    }

    @Test
    void testServerSideValidationRejectsNonCanonicalSchool() {
        SelectActiveSchoolC2SPayload payload = new SelectActiveSchoolC2SPayload(Identifier.of("arcanaworld", "fake_magic_school"));
        Set<String> playerAwakened = Set.of("fake_magic_school", "fire");

        // Even if somehow in set, non-canonical school must be rejected
        assertFalse(payload.isValidForPlayer(playerAwakened));
    }

    @Test
    void testServerSideValidationHandlesNullGracefully() {
        SelectActiveSchoolC2SPayload payload = new SelectActiveSchoolC2SPayload(null);
        assertFalse(payload.isValidForPlayer(Set.of("fire")));

        SelectActiveSchoolC2SPayload validPayload = new SelectActiveSchoolC2SPayload(Identifier.of("arcanaworld", "fire"));
        assertFalse(validPayload.isValidForPlayer(null));
    }
}
