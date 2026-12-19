package com.arcanaworld.progression;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Canonical material and craftable incense. Mineral acquisition is defined by the ore workstream. */
public final class CultivationCrafting {
    private static final BooleanProperty LIT=Properties.LIT;
    private static final Identifier RAW_ID=Identifier.of("arcanaworld","raw_aquamarine");
    private static final Identifier INCENSE_ID=Identifier.of("arcanaworld","qi_gathering_incense");
    private static final List<BlockPos> OFFSETS=offsets();
    public static final Item RAW_AQUAMARINE=new Item(new Item.Settings());
    public static final Block QI_GATHERING_INCENSE=new IncenseBlock(AbstractBlock.Settings.create()
        .mapColor(MapColor.BROWN).sounds(BlockSoundGroup.WOOD).strength(.2f).nonOpaque()
        .luminance(state->state.get(LIT)?6:0));
    public static final Item QI_GATHERING_INCENSE_ITEM=new BlockItem(QI_GATHERING_INCENSE,new Item.Settings());
    private static BlockEntityType<IncenseEntity> INCENSE_ENTITY;

    private CultivationCrafting(){}

    static void register(){
        Registry.register(Registries.ITEM,RAW_ID,RAW_AQUAMARINE);
        Registry.register(Registries.BLOCK,INCENSE_ID,QI_GATHERING_INCENSE);
        Registry.register(Registries.ITEM,INCENSE_ID,QI_GATHERING_INCENSE_ITEM);
        INCENSE_ENTITY=Registry.register(Registries.BLOCK_ENTITY_TYPE,INCENSE_ID,
            FabricBlockEntityTypeBuilder.create(IncenseEntity::new,QI_GATHERING_INCENSE).build());
    }

    private static long now(ServerWorld world){return world.getServer().getOverworld().getTime();}

    private static List<BlockPos> offsets(){
        var out=new ArrayList<BlockPos>();
        int r=CultivationAuraRules.RANGE;
        for(int x=-r;x<=r;x++)for(int y=-r;y<=r;y++)for(int z=-r;z<=r;z++)
            if(CultivationAuraRules.withinRange(x,y,z))out.add(new BlockPos(x,y,z));
        // Favour nearby sources. The effect strength is identical regardless of the winner.
        out.sort(java.util.Comparator.comparingInt(p->p.getX()*p.getX()+p.getY()*p.getY()+p.getZ()*p.getZ()));
        return List.copyOf(out);
    }

    /** Cache scoped to one meditation session. A known source is rechecked every tick without loading chunks. */
    static final class IncenseSearch {
        private BlockPos cached;
        private long nextScan;

        boolean active(ServerWorld world,BlockPos mat,long time){
            if(cached!=null){
                if(isActiveAt(world,cached,time))return true;
                // Burning source broke, expired or unloaded. Check other nearby sources immediately.
                cached=null;
                nextScan=time;
            }
            if(time<nextScan)return false;
            nextScan=time+20;
            for(var offset:OFFSETS){
                BlockPos candidate=mat.add(offset);
                if(isActiveAt(world,candidate,time)){cached=candidate;return true;}
            }
            return false;
        }
    }

    private static boolean isActiveAt(ServerWorld world,BlockPos pos,long time){
        if(!world.isChunkLoaded(pos))return false;
        var state=world.getBlockState(pos);
        return state.isOf(QI_GATHERING_INCENSE)&&state.get(LIT)
            &&world.getBlockEntity(pos) instanceof IncenseEntity e&&CultivationAuraRules.burning(e.until,time);
    }

    private static final class IncenseBlock extends BlockWithEntity {
        private static final MapCodec<IncenseBlock> CODEC=createCodec(IncenseBlock::new);
        private static final VoxelShape PROFILE=Block.createCuboidShape(4,0,4,12,11,12);
        private IncenseBlock(Settings settings){
            super(settings);
            setDefaultState(getStateManager().getDefaultState().with(LIT,false));
        }
        @Override protected MapCodec<? extends BlockWithEntity> getCodec(){return CODEC;}
        @Override protected BlockRenderType getRenderType(BlockState state){return BlockRenderType.MODEL;}
        @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder){builder.add(LIT);}
        @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){return PROFILE;}
        @Override public BlockEntity createBlockEntity(BlockPos pos,BlockState state){return new IncenseEntity(pos,state);}
        @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world,BlockState state,BlockEntityType<T> type){
            return world.isClient||!state.get(LIT)?null:validateTicker(type,INCENSE_ENTITY,IncenseEntity::tick);
        }

        @Override protected ItemActionResult onUseWithItem(ItemStack stack,BlockState state,World world,BlockPos pos,
                PlayerEntity player,Hand hand,BlockHitResult hit){
            if(!stack.isOf(Items.FLINT_AND_STEEL)||state.get(LIT)||player.isSpectator())
                return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if(world instanceof ServerWorld server){
                if(!server.canPlayerModifyAt(player,pos)||!(server.getBlockEntity(pos) instanceof IncenseEntity entity))
                    return ItemActionResult.FAIL;
                long end=now(server)+CultivationAuraRules.BURN_TICKS;
                if(!server.setBlockState(pos,state.with(LIT,true),Block.NOTIFY_ALL))return ItemActionResult.FAIL;
                entity.start(end);
                stack.damage(1,player,hand==Hand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND);
                server.playSound(null,pos,SoundEvents.ITEM_FLINTANDSTEEL_USE,SoundCategory.BLOCKS,.65f,1.1f);
            }
            return ItemActionResult.success(world.isClient);
        }
    }

    private static final class IncenseEntity extends BlockEntity {
        private long until;
        private IncenseEntity(BlockPos pos,BlockState state){super(INCENSE_ENTITY,pos,state);}
        private void start(long end){until=end;markDirty();}

        private static void tick(World world,BlockPos pos,BlockState state,IncenseEntity incense){
            if(!(world instanceof ServerWorld server))return;
            long time=now(server);
            if(!CultivationAuraRules.burning(incense.until,time)){
                // A whole stick is consumed; no unlit stack is recovered from a burned or invalid marker.
                server.removeBlock(pos,false);
            }else if((time+Math.floorMod(pos.asLong(),17))%20==0){
                server.spawnParticles(ParticleTypes.SMOKE,pos.getX()+.53,pos.getY()+.71,pos.getZ()+.47,
                    2,.055,.045,.055,.006);
            }
        }
        @Override protected void writeNbt(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
            super.writeNbt(nbt,lookup);
            nbt.putLong("burn_end",until);
        }
        @Override protected void readNbt(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
            super.readNbt(nbt,lookup);
            until=Math.max(0,nbt.getLong("burn_end"));
        }
    }
}
