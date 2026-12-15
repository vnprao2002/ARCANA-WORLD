package com.arcanaworld.network;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Server-to-Client synchronization packet for player progression data.
 * Sourced from SYSTEM_ARCHITECTURE.md Section 7.2 (arcanaworld:s2c_sync_progression)
 * and 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md Section 5.2.
 */
public record SyncProgressionS2CPayload(
        int coreRealm,
        double coreRealmProgress,
        String activeSchool,
        List<String> awakenedSchools,
        Map<String, Integer> schoolMastery,
        Map<String, Integer> elementalRealms,
        int cooldownRemainingTicks,
        boolean success,
        String message,
        boolean isRegistered,
        boolean isDiagnosed,
        String registeredOrganization
) implements CustomPayload {

    public SyncProgressionS2CPayload(
            int coreRealm,
            double coreRealmProgress,
            String activeSchool,
            List<String> awakenedSchools,
            Map<String, Integer> schoolMastery,
            Map<String, Integer> elementalRealms,
            int cooldownRemainingTicks,
            boolean success,
            String message
    ) {
        this(coreRealm, coreRealmProgress, activeSchool, awakenedSchools, schoolMastery, elementalRealms,
                cooldownRemainingTicks, success, message, true, true, "hunter_association");
    }

    public static final Id<SyncProgressionS2CPayload> ID = new Id<>(
            Identifier.of(ArcanaWorld.MOD_ID, "s2c_sync_progression")
    );

    public static final PacketCodec<RegistryByteBuf, SyncProgressionS2CPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, SyncProgressionS2CPayload val) {
            buf.writeVarInt(val.coreRealm());
            buf.writeDouble(val.coreRealmProgress());
            buf.writeString(val.activeSchool() == null ? "" : val.activeSchool());

            buf.writeVarInt(val.awakenedSchools().size());
            for (String s : val.awakenedSchools()) {
                buf.writeString(s == null ? "" : s);
            }

            buf.writeVarInt(val.schoolMastery().size());
            for (Map.Entry<String, Integer> e : val.schoolMastery().entrySet()) {
                buf.writeString(e.getKey() == null ? "" : e.getKey());
                buf.writeVarInt(e.getValue() == null ? 0 : e.getValue());
            }

            buf.writeVarInt(val.elementalRealms().size());
            for (Map.Entry<String, Integer> e : val.elementalRealms().entrySet()) {
                buf.writeString(e.getKey() == null ? "" : e.getKey());
                buf.writeVarInt(e.getValue() == null ? 1 : e.getValue());
            }

            buf.writeVarInt(val.cooldownRemainingTicks());
            buf.writeBoolean(val.success());
            buf.writeString(val.message() == null ? "" : val.message());
            buf.writeBoolean(val.isRegistered());
            buf.writeBoolean(val.isDiagnosed());
            buf.writeString(val.registeredOrganization() == null ? "" : val.registeredOrganization());
        }

        @Override
        public SyncProgressionS2CPayload decode(RegistryByteBuf buf) {
            int coreRealm = buf.readVarInt();
            double coreRealmProgress = buf.readDouble();
            String activeSchool = buf.readString();

            int awakenedCount = buf.readVarInt();
            List<String> awakened = new ArrayList<>(awakenedCount);
            for (int i = 0; i < awakenedCount; i++) {
                awakened.add(buf.readString());
            }

            int masteryCount = buf.readVarInt();
            Map<String, Integer> mastery = new HashMap<>(masteryCount);
            for (int i = 0; i < masteryCount; i++) {
                String k = buf.readString();
                int v = buf.readVarInt();
                mastery.put(k, v);
            }

            int elemCount = buf.readVarInt();
            Map<String, Integer> elem = new HashMap<>(elemCount);
            for (int i = 0; i < elemCount; i++) {
                String k = buf.readString();
                int v = buf.readVarInt();
                elem.put(k, v);
            }

            int cd = buf.readVarInt();
            boolean success = buf.readBoolean();
            String msg = buf.readString();
            boolean isRegistered = buf.readBoolean();
            boolean isDiagnosed = buf.readBoolean();
            String regOrg = buf.readString();

            return new SyncProgressionS2CPayload(
                    coreRealm,
                    coreRealmProgress,
                    activeSchool,
                    awakened,
                    mastery,
                    elem,
                    cd,
                    success,
                    msg,
                    isRegistered,
                    isDiagnosed,
                    regOrg
            );
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
