package com.arcanaworld.client;
import com.arcanaworld.magic.CastService;
import com.arcanaworld.network.EventWindow;
import com.arcanaworld.network.RuntimeMessage;

import com.google.gson.*;
import net.fabricmc.fabric.api.client.networking.v1.*;
import java.util.*;

/** Foundation handshake only: no legacy keybinds, state, fake casts, or renderer buffers. */
public final class RuntimeProtocolClient {
    private static UUID session,lease;private static long revision,estimatedTick,requestSequence;
    private static EventWindow events;private static final Map<String,JsonObject> pendingCatalog=new HashMap<>();
    private static Map<String,JsonObject> catalog=Map.of();private static JsonObject ownerState=new JsonObject();
    public static int catalogSize(){return catalog.size();}
    public static JsonObject skill(String id){var value=catalog.get(id);return value==null?new JsonObject():value.deepCopy();}
    public static JsonObject ownerState(){return ownerState.deepCopy();}
    public static long serverTick(){return estimatedTick;}
    private static java.util.function.Consumer<JsonObject> registrationView=message->{};
    public static void registrationView(java.util.function.Consumer<JsonObject> observer){registrationView=Objects.requireNonNull(observer);}
    public static boolean sendIntent(JsonObject intent){
        if(session==null||lease==null||net.minecraft.client.MinecraftClient.getInstance().getNetworkHandler()==null)return false;
        intent=intent.deepCopy();intent.addProperty("session",session.toString());intent.addProperty("lease",lease.toString());intent.addProperty("revision",revision);
        ClientPlayNetworking.send(new RuntimeMessage.Intent(intent.toString()));return true;
    }
    public static boolean cast(int slot,net.minecraft.util.math.Vec3d aim){
        var intent=new JsonObject();intent.addProperty("kind","cast");intent.addProperty("requestId",++requestSequence);intent.addProperty("slot",slot);
        intent.addProperty("x",aim.x);intent.addProperty("y",aim.y);intent.addProperty("z",aim.z);return sendIntent(intent);
    }
    private static java.util.function.Consumer<JsonObject> diagnostics=message->{};
    private static java.util.function.Consumer<JsonObject> visualEvents=message->{};
    public static void visualEvents(java.util.function.Consumer<JsonObject> observer){visualEvents=Objects.requireNonNull(observer);}
    /** Read-only owner-local diagnostic observer; the optional dev probe supplies the implementation. */
    public static void diagnostics(java.util.function.Consumer<JsonObject> observer){diagnostics=Objects.requireNonNull(observer);}
    public static void initialize(){
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{session=null;lease=null;requestSequence=0;events=null;catalog=Map.of();pendingCatalog.clear();ownerState=new JsonObject();});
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
            if(kind.equals("state")){ownerState=hello.deepCopy();if(hello.has("tick"))estimatedTick=Math.max(estimatedTick,hello.get("tick").getAsLong());return;}
            if(kind.equals("onboarding")){registrationView.accept(hello.deepCopy());return;}
            if(kind.equals("cast_result")){if(!hello.get("accepted").getAsBoolean()&&!hello.get("reason").getAsString().equals("COOLDOWN")&&context.client().player!=null)context.client().player.sendMessage(net.minecraft.text.Text.translatable("interface.arcanaworld.cast_rejected."+hello.get("reason").getAsString().toLowerCase(java.util.Locale.ROOT)),true);return;}
            if(kind.equals("event")){if(events==null)return;long tick=hello.get("tick").getAsLong();estimatedTick=Math.max(estimatedTick,tick);
                if(events.accept(new CastService.Event(new CastService.Identity(UUID.fromString(hello.get("session").getAsString()),hello.get("cast").getAsLong()),hello.get("event").getAsLong(),hello.get("sequence").getAsInt(),hello.get("dimension").getAsString(),hello.get("skill").getAsString(),CastService.Phase.valueOf(hello.get("phase").getAsString()),tick),estimatedTick))visualEvents.accept(hello.deepCopy());return;}
            if(!kind.equals("hello")||hello.get("protocol").getAsInt()!=1)throw new IllegalStateException("Unsupported Arcana protocol");
            session=UUID.fromString(hello.get("session").getAsString());revision=hello.get("revision").getAsLong();estimatedTick=hello.get("tick").getAsLong();pendingCatalog.clear();catalog=Map.of();ownerState=new JsonObject();
            lease=UUID.fromString(hello.get("lease").getAsString());
            events=new EventWindow(session,hello.get("dimension").getAsString(),2048,200);
            JsonObject ack=new JsonObject();ack.addProperty("kind","hello");ack.addProperty("protocol",1);ack.addProperty("session",hello.get("session").getAsString());
            ack.addProperty("lease",hello.get("lease").getAsString());ack.addProperty("revision",revision);ack.addProperty("dimension",hello.get("dimension").getAsString());
            ClientPlayNetworking.send(new RuntimeMessage.Intent(ack.toString()));
        }));
    }
    private RuntimeProtocolClient(){}
}
