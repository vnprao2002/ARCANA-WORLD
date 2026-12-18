package com.arcanaworld;

import com.arcanaworld.combat.CastRelease;
import com.arcanaworld.combat.OrientedBox;
import com.arcanaworld.magic.EffectiveSkill;
import com.arcanaworld.progression.MasteryAwards;
import com.arcanaworld.progression.SchoolMastery;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MasteryAndHitboxTest {
    private SchoolMastery mastery(int level) { return new SchoolMastery("arcanaworld:fire", level, 0, Map.of()); }
    @Test void damageScalesByTheCastSchoolAndManaUsesOneGlobalCap() {
        var definition = SkillCatalogTest.fixture();
        for (int level : new int[]{1, 250, 500, 750, 1000}) {
            var skill = EffectiveSkill.resolve(definition, mastery(level), 0);
            assertEquals(8 * (1 + .20 * level / 1000.0), skill.damage(), 1e-9);
            assertEquals(4, skill.definition().castTicks());
            assertEquals(24, skill.definition().cooldownTicks());
            assertEquals(1.5, skill.definition().width());
            assertEquals(3, skill.definition().maxTargets());
        }
        var efficient = mastery(1000).choose(250, SchoolMastery.Branch.MANA_EFFICIENCY)
                .choose(500, SchoolMastery.Branch.MANA_EFFICIENCY).choose(750, SchoolMastery.Branch.MANA_EFFICIENCY);
        assertEquals(.20, efficient.manaReduction(), 1e-12);
        assertEquals(12, EffectiveSkill.resolve(definition, efficient, 0).manaCost());
        assertEquals(9, EffectiveSkill.resolve(definition, efficient, .35).manaCost());
        assertThrows(IllegalArgumentException.class, () -> EffectiveSkill.resolve(definition,
                new SchoolMastery("arcanaworld:water", 1000, 0, Map.of()), 0));
        assertThrows(IllegalArgumentException.class, () -> mastery(249).choose(250, SchoolMastery.Branch.CONTROL));
    }
    @Test void thresholdProgressAndMilestonesDoNotChangeTheOtherProgressionAxes() {
        var start = mastery(249);
        var leveled = start.addApprovedExperience(SchoolMastery.thresholdMilli(249) + 750);
        assertEquals(250, leveled.level()); assertEquals(750, leveled.experienceMilli());
        assertTrue(leveled.choices().isEmpty());
        assertEquals(SchoolMastery.Branch.UTILITY, leveled.choose(250, SchoolMastery.Branch.UTILITY).choices().get(250));
        assertEquals(1000, mastery(999).addApprovedExperience(Long.MAX_VALUE).level());
    }
    @Test void diagonalBroadphaseCornersAndBehindTheRearFaceDoNotHit() {
        var box = new OrientedBox(0, 1, 0, 1, 1, 1.5, 1.5, 4);
        assertTrue(box.intersects(new OrientedBox.Bounds(1, .9, 1, 1.1, 1.1, 1.1)));
        assertFalse(box.intersects(new OrientedBox.Bounds(2.9, .9, -.3, 3, 1.1, -.2)));
        assertFalse(box.intersects(new OrientedBox.Bounds(-1, .9, -1, -.9, 1.1, -.9)));
        assertFalse(box.intersects(new OrientedBox.Bounds(1, 2, 1, 1.1, 3, 1.1)));
    }
    @Test void releasedTransformIsFixedAndEachTargetIsClaimedOnceWithinTheCap() {
        var release = new CastRelease(UUID.randomUUID(), EffectiveSkill.resolve(SkillCatalogTest.fixture(), mastery(500), 0),
                10, 2, 10, 0, 1);
        var target = new OrientedBox.Bounds(9.9, 1.9, 11, 10.1, 2.1, 11.2);
        UUID first = UUID.randomUUID();
        assertTrue(release.claimTarget(first, target)); assertFalse(release.claimTarget(first, target));
        assertTrue(release.claimTarget(UUID.randomUUID(), target));
        assertTrue(release.claimTarget(UUID.randomUUID(), target));
        assertFalse(release.claimTarget(UUID.randomUUID(), target));
        assertEquals(10, release.box().rearX()); assertEquals(1, release.box().forwardZ());
    }
    @Test void serverCastReceiptsPreventAoeReplayAndKeepReactionBonusSeparate() {
        var awards = new MasteryAwards(mastery(1)); UUID cast = UUID.randomUUID();
        assertEquals(0, awards.confirm(cast, "arcanaworld:fire", MasteryAwards.Source.HOSTILE_HIT, false, 0, false));
        assertEquals(5000, awards.confirm(cast, "arcanaworld:fire", MasteryAwards.Source.HOSTILE_HIT, true, 0, false));
        assertEquals(0, awards.confirm(cast, "arcanaworld:fire", MasteryAwards.Source.HOSTILE_HIT, true, 0, false));
        assertEquals(2000, awards.confirm(cast, "arcanaworld:fire", MasteryAwards.Source.ELEMENTAL_REACTION, true, 0, false));
        var recovered = new MasteryAwards(awards.snapshot());
        assertEquals(0, recovered.confirm(cast, "arcanaworld:fire", MasteryAwards.Source.ELEMENTAL_REACTION, true, 1, false));
        assertEquals(7000, recovered.snapshot().mastery().experienceMilli());
    }
    @Test void dummyBudgetSurvivesReconstructionDimensionTimeRollbackAndTea() {
        var awards = new MasteryAwards(mastery(1)); UUID cast = UUID.randomUUID();
        assertEquals(1000, awards.confirm(cast, "arcanaworld:fire", MasteryAwards.Source.DUMMY, true, 23999, true));
        var recovered = new MasteryAwards(awards.snapshot());
        assertEquals(0, recovered.confirm(UUID.randomUUID(), "arcanaworld:fire", MasteryAwards.Source.DUMMY, true, 1, false));
        assertEquals(0, recovered.confirm(cast, "arcanaworld:fire", MasteryAwards.Source.HOSTILE_HIT, true, 23999, false));
        assertEquals(1000, recovered.confirm(UUID.randomUUID(), "arcanaworld:fire", MasteryAwards.Source.DUMMY, true, 24000, false));
    }
}
