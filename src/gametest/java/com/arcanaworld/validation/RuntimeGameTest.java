package com.arcanaworld.validation;
import com.arcanaworld.player.PlayerPersistentState;
import com.arcanaworld.infusion.LastStand;
import com.arcanaworld.infusion.InfusionComponents;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import java.util.*;

/** Runs only in the separate development test mod, never in the release jar. */
public class RuntimeGameTest implements FabricGameTest {
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE)
    public void processRestartCooldownWitness(TestContext context){
        var state=PlayerPersistentState.get(context.getWorld().getServer());var store=state.store();
        var id=UUID.fromString("20261215-0000-4000-8000-000000000002");
        boolean restored=store.view(id).cooldowns().containsKey(LastStand.ICD);
        if(restored){if(store.ready(id,LastStand.ICD))throw new IllegalStateException("Witness ICD expired/reset; use a fresh validation world after >3600 cumulative ticks");}
        else {if(!LastStand.trigger(store,id,4,3,20,true))throw new IllegalStateException("Witness setup failed");state.markDirty();}
        com.arcanaworld.ArcanaWorld.LOGGER.info("[PERSISTENCE-WITNESS] mode={} clock={} deadline={}",restored?"RESTORED":"SEEDED",store.clock(),store.view(id).cooldowns().get(LastStand.ICD));
        context.complete();
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE)
    public void corruptNbtQuarantineAndSaveFailure(TestContext context){
        try{
            var dir=java.nio.file.Files.createTempDirectory("arcana-r2-corrupt-");var file=dir.resolve("state.dat");
            java.nio.file.Files.write(file,new byte[]{1,2,3});byte[] original=java.nio.file.Files.readAllBytes(file);
            try{PlayerPersistentState.loadStrict(file,context.getWorld().getRegistryManager());throw new AssertionError("Corrupt NBT accepted");}
            catch(IllegalStateException expected){}
            if(!java.util.Arrays.equals(original,java.nio.file.Files.readAllBytes(file)))throw new IllegalStateException("Original corrupt file overwritten");
            try(var files=java.nio.file.Files.list(dir)){if(files.filter(p->p.getFileName().toString().contains("quarantine-")).count()!=1)throw new IllegalStateException("Missing quarantine copy");}
            var state=new PlayerPersistentState();state.markDirty();var blocked=java.nio.file.Files.createDirectory(dir.resolve("blocked.dat"));
            try{state.save(blocked.toFile(),context.getWorld().getRegistryManager());throw new AssertionError("Save failure hidden");}
            catch(java.io.UncheckedIOException expected){}
            if(!state.isDirty())throw new IllegalStateException("Failed save cleared dirty flag");
            context.complete();
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=140)
    public void lastStandDoesNotOverwriteVanillaAbsorption(TestContext context){
        var p=armored(context,true);var store=PlayerPersistentState.get(context.getWorld().getServer()).store();
        context.runAtTick(70,()->{p.setHealth(5);p.damage(p.getDamageSources().magic(),2);
            p.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_ABSORPTION).setBaseValue(4);p.setAbsorptionAmount(2);
            p.timeUntilRegen=0;p.damage(p.getDamageSources().magic(),4);
            if(Math.abs(p.getHealth()-3)>.01||Math.abs(p.getAbsorptionAmount()-1)>.01||store.lastStandShield(p.getUuid())!=0)throw new IllegalStateException("Shield/Vanilla absorption: hp="+p.getHealth()+" absorption="+p.getAbsorptionAmount()+" shield="+store.lastStandShield(p.getUuid()));context.complete();});
    }
    private net.minecraft.server.network.ServerPlayerEntity armored(TestContext context,boolean typed) {
        var p=context.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var armor=new ItemStack(Items.LEATHER_CHESTPLATE);
        if(typed)armor.set(InfusionComponents.APPLIED,new InfusionComponents.Applied(List.of("arcanaworld:last_stand")));
        else armor.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME,net.minecraft.text.Text.literal("Last Stand"));
        p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST,armor);return p;
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=190)
    public void lastStandThresholdAbsorptionAndIcd(TestContext context){
        var p=armored(context,true);var store=PlayerPersistentState.get(context.getWorld().getServer()).store();
        context.runAtTick(70,()->{p.setHealth(5);p.damage(p.getDamageSources().magic(),2);
            if(Math.abs(p.getHealth()-3)>.01||Math.abs(store.lastStandShield(p.getUuid())-3)>.01)throw new IllegalStateException("Nonfatal threshold did not create 15% shield");
            var saved=PlayerPersistentState.get(context.getWorld().getServer()).writeNbt(new net.minecraft.nbt.NbtCompound(),context.getWorld().getRegistryManager());
            if(PlayerPersistentState.read(saved,context.getWorld().getRegistryManager()).store().ready(p.getUuid(),LastStand.ICD))throw new IllegalStateException("ICD lost from NBT");
            p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST,ItemStack.EMPTY);p.timeUntilRegen=0;p.damage(p.getDamageSources().magic(),2);
            if(Math.abs(p.getHealth()-3)>.01||Math.abs(store.lastStandShield(p.getUuid())-1)>.01)throw new IllegalStateException("Shield absorption or unequip invariant");
            p.setHealth(5);p.timeUntilRegen=0;p.damage(p.getDamageSources().magic(),3);
            if(Math.abs(p.getHealth()-3)>.01||store.lastStandShield(p.getUuid())!=0)throw new IllegalStateException("Shield refreshed/stacked or incorrect absorption");
        });
        context.runAtTick(155,()->{if(store.lastStandShield(p.getUuid())!=0||store.ready(p.getUuid(),LastStand.ICD))throw new IllegalStateException("Expiry/ICD invariant");context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=140)
    public void lastStandNeverRescuesOrTriggersOnLightRevival(TestContext context){
        var dead=armored(context,true);var light=armored(context,true);var named=armored(context,false);
        var store=PlayerPersistentState.get(context.getWorld().getServer()).store();store.progress(light.getUuid(),3,"arcanaworld:light",4,1);
        light.setStackInHand(Hand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
        context.runAtTick(70,()->{
            dead.setHealth(5);dead.damage(dead.getDamageSources().magic(),100);
            light.setHealth(5);light.damage(light.getDamageSources().magic(),100);
            named.setHealth(5);named.damage(named.getDamageSources().magic(),2);
            if(dead.isAlive()||!store.ready(dead.getUuid(),LastStand.ICD))throw new IllegalStateException("Last Stand incorrectly rescued fatal damage");
            if(Math.abs(light.getHealth()-2)>.01||light.getOffHandStack().isEmpty()||!store.ready(light.getUuid(),LastStand.ICD)||store.lastStandShield(light.getUuid())!=0)throw new IllegalStateException("Rescue triggered Last Stand");
            if(store.lastStandShield(named.getUuid())!=0||!store.ready(named.getUuid(),LastStand.ICD))throw new IllegalStateException("Display name accepted as infusion");
            context.complete();
        });
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=140)
    public void lastStandFatalDelegatesPhoenixAndTotem(TestContext context){
        var phoenix=armored(context,true);var totem=armored(context,true);var store=PlayerPersistentState.get(context.getWorld().getServer()).store();
        phoenix.getInventory().setStack(9,new ItemStack(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"))));
        totem.setStackInHand(Hand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
        context.runAtTick(70,()->{phoenix.setHealth(5);totem.setHealth(5);phoenix.damage(phoenix.getDamageSources().magic(),100);totem.damage(totem.getDamageSources().magic(),100);
            if(Math.abs(phoenix.getHealth()-6)>.01||!phoenix.getInventory().getStack(9).isEmpty()||!totem.isAlive()||!totem.getOffHandStack().isEmpty())throw new IllegalStateException("Fatal sources changed");
            if(!store.ready(phoenix.getUuid(),LastStand.ICD)||!store.ready(totem.getUuid(),LastStand.ICD))throw new IllegalStateException("Fatal source spent shield ICD");context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=140)
    public void phoenixInventoryAndOffhand(TestContext context){
        var p=context.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=PlayerPersistentState.get(context.getWorld().getServer()).store();store.progress(p.getUuid(),3,"arcanaworld:fire",4,1);
        var item=net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"));
        p.getInventory().setStack(9,new ItemStack(item));p.setStackInHand(Hand.OFF_HAND,new ItemStack(item));
        context.runAtTick(70,()->{p.setHealth(20);p.damage(p.getDamageSources().magic(),100);
            if(Math.abs(p.getHealth()-6)>.01||!p.getInventory().getStack(9).isEmpty()||p.getOffHandStack().isEmpty()||store.ready(p.getUuid(),"rescue:phoenix"))throw new IllegalStateException("Phoenix inventory/consume-one invariant");
            context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=140)
    public void phoenixOffhand(TestContext context){
        var p=context.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=PlayerPersistentState.get(context.getWorld().getServer()).store();store.progress(p.getUuid(),3,"arcanaworld:fire",4,1);
        var item=net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"));p.setStackInHand(Hand.OFF_HAND,new ItemStack(item));
        context.runAtTick(70,()->{p.setHealth(20);p.damage(p.getDamageSources().magic(),100);
            if(Math.abs(p.getHealth()-6)>.01||!p.getOffHandStack().isEmpty())throw new IllegalStateException("Phoenix offhand eligibility");context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE)
    public void persistenceRoundtrip(TestContext context){
        var state=PlayerPersistentState.get(context.getWorld().getServer());
        UUID id=UUID.randomUUID();state.store().progress(id,3,"arcanaworld:water",4,1);state.store().cooldown(id,"rescue:light",18000);
        var nbt=state.writeNbt(new net.minecraft.nbt.NbtCompound(),context.getWorld().getRegistryManager());
        var restored=PlayerPersistentState.read(nbt,context.getWorld().getRegistryManager()).store();
        if(restored.ready(id,"rescue:light")||!restored.view(id).activeSchool().equals("arcanaworld:water"))throw new IllegalStateException("Persistence invariant");
        context.complete();
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE, tickLimit=140)
    public void nonfatalArmorDoesNotRescue(TestContext context){
        var player=context.createMockCreativeServerPlayerInWorld();player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=PlayerPersistentState.get(context.getWorld().getServer()).store();store.progress(player.getUuid(),3,"arcanaworld:light",4,1);
        player.setStackInHand(Hand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
        context.runAtTick(70,()->{
        player.setHealth(20);player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_ABSORPTION).setBaseValue(20);player.setAbsorptionAmount(20);player.damage(player.getDamageSources().magic(),5);
        if(!store.ready(player.getUuid(),"rescue:light")||player.getOffHandStack().isEmpty()||Math.abs(player.getAbsorptionAmount()-15)>.01||player.getHealth()!=20)throw new IllegalStateException("Nonfatal absorption/rescue invariant");
        context.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE, tickLimit=140)
    public void lightBeforeTotemAndGraceDoesNotPreventDeath(TestContext context){
        var player=context.createMockCreativeServerPlayerInWorld();player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var store=PlayerPersistentState.get(context.getWorld().getServer()).store();store.progress(player.getUuid(),3,"arcanaworld:light",4,1);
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
        var store=PlayerPersistentState.get(context.getWorld().getServer()).store();store.progress(player.getUuid(),3,"arcanaworld:fire",4,1);
        context.runAtTick(70,()->{
        player.setStackInHand(Hand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));player.setHealth(20);player.damage(player.getDamageSources().magic(),100);
        if(!player.isAlive()||!player.getOffHandStack().isEmpty()||store.ready(player.getUuid(),"rescue:grace")||!player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.REGENERATION))throw new IllegalStateException("Vanilla Totem changed");
        context.complete();});
    }
}
