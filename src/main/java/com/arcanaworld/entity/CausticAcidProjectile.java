package com.arcanaworld.entity;
import net.minecraft.entity.*;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.hit.*;
import net.minecraft.world.World;

/** Ten-metre effect projectile; no invented direct acid damage. */
public final class CausticAcidProjectile extends ProjectileEntity {
    private double travelled;
    public CausticAcidProjectile(EntityType<? extends ProjectileEntity> type,World world){super(type,world);setNoGravity(true);}
    @Override protected void initDataTracker(DataTracker.Builder builder){}
    @Override public void tick(){
        super.tick();if(age>100||travelled>=10){discard();return;}
        var hit=ProjectileUtil.getCollision(this,this::canHit);if(hit.getType()!=HitResult.Type.MISS)onCollision(hit);
        if(isRemoved())return;var velocity=getVelocity();travelled+=velocity.length();setPosition(getPos().add(velocity));updateRotation();
    }
    @Override protected boolean canHit(Entity entity){
        if(!super.canHit(entity))return false;
        return !(getOwner() instanceof CausticSpiderEntity spider)||!spider.training()||entity.getUuid().equals(spider.trainingOwner());
    }
    @Override protected void onEntityHit(EntityHitResult result){
        super.onEntityHit(result);
        if(!getWorld().isClient&&result.getEntity() instanceof LivingEntity living)living.addStatusEffect(new StatusEffectInstance(com.arcanaworld.registry.ArcanaStatusEffects.ACID_CORROSION,70,0));
        discard();
    }
    @Override protected void onBlockHit(BlockHitResult hit){super.onBlockHit(hit);discard();}
    @Override public void writeCustomDataToNbt(NbtCompound tag){super.writeCustomDataToNbt(tag);tag.putDouble("Travelled",travelled);}
    @Override public void readCustomDataFromNbt(NbtCompound tag){super.readCustomDataFromNbt(tag);travelled=tag.getDouble("Travelled");if(!Double.isFinite(travelled)||travelled<0)throw new IllegalArgumentException("Invalid acid travel");}
}
