package com.arcanaworld.magic;

import com.arcanaworld.ArcanaWorld;
import com.google.gson.Gson;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.*;
import net.minecraft.registry.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.WorldChunk;

/** Durable prepare-before-mutation and native BE fallback. Never snapshots/overwrites a foreign BE. */
public final class TemporaryConstructs {
    public static final TemporaryConstructBlock BLOCK=Registry.register(Registries.BLOCK,Identifier.of("arcanaworld","temporary_construct"),
        new TemporaryConstructBlock(AbstractBlock.Settings.create().strength(-1,3600000).nonOpaque().dropsNothing()));
    public static final BlockEntityType<TemporaryConstructEntity> ENTITY_TYPE=Registry.register(Registries.BLOCK_ENTITY_TYPE,Identifier.of("arcanaworld","temporary_construct"),
        FabricBlockEntityTypeBuilder.create(TemporaryConstructEntity::new,BLOCK).build());
    private record Entry(String dimension,long position,String original,UUID owner,UUID cast,long expiry,int style){}
    private static final LinkedHashMap<String,Entry> JOURNAL=new LinkedHashMap<>();
    private static final Gson JSON=new Gson();private static Path file;private static boolean blocked;
    private TemporaryConstructs(){}
    private static String key(ServerWorld world,BlockPos pos){return world.getRegistryKey().getValue()+"@"+pos.asLong();}
    private static void persist()throws java.io.IOException{
        if(blocked)throw new java.io.IOException("Construct journal is blocked");Files.createDirectories(file.getParent());
        var pending=file.resolveSibling(file.getFileName()+"."+UUID.randomUUID()+".pending");var bytes=ByteBuffer.wrap(JSON.toJson(JOURNAL.values()).getBytes(StandardCharsets.UTF_8));
        try(var channel=FileChannel.open(pending,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){while(bytes.hasRemaining())channel.write(bytes);channel.force(true);}
        Files.move(pending,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
    }
    public static boolean wall(SpellCast c){
        var forward=new Vec3d(c.direction.x,0,c.direction.z).normalize();
        if(forward.lengthSquared()==0)forward=Vec3d.fromPolar(0,c.owner.getYaw());
        var side=new Vec3d(forward.z,0,-forward.x);
        var center=SpellShapes.ground(c,c.owner.getPos().add(forward.multiply(c.program.value("range"))));
        var positions=new LinkedHashSet<BlockPos>();
        int width=c.program.ticks("width"),height=c.program.ticks("height");
        for(int x=0;x<width;x++)for(int y=0;y<height;y++)positions.add(BlockPos.ofFloored(center.add(side.multiply(x-(width-1)/2.0))).up(y));
        c.point=center;
        return install(c,positions,c.program.ticks("wall_material"),true);
    }
    public static void terrain(SpellCast c){
        var positions=new LinkedHashSet<BlockPos>();positions.add(BlockPos.ofFloored(SpellShapes.ground(c,c.point)).down());
        double radius=c.program.value("radius");for(int i=0;i<23;i++){
            double angle=i*Math.PI*2/23,r=radius*(i%2==0?.5:1);positions.add(BlockPos.ofFloored(SpellShapes.ground(c,c.point.add(Math.cos(angle)*r,0,Math.sin(angle)*r))).down());
        }
        install(c,positions,c.program.value("terrain")==1?2:3,false);
    }
    private static boolean install(SpellCast c,Collection<BlockPos> candidates,int style,boolean wall){
        if(blocked||file==null)return false;var prepared=new ArrayList<Entry>();var originals=new HashMap<Long,BlockState>();
        var contacts=new LinkedHashSet<net.minecraft.entity.LivingEntity>();
        long expiry=c.world.getServer().getOverworld().getTime()+(long)c.parameter("duration",100);
        for(var pos:candidates){
            if(!c.world.isChunkLoaded(pos)||!c.world.getWorldBorder().contains(pos)||!c.world.canPlayerModifyAt(c.owner,pos)||c.world.getBlockEntity(pos)!=null)continue;
            var original=c.world.getBlockState(pos);
            if(original.getHardness(c.world,pos)<0||(wall&&!original.isReplaceable())||!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(c.world,c.owner,pos,original,null))continue;
            if(wall){
                var occupied=c.world.getEntitiesByClass(net.minecraft.entity.LivingEntity.class,new Box(pos),net.minecraft.entity.LivingEntity::isAlive);
                if(!occupied.isEmpty()){
                    if(c.program.value("damage")>0)for(var target:occupied)if(SpellCombat.valid(c,target))contacts.add(target);
                    continue;
                }
            }
            var entry=new Entry(c.world.getRegistryKey().getValue().toString(),pos.asLong(),NbtHelper.fromBlockState(original).toString(),c.owner.getUuid(),c.id,expiry,style);
            prepared.add(entry);originals.put(pos.asLong(),original);if(prepared.size()==24)break;
        }
        if(prepared.isEmpty()){
            wallContact(c,contacts);return false;
        }
        try{
            for(var entry:prepared)JOURNAL.put(key(c.world,BlockPos.fromLong(entry.position)),entry);persist();
            var previous=JOURNAL.values().stream().filter(e->e.owner.equals(c.owner.getUuid())&&!e.cast.equals(c.id)).toList();
            int excess=previous.size()+prepared.size()-24;for(int i=0;i<excess;i++)restoreEntry(previous.get(i),null);
            for(var entry:prepared){var pos=BlockPos.fromLong(entry.position);
                c.world.setBlockState(pos,BLOCK.getDefaultState().with(TemporaryConstructBlock.STYLE,style),Block.NOTIFY_ALL);
                if(c.world.getBlockEntity(pos) instanceof TemporaryConstructEntity entity)entity.initialize(originals.get(entry.position),c.id,c.owner.getUuid(),expiry);
            }
            persist();
        }catch(Exception error){blocked=true;ArcanaWorld.LOGGER.error("Construct transaction retained; refusing additional mutations",error);return false;}
        if(wall&&(c.spec.school()==MagicSchool.ICE||c.spec.school()==MagicSchool.EARTH)){
            for(var entry:prepared){
                var pos=BlockPos.fromLong(entry.position);
                if(c.world.getBlockEntity(pos) instanceof TemporaryConstructEntity)
                    SpellVisuals.send(c,UUID.randomUUID(),com.arcanaworld.network.SpellVisualPayload.RELEASE,
                        Vec3d.ofBottomCenter(pos),c.direction,new Vec3d(1,1,1),12);
            }
        }
        if(!wall&&c.spec.school()==MagicSchool.CHAOS){
            for(var entry:prepared){
                var pos=BlockPos.fromLong(entry.position);
                if(c.world.getBlockEntity(pos) instanceof TemporaryConstructEntity)
                    AdvancedSpellPresentation.echo(c,Vec3d.ofBottomCenter(pos),Vec3d.ZERO,new Vec3d(1,1,1),14);
            }
        }
        wallContact(c,contacts);
        return true;
    }
    private static void wallContact(SpellCast c,Collection<net.minecraft.entity.LivingEntity> contacts){
        if(contacts.isEmpty())return;
        var targets=contacts.stream().sorted(Comparator.comparingDouble((net.minecraft.entity.LivingEntity target)->target.squaredDistanceTo(c.point))
            .thenComparing(net.minecraft.entity.LivingEntity::getUuid)).limit(c.program.targets()).toList();
        SpellCombat.hitMany(c,targets,c.program.value("damage"),0,false);
    }
    public static void restore(ServerWorld world,BlockPos pos,BlockState fallback){
        try{
            var entry=JOURNAL.get(key(world,pos));
            if(entry!=null)restoreEntry(entry,null);else if(world.isChunkLoaded(pos)&&world.getBlockState(pos).isOf(BLOCK))world.setBlockState(pos,fallback,Block.NOTIFY_ALL);
            persist();
        }catch(Exception error){blocked=true;ArcanaWorld.LOGGER.error("Construct undo retained",error);}
    }
    private static net.minecraft.server.MinecraftServer server;
    private static void restoreEntry(Entry entry,WorldChunk supplied)throws Exception{
        var world=server.getWorld(RegistryKey.of(RegistryKeys.WORLD,Identifier.of(entry.dimension)));if(world==null)return;var pos=BlockPos.fromLong(entry.position);
        if(supplied==null&&!world.isChunkLoaded(pos))return;
        var original=NbtHelper.toBlockState(world.getRegistryManager().getWrapperOrThrow(RegistryKeys.BLOCK),StringNbtReader.parse(entry.original));
        var state=supplied==null?world.getBlockState(pos):supplied.getBlockState(pos);
        if(state.isOf(BLOCK)){
            if(supplied!=null){supplied.setBlockState(pos,original,false);world.updateListeners(pos,state,original,Block.NOTIFY_LISTENERS);}
            else world.setBlockState(pos,original,Block.NOTIFY_ALL);
        }
        JOURNAL.remove(entry.dimension+"@"+entry.position);
    }
    public static void restoreOwner(UUID owner){restoreMatching(entry->entry.owner.equals(owner));}
    public static void restoreLoaded(){restoreMatching(entry->true);}
    private static void restoreMatching(java.util.function.Predicate<Entry> predicate){
        if(server==null||file==null)return;try{for(var entry:new ArrayList<>(JOURNAL.values()))if(predicate.test(entry))restoreEntry(entry,null);persist();}
        catch(Exception error){ArcanaWorld.LOGGER.error("Remaining construct undo stays durable",error);}
    }
    public static void register(){
        ServerLifecycleEvents.SERVER_STARTING.register(value->{server=value;JOURNAL.clear();blocked=false;file=value.getSavePath(WorldSavePath.ROOT).resolve("arcanaworld/temporary_constructs.json");
            if(Files.exists(file))try{var entries=JSON.fromJson(Files.readString(file,StandardCharsets.UTF_8),Entry[].class);for(var entry:entries)JOURNAL.put(entry.dimension+"@"+entry.position,entry);}
            catch(Exception error){blocked=true;ArcanaWorld.LOGGER.error("Original construct journal retained; new placement blocked",error);}
        });
        ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            try{
                for(var entry:new ArrayList<>(JOURNAL.values()))if(entry.dimension.equals(world.getRegistryKey().getValue().toString())&&new ChunkPos(BlockPos.fromLong(entry.position)).equals(chunk.getPos()))restoreEntry(entry,chunk);
                for(var entity:new ArrayList<>(chunk.getBlockEntities().values()))if(entity instanceof TemporaryConstructEntity construct)restore(world,construct.getPos(),construct.original);
            }catch(Exception error){blocked=true;ArcanaWorld.LOGGER.error("Chunk construct undo retained",error);}
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((world,chunk)->{
            try{for(var entry:new ArrayList<>(JOURNAL.values()))if(entry.dimension.equals(world.getRegistryKey().getValue().toString())&&new ChunkPos(BlockPos.fromLong(entry.position)).equals(chunk.getPos()))restoreEntry(entry,chunk);persist();}
            catch(Exception error){ArcanaWorld.LOGGER.error("Chunk undo retained for next load",error);}
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(value->{server=null;file=null;JOURNAL.clear();});
    }
}
