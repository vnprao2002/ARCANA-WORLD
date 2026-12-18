package com.arcanaworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PlayerSyncPayload(NbtCompound delta) implements CustomPayload {
    public static final Id<PlayerSyncPayload> ID = new Id<>(Identifier.of("arcanaworld", "s2c_sync_player_arcana"));
    public static final PacketCodec<RegistryByteBuf, PlayerSyncPayload> CODEC = PacketCodec.of(
        (value, buf) -> buf.writeNbt(value.delta), buf -> new PlayerSyncPayload(buf.readNbt()));
    public PlayerSyncPayload { if (delta == null) throw new IllegalArgumentException("Missing player delta"); }
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
