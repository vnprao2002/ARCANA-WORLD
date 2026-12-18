package com.arcanaworld.equipment;

import com.arcanaworld.ArcanaWorld;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkLevelType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

/** Preview slice for canonical construction_wand: stateless full blocks, no destruction or unknown claims. */
public final class ConstructionWand extends Item {
    private static final Identifier ID=Identifier.of("arcanaworld","construction_wand");
    // File04 §3.5 standard T2 tool durability.
    public static final Item ITEM=new ConstructionWand(new Item.Settings().maxDamage(750));
    private static final String CARRY="arcanaworld:construction_wear_carry";
    private static final String MSG="item.arcanaworld.construction_wand.";
    private static final TagKey<Block> DUNGEON=TagKey.of(RegistryKeys.BLOCK,Identifier.of("arcanaworld","dungeon_protected"));
    private static final ThreadLocal<Boolean> IN_WAND=ThreadLocal.withInitial(()->false);
    private static final Set<Block> MATERIALS=Set.of(
        Blocks.STONE,Blocks.SMOOTH_STONE,Blocks.COBBLESTONE,Blocks.STONE_BRICKS,Blocks.BRICKS,
        Blocks.ANDESITE,Blocks.POLISHED_ANDESITE,Blocks.DIORITE,Blocks.POLISHED_DIORITE,
        Blocks.GRANITE,Blocks.POLISHED_GRANITE,Blocks.TUFF,Blocks.POLISHED_TUFF,Blocks.TUFF_BRICKS,
        Blocks.COBBLED_DEEPSLATE,Blocks.POLISHED_DEEPSLATE,Blocks.DEEPSLATE_BRICKS,
        Blocks.OAK_PLANKS,Blocks.SPRUCE_PLANKS,Blocks.BIRCH_PLANKS,Blocks.JUNGLE_PLANKS,
        Blocks.ACACIA_PLANKS,Blocks.DARK_OAK_PLANKS,Blocks.MANGROVE_PLANKS,Blocks.CHERRY_PLANKS,Blocks.BAMBOO_PLANKS);
    private ConstructionWand(Settings settings){super(settings);}

    public static void register(){
        Registry.register(Registries.ITEM,ID,ITEM);
        ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP,Identifier.ofVanilla("tools_and_utilities")))
            .register(entries->entries.add(ITEM));
    }

    @Override public void appendTooltip(ItemStack stack,TooltipContext context,List<Text> lines,TooltipType type){
        lines.add(Text.translatable(MSG+"controls"));
        lines.add(Text.translatable(MSG+"limit"));
    }

    @Override public ActionResult useOnBlock(ItemUsageContext context){
        if(context.getHand()!=Hand.MAIN_HAND)return ActionResult.FAIL;
        if(context.getWorld().isClient())return ActionResult.SUCCESS;
        if(!(context.getWorld() instanceof ServerWorld world)||!(context.getPlayer() instanceof ServerPlayerEntity player)
            ||!world.getServer().isOnThread()||!player.isAlive()||player.isSpectator()||!player.canModifyBlocks()||IN_WAND.get())
            return ActionResult.FAIL;
        IN_WAND.set(true);
        try{
            return placeBatch(context,world,player);
        }finally{
            IN_WAND.remove();
        }
    }

    private ActionResult placeBatch(ItemUsageContext context,ServerWorld world,ServerPlayerEntity player){
        var wand=context.getStack();
        var selection=player.getOffHandStack();
        if(selection.isEmpty()||!(selection.getItem() instanceof BlockItem item)
            ||item.getClass()!=BlockItem.class||!MATERIALS.contains(item.getBlock())
            ||!ItemStack.areItemsAndComponentsEqual(selection,item.getDefaultStack()))
            return message(player,"material");
        var material=item.getBlock().getDefaultState();
        if(!material.getProperties().isEmpty()||material.hasBlockEntity()||material.isIn(DUNGEON))return message(player,"material");
        var label=selection.copyWithCount(1);
        int carry=readCarry(wand);
        if(carry<0)return message(player,"invalid_wear");
        int budget=ConstructionBatch.budget(stock(player,label),wand.getMaxDamage()-wand.getDamage(),carry);
        if(budget==0)return message(player,"spent");
        var anchor=context.getBlockPos().toImmutable();var face=context.getSide();var first=anchor.offset(face);
        if(!eligibleSupport(world,player,anchor,material,face)||!eligibleDestination(world,player,first))
            return message(player,"invalid_anchor");
        var facing=player.getHorizontalFacing();
        var u=face.getAxis().isVertical()?facing:
            face.getAxis()==facing.getAxis()?facing.rotateYClockwise():facing;
        var v=face.getAxis().isVertical()?u.rotateYClockwise():Direction.UP;
        var plan=ConstructionBatch.plan(player.isSneaking(),cell->
            eligibleSupport(world,player,anchor.offset(u,cell.u()).offset(v,cell.v()),material,face));

        int actual=0;
        for(var cell:plan){
            if(actual>=budget||!player.isAlive()||player.getWorld()!=world||player.getMainHandStack()!=wand)break;
            boolean origin=cell.u()==0&&cell.v()==0;
            var support=anchor.offset(u,cell.u()).offset(v,cell.v());
            var destination=support.offset(face);
            if(!eligibleSupport(world,player,support,material,face)||!eligibleDestination(world,player,destination)){
                if(origin)return message(player,"invalid_anchor");else continue;
            }
            var permit=authorize(player,world,support,destination,material,face);
            if(permit!=ConstructionProtection.Verdict.ALLOW){
                if(origin)return message(player,permit==ConstructionProtection.Verdict.UNSUPPORTED?"protection_unavailable":"denied");
                continue;
            }
            // An integration may have changed state while checking a claim. Resolve again, or skip.
            if(!player.isAlive()||player.getWorld()!=world||player.getMainHandStack()!=wand)break;
            if(!eligibleSupport(world,player,support,material,face)||!eligibleDestination(world,player,destination)){
                if(origin)return message(player,"invalid_anchor");else continue;
            }
            var supply=supply(player,label);
            if(supply==null)break;
            var source=supply.stack();
            var nativeHit=new BlockHitResult(Vec3d.ofCenter(support).add(unit(face).multiply(.5)),face,support,false);
            var detached=source.copyWithCount(1);
            var placement=new ItemPlacementContext(player,Hand.OFF_HAND,detached,nativeHit);
            if(!placement.getBlockPos().equals(destination)||!placement.canPlace()){
                if(origin)return message(player,"invalid_anchor");else continue;
            }
            // Reserve a real item on the server. BlockItem sees only the detached vanilla context,
            // so survival and creative are both charged once and unsuccessful cells are refunded.
            source.decrement(1);
            boolean placed;
            boolean failed=false;
            try{
                item.place(placement);
            }catch(RuntimeException error){
                ArcanaWorld.LOGGER.warn("Construction Wand native placement stopped at {}",destination,error);
                failed=true;
            }finally{
                placed=world.getBlockState(destination).isOf(material.getBlock());
                if(placed){
                    var wear=ConstructionBatch.wearAfter(carry,1);
                    wand.setDamage(wand.getDamage()+wear.damage());
                    carry=wear.carry();writeCarry(wand,carry);
                }else refund(player,supply,label);
                player.getInventory().markDirty();
            }
            if(placed)actual++;
            if(failed||origin&&!placed)break;
        }
        return actual==0?message(player,"nothing"):placed(player,actual);
    }

    private static ConstructionProtection.Verdict authorize(ServerPlayerEntity player,ServerWorld world,BlockPos support,
                                                              BlockPos destination,BlockState block,Direction face){
        try{
            var verdict=ConstructionProtection.check(player,world,support,destination,block);
            if(verdict!=ConstructionProtection.Verdict.ALLOW)return verdict;
            // Offer exact destination (not merely the clicked support) to Fabric protection hooks.
            var hit=new BlockHitResult(Vec3d.ofCenter(destination),face,destination,false);
            return UseBlockCallback.EVENT.invoker().interact(player,world,Hand.MAIN_HAND,hit)==ActionResult.PASS
                ?ConstructionProtection.Verdict.ALLOW:ConstructionProtection.Verdict.DENY;
        }catch(RuntimeException error){
            ArcanaWorld.LOGGER.warn("Construction Wand protection adapter refused a destination at {}",destination,error);
            return ConstructionProtection.Verdict.UNSUPPORTED;
        }
    }

    private static boolean eligibleSupport(ServerWorld world,ServerPlayerEntity player,BlockPos pos,BlockState material,Direction face){
        if(!loaded(world,pos)||!permitted(world,player,pos))return false;
        var state=world.getBlockState(pos);
        if(!state.isOf(material.getBlock())||state.hasBlockEntity()||state.isIn(DUNGEON)||world.getBlockEntity(pos)!=null)
            return false;
        float hard=state.getHardness(world,pos);
        return hard>=0&&hard<=30&&state.getFluidState().isEmpty()&&state.isSideSolidFullSquare(world,pos,face);
    }

    private static boolean eligibleDestination(ServerWorld world,ServerPlayerEntity player,BlockPos pos){
        if(!loaded(world,pos)||!loadedNeighborChunks(world,pos)||!permitted(world,player,pos))return false;
        var state=world.getBlockState(pos);
        return state.isAir()&&!state.isIn(DUNGEON)&&state.getFluidState().isEmpty()&&world.getBlockEntity(pos)==null;
    }

    private static boolean loaded(ServerWorld world,BlockPos position){
        return world.isInBuildLimit(position)&&world.getWorldBorder().contains(position)
            &&readyChunk(world,position.getX()>>4,position.getZ()>>4);
    }

    /** Native placement notifies adjacent block positions; don't place against unready chunk seams. */
    private static boolean loadedNeighborChunks(ServerWorld world,BlockPos position){
        if((position.getX()&15)>0&&(position.getX()&15)<15
            &&(position.getZ()&15)>0&&(position.getZ()&15)<15)return true;
        for(int x=(position.getX()-1)>>4;x<=(position.getX()+1)>>4;x++)
            for(int z=(position.getZ()-1)>>4;z<=(position.getZ()+1)>>4;z++)
                if(!readyChunk(world,x,z))return false;
        return true;
    }

    private static boolean readyChunk(ServerWorld world,int x,int z){
        return world.getChunkManager().isChunkLoaded(x,z)
            &&world.getChunkManager().getChunk(x,z,ChunkStatus.FULL,false) instanceof WorldChunk ready
            &&ready.getLevelType().isAfter(ChunkLevelType.BLOCK_TICKING);
    }

    private static boolean permitted(ServerWorld world,ServerPlayerEntity player,BlockPos position){
        var dimension=world.getRegistryKey().getValue().getPath();
        return !dimension.equals("rift_arena")&&!dimension.startsWith("rift_arena/")
            &&player.canInteractWithBlockAt(position,0)&&world.canPlayerModifyAt(player,position)&&player.canModifyAt(world,position);
    }

    private static Vec3d unit(Direction direction){
        return new Vec3d(direction.getOffsetX(),direction.getOffsetY(),direction.getOffsetZ());
    }
    private static boolean matches(ItemStack a,ItemStack b){
        return !a.isEmpty()&&ItemStack.areItemsAndComponentsEqual(a,b);
    }
    private static int stock(ServerPlayerEntity player,ItemStack label){
        int count=matches(player.getOffHandStack(),label)?player.getOffHandStack().getCount():0;
        var inventory=player.getInventory();
        for(int i=0;i<PlayerInventory.MAIN_SIZE&&count<ConstructionBatch.MAX_PLACEMENTS;i++){
            var stack=inventory.getStack(i);if(matches(stack,label))count+=stack.getCount();
        }
        return Math.min(ConstructionBatch.MAX_PLACEMENTS,count);
    }
    private record Supply(int slot,ItemStack stack){}
    private static Supply supply(ServerPlayerEntity player,ItemStack label){
        var offhand=player.getOffHandStack();
        if(matches(offhand,label))return new Supply(PlayerInventory.OFF_HAND_SLOT,offhand);
        for(int i=0;i<PlayerInventory.MAIN_SIZE;i++){
            var stack=player.getInventory().getStack(i);
            if(matches(stack,label))return new Supply(i,stack);
        }
        return null;
    }
    private static void refund(ServerPlayerEntity player,Supply source,ItemStack label){
        var inv=player.getInventory();
        var current=inv.getStack(source.slot());
        if(current.isEmpty()){
            inv.setStack(source.slot(),label.copy());
            return;
        }
        if(current==source.stack()&&matches(current,label)&&current.getCount()<label.getMaxCount()){
            current.increment(1);return;
        }
        var refund=label.copy();
        if(!inv.insertStack(refund)&&!refund.isEmpty())player.dropItem(refund,false);
    }
    private static int readCarry(ItemStack stack){
        var tag=stack.getOrDefault(DataComponentTypes.CUSTOM_DATA,NbtComponent.DEFAULT).copyNbt();
        if(!tag.contains(CARRY))return 0;
        if(!tag.contains(CARRY,NbtElement.INT_TYPE))return -1;
        int val=tag.getInt(CARRY);
        return val>=0&&val<ConstructionBatch.PLACEMENTS_PER_WEAR?val:-1;
    }
    private static void writeCarry(ItemStack stack,int carry){
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA,stack,tag->{if(carry==0)tag.remove(CARRY);else tag.putInt(CARRY,carry);});
    }
    private static ActionResult message(ServerPlayerEntity player,String reason){
        player.sendMessage(Text.translatable(MSG+reason),true);return ActionResult.FAIL;
    }
    private static ActionResult placed(ServerPlayerEntity player,int actual){
        player.sendMessage(Text.translatable(MSG+"placed",actual),true);return ActionResult.SUCCESS;
    }
}
