package com.arcanaworld.mixin;

import com.arcanaworld.training.InventoryReceipts;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
abstract class PlayerReceiptCopyMixin {
    @Inject(method="copyFrom",at=@At("TAIL"))
    private void arcanaworld$copyReceipts(ServerPlayerEntity oldPlayer,boolean alive,CallbackInfo ci){
        var next=((InventoryReceipts)this).arcanaInventoryReceipts();next.clear();
        next.addAll(((InventoryReceipts)oldPlayer).arcanaInventoryReceipts());
    }
}
