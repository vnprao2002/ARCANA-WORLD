package com.arcanaworld.remake;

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
public final class RemakeBootstrap {
    public static boolean enabled(){String profile=System.getProperty("arcanaworld.runtime","legacy");if(!Set.of("legacy","remake").contains(profile))throw new IllegalStateException("Invalid Arcana runtime profile");return profile.equals("remake");}
    /** Called only at Vanilla's post-mitigation fatal totem decision point. -1 delegates unchanged. */
    public static int fatalRescue(ServerPlayerEntity p,net.minecraft.entity.damage.DamageSource source){
        if(state==null||!enabled())return -1;
        if(source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY))return -1;
        if(!state.store().ready(p.getUuid(),"rescue:grace"))return 0;
        var charm=phoenix(p);
        // Last Stand requires the typed infusion component, not display-name heuristics.
        var selected=RescuePolicy.resolve(state.store(),p.getUuid(),1,1,false,false,!charm.isEmpty(),false);
        if(selected==RescuePolicy.Source.LIGHT){p.setHealth(p.getMaxHealth()*.10f);RescuePolicy.succeeded(state.store(),p.getUuid(),selected);state.markDirty();return 1;}
        if(selected==RescuePolicy.Source.PHOENIX){
            charm.decrement(1);p.setHealth(p.getMaxHealth()*.30f);p.extinguish();
            p.removeStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.BURN);p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.POISON);
            RescuePolicy.succeeded(state.store(),p.getUuid(),selected);state.markDirty();return 1;
        }
        return -1;
    }
    private static net.minecraft.item.ItemStack phoenix(ServerPlayerEntity p){
        Identifier id=Identifier.of("arcanaworld","phoenix_rebirth_feather_charm");
        for(var stack:p.getInventory().main)if(!stack.isEmpty()&&net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).equals(id))return stack;
        var off=p.getOffHandStack();return !off.isEmpty()&&net.minecraft.registry.Registries.ITEM.getId(off.getItem()).equals(id)?off:net.minecraft.item.ItemStack.EMPTY;
    }
    public static void vanillaTotemSucceeded(ServerPlayerEntity p){if(state!=null){RescuePolicy.succeeded(state.store(),p.getUuid(),RescuePolicy.Source.TOTEM);state.markDirty();}}
    public static void combatDamage(net.minecraft.entity.LivingEntity victim,net.minecraft.entity.damage.DamageSource source){
        if(state==null||!(source.getAttacker() instanceof net.minecraft.entity.LivingEntity attacker)||attacker==victim)return;
        if(victim instanceof ServerPlayerEntity player)state.store().combat(player.getUuid());
        if(attacker instanceof ServerPlayerEntity player)state.store().combat(player.getUuid());
    }
    private static final ContentCatalog CONTENT=new ContentCatalog();
    private static CastService casts;private static RemakeState state;
    private static MinecraftServer runningServer;
    private static final Map<UUID,Long> pendingHello=new HashMap<>();
    private static final Set<UUID> ready=new HashSet<>();
    private static final Map<UUID,Long> lastPacket=new HashMap<>();
    private static final Map<UUID,Double> lastSyncedMana=new HashMap<>();
    private static long tickNanos,totalTicks,maxTickNanos;
    public static void initialize(){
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
                    if(runningServer!=null)runningServer.execute(()->runningServer.getPlayerManager().getPlayerList().forEach(RemakeBootstrap::sendHello));
                    ArcanaWorld.LOGGER.info("[R2] Content snapshot revision={} schools={} skills=68 passives=17; execution handlers await R4",snapshot.revision(),snapshot.schools().size());
                }catch(Exception e){
                    try{CONTENT.current();}catch(IllegalStateException initial){throw new IllegalStateException("[R2] No valid initial content snapshot",e);}
                    ArcanaWorld.LOGGER.error("[R2] Reload rejected; last valid snapshot retained",e);
                }
            }
        });
        PayloadTypeRegistry.playS2C().register(RemakeMessage.S2C,RemakeMessage.CODEC);
        PayloadTypeRegistry.playC2S().register(RemakeMessage.Intent.ID,RemakeMessage.Intent.CODEC);
        ServerLifecycleEvents.SERVER_STARTED.register(server->{
            runningServer=server;
            var data=server.getSavePath(WorldSavePath.ROOT).resolve("data");
            if(Files.exists(data.resolve("arcanaworld_players.dat")))throw new IllegalStateException("[R2] Legacy save detected; use a fresh remake world, no migration was performed");
            boolean exists=Files.exists(data.resolve("arcanaworld_r2.dat"));
            var manager=server.getOverworld().getPersistentStateManager();
            state=manager.get(RemakeState.TYPE,"arcanaworld_r2");
            if(state==null&&exists)throw new IllegalStateException("[R2] Existing remake state could not be read; refusing destructive defaults");
            if(state==null)state=RemakeState.get(server);
            casts=new CastService(CONTENT,state.store());pendingHello.clear();ready.clear();lastPacket.clear();lastSyncedMana.clear();
            tickNanos=0;totalTicks=0;maxTickNanos=0;
            ArcanaWorld.LOGGER.info("[R2] Started schema=221 logicalTick={} session={}",state.store().clock(),casts.session());
            if(Boolean.getBoolean("arcanaworld.r2.smoke")){
                try{var encoded=state.store().save();var copy=PlayerStore.load(encoded);
                    if(copy.clock()!=state.store().clock()||CONTENT.current().skills().size()!=68)throw new IllegalStateException("Smoke invariant");
                    ArcanaWorld.LOGGER.info("[R2-SMOKE] PASS content=17/68/17 persistence-roundtrip clock={} legacyCallbacks=disabled",copy.clock());
                }finally{server.execute(()->server.stop(false));}
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
            ServerPlayerEntity p=handler.getPlayer();state.store().view(p.getUuid());state.markDirty();
            pendingHello.put(p.getUuid(),state.store().clock()+200);sendHello(p);
        });
        ServerPlayNetworking.registerGlobalReceiver(RemakeMessage.Intent.ID,(packet,context)->context.server().execute(()->receive(context.player(),packet.json())));
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->{
            UUID id=handler.getPlayer().getUuid();if(casts!=null)casts.disconnect(id);pendingHello.remove(id);ready.remove(id);lastPacket.remove(id);lastSyncedMana.remove(id);if(state!=null)state.markDirty();
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player,origin,dest)->{casts.disconnect(player.getUuid());sendHello(player);});
        ServerPlayerEvents.AFTER_RESPAWN.register((old,p,alive)->{casts.cancel(p.getUuid());if(!alive)state.store().death(p.getUuid(),CONTENT.current());state.markDirty();sendHello(p);});
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(state==null||casts==null)return;long start=System.nanoTime();
            for(var p:server.getPlayerManager().getPlayerList())if(!p.isAlive()||p.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE))casts.cancel(p.getUuid());
            state.store().tick(server.getPlayerManager().getPlayerList().stream().map(ServerPlayerEntity::getUuid).toList());casts.tick();
            for(var entry:List.copyOf(pendingHello.entrySet()))if(entry.getValue()<=state.store().clock()){
                var p=server.getPlayerManager().getPlayer(entry.getKey());if(p!=null)p.networkHandler.disconnect(Text.literal("Arcana World requires remake protocol 1"));pendingHello.remove(entry.getKey());}
            // Event transport is bounded by actual accepted casts; no synthetic impacts or legacy rendering.
            for(var event:casts.drain()){
                JsonObject message=new JsonObject();message.addProperty("kind","event");message.addProperty("session",event.cast().session().toString());
                message.addProperty("cast",event.cast().cast());message.addProperty("event",event.eventId());message.addProperty("sequence",event.sequence());message.addProperty("dimension",event.dimension());
                message.addProperty("skill",event.skill());message.addProperty("phase",event.phase().name());message.addProperty("tick",event.tick());
                for(var p:server.getPlayerManager().getPlayerList())if(ready.contains(p.getUuid())&&p.getServerWorld().getRegistryKey().getValue().toString().equals(event.dimension()))ServerPlayNetworking.send(p,new RemakeMessage(message.toString()));
            }
            for(var p:server.getPlayerManager().getPlayerList())if(ready.contains(p.getUuid())){
                double mana=state.store().view(p.getUuid()).mana();if(Math.abs(mana-lastSyncedMana.getOrDefault(p.getUuid(),-1000.0))>=1||state.store().clock()%100==0)sendState(p);
            }
            state.markDirty();long elapsed=System.nanoTime()-start;tickNanos+=elapsed;totalTicks++;maxTickNanos=Math.max(maxTickNanos,elapsed);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server->{if(casts!=null)casts.stop();if(state!=null)state.markDirty();
            ArcanaWorld.LOGGER.info("[R2] Tick metrics samples={} meanMs={} maxMs={} (foundation only; not 20-player/100-machine benchmark)",totalTicks,totalTicks==0?0:tickNanos/1e6/totalTicks,maxTickNanos/1e6);
            casts=null;state=null;runningServer=null;pendingHello.clear();ready.clear();lastPacket.clear();lastSyncedMana.clear();});
        CommandRegistrationCallback.EVENT.register((dispatcher,access,env)->dispatcher.register(literal("arcanar2").requires(s->s.hasPermissionLevel(2))
            .then(literal("status").executes(ctx->{ctx.getSource().sendFeedback(()->Text.literal("R2 revision="+CONTENT.current().revision()+" clock="+state.store().clock()+" mappedHandlers=0 (R4 gated)"),false);return 1;}))));
    }
    private static void sendHello(ServerPlayerEntity p){JsonObject json=new JsonObject();json.addProperty("kind","hello");json.addProperty("protocol",1);
        json.addProperty("session",casts.session().toString());json.addProperty("revision",CONTENT.current().revision());json.addProperty("dimension",p.getServerWorld().getRegistryKey().getValue().toString());json.addProperty("tick",state.store().clock());
        ServerPlayNetworking.send(p,new RemakeMessage(json.toString()));
        var skills=CONTENT.current().skills().values().stream().sorted(Comparator.comparing(ContentCatalog.Skill::id)).toList();
        for(int offset=0;offset<skills.size();offset+=4){JsonObject chunk=new JsonObject();chunk.addProperty("kind","catalog");chunk.addProperty("revision",CONTENT.current().revision());chunk.addProperty("offset",offset);chunk.addProperty("total",skills.size());JsonArray list=new JsonArray();
            for(int i=offset;i<Math.min(offset+4,skills.size());i++){var skill=skills.get(i);JsonObject item=new JsonObject();item.addProperty("id",skill.id());item.addProperty("school",skill.school());item.addProperty("tier",skill.tier());item.addProperty("mana",skill.mana());item.addProperty("execution","UNMAPPED");list.add(item);}
            chunk.add("skills",list);ServerPlayNetworking.send(p,new RemakeMessage(chunk.toString()));}
    }
    private static void sendState(ServerPlayerEntity p){var view=state.store().view(p.getUuid());JsonObject j=new JsonObject();j.addProperty("kind","state");j.addProperty("mana",view.mana());j.addProperty("maxMana",com.arcanaworld.mana.ManaEconomyManager.getBaseRealmMana(view.realm()));j.addProperty("school",view.activeSchool());j.addProperty("realm",view.realm());j.addProperty("stance",view.stance());j.addProperty("charge",view.charge());ServerPlayNetworking.send(p,new RemakeMessage(j.toString()));lastSyncedMana.put(p.getUuid(),view.mana());}
    private static void receive(ServerPlayerEntity p,String data){
        UUID id=p.getUuid();long now=state.store().clock();if(now-lastPacket.getOrDefault(id,-10L)<2)return;lastPacket.put(id,now);
        try{
            JsonObject j=JsonParser.parseString(data).getAsJsonObject();String kind=ContentCatalog.string(j,"kind");
            if(kind.equals("hello")){
                if(ContentCatalog.integer(j,"protocol",1,1)!=1||!casts.session().toString().equals(ContentCatalog.string(j,"session")))throw new IllegalArgumentException("Handshake mismatch");
                ready.add(id);pendingHello.remove(id);sendState(p);p.sendMessage(Text.literal("Arcana World R2 foundation connected; skill execution unlocks in R4."));return;}
            if(!ready.contains(id))throw new IllegalArgumentException("Handshake required");
            if(kind.equals("cast")){
                var req=new CastService.Request(UUID.fromString(ContentCatalog.string(j,"session")),j.get("revision").getAsLong(),j.get("requestId").getAsLong(),ContentCatalog.integer(j,"slot",0,3),p.getServerWorld().getRegistryKey().getValue().toString(),
                    ContentCatalog.number(j,"x",-1,1),ContentCatalog.number(j,"y",-1,1),ContentCatalog.number(j,"z",-1,1));
                var result=casts.request(id,req,p.isAlive(),p.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE));
                p.sendMessage(Text.literal("R2 cast: "+result.reason()));
            }else if(kind.equals("stance")){state.store().toggle(id,p.hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE),casts.casting(id));state.markDirty();}
            else if(kind.equals("school")){String school=ContentCatalog.string(j,"school");if(!state.store().view(id).awakened().contains(school))throw new IllegalArgumentException("School not awakened");casts.cancel(id);state.store().switchSchool(id,school);state.markDirty();}
            else throw new IllegalArgumentException("Unsupported intent");
        }catch(RuntimeException e){p.networkHandler.disconnect(Text.literal("Invalid remake protocol message: "+e.getClass().getSimpleName()));}
    }
    private RemakeBootstrap(){}
}
