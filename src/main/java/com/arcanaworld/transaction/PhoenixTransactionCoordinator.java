package com.arcanaworld.transaction;

import com.arcanaworld.combat.RescuePolicy;
import com.arcanaworld.player.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import java.io.*;
import java.util.*;

/** Phoenix adapter only; the journal owns durable commit/replay, not gameplay selection. */
public final class PhoenixTransactionCoordinator {
    private final TransactionJournal journal;
    private final MinecraftServer server;
    private final PlayerPersistentState state;
    public PhoenixTransactionCoordinator(TransactionJournal journal,MinecraftServer server,PlayerPersistentState state){
        this.journal=journal;this.server=server;this.state=state;state.saveAllowed(()->!journal.fenced());
    }
    public TransactionJournal journal(){return journal;}
    public boolean fenced(){return journal.fenced();}
    public void rescue(ServerPlayerEntity p,net.minecraft.item.ItemStack charm){
        if(!server.isOnThread())throw new IllegalStateException("Transaction must run on server thread");
        try{
            int slot=-1;for(int i=0;i<p.getInventory().main.size();i++)if(p.getInventory().main.get(i)==charm){slot=i;break;}
            if(slot<0&&p.getOffHandStack()==charm)slot=150;
            if(slot<0||charm.isEmpty())throw new IOException("Phoenix source slot changed");
            var player=p.writeNbt(new NbtCompound());var inventory=player.getList("Inventory",NbtElement.COMPOUND_TYPE);boolean found=false;
            for(int i=0;i<inventory.size();i++){var item=inventory.getCompound(i);if(Byte.toUnsignedInt(item.getByte("Slot"))!=slot)continue;
                if(!item.getString("id").equals("arcanaworld:phoenix_rebirth_feather_charm")||item.getInt("count")!=charm.getCount())throw new IOException("Phoenix NBT/source mismatch");
                if(charm.getCount()==1)inventory.remove(i);else item.putInt("count",charm.getCount()-1);found=true;break;}
            if(!found)throw new IOException("Phoenix source absent from serialized inventory");
            player.putFloat("Health",p.getMaxHealth()*.30f);player.putShort("Fire",(short)0);
            var effects=player.getList("active_effects",NbtElement.COMPOUND_TYPE);
            effects.removeIf(e->e instanceof NbtCompound effect&&Set.of("arcanaworld:burn","minecraft:poison").contains(effect.getString("id")));
            var candidate=PlayerStateStore.load(state.store().save());RescuePolicy.succeeded(candidate,p.getUuid(),RescuePolicy.Source.PHOENIX);
            var bytes=new ByteArrayOutputStream();NbtIo.writeCompressed(player,bytes);
            var mutations=List.of(journal.mutation("playerdata/"+p.getUuid()+".dat",bytes.toByteArray()),
                journal.mutation("data/arcanaworld_r2.dat",PlayerPersistentState.encode(candidate,server.getRegistryManager())));
            journal.execute(p.getUuid(),"phoenix_rescue",mutations,()->{
                charm.decrement(1);p.setHealth(p.getMaxHealth()*.30f);p.extinguish();
                p.removeStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.BURN);p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.POISON);
                RescuePolicy.succeeded(state.store(),p.getUuid(),RescuePolicy.Source.PHOENIX);state.markDirty();
            });
            state.setDirty(false);
        }catch(IOException|RuntimeException failure){
            journal.fence();server.stop(false);throw new IllegalStateException("Phoenix transaction failed; storage fenced; inspect journal before restart",failure);
        }
    }
}
