package com.arcanaworld.validation;

import com.arcanaworld.runtime.ArcanaRuntime;
import com.arcanaworld.player.*;
import com.arcanaworld.item.LoanComponents;
import com.arcanaworld.registry.*;
import com.arcanaworld.transaction.PlayerInventoryTransaction;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.*;
import java.util.*;

/** Embedded-player server fixtures, not real-client or multiplayer acceptance. */
public class FirstPlayableGameTest implements FabricGameTest {
    private ServerPlayerEntity player(TestContext context){var p=context.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);return p;}
    private OnboardingInventory inventory(TestContext context){var server=context.getWorld().getServer();var state=PlayerPersistentState.get(server);return new OnboardingInventory(state.store(),new PlayerInventoryTransaction(ArcanaRuntime.transactions().journal(),server,state));}
    private static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}

    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void typedLoanIsIssuedOnceAndPreventsDropWearAndRecipeInput(TestContext context){
        var p=player(context);var adapter=inventory(context);var state=PlayerPersistentState.get(context.getWorld().getServer());
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());var loan=p.getInventory().getStack(0);var contract=loan.get(LoanComponents.CONTRACT);
            require(contract!=null&&contract.owner().equals(p.getUuid()),"Missing typed owned loan");
            require(state.store().onboarding(p.getUuid()).loan().equals(contract.loan()),"Loan inventory/ledger mismatch");
            require(p.getInventory().dropSelectedItem(true).isEmpty()&&p.getInventory().getStack(0)==loan,"Loan dropped or removed");
            loan.damage(23,p,net.minecraft.entity.EquipmentSlot.MAINHAND);require(loan.getDamage()==0,"Loan durability changed");
            var ordinary=new ItemStack(CombatContentRegistry.ARCANA_SPEAR);ordinary.damage(1,p,net.minecraft.entity.EquipmentSlot.MAINHAND);require(ordinary.getDamage()==1,"Ordinary spear inherited loan immunity");
            var recipe=new net.minecraft.recipe.ShapelessRecipe("",net.minecraft.recipe.book.CraftingRecipeCategory.MISC,new ItemStack(Items.STICK),net.minecraft.util.collection.DefaultedList.ofSize(1,net.minecraft.recipe.Ingredient.ofItems(CombatContentRegistry.ARCANA_SPEAR)));
            var matcher=new net.minecraft.recipe.RecipeMatcher();matcher.addInput(loan);require(!matcher.match(recipe,null),"Recipe matcher consumed borrowed equipment");matcher.addInput(ordinary);require(matcher.match(recipe,null),"Recipe matcher blocked ordinary owned spear");
            boolean rejected=false;try{adapter.register(p,ArcanaRuntime.contentSnapshot());}catch(IllegalStateException expected){rejected=true;}
            require(rejected&&!ArcanaRuntime.transactions().fenced(),"Duplicate issue was not safely rejected");
            require(loan.getMaxDamage()==650,"Wrong Tier2 durability");context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void serverSlotPacketsRejectCraftingButAllowOwnedHotbarRearrangement(TestContext context){
        var p=player(context);var adapter=inventory(context);
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());var loan=p.getInventory().getStack(0).get(LoanComponents.CONTRACT);
            click(p,1,0,net.minecraft.screen.slot.SlotActionType.SWAP);
            require(p.playerScreenHandler.getSlot(1).getStack().isEmpty()&&loan.equals(p.getInventory().getStack(0).get(LoanComponents.CONTRACT)),"Loan entered crafting grid");
            click(p,36,0,net.minecraft.screen.slot.SlotActionType.PICKUP);require(p.playerScreenHandler.getCursorStack().isEmpty(),"Loan escaped via cursor");
            click(p,9,0,net.minecraft.screen.slot.SlotActionType.SWAP);
            require(p.getInventory().getStack(0).isEmpty()&&loan.equals(p.getInventory().getStack(9).get(LoanComponents.CONTRACT)),"Allowed owner swap failed");context.complete();
        });
    }
    private static void click(ServerPlayerEntity p,int slot,int button,net.minecraft.screen.slot.SlotActionType action){
        p.networkHandler.onClickSlot(new net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket(p.currentScreenHandler.syncId,p.currentScreenHandler.getRevision(),slot,button,action,ItemStack.EMPTY,new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>()));
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void durableCompletionRevokesOnlyLoanAndDeliversLootOnce(TestContext context){
        var p=player(context);var adapter=inventory(context);var state=PlayerPersistentState.get(context.getWorld().getServer());
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());p.getInventory().setStack(10,new ItemStack(CombatContentRegistry.ARCANA_SPEAR));p.getInventory().setStack(11,new ItemStack(Items.DIAMOND,7));
            var ready=state.store().onboarding(p.getUuid());var attempt=UUID.randomUUID();var active=ready.start(attempt);state.store().onboarding(p.getUuid(),ready,active);
            var receipt=new OnboardingProgress.RewardReceipt(UUID.randomUUID(),true,true,"");
            adapter.revoke(p,active,active.complete(attempt,receipt),"tutorial_victory_settlement");
            require(p.getInventory().getStack(0).isEmpty()&&p.getInventory().getStack(10).isOf(CombatContentRegistry.ARCANA_SPEAR),"Revoked an ordinary spear or kept loan");
            require(adapter.claimItems(p)&&!adapter.claimItems(p),"Loot delivery not exactly once");
            require(p.getInventory().count(Items.STRING)==1&&p.getInventory().count(CombatContentRegistry.CAUSTIC_MUSHROOM_EXTRACT)==1,"Canonical loot quantity mismatch");
            require(p.getInventory().getStack(11).getCount()==7,"Unrelated inventory changed");
            var restored=PlayerStateStore.load(state.store().save()).onboarding(p.getUuid());require(restored.reward().id().equals(receipt.id())&&restored.reward().itemsDelivered()&&restored.reward().pendingNatureExperience()==25,"Receipt persistence mismatch");
            try{ArcanaRuntime.transactions().journal().recover();ArcanaRuntime.transactions().journal().recover();}catch(java.io.IOException e){throw new IllegalStateException(e);}
            require(p.getInventory().count(Items.STRING)==1,"Recovery duplicated reward");context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void deathDropPathRetainsSameTypedLoan(TestContext context){
        var p=player(context);var adapter=inventory(context);
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());var before=p.getInventory().getStack(0).get(LoanComponents.CONTRACT);
            p.getInventory().dropAll();var after=p.getInventory().getStack(0).get(LoanComponents.CONTRACT);
            require(before.equals(after),"Death inventory path lost the loan");context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void joinEventReconcilesInterruptedEncounterWithoutReissuingLoan(TestContext context){
        var p=player(context);var adapter=inventory(context);var state=PlayerPersistentState.get(context.getWorld().getServer());
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());var ready=state.store().onboarding(p.getUuid());state.store().onboarding(p.getUuid(),ready,ready.start(UUID.randomUUID()));
            var sender=net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.getSender(p);
            var event=net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.invoker();
            event.onPlayReady(p.networkHandler,sender,context.getWorld().getServer());event.onPlayReady(p.networkHandler,sender,context.getWorld().getServer());
            var failed=state.store().onboarding(p.getUuid());require(failed.stage()==OnboardingProgress.Stage.FAILED&&failed.loan().equals(ready.loan())&&failed.reward()==null,"Arrival left stale ACTIVE state or changed loan/reward");
            com.arcanaworld.item.LoanInventoryPolicy.requireTutorialLoanConsistency(p,failed);context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void tutorialLoanConsistencyRejectsDuplicatesWithoutDeletingInventory(TestContext context){
        var p=player(context);var adapter=inventory(context);var state=PlayerPersistentState.get(context.getWorld().getServer());
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());var progress=state.store().onboarding(p.getUuid());
            com.arcanaworld.item.LoanInventoryPolicy.requireTutorialLoanConsistency(p,progress);
            p.getInventory().setStack(8,p.getInventory().getStack(0).copy());boolean rejected=false;
            try{com.arcanaworld.item.LoanInventoryPolicy.requireTutorialLoanConsistency(p,progress);}catch(IllegalStateException expected){rejected=true;}
            require(rejected&&LoanComponents.borrowed(p.getInventory().getStack(0))&&LoanComponents.borrowed(p.getInventory().getStack(8)),"Ambiguous duplicates were accepted/deleted");
            p.getInventory().setStack(8,ItemStack.EMPTY);p.getInventory().setStack(7,p.getInventory().removeStack(0));
            com.arcanaworld.item.LoanInventoryPolicy.requireTutorialLoanConsistency(p,progress);context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=180)
    public void actualDeathAndRespawnRetainExactlyTheSameBorrowedSpear(TestContext context){
        var p=player(context);var adapter=inventory(context);var state=PlayerPersistentState.get(context.getWorld().getServer());
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());var ready=state.store().onboarding(p.getUuid());var active=ready.start(UUID.randomUUID());state.store().onboarding(p.getUuid(),ready,active);
            p.damage(p.getDamageSources().outOfWorld(),1000);require(!p.isAlive(),"Fixture did not actually die");
            var replacement=context.getWorld().getServer().getPlayerManager().respawnPlayer(p,false,net.minecraft.entity.Entity.RemovalReason.KILLED);
            int copies=0;for(int i=0;i<replacement.getInventory().size();i++)if(LoanComponents.belongsTo(replacement.getInventory().getStack(i),replacement.getUuid(),ready.loan()))copies++;
            require(copies==1&&state.store().onboarding(replacement.getUuid()).loan().equals(ready.loan()),"Actual respawn lost/duplicated loan identity");
            require(state.store().view(replacement.getUuid()).awakened().contains("arcanaworld:fire"),"Death reset awakening");context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=100)
    public void causticSpiderDeathCleanupUsesCanonicalFortyTicks(TestContext context){
        var spider=new com.arcanaworld.entity.CausticSpiderEntity(CreatureContentRegistry.CAUSTIC_SPIDER,context.getWorld());spider.setAiDisabled(true);
        spider.setPosition(net.minecraft.util.math.Vec3d.ofCenter(context.getAbsolutePos(new net.minecraft.util.math.BlockPos(2,2,2))));context.getWorld().spawnEntity(spider);
        context.runAtTick(10,()->{spider.damage(spider.getDamageSources().outOfWorld(),1000);require(!spider.isAlive(),"Death fixture still alive");});
        context.runAtTick(46,()->require(!spider.isRemoved(),"Corpse removed before40ticks"));
        context.runAtTick(53,()->{require(spider.isRemoved(),"Corpse remained beyond40ticks");context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=240)
    public void fireBurnFinisherKeepsOwnerCreditAndSettlesTrainingOnce(TestContext context){
        var p=player(context);var adapter=inventory(context);var state=PlayerPersistentState.get(context.getWorld().getServer());
        var spider=new com.arcanaworld.entity.CausticSpiderEntity(CreatureContentRegistry.CAUSTIC_SPIDER,context.getWorld());spider.setAiDisabled(true);
        var position=context.getAbsolutePos(new net.minecraft.util.math.BlockPos(2,2,2));p.refreshPositionAndAngles(position.getX(),position.getY(),position.getZ(),0,0);spider.setPosition(position.getX(),position.getY(),position.getZ()+3);context.getWorld().spawnEntity(spider);spider.setHealth(12);
        context.runAtTick(70,()->{
            adapter.register(p,ArcanaRuntime.contentSnapshot());var ready=state.store().onboarding(p.getUuid());var encounter=UUID.randomUUID();spider.training(p.getUuid(),encounter);state.store().onboarding(p.getUuid(),ready,ready.start(encounter));ArcanaRuntime.passives().activate(p);
            var request=ArcanaRuntime.helloContract(p);request.addProperty("kind","cast");request.addProperty("requestId",1);request.addProperty("slot",0);
            var aim=spider.getBoundingBox().getCenter().subtract(p.getEyePos()).normalize();request.addProperty("x",aim.x);request.addProperty("y",aim.y);request.addProperty("z",aim.z);ArcanaRuntime.acceptIntent(p,request.toString());
        });
        context.runAtTick(78,()->require(spider.isAlive()&&spider.getHealth()<2&&spider.hasStatusEffect(ArcanaStatusEffects.BURN),"Fixture must survive initial hit and die from real Burn"));
        context.runAtTick(155,()->{
            var completed=state.store().onboarding(p.getUuid());require(!spider.isAlive()&&completed.stage()==OnboardingProgress.Stage.COMPLETED,"Burn finisher lost training owner credit");
            require(completed.reward().pendingNatureExperience()==25,"Burn completion lost pending receipt");
            require(!LoanComponents.borrowed(p.getInventory().getStack(0)),"Burn completion did not revoke loan");
            var receipt=completed.reward().id();adapter.claimItems(p);require(!adapter.claimItems(p)&&state.store().onboarding(p.getUuid()).reward().id().equals(receipt),"Burn reward replay changed receipt");context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=180)
    public void productionSparkSlashAppliesRealFireDamageAndBurnAfterWindup(TestContext context){
        var p=player(context);var state=PlayerPersistentState.get(context.getWorld().getServer());
        var target=new com.arcanaworld.entity.CausticSpiderEntity(CreatureContentRegistry.CAUSTIC_SPIDER,context.getWorld());target.setAiDisabled(true);
        var position=context.getAbsolutePos(new net.minecraft.util.math.BlockPos(2,2,2));p.refreshPositionAndAngles(position.getX(),position.getY(),position.getZ(),0,0);target.setPosition(position.getX(),position.getY(),position.getZ()+3);context.getWorld().spawnEntity(target);
        state.store().progress(p.getUuid(),1,"arcanaworld:fire",1,1);state.store().loadout(p.getUuid(),List.of("arcanaworld:fire_spark_slash","","",""),ArcanaRuntime.contentSnapshot());ArcanaRuntime.passives().activate(p);
        context.runAtTick(80,()->{
            var request=ArcanaRuntime.helloContract(p);request.addProperty("kind","cast");request.addProperty("requestId",1);request.addProperty("slot",0);
            var aim=target.getBoundingBox().getCenter().subtract(p.getEyePos()).normalize();request.addProperty("x",aim.x);request.addProperty("y",aim.y);request.addProperty("z",aim.z);ArcanaRuntime.acceptIntent(p,request.toString());
            require(target.getHealth()==56,"Spark hit before windup");
        });
        context.runAtTick(88,()->{
            require(target.getHealth()<46&&target.getHealth()>43,"Missing canonical Fire weakness/damage");
            require(target.hasStatusEffect(ArcanaStatusEffects.BURN),"Fire passive burn not applied");
            require(!state.store().ready(p.getUuid(),"arcanaworld:fire_spark_slash")&&state.store().view(p.getUuid()).mana()<88,"Mana/cooldown was not committed");context.complete();
        });
    }
}
