package com.arcanaworld.remake;
import com.google.gson.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

public final class RemakeState extends PersistentState {
    public static final Type<RemakeState> TYPE=new Type<>(RemakeState::new,RemakeState::read,null);
    private PlayerStore store=new PlayerStore();
    public PlayerStore store(){return store;}
    public static RemakeState get(MinecraftServer server){return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE,"arcanaworld_r2");}
    static RemakeState read(NbtCompound tag,RegistryWrapper.WrapperLookup registries){
        if(!tag.contains("schema",net.minecraft.nbt.NbtElement.INT_TYPE)||!tag.contains("clock",net.minecraft.nbt.NbtElement.LONG_TYPE)||!tag.contains("players",net.minecraft.nbt.NbtElement.COMPOUND_TYPE))
            throw new IllegalArgumentException("Missing or invalid remake save fields");
        JsonObject root=new JsonObject();root.addProperty("schema",tag.getInt("schema"));root.addProperty("clock",tag.getLong("clock"));
        JsonObject players=new JsonObject();NbtCompound records=tag.getCompound("players");
        for(String id:records.getKeys())players.add(id,JsonParser.parseString(records.getString(id)));
        root.add("players",players);RemakeState state=new RemakeState();state.store=PlayerStore.load(root);return state;
    }
    @Override public NbtCompound writeNbt(NbtCompound tag,RegistryWrapper.WrapperLookup registries){
        JsonObject root=store.save();tag.putInt("schema",PlayerStore.SCHEMA);tag.putLong("clock",store.clock());
        NbtCompound players=new NbtCompound();root.getAsJsonObject("players").entrySet().forEach(e->players.putString(e.getKey(),e.getValue().toString()));
        tag.put("players",players);return tag;
    }
}
