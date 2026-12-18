package com.arcanaworld.validation;

import com.arcanaworld.item.LoanComponents;
import com.arcanaworld.player.*;
import com.arcanaworld.registry.CombatContentRegistry;
import com.arcanaworld.runtime.ArcanaRuntime;
import com.arcanaworld.transaction.*;
import com.arcanaworld.validation.mixin.PlayerSaveInvoker;
import com.google.gson.*;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.test.TestContext;
import java.nio.file.*;
import java.util.*;

/** Actual disposable server/JVM/NBT crash witness. Embedded actors are not real-client evidence. */
public final class OnboardingRecoveryGameTest {
    private static void require(boolean condition,String message){if(!condition)throw new IllegalStateException(message);}
    public static void run(TestContext context,Path world,String phase,String scenario){
        String operation=scenario.substring("onboarding_".length(),scenario.indexOf("__"));
        require(Set.of("issue","complete","cancel","claim").contains(operation),"Unknown onboarding crash adapter");
        var server=context.getWorld().getServer();var state=PlayerPersistentState.get(server);
        var adapter=new OnboardingInventory(state.store(),new PlayerInventoryTransaction(ArcanaRuntime.transactions().journal(),server,state));
        if(phase.equals("verify")){
            try{
                var point=JsonParser.parseString(Files.readString(world.resolve("recovery_checkpoint.json"))).getAsJsonObject();
                UUID owner=UUID.fromString(point.get("player").getAsString());
                String boundary=RecoveryGameTest.boundary(scenario);
                boolean committed=!Set.of("BEFORE_PREPARE","JOURNAL_PREPARED_PRE_REPLACE","AFTER_PREPARE","BEFORE_COMMIT","JOURNAL_COMMITTED_PRE_REPLACE").contains(boundary);
                Path playerFile=world.resolve("playerdata/"+owner+".dat"),modFile=world.resolve("data/arcanaworld_r2.dat");
                byte[] playerBytes=Files.readAllBytes(playerFile),modBytes=Files.readAllBytes(modFile);
                var nbt=NbtIo.readCompressed(playerFile,NbtSizeTracker.of(16L*1024*1024));
                var inventory=nbt.getList("Inventory",NbtElement.COMPOUND_TYPE);
                var progress=state.store().onboarding(owner);int loans=0,owned=0,diamonds=0,strings=0,verdant=0,extract=0;
                var before=NbtIo.readCompressed(world.resolve("onboarding_before_player.dat"),NbtSizeTracker.of(16L*1024*1024)).getList("Inventory",NbtElement.COMPOUND_TYPE);
                for(var row:inventory){var tag=(NbtCompound)row;var item=ItemStack.fromNbt(server.getRegistryManager(),tag).orElseThrow();
                    var loan=item.get(LoanComponents.CONTRACT);
                    if(loan!=null){loans+=item.getCount();require(loan.owner().equals(owner)&&loan.loan().equals(progress.loan())&&item.getDamage()==0,"Typed loan identity/owner/wear mismatch");}
                    else if(item.isOf(CombatContentRegistry.ARCANA_SPEAR)){owned+=item.getCount();require(item.getDamage()==17,"Ordinary spear changed");}
                    String id=net.minecraft.registry.Registries.ITEM.getId(item.getItem()).toString();
                    if(id.equals("minecraft:diamond"))diamonds+=item.getCount();if(id.equals("minecraft:string"))strings+=item.getCount();
                    if(id.equals("arcanaworld:raw_verdant"))verdant+=item.getCount();if(id.equals("arcanaworld:caustic_mushroom_extract"))extract+=item.getCount();
                }
                int expectedLoans=operation.equals("issue")?(committed?1:0):operation.equals("claim")?0:(committed?0:1);
                require(loans==expectedLoans&&owned==1&&diamonds==7,"Lost/duplicate loan or unrelated inventory");
                require(strings==5+(operation.equals("claim")&&committed?1:0)&&verdant==2+(operation.equals("claim")&&committed?1:0)&&extract==3+(operation.equals("claim")&&committed?1:0),"Reward duplication/loss");
                var expectedStage=operation.equals("issue")?(committed?OnboardingProgress.Stage.READY:OnboardingProgress.Stage.NEW):operation.equals("claim")?OnboardingProgress.Stage.COMPLETED:committed?(operation.equals("complete")?OnboardingProgress.Stage.COMPLETED:OnboardingProgress.Stage.CANCELLED):OnboardingProgress.Stage.ACTIVE;
                require(progress.stage()==expectedStage,"Inventory/ledger stage mismatch");
                if(progress.reward()!=null){require(progress.reward().id().toString().equals(point.get("receipt").getAsString())&&progress.reward().pendingNatureExperience()==25,"Receipt identity/EXP changed");require(progress.reward().itemsDelivered()==(operation.equals("claim")&&committed),"Receipt delivery mismatch");}
                require(state.store().view(owner).credits()==750&&state.store().view(owner).cooldowns().get("rescue:phoenix").longValue()==point.get("cooldown").getAsLong(),"Credits/cooldown reset");
                // Exact NBT equality for every slot outside this adapter's permitted mutation set.
                for(var row:before){var original=(NbtCompound)row;int slot=Byte.toUnsignedInt(original.getByte("Slot"));
                    if(slot==0||operation.equals("claim")&&Set.of(13,14,15).contains(slot))continue;
                    require(inventory.stream().anyMatch(original::equals),"Unrelated inventory entry overwritten: "+slot);
                }
                new TransactionJournal(world).recover();new TransactionJournal(world).recover();
                require(Arrays.equals(playerBytes,Files.readAllBytes(playerFile))&&Arrays.equals(modBytes,Files.readAllBytes(modFile)),"Repeated replay changed saved participants");
                var result=new JsonObject();result.addProperty("scenario",scenario);result.addProperty("operation",operation);result.addProperty("committed",committed);result.addProperty("stage",progress.stage().name());result.addProperty("loans",loans);result.addProperty("crossFileConsistent",true);result.addProperty("repeatedReplayValidated",true);result.addProperty("pendingNatureExperience",progress.reward()==null?0:25);result.addProperty("embeddedActors",true);
                result.add("latencies",new Gson().toJsonTree(com.arcanaworld.data.LatencyMetrics.snapshot()));
                Files.writeString(world.resolve("recovery_result.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));context.complete();
            }catch(java.io.IOException e){throw new IllegalStateException(e);}return;
        }
        var player=context.createMockCreativeServerPlayerInWorld();player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var owner=player.getUuid();var receipt=UUID.randomUUID();
        player.getInventory().setStack(11,new ItemStack(Items.DIAMOND,7));
        var ordinary=new ItemStack(CombatContentRegistry.ARCANA_SPEAR);ordinary.setDamage(17);player.getInventory().setStack(12,ordinary);
        player.getInventory().setStack(13,new ItemStack(Items.STRING,5));
        player.getInventory().setStack(14,new ItemStack(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","raw_verdant")),2));
        player.getInventory().setStack(15,new ItemStack(CombatContentRegistry.CAUSTIC_MUSHROOM_EXTRACT,3));player.getInventory().setStack(40,new ItemStack(Items.TORCH,4));
        context.runAtTick(70,()->{
            if(!operation.equals("issue")){
                adapter.register(player,ArcanaRuntime.contentSnapshot());var ready=state.store().onboarding(owner);var active=ready.start(UUID.randomUUID());state.store().onboarding(owner,ready,active);
                if(operation.equals("claim"))adapter.revoke(player,active,active.complete(active.encounter(),new OnboardingProgress.RewardReceipt(receipt,true,true,"")),"tutorial_complete");
            }
            state.store().credits(owner,750);var reservation=UUID.randomUUID();require(state.store().reserve(owner,reservation,0),"Cooldown setup reservation");state.store().commit(owner,reservation,"rescue:phoenix",18000);
            state.markDirty();state.save(world.resolve("data/arcanaworld_r2.dat").toFile(),server.getRegistryManager());((PlayerSaveInvoker)server.getPlayerManager()).arcanaworld$savePlayer(player);
            var point=new JsonObject();point.addProperty("player",owner.toString());point.addProperty("scenario",scenario);point.addProperty("receipt",receipt.toString());point.addProperty("cooldown",state.store().view(owner).cooldowns().get("rescue:phoenix"));
            try{Files.copy(world.resolve("playerdata/"+owner+".dat"),world.resolve("onboarding_before_player.dat"));Files.writeString(world.resolve("recovery_checkpoint.json"),point.toString());}catch(java.io.IOException e){throw new IllegalStateException(e);}
            ArcanaRuntime.transactions().journal().checkpoint((at,id)->RecoveryGameTest.checkpoint(world,at,id));
            var before=state.store().onboarding(owner);
            switch(operation){
                case "issue"->adapter.register(player,ArcanaRuntime.contentSnapshot());
                case "complete"->adapter.revoke(player,before,before.complete(before.encounter(),new OnboardingProgress.RewardReceipt(receipt,true,true,"")),"tutorial_complete");
                case "cancel"->adapter.revoke(player,before,before.cancel(),"tutorial_cancel");
                case "claim"->require(adapter.claimItems(player),"Reward claim rejected");
                default->throw new IllegalStateException("Unknown adapter");
            }
            throw new IllegalStateException("Requested onboarding crash boundary not reached");
        });
    }
    private OnboardingRecoveryGameTest(){}
}
