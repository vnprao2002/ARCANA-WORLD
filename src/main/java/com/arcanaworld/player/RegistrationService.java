package com.arcanaworld.player;

import com.arcanaworld.data.ContentCatalog;
import com.arcanaworld.entity.*;
import com.arcanaworld.network.RuntimeMessage;
import com.arcanaworld.registry.CreatureContentRegistry;
import com.arcanaworld.transaction.*;
import com.arcanaworld.worldgen.SafeSpawnPosition;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Server-owned registration/tutorial lifecycle. World creatures reconcile against the durable ledger. */
public final class RegistrationService {
    private final MinecraftServer server;
    private final PlayerPersistentState state;
    private final ContentCatalog catalog;
    private final OnboardingInventory inventory;
    private final Map<UUID,UUID> dialogs=new HashMap<>();
    private final Map<UUID,CausticSpiderEntity> encounters=new HashMap<>();
    private record DeathClaim(CausticSpiderEntity creature,DamageSource source) {}
    private final List<DeathClaim> pendingDeaths=new ArrayList<>();
    private boolean reconciled;
    public RegistrationService(MinecraftServer server,PlayerPersistentState state,ContentCatalog catalog,TransactionJournal journal){
        this.server=server;this.state=state;this.catalog=catalog;inventory=new OnboardingInventory(state.store(),new PlayerInventoryTransaction(journal,server,state));
    }
    public void open(ServerPlayerEntity player,RegistrationOfficialEntity official){
        if(!player.isAlive()||player.getWorld()!=official.getWorld()||player.squaredDistanceTo(official)>36)return;
        dialogs.put(player.getUuid(),official.getUuid());view(player,true,"");
    }
    public void action(ServerPlayerEntity player,String action){
        var id=player.getUuid();var official=dialogs.containsKey(id)?player.getServerWorld().getEntity(dialogs.get(id)):null;
        if(!(official instanceof RegistrationOfficialEntity)||!player.isAlive()||player.squaredDistanceTo(official)>36){view(player,false,"return_to_official");return;}
        var before=state.store().onboarding(id);
        switch(action){
            case "register"->{
                if(before.stage()!=OnboardingProgress.Stage.NEW||!state.store().view(id).awakened().isEmpty()){view(player,true,"already_registered");return;}
                boolean empty=false;for(int i=0;i<9;i++)empty|=player.getInventory().getStack(i).isEmpty();
                if(!empty||!player.currentScreenHandler.getCursorStack().isEmpty()){view(player,true,"need_hotbar_space");return;}
                inventory.register(player,catalog.current());view(player,true,"registered");
            }
            case "start"->{
                if(before.stage()!=OnboardingProgress.Stage.READY&&before.stage()!=OnboardingProgress.Stage.FAILED){view(player,true,"cannot_start");return;}
                if(encounters.containsKey(id)){view(player,true,"cannot_start");return;}
                var point=SafeSpawnPosition.find(player.getServerWorld(),official.getBlockPos(),1.4f,.9f,8,16);
                if(point.isEmpty()){view(player,true,"no_safe_ground");return;}
                var spider=new CausticSpiderEntity(CreatureContentRegistry.CAUSTIC_SPIDER,player.getServerWorld());
                spider.setPosition(point.get());UUID attempt=UUID.randomUUID();spider.training(id,attempt);
                state.store().onboarding(id,before,before.start(attempt));state.markDirty();encounters.put(id,spider);
                if(!player.getServerWorld().spawnEntity(spider)){fail(id);view(player,true,"no_safe_ground");return;}
                view(player,false,"training_started");
            }
            case "cancel"->{
                if(before.stage()==OnboardingProgress.Stage.NEW||before.stage()==OnboardingProgress.Stage.COMPLETED||before.stage()==OnboardingProgress.Stage.CANCELLED){view(player,true,"cannot_cancel");return;}
                inventory.revoke(player,before,before.cancel(),"tutorial_loan_cancel");removeEncounter(id);view(player,false,"cancelled");
            }
            case "claim_items"->{boolean delivered=inventory.claimItems(player);view(player,true,delivered?"loot_collected":"loot_pending_space");}
            default->throw new IllegalArgumentException("Unknown registration action");
        }
    }
    private void view(ServerPlayerEntity player,boolean open,String notice){
        var progress=state.store().onboarding(player.getUuid());var message=new JsonObject();
        message.addProperty("kind","onboarding");message.addProperty("open",open);message.addProperty("stage",progress.stage().name());message.addProperty("notice",notice);
        message.addProperty("pendingNatureExperience",progress.reward()==null?0:progress.reward().pendingNatureExperience());
        message.addProperty("lootPending",progress.reward()!=null&&!progress.reward().itemsDelivered());
        ServerPlayNetworking.send(player,new RuntimeMessage(message.toString()));
    }
    public void fail(UUID owner){
        var before=state.store().onboarding(owner);
        if(before.stage()==OnboardingProgress.Stage.ACTIVE){state.store().onboarding(owner,before,before.fail(before.encounter()));state.markDirty();}
        removeEncounter(owner);dialogs.remove(owner);
    }
    private void removeEncounter(UUID owner){var creature=encounters.remove(owner);if(creature!=null&&!creature.isRemoved())creature.discard();}
    public void died(CausticSpiderEntity creature,DamageSource source){
        if(creature.training())pendingDeaths.add(new DeathClaim(creature,source));
    }
    private void settle(DeathClaim claim){
        var creature=claim.creature();var source=claim.source();UUID owner=creature.trainingOwner();var player=server.getPlayerManager().getPlayer(owner);var progress=state.store().onboarding(owner);
        // A delayed death from an older attempt must never fail or complete a newer encounter.
        if(progress.stage()!=OnboardingProgress.Stage.ACTIVE||!creature.encounter().equals(progress.encounter()))return;
        if(player==null||!player.isAlive()||source.getAttacker()==null||!source.getAttacker().getUuid().equals(owner)){fail(owner);return;}
        var receipt=CausticSpiderRewards.roll(creature.getRandom()::nextDouble);
        inventory.revoke(player,progress,progress.complete(creature.encounter(),receipt),"tutorial_victory_settlement");encounters.remove(owner);
        view(player,false,"training_completed");
    }
    public void loaded(Entity entity){
        if(entity instanceof CausticSpiderEntity spider&&spider.training()&&encounters.get(spider.trainingOwner())!=spider){
            var current=state.store().onboarding(spider.trainingOwner());
            if(current.stage()==OnboardingProgress.Stage.ACTIVE&&spider.encounter().equals(current.encounter()))fail(spider.trainingOwner());
            spider.discard();
        }
    }
    private void settlePending(){var claims=List.copyOf(pendingDeaths);pendingDeaths.clear();claims.forEach(this::settle);}
    public void departing(ServerPlayerEntity player){
        var owned=pendingDeaths.stream().filter(c->c.creature().trainingOwner().equals(player.getUuid())).toList();pendingDeaths.removeAll(owned);owned.forEach(this::settle);fail(player.getUuid());
    }
    public void tick(boolean connectedOwner){
        // Inventory replacement happens after the damage/use callback has released its local ItemStack references.
        settlePending();
        if(!reconciled){reconciled=true;for(var world:server.getWorlds()){List<Entity> loaded=new ArrayList<>();world.iterateEntities().forEach(loaded::add);loaded.forEach(this::loaded);}}
        if(state.store().clock()%20==0)for(var entry:List.copyOf(encounters.entrySet())){
            var player=server.getPlayerManager().getPlayer(entry.getKey());var creature=entry.getValue();
            if(player==null||!player.isAlive()||player.getWorld()!=creature.getWorld()||player.squaredDistanceTo(creature)>64*64||creature.isRemoved())fail(entry.getKey());
        }
        if(connectedOwner&&state.store().clock()%100==0)ensureOfficial();
    }
    public void ensureOfficial(){
        var world=server.getOverworld();UUID identity=UUID.nameUUIDFromBytes(("arcanaworld:registration_official/"+world.getSeed()).getBytes(StandardCharsets.UTF_8));
        // Stationary role + stable UUID + Vanilla entity UUID uniqueness; no second accepted NPC on restart/reload.
        world.getChunk(world.getSpawnPos());if(world.getEntity(identity)!=null)return;
        var location=SafeSpawnPosition.find(world,world.getSpawnPos(),.6f,1.8f,3,16);if(location.isEmpty())return;
        var official=new RegistrationOfficialEntity(CreatureContentRegistry.ARCANA_NPC,world);official.setUuid(identity);official.setPosition(location.get());world.spawnEntity(official);
    }
    public void reload(){settlePending();for(var owner:List.copyOf(encounters.keySet()))fail(owner);dialogs.clear();}
}
