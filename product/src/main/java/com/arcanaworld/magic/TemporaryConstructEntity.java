package com.arcanaworld.magic;

import java.util.UUID;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.*;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class TemporaryConstructEntity extends BlockEntity {
    BlockState original=Blocks.AIR.getDefaultState();UUID cast,owner;long expiry;
    public TemporaryConstructEntity(BlockPos pos,BlockState state){super(TemporaryConstructs.ENTITY_TYPE,pos,state);}
    void initialize(BlockState original,UUID cast,UUID owner,long expiry){this.original=original;this.cast=cast;this.owner=owner;this.expiry=expiry;markDirty();}
    @Override protected void writeNbt(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        super.writeNbt(nbt,lookup);nbt.put("original",NbtHelper.fromBlockState(original));nbt.putLong("expiry",expiry);
        if(cast!=null)nbt.putUuid("cast",cast);if(owner!=null)nbt.putUuid("owner",owner);
    }
    @Override protected void readNbt(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        super.readNbt(nbt,lookup);original=NbtHelper.toBlockState(lookup.getWrapperOrThrow(net.minecraft.registry.RegistryKeys.BLOCK),nbt.getCompound("original"));
        cast=nbt.containsUuid("cast")?nbt.getUuid("cast"):null;owner=nbt.containsUuid("owner")?nbt.getUuid("owner"):null;expiry=nbt.getLong("expiry");
    }
    public static void tick(World world,BlockPos pos,BlockState state,TemporaryConstructEntity entity){
        if(!(world instanceof net.minecraft.server.world.ServerWorld serverWorld))return;
        var player=entity.owner==null?null:world.getServer().getPlayerManager().getPlayer(entity.owner);
        if(entity.cast==null||world.getServer().getOverworld().getTime()>=entity.expiry||player==null||player.getWorld()!=world)
            TemporaryConstructs.restore(serverWorld,pos,entity.original);
    }
}
