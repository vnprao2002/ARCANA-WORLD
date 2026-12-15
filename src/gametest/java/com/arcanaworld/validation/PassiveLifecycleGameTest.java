package com.arcanaworld.validation;

import com.arcanaworld.data.ContentCatalog;
import com.arcanaworld.magic.*;
import com.arcanaworld.player.*;
import com.arcanaworld.runtime.ArcanaRuntime;
import com.google.gson.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.*;
import net.minecraft.util.math.BlockPos;
import java.util.*;

/** Actual entity effects through accepted test-only casts; never installed in production. */
public class PassiveLifecycleGameTest implements FabricGameTest {
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=1600)
    public void passiveStatesSurviveActualProcessRestart(TestContext c){
        var s=PlayerPersistentState.get(c.getWorld().getServer()).store();
        var file=c.getWorld().getServer().getSavePath(net.minecraft.util.WorldSavePath.ROOT).resolve("passive_persistence_witness.json");
        if(java.nio.file.Files.exists(file)){
            try{
                var expected=JsonParser.parseString(java.nio.file.Files.readString(file)).getAsJsonObject();
                for(String school:List.of("fire","gravity","ice","lightning")){
                    var row=expected.getAsJsonObject(school);var view=s.view(UUID.fromString(row.get("player").getAsString()));
                    if(!view.activeSchool().equals("arcanaworld:"+school)||view.stance()!=row.get("stance").getAsBoolean()||view.charge()!=row.get("charge").getAsInt())throw new IllegalStateException("Restart changed passive state "+school);
                    for(var e:row.getAsJsonObject("cooldowns").entrySet())if(view.cooldowns().getOrDefault(e.getKey(),-1L)!=e.getValue().getAsLong())throw new IllegalStateException("Restart changed source deadline "+school);
                }
                com.arcanaworld.ArcanaWorld.LOGGER.info("[PASSIVE-PERSISTENCE] RESTORED all4types clock={}",s.clock());c.complete();return;
            }catch(java.io.IOException e){throw new IllegalStateException(e);}
        }
        var fire=player(c,"fire");var gravity=player(c,"gravity");var ice=player(c,"ice");var lightning=player(c,"lightning");
        var fireTarget=target(c,2);var electricTarget=target(c,6);var attacker=target(c,9);var catalog=catalog();
        fire.refreshPositionAndAngles(fireTarget.getX()-2,fireTarget.getY(),fireTarget.getZ(),0,0);lightning.refreshPositionAndAngles(electricTarget.getX()-2,electricTarget.getY(),electricTarget.getZ(),0,0);
        Map<String,CastService> runtimes=new HashMap<>();Map<String,ContentCatalog.Skill> skills=new HashMap<>();
        for(var entry:Map.of("fire",fire,"lightning",lightning).entrySet()){
            var p=entry.getValue();var target=entry.getKey().equals("fire")?fireTarget:electricTarget;
            var def=catalog.current().skills().values().stream().filter(d->d.school().equals("arcanaworld:"+entry.getKey())&&d.tier()==1).findFirst().orElseThrow();
            s.loadout(p.getUuid(),List.of(def.id(),"","",""),catalog.current());var cast=new CastService(catalog,s);runtimes.put(entry.getKey(),cast);skills.put(entry.getKey(),def);
            cast.register(def.id(),new CastService.Handler(){public boolean validate(UUID id,ContentCatalog.Skill skill){return p.canSee(target)&&p.squaredDistanceTo(target)<=skill.range()*skill.range();}
                public void release(UUID id,ContentCatalog.Skill skill,CastService.Identity owner){if(!ArcanaRuntime.passives().skillDamage(cast,owner,target,1))throw new IllegalStateException("Witness real skill hit failed");}});
            c.runAtTick(1200,()->{if(!cast.request(p.getUuid(),new CastService.Request(cast.session(),catalog.current().revision(),1,0,c.getWorld().getRegistryKey().getValue().toString(),0,0,1),true,false).accepted())throw new IllegalStateException("Witness request rejected");});
        }
        int end=1200+skills.values().stream().mapToInt(ContentCatalog.Skill::windupTicks).max().orElseThrow()+3;
        for(int tick=1201;tick<=end;tick++)c.runAtTick(tick,()->runtimes.values().forEach(CastService::tick));
        c.runAtTick(end+1,()->{
            if(!ArcanaRuntime.passives().toggle(gravity,false,false))throw new IllegalStateException("Witness stance failed");
            ice.timeUntilRegen=0;ice.damage(ice.getDamageSources().mobAttack(attacker),1);
            if(s.view(lightning.getUuid()).charge()!=20||s.ready(ice.getUuid(),"arcanaworld:ice_frost_reaction"))throw new IllegalStateException("Witness did not earn real charge/reaction");
            var data=new JsonObject();for(var entry:Map.of("fire",fire,"gravity",gravity,"ice",ice,"lightning",lightning).entrySet()){
                var view=s.view(entry.getValue().getUuid());var row=new JsonObject();row.addProperty("player",entry.getValue().getUuid().toString());row.addProperty("stance",view.stance());row.addProperty("charge",view.charge());row.add("cooldowns",new Gson().toJsonTree(view.cooldowns()));data.add(entry.getKey(),row);
            }
            try{java.nio.file.Files.writeString(file,new GsonBuilder().setPrettyPrinting().create().toJson(data));}catch(java.io.IOException e){throw new IllegalStateException(e);}
            PlayerPersistentState.get(c.getWorld().getServer()).markDirty();com.arcanaworld.ArcanaWorld.LOGGER.info("[PASSIVE-PERSISTENCE] SEEDED all4types clock={}",s.clock());c.complete();
        });
    }
    private ServerPlayerEntity player(TestContext c,String school){
        var p=c.createMockCreativeServerPlayerInWorld();p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        var s=PlayerPersistentState.get(c.getWorld().getServer()).store();s.progress(p.getUuid(),3,"arcanaworld:"+school,4,1);ArcanaRuntime.passives().activate(p);return p;
    }
    private ContentCatalog catalog(){
        try(var in=getClass().getResourceAsStream("/content_identities.json")){
            List<JsonObject> data=new ArrayList<>();
            for(var e:JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonArray()){
                var j=e.getAsJsonObject();String id=j.get("id").getAsString().split(":")[1],school=j.get("school").getAsString().split(":")[1];
                try(var source=getClass().getResourceAsStream("/data/arcanaworld/skills/"+school+"/"+id+".json")){data.add(JsonParser.parseReader(new java.io.InputStreamReader(source)).getAsJsonObject());}
            }
            var result=new ContentCatalog();result.reload(data);return result;
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    private net.minecraft.entity.mob.HuskEntity target(TestContext c,int x){
        // Husk avoids daylight damage confounding the passive DoT/arc assertions.
        var t=c.spawnEntity(EntityType.HUSK,new BlockPos(x,2,3));t.setAiDisabled(true);
        t.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0);
        t.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100);t.setHealth(100);return t;
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=210)
    public void fireBurnAcceptedCastExpiryAndSuspend(TestContext c){
        var p=player(c,"fire");var s=PlayerPersistentState.get(c.getWorld().getServer()).store();var t=target(c,2);p.refreshPositionAndAngles(t.getX()-2,t.getY(),t.getZ(),0,0);
        var catalog=catalog();var def=catalog.current().skills().get("arcanaworld:fire_spark_slash");s.loadout(p.getUuid(),List.of(def.id(),"","",""),catalog.current());
        var cast=new CastService(catalog,s);int[] releases={0};float[] after={0};
        cast.register(def.id(),new CastService.Handler(){public boolean validate(UUID id,ContentCatalog.Skill skill){return t.isAlive()&&p.canSee(t)&&p.squaredDistanceTo(t)<=skill.range()*skill.range();}
            public void release(UUID id,ContentCatalog.Skill skill,CastService.Identity owner){t.timeUntilRegen=0;if(!ArcanaRuntime.passives().skillDamage(cast,owner,t,1))throw new IllegalStateException("Confirmed skill hit rejected");after[0]=t.getHealth();releases[0]++;}});
        c.runAtTick(70,()->{var r=cast.request(p.getUuid(),new CastService.Request(cast.session(),catalog.current().revision(),1,0,c.getWorld().getRegistryKey().getValue().toString(),0,0,1),true,false);if(!r.accepted())throw new IllegalStateException(r.reason());});
        for(int i=71;i<=78;i++)c.runAtTick(i,cast::tick);
        c.runAtTick(100,()->{if(releases[0]!=1||t.getHealth()>=after[0]||!t.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.BURN))throw new IllegalStateException("Type A actual burn missing");});
        c.runAtTick(125,()->{if(t.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.BURN))throw new IllegalStateException("Burn did not expire");ArcanaRuntime.passives().suspend(p);if(s.outstanding(p.getUuid())!=0)throw new IllegalStateException("Reservation leak");
            var traces=ArcanaRuntime.passives().trace(p.getUuid());if(traces.stream().noneMatch(e->e.boundary().equals("ACTIVATE"))||traces.stream().noneMatch(e->e.boundary().equals("SKILL_HIT")))throw new IllegalStateException("Missing lifecycle trace");c.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=210)
    public void gravityStanceRealAttributesCleanupAndPersistence(TestContext c){
        var p=player(c,"gravity");var s=PlayerPersistentState.get(c.getWorld().getServer()).store();var service=ArcanaRuntime.passives();
        double base=p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).getBaseValue();
        p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE,20));
        if(service.toggle(p,false,false))throw new IllegalStateException("Freeze bypassed by intent hint");p.removeStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE);
        if(Math.abs(p.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)-base*.95)>1e-6)throw new IllegalStateException("Anchor speed");
        p.setVelocity(0,0,0);p.takeKnockback(1,1,0);if(Math.abs(p.getVelocity().horizontalLength()-.7)>1e-5)throw new IllegalStateException("Anchor knockback");
        if(!service.toggle(p,false,false)||service.toggle(p,false,false))throw new IllegalStateException("Stance cooldown/race");
        if(Math.abs(p.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)-base*1.08)>1e-6)throw new IllegalStateException("Orbit speed");
        long deadline=s.view(p.getUuid()).cooldowns().get("stance:arcanaworld:gravity");
        service.reset(p,PassiveLifecycle.ResetReason.LOGOUT);if(Math.abs(p.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)-base)>1e-6)throw new IllegalStateException("Logout attribute leak");service.resume(p);
        var origin=p.getServerWorld();double x=p.getX(),y=p.getY(),z=p.getZ();p.teleport(c.getWorld().getServer().getWorld(net.minecraft.world.World.NETHER),0,70,0,0,0);p.teleport(origin,x,y,z,0,0);
        // Embedded actor has no client to finish teleportation; this is not network evidence.
        p.onTeleportationDone();
        if(service.trace(p.getUuid()).stream().noneMatch(e->e.boundary().equals("RESET_DIMENSION_CHANGE")))throw new IllegalStateException("Actual dimension callback missing");
        service.reset(p,PassiveLifecycle.ResetReason.RELOAD);service.resume(p);
        var loaded=PlayerStateStore.load(s.save());if(!loaded.view(p.getUuid()).stance()||loaded.view(p.getUuid()).cooldowns().get("stance:arcanaworld:gravity")!=deadline)throw new IllegalStateException("Stance persistence reset");
        c.runAtTick(70,()->{p.damage(p.getDamageSources().magic(),200);if(p.isAlive()||s.view(p.getUuid()).stance()||s.ready(p.getUuid(),"stance:arcanaworld:gravity"))throw new IllegalStateException("Actual death reset ICD or retained stance");c.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=200)
    public void iceMeleeReactionExpiryAndIcdAcrossLifecycle(TestContext c){
        var p=player(c,"ice");var s=PlayerPersistentState.get(c.getWorld().getServer()).store();var t=target(c,2);double speed=t.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        c.runAtTick(70,()->{p.damage(p.getDamageSources().indirectMagic(t,t),1);if(!s.ready(p.getUuid(),"arcanaworld:ice_frost_reaction"))throw new IllegalStateException("Ranged magic was treated as melee");p.timeUntilRegen=0;
            p.damage(p.getDamageSources().mobAttack(t),1);long end=s.view(p.getUuid()).cooldowns().getOrDefault("arcanaworld:ice_frost_reaction",0L);
            if(end<=s.clock()||Math.abs(t.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)-speed*.9)>1e-6)throw new IllegalStateException("Ice actual slow");
            p.timeUntilRegen=0;p.damage(p.getDamageSources().mobAttack(t),1);if(s.view(p.getUuid()).cooldowns().get("arcanaworld:ice_frost_reaction")!=end)throw new IllegalStateException("Duplicate event refreshed ICD");
        });
        c.runAtTick(105,()->{if(Math.abs(t.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)-speed)>1e-6)throw new IllegalStateException("Ice expiry leak");
            var service=ArcanaRuntime.passives();service.reset(p,PassiveLifecycle.ResetReason.LOGOUT);service.resume(p);service.reset(p,PassiveLifecycle.ResetReason.DIMENSION_CHANGE);service.resume(p);service.reset(p,PassiveLifecycle.ResetReason.RELOAD);service.resume(p);
            if(s.ready(p.getUuid(),"arcanaworld:ice_frost_reaction")||PlayerStateStore.load(s.save()).ready(p.getUuid(),"arcanaworld:ice_frost_reaction"))throw new IllegalStateException("Lifecycle cleared ICD");c.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=2400)
    public void lightningAcceptedCastsTriggerDecayAndDeath(TestContext c){
        var p=player(c,"lightning");var s=PlayerPersistentState.get(c.getWorld().getServer()).store();var t=target(c,2);var secondary=target(c,3);p.refreshPositionAndAngles(t.getX()-2,t.getY(),t.getZ(),0,0);
        var catalog=catalog();var def=catalog.current().skills().values().stream().filter(d->d.school().equals("arcanaworld:lightning")&&d.tier()==1).findFirst().orElseThrow();
        s.loadout(p.getUuid(),List.of(def.id(),"","",""),catalog.current());var cast=new CastService(catalog,s);int interval=def.cooldownTicks()+def.windupTicks()+4;int finalTick=70+4*interval+def.windupTicks()+2;
        if(finalTick+280>=2300)throw new IllegalStateException("Fixture timeout must follow canonical cooldown");
        cast.register(def.id(),new CastService.Handler(){public boolean validate(UUID id,ContentCatalog.Skill skill){return t.isAlive()&&p.canSee(t)&&p.squaredDistanceTo(t)<=skill.range()*skill.range();}
            public void release(UUID id,ContentCatalog.Skill skill,CastService.Identity owner){t.timeUntilRegen=0;if(!ArcanaRuntime.passives().skillDamage(cast,owner,t,1))throw new IllegalStateException("D hit failed");}});
        for(int tick=70;tick<=finalTick;tick++)c.runAtTick(tick,cast::tick);
        for(int n=0;n<5;n++){final int index=n;c.runAtTick(70+n*interval,()->{var result=cast.request(p.getUuid(),new CastService.Request(cast.session(),catalog.current().revision(),index+1,0,c.getWorld().getRegistryKey().getValue().toString(),0,0,1),true,false);if(!result.accepted())throw new IllegalStateException(result.reason());});}
        c.runAtTick(finalTick,()->{if(secondary.getHealth()>96.01||s.view(p.getUuid()).charge()!=0||s.ready(p.getUuid(),"arcanaworld:lightning_voltage_reservoir"))throw new IllegalStateException("100 Voltage failed to release actual arc");
            if(ArcanaRuntime.passives().trace(p.getUuid()).stream().filter(e->e.boundary().equals("VOLTAGE_TRIGGER")).count()!=1)throw new IllegalStateException("Duplicate arc");
            if(PlayerStateStore.load(s.save()).ready(p.getUuid(),"arcanaworld:lightning_voltage_reservoir"))throw new IllegalStateException("Voltage ICD persistence");
            long deadline=s.view(p.getUuid()).cooldowns().get("arcanaworld:lightning_voltage_reservoir");
            p.damage(p.getDamageSources().magic(),200);if(s.view(p.getUuid()).charge()!=0||s.ready(p.getUuid(),"arcanaworld:lightning_voltage_reservoir")||s.view(p.getUuid()).cooldowns().get("arcanaworld:lightning_voltage_reservoir")!=deadline)throw new IllegalStateException("Actual death erased active ICD");c.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=500)
    public void lightningChargePersistsAcrossResetAndActuallyDecays(TestContext c){
        var p=player(c,"lightning");var s=PlayerPersistentState.get(c.getWorld().getServer()).store();var t=target(c,2);var catalog=catalog();p.refreshPositionAndAngles(t.getX()-2,t.getY(),t.getZ(),0,0);
        var def=catalog.current().skills().values().stream().filter(d->d.school().equals("arcanaworld:lightning")&&d.tier()==1).findFirst().orElseThrow();
        s.loadout(p.getUuid(),List.of(def.id(),"","",""),catalog.current());var cast=new CastService(catalog,s);
        cast.register(def.id(),new CastService.Handler(){public boolean validate(UUID id,ContentCatalog.Skill skill){return true;}
            public void release(UUID id,ContentCatalog.Skill skill,CastService.Identity owner){if(!ArcanaRuntime.passives().skillDamage(cast,owner,t,1))throw new IllegalStateException("Actual hit failed");}});
        c.runAtTick(70,()->{if(!cast.request(p.getUuid(),new CastService.Request(cast.session(),catalog.current().revision(),1,0,c.getWorld().getRegistryKey().getValue().toString(),0,0,1),true,false).accepted())throw new IllegalStateException("Fixture cast rejected");});
        for(int i=71;i<70+def.windupTicks()+3;i++)c.runAtTick(i,cast::tick);
        c.runAtTick(70+def.windupTicks()+3,()->{if(s.view(p.getUuid()).charge()!=20)throw new IllegalStateException("Wrong earned voltage");var service=ArcanaRuntime.passives();service.reset(p,PassiveLifecycle.ResetReason.LOGOUT);service.resume(p);
            if(PlayerStateStore.load(s.save()).view(p.getUuid()).charge()!=20)throw new IllegalStateException("Logout/persistence lost charge");});
        c.runAtTick(70+def.windupTicks()+270,()->{if(s.view(p.getUuid()).charge()>=20)throw new IllegalStateException("No actual OOC decay");c.complete();});
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=500)
    public void actualDatapackReloadPreservesStanceAndCooldown(TestContext c){
        var p=player(c,"gravity");var service=ArcanaRuntime.passives();var s=PlayerPersistentState.get(c.getWorld().getServer()).store();service.toggle(p,false,false);
        long deadline=s.view(p.getUuid()).cooldowns().get("stance:arcanaworld:gravity");
        c.runAtTick(150,()->c.getWorld().getServer().reloadResources(c.getWorld().getServer().getDataPackManager().getEnabledIds()).whenComplete((ignored,error)->c.getWorld().getServer().execute(()->{
            if(error!=null)throw new IllegalStateException("Actual reload failed",error);
            if(!s.view(p.getUuid()).stance()||s.view(p.getUuid()).cooldowns().get("stance:arcanaworld:gravity")!=deadline||service.trace(p.getUuid()).stream().noneMatch(e->e.boundary().equals("RESET_RELOAD")))throw new IllegalStateException("Reload reset persistent stance/ICD");c.complete();
        })));
    }
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void voltageOncePerAcceptedCastAndNoUnownedDamage(TestContext c){
        var p=player(c,"lightning");var s=PlayerPersistentState.get(c.getWorld().getServer()).store();var a=target(c,2);var b=target(c,3);var catalog=catalog();p.refreshPositionAndAngles(a.getX()-2,a.getY(),a.getZ(),0,0);
        var def=catalog.current().skills().values().stream().filter(d->d.school().equals("arcanaworld:lightning")&&d.tier()==1).findFirst().orElseThrow();var cast=new CastService(catalog,s);
        s.loadout(p.getUuid(),List.of(def.id(),"","",""),catalog.current());
        if(ArcanaRuntime.passives().skillDamage(cast,new CastService.Identity(cast.session(),999),a,1)||s.view(p.getUuid()).charge()!=0||a.getHealth()!=100)throw new IllegalStateException("Unowned skill hit accepted");
        cast.register(def.id(),new CastService.Handler(){public boolean validate(UUID id,ContentCatalog.Skill skill){return true;}
            public void release(UUID id,ContentCatalog.Skill skill,CastService.Identity owner){
                var cow=c.spawnEntity(EntityType.COW,new BlockPos(1,2,3));cow.setAiDisabled(true);
                ArcanaRuntime.passives().skillDamage(cast,owner,cow,1);if(s.view(p.getUuid()).charge()!=0)throw new IllegalStateException("Neutral animal farmed voltage");
                a.setInvulnerable(true);if(ArcanaRuntime.passives().skillDamage(cast,owner,a,1))throw new IllegalStateException("Invulnerable target farmed");a.setInvulnerable(false);
                if(!ArcanaRuntime.passives().skillDamage(cast,owner,a,1)||!ArcanaRuntime.passives().skillDamage(cast,owner,b,1)||s.view(p.getUuid()).charge()!=20)throw new IllegalStateException("AoE duplicated cast credit");
                ArcanaRuntime.passives().reset(p,PassiveLifecycle.ResetReason.RELOAD);ArcanaRuntime.passives().resume(p);b.timeUntilRegen=0;
                ArcanaRuntime.passives().skillDamage(cast,owner,b,1);if(s.view(p.getUuid()).charge()!=20)throw new IllegalStateException("Reload duplicated active cast credit");c.complete();}});
        c.runAtTick(70,()->{if(!cast.request(p.getUuid(),new CastService.Request(cast.session(),catalog.current().revision(),1,0,c.getWorld().getRegistryKey().getValue().toString(),0,0,1),true,false).accepted())throw new IllegalStateException("Cast rejected");});
        for(int i=71;i<70+def.windupTicks()+3;i++)c.runAtTick(i,cast::tick);
    }
}
