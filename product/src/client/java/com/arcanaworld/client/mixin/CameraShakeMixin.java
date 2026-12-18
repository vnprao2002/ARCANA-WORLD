package com.arcanaworld.client.mixin;

import com.arcanaworld.client.HybridVfxEngine;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CameraShakeMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow public abstract float getYaw();
    @Shadow public abstract float getPitch();

    @Inject(method = "update", at = @At("TAIL"))
    private void arcanaworld$applyUltimateShake(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        float[] offset = HybridVfxEngine.cameraShakeOffset(tickDelta);
        if (offset[0] != 0f || offset[1] != 0f) {
            setRotation(getYaw() + offset[0], Math.clamp(getPitch() + offset[1], -90f, 90f));
        }
    }
}
