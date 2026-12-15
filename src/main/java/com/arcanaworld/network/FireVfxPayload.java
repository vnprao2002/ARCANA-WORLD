package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * Server-authoritative procedural VFX event: {@code s2c_spawn_procedural_vfx}
 * per SYSTEM_ARCHITECTURE.md §5.2.
 *
 * <p>Documented fields map as: {@code vfxId = skillId}, {@code origin = position},
 * {@code dir = direction}, {@code radius}, {@code durationTicks}. {@code phase},
 * {@code entityId} and {@code instanceId} are additive server-side animation
 * metadata used by the cinematic renderers; clients never author this packet.</p>
 */
public record FireVfxPayload(Identifier skillId, String phase, Vec3d position,
                             Vec3d direction, float radius, int durationTicks, int entityId, long instanceId)
        implements CustomPayload {
    public static final Id<FireVfxPayload> ID = new Id<>(Identifier.of("arcanaworld", "s2c_spawn_procedural_vfx"));

    /** Documented contract alias for {@link #skillId()}. */
    public Identifier vfxId() {
        return skillId;
    }

    /** Documented contract alias for {@link #position()}. */
    public Vec3d origin() {
        return position;
    }

    /** Documented contract alias for {@link #direction()}. */
    public Vec3d dir() {
        return direction;
    }
    public static final PacketCodec<RegistryByteBuf, FireVfxPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, FireVfxPayload value) {
            buf.writeIdentifier(value.skillId());
            buf.writeString(value.phase());
            writeVec(buf, value.position());
            writeVec(buf, value.direction());
            buf.writeFloat(value.radius());
            buf.writeVarInt(value.durationTicks());
            buf.writeVarInt(value.entityId());
            buf.writeLong(value.instanceId());
        }

        @Override
        public FireVfxPayload decode(RegistryByteBuf buf) {
            Identifier id = buf.readIdentifier();
            String phase = buf.readString();
            Vec3d pos = readVec(buf);
            Vec3d dir = readVec(buf);
            float radius = buf.readFloat();
            int duration = buf.readVarInt();
            int entityId = buf.readVarInt();
            return new FireVfxPayload(id, phase, pos, dir, radius, duration, entityId, buf.readLong());
        }

        private void writeVec(RegistryByteBuf buf, Vec3d value) {
            buf.writeDouble(value.x);
            buf.writeDouble(value.y);
            buf.writeDouble(value.z);
        }

        private Vec3d readVec(RegistryByteBuf buf) {
            return new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
        }
    };

    public FireVfxPayload(Identifier skillId, String phase, Vec3d position,
                          Vec3d direction, float radius, int durationTicks, int entityId) {
        this(skillId, phase, position, direction, radius, durationTicks, entityId, 0);
    }

    public FireVfxPayload(Identifier skillId, String phase, Vec3d position,
                          Vec3d direction, float radius, int durationTicks) {
        this(skillId, phase, position, direction, radius, durationTicks, -1);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
