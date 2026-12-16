package com.arcanaworld.mixin;
import com.arcanaworld.runtime.ArcanaRuntime;

import com.arcanaworld.combat.LifesavingPriorityResolver;
import com.arcanaworld.mana.CombatStateTracker;
import com.arcanaworld.server.FireCombatHooks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
    @org.spongepowered.asm.mixin.Unique private boolean arcanaworld$runtimeCustomRescue;

    @Inject(method = "tryUseTotem", at = @At("HEAD"), cancellable = true)
    private void arcanaworld$runtimeFatalStage(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        arcanaworld$runtimeCustomRescue = false;
        if (!com.arcanaworld.runtime.ArcanaRuntime.enabled() || !((Object)this instanceof ServerPlayerEntity player)) return;
        int decision = com.arcanaworld.runtime.ArcanaRuntime.fatalRescue(player, source);
        if (decision >= 0) {
            arcanaworld$runtimeCustomRescue = decision == 1;
            cir.setReturnValue(decision == 1);
        }
    }

    @Inject(method = "tryUseTotem", at = @At("RETURN"))
    private void arcanaworld$runtimeTotemResult(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (com.arcanaworld.runtime.ArcanaRuntime.enabled() && !arcanaworld$runtimeCustomRescue
                && cir.getReturnValueZ() && (Object)this instanceof ServerPlayerEntity player) {
            com.arcanaworld.runtime.ArcanaRuntime.vanillaTotemSucceeded(player);
        }
    }

    @Inject(method = "damage", at = @At("RETURN"))
    private void arcanaworld$runtimeCombatTag(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (com.arcanaworld.runtime.ArcanaRuntime.enabled() && (Object)this instanceof ServerPlayerEntity player)
            com.arcanaworld.runtime.ArcanaRuntime.passiveAfterDamage(player,source,cir.getReturnValueZ());
        if (com.arcanaworld.runtime.ArcanaRuntime.enabled() && cir.getReturnValueZ())
            com.arcanaworld.runtime.ArcanaRuntime.combatDamage((LivingEntity)(Object)this, source);
    }

    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
    private float arcanaworld$modifyDamage(float amount, DamageSource source) {
        if (com.arcanaworld.runtime.ArcanaRuntime.enabled()) return com.arcanaworld.combat.SpearCombat.modify((LivingEntity)(Object)this,source,amount);
        LivingEntity self = (LivingEntity) (Object) this;

        // Combat State Tagging (IMP-014):
        // Deal damage: Tag attacker
        if (source.getAttacker() instanceof ServerPlayerEntity attacker && self != attacker) {
            if (!CombatStateTracker.isPureEnvironmentalDamage(source)) {
                CombatStateTracker.tagCombat(attacker);
            }
        }

        // Receive damage: Tag player victim
        if (self instanceof ServerPlayerEntity player) {
            if (!CombatStateTracker.isPureEnvironmentalDamage(source)) {
                CombatStateTracker.tagCombat(player);
            }
        }

        return FireCombatHooks.modifyDamage(self, source, amount);
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void arcanaworld$checkFatalDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (com.arcanaworld.runtime.ArcanaRuntime.enabled()) return;
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ServerPlayerEntity player && amount > 0 && player.getHealth() <= amount) {
            LifesavingPriorityResolver.LifesavingOutcome outcome =
                    LifesavingPriorityResolver.tryResolveFatalDamage(player, source, amount);
            if (outcome != LifesavingPriorityResolver.LifesavingOutcome.NONE) {
                // Lifesaving triggered: negate fatal strike
                cir.setReturnValue(false);
            }
        }
    }
}
