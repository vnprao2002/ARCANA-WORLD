package com.arcanaworld.equipment;

import com.arcanaworld.combat.ServerAttackIntents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;

/** Server derives the distance, weapon and attack window. No damage is read from a packet. */
public final class SpearCombat {
    private SpearCombat() {}

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerAttackIntents.clear());
        AttackEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if(player instanceof ServerPlayerEntity serverPlayer && !LoanPolicy.mayAttack(serverPlayer,player.getStackInHand(hand),target))return ActionResult.FAIL;
            if (!world.isClient && player.getMainHandStack().isOf(ProductItems.SPEAR)
                    && player.distanceTo(target) > 4.5) return ActionResult.FAIL;
            return ActionResult.PASS;
        });
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player,world,hand,hit)->
            LoanPolicy.borrowed(player.getStackInHand(hand))?ActionResult.FAIL:ActionResult.PASS);
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player,world,hand,target,hit)->
            LoanPolicy.borrowed(player.getStackInHand(hand))&&!(target instanceof com.arcanaworld.entities.ArcanaNpcEntity)?ActionResult.FAIL:ActionResult.PASS);
        net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((player,world,hand,pos,direction)->
            LoanPolicy.borrowed(player.getStackInHand(hand))?ActionResult.FAIL:ActionResult.PASS);
    }

    public static float scaleDamage(LivingEntity target, DamageSource source, float amount) {
        if(source.getAttacker() instanceof ServerPlayerEntity owner && source.isOf(DamageTypes.PLAYER_ATTACK)
                && !LoanPolicy.mayAttack(owner,owner.getMainHandStack(),target))return 0;
        if (!(source.getAttacker() instanceof ServerPlayerEntity wielder)
                || source.getSource() != wielder || !source.isOf(DamageTypes.PLAYER_ATTACK)
                || !wielder.getMainHandStack().isOf(ProductItems.SPEAR)) return amount;
        return (float) (amount * SpearDamage.multiplier(Math.sqrt(wielder.squaredDistanceTo(target)), wielder.getUuid(),
                ServerAttackIntents.active(target), target.getWorld().getTime()));
    }
}
