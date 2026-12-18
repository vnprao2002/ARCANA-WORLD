package com.arcanaworld.client.mixin;

import com.arcanaworld.client.vfx.SpellPerformance;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
abstract class PlayerCastingPose {
    @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
    private void arcanaPose(LivingEntity player,float step,float stride,float age,float yaw,float pitch,CallbackInfo ci){
        SpellPerformance.animate((PlayerEntityModel<?>)(Object)this,player,age);
    }
}
