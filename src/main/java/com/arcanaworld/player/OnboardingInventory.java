package com.arcanaworld.player;

import com.arcanaworld.item.LoanComponents;
import com.arcanaworld.registry.CombatContentRegistry;
import com.arcanaworld.transaction.PlayerInventoryTransaction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.*;

/** Durable issue/revocation. No loan is delivered by a plain give/insert/save sequence. */
public final class OnboardingInventory {
    public static final String PURPOSE="arcanaworld:registration_training";
    private final PlayerStateStore store;
    private final PlayerInventoryTransaction transactions;
    public OnboardingInventory(PlayerStateStore store,PlayerInventoryTransaction transactions){this.store=store;this.transactions=transactions;}
    public void register(ServerPlayerEntity player,com.arcanaworld.data.ContentCatalog.Snapshot catalog){
        var owner=player.getUuid();var before=store.onboarding(owner);
        if(before.stage()!=OnboardingProgress.Stage.NEW)throw new IllegalStateException("Tutorial already registered");
        if(!store.view(owner).awakened().isEmpty())throw new IllegalStateException("This registration is for a new Fire-only tutorial player");
        if(!player.currentScreenHandler.getCursorStack().isEmpty())throw new IllegalStateException("Clear cursor before registration");
        int slot=-1;for(int i=0;i<9;i++)if(player.getInventory().getStack(i).isEmpty()){slot=i;break;}
        if(slot<0)throw new IllegalStateException("One empty hotbar slot is required");
        UUID loan=UUID.randomUUID();var next=before.registered(loan);var item=new ItemStack(CombatContentRegistry.ARCANA_SPEAR);
        item.set(LoanComponents.CONTRACT,new LoanComponents.Contract(loan,owner,PURPOSE));
        NbtCompound encoded=(NbtCompound)item.encode(player.getRegistryManager());encoded.putByte("Slot",(byte)slot);
        transactions.execute(player,"tutorial_loan_issue",inventory->{
            if(inventory.stream().anyMatch(e->e instanceof NbtCompound tag&&Byte.toUnsignedInt(tag.getByte("Slot"))==Byte.toUnsignedInt(encoded.getByte("Slot"))))throw new IllegalStateException("Loan slot changed");
            inventory.add(encoded.copy());
        },candidate->{candidate.onboarding(owner,before,next);candidate.progress(owner,1,"arcanaworld:fire",1,1);
            candidate.loadout(owner,List.of("arcanaworld:fire_spark_slash","","",""),catalog);});
    }
    public void revoke(ServerPlayerEntity player,OnboardingProgress expected,OnboardingProgress next,String kind){
        if(expected.loan()==null||next.loan()==null||!expected.loan().equals(next.loan()))throw new IllegalArgumentException("Loan identity changed");
        transactions.execute(player,kind,inventory->{
            int matched=0;
            for(int i=inventory.size()-1;i>=0;i--){var tag=inventory.getCompound(i);var stack=ItemStack.fromNbt(player.getRegistryManager(),tag).orElseThrow();
                if(LoanComponents.belongsTo(stack,player.getUuid(),expected.loan())){if(stack.getCount()!=1)throw new IllegalStateException("Ambiguous loan count");inventory.remove(i);matched++;}
            }
            if(matched!=1)throw new IllegalStateException("Expected exactly one owned loan; original state retained");
        },candidate->candidate.onboarding(player.getUuid(),expected,next));
    }
    public boolean claimItems(ServerPlayerEntity player){
        var before=store.onboarding(player.getUuid());
        if(before.stage()!=OnboardingProgress.Stage.COMPLETED||before.reward().itemsDelivered())return false;
        List<ItemStack> rewards=new ArrayList<>();
        if(before.reward().verdant())rewards.add(new ItemStack(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","raw_verdant"))));
        if(before.reward().extract())rewards.add(new ItemStack(CombatContentRegistry.CAUSTIC_MUSHROOM_EXTRACT));
        rewards.add(new ItemStack(net.minecraft.item.Items.STRING));
        var stacks=new ArrayList<ItemStack>();for(int i=0;i<36;i++)stacks.add(player.getInventory().getStack(i).copy());
        for(var reward:rewards){boolean placed=false;
            for(var stack:stacks)if(!stack.isEmpty()&&ItemStack.areItemsAndComponentsEqual(stack,reward)&&stack.getCount()<stack.getMaxCount()){stack.increment(1);placed=true;break;}
            if(!placed)for(int i=0;i<36;i++)if(stacks.get(i).isEmpty()){stacks.set(i,reward.copy());placed=true;break;}
            if(!placed)return false;
        }
        var expectedInventory=player.writeNbt(new NbtCompound()).getList("Inventory",NbtElement.COMPOUND_TYPE).copy();
        var next=new OnboardingProgress(before.stage(),before.loan(),null,before.reward().delivered());
        transactions.execute(player,"tutorial_loot_delivery",inventory->{
            if(!inventory.equals(expectedInventory))throw new IllegalStateException("Reward inventory changed");
            inventory.removeIf(e->e instanceof NbtCompound tag&&Byte.toUnsignedInt(tag.getByte("Slot"))<36);
            for(int i=0;i<36;i++)if(!stacks.get(i).isEmpty()){
                var tag=(NbtCompound)stacks.get(i).encode(player.getRegistryManager());tag.putByte("Slot",(byte)i);inventory.add(tag);
            }
        },candidate->candidate.onboarding(player.getUuid(),before,next));
        return true;
    }
}
