package com.arcanaworld.client;
import com.arcanaworld.magic.CastService;
import com.arcanaworld.network.EventWindow;
import com.arcanaworld.network.RuntimeMessage;

import com.google.gson.*;
import net.fabricmc.fabric.api.client.networking.v1.*;
import java.util.*;

/** Foundation handshake only: no legacy keybinds, state, fake casts, or renderer buffers. */
public final class RuntimeProtocolClient {
    private static UUID session;private static long revision,estimatedTick;
    private static EventWindow events;private static final Map<String,JsonObject> pendingCatalog=new HashMap<>();
    private static Map<String,JsonObject> catalog=Map.of();private static JsonObject ownerState=new JsonObject();
    public static int catalogSize(){return catalog.size();}
    public static JsonObject ownerState(){return ownerState.deepCopy();}
    private static java.util.function.Consumer<JsonObject> diagnostics=message->{};
    /** Read-only owner-local diagnostic observer; the optional dev probe supplies the implementation. */
    public static void diagnostics(java.util.function.Consumer<JsonObject> observer){diagnostics=Objects.requireNonNull(observer);}
    public static void initialize(){
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{session=null;events=null;catalog=Map.of();pendingCatalog.clear();ownerState=new JsonObject();});
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client->{if(session!=null)estimatedTick++;});
        ClientPlayNetworking.registerGlobalReceiver(RuntimeMessage.S2C,(packet,context)->context.client().execute(()->{
            JsonObject hello=JsonParser.parseString(packet.json()).getAsJsonObject();
            diagnostics.accept(hello.deepCopy());
            String kind=hello.get("kind").getAsString();
            if(kind.equals("catalog")){
                if(hello.get("revision").getAsLong()!=revision)throw new IllegalStateException("Catalog revision mismatch");
                for(JsonElement item:hello.getAsJsonArray("skills")){var skill=item.getAsJsonObject();if(pendingCatalog.putIfAbsent(skill.get("id").getAsString(),skill.deepCopy())!=null)throw new IllegalStateException("Duplicate public skill");}
                if(pendingCatalog.size()>68)throw new IllegalStateException("Public catalog overflow");if(pendingCatalog.size()==68)catalog=Map.copyOf(pendingCatalog);return;
            }
            if(kind.equals("state")){ownerState=hello.deepCopy();return;}
            if(kind.equals("event")){if(events==null)return;long tick=hello.get("tick").getAsLong();estimatedTick=Math.max(estimatedTick,tick);
                events.accept(new CastService.Event(new CastService.Identity(UUID.fromString(hello.get("session").getAsString()),hello.get("cast").getAsLong()),hello.get("event").getAsLong(),hello.get("sequence").getAsInt(),hello.get("dimension").getAsString(),hello.get("skill").getAsString(),CastService.Phase.valueOf(hello.get("phase").getAsString()),tick),estimatedTick);return;}
            if(!kind.equals("hello")||hello.get("protocol").getAsInt()!=1)throw new IllegalStateException("Unsupported Arcana protocol");
            session=UUID.fromString(hello.get("session").getAsString());revision=hello.get("revision").getAsLong();estimatedTick=hello.get("tick").getAsLong();pendingCatalog.clear();catalog=Map.of();ownerState=new JsonObject();
            events=new EventWindow(session,hello.get("dimension").getAsString(),2048,200);
            JsonObject ack=new JsonObject();ack.addProperty("kind","hello");ack.addProperty("protocol",1);ack.addProperty("session",hello.get("session").getAsString());
            ack.addProperty("lease",hello.get("lease").getAsString());ack.addProperty("revision",revision);ack.addProperty("dimension",hello.get("dimension").getAsString());
            ClientPlayNetworking.send(new RuntimeMessage.Intent(ack.toString()));
        }));
    }
    private RuntimeProtocolClient(){}
}
