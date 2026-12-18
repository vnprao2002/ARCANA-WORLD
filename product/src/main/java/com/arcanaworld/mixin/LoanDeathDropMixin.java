package com.arcanaworld.mixin;

import com.arcanaworld.equipment.LoanPolicy;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
abstract class LoanDeathDropMixin {
    @Inject(method="dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$noLoanWorldItem(ItemStack stack,boolean random,boolean retainOwnership,CallbackInfoReturnable<ItemEntity> ci){
        if(LoanPolicy.borrowed(stack))ci.setReturnValue(null);
    }
}
