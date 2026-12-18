package com.arcanaworld.validation.mixin;

import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Dev-only invocation of Vanilla's actual player save, independent of test-server player lists. */
@Mixin(PlayerManager.class)
public interface PlayerSaveInvoker {
    @Invoker("savePlayerData") void arcanaworld$savePlayer(ServerPlayerEntity player);
}
