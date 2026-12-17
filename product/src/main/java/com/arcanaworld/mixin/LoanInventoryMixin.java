package com.arcanaworld.mixin;

import com.arcanaworld.equipment.LoanPolicy;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInventory.class)
abstract class LoanInventoryMixin {
    @Shadow public int selectedSlot;
    @Shadow public abstract ItemStack getStack(int slot);
    @Inject(method="dropSelectedItem",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$denyLoanDrop(boolean entireStack,CallbackInfoReturnable<ItemStack> ci){
        if(LoanPolicy.borrowed(getStack(selectedSlot)))ci.setReturnValue(ItemStack.EMPTY);
    }
}
