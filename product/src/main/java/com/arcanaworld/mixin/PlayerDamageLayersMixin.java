package com.arcanaworld.mixin;

import com.arcanaworld.combat.DamageLayers;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(PlayerEntity.class)
abstract class PlayerDamageLayersMixin {
    @ModifyExpressionValue(method="applyDamage",at=@At(value="INVOKE",target="Lnet/minecraft/entity/player/PlayerEntity;modifyAppliedDamage(Lnet/minecraft/entity/damage/DamageSource;F)F"))
    private float arcanaworld$layers(float amount,@Local(argsOnly=true) DamageSource source){return DamageLayers.afterEffects((PlayerEntity)(Object)this,source,amount);}
    @ModifyExpressionValue(method="applyDamage",at=@At(value="INVOKE",target="Lnet/minecraft/entity/player/PlayerEntity;getAbsorptionAmount()F",ordinal=0))
    private float arcanaworld$absorption(float amount,@Local(argsOnly=true) DamageSource source){return DamageLayers.equivalentAbsorption(amount,source);}
    @ModifyArg(method="applyDamage",at=@At(value="INVOKE",target="Lnet/minecraft/entity/player/PlayerEntity;setAbsorptionAmount(F)V",ordinal=0),index=0)
    private float arcanaworld$remaining(float amount,@Local(argsOnly=true) DamageSource source){return DamageLayers.remainingAbsorption((PlayerEntity)(Object)this,amount,source);}
}
