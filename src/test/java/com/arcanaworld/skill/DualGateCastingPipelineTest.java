package com.arcanaworld.skill;

import com.arcanaworld.component.DualGateValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test Suite for Vertical Slice 02: Dual-Gate Loadout & Magic Casting Pipeline.
 *
 * Verifies:
 * 1. Dual-Gate slot eligibility across Core Realm (1..6) and Elemental Tier (1..4).
 * 2. Active school loadout population and switching (Fire -> Water -> Earth).
 * 3. Five-slot loadout assignment, clearing, and serialization.
 * 4. Slot 4 (Weapon Arcana) and Slot 3 (Ultimate) boundary constraints.
 */
class DualGateCastingPipelineTest {

    @Test
    @DisplayName("1. Dual-Gate Gate 1 (Core Realm) and Gate 2 (Elemental Tier) slot unlocking")
    void testDualGateSlotUnlocking() {
        // Realm 1, Tier 1: Only Slot 0 (Base Arcana) unlocked
        assertTrue(DualGateValidator.isSlotUnlockedByCoreRealm(0, 1));
        assertFalse(DualGateValidator.isSlotUnlockedByCoreRealm(1, 1));
        assertFalse(DualGateValidator.isSlotUnlockedByCoreRealm(2, 1));
        assertFalse(DualGateValidator.isSlotUnlockedByCoreRealm(3, 1));
        assertFalse(DualGateValidator.isSlotUnlockedByCoreRealm(4, 1));

        // Realm 2: Slots 0 and 1 unlocked
        assertTrue(DualGateValidator.isSlotUnlockedByCoreRealm(0, 2));
        assertTrue(DualGateValidator.isSlotUnlockedByCoreRealm(1, 2));
        assertFalse(DualGateValidator.isSlotUnlockedByCoreRealm(2, 2));

        // Realm 3: Slots 0, 1, 2, and 3 (Ultimate) unlocked
        assertTrue(DualGateValidator.isSlotUnlockedByCoreRealm(2, 3));
        assertTrue(DualGateValidator.isSlotUnlockedByCoreRealm(3, 3));
        assertFalse(DualGateValidator.isSlotUnlockedByCoreRealm(4, 3));

        // Realm 4: All 5 slots unlocked including Weapon Arcana (Slot 4)
        assertTrue(DualGateValidator.isSlotUnlockedByCoreRealm(4, 4));

        // Elemental Tier unlocking
        assertTrue(DualGateValidator.isElementalTierUnlocked(1, 1));
        assertFalse(DualGateValidator.isElementalTierUnlocked(2, 1));
        assertTrue(DualGateValidator.isElementalTierUnlocked(2, 2));
        assertFalse(DualGateValidator.isElementalTierUnlocked(4, 3));
        assertTrue(DualGateValidator.isElementalTierUnlocked(4, 4));
    }

    @Test
    @DisplayName("2. Auto-populating loadout for active school Fire under Dual-Gate progression")
    void testFireLoadoutPopulation() {
        SkillLoadout loadout = new SkillLoadout();

        ArcanaSkill sparkSlash = SkillRegistry.canonicalSkill("fire", 1);
        ArcanaSkill thermalVortex = SkillRegistry.canonicalSkill("fire", 2);
        ArcanaSkill serpentSurge = SkillRegistry.canonicalSkill("fire", 3);
        ArcanaSkill meteorCataclysm = SkillRegistry.canonicalSkill("fire", 4);
        assertNotNull(sparkSlash);
        assertNotNull(thermalVortex);
        assertNotNull(serpentSurge);
        assertNotNull(meteorCataclysm);

        // Level 1: Core Realm 1, Elemental Tier 1
        loadout.populateForActiveSchool("fire", 1, 1);
        assertEquals(sparkSlash, loadout.get(0), "Slot 0 must be fire_spark_slash");
        assertNull(loadout.get(1), "Slot 1 must be locked at Realm 1");
        assertNull(loadout.get(2), "Slot 2 must be locked at Realm 1");
        assertNull(loadout.get(3), "Slot 3 must be locked at Realm 1");
        assertNull(loadout.get(4), "Slot 4 must be locked at Realm 1");

        // Level 2: Core Realm 2, Elemental Tier 2
        loadout.populateForActiveSchool("fire", 2, 2);
        assertEquals(sparkSlash, loadout.get(0));
        assertEquals(thermalVortex, loadout.get(1));
        assertNull(loadout.get(2));

        // Level 3: Core Realm 3, Elemental Tier 4 (Ultimate unlocked!)
        loadout.populateForActiveSchool("fire", 3, 4);
        assertEquals(sparkSlash, loadout.get(0));
        assertEquals(thermalVortex, loadout.get(1));
        assertEquals(serpentSurge, loadout.get(2));
        assertEquals(meteorCataclysm, loadout.get(3), "Ultimate slot must equip fire_meteor_cataclysm at Tier 4");
        assertNull(loadout.get(4), "Weapon slot requires Realm 4");

        // Level 4: Core Realm 4, Elemental Tier 4 (All 5 slots equipped)
        loadout.populateForActiveSchool("fire", 4, 4);
        assertEquals(SkillRegistry.THERMAL_EDGE, loadout.get(4), "Slot 4 must equip THERMAL_EDGE weapon buff at Realm 4");
    }

    @Test
    @DisplayName("3. Switching active school seamlessly switches Dual-Gate equipped skills")
    void testActiveSchoolSwitchSwitchesLoadout() {
        SkillLoadout loadout = new SkillLoadout();

        // Player is at Core Realm 2, Elemental Tier 2 in both Fire and Water
        loadout.populateForActiveSchool("fire", 2, 2);
        assertEquals("fire", loadout.get(0).schoolId().getPath());
        assertEquals("fire", loadout.get(1).schoolId().getPath());

        // Switch to Water
        loadout.populateForActiveSchool("water", 2, 2);
        assertEquals(SkillRegistry.canonicalSkill("water", 1), loadout.get(0), "Slot 0 must switch to water_jet_needle");
        assertEquals(SkillRegistry.canonicalSkill("water", 2), loadout.get(1), "Slot 1 must switch to water_bubble_prison");
        assertEquals("water", loadout.get(0).schoolId().getPath());
        assertEquals("water", loadout.get(1).schoolId().getPath());
    }

    @Test
    @DisplayName("4. Loadout serialization and deserialization across all 5 slots")
    void testLoadoutSerializationRoundTrip() {
        SkillLoadout loadout = new SkillLoadout();
        loadout.populateForActiveSchool("fire", 4, 4);

        List<String> ids = loadout.toIdList();
        assertEquals(5, ids.size());
        assertEquals("arcanaworld:fire_spark_slash", ids.get(0));
        assertEquals("arcanaworld:fire_thermal_vortex", ids.get(1));
        assertEquals("arcanaworld:fire_serpent_surge", ids.get(2));
        assertEquals("arcanaworld:fire_meteor_cataclysm", ids.get(3));
        assertEquals("arcanaworld:thermal_edge", ids.get(4));

        SkillLoadout restored = new SkillLoadout();
        restored.loadFromIdList(ids);

        assertEquals(loadout.get(0), restored.get(0));
        assertEquals(loadout.get(1), restored.get(1));
        assertEquals(loadout.get(2), restored.get(2));
        assertEquals(loadout.get(3), restored.get(3));
        assertEquals(loadout.get(4), restored.get(4));
    }

    @Test
    @DisplayName("5. DualGateValidator rejects assigning mismatched schools or tiers")
    void testDualGateValidationRejections() {
        // Active school is "fire", skill school is "water" -> REJECTED
        assertFalse(DualGateValidator.canAssignSkill(0, 1, "fire", "water", 1, false, 1));

        // Core Realm 1 trying to assign Tier 2 skill -> REJECTED by Core Realm
        assertFalse(DualGateValidator.canAssignSkill(1, 1, "fire", "fire", 2, false, 2));

        // Core Realm 3 but Elemental Tier is 2 trying to assign Ultimate (Tier 4) -> REJECTED by Gate 2
        assertFalse(DualGateValidator.canAssignSkill(3, 3, "fire", "fire", 4, false, 2));

        // Ultimate (Tier 4) in normal slot 0 -> REJECTED
        assertFalse(DualGateValidator.canAssignSkill(0, 3, "fire", "fire", 4, false, 4));

        // Normal skill in Ultimate slot 3 -> REJECTED
        assertFalse(DualGateValidator.canAssignSkill(3, 3, "fire", "fire", 1, false, 4));

        // Weapon skill in regular slot 0 -> REJECTED
        assertFalse(DualGateValidator.canAssignSkill(0, 4, "fire", "fire", 1, true, 1));

        // Regular skill in Weapon slot 4 -> REJECTED
        assertFalse(DualGateValidator.canAssignSkill(4, 4, "fire", "fire", 1, false, 1));
    }
}
