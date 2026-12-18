package com.arcanaworld.mixin;
import com.arcanaworld.item.LoanComponents;
import com.arcanaworld.runtime.ArcanaRuntime;
import net.minecraft.item.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class LoanDurabilityMixin {
    @Inject(method="damage(ILnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/network/ServerPlayerEntity;Ljava/util/function/Consumer;)V",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$noLoanWear(int amount,ServerWorld world,ServerPlayerEntity owner,Consumer<Item> broken,CallbackInfo callback){
        if(ArcanaRuntime.enabled()&&LoanComponents.borrowed((ItemStack)(Object)this))callback.cancel();
    }
}
