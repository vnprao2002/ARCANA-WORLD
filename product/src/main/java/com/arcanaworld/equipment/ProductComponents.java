package com.arcanaworld.equipment;

import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registry;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class ProductComponents {
    public static final ComponentType<LoanRecord> TRAINING_LOAN=ComponentType.<LoanRecord>builder().codec(LoanRecord.CODEC).packetCodec(LoanRecord.PACKET_CODEC).build();
    public static void register(){Registry.register(Registries.DATA_COMPONENT_TYPE,Identifier.of("arcanaworld","training_loan"),TRAINING_LOAN);}
}
