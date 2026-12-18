package com.arcanaworld.mixin;

import com.arcanaworld.training.InventoryReceipts;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
abstract class PlayerInventoryReceiptMixin implements InventoryReceipts {
    @Unique private final Set<UUID> arcanaworld$receipts=new HashSet<>();
    public Set<UUID> arcanaInventoryReceipts(){return arcanaworld$receipts;}
    @Inject(method="writeCustomDataToNbt",at=@At("TAIL"))
    private void arcanaworld$writeReceipts(NbtCompound nbt,CallbackInfo ci){
        var list=new NbtList();for(var receipt:arcanaworld$receipts)list.add(NbtString.of(receipt.toString()));
        nbt.put("arcanaworld:inventory_receipts",list);
    }
    @Inject(method="readCustomDataFromNbt",at=@At("TAIL"))
    private void arcanaworld$readReceipts(NbtCompound nbt,CallbackInfo ci){
        arcanaworld$receipts.clear();var list=nbt.getList("arcanaworld:inventory_receipts",NbtElement.STRING_TYPE);
        for(int i=0;i<list.size();i++)arcanaworld$receipts.add(UUID.fromString(list.getString(i)));
    }
}
