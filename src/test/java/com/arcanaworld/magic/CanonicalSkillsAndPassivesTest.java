package com.arcanaworld.magic;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CanonicalSkillsAndPassivesTest {

    private UUID playerUuid;

    @BeforeEach
    void setUp() {
        ArcanaPassiveHandler.clearAll();
        playerUuid = UUID.randomUUID();
    }

    @Test
    @DisplayName("Every one of the 17 canonical magic schools has at least 4 registered skills")
    void testAll17SchoolsHaveSkills() {
        for (String school : MagicSchoolRegistry.getAllSchoolIds()) {
            long count = SkillRegistry.all().stream()
                    .filter(s -> s.schoolId().getPath().equalsIgnoreCase(school))
                    .count();
            assertTrue(count >= 4, "School '" + school + "' must have at least 4 skills, found: " + count);
        }
    }

    @Test
    @DisplayName("All 17 schools expose canonical tiers 1..4 with Tier 4 as the ultimate")
    void test68CanonicalSkillsUseTier4Ultimates() {
        int total = 0;
        int ultimates = 0;
        for (String school : MagicSchoolRegistry.getAllSchoolIds()) {
            for (int tier = 1; tier <= 4; tier++) {
                ArcanaSkill skill = SkillRegistry.canonicalSkill(school, tier);
                assertNotNull(skill, "Missing canonical skill for " + school + " tier " + tier);
                assertEquals(school, skill.schoolId().getPath());
                assertEquals(tier, skill.tier(), school + " tier " + tier + " must use documented tier");
                total++;
                if (tier == 4) {
                    ultimates++;
                    assertEquals("ultimate_cinematic", skill.category());
                    assertTrue(com.arcanaworld.skill.SkillLoadout.isUltimateSkill(skill),
                            skill.id() + " must be recognised as an ultimate");
                }
            }
        }
        assertEquals(68, total, "17 schools x 4 tiers = 68 canonical active skills");
        assertEquals(17, ultimates, "Each school owns exactly one ultimate");
    }

    @Test
    @DisplayName("Canonical Fire/Water IDs match the SSOT catalog exactly")
    void testCanonicalFireWaterIds() {
        assertEquals("fire_spark_slash", SkillRegistry.canonicalSkill("fire", 1).id().getPath());
        assertEquals("fire_thermal_vortex", SkillRegistry.canonicalSkill("fire", 2).id().getPath());
        assertEquals("fire_serpent_surge", SkillRegistry.canonicalSkill("fire", 3).id().getPath());
        assertEquals("fire_meteor_cataclysm", SkillRegistry.canonicalSkill("fire", 4).id().getPath());

        assertEquals("water_jet_needle", SkillRegistry.canonicalSkill("water", 1).id().getPath());
        assertEquals("water_bubble_prison", SkillRegistry.canonicalSkill("water", 2).id().getPath());
        assertEquals("water_tidal_wave", SkillRegistry.canonicalSkill("water", 3).id().getPath());
        assertEquals("water_leviathan_maelstrom", SkillRegistry.canonicalSkill("water", 4).id().getPath());
    }

    @Test
    @DisplayName("Canonical ultimates pass the Dual-Gate Slot 3 (Tier 4) validation")
    void testCanonicalUltimatePassesDualGate() {
        for (String school : MagicSchoolRegistry.getAllSchoolIds()) {
            ArcanaSkill ultimate = SkillRegistry.canonicalSkill(school, 4);
            assertTrue(com.arcanaworld.component.DualGateValidator.canAssignSkill(
                            3, 3, school, school, ultimate.tier(), false, 4, true),
                    "Ultimate " + ultimate.id() + " must be assignable to Slot 3");
            assertFalse(com.arcanaworld.component.DualGateValidator.canAssignSkill(
                            0, 3, school, school, ultimate.tier(), false, 4, true),
                    "Ultimate " + ultimate.id() + " must not enter a normal slot");
        }
    }

    @Test
    @DisplayName("Gravity Ultimate gravity_event_horizon matches 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md SSOT")
    void testGravityEventHorizonCanonicalStats() {
        ArcanaSkill ult = SkillRegistry.get(Identifier.of("arcanaworld", "gravity_event_horizon"));
        assertNotNull(ult);
        assertEquals("gravity", ult.schoolId().getPath());
        assertEquals(200, ult.manaCost());
        assertEquals(1400, ult.cooldownTicks());
        assertEquals(26, ult.castTimeTicks());
        assertEquals(16, ult.maxTargets());

        SkillTuning tuning = SkillRegistry.tuning(ult);
        assertEquals(44.0f, tuning.damageHearts(), 0.001f);
        assertEquals(12.0f, tuning.radius(), 0.001f);
    }

    @Test
    @DisplayName("Type B Manual Stances enforce exact cooldowns (6s/6s/7s/8s) and Utility Lv 750 -1s reduction")
    void testTypeBManualStances() {
        assertEquals(120, ArcanaPassiveHandler.getTypeBStanceCooldownTicks("metal", false));
        assertEquals(100, ArcanaPassiveHandler.getTypeBStanceCooldownTicks("metal", true));
        assertEquals(120, ArcanaPassiveHandler.getTypeBStanceCooldownTicks("sound", false));
        assertEquals(140, ArcanaPassiveHandler.getTypeBStanceCooldownTicks("gravity", false));
        assertEquals(160, ArcanaPassiveHandler.getTypeBStanceCooldownTicks("shadow", false));
        assertEquals(0, ArcanaPassiveHandler.getTypeBStanceCooldownTicks("fire", false));

        // Toggle Gravity Stance: Anchor -> Orbit
        assertEquals("Anchor Stance", ArcanaPassiveHandler.getCurrentStanceName(playerUuid, "gravity"));
        assertTrue(ArcanaPassiveHandler.tryToggleStance(playerUuid, "gravity", 1000L, false));
        assertEquals("Orbit Stance", ArcanaPassiveHandler.getCurrentStanceName(playerUuid, "gravity"));

        // Blocked during 140-tick CD
        assertFalse(ArcanaPassiveHandler.tryToggleStance(playerUuid, "gravity", 1100L, false));
        // Allowed after 140 ticks
        assertTrue(ArcanaPassiveHandler.tryToggleStance(playerUuid, "gravity", 1140L, false));
        assertEquals("Anchor Stance", ArcanaPassiveHandler.getCurrentStanceName(playerUuid, "gravity"));

        // Death resets stance to default
        assertTrue(ArcanaPassiveHandler.tryToggleStance(playerUuid, "gravity", 1400L, false));
        assertEquals("Orbit Stance", ArcanaPassiveHandler.getCurrentStanceName(playerUuid, "gravity"));
        ArcanaPassiveHandler.resetOnDeath(playerUuid);
        assertEquals("Anchor Stance", ArcanaPassiveHandler.getCurrentStanceName(playerUuid, "gravity"));
    }
}
