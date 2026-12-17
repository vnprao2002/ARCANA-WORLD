package com.arcanaworld.mixin;

import com.arcanaworld.combat.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(LivingEntity.class)
abstract class CombatControlMixin {
    @Inject(method="isImmobile",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$hardControl(CallbackInfoReturnable<Boolean> ci){
        if(EntityCombatStatuses.hardControlled((LivingEntity)(Object)this))ci.setReturnValue(true);
    }
    @ModifyVariable(method="travel",at=@At("HEAD"),argsOnly=true)
    private Vec3d arcanaworld$movementInput(Vec3d movement){
        var self=(LivingEntity)(Object)this;
        return EntityCombatStatuses.hardControlled(self)||EntityCombatStatuses.has(self,StatusKey.ROOTED)?Vec3d.ZERO:movement;
    }
    @Inject(method="jump",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$grounded(CallbackInfo ci){
        var self=(LivingEntity)(Object)this;
        if(EntityCombatStatuses.hardControlled(self)||EntityCombatStatuses.has(self,StatusKey.GROUNDED))ci.cancel();
    }
    @ModifyVariable(method="heal",at=@At("HEAD"),argsOnly=true)
    private float arcanaworld$healingReduction(float amount){return EntityCombatStatuses.healingAmount((LivingEntity)(Object)this,amount);}
}
