package com.arcanaworld.remake;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import java.util.*;

/** Runs only in the separate development test mod, never in the release jar. */
public class RemakeGameTests implements FabricGameTest {
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=140)
    public void phoenixInventoryAndOffhand(TestContext context){
        var p=context.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=RemakeState.get(context.getWorld().getServer()).store();store.progress(p.getUuid(),3,"arcanaworld:fire",4,1);
        var item=net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"));
        p.getInventory().setStack(9,new ItemStack(item));p.setStackInHand(Hand.OFF_HAND,new ItemStack(item));
        context.runAtTick(70,()->{p.setHealth(20);p.damage(p.getDamageSources().magic(),100);
            if(Math.abs(p.getHealth()-6)>.01||!p.getInventory().getStack(9).isEmpty()||p.getOffHandStack().isEmpty()||store.ready(p.getUuid(),"rescue:phoenix"))throw new IllegalStateException("Phoenix inventory/consume-one invariant");
            context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=140)
    public void phoenixOffhand(TestContext context){
        var p=context.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=RemakeState.get(context.getWorld().getServer()).store();store.progress(p.getUuid(),3,"arcanaworld:fire",4,1);
        var item=net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"));p.setStackInHand(Hand.OFF_HAND,new ItemStack(item));
        context.runAtTick(70,()->{p.setHealth(20);p.damage(p.getDamageSources().magic(),100);
            if(Math.abs(p.getHealth()-6)>.01||!p.getOffHandStack().isEmpty())throw new IllegalStateException("Phoenix offhand eligibility");context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE)
    public void persistenceRoundtrip(TestContext context){
        var state=RemakeState.get(context.getWorld().getServer());
        UUID id=UUID.randomUUID();state.store().progress(id,3,"arcanaworld:water",4,1);state.store().cooldown(id,"rescue:light",18000);
        var nbt=state.writeNbt(new net.minecraft.nbt.NbtCompound(),context.getWorld().getRegistryManager());
        var restored=RemakeState.read(nbt,context.getWorld().getRegistryManager()).store();
        if(restored.ready(id,"rescue:light")||!restored.view(id).activeSchool().equals("arcanaworld:water"))throw new IllegalStateException("Persistence invariant");
        context.complete();
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE, tickLimit=140)
    public void nonfatalArmorDoesNotRescue(TestContext context){
        var player=context.createMockCreativeServerPlayerInWorld();player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=RemakeState.get(context.getWorld().getServer()).store();store.progress(player.getUuid(),3,"arcanaworld:light",4,1);
        player.setStackInHand(Hand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
        context.runAtTick(70,()->{
        player.setHealth(20);player.setAbsorptionAmount(20);player.damage(player.getDamageSources().magic(),5);
        if(!store.ready(player.getUuid(),"rescue:light")||player.getOffHandStack().isEmpty()||player.getAbsorptionAmount()>=20)throw new IllegalStateException("Nonfatal mitigation/rescue invariant");
        context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE, tickLimit=140)
    public void lightBeforeTotemAndGraceDoesNotPreventDeath(TestContext context){
        var player=context.createMockCreativeServerPlayerInWorld();player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=RemakeState.get(context.getWorld().getServer()).store();store.progress(player.getUuid(),3,"arcanaworld:light",4,1);
        player.setStackInHand(Hand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));player.setHealth(20);
        player.getInventory().setStack(9,new ItemStack(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"))));
        context.runAtTick(70,()->{
        player.damage(player.getDamageSources().magic(),100);
        if(Math.abs(player.getHealth()-player.getMaxHealth()*.1f)>.01||player.getOffHandStack().isEmpty()||player.getInventory().getStack(9).isEmpty()||!store.ready(player.getUuid(),"rescue:phoenix")||store.ready(player.getUuid(),"rescue:light"))throw new IllegalStateException("Light priority consumed a lower-priority source");
        player.timeUntilRegen=0;player.damage(player.getDamageSources().magic(),200);
        boolean totemRetained=!player.getOffHandStack().isEmpty()||!context.getWorld().getEntitiesByClass(net.minecraft.entity.ItemEntity.class,
            player.getBoundingBox().expand(3),e->e.getStack().isOf(Items.TOTEM_OF_UNDYING)).isEmpty();
        if(player.isAlive()||!totemRetained)throw new IllegalStateException("Grace incorrectly made player immortal/consumed Totem");
        context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE, tickLimit=140)
    public void vanillaTotemRetainsEffectsAndConsumption(TestContext context){
        var player=context.createMockCreativeServerPlayerInWorld();player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=RemakeState.get(context.getWorld().getServer()).store();store.progress(player.getUuid(),3,"arcanaworld:fire",4,1);
        context.runAtTick(70,()->{
        player.setStackInHand(Hand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));player.setHealth(20);player.damage(player.getDamageSources().magic(),100);
        if(!player.isAlive()||!player.getOffHandStack().isEmpty()||store.ready(player.getUuid(),"rescue:grace")||!player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.REGENERATION))throw new IllegalStateException("Vanilla Totem changed");
        context.complete();});
    }
}
