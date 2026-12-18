package com.arcanaworld.entity;
import net.minecraft.entity.*;
import net.minecraft.entity.data.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.world.World;

/** Non-combat registration role, with its own identity/presentation and no merchant/legacy engine. */
public final class RegistrationOfficialEntity extends Entity {
    private static final TrackedData<Long> INTERACTED=DataTracker.registerData(RegistrationOfficialEntity.class,TrackedDataHandlerRegistry.LONG);
    public RegistrationOfficialEntity(EntityType<? extends RegistrationOfficialEntity> type,World world){super(type,world);setNoGravity(true);}
    @Override protected void initDataTracker(DataTracker.Builder builder){builder.add(INTERACTED,-100L);}
    @Override public boolean canHit(){return true;}
    @Override public Text getName(){return Text.translatable("interface.arcanaworld.registration_official");}
    @Override public ActionResult interact(PlayerEntity player,Hand hand){
        if(!getWorld().isClient&&player instanceof ServerPlayerEntity serverPlayer){
            dataTracker.set(INTERACTED,getWorld().getTime());com.arcanaworld.runtime.ArcanaRuntime.openRegistration(serverPlayer,this);
        }
        return ActionResult.SUCCESS;
    }
    public float interactionSeconds(){return Math.max(0,(getWorld().getTime()-dataTracker.get(INTERACTED))/20f);}
    @Override protected void readCustomDataFromNbt(NbtCompound tag){}
    @Override protected void writeCustomDataToNbt(NbtCompound tag){tag.putString("Role","registration_official");}
}
