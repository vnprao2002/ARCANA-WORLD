package com.arcanaworld.mixin;

import com.arcanaworld.equipment.LoanPolicy;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Loan is inventory-bound; it cannot enter crafting, equipment processors or trade inputs. */
@Mixin(ScreenHandler.class)
abstract class LoanScreenMixin {
    @Inject(method="onSlotClick",at=@At("HEAD"),cancellable=true)
    private void arcanaworld$guardLoan(int slot,int button,SlotActionType action,PlayerEntity player,CallbackInfo ci){
        var screen=(ScreenHandler)(Object)this;
        boolean selected=slot>=0&&slot<screen.slots.size()&&LoanPolicy.borrowed(screen.slots.get(slot).getStack());
        boolean swapped=action==SlotActionType.SWAP&&button>=0&&button<player.getInventory().size()
            &&LoanPolicy.borrowed(player.getInventory().getStack(button));
        boolean cursor=LoanPolicy.borrowed(screen.getCursorStack());
        boolean ownSlot=slot>=0&&slot<screen.slots.size()&&screen.slots.get(slot).inventory==player.getInventory();
        // Rearrangement inside the owner's inventory remains usable, including a full hotbar.
        if((selected||swapped||cursor)&&(!ownSlot||(action!=SlotActionType.PICKUP&&action!=SlotActionType.SWAP)))ci.cancel();
    }
}
