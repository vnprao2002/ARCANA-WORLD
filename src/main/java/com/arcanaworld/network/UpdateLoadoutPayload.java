package com.arcanaworld.network;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Client-to-server request to update the player's equipped skill loadout.
 * The server validates every slot and skill ID before saving to persistent world state
 * and synchronizing back to the client.
 */
public record UpdateLoadoutPayload(List<String> slotSkillIds) implements CustomPayload {
    public static final Id<UpdateLoadoutPayload> ID = new Id<>(
            Identifier.of(ArcanaWorld.MOD_ID, "update_loadout")
    );

    public static final PacketCodec<RegistryByteBuf, UpdateLoadoutPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, UpdateLoadoutPayload value) {
            List<String> ids = value.slotSkillIds();
            buf.writeVarInt(ids.size());
            for (String s : ids) {
                buf.writeString(s == null ? "" : s, 128);
            }
        }

        @Override
        public UpdateLoadoutPayload decode(RegistryByteBuf buf) {
            int count = Math.min(16, Math.max(0, buf.readVarInt()));
            List<String> ids = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                ids.add(buf.readString(128));
            }
            return new UpdateLoadoutPayload(ids);
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
