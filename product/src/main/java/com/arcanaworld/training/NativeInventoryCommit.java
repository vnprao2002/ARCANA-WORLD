package com.arcanaworld.training;

import com.arcanaworld.mixin.PlayerManagerSaveInvoker;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.nbt.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

/** Native save catches IO errors internally, so verify the receipt on disk before settlement. */
public final class NativeInventoryCommit {
    private NativeInventoryCommit(){}
    public static void saveWithReceipt(ServerPlayerEntity player,UUID operation)throws IOException {
        if(!player.getServer().isOnThread())throw new IllegalStateException("Server thread required");
        ((InventoryReceipts)player).arcanaInventoryReceipts().add(operation);
        var expected=player.getInventory().writeNbt(new NbtList());
        ((PlayerManagerSaveInvoker)player.getServer().getPlayerManager()).arcanaSavePlayerData(player);
        var file=player.getServer().getSavePath(WorldSavePath.ROOT).resolve("playerdata/"+player.getUuid()+".dat");
        var nbt=NbtIo.readCompressed(file,NbtSizeTracker.of(16L*1024*1024));
        if(nbt!=null&&expected.equals(nbt.getList("Inventory",NbtElement.COMPOUND_TYPE))){var receipts=nbt.getList("arcanaworld:inventory_receipts",NbtElement.STRING_TYPE);
            for(int i=0;i<receipts.size();i++)if(receipts.getString(i).equals(operation.toString()))return;}
        throw new IOException("Native inventory save not confirmed for "+operation);
    }
}
