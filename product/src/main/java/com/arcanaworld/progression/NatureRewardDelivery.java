package com.arcanaworld.progression;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.player.ArcanaServer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

/** Durable delivery identity is independent of online state and never expires. */
public final class NatureRewardDelivery {
    private static final Map<UUID,UUID> PENDING=new HashMap<>();
    private static Path directory(MinecraftServer server,String stage){return server.getSavePath(WorldSavePath.ROOT).resolve("arcanaworld/rewards/nature/"+stage);}
    public static void enqueue(MinecraftServer server,UUID player,UUID operation) {
        try {
            if(Files.exists(directory(server,"settled").resolve(operation+".json")))return;
            Path path=directory(server,"pending").resolve(operation+".json");
            if(Files.exists(path))player=readOwner(path);
            else {
                Files.createDirectories(path.getParent());var json=new JsonObject();json.addProperty("operation",operation.toString());json.addProperty("owner",player.toString());json.addProperty("nature_exp",25);
                Path temporary=path.resolveSibling(operation+"."+UUID.randomUUID()+".pending");
                try(var channel=FileChannel.open(temporary,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)) {
                    var data=ByteBuffer.wrap(json.toString().getBytes(StandardCharsets.UTF_8));while(data.hasRemaining())channel.write(data);channel.force(true);
                }
                Files.move(temporary,path,StandardCopyOption.ATOMIC_MOVE);
            }
            PENDING.put(operation,player);
        } catch(IOException | RuntimeException error) {PENDING.putIfAbsent(operation,player);ArcanaWorld.LOGGER.error("Nature reward write blocked; operation {} is not yet durably prepared",operation,error);}
    }
    private static UUID readOwner(Path path)throws IOException {
        var json=JsonParser.parseString(Files.readString(path,StandardCharsets.UTF_8)).getAsJsonObject();
        if(json.get("nature_exp").getAsInt()!=25)throw new IOException("Invalid nature reward amount");
        return UUID.fromString(json.get("owner").getAsString());
    }
    private static void deliver(MinecraftServer server) {
        for(var item:Map.copyOf(PENDING).entrySet()) {
            UUID operation=item.getKey(),owner=item.getValue();Path source=directory(server,"pending").resolve(operation+".json");
            try {
                if(!Files.exists(source)){enqueue(server,owner,operation);if(!Files.exists(source))continue;}
                owner=readOwner(source);
                ArcanaServer.deliverNature(server,owner,operation);
                Path settled=directory(server,"settled");Files.createDirectories(settled);
                Files.move(source,settled.resolve(operation+".json"),StandardCopyOption.ATOMIC_MOVE);
                PENDING.remove(operation);
            } catch(IOException | RuntimeException error){ArcanaWorld.LOGGER.warn("Nature reward {} remains pending: {}",operation,error.toString());}
        }
    }
    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server->{
            PENDING.clear();Path pending=directory(server,"pending");if(!Files.isDirectory(pending))return;
            try(var files=Files.newDirectoryStream(pending,"*.json")){
                for(Path path:files)try{String name=path.getFileName().toString();PENDING.put(UUID.fromString(name.substring(0,name.length()-5)),readOwner(path));}
                catch(IOException | RuntimeException error){ArcanaWorld.LOGGER.error("One nature receipt is unreadable; retained {}",path,error);}
            } catch(IOException error){ArcanaWorld.LOGGER.error("Nature receipt directory recovery blocked; files retained",error);}
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{if(server.getOverworld().getTime()%20==0&&!PENDING.isEmpty())deliver(server);});
        ServerLifecycleEvents.SERVER_STOPPING.register(NatureRewardDelivery::deliver);
        ServerLifecycleEvents.SERVER_STOPPED.register(server->PENDING.clear());
    }
}
