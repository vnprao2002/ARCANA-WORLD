package com.arcanaworld.training;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.entities.*;
import com.arcanaworld.equipment.*;
import com.arcanaworld.player.*;
import com.arcanaworld.progression.MasteryAwards;
import java.io.IOException;
import java.util.*;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.entity.Entity;
import net.minecraft.item.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.world.Heightmap;

/** Prepare → inventory save → owned spawn; durable victory → native receipt → aggregate settlement. */
public final class TrainingCoordinator {
    private static final Map<UUID,Long> RETRY_AT=new HashMap<>();
    private TrainingCoordinator(){}
    public static void register(){
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{
            if(entity instanceof ServerPlayerEntity player)fail(player,false);
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player,origin,destination)->fail(player,false));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer,newPlayer,alive)->{if(!alive)recover(newPlayer);});
        ServerTickEvents.END_SERVER_TICK.register(TrainingCoordinator::tick);
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->recover(handler.player));
        ServerLifecycleEvents.SERVER_STOPPED.register(server->RETRY_AT.clear());
    }
    public static boolean start(ServerPlayerEntity player){
        if(!player.isAlive()||player.isSpectator()||!ArcanaServer.storageAvailable(player))return false;
        var prior=ArcanaServer.stateOf(player).training();
        if(prior.state()!=TrainingProgress.State.NOT_STARTED&&prior.state()!=TrainingProgress.State.FAILED&&prior.state()!=TrainingProgress.State.CANCELLED)return false;
        if(prior.loanRevokePending()){recover(player);if(ArcanaServer.stateOf(player).training().loanRevokePending())return false;}
        if(!ArcanaServer.update(player,state->state.withTraining(state.training().prepare())))return false;
        recover(player);return ArcanaServer.stateOf(player).training().state()==TrainingProgress.State.ACTIVE;
    }
    public static boolean fail(ServerPlayerEntity player,boolean cancel){
        var old=ArcanaServer.stateOf(player).training();var next=old.fail(cancel);if(next==old)return false;
        if(!ArcanaServer.update(player,state->state.withTraining(next)))return false;
        discardLoadedCreature(player.getServer(),old);if(player.isAlive())recover(player);return true;
    }
    public static boolean claimNature(ServerPlayerEntity player,UUID operation,String school){
        try{return ArcanaServer.update(player,state->state.redeemNature(operation,school));}
        catch(IllegalStateException error){return false;}
    }
    /** Do not respawn an ACTIVE creature whose chunk may be unloaded; UUID remains the authority. */
    private static void recover(ServerPlayerEntity player){
        if(!ArcanaServer.storageAvailable(player)||!player.isAlive())return;
        var progress=ArcanaServer.stateOf(player).training();if(progress.loan()==null)return;
        try{
            if(!LoanPolicy.reconcile(player,progress))return;
            NativeInventoryCommit.saveWithReceipt(player,progress.loan());
            if(progress.loanRevokePending()){
                if(!ArcanaServer.update(player,state->state.withTraining(state.training().revoked())))return;
                progress=ArcanaServer.stateOf(player).training();
            }
            if(progress.state()==TrainingProgress.State.PREPARING){
                if(progress.spawn()==null){
                    var position=safePosition(player.getServerWorld(),player.getBlockPos(),ProductEntities.CAUSTIC_SPIDER.getWidth(),ProductEntities.CAUSTIC_SPIDER.getHeight(),6);
                    if(position==null)return;
                    var anchor=new TrainingProgress.Spawn(player.getWorld().getRegistryKey().getValue().toString(),position.x,position.y,position.z);
                    if(!ArcanaServer.update(player,state->state.withTraining(state.training().at(anchor))))return;
                    progress=ArcanaServer.stateOf(player).training();
                }
                var spawn=progress.spawn();var key=net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD,net.minecraft.util.Identifier.of(spawn.dimension()));
                var world=player.getServer().getWorld(key);if(world==null)throw new IOException("Encounter dimension unavailable: "+spawn.dimension());
                var column=BlockPos.ofFloored(spawn.x(),spawn.y(),spawn.z());world.getChunk(column);
                if(!((com.arcanaworld.mixin.WorldEntityManagerAccessor)world).arcanaEntityManager().isLoaded(new ChunkPos(column).toLong()))return;
                var existing=findLoaded(player.getServer(),progress.creature());
                if(existing==null){
                    var spider=ProductEntities.CAUSTIC_SPIDER.create(world);if(spider==null)return;
                    spider.setUuid(progress.creature());spider.refreshPositionAndAngles(spawn.x(),spawn.y(),spawn.z(),0,0);
                    spider.bindTraining(player.getUuid(),progress.encounter());
                    if(!world.spawnEntity(spider))return;
                }else if(!(existing instanceof CausticSpiderEntity spider)||!player.getUuid().equals(spider.trainingOwner())||!progress.encounter().equals(spider.encounterId())){
                    throw new IOException("Encounter UUID belongs to a different entity");
                }
                ArcanaServer.update(player,state->state.withTraining(state.training().activate()));
            }
            progress=ArcanaServer.stateOf(player).training();
            if(progress.state()==TrainingProgress.State.COMPLETED&&!progress.rewardDelivered())settle(player,progress);
        }catch(IOException error){ArcanaWorld.LOGGER.error("Training settlement retained for retry for {}",player.getUuid(),error);}
    }
    private static void settle(ServerPlayerEntity player,TrainingProgress progress)throws IOException{
        var receipts=((InventoryReceipts)player).arcanaInventoryReceipts();
        if(!receipts.contains(progress.encounter())){
            var rewards=new ArrayList<ItemStack>();
            if(progress.verdant()>0)rewards.add(new ItemStack(ProductItems.RAW_VERDANT,progress.verdant()));
            if(progress.extract()>0)rewards.add(new ItemStack(ProductItems.CAUSTIC_MUSHROOM_EXTRACT,progress.extract()));
            rewards.add(new ItemStack(Items.STRING));
            // Reserve complete capacity before mutation; full inventory retains the durable reward intent.
            var simulation=new ArrayList<ItemStack>();for(int i=0;i<36;i++)simulation.add(player.getInventory().getStack(i).copy());
            for(var reward:rewards){int remaining=reward.getCount();
                for(var stack:simulation)if(ItemStack.areItemsAndComponentsEqual(stack,reward)){
                    int n=Math.min(remaining,Math.max(0,stack.getMaxCount()-stack.getCount()));stack.increment(n);remaining-=n;}
                for(int i=0;i<simulation.size()&&remaining>0;i++)if(simulation.get(i).isEmpty()){
                    int n=Math.min(remaining,reward.getMaxCount());simulation.set(i,reward.copyWithCount(n));remaining-=n;}
                if(remaining>0)return;
            }
            for(var reward:rewards)if(!player.getInventory().insertStack(reward))throw new IllegalStateException("Reserved inventory capacity changed on server thread");
        }
        NativeInventoryCommit.saveWithReceipt(player,progress.encounter());
        ArcanaServer.update(player,state->{
            if(state.training().rewardDelivered())return state;
            var schools=new HashMap<>(state.schools());long now=player.getServer().getOverworld().getTime();
            for(var event:state.training().deferredMastery().entrySet()){
                var school=schools.get(event.getValue());if(school==null)continue;
                var awards=new MasteryAwards(school.mastery());awards.confirm(event.getKey(),event.getValue(),MasteryAwards.Source.HOSTILE_HIT,true,now,false);
                schools.put(event.getValue(),new PlayerArcana.School(school.elementalRealm(),school.elementalExperienceMilli(),awards.snapshot()));
            }
            return state.with(state.mana(),state.cooldowns(),schools,state.lastCombatTick(),state.regenBlockedUntil())
                .receiveNature(progress.encounter()).withTraining(state.training().delivered());
        });
    }
    public static Vec3d safePosition(ServerWorld world,BlockPos anchor,float width,float height,int minimumRadius){
        for(int radius=minimumRadius;radius<=12;radius++)for(int i=0;i<16;i++){
            double angle=i*Math.PI/8;var column=anchor.add((int)Math.round(radius*Math.cos(angle)),0,(int)Math.round(radius*Math.sin(angle)));
            if(!world.isChunkLoaded(column))continue;
            var floor=world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,column);
            if(!world.getBlockState(floor.down()).isSideSolidFullSquare(world,floor.down(),net.minecraft.util.math.Direction.UP))continue;
            var center=Vec3d.ofBottomCenter(floor);var box=new Box(center.x-width/2,center.y,center.z-width/2,center.x+width/2,center.y+height,center.z+width/2);
            if(!world.isSpaceEmpty(null,box)||world.containsFluid(box))continue;
            var block=world.getBlockState(floor.down());
            if(block.isOf(net.minecraft.block.Blocks.MAGMA_BLOCK)||block.isOf(net.minecraft.block.Blocks.CAMPFIRE)||block.isOf(net.minecraft.block.Blocks.SOUL_CAMPFIRE)||block.isOf(net.minecraft.block.Blocks.CACTUS))continue;
            return center;
        }return null;
    }
    private static Entity findLoaded(MinecraftServer server,UUID id){for(var world:server.getWorlds()){var entity=world.getEntity(id);if(entity!=null)return entity;}return null;}
    private static void discardLoadedCreature(MinecraftServer server,TrainingProgress progress){if(progress.creature()==null)return;var entity=findLoaded(server,progress.creature());
        if(entity instanceof CausticSpiderEntity spider&&progress.encounter().equals(spider.encounterId()))entity.discard();}
    public static boolean currentAttempt(CausticSpiderEntity spider){
        if(spider.trainingOwner()==null)return true;var player=spider.getServer().getPlayerManager().getPlayer(spider.trainingOwner());
        if(player==null)return true; // Logout/unloaded owner is not a new attempt and does not produce a replacement.
        var progress=ArcanaServer.stateOf(player).training();return (progress.state()==TrainingProgress.State.PREPARING||progress.state()==TrainingProgress.State.ACTIVE)
            &&spider.getUuid().equals(progress.creature())&&spider.encounterId().equals(progress.encounter());
    }
    /** Called again by a dead entity until persistence succeeds; no volatile victory-only queue. */
    public static boolean victory(CausticSpiderEntity spider){
        if(spider.trainingOwner()==null)return true;
        try{return ArcanaServer.updateOffline(spider.getServer(),spider.trainingOwner(),state->{
            var p=state.training();if(p.state()!=TrainingProgress.State.ACTIVE||!spider.getUuid().equals(p.creature())||!spider.encounterId().equals(p.encounter()))return state;
            return state.withTraining(p.win(spider.getRandom()::nextDouble));
        });}catch(IOException error){ArcanaWorld.LOGGER.error("Victory retained on dead training entity {}",spider.getUuid(),error);return false;}
    }
    private static void tick(MinecraftServer server){
        long now=server.getOverworld().getTime();
        for(var player:server.getPlayerManager().getPlayerList())if(now>=RETRY_AT.getOrDefault(player.getUuid(),0L)){
            RETRY_AT.put(player.getUuid(),now+20);var p=ArcanaServer.stateOf(player).training();
            if(p.state()==TrainingProgress.State.PREPARING||p.loanRevokePending()||(p.state()==TrainingProgress.State.COMPLETED&&!p.rewardDelivered()))recover(player);
        }
    }
}
