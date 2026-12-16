package com.arcanaworld.validation;

import com.arcanaworld.validation.mixin.PlayerSaveInvoker;
import com.arcanaworld.player.PlayerPersistentState;
import com.arcanaworld.runtime.ArcanaRuntime;
import com.arcanaworld.transaction.TransactionJournal;
import com.google.gson.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.nbt.*;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.test.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import java.nio.file.*;
import java.util.*;

/** Actual Minecraft JVM and Vanilla NBT, embedded actors; never real-client evidence. */
public class RecoveryGameTest implements FabricGameTest {
    public static String boundary(String scenario){
        if(scenario.startsWith("onboarding_"))return boundary(scenario.substring(scenario.indexOf("__")+2));
        return switch(scenario){
        case "prepared"->"AFTER_PREPARE";case "inventory_saved","mod_saved"->"AFTER_TARGET_0";case "committed"->"AFTER_APPLIED";
        case "corrupt_journal"->"AFTER_COMMIT";case "save_failure"->"TARGET_0_PRE_REPLACE";
        default->scenario.toUpperCase(java.util.Locale.ROOT);
    };}
    public static void checkpoint(Path world,String at,UUID transaction) throws java.io.IOException {
        String scenario=System.getProperty("arcanaworld.recovery.scenario"),phase=System.getProperty("arcanaworld.recovery.phase");
        String wanted=phase.equals("crash")&&(scenario.startsWith("recovery_")||scenario.contains("__recovery_"))?"AFTER_COMMIT":boundary(scenario);
        if(!at.equals(wanted))return;
        var file=world.resolve("recovery_checkpoint.json");var j=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        j.addProperty("pid",ProcessHandle.current().pid());j.addProperty("boundary",at);j.addProperty("transaction",transaction.toString());j.addProperty("phase",phase);Files.writeString(file,j.toString());
        if(scenario.equals("save_failure")||scenario.endsWith("__save_failure"))throw new java.io.IOException("Injected participant save failure; verify shutdown save fences");
        try{Thread.sleep(30000);}catch(InterruptedException e){Thread.currentThread().interrupt();}
        throw new java.io.IOException("Crash controller did not terminate checkpoint JVM");
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=180)
    public void storageBoundary(TestContext c){
        var server=c.getWorld().getServer();Path world=server.getSavePath(WorldSavePath.ROOT).toAbsolutePath().normalize();
        if(!world.toString().contains("run-recovery-validation"))throw new IllegalStateException("Non-disposable world");
        String phase=System.getProperty("arcanaworld.recovery.phase"),scenario=System.getProperty("arcanaworld.recovery.scenario");var state=PlayerPersistentState.get(server);
        if(scenario.startsWith("onboarding_")){OnboardingRecoveryGameTest.run(c,world,phase,scenario);return;}
        if(phase.equals("verify")){
            try{
                var checkpoint=JsonParser.parseString(Files.readString(world.resolve("recovery_checkpoint.json"))).getAsJsonObject();UUID id=UUID.fromString(checkpoint.get("player").getAsString());
                var nbt=NbtIo.readCompressed(world.resolve("playerdata/"+id+".dat"),NbtSizeTracker.of(16L*1024*1024));int charms=0,diamonds=0;
                for(var row:nbt.getList("Inventory",NbtElement.COMPOUND_TYPE))if(row instanceof NbtCompound item){if(item.getString("id").equals("arcanaworld:phoenix_rebirth_feather_charm"))charms+=item.getInt("count");if(item.getString("id").equals("minecraft:diamond"))diamonds+=item.getInt("count");}
                boolean committed=!Set.of("BEFORE_PREPARE","JOURNAL_PREPARED_PRE_REPLACE","AFTER_PREPARE","BEFORE_COMMIT","JOURNAL_COMMITTED_PRE_REPLACE").contains(boundary(scenario));
                int expected=committed?4:5;boolean cooldown=!state.store().ready(id,"rescue:phoenix");
                long transactionClock=checkpoint.get("logicalClock").getAsLong();
                if(committed&&(state.store().view(id).cooldowns().getOrDefault("rescue:phoenix",-1L)!=transactionClock+18000||state.store().view(id).cooldowns().getOrDefault("rescue:grace",-1L)!=transactionClock+200||nbt.getFloat("Health")!=6))throw new IllegalStateException("Phoenix deadline/grace/HP changed across recovery");
                if(charms!=expected||cooldown!=committed||diamonds!=7||state.store().view(id).credits()!=750)throw new IllegalStateException("Consistency failure: charms="+charms+" expected="+expected+" cooldown="+cooldown+" diamonds="+diamonds);
                new TransactionJournal(world).recover();new TransactionJournal(world).recover();
                var result=new JsonObject();result.addProperty("scenario",scenario);result.addProperty("expectedCharms",expected);result.addProperty("charms",charms);result.addProperty("phoenixCooldown",cooldown);result.addProperty("unrelatedDiamonds",diamonds);result.addProperty("crossFileConsistent",true);result.addProperty("repeatedReplayValidated",true);result.addProperty("embeddedActors",true);
                result.add("latencies",new Gson().toJsonTree(com.arcanaworld.data.LatencyMetrics.snapshot()));Files.writeString(world.resolve("recovery_result.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));c.complete();
            }catch(java.io.IOException e){throw new IllegalStateException(e);}return;
        }
        var p=c.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);state.store().progress(p.getUuid(),3,"arcanaworld:fire",4,1);state.store().credits(p.getUuid(),750);
        var charm=Registries.ITEM.get(Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"));
        p.getInventory().setStack(9,new ItemStack(charm));p.getInventory().setStack(17,p.getInventory().removeStack(9));
        for(int slot:List.of(18,19,20,40))p.getInventory().setStack(slot,new ItemStack(charm));
        p.getInventory().setStack(11,new ItemStack(Items.DIAMOND,7));
        c.runAtTick(70,()->{
            state.markDirty();state.save(world.resolve("data/arcanaworld_r2.dat").toFile(),c.getWorld().getRegistryManager());((PlayerSaveInvoker)server.getPlayerManager()).arcanaworld$savePlayer(p);
            var point=new JsonObject();point.addProperty("player",p.getUuidAsString());point.addProperty("scenario",scenario);point.addProperty("logicalClock",state.store().clock());
            try{Files.writeString(world.resolve("recovery_checkpoint.json"),point.toString());}catch(java.io.IOException e){throw new IllegalStateException(e);}
            ArcanaRuntime.transactions().journal().checkpoint((at,id)->checkpoint(world,at,id));p.setHealth(20);p.damage(p.getDamageSources().magic(),100);
            throw new IllegalStateException("Requested crash boundary was not reached");
        });
    }
}
