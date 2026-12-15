package com.arcanaworld.content;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import java.util.List;

/**
 * Static world blocks backed by the supplied Blockbench geometry.  Their
 * operational block-entities are intentionally separate from this registry so
 * the authored 3D machines are visible and obtainable before automation logic
 * is added.
 */
public final class ArcanaMachineRegistry {
    public static final Block ARCANA_TERMINAL = register("arcana_terminal", 8);
    public static final Block ALCHEMICAL_CENTRIFUGE = register("alchemical_centrifuge", 7);
    public static final Block RESONANCE_CHAMBER = register("resonance_chamber", 7);
    public static final Block MANA_PYLON_NODE = register("mana_pylon_node", 12);
    public static final Block ARCANA_INDUCTION_SMELTER = register("arcana_induction_smelter", 10);
    public static final Block HYDRAULIC_CRYSTAL_DENSIFIER = register("hydraulic_crystal_densifier", 9);

    private ArcanaMachineRegistry() {}

    public static void registerAll() {
        // Class initialization performs registry registration.
    }

    private static Block register(String path, int light) {
        Identifier id = Identifier.of("arcanaworld", path);
        Block block = Registry.register(Registries.BLOCK, id, new Block(AbstractBlock.Settings.create()
                .strength(4.0f, 6.0f).sounds(BlockSoundGroup.METAL).luminance(state -> light)));
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static List<Item> items() {
        return List.of(ARCANA_TERMINAL.asItem(), ALCHEMICAL_CENTRIFUGE.asItem(), RESONANCE_CHAMBER.asItem(),
                MANA_PYLON_NODE.asItem(), ARCANA_INDUCTION_SMELTER.asItem(), HYDRAULIC_CRYSTAL_DENSIFIER.asItem());
    }
}
