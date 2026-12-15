package com.arcanaworld.component;

import com.arcanaworld.server.ArcanaPersistentData;
import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlayerProgressionDataTest {

    @Test
    void testDataRoundTripPreservation() {
        PlayerProgressionData original = new PlayerProgressionData();
        original.setCoreRealm(3);
        original.setCoreRealmProgress(45.5);
        original.setPermanentBonusMana(50);

        assertTrue(original.awakenSchool("fire"));
        assertTrue(original.awakenSchool("water"));
        assertTrue(original.awakenSchool("lightning"));
        assertTrue(original.setActiveSchool("fire"));

        original.setElementalRealm("fire", 3);
        original.setElementalRealm("water", 2);
        original.setSchoolMastery("fire", 350);
        original.setSchoolMastery("water", 120);

        assertTrue(original.setLoadoutSlot(0, "arcanaworld:fire_blast", "fire", 1, false));
        assertTrue(original.setLoadoutSlot(1, "arcanaworld:flame_strike", "fire", 2, false));

        // Set specialization at Lv 250 for fire
        assertTrue(original.chooseSpecialization("fire", 250, PlayerProgressionData.MasterySpecialization.OFFENSIVE));

        NbtCompound nbt = original.toNbt();
        PlayerProgressionData deserialized = PlayerProgressionData.fromNbt(nbt);

        assertEquals(original, deserialized);
        assertEquals(3, deserialized.getCoreRealm());
        assertEquals(45.5, deserialized.getCoreRealmProgress(), 0.001);
        assertEquals(50, deserialized.getPermanentBonusMana());
        assertEquals("fire", deserialized.getActiveSchool());
        assertEquals(3, deserialized.getElementalRealm("fire"));
        assertEquals(2, deserialized.getElementalRealm("water"));
        assertEquals(350, deserialized.getSchoolMastery("fire"));
        assertEquals(PlayerProgressionData.MasterySpecialization.OFFENSIVE, deserialized.getSpecialization("fire", 250));
        assertEquals("arcanaworld:fire_blast", deserialized.getLoadoutSlot(0));
        assertEquals("arcanaworld:flame_strike", deserialized.getLoadoutSlot(1));
    }

    @Test
    void testIdempotentSerialization() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.setCoreRealm(4);
        data.awakenSchool("wind");

        NbtCompound firstNbt = data.toNbt();
        NbtCompound secondNbt = PlayerProgressionData.fromNbt(firstNbt).toNbt();

        assertEquals(firstNbt, secondNbt, "Serializing, deserializing and re-serializing must produce identical NBT");
    }

    @Test
    void testMaxAwakenedSchoolsConstraint() {
        PlayerProgressionData data = new PlayerProgressionData();

        assertTrue(data.awakenSchool("fire"));
        assertTrue(data.awakenSchool("water"));
        assertTrue(data.awakenSchool("earth"));
        assertTrue(data.awakenSchool("wind"));
        assertTrue(data.awakenSchool("plant")); // 5th school

        assertEquals(5, data.getAwakenedSchools().size());

        // 6th school must be rejected per official design
        assertFalse(data.awakenSchool("lightning"), "Exceeding 5 awakened schools must be rejected");
        assertEquals(5, data.getAwakenedSchools().size());
    }

    @Test
    void testNonCanonicalSchoolRejected() {
        PlayerProgressionData data = new PlayerProgressionData();
        assertFalse(data.awakenSchool("unknown_fake_school"));
        assertFalse(data.awakenSchool(null));
        assertEquals(0, data.getAwakenedSchools().size());
    }

    @Test
    void testPerSchoolProgressionIndependence() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.awakenSchool("fire");
        data.awakenSchool("ice");

        data.setElementalRealm("fire", 3);
        data.setSchoolMastery("fire", 500);

        assertEquals(3, data.getElementalRealm("fire"));
        assertEquals(500, data.getSchoolMastery("fire"));

        // Ice must still have default initial values
        assertEquals(1, data.getElementalRealm("ice"));
        assertEquals(1, data.getSchoolMastery("ice"));
    }

    @Test
    void testDataIsolationBetweenPlayers() {
        PlayerProgressionData playerA = new PlayerProgressionData();
        PlayerProgressionData playerB = new PlayerProgressionData();

        playerA.setCoreRealm(5);
        playerA.awakenSchool("fire");

        playerB.setCoreRealm(2);
        playerB.awakenSchool("water");

        assertNotEquals(playerA.getCoreRealm(), playerB.getCoreRealm());
        assertNotEquals(playerA.getActiveSchool(), playerB.getActiveSchool());
        assertTrue(playerA.getAwakenedSchools().contains("fire"));
        assertFalse(playerB.getAwakenedSchools().contains("fire"));
    }

    @Test
    void testClampingAndFallbackValues() {
        PlayerProgressionData data = new PlayerProgressionData();

        // Core Realm clamped 1..6
        data.setCoreRealm(-5);
        assertEquals(1, data.getCoreRealm());
        data.setCoreRealm(999);
        assertEquals(6, data.getCoreRealm());

        // Core Realm Progress clamped 0..100
        data.setCoreRealmProgress(-10);
        assertEquals(0.0, data.getCoreRealmProgress(), 0.001);
        data.setCoreRealmProgress(150);
        assertEquals(100.0, data.getCoreRealmProgress(), 0.001);

        // Permanent Bonus Mana clamped 0..200 (Section 4.1A permanent food bonus)
        data.setPermanentBonusMana(-50);
        assertEquals(0, data.getPermanentBonusMana());
        data.setPermanentBonusMana(500);
        assertEquals(200, data.getPermanentBonusMana());
    }

    @Test
    void testDualGateValidationStrictAndFlexible() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.setCoreRealm(2); // Unlocks Slot 0 and Slot 1
        data.awakenSchool("fire");
        data.setActiveSchool("fire");
        data.setElementalRealm("fire", 2); // Unlocks Tier 1 and Tier 2

        // Strict mode: Slot 0 only takes Tier 1
        assertTrue(data.setLoadoutSlot(0, "arcanaworld:fire_1", "fire", 1, false, true));
        assertFalse(data.setLoadoutSlot(0, "arcanaworld:fire_2", "fire", 2, false, true));

        // Flexible mode: Slot 0 can take any unlocked normal tier (Tier 2 in Slot 0)
        assertTrue(data.setLoadoutSlot(0, "arcanaworld:fire_2", "fire", 2, false, false));

        // In both modes, Ultimate (Tier 4) can NEVER be placed in normal slots
        data.setElementalRealm("fire", 4);
        assertFalse(data.setLoadoutSlot(0, "arcanaworld:fire_ult", "fire", 4, false, false));

        // Slot 3 (Ultimate slot) requires Core Realm >= 3
        assertFalse(data.setLoadoutSlot(3, "arcanaworld:fire_ult", "fire", 4, false, false));
        data.setCoreRealm(3);
        assertTrue(data.setLoadoutSlot(3, "arcanaworld:fire_ult", "fire", 4, false, false));

        // Weapon Slot 4 requires Core Realm >= 4 and isWeaponSkill = true
        assertFalse(data.setLoadoutSlot(4, "arcanaworld:sword_skill", "fire", 1, true));
        data.setCoreRealm(4);
        assertTrue(data.setLoadoutSlot(4, "arcanaworld:sword_skill", "fire", 1, true));
    }

    @Test
    void testUnknownNbtFieldsPreserved() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.setCoreRealm(2);

        NbtCompound nbt = data.toNbt();
        nbt.putString("unknown_future_flag", "active");
        nbt.putInt("third_party_addon_mana", 999);

        PlayerProgressionData deserialized = PlayerProgressionData.fromNbt(nbt);
        NbtCompound reserialized = deserialized.toNbt();

        assertTrue(reserialized.contains("unknown_future_flag"));
        assertEquals("active", reserialized.getString("unknown_future_flag"));
        assertTrue(reserialized.contains("third_party_addon_mana"));
        assertEquals(999, reserialized.getInt("third_party_addon_mana"));
    }

    @Test
    void testBackwardCompatibilityFromLegacyRecord() {
        ArcanaPersistentData.SavedPlayerRecord legacy = new ArcanaPersistentData.SavedPlayerRecord();
        legacy.realmIndex = 2; // Old realm index 2 (corresponds to Core Realm 1 in mana mapping)
        legacy.cultivationProgress = 0.75f;
        legacy.mana = 180;
        legacy.maxMana = 200;
        legacy.heat = 60;
        legacy.waterFlow = 30;
        legacy.loadoutIds = List.of("arcanaworld:fireball", "arcanaworld:water_bolt", "", "", "");

        PlayerProgressionData data = PlayerProgressionData.fromLegacyRecord(legacy);

        assertNotNull(data);
        assertEquals(1, data.getCoreRealm());
        assertTrue(data.getAwakenedSchools().contains("fire"));
        assertTrue(data.getAwakenedSchools().contains("water"));
        assertEquals("fire", data.getActiveSchool());
        assertEquals("arcanaworld:fireball", data.getLoadoutSlot(0));
        assertEquals("arcanaworld:water_bolt", data.getLoadoutSlot(1));

        // Check unmapped legacy state is fully preserved
        PlayerProgressionData.LegacyUnmappedState unmapped = data.getLegacyUnmappedState();
        assertNotNull(unmapped);
        assertEquals(180, unmapped.legacyMana());
        assertEquals(200, unmapped.legacyMaxMana());
        assertEquals(60, unmapped.legacyHeat());
        assertEquals(30, unmapped.legacyWaterFlow());
        assertEquals(2, unmapped.legacyRealmIndex());
    }

    @Test
    void testMasteryLevelBoundariesAndClamping() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.awakenSchool("fire");

        // Clamping boundaries (1..1000)
        data.setSchoolMastery("fire", -50);
        assertEquals(1, data.getSchoolMastery("fire"));

        data.setSchoolMastery("fire", 1500);
        assertEquals(1000, data.getSchoolMastery("fire"));

        // Adding EXP clamps at 1000
        data.setSchoolMastery("fire", 990);
        data.addMasteryExp("fire", 20);
        assertEquals(1000, data.getSchoolMastery("fire"));

        // Unawakened school returns 0
        assertEquals(0, data.getSchoolMastery("water"));
        assertFalse(data.addMasteryExp("water", 100));
    }

    @Test
    void testSpecializationEligibilityAtMilestones() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.awakenSchool("fire");

        // At Lv 249: ineligible for milestone 250
        data.setSchoolMastery("fire", 249);
        assertFalse(data.canUnlockSpecialization("fire", 250, PlayerProgressionData.MasterySpecialization.OFFENSIVE));
        assertFalse(data.chooseSpecialization("fire", 250, PlayerProgressionData.MasterySpecialization.OFFENSIVE));

        // At Lv 250: eligible for milestone 250
        data.setSchoolMastery("fire", 250);
        assertTrue(data.canUnlockSpecialization("fire", 250, PlayerProgressionData.MasterySpecialization.OFFENSIVE));
        assertTrue(data.chooseSpecialization("fire", 250, PlayerProgressionData.MasterySpecialization.OFFENSIVE));
        assertEquals(PlayerProgressionData.MasterySpecialization.OFFENSIVE, data.getSpecialization("fire", 250));

        // Still ineligible for milestone 500
        assertFalse(data.canUnlockSpecialization("fire", 500, PlayerProgressionData.MasterySpecialization.CONTROL));

        // At Lv 500: eligible for milestone 500
        data.setSchoolMastery("fire", 500);
        assertTrue(data.chooseSpecialization("fire", 500, PlayerProgressionData.MasterySpecialization.CONTROL));
        assertEquals(PlayerProgressionData.MasterySpecialization.CONTROL, data.getSpecialization("fire", 500));

        // At Lv 750: eligible for milestone 750
        data.setSchoolMastery("fire", 750);
        assertTrue(data.chooseSpecialization("fire", 750, PlayerProgressionData.MasterySpecialization.UTILITY));
        assertEquals(PlayerProgressionData.MasterySpecialization.UTILITY, data.getSpecialization("fire", 750));

        // Invalid milestone rejected
        assertFalse(data.canUnlockSpecialization("fire", 300, PlayerProgressionData.MasterySpecialization.MANA_EFFICIENCY));
    }

    @Test
    void testSpecializationRespecPreservesMasteryLevel() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.awakenSchool("lightning");
        data.setSchoolMastery("lightning", 800);

        assertTrue(data.chooseSpecialization("lightning", 250, PlayerProgressionData.MasterySpecialization.OFFENSIVE));
        assertTrue(data.chooseSpecialization("lightning", 500, PlayerProgressionData.MasterySpecialization.MANA_EFFICIENCY));
        assertTrue(data.chooseSpecialization("lightning", 750, PlayerProgressionData.MasterySpecialization.CONTROL));

        Map<Integer, PlayerProgressionData.MasterySpecialization> specs = data.getSpecializations("lightning");
        assertEquals(3, specs.size());

        // Respec specializations
        assertTrue(data.respecSpecializations("lightning"));
        assertEquals(0, data.getSpecializations("lightning").size());

        // CRUCIAL: Mastery level 800 MUST be preserved after respec (Section 3.4)
        assertEquals(800, data.getSchoolMastery("lightning"));
    }

    @Test
    void testBoundedMasteryScalingFormulas() {
        // At Lv 1: 0% bonus
        assertEquals(0.0, PlayerProgressionData.getMasteryDamageBonus(1), 0.0001);
        assertEquals(0.0, PlayerProgressionData.getMasteryCostReduction(1), 0.0001);

        // At Lv 1000: exactly +20% / -20%
        assertEquals(0.20, PlayerProgressionData.getMasteryDamageBonus(1000), 0.0001);
        assertEquals(0.20, PlayerProgressionData.getMasteryCostReduction(1000), 0.0001);

        // Beyond 1000: strictly bounded at 0.20
        assertEquals(0.20, PlayerProgressionData.getMasteryDamageBonus(2000), 0.0001);
        assertEquals(0.20, PlayerProgressionData.getMasteryCostReduction(2000), 0.0001);
    }
}
