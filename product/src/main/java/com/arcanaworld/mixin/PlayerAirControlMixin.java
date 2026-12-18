package com.arcanaworld.mixin;

import com.arcanaworld.magic.SpellPassives;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class PlayerAirControlMixin {
    @WrapOperation(method="applyMovementInput",at=@At(value="INVOKE",target="Lnet/minecraft/entity/LivingEntity;updateVelocity(FLnet/minecraft/util/math/Vec3d;)V"))
    private void arcanaworld$steerInput(LivingEntity actor,float speed,Vec3d input,Operation<Void> vanilla){
        var before=actor.getVelocity();
        vanilla.call(actor,speed,input);
        if(input.lengthSquared()>1e-8)SpellPassives.steerAir(actor,before);
    }
}
