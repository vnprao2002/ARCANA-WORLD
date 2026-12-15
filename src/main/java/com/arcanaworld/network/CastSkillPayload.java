package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * Client intent for a skill cast: {@code c2s_cast_active_skill} per SYSTEM_ARCHITECTURE.md §5.2.
 *
 * <p>Wire contract: {@code slotIndex} (0..4), {@code aimDir}, optional ground
 * {@code targetPos}. {@code moveDir} is carried for dash/mobility skills so the
 * server can reproduce the client's movement vector. The server resolves the
 * actual skill from its authoritative loadout; clients can never inject damage
 * or skill identity.</p>
 */
public record CastSkillPayload(int slotIndex, Vec3d aimDir, Vec3d moveDir,
                               boolean hasTargetPos, Vec3d targetPos) implements CustomPayload {
    public static final Id<CastSkillPayload> ID = new Id<>(
            Identifier.of("arcanaworld", "c2s_cast_active_skill")
    );

    public static final PacketCodec<RegistryByteBuf, CastSkillPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, CastSkillPayload value) {
            buf.writeVarInt(value.slotIndex());
            writeVec(buf, value.aimDir());
            writeVec(buf, value.moveDir());
            buf.writeBoolean(value.hasTargetPos());
            if (value.hasTargetPos()) {
                writeVec(buf, value.targetPos());
            }
        }

        @Override
        public CastSkillPayload decode(RegistryByteBuf buf) {
            int slot = buf.readVarInt();
            Vec3d aim = readVec(buf);
            Vec3d move = readVec(buf);
            boolean hasTarget = buf.readBoolean();
            Vec3d target = hasTarget ? readVec(buf) : Vec3d.ZERO;
            return new CastSkillPayload(slot, aim, move, hasTarget, target);
        }

        private void writeVec(RegistryByteBuf buf, Vec3d vec) {
            buf.writeDouble(vec.x);
            buf.writeDouble(vec.y);
            buf.writeDouble(vec.z);
        }

        private Vec3d readVec(RegistryByteBuf buf) {
            return new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
        }
    };

    public CastSkillPayload(int slotIndex, Vec3d aimDir) {
        this(slotIndex, aimDir, aimDir, false, Vec3d.ZERO);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
