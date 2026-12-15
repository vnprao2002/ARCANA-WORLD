package com.arcanaworld.magic;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MagicSchoolRegistryTest {

    @Test
    @DisplayName("Exactly 17 canonical magic schools are registered")
    void testCanonicalSchoolCount() {
        Set<String> schools = MagicSchoolRegistry.getAllSchoolIds();
        assertEquals(17, schools.size(), "Must contain exactly 17 canonical schools");
    }

    @Test
    @DisplayName("All 17 canonical schools have valid definitions, tiers, and architectures")
    void testCanonicalSchoolsDetails() {
        String[] expectedSchools = {
                "fire", "water", "earth", "wind", "plant",
                "lightning", "ice", "metal", "poison", "light",
                "shadow", "sound", "blood", "gravity", "spatial",
                "chrono", "chaos"
        };

        for (String schoolId : expectedSchools) {
            assertTrue(MagicSchoolRegistry.isValidSchool(schoolId), "Missing school: " + schoolId);
            MagicSchoolRegistry.SchoolDefinition def = MagicSchoolRegistry.get(schoolId);
            assertNotNull(def, "Null definition for: " + schoolId);
            assertNotNull(def.translationKey());
            assertNotNull(def.passiveType());
            assertTrue(def.naturalTier() >= 1 && def.naturalTier() <= 3);
            assertNotNull(def.iconLocation());
        }
    }

    @Test
    @DisplayName("Type B Manual Stance schools match the four canonical stance schools")
    void testTypeBStanceSchools() {
        assertEquals(MagicSchoolRegistry.PassiveArchitecture.TYPE_B_MANUAL_STANCE, MagicSchoolRegistry.get("metal").passiveType());
        assertEquals(MagicSchoolRegistry.PassiveArchitecture.TYPE_B_MANUAL_STANCE, MagicSchoolRegistry.get("sound").passiveType());
        assertEquals(MagicSchoolRegistry.PassiveArchitecture.TYPE_B_MANUAL_STANCE, MagicSchoolRegistry.get("gravity").passiveType());
        assertEquals(MagicSchoolRegistry.PassiveArchitecture.TYPE_B_MANUAL_STANCE, MagicSchoolRegistry.get("shadow").passiveType());
    }
}
