package com.arcanaworld.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.component.ComponentType;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import java.util.Objects;
import java.util.UUID;

/** Durable loan identity is independent of the item's registry ID, display name and ordinary ownership. */
public final class LoanComponents {
    public record Contract(UUID loan,UUID owner,String purpose) {
        public Contract {
            Objects.requireNonNull(loan);Objects.requireNonNull(owner);
            if(purpose==null||!purpose.matches("arcanaworld:[a-z0-9_]+"))throw new IllegalArgumentException("Invalid loan purpose");
        }
    }
    private static final Codec<UUID> UUID_CODEC=Codec.STRING.xmap(UUID::fromString,UUID::toString);
    public static final Codec<Contract> CODEC=RecordCodecBuilder.create(instance->instance.group(
            UUID_CODEC.fieldOf("loan").forGetter(Contract::loan),UUID_CODEC.fieldOf("owner").forGetter(Contract::owner),
            Codec.STRING.fieldOf("purpose").forGetter(Contract::purpose)).apply(instance,Contract::new));
    public static final ComponentType<Contract> CONTRACT=ComponentType.<Contract>builder().codec(CODEC).build();
    public static void register(){Registry.register(Registries.DATA_COMPONENT_TYPE,Identifier.of("arcanaworld","loan_contract"),CONTRACT);}
    public static boolean borrowed(ItemStack stack){return stack.contains(CONTRACT);}
    public static boolean belongsTo(ItemStack stack,UUID owner,UUID loan){var value=stack.get(CONTRACT);return value!=null&&value.owner().equals(owner)&&value.loan().equals(loan);}
    private LoanComponents(){}
}
