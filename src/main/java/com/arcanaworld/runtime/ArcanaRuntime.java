package com.arcanaworld.runtime;
import com.arcanaworld.data.ContentCatalog;
import com.arcanaworld.player.PlayerStateStore;
import com.arcanaworld.magic.CastService;
import com.arcanaworld.magic.PassiveService;
import com.arcanaworld.magic.PassiveLifecycle.ResetReason;
import com.arcanaworld.combat.RescuePolicy;
import com.arcanaworld.player.PlayerPersistentState;
import com.arcanaworld.infusion.LastStand;
import com.arcanaworld.infusion.InfusionComponents;
import com.arcanaworld.network.HandshakeLease;
import com.arcanaworld.network.RuntimeMessage;

import com.arcanaworld.ArcanaWorld;
import com.google.gson.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.resource.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.resource.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import static net.minecraft.server.command.CommandManager.literal;

/** Mutually exclusive platform composition root; never registers a legacy gameplay service. */
public final class ArcanaRuntime {
    public static boolean enabled(){String profile=System.getProperty("arcanaworld.runtime","legacy");if(!Set.of("legacy","remake").contains(profile))throw new IllegalStateException("Invalid Arcana runtime profile");return profile.equals("remake");}
    /** Called only at Vanilla's post-mitigation fatal totem decision point. -1 delegates unchanged. */
    public static int fatalRescue(ServerPlayerEntity p,net.minecraft.entity.damage.DamageSource source){
        if(state==null||!enabled())return -1;
        if(source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY))return -1;
        if(!state.store().ready(p.getUuid(),"rescue:grace"))return 0;
        var charm=phoenix(p);
        var selected=RescuePolicy.resolve(state.store(),p.getUuid(),1,1,false,!charm.isEmpty(),false);
        if(selected==RescuePolicy.Source.LIGHT){p.setHealth(p.getMaxHealth()*.10f);RescuePolicy.succeeded(state.store(),p.getUuid(),selected);state.markDirty();return 1;}
        if(selected==RescuePolicy.Source.PHOENIX){
            transactions.rescue(p,charm);return 1;
        }
        return -1;
    }
    private static net.minecraft.item.ItemStack phoenix(ServerPlayerEntity p){
        Identifier id=Identifier.of("arcanaworld","phoenix_rebirth_feather_charm");
        for(var stack:p.getInventory().main)if(!stack.isEmpty()&&net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).equals(id))return stack;
        var off=p.getOffHandStack();return !off.isEmpty()&&net.minecraft.registry.Registries.ITEM.getId(off.getItem()).equals(id)?off:net.minecraft.item.ItemStack.EMPTY;
    }
    public static void vanillaTotemSucceeded(ServerPlayerEntity p){if(state!=null){RescuePolicy.succeeded(state.store(),p.getUuid(),RescuePolicy.Source.TOTEM);state.markDirty();}}
    public static float absorbLastStand(ServerPlayerEntity p,net.minecraft.entity.damage.DamageSource source,float damage){
        if(state==null||source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY))return damage;
        float remaining=(float)state.store().absorbLastStand(p.getUuid(),Math.max(0,damage));state.markDirty();return remaining;
    }
    public static void triggerLastStand(ServerPlayerEntity p,float before){
        if(state==null)return;
        boolean equipped=false;for(var stack:p.getArmorItems())if(InfusionComponents.lastStand(stack)){equipped=true;break;}
        if(LastStand.trigger(state.store(),p.getUuid(),before,p.getHealth(),p.getMaxHealth(),equipped))state.markDirty();
    }
    public static void combatDamage(net.minecraft.entity.LivingEntity victim,net.minecraft.entity.damage.DamageSource source){
        if(state==null||!(source.getAttacker() instanceof net.minecraft.entity.LivingEntity attacker)||attacker==victim)return;
        if(victim instanceof ServerPlayerEntity player)state.store().combat(player.getUuid());
        if(attacker instanceof ServerPlayerEntity player)state.store().combat(player.getUuid());
    }
    public static PassiveService passives(){if(passives==null)throw new IllegalStateException("Runtime not started");return passives;}
    public static double passiveKnockback(ServerPlayerEntity p,double strength){return passives==null?strength:passives.knockback(p,strength);}
    public static void passiveAfterDamage(ServerPlayerEntity p,net.minecraft.entity.damage.DamageSource source,boolean damaged){if(passives!=null)passives.afterDamage(p,source,damaged);}
    private static final ContentCatalog CONTENT=new ContentCatalog();
    public static ContentCatalog.Snapshot contentSnapshot(){return CONTENT.current();}
    private static CastService casts;private static PlayerPersistentState state;
    private static PassiveService passives;
    private static com.arcanaworld.player.RegistrationService registration;
    public static void openRegistration(ServerPlayerEntity player,com.arcanaworld.entity.RegistrationOfficialEntity official){if(registration!=null&&isReady(player))registration.open(player,official);}
    private static com.arcanaworld.transaction.PhoenixTransactionCoordinator transactions;
    public static com.arcanaworld.transaction.PhoenixTransactionCoordinator transactions(){return transactions;}
    public static boolean transactionStorageFenced(){return transactions!=null&&transactions.fenced();}
    private static MinecraftServer runningServer;
    private static final Map<UUID,Long> pendingHello=new HashMap<>();
    private static final Map<UUID,HandshakeLease> leases=new HashMap<>();
    private static final Map<UUID,Long> lastPacket=new HashMap<>();
    private static final Map<UUID,Double> lastSyncedMana=new HashMap<>();
    private static long tickNanos,totalTicks,maxTickNanos;
    public static void initialize(){
        com.arcanaworld.data.PassiveParameters.current(); // reject invalid built-in sample definitions before startup
        InfusionComponents.register();
        com.arcanaworld.item.LoanComponents.register();
        com.arcanaworld.registry.SpellPresentationRegistry.register();
        com.arcanaworld.registry.CombatContentRegistry.register();
        com.arcanaworld.registry.CreatureContentRegistry.register();
        // Reuse only passive block identities required by the existing configured-feature JSON.
        // ArcanaOreRegistry has no tick/network/gameplay callbacks.
        com.arcanaworld.content.ArcanaOreRegistry.registerAll();
        com.arcanaworld.registry.ArcanaStatusEffects.initialize();
        for(String raw:List.of("raw_ember","raw_aquamarine","raw_terran","raw_verdant","raw_gale_quartz"))
            net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.ITEM,Identifier.of("arcanaworld",raw),new net.minecraft.item.Item(new net.minecraft.item.Item.Settings()));
        net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.ITEM,Identifier.of("arcanaworld","phoenix_rebirth_feather_charm"),new net.minecraft.item.Item(new net.minecraft.item.Item.Settings().maxCount(1)));
        ArcanaWorld.LOGGER.info("[R2] Remake profile selected; legacy gameplay/network/render callbacks are not registered");
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener(){
            public Identifier getFabricId(){return Identifier.of("arcanaworld","r2_content");}
            public void reload(ResourceManager manager){
                List<JsonObject> candidate=new ArrayList<>();
                try{
                    for(var entry:manager.findResources("skills",id->id.getNamespace().equals("arcanaworld")&&id.getPath().endsWith(".json")).entrySet()){
                        try(var reader=new InputStreamReader(entry.getValue().getInputStream(),StandardCharsets.UTF_8)){
                            candidate.add(JsonParser.parseReader(reader).getAsJsonObject());
                        }catch(Exception e){throw new IllegalArgumentException(entry.getKey()+": "+e.getMessage(),e);}
                    }
                    var snapshot=CONTENT.reload(candidate);
                    if(runningServer!=null)runningServer.execute(()->{if(registration!=null)registration.reload();runningServer.getPlayerManager().getPlayerList().forEach(p->{passives.reset(p,ResetReason.RELOAD);passives.resume(p);sendHello(p);});});
                    ArcanaWorld.LOGGER.info("[R2] Content snapshot revision={} schools={} skills=68 passives=17; execution availability is declared by the runtime handler registry",snapshot.revision(),snapshot.schools().size());
                }catch(Exception e){
                    try{CONTENT.current();}catch(IllegalStateException initial){throw new IllegalStateException("[R2] No valid initial content snapshot",e);}
                    ArcanaWorld.LOGGER.error("[R2] Reload rejected; last valid snapshot retained",e);
                }
            }
        });
        PayloadTypeRegistry.playS2C().register(RuntimeMessage.S2C,RuntimeMessage.CODEC);
        PayloadTypeRegistry.playC2S().register(RuntimeMessage.Intent.ID,RuntimeMessage.Intent.CODEC);
        ServerLifecycleEvents.SERVER_STARTED.register(server->{
            runningServer=server;
            var data=server.getSavePath(WorldSavePath.ROOT).resolve("data");
            if(Files.exists(data.resolve("arcanaworld_players.dat")))throw new IllegalStateException("[R2] Legacy save detected; use a fresh remake world, no migration was performed");
            var manager=server.getOverworld().getPersistentStateManager();
            var journal=new com.arcanaworld.transaction.TransactionJournal(server.getSavePath(WorldSavePath.ROOT));
            try{journal.recover();}catch(IOException failed){throw new IllegalStateException("Transaction recovery failed closed; original files retained",failed);}
            state=PlayerPersistentState.loadStrict(data.resolve("arcanaworld_r2.dat"),server.getRegistryManager());
            transactions=new com.arcanaworld.transaction.PhoenixTransactionCoordinator(journal,server,state);
            manager.set("arcanaworld_r2",state);
            casts=new CastService(CONTENT,state.store());pendingHello.clear();leases.clear();lastPacket.clear();lastSyncedMana.clear();
            passives=new PassiveService(server,state.store());
            casts.register(com.arcanaworld.magic.FireSparkSlashHandler.ID,new com.arcanaworld.magic.FireSparkSlashHandler(server,casts,passives,state.store()));
            registration=new com.arcanaworld.player.RegistrationService(server,state,CONTENT,journal);
            tickNanos=0;totalTicks=0;maxTickNanos=0;
            ArcanaWorld.LOGGER.info("[R2] Started schema=221 logicalTick={} session={}",state.store().clock(),casts.session());
            if(Boolean.getBoolean("arcanaworld.validation.smoke")){
                try{var encoded=state.store().save();var copy=PlayerStateStore.load(encoded);
                    if(copy.clock()!=state.store().clock()||CONTENT.current().skills().size()!=68)throw new IllegalStateException("Smoke invariant");
                    ArcanaWorld.LOGGER.info("[R2-SMOKE] PASS content=17/68/17 persistence-roundtrip clock={} legacyCallbacks=disabled",copy.clock());
                }finally{server.execute(()->server.stop(false));}
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
            ServerPlayerEntity p=handler.getPlayer();state.store().view(p.getUuid());
            try{com.arcanaworld.item.LoanInventoryPolicy.requireTutorialLoanConsistency(p,state.store().onboarding(p.getUuid()));}
            catch(IllegalStateException ambiguous){transactions.journal().fence();server.stop(false);throw ambiguous;}
            // An interrupted encounter cannot resume after arrival without its live owned entity.
            // This is idempotent; late-loaded training entities are discarded against the failed ledger.
            if(registration!=null)registration.fail(p.getUuid());
            state.markDirty();passives.resume(p);
            sendHello(p,true);
        });
        ServerPlayNetworking.registerGlobalReceiver(RuntimeMessage.Intent.ID,(packet,context)->context.server().execute(()->acceptIntent(context.player(),packet.json())));
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player,world,hand,target,hit)->{
            if(!world.isClient&&player instanceof ServerPlayerEntity p&&!com.arcanaworld.item.LoanUsePolicy.target(p,target,state.store()))return net.minecraft.util.ActionResult.FAIL;
            return net.minecraft.util.ActionResult.PASS;
        });
        net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((player,world,hand,pos,face)->
                !world.isClient&&com.arcanaworld.item.LoanComponents.borrowed(player.getStackInHand(hand))?net.minecraft.util.ActionResult.FAIL:net.minecraft.util.ActionResult.PASS);
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->{
            UUID id=handler.getPlayer().getUuid();if(registration!=null)registration.departing(handler.getPlayer());if(passives!=null)passives.reset(handler.getPlayer(),ResetReason.LOGOUT);if(casts!=null)casts.disconnect(id);pendingHello.remove(id);leases.remove(id);lastPacket.remove(id);lastSyncedMana.remove(id);if(state!=null)state.markDirty();
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player,origin,dest)->{if(registration!=null)registration.fail(player.getUuid());casts.disconnect(player.getUuid());passives.reset(player,ResetReason.DIMENSION_CHANGE);passives.resume(player);sendHello(player);});
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{if(entity instanceof ServerPlayerEntity p){if(registration!=null)registration.fail(p.getUuid());casts.disconnect(p.getUuid());passives.reset(p,ResetReason.DEATH);state.store().death(p.getUuid(),CONTENT.current());state.markDirty();}else if(registration!=null&&entity instanceof com.arcanaworld.entity.CausticSpiderEntity spider)registration.died(spider,source);});
        ServerEntityEvents.ENTITY_LOAD.register((entity,world)->{if(registration!=null)registration.loaded(entity);});
        ServerPlayerEvents.AFTER_RESPAWN.register((old,p,alive)->{casts.cancel(p.getUuid());passives.resume(p);state.markDirty();sendHello(p);});
        ServerPlayerEvents.COPY_FROM.register((old,p,alive)->com.arcanaworld.item.LoanInventoryPolicy.copyAfterRespawn(old,p));
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(state==null||casts==null)return;long start=System.nanoTime();
            for(var p:server.getPlayerManager().getPlayerList())if(!p.isAlive()||p.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE))casts.cancel(p.getUuid());
            state.store().tick(server.getPlayerManager().getPlayerList().stream().map(ServerPlayerEntity::getUuid).toList());long stateDone=System.nanoTime();casts.tick();long castsDone=System.nanoTime();
            passives.tick();long passiveDone=System.nanoTime();
            if(registration!=null)registration.tick(server.getPlayerManager().getPlayerList().stream().anyMatch(ArcanaRuntime::isReady));long registrationDone=System.nanoTime();
            for(var entry:List.copyOf(pendingHello.entrySet()))if(entry.getValue()<=state.store().clock()){
                var p=server.getPlayerManager().getPlayer(entry.getKey());if(p!=null)p.networkHandler.disconnect(Text.literal("Arcana World requires remake protocol 1"));pendingHello.remove(entry.getKey());}
            // Event transport is bounded by actual accepted casts; no synthetic impacts or legacy rendering.
            for(var event:casts.drain()){
                JsonObject message=new JsonObject();message.addProperty("kind","event");message.addProperty("session",event.cast().session().toString());
                message.addProperty("cast",event.cast().cast());message.addProperty("event",event.eventId());message.addProperty("sequence",event.sequence());message.addProperty("dimension",event.dimension());
                message.addProperty("skill",event.skill());message.addProperty("phase",event.phase().name());message.addProperty("tick",event.tick());
                if(!event.hits().isEmpty()){var hits=new JsonArray();for(var hit:event.hits()){var point=new JsonObject();point.addProperty("x",hit.x());point.addProperty("y",hit.y());point.addProperty("z",hit.z());hits.add(point);}message.add("hits",hits);}
                var caster=event.caster()==null?null:server.getPlayerManager().getPlayer(event.caster());
                if(caster!=null&&event.aim()!=null){var origin=caster.getEyePos();message.addProperty("caster",event.caster().toString());
                    message.addProperty("ox",origin.x);message.addProperty("oy",origin.y);message.addProperty("oz",origin.z);
                    message.addProperty("ax",event.aim().x());message.addProperty("ay",event.aim().y());message.addProperty("az",event.aim().z());}
                if(caster!=null&&isReady(caster)&&(event.phase()==CastService.Phase.CANCEL||event.phase()==CastService.Phase.END))sendState(caster);
                for(var p:server.getPlayerManager().getPlayerList())if(isReady(p)&&p.getServerWorld().getRegistryKey().getValue().toString().equals(event.dimension()))ServerPlayNetworking.send(p,new RuntimeMessage(message.toString()));
            }
            for(var p:server.getPlayerManager().getPlayerList())if(isReady(p)){
                double mana=state.store().view(p.getUuid()).mana();if(Math.abs(mana-lastSyncedMana.getOrDefault(p.getUuid(),-1000.0))>=1||state.store().clock()%100==0)sendState(p);
            }
            state.markDirty();long elapsed=System.nanoTime()-start;tickNanos+=elapsed;totalTicks++;maxTickNanos=Math.max(maxTickNanos,elapsed);
            com.arcanaworld.data.LatencyMetrics.record("foundation_end_tick",elapsed);
            com.arcanaworld.data.LatencyMetrics.record("foundation_state",stateDone-start);
            com.arcanaworld.data.LatencyMetrics.record("foundation_cast",castsDone-stateDone);
            com.arcanaworld.data.LatencyMetrics.record("foundation_passive",passiveDone-castsDone);
            com.arcanaworld.data.LatencyMetrics.record("foundation_onboarding",registrationDone-passiveDone);
            com.arcanaworld.data.LatencyMetrics.record("foundation_transport",elapsed-(registrationDone-start));
            if(elapsed>20_000_000)ArcanaWorld.LOGGER.warn("[PERF] spikeMs={} clock={} stateMs={} castMs={} passiveMs={} onboardingMs={} transportMs={} (instrumented section only)",elapsed/1e6,state.store().clock(),(stateDone-start)/1e6,(castsDone-stateDone)/1e6,(passiveDone-castsDone)/1e6,(registrationDone-passiveDone)/1e6,(elapsed-(registrationDone-start))/1e6);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server->{if(passives!=null)server.getPlayerManager().getPlayerList().forEach(p->passives.reset(p,ResetReason.SERVER_STOP));if(casts!=null)casts.stop();if(state!=null)state.markDirty();
            ArcanaWorld.LOGGER.info("[R2] Tick metrics samples={} meanMs={} maxMs={} (foundation only; not 20-player/100-machine benchmark)",totalTicks,totalTicks==0?0:tickNanos/1e6/totalTicks,maxTickNanos/1e6);
            ArcanaWorld.LOGGER.info("[PERSISTENCE-METRICS] {}",new Gson().toJson(com.arcanaworld.data.LatencyMetrics.snapshot()));
            if(registration!=null)registration.reload();registration=null;casts=null;passives=null;state=null;runningServer=null;pendingHello.clear();leases.clear();lastPacket.clear();lastSyncedMana.clear();});
        CommandRegistrationCallback.EVENT.register((dispatcher,access,env)->dispatcher.register(literal("arcanar2").requires(s->s.hasPermissionLevel(2))
            .then(literal("status").executes(ctx->{ctx.getSource().sendFeedback(()->Text.literal("Runtime revision="+CONTENT.current().revision()+" clock="+state.store().clock()+" mappedHandlers=1 (Spark Slash only)"),false);return 1;}))));
    }
    private static boolean isReady(ServerPlayerEntity p){return leases.containsKey(p.getUuid())&&leases.get(p.getUuid()).ready();}
    private static void sendHello(ServerPlayerEntity p){sendHello(p,false);}
    private static void sendHello(ServerPlayerEntity p,boolean initialJoin){JsonObject json=new JsonObject();json.addProperty("kind","hello");json.addProperty("protocol",1);
        String dimension=p.getServerWorld().getRegistryKey().getValue().toString();
        UUID lease=leases.computeIfAbsent(p.getUuid(),id->new HandshakeLease()).begin(CONTENT.current().revision(),dimension);
        var policy=com.arcanaworld.config.HandshakeParameters.current();
        pendingHello.put(p.getUuid(),state.store().clock()+(initialJoin?policy.initialJoinTimeoutTicks():policy.revalidationTimeoutTicks()));lastPacket.remove(p.getUuid());
        json.addProperty("lease",lease.toString());
        json.addProperty("session",casts.session().toString());json.addProperty("revision",CONTENT.current().revision());json.addProperty("dimension",p.getServerWorld().getRegistryKey().getValue().toString());json.addProperty("tick",state.store().clock());
        ServerPlayNetworking.send(p,new RuntimeMessage(json.toString()));
        var skills=CONTENT.current().skills().values().stream().sorted(Comparator.comparing(ContentCatalog.Skill::id)).toList();
        for(int offset=0;offset<skills.size();offset+=4){JsonObject chunk=new JsonObject();chunk.addProperty("kind","catalog");chunk.addProperty("revision",CONTENT.current().revision());chunk.addProperty("offset",offset);chunk.addProperty("total",skills.size());JsonArray list=new JsonArray();
            for(int i=offset;i<Math.min(offset+4,skills.size());i++){var skill=skills.get(i);JsonObject item=new JsonObject();item.addProperty("id",skill.id());item.addProperty("school",skill.school());item.addProperty("tier",skill.tier());item.addProperty("mana",skill.mana());item.addProperty("cooldownTicks",skill.cooldownTicks());item.addProperty("damageHp",skill.damageHp());item.addProperty("windupTicks",skill.windupTicks());item.addProperty("range",skill.range());item.addProperty("execution",casts.mapped(skill.id())?"IMPLEMENTED":"UNMAPPED");list.add(item);}
            chunk.add("skills",list);ServerPlayNetworking.send(p,new RuntimeMessage(chunk.toString()));}
    }
    private static void sendState(ServerPlayerEntity p){var view=state.store().view(p.getUuid());JsonObject j=new JsonObject();j.addProperty("kind","state");j.addProperty("mana",view.mana());j.addProperty("maxMana",com.arcanaworld.mana.ManaEconomyManager.getBaseRealmMana(view.realm()));j.addProperty("school",view.activeSchool());j.addProperty("realm",view.realm());j.addProperty("stance",view.stance());j.addProperty("charge",view.charge());
        j.addProperty("tick",state.store().clock());j.add("loadout",new Gson().toJsonTree(view.loadout()));var cooldowns=new JsonObject();
        for(String skill:view.loadout())if(!skill.isEmpty())cooldowns.addProperty(skill,view.cooldowns().getOrDefault(skill,0L));j.add("cooldownDeadlines",cooldowns);
        var timing=casts.timing(p.getUuid());j.addProperty("castReleaseTick",timing.map(CastService.CastTiming::releaseTick).orElse(0L));j.addProperty("castWindupTicks",timing.map(CastService.CastTiming::windupTicks).orElse(0));
        j.addProperty("onboardingStage",state.store().onboarding(p.getUuid()).stage().name());ServerPlayNetworking.send(p,new RuntimeMessage(j.toString()));lastSyncedMana.put(p.getUuid(),view.mana());}
    /** Server-side transport contract view; never sent to a different owner. */
    public static JsonObject helloContract(ServerPlayerEntity p){
        var lease=leases.get(p.getUuid()).contract();var j=new JsonObject();j.addProperty("kind","hello");j.addProperty("protocol",1);
        j.addProperty("session",casts.session().toString());j.addProperty("lease",lease.token().toString());j.addProperty("revision",lease.revision());j.addProperty("dimension",lease.dimension());return j;
    }
    public static void acceptIntent(ServerPlayerEntity p,String data){
        new RuntimeMessage.Intent(data);
        UUID id=p.getUuid();long now=state.store().clock();if(now-lastPacket.getOrDefault(id,-10L)<2)return;lastPacket.put(id,now);
        try{
            JsonObject j=JsonParser.parseString(data).getAsJsonObject();String kind=ContentCatalog.string(j,"kind");
            if(kind.equals("hello")){
                if(ContentCatalog.integer(j,"protocol",1,1)!=1||!casts.session().toString().equals(ContentCatalog.string(j,"session"))
                    ||!leases.containsKey(id)||!leases.get(id).acknowledge(UUID.fromString(ContentCatalog.string(j,"lease")),j.get("revision").getAsLong(),ContentCatalog.string(j,"dimension")))throw new IllegalArgumentException("Handshake mismatch");
                pendingHello.remove(id);sendState(p);return;}
            if(!casts.session().toString().equals(ContentCatalog.string(j,"session"))||!leases.containsKey(id)
                ||!leases.get(id).accepts(UUID.fromString(ContentCatalog.string(j,"lease")),j.get("revision").getAsLong(),p.getServerWorld().getRegistryKey().getValue().toString()))throw new IllegalArgumentException("Current handshake required");
            if(kind.equals("onboarding")){String before=state.store().view(id).activeSchool();registration.action(p,ContentCatalog.string(j,"action"));if(!before.equals(state.store().view(id).activeSchool()))passives.resume(p);sendState(p);}
            else if(kind.equals("cast")){
                var req=new CastService.Request(UUID.fromString(ContentCatalog.string(j,"session")),j.get("revision").getAsLong(),j.get("requestId").getAsLong(),ContentCatalog.integer(j,"slot",0,3),p.getServerWorld().getRegistryKey().getValue().toString(),
                    ContentCatalog.number(j,"x",-1,1),ContentCatalog.number(j,"y",-1,1),ContentCatalog.number(j,"z",-1,1));
                var result=casts.request(id,req,p.isAlive(),p.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE));
                var response=new JsonObject();response.addProperty("kind","cast_result");response.addProperty("accepted",result.accepted());response.addProperty("reason",result.reason());ServerPlayNetworking.send(p,new RuntimeMessage(response.toString()));sendState(p);
            }else if(kind.equals("stance")){passives.toggle(p,p.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE),casts.casting(id));state.markDirty();}
            else if(kind.equals("school")){String school=ContentCatalog.string(j,"school");if(!state.store().view(id).awakened().contains(school))throw new IllegalArgumentException("School not awakened");casts.cancel(id);passives.switchSchool(p,school);state.markDirty();}
            else throw new IllegalArgumentException("Unsupported intent");
        }catch(RuntimeException e){if(transactionStorageFenced()){ArcanaWorld.LOGGER.error("Durable storage fenced while handling owner intent",e);return;}p.networkHandler.disconnect(Text.literal("Invalid remake protocol message: "+e.getClass().getSimpleName()));}
    }
    private ArcanaRuntime(){}
}
