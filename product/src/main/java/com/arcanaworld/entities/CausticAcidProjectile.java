package com.arcanaworld.entities;

import com.arcanaworld.combat.AcidEffects;
import com.arcanaworld.equipment.ProductItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** File08: debuff-only acid. Range is measured from launch; unloaded chunks are never loaded. */
public final class CausticAcidProjectile extends ThrownItemEntity {
    private Vec3d launch;
    public CausticAcidProjectile(EntityType<? extends CausticAcidProjectile> type,World world){super(type,world);}
    public CausticAcidProjectile(LivingEntity owner,Vec3d target) {
        super(ProductEntities.CAUSTIC_ACID_PROJECTILE,owner,owner.getWorld());
        launch=getPos();setNoGravity(true);
        // Maximum-range flight time equals the authored telegraph window; no extra damage scalar.
        double speed=SpiderDefinition.CURRENT.acid_range()/SpiderDefinition.CURRENT.telegraph_ticks();
        setVelocity(target.subtract(launch).normalize().multiply(speed));
    }
    @Override protected Item getDefaultItem(){return ProductItems.CAUSTIC_MUSHROOM_EXTRACT;}
    @Override public void tick() {
        if(launch==null)launch=getPos();
        if(!getWorld().isClient && (!getWorld().isChunkLoaded(getBlockPos()) || age>100
                || getPos().squaredDistanceTo(launch)>SpiderDefinition.CURRENT.acid_range()*SpiderDefinition.CURRENT.acid_range())) {discard();return;}
        super.tick();
    }
    @Override protected void onEntityHit(EntityHitResult hit) {
        if(!getWorld().isClient && hit.getEntity() instanceof LivingEntity target && target!=getOwner()) {
            if(getOwner() instanceof CausticSpiderEntity spider && !spider.mayAttack(target))return;
            if(getOwner() instanceof LivingEntity attacker)com.arcanaworld.player.ArcanaServer.enemyContact(attacker,target);
            AcidEffects.apply(target,SpiderDefinition.CURRENT.acid_duration_ticks());
        }
    }
    @Override protected void onCollision(HitResult hit){super.onCollision(hit);if(!getWorld().isClient)discard();}
    @Override public void writeCustomDataToNbt(NbtCompound nbt){super.writeCustomDataToNbt(nbt);if(launch!=null){nbt.putDouble("launch_x",launch.x);nbt.putDouble("launch_y",launch.y);nbt.putDouble("launch_z",launch.z);}}
    @Override public void readCustomDataFromNbt(NbtCompound nbt){super.readCustomDataFromNbt(nbt);if(nbt.contains("launch_x"))launch=new Vec3d(nbt.getDouble("launch_x"),nbt.getDouble("launch_y"),nbt.getDouble("launch_z"));}
}
