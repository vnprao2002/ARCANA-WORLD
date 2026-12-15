package com.arcanaworld.network;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record NpcRegisterC2SPayload(int entityId) implements CustomPayload {

    public static final Id<NpcRegisterC2SPayload> ID = new Id<>(
            Identifier.of(ArcanaWorld.MOD_ID, "c2s_npc_register")
    );

    public static final PacketCodec<RegistryByteBuf, NpcRegisterC2SPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, NpcRegisterC2SPayload val) {
            buf.writeVarInt(val.entityId());
        }

        @Override
        public NpcRegisterC2SPayload decode(RegistryByteBuf buf) {
            return new NpcRegisterC2SPayload(buf.readVarInt());
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
