package com.arcanaworld.item;

import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;

/** Central server transfer rule. Cursor pickup is denied; hotbar swaps stay inside the owner's inventory. */
public final class LoanInventoryPolicy {
    public static boolean blockedClick(ServerPlayerEntity player,ClickSlotC2SPacket packet){
        var handler=player.currentScreenHandler;int index=packet.getSlot();
        var slot=index>=0&&index<handler.slots.size()?handler.getSlot(index):null;
        ItemStack source=slot==null?ItemStack.EMPTY:slot.getStack();
        ItemStack hotbar=packet.getActionType()==SlotActionType.SWAP&&packet.getButton()>=0&&packet.getButton()<9?player.getInventory().getStack(packet.getButton()):ItemStack.EMPTY;
        if(!LoanComponents.borrowed(source)&&!LoanComponents.borrowed(hotbar)&&!LoanComponents.borrowed(handler.getCursorStack()))return false;
        if(LoanComponents.borrowed(handler.getCursorStack()))return true;
        if(slot==null||slot.inventory!=player.getInventory())return true;
        for(var stack:new ItemStack[]{source,hotbar}){var loan=stack.get(LoanComponents.CONTRACT);if(loan!=null&&!loan.owner().equals(player.getUuid()))return true;}
        return packet.getActionType()!=SlotActionType.SWAP
                &&!(packet.getActionType()==SlotActionType.QUICK_MOVE&&handler==player.playerScreenHandler);
    }
    public static void copyAfterRespawn(ServerPlayerEntity previous,ServerPlayerEntity next){
        for(int i=0;i<previous.getInventory().size();i++){
            var stack=previous.getInventory().getStack(i);var contract=stack.get(LoanComponents.CONTRACT);if(contract==null)continue;
            int count=0;for(int j=0;j<next.getInventory().size();j++)if(LoanComponents.belongsTo(next.getInventory().getStack(j),contract.owner(),contract.loan()))count++;
            if(count>1)throw new IllegalStateException("Duplicate loan after respawn");
            if(count==0){if(!next.getInventory().getStack(i).isEmpty())throw new IllegalStateException("Loan respawn destination occupied");next.getInventory().setStack(i,stack.copy());}
            previous.getInventory().setStack(i,ItemStack.EMPTY);
        }
    }
    private LoanInventoryPolicy(){}
}
