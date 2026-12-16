package com.arcanaworld.transaction;

import com.arcanaworld.player.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import java.io.*;
import java.util.*;
import java.util.function.Consumer;

/** Rare player inventory/ledger transactions using the existing two-participant journal. */
public final class PlayerInventoryTransaction {
    private final TransactionJournal journal;
    private final MinecraftServer server;
    private final PlayerPersistentState state;
    public PlayerInventoryTransaction(TransactionJournal journal,MinecraftServer server,PlayerPersistentState state){this.journal=journal;this.server=server;this.state=state;}
    public UUID execute(ServerPlayerEntity player,String kind,Consumer<NbtList> inventoryEdit,Consumer<PlayerStateStore> stateEdit){
        if(!server.isOnThread())throw new IllegalStateException("Inventory transaction requires server thread");
        if(journal.fenced())throw new IllegalStateException("Storage is fenced");
        try{
            // Full after-images start from CURRENT memory; unrelated inventory slots are preserved.
            var afterPlayer=player.writeNbt(new NbtCompound());var inventory=afterPlayer.getList("Inventory",NbtElement.COMPOUND_TYPE);
            inventoryEdit.accept(inventory);
            var candidate=PlayerStateStore.load(state.store().save());stateEdit.accept(candidate);
            var bytes=new ByteArrayOutputStream();NbtIo.writeCompressed(afterPlayer,bytes);
            var mutations=List.of(journal.mutation("playerdata/"+player.getUuid()+".dat",bytes.toByteArray()),
                    journal.mutation("data/arcanaworld_r2.dat",PlayerPersistentState.encode(candidate,server.getRegistryManager())));
            UUID transaction=journal.execute(player.getUuid(),kind,mutations,()->{
                player.getInventory().readNbt(inventory);stateEdit.accept(state.store());state.markDirty();
            });
            state.setDirty(false);player.getInventory().markDirty();player.currentScreenHandler.syncState();return transaction;
        }catch(IOException|RuntimeException failure){
            com.arcanaworld.ArcanaWorld.LOGGER.error("Inventory transaction failed closed; journal retained",failure);
            journal.fence();server.stop(false);throw new IllegalStateException("Inventory transaction failed closed; inspect retained journal",failure);
        }
    }
}
