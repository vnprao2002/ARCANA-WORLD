package com.arcanaworld.mixin;

import com.arcanaworld.magic.SpellPassives;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LightRescueMixin {
    @Inject(method="tryUseTotem",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$preTotemLightRescue(DamageSource source,CallbackInfoReturnable<Boolean> result){
        if(!((Object)this instanceof ServerPlayerEntity player))return;
        switch(SpellPassives.tryLightRescue(player,source)){
            case RESCUED->result.setReturnValue(true);
            case LOCKED_OUT->result.setReturnValue(false);
            case PASS->{}
        }
    }
}
