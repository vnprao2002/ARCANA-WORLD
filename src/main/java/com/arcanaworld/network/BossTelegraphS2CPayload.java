package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * Boss attack warning decal: {@code s2c_boss_telegraph_decal}
 * per SYSTEM_ARCHITECTURE.md §5.2 and 07_SKILL_VFX_IMPLEMENTATION_PLAN.md §7.4.
 *
 * <p>Shape types: {@code 0 = CIRCLE}, {@code 1 = CONE}, {@code 2 = LINE_BOX}.
 * The decal must remain readable even when FPS &lt; 45 and is rendered for
 * {@code warnTicks} before the boss attack resolves.</p>
 */
public record BossTelegraphS2CPayload(int bossId, byte shapeType, Vec3d pos,
                                      float yaw, float width, float length, int warnTicks)
        implements CustomPayload {
    public static final byte SHAPE_CIRCLE = 0;
    public static final byte SHAPE_CONE = 1;
    public static final byte SHAPE_LINE_BOX = 2;

    public static final Id<BossTelegraphS2CPayload> ID = new Id<>(
            Identifier.of("arcanaworld", "s2c_boss_telegraph_decal")
    );

    public static final PacketCodec<RegistryByteBuf, BossTelegraphS2CPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, BossTelegraphS2CPayload value) {
            buf.writeVarInt(value.bossId());
            buf.writeByte(value.shapeType());
            buf.writeDouble(value.pos().x);
            buf.writeDouble(value.pos().y);
            buf.writeDouble(value.pos().z);
            buf.writeFloat(value.yaw());
            buf.writeFloat(value.width());
            buf.writeFloat(value.length());
            buf.writeVarInt(value.warnTicks());
        }

        @Override
        public BossTelegraphS2CPayload decode(RegistryByteBuf buf) {
            int bossId = buf.readVarInt();
            byte shape = buf.readByte();
            Vec3d pos = new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
            float yaw = buf.readFloat();
            float width = buf.readFloat();
            float length = buf.readFloat();
            int warnTicks = buf.readVarInt();
            return new BossTelegraphS2CPayload(bossId, shape, pos, yaw, width, length, warnTicks);
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
