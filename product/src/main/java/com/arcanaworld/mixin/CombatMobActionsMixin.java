package com.arcanaworld.mixin;

import com.arcanaworld.combat.EntityCombatStatuses;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
abstract class CombatMobActionsMixin {
    @Inject(method="tryAttack",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$controlledAttack(Entity target,CallbackInfoReturnable<Boolean> ci){
        if(EntityCombatStatuses.hardControlled((MobEntity)(Object)this))ci.setReturnValue(false);
        var self=(MobEntity)(Object)this;
        double miss=com.arcanaworld.combat.CombatConditions.amount(self,com.arcanaworld.combat.CombatConditions.Kind.ACCURACY);
        if(miss>0&&self.getRandom().nextDouble()<miss)ci.setReturnValue(false);
    }
}
