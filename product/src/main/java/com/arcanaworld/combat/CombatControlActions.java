package com.arcanaworld.combat;

import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

/** Action gates are shared across skills/items; rooted alone never disables attacks. */
public final class CombatControlActions {
    private CombatControlActions(){}
    public static void register(){
        AttackEntityCallback.EVENT.register((player,world,hand,target,hit)->EntityCombatStatuses.hardControlled(player)?ActionResult.FAIL:ActionResult.PASS);
        AttackBlockCallback.EVENT.register((player,world,hand,pos,direction)->EntityCombatStatuses.hardControlled(player)?ActionResult.FAIL:ActionResult.PASS);
        UseBlockCallback.EVENT.register((player,world,hand,hit)->EntityCombatStatuses.hardControlled(player)?ActionResult.FAIL:ActionResult.PASS);
        UseEntityCallback.EVENT.register((player,world,hand,target,hit)->EntityCombatStatuses.hardControlled(player)?ActionResult.FAIL:ActionResult.PASS);
        UseItemCallback.EVENT.register((player,world,hand)->EntityCombatStatuses.hardControlled(player)?TypedActionResult.fail(player.getStackInHand(hand)):TypedActionResult.pass(player.getStackInHand(hand)));
    }
}
