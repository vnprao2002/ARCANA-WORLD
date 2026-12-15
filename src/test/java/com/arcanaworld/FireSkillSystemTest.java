package com.arcanaworld;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.FireBalance;
import com.arcanaworld.skill.MagicSchool;
import com.arcanaworld.skill.MagicSchoolRegistry;
import com.arcanaworld.skill.SkillLoadout;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FireSkillSystemTest {
    @BeforeAll
    static void initRegistries() {
        MagicSchoolRegistry.all();
        SkillRegistry.all();
    }

    @Test
    void allFireSkillsRegisteredAndUnlocked() {
        List<ArcanaSkill> fireSkills = SkillRegistry.all().stream()
                .filter(ArcanaSkill::isFire)
                .toList();
        // 24 legacy foundation skills + 4 canonical SSOT skills (fire_spark_slash … fire_meteor_cataclysm)
        assertEquals(28, fireSkills.size(), "Expected 24 legacy + 4 canonical Fire skills");
        for (ArcanaSkill skill : fireSkills) {
            assertTrue(skill.unlocked(), "Fire skill should be unlocked: " + skill.id());
            SkillTuning tuning = SkillRegistry.tuning(skill);
            assertNotNull(tuning, "SkillTuning must exist for " + skill.id());
            float mult = FireBalance.damageMultiplier(skill);
            assertTrue(mult >= 1.5f && mult <= 3.0f, "Damage multiplier for " + skill.id() + " must be in [1.5, 3.0], got " + mult);
        }
    }

    @Test
    void fireBalanceScalesDamageAndArea() {
        ArcanaSkill fireBolt = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, "fire_bolt"));
        ArcanaSkill lawOfFlame = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, "law_of_flame"));
        assertNotNull(fireBolt);
        assertNotNull(lawOfFlame);

        assertEquals(1.5f, FireBalance.damageMultiplier(fireBolt));
        assertEquals(3.0f, FireBalance.damageMultiplier(lawOfFlame));
        assertEquals(10.0f, FireBalance.scaledRadius("blazing_burst", 4.0f));
        assertEquals(40.0f, FireBalance.scaledRadius("law_of_flame", 8.0f));

        ArcanaSkill flameGuard = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, "flame_guard"));
        assertNotNull(flameGuard);
        assertEquals(1800, flameGuard.cooldownTicks(), "Buff/Guard cooldown should be 90s (1800 ticks)");
        assertEquals(1200, SkillRegistry.tuning(flameGuard).durationTicks(), "Buff/Guard duration should be 60s (1200 ticks)");
    }

    @Test
    void skillLoadoutPersistenceAndValidation() {
        SkillLoadout loadout = new SkillLoadout();
        ArcanaSkill fireBolt = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, "fire_bolt"));
        ArcanaSkill flameGuard = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, "flame_guard"));
        ArcanaSkill infernoMantle = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, "inferno_mantle"));

        assertNotNull(fireBolt);
        assertNotNull(flameGuard);
        assertNotNull(infernoMantle);

        assertTrue(loadout.assign(0, fireBolt));
        assertTrue(loadout.assign(1, flameGuard));
        assertTrue(loadout.assign(2, infernoMantle));
        // Duplicate assignment to another slot must be rejected
        assertFalse(loadout.assign(1, fireBolt));
        // Locked slot assignment must be rejected
        assertFalse(loadout.assign(3, fireBolt));

        List<String> serialized = loadout.toIdList();
        assertEquals(SkillLoadout.SLOT_COUNT, serialized.size());
        assertEquals("arcanaworld:fire_bolt", serialized.get(0));
        assertEquals("arcanaworld:flame_guard", serialized.get(1));
        assertEquals("arcanaworld:inferno_mantle", serialized.get(2));

        // Round-trip into a fresh loadout
        SkillLoadout restored = new SkillLoadout();
        restored.loadFromIdList(serialized);
        assertEquals(fireBolt, restored.get(0));
        assertEquals(flameGuard, restored.get(1));
        assertEquals(infernoMantle, restored.get(2));
        assertNull(restored.get(3));

        // Corrupt / unknown / duplicate entries in saved list must not crash and must preserve valid slots
        SkillLoadout resilient = new SkillLoadout();
        resilient.loadFromIdList(List.of(
                "arcanaworld:non_existent_skill",
                "arcanaworld:flame_guard",
                "arcanaworld:flame_guard", // duplicate should be ignored in slot 2
                "arcanaworld:fire_bolt"    // locked slot 3 should be ignored
        ));
        assertNull(resilient.get(0));
        assertEquals(flameGuard, resilient.get(1));
        assertNull(resilient.get(2));
        assertNull(resilient.get(3));
    }

    @Test
    void castTargetContextLocksWorldPositionsIndependentlyOfPlayerMovement() {
        // Simulate caster standing at (100, 64, 200) looking East (+X) and targeting ground at (114, 64, 200)
        Vec3d initialCasterPos = new Vec3d(100.0, 64.0, 200.0);
        Vec3d initialEyePos = new Vec3d(100.0, 65.62, 200.0);
        Vec3d confirmedTargetPos = new Vec3d(114.0, 64.0, 200.0);
        Vec3d lookDir = new Vec3d(1.0, 0.0, 0.0);
        Vec3d moveDir = new Vec3d(1.0, 0.0, 0.0);

        CastTargetContext ctx = new CastTargetContext(
                null,
                initialCasterPos,
                initialEyePos,
                confirmedTargetPos,
                lookDir,
                moveDir
        );

        // Even if the player later walks away to (130, 64, 245) during a delayed cast or active zone,
        // the captured context remains immutable at the original world coordinates.
        Vec3d movedPlayerPos = new Vec3d(130.0, 64.0, 245.0);
        assertNotEquals(movedPlayerPos, ctx.castOrigin());
        assertEquals(new Vec3d(100.0, 64.0, 200.0), ctx.castOrigin());
        assertEquals(new Vec3d(114.0, 64.0, 200.0), ctx.confirmedTarget());
        assertEquals(new Vec3d(1.0, 0.0, 0.0), ctx.lookDirection());
        assertEquals(new Vec3d(1.0, 0.0, 0.0), ctx.moveDirection());

        // Ground-targeted skills must be classified as stationary world-targeted spells, NOT player-following
        String[] groundTargeted = {
                "inferno_impact", "falling_ember", "ember_snare", "flame_domain",
                "infernal_prison", "solar_core", "final_ember", "firewall"
        };
        for (String id : groundTargeted) {
            ArcanaSkill skill = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, id));
            assertNotNull(skill, "Missing skill: " + id);
            assertTrue(CastTargetContext.isGroundTargetedSkill(skill), id + " must be ground-targeted");
            assertFalse(CastTargetContext.isPlayerFollowingSkill(skill), id + " must NOT follow player after cast");
        }

        // Player-centered buffs/guards must follow the caster
        String[] playerFollowing = {
                "flame_guard", "inferno_mantle", "thermal_edge", "cinder_reversal"
        };
        for (String id : playerFollowing) {
            ArcanaSkill skill = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, id));
            assertNotNull(skill, "Missing skill: " + id);
            assertTrue(CastTargetContext.isPlayerFollowingSkill(skill), id + " must follow player");
            assertFalse(CastTargetContext.isGroundTargetedSkill(skill), id + " must NOT be ground-targeted");
        }

        // Projectiles and dashes must not attach stationary world VFX to the player's entity ID
        String[] nonFollowingOffensive = {
                "fire_bolt", "ember_needle", "ember_volley", "flame_serpent",
                "ember_step", "blazing_afterimage", "blazing_burst", "law_of_flame"
        };
        for (String id : nonFollowingOffensive) {
            ArcanaSkill skill = SkillRegistry.get(Identifier.of(ArcanaWorld.MOD_ID, id));
            assertNotNull(skill, "Missing skill: " + id);
            assertFalse(CastTargetContext.isPlayerFollowingSkill(skill), id + " must not follow player after release");
        }
    }

    @Test
    void all28MagicSchoolsHaveConfiguredIcons() {
        List<MagicSchool> schools = MagicSchoolRegistry.all();
        assertEquals(28, schools.size(), "Expected all 28 magic schools to be registered");
        for (MagicSchool school : schools) {
            assertNotNull(school.iconPath(), "School " + school.id() + " must have a non-null iconPath");
            assertFalse(school.iconPath().isBlank(), "School " + school.id() + " iconPath must not be blank");
        }
    }
}
