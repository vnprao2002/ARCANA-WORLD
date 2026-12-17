package com.arcanaworld.mixin;

import com.arcanaworld.magic.SpellPassives;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
abstract class PlayerAirControlMixin {
    @Inject(method="getOffGroundSpeed",at=@At("RETURN"),cancellable=true)
    private void arcanaworld$airControl(CallbackInfoReturnable<Float> ci){ci.setReturnValue(SpellPassives.airControl((PlayerEntity)(Object)this,ci.getReturnValue()));}
}
