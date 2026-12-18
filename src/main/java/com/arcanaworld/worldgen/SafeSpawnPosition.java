package com.arcanaworld.worldgen;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.world.Heightmap;
import java.util.Optional;

/** Finds existing walkable ground; never constructs an arena or edits terrain. */
public final class SafeSpawnPosition {
    public static Optional<Vec3d> find(ServerWorld world,BlockPos origin,float width,float height,int minimum,int maximum){
        for(int radius=minimum;radius<=maximum;radius++)for(int side=0;side<8;side++){
            double angle=side*Math.PI/4;int dx=(int)Math.round(Math.cos(angle)*radius),dz=(int)Math.round(Math.sin(angle)*radius);
            var pos=world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,origin.add(dx,0,dz));var ground=world.getBlockState(pos.down());
            if(!world.getWorldBorder().contains(pos)||!ground.isSolidBlock(world,pos.down())||!world.getFluidState(pos).isEmpty()||!world.getFluidState(pos.down()).isEmpty())continue;
            if(ground.isOf(Blocks.MAGMA_BLOCK)||ground.isOf(Blocks.CACTUS)||ground.isOf(Blocks.CAMPFIRE)||ground.isOf(Blocks.SOUL_CAMPFIRE)||ground.isOf(Blocks.POWDER_SNOW))continue;
            var point=Vec3d.ofBottomCenter(pos);var box=new Box(point.x-width/2,point.y,point.z-width/2,point.x+width/2,point.y+height,point.z+width/2);
            if(world.isSpaceEmpty(box))return Optional.of(point);
        }return Optional.empty();
    }
    private SafeSpawnPosition(){}
}
