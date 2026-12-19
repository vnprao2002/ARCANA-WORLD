package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public record YinYangCastPayload(int slot,long revision,Vec3d aim) implements CustomPayload{
    public static final Id<YinYangCastPayload> ID=new Id<>(Identifier.of("arcanaworld","c2s_yin_yang_cast"));
    public static final PacketCodec<RegistryByteBuf,YinYangCastPayload> CODEC=PacketCodec.of(
        (p,b)->{b.writeVarInt(p.slot);b.writeVarLong(p.revision);b.writeDouble(p.aim.x);b.writeDouble(p.aim.y);b.writeDouble(p.aim.z);},
        b->new YinYangCastPayload(b.readVarInt(),b.readVarLong(),new Vec3d(b.readDouble(),b.readDouble(),b.readDouble())));
    @Override public Id<? extends CustomPayload> getId(){return ID;}
}
