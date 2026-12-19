package com.arcanaworld.entities;

import com.arcanaworld.combat.NoncombatServiceNpc;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.*;
import net.minecraft.world.World;

/** Noncombat registration official. Interaction offers optional training; never grants a school. */
public final class ArcanaNpcEntity extends PathAwareEntity implements NoncombatServiceNpc {
    public ArcanaNpcEntity(EntityType<? extends ArcanaNpcEntity> type,World world){super(type,world);setPersistent();}
    public static DefaultAttributeContainer.Builder attributes(){return createMobAttributes();}
    @Override protected void initGoals(){goalSelector.add(0,new LookAtEntityGoal(this,PlayerEntity.class,6));}
    @Override public boolean isPushable(){return false;}
    @Override public boolean damage(DamageSource source,float amount){return false;}
    @Override protected ActionResult interactMob(PlayerEntity player,Hand hand){
        if(player instanceof ServerPlayerEntity serverPlayer)com.arcanaworld.training.OfficialInteraction.open(serverPlayer,this);
        return ActionResult.success(getWorld().isClient);
    }
}
