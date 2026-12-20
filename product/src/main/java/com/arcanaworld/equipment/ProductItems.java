package com.arcanaworld.equipment;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registry;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
/** New original resource registration; gameplay integration remains explicit. */
public final class ProductItems {
    private ProductItems() {}
    public static final Item SPEAR = new TacticalSpearItem(new Item.Settings().maxDamage(650).attributeModifiers(
            AttributeModifiersComponent.builder()
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(
                    Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, 6.5, EntityAttributeModifier.Operation.ADD_VALUE),
                    AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(
                    Item.BASE_ATTACK_SPEED_MODIFIER_ID, -2.65, EntityAttributeModifier.Operation.ADD_VALUE),
                    AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, new EntityAttributeModifier(
                    Identifier.of("arcanaworld", "spear_reach"), 1.5, EntityAttributeModifier.Operation.ADD_VALUE),
                    AttributeModifierSlot.MAINHAND)
                .build()));
    public static final Item RAW_EMBER = new Item(new Item.Settings());
    public static final Item RAW_VERDANT = new Item(new Item.Settings());
    public static final Item CAUSTIC_MUSHROOM_EXTRACT = new Item(new Item.Settings());
    public static void register() {
        Registry.register(Registries.ITEM, Identifier.of("arcanaworld", "arcana_spear"), SPEAR);
        Registry.register(Registries.ITEM, Identifier.of("arcanaworld", "raw_ember"), RAW_EMBER);
        Registry.register(Registries.ITEM, Identifier.of("arcanaworld", "raw_verdant"), RAW_VERDANT);
        Registry.register(Registries.ITEM, Identifier.of("arcanaworld", "caustic_mushroom_extract"), CAUSTIC_MUSHROOM_EXTRACT);
        ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP,Identifier.ofVanilla("combat"))).register(entries -> entries.add(SPEAR));
        ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP,Identifier.ofVanilla("ingredients"))).register(entries -> {entries.add(RAW_EMBER);entries.add(RAW_VERDANT);entries.add(CAUSTIC_MUSHROOM_EXTRACT);});
    }
}
