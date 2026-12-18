package com.arcanaworld.magic;

import net.minecraft.server.network.ServerPlayerEntity;

/** Five contract boundaries; effect state is owned by one server service. */
public interface PassiveLifecycle {
    enum ResetReason { DEATH, LOGOUT, DIMENSION_CHANGE, RELOAD, SERVER_STOP }
    void activate(ServerPlayerEntity player);
    void suspend(ServerPlayerEntity player);
    void resume(ServerPlayerEntity player);
    void reset(ServerPlayerEntity player,ResetReason reason);
    void tick(); // only active timers/owned effects, never a scan of all world entities
}
