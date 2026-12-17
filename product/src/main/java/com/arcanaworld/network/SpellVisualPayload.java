package com.arcanaworld.network;

import java.util.UUID;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Additive full-spell snapshots. Existing five-field procedural VFX and Spark packets are unchanged. */
public record SpellVisualPayload(UUID cast,UUID instance,UUID owner,Identifier skill,Identifier dimension,byte phase,
        Vec3d origin,Vec3d direction,Vec3d dimensions,int duration)implements CustomPayload{
    public static final byte TELEGRAPH=0,RELEASE=1,IMPACT=2,END=3,UPDATE=4;
    public static final Id<SpellVisualPayload> ID=new Id<>(Identifier.of("arcanaworld","s2c_spell_visual"));
    public SpellVisualPayload{
        if(cast==null||instance==null||owner==null||skill==null||dimension==null||phase<0||phase>4||duration<0||duration>200)throw new IllegalArgumentException("Invalid spell visual");
        for(var vector:new Vec3d[]{origin,direction,dimensions})if(vector==null||!Double.isFinite(vector.x)||!Double.isFinite(vector.y)||!Double.isFinite(vector.z))throw new IllegalArgumentException("Invalid visual vector");
    }
    public static final PacketCodec<RegistryByteBuf,SpellVisualPayload> CODEC=PacketCodec.of((p,b)->{
        b.writeUuid(p.cast);b.writeUuid(p.instance);b.writeUuid(p.owner);b.writeIdentifier(p.skill);b.writeIdentifier(p.dimension);b.writeByte(p.phase);
        for(var v:new Vec3d[]{p.origin,p.direction,p.dimensions}){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}b.writeVarInt(p.duration);
    },b->new SpellVisualPayload(b.readUuid(),b.readUuid(),b.readUuid(),b.readIdentifier(),b.readIdentifier(),b.readByte(),
        new Vec3d(b.readDouble(),b.readDouble(),b.readDouble()),new Vec3d(b.readDouble(),b.readDouble(),b.readDouble()),new Vec3d(b.readDouble(),b.readDouble(),b.readDouble()),b.readVarInt()));
    @Override public Id<? extends CustomPayload> getId(){return ID;}
}
