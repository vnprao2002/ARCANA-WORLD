package com.arcanaworld.progression;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.Objects;
import java.util.function.BiConsumer;

/** Canonical first catalyst and meditation interaction. The progression service owns all authorization and rewards. */
public final class CultivationContent {
    public static final Item MERIDIAN_OPENING_PILL=new Item(new Item.Settings().maxCount(16));
    public static final Block CULTIVATION_MEDITATION_MAT=new MeditationMat(AbstractBlock.Settings.create()
        .mapColor(MapColor.PURPLE).sounds(BlockSoundGroup.WOOL).strength(.4f).nonOpaque().luminance(state->5));
    public static final Item CULTIVATION_MEDITATION_MAT_ITEM=new BlockItem(CULTIVATION_MEDITATION_MAT,
        new Item.Settings().maxCount(4));

    private static BiConsumer<ServerPlayerEntity,BlockPos> meditate;

    private CultivationContent(){}

    /** Invoked once on mod initialization. Callback receives only a native, server-verified interaction. */
    public static void register(BiConsumer<ServerPlayerEntity,BlockPos> serverMeditation){
        if(meditate!=null)throw new IllegalStateException("Cultivation content already registered");
        meditate=Objects.requireNonNull(serverMeditation);
        Registry.register(Registries.ITEM,Identifier.of("arcanaworld","meridian_opening_pill"),MERIDIAN_OPENING_PILL);
        var mat=Identifier.of("arcanaworld","cultivation_meditation_mat");
        Registry.register(Registries.BLOCK,mat,CULTIVATION_MEDITATION_MAT);
        Registry.register(Registries.ITEM,mat,CULTIVATION_MEDITATION_MAT_ITEM);
        CultivationCrafting.register();
    }

    private static final class MeditationMat extends Block {
        private static final VoxelShape PROFILE=Block.createCuboidShape(0,0,0,16,3.2,16);

        private MeditationMat(Settings settings){super(settings);}

        @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){
            return PROFILE;
        }

        @Override protected VoxelShape getCollisionShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){
            return PROFILE;
        }

        @Override protected ActionResult onUse(BlockState state,World world,BlockPos pos,PlayerEntity player,BlockHitResult hit){
            if(!player.isAlive()||player.isSpectator())return ActionResult.PASS;
            if(player instanceof ServerPlayerEntity serverPlayer && meditate!=null){
                // Vanilla has already validated this use against its server-side block and interaction reach.
                // Combat checks and seat lifecycle are handled by the authoritative meditation service.
                meditate.accept(serverPlayer,pos.toImmutable());
            }
            return ActionResult.success(world.isClient);
        }
    }
}
