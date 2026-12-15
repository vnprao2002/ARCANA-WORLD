package com.arcanaworld;

import com.arcanaworld.skill.*;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SkillGeometryTest {
    @Test void sphereExcludesBoundingBoxCorners() {
        assertTrue(SkillGeometry.inSphere(new Vec3d(3, 0, 4), 5));
        assertFalse(SkillGeometry.inSphere(new Vec3d(4, 0, 4), 5));
        assertFalse(SkillGeometry.inSphere(new Vec3d(0, 6, 0), 5));
    }
    @Test void coneHasVerticalBoundsAndWorksWhenAimingVertically() {
        assertTrue(SkillGeometry.inCone(new Vec3d(0, 4, 0), new Vec3d(0, 1, 0), 8, 6, 0));
        assertFalse(SkillGeometry.inCone(new Vec3d(4, 4, 0), new Vec3d(0, 1, 0), 8, 6, 0));
        assertFalse(SkillGeometry.inCone(new Vec3d(0, 8, 4), new Vec3d(0, 0, 1), 8, 6, 0));
        assertFalse(SkillGeometry.inCone(new Vec3d(0, 0, -1), new Vec3d(0, 0, 1), 8, 6, 0));
    }
    @Test void allRegisteredSkillsHaveCombatTuning() {
        for (ArcanaSkill skill : SkillRegistry.all()) {
            SkillTuning t = SkillRegistry.tuning(skill);
            assertNotEquals(skill.behaviorKey(), t.vfxProfile(), skill.id().toString());
            assertEquals(skill.manaCost(), t.manaCost());
            assertEquals(skill.cooldownTicks(), t.cooldownTicks());
        }
        assertEquals(32, SkillRegistry.tuning(SkillRegistry.FIRE_BOLT).projectileRange());
        assertEquals(35, SkillRegistry.tuning(SkillRegistry.EMBER_VOLLEY).projectileRange());
        assertEquals(30, SkillRegistry.tuning(SkillRegistry.LAW_OF_FLAME).radius());
    }
    @Test void tierMultipliersAreMonotoneAndAppliedOnlyOnce() {
        float previousDamage = 0, previousRange = 0;
        for (int tier = 1; tier <= 6; tier++) {
            float damage = FireBalance.tierDamage(tier), range = FireBalance.tierRange(tier);
            assertTrue(damage >= 1.5 && damage <= 3 && damage > previousDamage);
            assertTrue(range >= 2 && range <= 5 && range > previousRange);
            previousDamage = damage; previousRange = range;
        }
        assertEquals(2.5, SkillRegistry.tuning(SkillRegistry.FIRE_BOLT).damageHearts());
        assertTrue(CastTargetContext.isGroundTargetedSkill(SkillRegistry.LAW_OF_FLAME));
        assertTrue(CastTargetContext.isGroundTargetedSkill(SkillRegistry.THERMAL_OVERLOAD));
        assertTrue(CastTargetContext.isGroundTargetedSkill(SkillRegistry.STONE_SPIKE));
    }
    @Test void invalidNetworkVectorsAreRejected() {
        assertFalse(SkillGeometry.finite(new Vec3d(Double.NaN, 0, 0)));
        assertFalse(SkillGeometry.finite(new Vec3d(0, Double.POSITIVE_INFINITY, 0)));
        assertTrue(SkillGeometry.finite(Vec3d.ZERO));
    }
}
