package com.arcanaworld.mixin;

import com.arcanaworld.runtime.ArcanaRuntime;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class PassiveKnockbackMixin {
    @ModifyVariable(method="takeKnockback",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private double arcanaworld$passiveKnockback(double strength){
        return ArcanaRuntime.enabled()&&(Object)this instanceof ServerPlayerEntity p?ArcanaRuntime.passiveKnockback(p,strength):strength;
    }
}
