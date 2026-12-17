package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** SYSTEM_ARCHITECTURE §5.2: client sends the chosen school identity only. */
public record SelectSchoolPayload(Identifier school)implements CustomPayload{
    public static final Id<SelectSchoolPayload> ID=new Id<>(Identifier.of("arcanaworld","c2s_select_active_school"));
    public static final PacketCodec<RegistryByteBuf,SelectSchoolPayload> CODEC=PacketCodec.of((value,buf)->buf.writeIdentifier(value.school),buf->new SelectSchoolPayload(buf.readIdentifier()));
    @Override public Id<? extends CustomPayload> getId(){return ID;}
}
