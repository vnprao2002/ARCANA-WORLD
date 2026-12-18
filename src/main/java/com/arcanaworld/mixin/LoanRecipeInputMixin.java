package com.arcanaworld.mixin;
import com.arcanaworld.item.LoanComponents;
import com.arcanaworld.runtime.ArcanaRuntime;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeMatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeMatcher.class)
public abstract class LoanRecipeInputMixin {
    @Inject(method="addInput(Lnet/minecraft/item/ItemStack;I)V",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$excludeLoanIngredients(ItemStack stack,int maxCount,CallbackInfo callback){
        if(ArcanaRuntime.enabled()&&LoanComponents.borrowed(stack))callback.cancel();
    }
}
