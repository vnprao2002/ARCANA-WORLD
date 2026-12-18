package com.arcanaworld.equipment;

import com.arcanaworld.player.ArcanaServer;
import com.arcanaworld.training.TrainingProgress;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/** One typed loan contract, shared by attack, inventory, use and recovery paths. */
public final class LoanPolicy {
    private LoanPolicy(){}
    public static boolean borrowed(ItemStack stack){return stack.contains(ProductComponents.TRAINING_LOAN);}
    public static boolean mayAttack(ServerPlayerEntity player,ItemStack stack,Entity target){
        var loan=stack.get(ProductComponents.TRAINING_LOAN);if(loan==null)return true;
        var progress=ArcanaServer.stateOf(player).training();
        return loan.owner().equals(player.getUuid()) && loan.loan().equals(progress.loan())
            && progress.state()==TrainingProgress.State.ACTIVE && progress.creature().equals(target.getUuid());
    }
    /** Keep the unique identity across death/retry; never replace ordinary owned spears. */
    public static boolean reconcile(ServerPlayerEntity player,TrainingProgress progress){
        if(progress.loan()==null)return true;
        var inventory=player.getInventory();boolean keep=!progress.loanRevokePending()
            && progress.state()!=TrainingProgress.State.COMPLETED&&progress.state()!=TrainingProgress.State.CANCELLED;boolean found=false;
        for(int i=0;i<inventory.size();i++){
            var stack=inventory.getStack(i);var loan=stack.get(ProductComponents.TRAINING_LOAN);
            if(loan==null || !loan.owner().equals(player.getUuid()) || !loan.loan().equals(progress.loan()))continue;
            if(!keep || found)inventory.setStack(i,ItemStack.EMPTY);else found=true;
        }
        var cursor=player.currentScreenHandler.getCursorStack();var cursorLoan=cursor.get(ProductComponents.TRAINING_LOAN);
        if(cursorLoan!=null&&cursorLoan.owner().equals(player.getUuid())&&cursorLoan.loan().equals(progress.loan())){
            if(!keep||found)player.currentScreenHandler.setCursorStack(ItemStack.EMPTY);else found=true;
        }
        if(keep&&!found){var stack=new ItemStack(ProductItems.SPEAR);stack.set(ProductComponents.TRAINING_LOAN,new LoanRecord(player.getUuid(),progress.loan()));
            if(!inventory.insertStack(stack))return false;}
        inventory.markDirty();player.currentScreenHandler.sendContentUpdates();return true;
    }
}
