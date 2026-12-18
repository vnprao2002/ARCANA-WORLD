package com.arcanaworld.mixin;

import com.arcanaworld.runtime.ArcanaRuntime;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerShieldDamageMixin {
    @Unique private float arcanaworld$healthBefore;

    @Inject(method = "applyDamage", at = @At("HEAD"))
    private void arcanaworld$before(DamageSource source, float amount, CallbackInfo ci) {
        arcanaworld$healthBefore = ((PlayerEntity)(Object)this).getHealth();
    }

    // PlayerEntity overrides LivingEntity.applyDamage. This is after armor/effects,
    // before Vanilla absorption and before health/fatal resolution.
    @ModifyExpressionValue(method = "applyDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;modifyAppliedDamage(Lnet/minecraft/entity/damage/DamageSource;F)F"))
    private float arcanaworld$absorb(float amount, DamageSource source) {
        if (ArcanaRuntime.enabled() && (Object)this instanceof ServerPlayerEntity player)
            return ArcanaRuntime.absorbLastStand(player, source, amount);
        return amount;
    }

    @Inject(method = "applyDamage", at = @At("RETURN"))
    private void arcanaworld$after(DamageSource source, float amount, CallbackInfo ci) {
        if (ArcanaRuntime.enabled() && (Object)this instanceof ServerPlayerEntity player)
            ArcanaRuntime.triggerLastStand(player, arcanaworld$healthBefore);
    }
}
