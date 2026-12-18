package com.arcanaworld.validation;

import com.arcanaworld.runtime.ArcanaRuntime;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/** Embedded-player fixture only. Does not certify network transport or two real clients. */
public final class ValidationConnections implements ModInitializer {
    @Override public void onInitialize(){
        java.util.Map<java.util.UUID,String> acknowledged=new java.util.HashMap<>();
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->acknowledged.remove(handler.getPlayer().getUuid()));
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var player:server.getPlayerManager().getPlayerList()){
                var contract=ArcanaRuntime.helloContract(player);String token=contract.get("lease").getAsString();
                if(!token.equals(acknowledged.get(player.getUuid()))){ArcanaRuntime.acceptIntent(player,contract.toString());acknowledged.put(player.getUuid(),token);}
            }
        });
    }
}
