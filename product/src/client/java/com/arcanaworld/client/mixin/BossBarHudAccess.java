package com.arcanaworld.client.mixin;

import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read-only layout guard; never replaces or mutates vanilla boss bars. */
@Mixin(BossBarHud.class)
public interface BossBarHudAccess {
    @Accessor("bossBars") Map<UUID,ClientBossBar> arcanaBossBars();
}
