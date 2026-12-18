package com.arcanaworld.mixin;

import com.arcanaworld.magic.SpellPassives;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Block ignition, not the source's direct damage. Existing burn cleanup is server-owned. */
@Mixin(Entity.class)
abstract class WaterFireStatusMixin {
    @Inject(method="setFireTicks",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$preventIgnition(int ticks,CallbackInfo callback){
        if(ticks>0&&(Object)this instanceof ServerPlayerEntity player&&SpellPassives.blocksBurn(player)){
            callback.cancel();
            SpellPassives.waterSteam(player);
        }
    }
}
