package com.arcanaworld.network;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.component.PlayerProgressionData;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.Set;

/**
 * Client intent to switch the active magic school via the Radial Wheel.
 * Sourced from SYSTEM_ARCHITECTURE.md Section 7.2 (arcanaworld:c2s_select_active_school)
 * and 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md Section 5.2.
 *
 * NOTE: Defined and tested in isolation for TASK-P2-01C.
 * Inactive in live gameplay: NO receiver is registered on the server in this phase.
 */
public record SelectActiveSchoolC2SPayload(Identifier schoolId) implements CustomPayload {

    public static final Id<SelectActiveSchoolC2SPayload> ID = new Id<>(
            Identifier.of(ArcanaWorld.MOD_ID, "c2s_select_active_school")
    );

    public static final PacketCodec<RegistryByteBuf, SelectActiveSchoolC2SPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, SelectActiveSchoolC2SPayload value) {
            buf.writeIdentifier(value.schoolId());
        }

        @Override
        public SelectActiveSchoolC2SPayload decode(RegistryByteBuf buf) {
            return new SelectActiveSchoolC2SPayload(buf.readIdentifier());
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    /**
     * Extracts the canonical school name (e.g. "arcanaworld:fire" -> "fire", or "fire" -> "fire").
     */
    public String getCleanSchoolName() {
        if (schoolId == null) {
            return null;
        }
        return schoolId.getPath();
    }

    /**
     * Server-side authoritative validation:
     * 1. Payload must not be null and schoolId must be non-null.
     * 2. School must be in canonical 17 schools.
     * 3. School must be in the player's server-authoritative awakenedSchools set.
     */
    public boolean isValidForPlayer(Set<String> playerAwakenedSchools) {
        if (schoolId == null || playerAwakenedSchools == null) {
            return false;
        }
        String schoolName = getCleanSchoolName();
        if (schoolName == null || !PlayerProgressionData.CANONICAL_SCHOOLS.contains(schoolName)) {
            return false;
        }
        return playerAwakenedSchools.contains(schoolName);
    }
}
