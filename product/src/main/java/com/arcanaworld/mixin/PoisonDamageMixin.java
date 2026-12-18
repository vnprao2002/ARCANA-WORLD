package com.arcanaworld.mixin;

import com.arcanaworld.combat.ElementalResistance;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Vanilla poison has a generic MAGIC source; identify it at its source, not by guessing other magic. */
@Mixin(targets="net.minecraft.entity.effect.PoisonStatusEffect")
abstract class PoisonDamageMixin {
    @ModifyArg(method="applyUpdateEffect",at=@At(value="INVOKE",target="Lnet/minecraft/entity/LivingEntity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"),index=1)
    private float arcanaworld$poisonResistance(float amount,@Local(argsOnly=true) LivingEntity target) {
        return target instanceof ElementalResistance resistance?(float)(amount*resistance.incomingMultiplier("poison")):amount;
    }
}
