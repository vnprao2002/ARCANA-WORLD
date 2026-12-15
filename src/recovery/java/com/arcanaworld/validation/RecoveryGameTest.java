package com.arcanaworld.validation;
import com.arcanaworld.validation.mixin.PlayerSaveInvoker;

import com.arcanaworld.data.AtomicStoreFile;
import com.arcanaworld.player.PlayerPersistentState;
import com.google.gson.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.nbt.*;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.test.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import java.nio.file.*;
import java.util.*;

/** External controller kills this Minecraft JVM at a real storage boundary. Never use on an Owner world. */
public class RecoveryGameTest implements FabricGameTest {
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=180)
    public void storageBoundary(TestContext c){
        var server=c.getWorld().getServer();Path world=server.getSavePath(WorldSavePath.ROOT).toAbsolutePath().normalize();
        if(!world.toString().contains("run-recovery-validation"))throw new IllegalStateException("Refusing non-disposable recovery world");
        String phase=System.getProperty("arcanaworld.recovery.phase"),scenario=System.getProperty("arcanaworld.recovery.scenario");
        var state=PlayerPersistentState.get(server);Path file=world.resolve("data/arcanaworld_r2.dat"),marker=world.resolve("recovery_checkpoint.json");
        if("verify".equals(phase)){
            try{
                var checkpoint=JsonParser.parseString(Files.readString(marker)).getAsJsonObject();UUID id=UUID.fromString(checkpoint.get("player").getAsString());
                var playerNbt=NbtIo.readCompressed(world.resolve("playerdata/"+id+".dat"),NbtSizeTracker.of(16L*1024*1024));
                int charms=0;for(var e:playerNbt.getList("Inventory",NbtElement.COMPOUND_TYPE))if(e instanceof NbtCompound item&&item.getString("id").equals("arcanaworld:phoenix_rebirth_feather_charm"))charms+=item.getInt("count");
                var view=state.store().view(id);boolean cooldown=!state.store().ready(id,"rescue:phoenix");boolean debit=view.credits()==250;
                boolean consistent=charms==0&&cooldown&&debit||charms==1&&!cooldown&&!debit;
                var result=new JsonObject();result.addProperty("scenario",scenario);result.addProperty("charms",charms);result.addProperty("phoenixCooldown",cooldown);result.addProperty("credits",view.credits());result.addProperty("crossFileConsistent",consistent);
                result.addProperty("receiptFixtureNotGameplayReward",true);result.addProperty("receiptReplayNoSecondDebit",!debit||state.store().recordOrdinaryDeath(id,1,true).insured()&&state.store().view(id).credits()==250);
                try(var paths=Files.list(file.getParent())){result.addProperty("orphanPreparedFiles",paths.filter(p->p.getFileName().toString().contains("pending-")).count());}
                var backup=PlayerPersistentState.loadStrict(file.resolveSibling("arcanaworld_r2.dat.bak"),c.getWorld().getRegistryManager());result.addProperty("backupReadable",backup.store().view(id).credits()==750);
                // Explicit recovery rehearsal in this disposable world, never automatic startup repair.
                if(scenario.equals("prepared")){
                    var corrupt=world.resolve("corrupt_probe.dat");Files.write(corrupt,new byte[]{1,2,3});
                    try{PlayerPersistentState.loadStrict(corrupt,c.getWorld().getRegistryManager());throw new AssertionError("Corrupt NBT accepted");}catch(IllegalStateException expected){}
                    AtomicStoreFile.write(corrupt,Files.readAllBytes(file.resolveSibling("arcanaworld_r2.dat.bak")));
                    result.addProperty("explicitBackupRecoveryValidated",PlayerPersistentState.loadStrict(corrupt,c.getWorld().getRegistryManager()).store().view(id).credits()==750);
                }
                Files.writeString(world.resolve("recovery_result.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));c.complete();
            }catch(java.io.IOException e){throw new IllegalStateException(e);}return;
        }
        var p=c.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        state.store().progress(p.getUuid(),3,"arcanaworld:fire",4,1);state.store().credits(p.getUuid(),750);
        p.getInventory().setStack(9,new ItemStack(Registries.ITEM.get(Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"))));
        c.runAtTick(70,()->{
            state.markDirty();server.save(false,true,false); // complete baseline across Vanilla and mod state
            ((PlayerSaveInvoker)server.getPlayerManager()).arcanaworld$savePlayer(p);
            state.markDirty();state.save(file.toFile(),c.getWorld().getRegistryManager());
            if(!Files.isRegularFile(world.resolve("playerdata/"+p.getUuidAsString()+".dat")))throw new IllegalStateException("Vanilla player file was not saved");
            p.setHealth(20);p.damage(p.getDamageSources().magic(),100);
            if(p.getHealth()!=6||!p.getInventory().getStack(9).isEmpty())throw new IllegalStateException("Actual Phoenix consumption failed");
            // Separate R2 receipt core fixture, not an implemented insurance/reward gameplay flow.
            state.store().recordOrdinaryDeath(p.getUuid(),1,true);state.markDirty();
            if(scenario.equals("inventory_saved"))((PlayerSaveInvoker)server.getPlayerManager()).arcanaworld$savePlayer(p);
            else if(scenario.equals("mod_saved"))state.save(file.toFile(),c.getWorld().getRegistryManager());
            else if(scenario.equals("prepared")){
                state.beforeReplace(prepared->awaitTermination(marker,p.getUuid(),scenario));state.save(file.toFile(),c.getWorld().getRegistryManager());
            }else if(scenario.equals("committed")){((PlayerSaveInvoker)server.getPlayerManager()).arcanaworld$savePlayer(p);state.save(file.toFile(),c.getWorld().getRegistryManager());}
            else throw new IllegalStateException("Unknown recovery checkpoint");
            try{awaitTermination(marker,p.getUuid(),scenario);}catch(java.io.IOException e){throw new IllegalStateException(e);}
        });
    }
    private void awaitTermination(Path marker,UUID player,String phase) throws java.io.IOException {
        var j=new JsonObject();j.addProperty("pid",ProcessHandle.current().pid());j.addProperty("player",player.toString());j.addProperty("phase",phase);
        Files.writeString(marker,j.toString());
        try{Thread.sleep(30000);}catch(InterruptedException e){Thread.currentThread().interrupt();}
        throw new java.io.IOException("External crash controller did not terminate the disposable JVM within30s");
    }
}
