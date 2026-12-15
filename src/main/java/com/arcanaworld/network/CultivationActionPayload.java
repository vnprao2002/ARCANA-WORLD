package com.arcanaworld.network;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Client-to-server request to perform a Cultivation action ("meditate" or "breakthrough").
 */
public record CultivationActionPayload(String action) implements CustomPayload {
    public static final Id<CultivationActionPayload> ID = new Id<>(
            Identifier.of(ArcanaWorld.MOD_ID, "cultivation_action")
    );

    public static final PacketCodec<RegistryByteBuf, CultivationActionPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, CultivationActionPayload value) {
            buf.writeString(value.action() == null ? "" : value.action(), 32);
        }

        @Override
        public CultivationActionPayload decode(RegistryByteBuf buf) {
            return new CultivationActionPayload(buf.readString(32));
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
