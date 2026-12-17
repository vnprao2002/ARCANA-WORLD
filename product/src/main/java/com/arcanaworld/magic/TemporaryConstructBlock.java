package com.arcanaworld.magic;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Technical reversible construct, not a new item or permanent terrain material. */
public final class TemporaryConstructBlock extends BlockWithEntity {
    public static final IntProperty STYLE=IntProperty.of("style",0,3);
    public static final MapCodec<TemporaryConstructBlock> CODEC=createCodec(TemporaryConstructBlock::new);
    public TemporaryConstructBlock(Settings settings){super(settings);setDefaultState(getStateManager().getDefaultState().with(STYLE,0));}
    @Override protected MapCodec<? extends BlockWithEntity> getCodec(){return CODEC;}
    @Override protected BlockRenderType getRenderType(BlockState state){return BlockRenderType.MODEL;}
    @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder){builder.add(STYLE);}
    @Override public BlockEntity createBlockEntity(BlockPos pos,BlockState state){return new TemporaryConstructEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world,BlockState state,BlockEntityType<T> type){
        return world.isClient?null:validateTicker(type,TemporaryConstructs.ENTITY_TYPE,TemporaryConstructEntity::tick);
    }
}
