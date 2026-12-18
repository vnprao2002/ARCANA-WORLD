package com.arcanaworld.client.mixin;

import java.util.List;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Read-only reservation for vanilla chat; never moves or draws its contents. */
@Mixin(ChatHud.class)
public interface ChatHudAccess {
    @Accessor("visibleMessages") List<ChatHudLine.Visible> arcanaVisibleMessages();
    @Accessor("scrolledLines") int arcanaScrolledLines();
    @Invoker("getLineHeight") int arcanaLineHeight();
}
