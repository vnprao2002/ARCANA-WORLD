package com.arcanaworld.network;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public record OpenOrganizationNpcS2CPayload(
        int entityId,
        String npcType,
        int tier,
        boolean diagnosed,
        boolean registered,
        String registeredOrg,
        List<String> awakenedSchools,
        String serial,
        String date
) implements CustomPayload {

    public static final Id<OpenOrganizationNpcS2CPayload> ID = new Id<>(
            Identifier.of(ArcanaWorld.MOD_ID, "s2c_open_org_npc")
    );

    public static final PacketCodec<RegistryByteBuf, OpenOrganizationNpcS2CPayload> CODEC = new PacketCodec<>() {
        @Override
        public void encode(RegistryByteBuf buf, OpenOrganizationNpcS2CPayload val) {
            buf.writeVarInt(val.entityId());
            buf.writeString(val.npcType() == null ? "" : val.npcType());
            buf.writeVarInt(val.tier());
            buf.writeBoolean(val.diagnosed());
            buf.writeBoolean(val.registered());
            buf.writeString(val.registeredOrg() == null ? "" : val.registeredOrg());
            buf.writeVarInt(val.awakenedSchools().size());
            for (String s : val.awakenedSchools()) {
                buf.writeString(s == null ? "" : s);
            }
            buf.writeString(val.serial() == null ? "" : val.serial());
            buf.writeString(val.date() == null ? "" : val.date());
        }

        @Override
        public OpenOrganizationNpcS2CPayload decode(RegistryByteBuf buf) {
            int entityId = buf.readVarInt();
            String npcType = buf.readString();
            int tier = buf.readVarInt();
            boolean diagnosed = buf.readBoolean();
            boolean registered = buf.readBoolean();
            String registeredOrg = buf.readString();
            int count = buf.readVarInt();
            List<String> schools = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                schools.add(buf.readString());
            }
            String serial = buf.readString();
            String date = buf.readString();
            return new OpenOrganizationNpcS2CPayload(entityId, npcType, tier, diagnosed, registered, registeredOrg, schools, serial, date);
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
