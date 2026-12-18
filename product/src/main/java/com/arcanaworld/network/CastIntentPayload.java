package com.arcanaworld.network;

import java.util.Optional;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Existing intent contract: never accepts damage, Mana, Mastery or a client cast identity. */
public record CastIntentPayload(int slot, Vec3d aim, Optional<BlockPos> target) implements CustomPayload {
    public static final Id<CastIntentPayload> ID = new Id<>(Identifier.of("arcanaworld", "c2s_cast_active_skill"));
    public static final PacketCodec<RegistryByteBuf, CastIntentPayload> CODEC = PacketCodec.of(
        (value, buf) -> { buf.writeVarInt(value.slot); buf.writeDouble(value.aim.x); buf.writeDouble(value.aim.y); buf.writeDouble(value.aim.z); buf.writeBoolean(value.target.isPresent()); value.target.ifPresent(buf::writeBlockPos); },
        buf -> new CastIntentPayload(buf.readVarInt(), new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readBoolean() ? Optional.of(buf.readBlockPos()) : Optional.empty()));
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
