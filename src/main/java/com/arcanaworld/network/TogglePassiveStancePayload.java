package com.arcanaworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Client request to toggle a Type B Manual Stance: {@code c2s_toggle_passive_stance}
 * per SYSTEM_ARCHITECTURE.md §5.2 and 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md §2.2.
 *
 * <p>The server validates the active school (metal/shadow/sound/gravity), the
 * 6.0s–8.0s stance cooldown and the Utility Lv 750 reduction. The client flag is
 * only an intent marker; no gameplay value is trusted from it.</p>
 */
public record TogglePassiveStancePayload(byte requestFlag) implements CustomPayload {
    public static final Id<TogglePassiveStancePayload> ID = new Id<>(
            Identifier.of("arcanaworld", "c2s_toggle_passive_stance")
    );

    public static final PacketCodec<RegistryByteBuf, TogglePassiveStancePayload> CODEC =
            PacketCodec.of(
                    (value, buf) -> buf.writeByte(value.requestFlag()),
                    buf -> new TogglePassiveStancePayload(buf.readByte())
            );

    public TogglePassiveStancePayload() {
        this((byte) 0);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
