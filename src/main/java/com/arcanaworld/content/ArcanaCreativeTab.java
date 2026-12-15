package com.arcanaworld.content;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** A dedicated Creative inventory tab; Arcana content no longer appears in Vanilla tabs. */
public final class ArcanaCreativeTab {
    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP,
            Identifier.of("arcanaworld", "arcana_world"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.arcanaworld.arcana_world"))
                    .icon(() -> new ItemStack(ArcanaItemRegistry.get("arcana_id_card")))
                    .entries((displayContext, entries) -> {
                        ArcanaItemRegistry.activeItems().forEach(entries::add);
                        ArcanaOreRegistry.items().forEach(entries::add);
                        ArcanaMachineRegistry.items().forEach(entries::add);
                        com.arcanaworld.entity.ArcanaEntityRegistry.spawnEggs().forEach(entries::add);
                    })
                    .build());

    private ArcanaCreativeTab() {}

    /** Forces the static registry entry to initialize after all Arcana content exists. */
    public static void registerAll() {}
}
