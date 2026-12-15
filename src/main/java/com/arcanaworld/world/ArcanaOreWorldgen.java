package com.arcanaworld.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;

/** Registers datapack-defined veins. Each configured feature caps a vein at three blocks. */
public final class ArcanaOreWorldgen {
    private ArcanaOreWorldgen() {}

    public static void register() {
        add("ember_ore");
        add("aquamarine_ore");
        add("terran_ore");
        add("verdant_ore");
        add("gale_quartz_ore");
    }

    private static void add(String name) {
        RegistryKey<PlacedFeature> key = RegistryKey.of(RegistryKeys.PLACED_FEATURE,
                Identifier.of("arcanaworld", name));
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES, key);
    }
}
