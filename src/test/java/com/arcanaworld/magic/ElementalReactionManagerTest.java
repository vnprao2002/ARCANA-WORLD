package com.arcanaworld.magic;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ElementalReactionManagerTest {

    @Test
    @DisplayName("Per-target elemental reaction ICD is exactly 60 ticks (3.0s)")
    void testReactionIcd() {
        assertEquals(60, ElementalReactionManager.REACTION_ICD_TICKS);
    }

    @Test
    @DisplayName("All 6 reaction types are defined in ReactionType enum")
    void testReactionTypesEnum() {
        assertNotNull(ElementalReactionManager.ReactionType.valueOf("CONDUCTIVE_ARC"));
        assertNotNull(ElementalReactionManager.ReactionType.valueOf("PERMAFROST_SNAP"));
        assertNotNull(ElementalReactionManager.ReactionType.valueOf("WILDFIRE_BLOOM"));
        assertNotNull(ElementalReactionManager.ReactionType.valueOf("SEPTIC_HEMORRHAGE"));
        assertNotNull(ElementalReactionManager.ReactionType.valueOf("GRAVITATIONAL_SLINGSHOT"));
        assertNotNull(ElementalReactionManager.ReactionType.valueOf("HARMONIC_SHATTER"));
    }

    @Test
    @DisplayName("Gravitational Slingshot boosts speed +25% once per projectile lifetime")
    void testGravitationalSlingshotSingleBoost() {
        ElementalReactionManager.clearAll();
        UUID projId = UUID.randomUUID();
        Vec3d vel = new Vec3d(2.0, 0.0, 0.0);
        Vec3d pos = new Vec3d(0.0, 64.0, 0.0);
        Vec3d center = new Vec3d(4.0, 64.0, 4.0);

        Vec3d boosted = ElementalReactionManager.tryApplyGravitationalSlingshot(projId, vel, pos, center);
        assertEquals(2.5, boosted.length(), 0.001);

        // Second pass through gravity field must NOT boost again
        Vec3d second = ElementalReactionManager.tryApplyGravitationalSlingshot(projId, boosted, pos, center);
        assertEquals(2.5, second.length(), 0.001);
    }
}
