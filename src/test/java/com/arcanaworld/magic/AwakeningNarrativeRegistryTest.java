package com.arcanaworld.magic;

import com.arcanaworld.component.PlayerProgressionData;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AwakeningNarrativeRegistryTest {

    @Test
    void testRollSchoolCountReturnsValidRange() {
        for (int i = 0; i < 1000; i++) {
            int count = AwakeningNarrativeRegistry.rollSchoolCount();
            assertTrue(count >= 1 && count <= 5, "School count must be between 1 and 5");
        }
    }

    @Test
    void testRollAwakenedSchoolsAreCanonicalAndUnique() {
        for (int i = 0; i < 200; i++) {
            List<String> schools = AwakeningNarrativeRegistry.rollAwakenedSchools();
            assertFalse(schools.isEmpty(), "Rolled schools must not be empty");
            assertTrue(schools.size() <= 5, "Rolled schools cannot exceed 5");

            Set<String> unique = new HashSet<>(schools);
            assertEquals(schools.size(), unique.size(), "Rolled schools must contain no duplicates");

            for (String s : schools) {
                assertTrue(PlayerProgressionData.CANONICAL_SCHOOLS.contains(s),
                        "School '" + s + "' must be one of 17 canonical schools");
            }
        }
    }

    @Test
    void testNarrativeHintDoesNotLeakSchoolNamesOrIds() {
        for (String school : PlayerProgressionData.CANONICAL_SCHOOLS) {
            String hint = AwakeningNarrativeRegistry.generateNarrativeHint(List.of(school));
            assertNotNull(hint);
            assertFalse(hint.isBlank());

            // Ensure no raw school ID leak
            assertFalse(hint.contains("arcanaworld:"), "Hint must not contain namespaced IDs");
            assertFalse(hint.contains("school_"), "Hint must not contain technical tokens");
        }
    }

    @Test
    void testMultiSchoolAwakeningGeneratesIntertwinedSensation() {
        List<String> multi = List.of("fire", "water");
        String hint = AwakeningNarrativeRegistry.generateNarrativeHint(multi);
        assertNotNull(hint);
        assertTrue(hint.contains("intertwined duality") || hint.contains("Simultaneously"),
                "Multi-school narrative hint must convey composite, ambiguous sensation");
    }

    @Test
    void testEmptySchoolsReturnsDormantNarrative() {
        String hint = AwakeningNarrativeRegistry.generateNarrativeHint(List.of());
        assertNotNull(hint);
        assertTrue(hint.contains("dormant"), "Empty school list should describe dormant state");
    }
}
