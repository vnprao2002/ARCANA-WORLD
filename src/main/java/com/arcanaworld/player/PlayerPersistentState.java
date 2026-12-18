package com.arcanaworld.player;
import com.arcanaworld.data.AtomicStoreFile;
import com.google.gson.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import java.io.*;
import java.nio.file.*;

public final class PlayerPersistentState extends PersistentState {
    public static final Type<PlayerPersistentState> TYPE=new Type<>(PlayerPersistentState::new,PlayerPersistentState::read,null);
    private PlayerStateStore store=new PlayerStateStore();
    private AtomicStoreFile.BeforeReplace beforeReplace=prepared->{};
    private java.util.function.BooleanSupplier saveAllowed=()->true;
    public void saveAllowed(java.util.function.BooleanSupplier guard){saveAllowed=java.util.Objects.requireNonNull(guard);}
    /** Storage checkpoint observer; errors propagate and never clear dirty state. */
    public void beforeReplace(AtomicStoreFile.BeforeReplace observer){beforeReplace=java.util.Objects.requireNonNull(observer);}
    public PlayerStateStore store(){return store;}
    public static PlayerPersistentState get(MinecraftServer server){return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE,"arcanaworld_r2");}
    public static PlayerPersistentState loadStrict(Path file,RegistryWrapper.WrapperLookup registries){
        if(!Files.exists(file))return new PlayerPersistentState();
        try {
            var root=net.minecraft.nbt.NbtIo.readCompressed(file,net.minecraft.nbt.NbtSizeTracker.of(64L*1024*1024));
            if(!root.contains("data",net.minecraft.nbt.NbtElement.COMPOUND_TYPE))throw new IllegalArgumentException("Missing persistent data root");
            return read(root.getCompound("data"),registries);
        } catch(Exception corrupt) {
            try {AtomicStoreFile.quarantineCopy(file);}catch(IOException copyFailure){corrupt.addSuppressed(copyFailure);}
            throw new IllegalStateException("R2 save rejected; original preserved; inspect quarantine/backup before manual recovery",corrupt);
        }
    }
    @Override public void save(File file,RegistryWrapper.WrapperLookup registries){
        if(!isDirty())return;
        try {
            if(!saveAllowed.getAsBoolean())throw new IOException("Persistent save fenced by unresolved transaction");
            var root=new NbtCompound();root.put("data",writeNbt(new NbtCompound(),registries));
            root.putInt("DataVersion",net.minecraft.SharedConstants.getGameVersion().getSaveVersion().getId());
            var bytes=new ByteArrayOutputStream();net.minecraft.nbt.NbtIo.writeCompressed(root,bytes);
            AtomicStoreFile.write(file.toPath(),bytes.toByteArray(),beforeReplace);setDirty(false);
        } catch(IOException failure){
            // Preserve dirty state and fail visibly; caller cannot mistake a failed save for success.
            throw new UncheckedIOException("R2 atomic save failed; current save retained",failure);
        }
    }
    public static byte[] encode(PlayerStateStore store,RegistryWrapper.WrapperLookup registries) throws IOException {
        var snapshot=new PlayerPersistentState();snapshot.store=store;var root=new NbtCompound();root.put("data",snapshot.writeNbt(new NbtCompound(),registries));
        root.putInt("DataVersion",net.minecraft.SharedConstants.getGameVersion().getSaveVersion().getId());
        var bytes=new ByteArrayOutputStream();net.minecraft.nbt.NbtIo.writeCompressed(root,bytes);return bytes.toByteArray();
    }
    public static PlayerPersistentState read(NbtCompound tag,RegistryWrapper.WrapperLookup registries){
        if(!tag.contains("schema",net.minecraft.nbt.NbtElement.INT_TYPE)||!tag.contains("clock",net.minecraft.nbt.NbtElement.LONG_TYPE)||!tag.contains("players",net.minecraft.nbt.NbtElement.COMPOUND_TYPE))
            throw new IllegalArgumentException("Missing or invalid remake save fields");
        JsonObject root=new JsonObject();root.addProperty("schema",tag.getInt("schema"));root.addProperty("clock",tag.getLong("clock"));
        JsonObject players=new JsonObject();NbtCompound records=tag.getCompound("players");
        for(String id:records.getKeys())players.add(id,JsonParser.parseString(records.getString(id)));
        root.add("players",players);PlayerPersistentState state=new PlayerPersistentState();state.store=PlayerStateStore.load(root);return state;
    }
    @Override public NbtCompound writeNbt(NbtCompound tag,RegistryWrapper.WrapperLookup registries){
        JsonObject root=store.save();tag.putInt("schema",PlayerStateStore.SCHEMA);tag.putLong("clock",store.clock());
        NbtCompound players=new NbtCompound();root.getAsJsonObject("players").entrySet().forEach(e->players.putString(e.getKey(),e.getValue().toString()));
        tag.put("players",players);return tag;
    }
}
