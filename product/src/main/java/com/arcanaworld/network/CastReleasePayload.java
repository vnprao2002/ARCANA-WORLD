package com.arcanaworld.network;

import com.arcanaworld.combat.OrientedBox;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Additive snapshot packet; the older procedural-VFX packet layout is not changed. */
public record CastReleasePayload(UUID cast, UUID caster, Identifier dimension, OrientedBox box,
                                 List<Vec3d> appliedHits) implements CustomPayload {
    public static final Id<CastReleasePayload> ID = new Id<>(Identifier.of("arcanaworld", "s2c_cast_release"));
    public CastReleasePayload { appliedHits = List.copyOf(appliedHits); if (appliedHits.size() > 3) throw new IllegalArgumentException("Hit cap"); }
    public static final PacketCodec<RegistryByteBuf, CastReleasePayload> CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeUuid(value.cast); buf.writeUuid(value.caster); buf.writeIdentifier(value.dimension);
            var b = value.box;
            for (double v : new double[]{b.rearX(),b.rearY(),b.rearZ(),b.forwardX(),b.forwardZ(),b.width(),b.height(),b.length()}) buf.writeDouble(v);
            buf.writeVarInt(value.appliedHits.size());
            for (var p : value.appliedHits) { buf.writeDouble(p.x); buf.writeDouble(p.y); buf.writeDouble(p.z); }
        }, buf -> {
            UUID cast = buf.readUuid(), caster = buf.readUuid(); Identifier dim = buf.readIdentifier();
            var box = new OrientedBox(buf.readDouble(),buf.readDouble(),buf.readDouble(),buf.readDouble(),buf.readDouble(),buf.readDouble(),buf.readDouble(),buf.readDouble());
            int count = buf.readVarInt(); if (count < 0 || count > 3) throw new IllegalArgumentException("Hit count");
            var hits = new ArrayList<Vec3d>(); for (int i=0;i<count;i++) hits.add(new Vec3d(buf.readDouble(),buf.readDouble(),buf.readDouble()));
            return new CastReleasePayload(cast,caster,dim,box,hits);
        });
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
