package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ToggleStancePayload(byte requestFlag)implements CustomPayload{
    public static final Id<ToggleStancePayload> ID=new Id<>(Identifier.of("arcanaworld","c2s_toggle_passive_stance"));
    public static final PacketCodec<RegistryByteBuf,ToggleStancePayload> CODEC=PacketCodec.of((value,buf)->buf.writeByte(value.requestFlag),buf->new ToggleStancePayload(buf.readByte()));
    @Override public Id<? extends CustomPayload> getId(){return ID;}
}
