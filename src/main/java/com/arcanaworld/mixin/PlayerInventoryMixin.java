package com.arcanaworld.mixin;
import com.arcanaworld.runtime.ArcanaRuntime;

import com.arcanaworld.item.ArcanaIdCardItem;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin {

    @Shadow
    @Final
    private List<DefaultedList<ItemStack>> combinedInventory;

    private final Map<Integer, ItemStack> arcanaworld$savedSoulbound = new HashMap<>();

    @Inject(method = "dropAll", at = @At("HEAD"))
    private void arcanaworld$preserveSoulboundBeforeDrop(CallbackInfo ci) {
        boolean remake = com.arcanaworld.runtime.ArcanaRuntime.enabled();
        arcanaworld$savedSoulbound.clear();
        int globalIndex = 0;
        for (DefaultedList<ItemStack> list : combinedInventory) {
            for (int i = 0; i < list.size(); i++) {
                ItemStack stack = list.get(i);
                if (!stack.isEmpty() && (remake ? com.arcanaworld.item.LoanComponents.borrowed(stack) : stack.getItem() instanceof ArcanaIdCardItem)) {
                    arcanaworld$savedSoulbound.put(globalIndex, stack.copy());
                    list.set(i, ItemStack.EMPTY);
                }
                globalIndex++;
            }
        }
    }

    @Inject(method = "dropAll", at = @At("RETURN"))
    private void arcanaworld$restoreSoulboundAfterDrop(CallbackInfo ci) {
        if (arcanaworld$savedSoulbound.isEmpty()) {
            return;
        }
        int globalIndex = 0;
        for (DefaultedList<ItemStack> list : combinedInventory) {
            for (int i = 0; i < list.size(); i++) {
                if (arcanaworld$savedSoulbound.containsKey(globalIndex)) {
                    list.set(i, arcanaworld$savedSoulbound.get(globalIndex));
                }
                globalIndex++;
            }
        }
        arcanaworld$savedSoulbound.clear();
    }
}
