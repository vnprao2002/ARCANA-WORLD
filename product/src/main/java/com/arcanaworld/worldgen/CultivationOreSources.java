package com.arcanaworld.worldgen;

import com.arcanaworld.entities.ProductEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;

/** Native acquisition for early cultivation resources; existing item/entity identities remain unchanged. */
public final class CultivationOreSources {
    private CultivationOreSources() {}

    // Starting spawn values; singleton elite packs share Minecraft's existing MONSTER cap.
    private static final int CAUSTIC_WEIGHT=8;
    private static final TagKey<Biome> CAUSTIC_HABITAT=biomes("natural_caustic_spider");

    private static Identifier id(String path){return Identifier.of("arcanaworld",path);}
    private static TagKey<Biome> biomes(String path){return TagKey.of(RegistryKeys.BIOME,id(path));}

    public static void register(){
        ore("ember_ore",Blocks.DIAMOND_ORE,ParticleTypes.LAVA,7,2);
        ore("deepslate_ember_ore",Blocks.DEEPSLATE_DIAMOND_ORE,ParticleTypes.LAVA,7,2);
        feature("ore_ember_deep");
        feature("ore_ember_barrens_exposed");
        ore("aquamarine_ore",Blocks.DIAMOND_ORE,ParticleTypes.BUBBLE_POP);
        ore("deepslate_aquamarine_ore",Blocks.DEEPSLATE_DIAMOND_ORE,ParticleTypes.BUBBLE_POP);
        ore("verdant_ore",Blocks.DIAMOND_ORE,ParticleTypes.SPORE_BLOSSOM_AIR);
        ore("deepslate_verdant_ore",Blocks.DEEPSLATE_DIAMOND_ORE,ParticleTypes.SPORE_BLOSSOM_AIR);
        feature("ore_aquamarine_trench");
        feature("ore_aquamarine_abyssal");
        feature("ore_verdant_lush");
        feature("ore_verdant_lush_dense");
        feature("ore_verdant_marsh");
        feature("ore_verdant_primeval");
        BiomeModifications.addSpawn(BiomeSelectors.tag(CAUSTIC_HABITAT),SpawnGroup.MONSTER,
            ProductEntities.CAUSTIC_SPIDER,CAUSTIC_WEIGHT,1,1);
    }

    private static void feature(String path){
        BiomeModifications.addFeature(BiomeSelectors.tag(biomes(path)),GenerationStep.Feature.UNDERGROUND_ORES,
            RegistryKey.of(RegistryKeys.PLACED_FEATURE,id(path)));
    }

    private static void ore(String path,Block base,ParticleEffect trace){
        ore(path,base,trace,0,7);
    }

    private static void ore(String path,Block base,ParticleEffect trace,int light,int count){
        var key=id(path);
        var settings=AbstractBlock.Settings.copy(base).requiresTool().luminance(state->light);
        var block=Registry.register(Registries.BLOCK,key,new TraceOre(settings,trace,count));
        Registry.register(Registries.ITEM,key,new BlockItem(block,new Item.Settings()));
    }

    private static final class TraceOre extends Block {
        private final ParticleEffect trace;
        private final int count;
        TraceOre(Settings settings,ParticleEffect trace,int count){super(settings);this.trace=trace;this.count=count;}
        @Override public void afterBreak(World world,PlayerEntity player,BlockPos pos,BlockState state,BlockEntity entity,ItemStack tool){
            super.afterBreak(world,player,pos,state,entity,tool);
            if(world instanceof ServerWorld server)
                server.spawnParticles(trace,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,count,.29,.28,.29,.03);
        }
    }
}
