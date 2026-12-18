package com.arcanaworld.combat;

import com.arcanaworld.item.ArcanaSpearItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;

/** Applied before armor, once to an actual physical player strike. */
public final class SpearCombat {
    public static float modify(LivingEntity victim,DamageSource source,float amount){
        if(!source.isOf(DamageTypes.PLAYER_ATTACK)||!(source.getAttacker() instanceof LivingEntity attacker)
                ||!(attacker.getMainHandStack().getItem() instanceof ArcanaSpearItem))return amount;
        return amount*multiplier(attacker.squaredDistanceTo(victim),victim instanceof ChargeState motion&&motion.chargingOrLeaping());
    }
    public static float multiplier(double distanceSquared,boolean charging){return (distanceSquared<1.8*1.8?.8f:1)*(charging?1.25f:1);}
    private SpearCombat(){}
}
