package com.arcanaworld.mixin;
import com.arcanaworld.item.LoanComponents;
import com.arcanaworld.runtime.ArcanaRuntime;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInventory.class)
public abstract class LoanDropMixin {
    @Shadow public abstract ItemStack getMainHandStack();
    @Inject(method="dropSelectedItem",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$keepLoanBeforeSplit(boolean entireStack,CallbackInfoReturnable<ItemStack> callback){
        if(ArcanaRuntime.enabled()&&LoanComponents.borrowed(getMainHandStack()))callback.setReturnValue(ItemStack.EMPTY);
    }
}
