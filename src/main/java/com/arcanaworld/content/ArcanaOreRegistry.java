package com.arcanaworld.content;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.List;

/** Five primary elemental ores. Their loot tables drop the matching raw material item. */
public final class ArcanaOreRegistry {
    public static final Block EMBER_ORE = register("ember_ore", 8);
    public static final Block AQUAMARINE_ORE = register("aquamarine_ore", 7);
    public static final Block TERRAN_ORE = register("terran_ore", 6);
    public static final Block VERDANT_ORE = register("verdant_ore", 7);
    public static final Block GALE_QUARTZ_ORE = register("gale_quartz_ore", 7);

    private ArcanaOreRegistry() {}

    public static void registerAll() {
        // Forces static registration before worldgen data references are loaded.
    }

    private static Block register(String path, int luminance) {
        Identifier id = Identifier.of("arcanaworld", path);
        Block block = Registry.register(Registries.BLOCK, id, new Block(AbstractBlock.Settings.create()
                .strength(3.5f, 3.5f)
                .requiresTool()
                .luminance(state -> luminance)));
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }

    /** Block items shown after ordinary Arcana items in the mod's Creative tab. */
    public static List<Item> items() {
        return List.of(EMBER_ORE.asItem(), AQUAMARINE_ORE.asItem(), TERRAN_ORE.asItem(),
                VERDANT_ORE.asItem(), GALE_QUARTZ_ORE.asItem());
    }
}
