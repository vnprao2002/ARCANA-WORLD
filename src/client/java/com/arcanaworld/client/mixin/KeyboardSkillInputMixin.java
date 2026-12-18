package com.arcanaworld.client.mixin;
import com.arcanaworld.client.gui.CombatControls;
import com.arcanaworld.runtime.ArcanaRuntime;
import net.minecraft.client.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Native input adapter only; the legacy input handler remains disabled in the remake profile. */
@Mixin(Keyboard.class)
public abstract class KeyboardSkillInputMixin {
    @Shadow @Final private MinecraftClient client;
    @Inject(method="onKey",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$skillKey(long window,int key,int scancode,int action,int modifiers,CallbackInfo callback){
        if(ArcanaRuntime.enabled()&&window==client.getWindow().getHandle()&&CombatControls.handleKey(key,scancode,action,modifiers))callback.cancel();
    }
}
