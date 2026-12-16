package com.arcanaworld.registry;

import com.arcanaworld.item.ArcanaSpearItem;
import net.minecraft.component.type.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** Explicit remake combat identities. No legacy registry class is initialized. */
public final class CombatContentRegistry {
    public static final Item ARCANA_SPEAR=new ArcanaSpearItem(new Item.Settings().maxDamage(650).attributeModifiers(
            AttributeModifiersComponent.builder()
                    .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,6.5,EntityAttributeModifier.Operation.ADD_VALUE),AttributeModifierSlot.MAINHAND)
                    .add(EntityAttributes.GENERIC_ATTACK_SPEED,new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID,-2.65,EntityAttributeModifier.Operation.ADD_VALUE),AttributeModifierSlot.MAINHAND)
                    .add(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,new EntityAttributeModifier(Identifier.of("arcanaworld","spear_reach"),1.5,EntityAttributeModifier.Operation.ADD_VALUE),AttributeModifierSlot.MAINHAND).build()));
    public static final Item CAUSTIC_MUSHROOM_EXTRACT=new Item(new Item.Settings());
    public static void register(){
        Registry.register(Registries.ITEM,Identifier.of("arcanaworld","arcana_spear"),ARCANA_SPEAR);
        Registry.register(Registries.ITEM,Identifier.of("arcanaworld","caustic_mushroom_extract"),CAUSTIC_MUSHROOM_EXTRACT);
    }
    private CombatContentRegistry(){}
}
