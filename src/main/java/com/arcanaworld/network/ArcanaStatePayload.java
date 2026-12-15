package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-to-client synchronization payload containing Mana, Max Mana, Heat,
 * Cultivation Realm & Progress, the authoritative 5-slot Skill Loadout, and
 * currently active buff/defensive effect IDs on the player.
 */
public record ArcanaStatePayload(
        int mana,
        int maxMana,
        int heat,
        int waterFlow,
        boolean resetCooldowns,
        int realmIndex,
        float cultivationProgress,
        List<String> loadoutIds,
        List<String> activeBuffIds
) implements CustomPayload {
    public static final CustomPayload.Id<ArcanaStatePayload> ID =
            new CustomPayload.Id<>(Identifier.of("arcanaworld", "state_sync"));

    public static final PacketCodec<RegistryByteBuf, ArcanaStatePayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, ArcanaStatePayload value) {
            buf.writeVarInt(value.mana());
            buf.writeVarInt(value.maxMana());
            buf.writeVarInt(value.heat());
            buf.writeVarInt(value.waterFlow());
            buf.writeBoolean(value.resetCooldowns());
            buf.writeVarInt(value.realmIndex());
            buf.writeFloat(value.cultivationProgress());

            List<String> loadout = value.loadoutIds() == null ? List.of() : value.loadoutIds();
            buf.writeVarInt(loadout.size());
            for (String s : loadout) {
                buf.writeString(s == null ? "" : s, 128);
            }

            List<String> buffs = value.activeBuffIds() == null ? List.of() : value.activeBuffIds();
            buf.writeVarInt(buffs.size());
            for (String b : buffs) {
                buf.writeString(b == null ? "" : b, 128);
            }
        }

        @Override
        public ArcanaStatePayload decode(RegistryByteBuf buf) {
            int mana = buf.readVarInt();
            int maxMana = buf.readVarInt();
            int heat = buf.readVarInt();
            int waterFlow = buf.readVarInt();
            boolean resetCooldowns = buf.readBoolean();
            int realmIndex = buf.readVarInt();
            float cultivationProgress = buf.readFloat();

            int loadoutCount = Math.min(16, Math.max(0, buf.readVarInt()));
            List<String> loadoutIds = new ArrayList<>(loadoutCount);
            for (int i = 0; i < loadoutCount; i++) {
                loadoutIds.add(buf.readString(128));
            }

            int buffCount = Math.min(32, Math.max(0, buf.readVarInt()));
            List<String> activeBuffIds = new ArrayList<>(buffCount);
            for (int i = 0; i < buffCount; i++) {
                activeBuffIds.add(buf.readString(128));
            }

            return new ArcanaStatePayload(mana, maxMana, heat, waterFlow, resetCooldowns,
                    realmIndex, cultivationProgress, loadoutIds, activeBuffIds);
        }
    };

    public ArcanaStatePayload(int mana, int maxMana, int heat, boolean resetCooldowns) {
        this(mana, maxMana, heat, 0, resetCooldowns, 0, 0.0f, List.of(), List.of());
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
