package com.arcanaworld.validation;

import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.network.RuntimeMessage;
import com.google.gson.JsonObject;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.text.Text;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** Optional client-only diagnostic mod, never bundled into the release mod. */
public final class ProtocolProbeClient implements ClientModInitializer {
    private JsonObject latest,remembered;private long request;
    @Override public void onInitializeClient(){
        RuntimeProtocolClient.diagnostics(message->{
            if(message.get("kind").getAsString().equals("hello"))latest=message.deepCopy();
            org.slf4j.LoggerFactory.getLogger("arcana-protocol-probe").info("[OWNER-LOCAL-S2C] {}",message);
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher,access)->dispatcher.register(literal("awprobe")
            .then(literal("state").executes(c->{c.getSource().sendFeedback(Text.literal("catalog="+RuntimeProtocolClient.catalogSize()+" owner="+RuntimeProtocolClient.ownerState()));return 1;}))
            .then(literal("remember").executes(c->{if(latest==null)return 0;remembered=ack(latest);c.getSource().sendFeedback(Text.literal("Remembered lease for stale replay after reload/dimension/reconnect"));return 1;}))
            .then(literal("stale").executes(c->{if(remembered==null)return 0;send(remembered);return 1;}))
            .then(literal("reject").executes(c->{if(latest==null)return 0;var j=ack(latest);j.addProperty("kind","cast");j.addProperty("requestId",++request);j.addProperty("slot",0);j.addProperty("x",0);j.addProperty("y",0);j.addProperty("z",1);send(j);return 1;}))));
    }
    private JsonObject ack(JsonObject hello){var j=hello.deepCopy();j.addProperty("kind","hello");return j;}
    private void send(JsonObject j){ClientPlayNetworking.send(new RuntimeMessage.Intent(j.toString()));}
}
