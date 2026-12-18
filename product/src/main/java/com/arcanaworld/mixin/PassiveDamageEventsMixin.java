package com.arcanaworld.mixin;

import com.arcanaworld.magic.SpellPassives;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class PassiveDamageEventsMixin {
    @Inject(method="damage",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$blockPeriodicFire(DamageSource source,float amount,CallbackInfoReturnable<Boolean> ci){
        // ON_FIRE is vanilla burning over time; IN_FIRE and LAVA remain dangerous.
        if(source.isOf(net.minecraft.entity.damage.DamageTypes.ON_FIRE)&&SpellPassives.blocksBurn((LivingEntity)(Object)this))
            ci.setReturnValue(false);
    }
    @Inject(method="damage",at=@At("HEAD"))
    private void arcanaworld$before(DamageSource source,float amount,CallbackInfoReturnable<Boolean> ci,@Share("arcanaHealthBefore") LocalFloatRef health){health.set(((LivingEntity)(Object)this).getHealth());}
    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="damage",
        at=@At(value="INVOKE",target="Lnet/minecraft/entity/LivingEntity;takeKnockback(DDD)V"))
    private void arcanaworld$nativeHitKnockback(LivingEntity target,double strength,double x,double z,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> vanilla,DamageSource source,float amount){
        vanilla.call(target,SpellPassives.enemyKnockback(target,source,strength),x,z);
    }
    @Inject(method="damage",at=@At("RETURN"))
    private void arcanaworld$after(DamageSource source,float amount,CallbackInfoReturnable<Boolean> ci,@Share("arcanaHealthBefore") LocalFloatRef health){
        SpellPassives.finishDamage((LivingEntity)(Object)this,source);
        if(ci.getReturnValue()&&(Object)this instanceof ServerPlayerEntity p)SpellPassives.afterEnemyDamage(p,source,health.get(),p.getHealth());
    }
    @Inject(method="getAttackDistanceScalingFactor",at=@At("RETURN"),cancellable=true)
    private void arcanaworld$veil(Entity observer,CallbackInfoReturnable<Double> ci){ci.setReturnValue(SpellPassives.detection((LivingEntity)(Object)this,observer,ci.getReturnValue()));}
}
