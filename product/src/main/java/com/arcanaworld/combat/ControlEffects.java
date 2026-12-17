package com.arcanaworld.combat;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/** Canonical Hard CC identity used by cast interruption; broader boss CC remains a separate gate. */
public final class ControlEffects {
    public static RegistryEntry<StatusEffect> FREEZE;
    private static final java.util.Map<StatusKey,RegistryEntry<StatusEffect>> EFFECTS=new java.util.EnumMap<>(StatusKey.class);
    public static RegistryEntry<StatusEffect> entry(StatusKey key){return java.util.Objects.requireNonNull(EFFECTS.get(key),"Status registry not initialized");}
    public static void register() {
        for(var key:StatusKey.values()){
            var effect=new StatusEffect(StatusEffectCategory.HARMFUL,color(key)){};
            if(key.restrictsGroundMovement())effect.addAttributeModifier(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED,
                Identifier.of(key.id()),-1,net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            if(key==StatusKey.CHILL||key==StatusKey.TEMPORAL_SLOW)effect.addAttributeModifier(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED,
                Identifier.of(key.id()),-.01,net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            if(key==StatusKey.ACID_CORROSION)effect.addAttributeModifier(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ARMOR,
                Identifier.of(key.id()),-.01,net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            EFFECTS.put(key,Registry.registerReference(Registries.STATUS_EFFECT,Identifier.of(key.id()),effect));
        }
        FREEZE=entry(StatusKey.FREEZE);
    }
    private static int color(StatusKey key){return switch(key){
        case BURN->0xe77f41;case WET->0x54bcd6;case CHILL,FREEZE->0x83c7de;case ROOTED->0x7fc46c;
        case ELECTROCUTED->0xdcd675;case ACID_CORROSION->0xa8bd53;case BLEEDING->0xd76779;case GROUNDED->0xa88ada;
        case TEMPORAL_SLOW->0xdfc38d;case ENTROPY_MARK->0xc282b9;
    };}
}
