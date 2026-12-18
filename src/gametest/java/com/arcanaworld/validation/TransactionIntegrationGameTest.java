package com.arcanaworld.validation;

import com.arcanaworld.runtime.ArcanaRuntime;
import com.arcanaworld.player.*;
import com.arcanaworld.data.AtomicStoreFile;
import com.arcanaworld.transaction.TransactionJournal;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.registry.Registries;
import net.minecraft.test.*;
import net.minecraft.util.*;
import java.util.*;

public class TransactionIntegrationGameTest implements FabricGameTest {
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void independentPhoenixPlayersKeepUnrelatedInventory(TestContext c){
        var first=player(c);var second=player(c);var state=PlayerPersistentState.get(c.getWorld().getServer());var world=c.getWorld().getServer().getSavePath(WorldSavePath.ROOT);
        c.runAtTick(70,()->{first.damage(first.getDamageSources().magic(),100);second.damage(second.getDamageSources().magic(),100);
            for(var p:List.of(first,second)){
                if(p.getHealth()!=6||!p.getInventory().getStack(17).isEmpty()||p.getInventory().getStack(18).getCount()!=1||p.getOffHandStack().getCount()!=1||p.getInventory().getStack(11).getCount()!=7||state.store().ready(p.getUuid(),"rescue:phoenix"))throw new IllegalStateException("Phoenix independent player transaction mismatch");
            }
            // A subsequent unrelated save must not be overwritten by completed receipt replay.
            first.getInventory().setStack(11,new ItemStack(Items.DIAMOND,9));
            try{var bytes=new java.io.ByteArrayOutputStream();NbtIo.writeCompressed(first.writeNbt(new NbtCompound()),bytes);var file=world.resolve("playerdata/"+first.getUuid()+".dat");AtomicStoreFile.write(file,bytes.toByteArray());
                byte[] before=java.nio.file.Files.readAllBytes(file);new TransactionJournal(world).recover();new TransactionJournal(world).recover();
                if(!Arrays.equals(before,java.nio.file.Files.readAllBytes(file)))throw new IllegalStateException("Completed receipt overwrote unrelated inventory");
            }catch(java.io.IOException e){throw new IllegalStateException(e);}c.complete();
        });
    }
    private net.minecraft.server.network.ServerPlayerEntity player(TestContext c){
        var p=c.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        PlayerPersistentState.get(c.getWorld().getServer()).store().progress(p.getUuid(),3,"arcanaworld:fire",4,1);
        var charm=Registries.ITEM.get(Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"));
        p.getInventory().setStack(9,new ItemStack(charm));p.getInventory().setStack(17,p.getInventory().removeStack(9));p.getInventory().setStack(18,new ItemStack(charm));p.getInventory().setStack(40,new ItemStack(charm));p.getInventory().setStack(11,new ItemStack(Items.DIAMOND,7));return p;
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void receiptStorageFixtureCommitsConsecutivelyAndNeverDebitsTwice(TestContext c){
        var p=player(c);var state=PlayerPersistentState.get(c.getWorld().getServer());state.store().credits(p.getUuid(),1000);
        c.runAtTick(70,()->{
            try{var journal=ArcanaRuntime.transactions().journal();
                for(int sequence=1;sequence<=2;sequence++){
                    final int receipt=sequence;var candidate=PlayerStateStore.load(state.store().save());candidate.recordOrdinaryDeath(p.getUuid(),receipt,true);
                    var bytes=new java.io.ByteArrayOutputStream();NbtIo.writeCompressed(p.writeNbt(new NbtCompound()),bytes);
                    journal.execute(p.getUuid(),"receipt_storage_fixture",List.of(journal.mutation("playerdata/"+p.getUuid()+".dat",bytes.toByteArray()),journal.mutation("data/arcanaworld_r2.dat",PlayerPersistentState.encode(candidate,c.getWorld().getRegistryManager()))),()->state.store().recordOrdinaryDeath(p.getUuid(),receipt,true));
                    long balance=state.store().view(p.getUuid()).credits();state.store().recordOrdinaryDeath(p.getUuid(),receipt,true);
                    if(state.store().view(p.getUuid()).credits()!=balance)throw new IllegalStateException("Receipt debited twice");
                }
                if(state.store().view(p.getUuid()).credits()!=0||p.getInventory().getStack(11).getCount()!=7)throw new IllegalStateException("Consecutive receipt fixture mismatch");c.complete();
            }catch(java.io.IOException e){throw new IllegalStateException(e);}
        });
    }
}
