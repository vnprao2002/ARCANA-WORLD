package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Server-opened presentation. The entity ID is never permission to transact. */
public record OpenOfficialPayload(int entityId) implements CustomPayload {
    public static final Id<OpenOfficialPayload> ID=new Id<>(Identifier.of("arcanaworld","s2c_open_official_ui"));
    public static final PacketCodec<RegistryByteBuf,OpenOfficialPayload> CODEC=PacketCodec.of(
        (value,buffer)->buffer.writeVarInt(value.entityId),buffer->new OpenOfficialPayload(buffer.readVarInt()));
    @Override public Id<OpenOfficialPayload> getId(){return ID;}
}
