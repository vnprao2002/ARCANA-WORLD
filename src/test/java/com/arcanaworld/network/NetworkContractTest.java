package com.arcanaworld.network;

import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the packet IDs and documented fields required by
 * SYSTEM_ARCHITECTURE.md §5.2.
 */
class NetworkContractTest {

    @Test
    void castPayloadUsesDocumentedIdAndSlotIndex() {
        CastSkillPayload payload = new CastSkillPayload(2, new Vec3d(0, 0, 1));
        assertEquals("arcanaworld", payload.getId().id().getNamespace());
        assertEquals("c2s_cast_active_skill", payload.getId().id().getPath());
        assertEquals(2, payload.slotIndex());
        assertEquals(0, payload.aimDir().x, 0.0001);
        assertEquals(1, payload.aimDir().z, 0.0001);
    }

    @Test
    void vfxPayloadUsesDocumentedIdAndAliases() {
        FireVfxPayload payload = new FireVfxPayload(
                Identifier.of("arcanaworld", "fire_meteor_cataclysm"), "ultimate",
                new Vec3d(1, 2, 3), new Vec3d(0, 0, 1), 10.0f, 70);
        assertEquals("s2c_spawn_procedural_vfx", payload.getId().id().getPath());
        assertEquals(payload.skillId(), payload.vfxId());
        assertEquals(payload.position(), payload.origin());
        assertEquals(payload.direction(), payload.dir());
        assertEquals(10.0f, payload.radius(), 0.0001f);
        assertEquals(70, payload.durationTicks());
    }

    @Test
    void stancePayloadUsesDocumentedId() {
        TogglePassiveStancePayload payload = new TogglePassiveStancePayload((byte) 1);
        assertEquals("c2s_toggle_passive_stance", payload.getId().id().getPath());
        assertEquals(1, payload.requestFlag());
    }

    @Test
    void telegraphPayloadUsesDocumentedIdAndShapeConstants() {
        BossTelegraphS2CPayload payload = new BossTelegraphS2CPayload(
                7, BossTelegraphS2CPayload.SHAPE_CONE, new Vec3d(4, 64, -2), 90.0f, 6.0f, 12.0f, 20);
        assertEquals("s2c_boss_telegraph_decal", payload.getId().id().getPath());
        assertEquals(7, payload.bossId());
        assertEquals(BossTelegraphS2CPayload.SHAPE_CONE, payload.shapeType());
        assertEquals(6.0f, payload.width(), 0.0001f);
        assertEquals(12.0f, payload.length(), 0.0001f);
        assertEquals(20, payload.warnTicks());
        assertEquals(0, BossTelegraphS2CPayload.SHAPE_CIRCLE);
        assertEquals(1, BossTelegraphS2CPayload.SHAPE_CONE);
        assertEquals(2, BossTelegraphS2CPayload.SHAPE_LINE_BOX);
    }
}
