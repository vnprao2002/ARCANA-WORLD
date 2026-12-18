package com.arcanaworld.training;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.entities.*;
import com.arcanaworld.mixin.WorldEntityManagerAccessor;
import com.google.gson.Gson;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.*;

/** Persist the fixed identity AND anchor before spawning; wait for native entity load before recovery. */
public final class OfficialPlacement {
    private record Anchor(UUID id,double x,double y,double z){
        Anchor{if(id==null||!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(z))throw new IllegalArgumentException("Invalid official anchor");}
    }
    private static Anchor anchor;
    private static boolean blocked,matRecorded;
    private OfficialPlacement(){}
    public static void register(){
        ServerLifecycleEvents.SERVER_STARTED.register(server->{
            anchor=null;blocked=false;matRecorded=false;
            var file=server.getSavePath(WorldSavePath.ROOT).resolve("arcanaworld/official.json");
            if(Files.exists(file))try{anchor=new Gson().fromJson(Files.readString(file,StandardCharsets.UTF_8),Anchor.class);if(anchor==null)throw new IOException("Empty official anchor");}
            catch(IOException|RuntimeException error){blocked=true;ArcanaWorld.LOGGER.error("Official placement blocked; original anchor retained",error);}
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var world=server.getOverworld();
            boolean cultivation=com.arcanaworld.progression.CultivationRuntime.ready(server);
            if(blocked||world.getTime()%20!=0||(!OfficialInteraction.enabled()&&!cultivation))return;
            try{
                if(anchor==null){
                    var position=TrainingCoordinator.safePosition(world,world.getSpawnPos(),ProductEntities.ARCANA_NPC.getWidth(),ProductEntities.ARCANA_NPC.getHeight(),2);
                    if(position==null)return;
                    var candidate=new Anchor(UUID.randomUUID(),position.x,position.y,position.z);
                    var file=server.getSavePath(WorldSavePath.ROOT).resolve("arcanaworld/official.json");Files.createDirectories(file.getParent());
                    var pending=file.resolveSibling("official."+UUID.randomUUID()+".pending");
                    try(var channel=FileChannel.open(pending,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){
                        var bytes=ByteBuffer.wrap(new Gson().toJson(candidate).getBytes(StandardCharsets.UTF_8));while(bytes.hasRemaining())channel.write(bytes);channel.force(true);}
                    Files.move(pending,file,StandardCopyOption.ATOMIC_MOVE);anchor=candidate;
                }
                var column=BlockPos.ofFloored(anchor.x(),anchor.y(),anchor.z());
                // Spawn-area chunks are loaded by Minecraft, never force-load arbitrary distant chunks.
                if(!world.isChunkLoaded(column)||!((WorldEntityManagerAccessor)world).arcanaEntityManager().isLoaded(new ChunkPos(column).toLong()))return;
                var existing=world.getEntity(anchor.id());
                if(existing!=null){
                    if(!(existing instanceof ArcanaNpcEntity))throw new IOException("Official identity collision");
                    if(cultivation&&!matRecorded)placeTestMat(world,column);
                    return;
                }
                var npc=ProductEntities.ARCANA_NPC.create(world);if(npc==null)return;
                npc.setUuid(anchor.id());npc.refreshPositionAndAngles(anchor.x(),anchor.y(),anchor.z(),180,0);world.spawnEntity(npc);
            }catch(IOException error){blocked=true;ArcanaWorld.LOGGER.error("Official placement blocked; no identity regeneration",error);}
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server->{anchor=null;blocked=false;matRecorded=false;});
    }
    private static void placeTestMat(net.minecraft.server.world.ServerWorld world,BlockPos base)throws IOException{
        var worldRoot=world.getServer().getSavePath(WorldSavePath.ROOT);
        var placed=worldRoot.resolve("arcanaworld/progression-test-mat.txt");
        if(Files.exists(placed)){matRecorded=true;return;}
        for(Direction direction:new Direction[]{Direction.EAST,Direction.WEST,Direction.NORTH,Direction.SOUTH}){
            var pos=base.offset(direction,2);
            if(!world.isChunkLoaded(pos)||!world.getWorldBorder().contains(pos)||!world.getBlockState(pos).isAir()
                    ||!world.getBlockState(pos.down()).isSideSolidFullSquare(world,pos.down(),Direction.UP)
                    ||!world.isSpaceEmpty(new Box(pos)))continue;
            Files.createDirectories(placed.getParent());
            // Record before placing; if the mat is broken, this test setup must never mint another.
            try(var sink=FileChannel.open(placed,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){
                var bytes=ByteBuffer.wrap((pos.toShortString()+"\n").getBytes(StandardCharsets.UTF_8));
                while(bytes.hasRemaining())sink.write(bytes);
                sink.force(true);
            }
            matRecorded=true;
            world.setBlockState(pos,com.arcanaworld.progression.CultivationContent.CULTIVATION_MEDITATION_MAT.getDefaultState(),net.minecraft.block.Block.NOTIFY_ALL);
            return;
        }
    }
}
