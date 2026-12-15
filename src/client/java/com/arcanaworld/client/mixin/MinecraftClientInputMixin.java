package com.arcanaworld.client.mixin;

import com.arcanaworld.client.ArcanaWorldClient;
import com.arcanaworld.client.ArcanaClientState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents Q from dropping the held item when it is also the Arcana slot-one key,
 * while letting {@link ArcanaWorldClient} handle hold-to-preview and release-to-cast uniformly.
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientInputMixin {
    @Inject(method = "handleInputEvents", at = @At("HEAD"))
    private void arcanaworld$consumeDropWhenCasting(CallbackInfo callbackInfo) {
        // Disabled per Owner Directive: Old Q/R/F skill casting hotkeys removed.
    }
}
