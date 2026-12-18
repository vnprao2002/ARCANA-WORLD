package com.arcanaworld.equipment;

import java.util.UUID;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Uuids;

public record LoanRecord(UUID owner,UUID loan) {
    public static final Codec<LoanRecord> CODEC=RecordCodecBuilder.create(instance->instance.group(
        Uuids.CODEC.fieldOf("owner").forGetter(LoanRecord::owner),Uuids.CODEC.fieldOf("loan").forGetter(LoanRecord::loan)).apply(instance,LoanRecord::new));
    public static final PacketCodec<RegistryByteBuf,LoanRecord> PACKET_CODEC=PacketCodec.of((value,buf)->{buf.writeUuid(value.owner);buf.writeUuid(value.loan);},buf->new LoanRecord(buf.readUuid(),buf.readUuid()));
}
