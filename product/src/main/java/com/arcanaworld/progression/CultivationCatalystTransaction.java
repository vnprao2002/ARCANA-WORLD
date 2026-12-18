package com.arcanaworld.progression;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.training.InventoryReceipts;
import com.arcanaworld.training.NativeInventoryCommit;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;

/** Small durable bridge from one confirmed native inventory debit to one player aggregate transition. */
public final class CultivationCatalystTransaction {
    public enum Result { NONE, COMMITTED, INSUFFICIENT, ABORTED, FAILED }

    /** The aggregate callback handles durable, idempotent compare-and-set; null means core advancement. */
    public record Step(String schoolId,int beforeRank,int afterRank){
        public Step{
            if((schoolId!=null&&!qualifiedId(schoolId))||beforeRank<0||beforeRank==Integer.MAX_VALUE||afterRank!=beforeRank+1)
                throw new IllegalArgumentException("Invalid cultivation advancement step");
        }
    }

    private record Pending(UUID player,UUID operation,String catalyst,int count,Step step){
        Pending{
            if(player==null||operation==null||!qualifiedId(catalyst)||count<=0||step==null)
                throw new IllegalArgumentException("Invalid pending cultivation debit");
        }
    }

    /** Narrow integration point exercised by the crash/recovery tests. */
    interface NativePort {
        boolean hasItems(String catalyst,int count);
        void preserveInventory(UUID baseline) throws IOException;
        void consumeAndSave(String catalyst,int count,UUID operation) throws IOException;
        boolean savedReceipt(UUID operation) throws IOException;
    }

    private static final Gson JSON=new Gson();
    private static final int FORMAT=1,MAX_JOURNAL_BYTES=4096;
    private static final Pattern QUALIFIED_ID=Pattern.compile("[a-z0-9_.-]+:[a-z0-9/._-]+");
    private static final String NBT_RECEIPTS="arcanaworld:inventory_receipts";
    private CultivationCatalystTransaction(){}
    private static boolean qualifiedId(String s){
        return s!=null&&s.length()<=512&&QUALIFIED_ID.matcher(s).matches();
    }

    /**
     * A false aggregate callback or unconfirmed native save leaves the journal intact. The caller
     * must prevent further play and disconnect on FAILED, so a live unconfirmed debit cannot be
     * interleaved with inventory or rank changes. Never run recovery on that same live session.
     */
    public static Result execute(ServerPlayerEntity player,Identifier catalyst,int count,Step step,Function<Step,Boolean> apply){
        requireServerThread(player);
        try{return execute(journal(player),player.getUuid(),new NativeInventory(player),catalyst.toString(),count,step,durableAggregate(player,apply));}
        catch(IOException|RuntimeException failure){
            ArcanaWorld.LOGGER.error("Cultivation catalyst transaction not settled for {}; keep its journal",player.getUuid(),failure);
            return Result.FAILED;
        }
    }

    /** Recover only immediately after Minecraft has loaded the native player NBT on JOIN. */
    public static Result recover(ServerPlayerEntity player,Function<Step,Boolean> apply){
        requireServerThread(player);
        try{return recover(journal(player),player.getUuid(),new NativeInventory(player),durableAggregate(player,apply));}
        catch(IOException|RuntimeException failure){
            ArcanaWorld.LOGGER.error("Cultivation catalyst recovery blocked for {}; keep its journal",player.getUuid(),failure);
            return Result.FAILED;
        }
    }

    static Result execute(Path file,UUID player,NativePort nativeInventory,String catalyst,int count,Step step,
                          Function<Step,Boolean> apply) throws IOException {
        Objects.requireNonNull(step);Objects.requireNonNull(apply);
        if(!qualifiedId(catalyst)||count<=0)throw new IllegalArgumentException("Cultivation catalyst count must be positive");
        if(read(file,player).isPresent())return Result.FAILED; // replay only after native inventory is reloaded
        if(!nativeInventory.hasItems(catalyst,count))return Result.INSUFFICIENT;

        // Establish the undebited snapshot first, even if the catalyst was acquired since the last
        // native autosave. Reuse one baseline token per player instead of allocating one per attempt.
        UUID baseline=baseline(player);
        nativeInventory.preserveInventory(baseline);
        var pending=new Pending(player,UUID.randomUUID(),catalyst,count,step);
        prepare(file,pending);
        nativeInventory.consumeAndSave(catalyst,count,pending.operation());
        // The native port's return means native NBT contains both the debit and its operation receipt.
        return settle(file,pending,apply);
    }

    static Result recover(Path file,UUID player,NativePort nativeInventory,Function<Step,Boolean> apply) throws IOException {
        Objects.requireNonNull(apply);
        var record=read(file,player);
        if(record.isEmpty())return Result.NONE;
        var pending=record.get();
        if(!nativeInventory.savedReceipt(pending.operation())){
            delete(file);
            return Result.ABORTED;
        }
        // Never consume or refund items during replay. AFTER is a successful no-op in the caller.
        return settle(file,pending,apply);
    }

    private static Result settle(Path file,Pending pending,Function<Step,Boolean> apply) throws IOException {
        if(!Boolean.TRUE.equals(apply.apply(pending.step())))return Result.FAILED;
        delete(file);
        return Result.COMMITTED;
    }

    private static void requireServerThread(ServerPlayerEntity player){
        if(player.getServer()==null||!player.getServer().isOnThread())throw new IllegalStateException("Server thread required");
    }

    private static UUID baseline(UUID player){
        return UUID.nameUUIDFromBytes(("arcanaworld:cultivation_baseline:"+player).getBytes(StandardCharsets.UTF_8));
    }

    private static Path root(ServerPlayerEntity player){
        return player.getServer().getSavePath(WorldSavePath.ROOT);
    }
    private static Path journal(ServerPlayerEntity player){
        return root(player).resolve("arcanaworld/cultivation_catalysts").resolve(player.getUuid()+".json");
    }
    private static Function<Step,Boolean> durableAggregate(ServerPlayerEntity player,Function<Step,Boolean> apply){
        Objects.requireNonNull(apply);
        // PlayerArcanaStore commits in this namespace. Flush its rename before deleting the only
        // cross-store recovery marker, including when the caller recognizes a prior AFTER rank.
        var aggregate=root(player).resolve("arcanaworld/players").resolve(player.getUuid()+".json");
        return step->{
            if(!Boolean.TRUE.equals(apply.apply(step)))return false;
            try{forceFile(aggregate);forceDirectory(aggregate.getParent());}
            catch(IOException error){throw new UncheckedIOException("Cultivation aggregate save not confirmed",error);}
            return true;
        };
    }

    private static Optional<Pending> read(Path file,UUID player) throws IOException {
        try {
            var properties=Files.readAttributes(file,java.nio.file.attribute.BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
            if(!properties.isRegularFile()||properties.size()>MAX_JOURNAL_BYTES)throw new IOException("Invalid cultivation journal file");
        }catch(NoSuchFileException absent){return Optional.empty();}
        try {
            var envelope=JsonParser.parseString(Files.readString(file,StandardCharsets.UTF_8)).getAsJsonObject();
            if(envelope.get("version").getAsInt()!=FORMAT)throw new IOException("Unknown cultivation journal version");
            String data=envelope.get("data").toString();
            if(!checksum(data).equals(envelope.get("sha256").getAsString()))throw new IOException("Cultivation journal checksum mismatch");
            var prepared=JSON.fromJson(data,Pending.class);
            if(prepared==null||!prepared.player().equals(player))throw new IOException("Cultivation journal owner mismatch");
            return Optional.of(prepared);
        }catch(RuntimeException error){throw new IOException("Unreadable cultivation journal; it was not modified",error);}
    }

    private static void prepare(Path file,Pending record) throws IOException {
        var directory=file.getParent();
        if(!Files.isDirectory(directory)){
            Files.createDirectories(directory);
            forceDirectory(directory.getParent());
        }
        var data=JSON.toJson(record);
        var envelope=new JsonObject();
        envelope.addProperty("version",FORMAT);
        envelope.addProperty("sha256",checksum(data));
        envelope.add("data",JsonParser.parseString(data));
        var info=ByteBuffer.wrap(envelope.toString().getBytes(StandardCharsets.UTF_8));
        var temporary=file.resolveSibling(file.getFileName()+"."+record.operation()+".pending");
        try{
            try(var output=FileChannel.open(temporary,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){
                while(info.hasRemaining())output.write(info);
                output.force(true);
            }
            if(Files.exists(file,LinkOption.NOFOLLOW_LINKS))throw new FileAlreadyExistsException(file.toString());
            Files.move(temporary,file,StandardCopyOption.ATOMIC_MOVE);
            forceDirectory(directory);
        }finally{Files.deleteIfExists(temporary);}
    }

    private static void delete(Path file) throws IOException {
        Files.delete(file);
        forceDirectory(file.getParent());
    }

    private static void forceFile(Path file) throws IOException {
        try(var channel=FileChannel.open(file,StandardOpenOption.WRITE)){channel.force(true);}
    }
    private static void forceDirectory(Path directory) throws IOException {
        try(var channel=FileChannel.open(directory,StandardOpenOption.READ)){channel.force(true);}
        catch(AccessDeniedException unsupportedOnWindows){
            // The Windows Java provider cannot open a directory channel; rely on the atomic rename.
            if(!System.getProperty("os.name","").startsWith("Windows"))throw unsupportedOnWindows;
        }catch(UnsupportedOperationException unsupported){
            if(!System.getProperty("os.name","").startsWith("Windows"))throw unsupported;
        }
    }
    private static String checksum(String value){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
        catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
    }

    private static final class NativeInventory implements NativePort {
        private record Debit(int slot,ItemStack replacement){}
        private final ServerPlayerEntity player;
        private final Set<UUID> loadedReceipts;
        private final Path saved;
        NativeInventory(ServerPlayerEntity player){
            this.player=player;
            loadedReceipts=((InventoryReceipts)player).arcanaInventoryReceipts();
            saved=root(player).resolve("playerdata").resolve(player.getUuid()+".dat");
        }
        private Optional<List<Debit>> plan(String catalyst,int count){
            var slots=player.getInventory().main;
            var debits=new ArrayList<Debit>();
            int remaining=count;
            for(int slot=0;slot<slots.size()&&remaining>0;slot++){
                var stack=slots.get(slot);
                if(stack.isEmpty()||!Registries.ITEM.getId(stack.getItem()).toString().equals(catalyst))continue;
                int take=Math.min(remaining,stack.getCount());
                int left=stack.getCount()-take;
                debits.add(new Debit(slot,left==0?ItemStack.EMPTY:stack.copyWithCount(left)));
                remaining-=take;
            }
            return remaining==0?Optional.of(List.copyOf(debits)):Optional.empty();
        }
        public boolean hasItems(String catalyst,int count){return plan(catalyst,count).isPresent();}
        public void preserveInventory(UUID baseline) throws IOException {nativeSave(baseline);}
        public void consumeAndSave(String catalyst,int count,UUID operation) throws IOException {
            var debit=plan(catalyst,count).orElseThrow(()->new IOException("Cultivation catalyst inventory changed before debit"));
            var inventory=player.getInventory();
            // Each slot and replacement were validated before the mutation. Use the backed
            // main list, with no remove/drop hooks between the snapshot and its receipt.
            for(var slot:debit)inventory.main.set(slot.slot(),slot.replacement());
            loadedReceipts.add(operation);
            inventory.markDirty();
            nativeSave(operation);
        }
        private void nativeSave(UUID operation) throws IOException {
            NativeInventoryCommit.saveWithReceipt(player,operation);
            forceFile(saved);
            forceDirectory(saved.getParent());
        }
        public boolean savedReceipt(UUID operation) throws IOException {
            // Every pending journal has a confirmed baseline save. Missing or invalid native data
            // means that its absence cannot be proven; do not discard evidence or advance rank.
            var nativeData=NbtIo.readCompressed(saved,NbtSizeTracker.of(16L*1024*1024));
            if(nativeData==null||!nativeData.contains("Inventory",NbtElement.LIST_TYPE))throw new IOException("Missing native cultivation baseline");
            boolean disk=false,baselineOnDisk=false;
            var receipts=nativeData.getList(NBT_RECEIPTS,NbtElement.STRING_TYPE);
            UUID baseline=baseline(player.getUuid());
            String operationId=operation.toString(),baselineId=baseline.toString();
            for(int i=0;i<receipts.size();i++){
                String receipt=receipts.getString(i);
                if(operationId.equals(receipt))disk=true;
                if(baselineId.equals(receipt))baselineOnDisk=true;
            }
            if(!baselineOnDisk||!loadedReceipts.contains(baseline)||disk!=loadedReceipts.contains(operation))
                throw new IOException("Loaded and persisted cultivation receipts disagree");
            if(disk){forceFile(saved);forceDirectory(saved.getParent());}
            return disk;
        }
    }
}
