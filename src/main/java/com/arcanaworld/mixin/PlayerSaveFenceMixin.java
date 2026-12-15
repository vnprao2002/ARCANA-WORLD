package com.arcanaworld.mixin;

import com.arcanaworld.runtime.ArcanaRuntime;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManager.class)
public abstract class PlayerSaveFenceMixin {
    @Inject(method="savePlayerData",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$protectPendingTransaction(ServerPlayerEntity player,CallbackInfo ci){
        if(ArcanaRuntime.enabled()&&ArcanaRuntime.transactionStorageFenced())ci.cancel();
    }
}
