package com.arcanaworld.player;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.combat.*;
import com.arcanaworld.magic.*;
import com.arcanaworld.magic.yinyang.YinYangRuntime;
import com.arcanaworld.network.*;
import com.arcanaworld.persistence.PlayerArcanaStore;
import com.arcanaworld.progression.MasteryAwards;
import java.io.IOException;
import java.util.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import static net.minecraft.server.command.CommandManager.*;
import static com.mojang.brigadier.arguments.IntegerArgumentType.*;

/** Server owns actor gates, clock, debit, release transform, effects, Mastery and lifecycle. */
public final class ArcanaServer {
    private static final Map<UUID, Session> PLAYERS = new HashMap<>();
    private static final Map<LivingEntity, Burn> BURNS = new WeakHashMap<>();
    private static boolean processingDot;
    private record Pending(UUID id, EffectiveSkill skill, CastState castState, long releaseAt, RegistryKey<World> dimension) {}
    private record Burn(UUID owner, long expires, long nextTick, double dps) {}
    private static final class Session {
        PlayerArcana state;
        PlayerArcana committed;
        final PlayerArcanaStore store;
        final Deque<Long> intents = new ArrayDeque<>();
        final Deque<Long> schoolIntents=new ArrayDeque<>(),stanceIntents=new ArrayDeque<>();
        Pending pending;
        boolean locked;
        long lastSync = -20, lastFailure = -10, castFeedbackSequence;
        int castFeedbackSlot;
        String castFeedbackResult = "";
        String result = "READY";
        NbtCompound lastSent;
        Session(PlayerArcanaStore store, PlayerArcana state) { this.store=store; this.state=state; this.committed=state; }
        boolean commit(PlayerArcana next) {
            if (locked) return false;
            try { store.save(next); state=next; committed=next; return true; }
            catch (IOException error) { state=committed; locked=true; pending=null; result="STORAGE_ERROR"; ArcanaWorld.LOGGER.error("Player write blocked; committed state retained",error); return false; }
        }
    }
    private ArcanaServer() {}
    private static long clock(MinecraftServer server) { return server.getOverworld().getTime(); }
    public static PlayerArcana stateOf(ServerPlayerEntity player) {
        if(!player.getServer().isOnThread())throw new IllegalStateException("Server thread required");
        return session(player).state;
    }
    /** Status hooks must not load progress while reading player NBT or from a network thread. */
    public static boolean hasLoadedSchool(ServerPlayerEntity player,MagicSchool school){
        var server=player.getServer();
        if(server==null||!server.isOnThread())return false;
        var session=PLAYERS.get(player.getUuid());
        return session!=null&&session.state.activeSchool().equals(school.id());
    }
    public static boolean isProcessingPeriodicDamage(){return processingDot;}
    public static boolean isCasting(ServerPlayerEntity player) { return session(player).pending!=null||SpellRuntime.isCasting(player)||YinYangRuntime.slot(player)>0; }
    public static void markCombat(ServerPlayerEntity player){combat(player);}
    public static void feedback(ServerPlayerEntity player,String result){
        var s=session(player);reject(s,result,clock(player.getServer()));
    }
    public static void castFeedback(ServerPlayerEntity player,int slot,String result){
        var s=session(player);long now=clock(player.getServer());
        s.result=result;
        if(result.equals("CAST_FAILED_INSUFFICIENT_MANA"))s.lastFailure=now;
        s.castFeedbackSlot=Math.clamp(slot,0,4);
        s.castFeedbackResult=result;
        s.castFeedbackSequence++;
    }
    public static boolean periodicDamage(LivingEntity target,DamageSource source,float amount){
        boolean old=processingDot;processingDot=true;try{return target.damage(source,amount);}finally{processingDot=old;}
    }
    public static String lastResultOf(ServerPlayerEntity player) { return session(player).result; }
    public static boolean update(ServerPlayerEntity player,java.util.function.UnaryOperator<PlayerArcana> change){
        if(!player.getServer().isOnThread())throw new IllegalStateException("Server thread required");
        var s=session(player);if(s.locked)return false;var next=change.apply(s.state);return next.equals(s.state)||s.commit(next);
    }
    public static boolean storageAvailable(ServerPlayerEntity player){return !session(player).locked;}
    public static boolean updateOffline(MinecraftServer server,UUID playerId,java.util.function.UnaryOperator<PlayerArcana> change)throws IOException{
        if(!server.isOnThread())throw new IllegalStateException("Server thread required");
        var online=server.getPlayerManager().getPlayer(playerId);if(online!=null)return update(online,change);
        var store=new PlayerArcanaStore(server.getSavePath(WorldSavePath.ROOT).resolve("arcanaworld/players/"+playerId+".json"));
        var original=store.load();var next=change.apply(original);if(!next.equals(original))store.save(next);return true;
    }
    public static void awardNature(MinecraftServer server,UUID playerId,UUID operation) {
        com.arcanaworld.progression.NatureRewardDelivery.enqueue(server,playerId,operation);
    }
    public static void deliverNature(MinecraftServer server,UUID playerId,UUID operation)throws IOException {
        var player=server.getPlayerManager().getPlayer(playerId);
        if(player!=null){var s=session(player);if(s.locked||!s.commit(s.state.receiveNature(operation)))throw new IOException("Player progress storage is blocked");return;}
        var store=new PlayerArcanaStore(server.getSavePath(WorldSavePath.ROOT).resolve("arcanaworld/players/"+playerId+".json"));
        var state=store.load();store.save(state.receiveNature(operation));
    }
    private static Session session(ServerPlayerEntity player) {
        return PLAYERS.computeIfAbsent(player.getUuid(), uuid -> {
            var store = new PlayerArcanaStore(player.getServer().getSavePath(WorldSavePath.ROOT).resolve("arcanaworld/players/"+uuid+".json"));
            try { return new Session(store,store.load()); }
            catch (IOException error) {
                ArcanaWorld.LOGGER.error("Player load blocked; original file retained",error);
                var broken = new Session(store,PlayerArcana.unregistered()); broken.locked=true; broken.result="STORAGE_ERROR"; return broken;
            }
        });
    }
    public static void register() {
        YinYangRuntime.register();
        PayloadTypeRegistry.playC2S().register(CastIntentPayload.ID, CastIntentPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectSchoolPayload.ID,SelectSchoolPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ToggleStancePayload.ID,ToggleStancePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PlayerSyncPayload.ID, PlayerSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CastReleasePayload.ID, CastReleasePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CastIntentPayload.ID, (payload, context) -> context.server().execute(() -> cast(context.player(),payload)));
        ServerPlayNetworking.registerGlobalReceiver(SelectSchoolPayload.ID,(payload,context)->context.server().execute(()->selectSchool(context.player(),payload)));
        ServerPlayNetworking.registerGlobalReceiver(ToggleStancePayload.ID,(payload,context)->context.server().execute(()->toggleStance(context.player(),payload)));
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server) -> {
            var player=handler.player;
            session(player);
            if(!com.arcanaworld.progression.CultivationRuntime.recover(player)){blockCultivationAndDisconnect(player);return;}
            SpellPassives.clearExistingBurn(player);sync(player,clock(server));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server) -> {
            var s=PLAYERS.remove(handler.player.getUuid()); if(s!=null) { s.pending=null; if(!s.locked)s.commit(s.state); }
        });
        ServerTickEvents.END_SERVER_TICK.register(ArcanaServer::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source) -> { if(entity instanceof ServerPlayerEntity player){session(player).pending=null;YinYangRuntime.clear(player);} });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer,newPlayer,alive) -> {
            var s=session(newPlayer); s.pending=null;
            if(!alive && !s.locked) {
                boolean cultivated=com.arcanaworld.progression.CultivationRuntime.ready(newPlayer.getServer())&&!s.state.fixture();
                var current=cultivated?s.state.cultivationDeath(false):s.state;
                var cds=new HashMap<>(current.cooldowns());
                if(cultivated){
                    for(var spec:SkillResources.fullCatalog().skills().values())if(!spec.ultimate())cds.remove(spec.id());
                }else cds.remove("arcanaworld:fire_spark_slash");
                s.commit(current.with(PlayerArcana.maximumMana(current.coreRealm())*.5,cds,current.schools(),-160,0).withMagic(current.magic().death()));
            }
            s.lastSync=-20; sync(newPlayer,clock(newPlayer.getServer()));
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player,origin,destination) -> {
            var s=session(player); s.pending=null; s.result="DIMENSION_CHANGED"; s.lastSync=-20;
            if(!s.locked)s.commit(s.state); sync(player,clock(player.getServer()));
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for(var s:PLAYERS.values()) { s.pending=null; if(!s.locked)s.commit(s.state); }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> { PLAYERS.clear(); BURNS.clear(); });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity,source,amount) -> {
            if(!processingDot && source.getAttacker() instanceof LivingEntity attacker && attacker!=entity && !entity.isTeammate(attacker)) {
                if(entity instanceof ServerPlayerEntity player && !dummy(attacker)) combat(player);
            }
            return true;
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked) -> {
            if(!processingDot && taken>0 && !dummy(entity) && source.getAttacker() instanceof ServerPlayerEntity player && !entity.isTeammate(player)) combat(player);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher,access,environment) -> {
            if(!Boolean.getBoolean("arcanaworld.developmentFixtures"))return;
            dispatcher.register(literal("arcana_fixture").requires(source -> source.hasPermissionLevel(2))
                .then(literal("fire").then(argument("core",integer(1,6)).then(argument("mastery",integer(1,1000)).then(argument("mana",integer(0,3000)).executes(context -> {
                    var player=context.getSource().getPlayerOrThrow(); var s=session(player);
                    if(s.state.magic().yinYang()!=null||!s.state.schools().isEmpty() && !s.state.fixture()) { context.getSource().sendError(Text.literal("Cannot overwrite a production profile")); return 0; }
                    int core=getInteger(context,"core"), mana=getInteger(context,"mana");
                    if(mana>PlayerArcana.maximumMana(core))return 0;
                    s.pending=null;
                    if(s.commit(PlayerArcana.fireFixture(core,getInteger(context,"mastery"),mana))) {
                        s.result="FIXTURE_ENABLED"; s.lastSync=-20; sync(player,clock(player.getServer())); return 1;
                    } return 0;
                })))))
                .then(literal("school").then(argument("school",com.mojang.brigadier.arguments.StringArgumentType.word())
                    .suggests((context,builder)->{
                        for(var school:MagicSchool.values()){
                            String name=school.id().substring("arcanaworld:".length());
                            if(name.startsWith(builder.getRemainingLowerCase()))builder.suggest(name);
                        }
                        return builder.buildFuture();
                    }).executes(context -> {
                        var player=context.getSource().getPlayerOrThrow();
                        var s=session(player);
                        if(s.state.magic().yinYang()!=null||!s.state.fixture()&&!s.state.equals(PlayerArcana.unregistered())){
                            context.getSource().sendError(Text.literal("Use a fresh development world; will not overwrite existing progression."));
                            return 0;
                        }
                        String requested=com.mojang.brigadier.arguments.StringArgumentType.getString(context,"school");
                        final MagicSchool school;
                        try{school=MagicSchool.byId("arcanaworld:"+requested);}
                        catch(IllegalArgumentException rejected){context.getSource().sendError(Text.literal("Unknown magic school: "+requested));return 0;}
                        SpellRuntime.interrupt(player,CastLifecycle.Cause.SCHOOL_SWITCH);
                        if(!s.commit(PlayerArcana.fullSkillFixture(school)))return 0;
                        s.pending=null;s.result="FIXTURE_ENABLED";s.lastSync=-20;sync(player,clock(player.getServer()));
                        context.getSource().sendFeedback(()->Text.literal("Development fixture: "+school.id()+", all four slots unlocked."),false);
                        return 1;
                    })))
                .then(literal("yin_yang").executes(context -> {
                    var player=context.getSource().getPlayerOrThrow();var s=session(player);
                    if(!YinYangRuntime.enabled()){context.getSource().sendError(Text.translatable("ui.arcanaworld.yin_yang.disabled"));return 0;}
                    if(s.state.magic().yinYang()!=null){syncProgression(player);return 1;}
                    if(!s.state.equals(PlayerArcana.unregistered())){
                        context.getSource().sendError(Text.translatable("ui.arcanaworld.yin_yang.clean_world"));return 0;
                    }
                    if(!s.commit(PlayerArcana.yinYangFixture()))return 0;
                    s.result="FIXTURE_ENABLED";syncProgression(player);
                    context.getSource().sendFeedback(()->Text.translatable("ui.arcanaworld.yin_yang.enabled"),false);return 1;
                }))
                .then(literal("cast").executes(context -> { var p=context.getSource().getPlayerOrThrow(); cast(p,new CastIntentPayload(0,p.getRotationVec(1),Optional.empty())); return 1; }))
                .then(literal("stats").executes(context -> {var p=context.getSource().getPlayerOrThrow();var s=session(p);context.getSource().sendFeedback(()->Text.literal(s.state.toString()+" pending="+s.pending),false);return 1;})));
        });
    }
    private static EffectiveSkill effective(Session s) {
        var definition=SkillResources.CATALOG.get("arcanaworld:fire_spark_slash");
        return EffectiveSkill.resolve(definition,s.state.schools().get(definition.school()).mastery().mastery(),0);
    }
    private static boolean admit(Deque<Long> history,long now,int maximum){
        while(!history.isEmpty()&&history.peekFirst()<=now-20)history.removeFirst();
        if(history.size()>=maximum)return false;history.addLast(now);return true;
    }
    private static void selectSchool(ServerPlayerEntity player,SelectSchoolPayload payload){
        var s=session(player);long now=clock(player.getServer());
        if(!admit(s.schoolIntents,now,4)||s.locked||!player.isAlive()||player.isSpectator())return;
        String id=payload.school().toString();if(!s.state.schools().containsKey(id)||now<s.state.magic().schoolSwitchReadyAt()){
            reject(s,"INVALID_SCHOOL_SELECTION",now);return;}
        if(id.equals(s.state.activeSchool()))return;
        // Current Instant pending bridge is cancelled before the active-school state changes.
        String previous=s.state.activeSchool();
        SpellRuntime.interrupt(player,CastLifecycle.Cause.SCHOOL_SWITCH);s.pending=null;
        if(s.commit(s.state.selectSchool(id,now))){
            SpellPassives.onSchoolChanged(player,previous);
            s.result="SCHOOL_SELECTED";s.lastSync=-20;sync(player,now);
        }
    }
    private static void toggleStance(ServerPlayerEntity player,ToggleStancePayload payload){
        var s=session(player);long now=clock(player.getServer());
        if(!admit(s.stanceIntents,now,2)||s.locked)return;
        if(YinYangRuntime.active(s.state)){YinYangRuntime.toggle(player);return;}
        if(s.state.activeSchool().isEmpty())return;
        var school=MagicSchool.byId(s.state.activeSchool());var mastery=s.state.schools().get(school.id()).mastery().mastery();
        if(school==MagicSchool.SOUND){
            var passive=s.state.magic().passive(school);
            if(!player.isAlive()||player.isSpectator()||isCasting(player)||EntityCombatStatuses.hardControlled(player)
                    ||now<passive.cooldownEnd()||s.state.mana()<12)return;
            var updated=s.state.with(s.state.mana()-12,s.state.cooldowns(),s.state.schools(),s.state.lastCombatTick(),s.state.regenBlockedUntil())
                .withMagic(s.state.magic().with(school,passive.cooldown(now+320).resetStance()));
            if(s.commit(updated)){
                SpellPassives.echoPulse(player);
                s.result="SOUND_ECHO_PULSE";s.lastSync=-20;sync(player,now);
            }
            return;
        }
        var result=PassiveRules.toggle(school,s.state.magic().passive(school),mastery,now,player.isAlive()&&!player.isSpectator(),isCasting(player),
            EntityCombatStatuses.hardControlled(player));
        if(result.isPresent()&&s.commit(s.state.withMagic(s.state.magic().with(school,result.get())))){
            s.result="STANCE_CHANGED";s.lastSync=-20;sync(player,now);
        }
    }
    private static void reject(Session s, String result, long now) {
        if(now-s.lastFailure>=10) {s.result=result; s.lastFailure=now;}
    }
    public static void cast(ServerPlayerEntity player,CastIntentPayload intent){
        com.arcanaworld.progression.CultivationRuntime.cancelMeditation(player);
        SpellRuntime.cast(player,intent);
    }
    public static void syncProgression(ServerPlayerEntity player){
        session(player).lastSync=-20;sync(player,clock(player.getServer()));
    }
    public static void blockCultivationAndDisconnect(ServerPlayerEntity player){
        var s=session(player);s.locked=true;s.pending=null;
        player.networkHandler.disconnect(Text.translatable("progression.arcanaworld.recovery_required"));
    }
    private static void castLegacySpark(ServerPlayerEntity player, CastIntentPayload intent) {
        long now=clock(player.getServer()); var s=session(player);
        while(!s.intents.isEmpty() && s.intents.peekFirst()<=now-20)s.intents.removeFirst();
        if(s.intents.size()>=10) {reject(s,"RATE_LIMIT",now);return;} s.intents.addLast(now);
        var aim=intent.aim();
        if(s.locked || !player.isAlive() || player.isSpectator() || EntityCombatStatuses.hardControlled(player)
                || intent.slot()<0 || intent.slot()>3 || !Double.isFinite(aim.x) || !Double.isFinite(aim.y) || !Double.isFinite(aim.z)
                || !Double.isFinite(aim.lengthSquared()) || aim.lengthSquared()==0) {reject(s,"INVALID_INTENT",now);return;}
        if(s.state.activeSchool().isEmpty()||!s.state.schools().containsKey(s.state.activeSchool())){reject(s,"LOCKED_SCHOOL",now);return;}
        var requested=SkillResources.fullCatalog().slot(MagicSchool.byId(s.state.activeSchool()),intent.slot()+1);
        if(!requested.available(s.state.coreRealm(),s.state.schools().get(requested.school().id()).elementalRealm())){reject(s,"LOCKED_SKILL",now);return;}
        // Never silently execute Spark Slash for an unimplemented distinct skill.
        if(!requested.id().equals("arcanaworld:fire_spark_slash")){reject(s,"SKILL_EXECUTOR_UNAVAILABLE",now);return;}
        var skill=effective(s);
        if(intent.target().isPresent() && (!player.getServerWorld().isChunkLoaded(intent.target().get())
                || player.squaredDistanceTo(Vec3d.ofCenter(intent.target().get()))>Math.pow(skill.definition().range()+1.5,2))) {reject(s,"INVALID_TARGET",now);return;}
        if(s.pending!=null) {reject(s,"ALREADY_CASTING",now);return;}
        var castState=new CastState((int)Math.floor(s.state.mana()),s.state.cooldowns().getOrDefault(skill.definition().id(),0L));
        var outcome=castState.begin(skill,now);
        if(outcome!=CastState.Result.STARTED) {reject(s,outcome==CastState.Result.INSUFFICIENT_MANA?"CAST_FAILED_INSUFFICIENT_MANA":outcome.name(),now);return;}
        var cds=new HashMap<>(s.state.cooldowns()); cds.put(skill.definition().id(),castState.readyAt());
        var next=s.state.with(s.state.mana()-skill.manaCost(),cds,s.state.schools(),s.state.lastCombatTick(),
                skill.definition().manaCost()>=30?now+40:s.state.regenBlockedUntil());
        if(s.commit(next)) {s.pending=new Pending(UUID.randomUUID(),skill,castState,castState.impactAt(),player.getWorld().getRegistryKey());s.result="CAST_STARTED";}
    }
    private static void combat(ServerPlayerEntity player) {
        var s=session(player); long now=clock(player.getServer());
        if(s.state.lastCombatTick()!=now && !s.locked && !s.state.schools().isEmpty())
            s.commit(s.state.with(s.state.mana(),s.state.cooldowns(),s.state.schools(),now,s.state.regenBlockedUntil()));
    }
    public static void enemyContact(LivingEntity attacker,LivingEntity target) {
        if(target instanceof ServerPlayerEntity player && attacker!=target && !target.isTeammate(attacker))combat(player);
    }
    private static boolean validTarget(ServerPlayerEntity caster, LivingEntity target) {
        if(target==caster || !target.isAlive() || target.isSpectator() || target.isInvulnerable() || target.isTeammate(caster))return false;
        if(target instanceof TameableEntity pet && caster.getUuid().equals(pet.getOwnerUuid()))return false;
        if(target instanceof com.arcanaworld.entities.CausticSpiderEntity spider && spider.trainingOwner()!=null
                && !caster.getUuid().equals(spider.trainingOwner()))return false;
        return !(target instanceof ServerPlayerEntity other) || caster.shouldDamagePlayer(other);
    }
    private static boolean dummy(LivingEntity target) {
        return net.minecraft.registry.Registries.ENTITY_TYPE.getId(target.getType()).equals(Identifier.of("arcanaworld","spirit_training_dummy"));
    }
    private static DamageSource fire(ServerWorld world, LivingEntity owner) {
        var key=RegistryKey.of(RegistryKeys.DAMAGE_TYPE,Identifier.of("arcanaworld","fire_magic"));
        return owner instanceof ServerPlayerEntity player?new OwnedMagicDamage(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(key),owner,player.getUuid()):
            new DamageSource(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(key),owner);
    }
    private static DamageSource fire(ServerWorld world,UUID player) {
        var key=RegistryKey.of(RegistryKeys.DAMAGE_TYPE,Identifier.of("arcanaworld","fire_magic"));
        return new OwnedMagicDamage(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(key),world.getServer().getPlayerManager().getPlayer(player),player);
    }
    private static void release(ServerPlayerEntity player, Session s, Pending pending, long now) {
        var center=player.getBoundingBox().getCenter(); var facing=Vec3d.fromPolar(0,player.getYaw());
        var cast=new CastRelease(pending.id,pending.skill,center.x,center.y,center.z,facing.x,facing.z);
        var world=player.getServerWorld();
        var candidates=SkillTargets.oriented(world,cast.box(),pending.skill.definition().maxTargets(),target->validTarget(player,target));
        var hitPositions=new ArrayList<Vec3d>(); boolean hostileHit=false,trainingHit=false;
        for(var target:candidates.stream().limit(pending.skill.definition().maxTargets()).toList()) {
            var box=target.getBoundingBox();
            if(!cast.claimTarget(target.getUuid(),new OrientedBox.Bounds(box.minX,box.minY,box.minZ,box.maxX,box.maxY,box.maxZ)))continue;
            double modifier=target instanceof ServerPlayerEntity?pending.skill.definition().pvpMultiplier():pending.skill.definition().pveMultiplier();
            if(target.damage(fire(world,player),(float)(pending.skill.damage()*modifier))) {
                hitPositions.add(box.getCenter());
                boolean ownedTraining=target instanceof com.arcanaworld.entities.CausticSpiderEntity spider && spider.trainingOwner()!=null;
                trainingHit|=ownedTraining;hostileHit|=!ownedTraining&&(target instanceof HostileEntity || target instanceof ServerPlayerEntity);
                net.minecraft.registry.Registries.STATUS_EFFECT.getEntry(Identifier.of("arcanaworld","wet")).ifPresent(target::removeStatusEffect);
                var old=BURNS.get(target); double dps=Math.max(pending.skill.definition().burnDps()*modifier,old==null?0:old.dps);
                BURNS.put(target,new Burn(player.getUuid(),now+pending.skill.definition().burnTicks(),old==null?now+20:old.nextTick,dps));
            }
        }
        if(hostileHit && !s.locked) {
            var school=s.state.schools().get(pending.skill.definition().school());var awards=new MasteryAwards(school.mastery());
            awards.confirm(pending.id,pending.skill.definition().school(),MasteryAwards.Source.HOSTILE_HIT,true,now,false);
            var progress=new HashMap<>(s.state.schools());progress.put(pending.skill.definition().school(),new PlayerArcana.School(school.elementalRealm(),school.elementalExperienceMilli(),awards.snapshot()));
            s.commit(s.state.with(s.state.mana(),s.state.cooldowns(),progress,s.state.lastCombatTick(),s.state.regenBlockedUntil()));
        }
        if(trainingHit&&!hostileHit&&!s.locked)s.commit(s.state.withTraining(s.state.training().defer(pending.id,pending.skill.definition().school())));
        var payload=new CastReleasePayload(cast.id(),player.getUuid(),world.getRegistryKey().getValue(),cast.box(),hitPositions);
        var viewers=new HashSet<>(PlayerLookup.tracking(player));viewers.add(player);
        for(var viewer:viewers)if(ServerPlayNetworking.canSend(viewer,CastReleasePayload.ID))ServerPlayNetworking.send(viewer,payload);
        if(!s.locked)s.result="CAST_RELEASED";
        ArcanaWorld.LOGGER.info("Cast {} released origin={} facing={} hits={} mastery={}",cast.id(),center,facing,hitPositions.size(),s.state.schools().get("arcanaworld:fire").mastery().mastery().level());
    }
    private static void tick(MinecraftServer server) {
        long now=clock(server);
        for(var player:server.getPlayerManager().getPlayerList()) {
            var s=session(player);if(s.locked) {SpellRuntime.cancelForUnavailableStorage(player);sync(player,now);continue;}
            if(s.pending!=null) {
                if(!player.isAlive() || !s.pending.dimension.equals(player.getWorld().getRegistryKey()))s.pending=null;
                else if(EntityCombatStatuses.hardControlled(player)) {
                    s.pending.castState.interrupt(now);
                    var cds=new HashMap<>(s.state.cooldowns());cds.put(s.pending.skill.definition().id(),s.pending.castState.readyAt());s.pending=null;
                    s.commit(s.state.with(s.state.mana(),cds,s.state.schools(),s.state.lastCombatTick(),s.state.regenBlockedUntil()));s.result="INTERRUPTED";
                } else if(s.pending.castState.takeImpact(now)) {var pending=s.pending;s.pending=null;release(player,s,pending,now);}
            }
            if(!s.locked && player.isAlive() && (!s.state.schools().isEmpty()||YinYangRuntime.active(s.state))) {
                var meditation=com.arcanaworld.progression.CultivationRuntime.tickMeditation(player,s.state,now);
                var current=meditation.state();
                double mana=Math.min(PlayerArcana.maximumMana(current.coreRealm()),current.mana()+current.regeneration(now)*meditation.regenMultiplier());
                s.state=current.with(mana,current.cooldowns(),current.schools(),current.lastCombatTick(),current.regenBlockedUntil());
                if((now%20==0||current.coreExperienceMilli()!=s.committed.coreExperienceMilli())
                        && !s.state.equals(s.committed))s.commit(s.state);
            }
            if(s.locked)SpellRuntime.cancelForUnavailableStorage(player);
            sync(player,now);
        }
        var iterator=BURNS.entrySet().iterator();
        while(iterator.hasNext()) {
            var entry=iterator.next();var target=entry.getKey();var burn=entry.getValue();
            var wet=net.minecraft.registry.Registries.STATUS_EFFECT.getEntry(Identifier.of("arcanaworld","wet"));
            if(!target.isAlive() || target.isRemoved() || target.isTouchingWater() || (wet.isPresent()&&target.hasStatusEffect(wet.get())) || now>burn.expires) {iterator.remove();continue;}
            if(now>=burn.nextTick && target.getWorld() instanceof ServerWorld world) {
                processingDot=true;
                try {target.damage(fire(world,burn.owner),(float)burn.dps);}
                finally {processingDot=false;}
                entry.setValue(new Burn(burn.owner,burn.expires,now+20,burn.dps));
            }
        }
    }
    private static void sync(ServerPlayerEntity player,long now) {
        var s=session(player);if(now-s.lastSync<2 || !ServerPlayNetworking.canSend(player,PlayerSyncPayload.ID))return;
        var delta=new NbtCompound();delta.putBoolean("registered",!s.state.schools().isEmpty());delta.putBoolean("fixture",s.state.fixture());
        delta.putBoolean("damage_known",false);delta.putInt("mastery_level",0);delta.putLong("mastery_exp",0);delta.putLong("mastery_threshold",0);
        delta.putInt("mana_cost",0);delta.putDouble("damage",0);delta.putInt("elemental_realm",0);
        delta.putString("active_school",s.state.activeSchool());delta.putInt("core_realm",s.state.coreRealm());
        delta.putBoolean("in_combat",now-s.state.lastCombatTick()<160);
        var training=s.state.training();
        delta.putBoolean("training_enabled",com.arcanaworld.training.OfficialInteraction.enabled());
        delta.putString("training_state",training.state().name().toLowerCase(java.util.Locale.ROOT));
        delta.putBoolean("training_reward",training.rewardDelivered());
        delta.putInt("pending_nature",(int)s.state.natureReceipts().values().stream().filter(String::isEmpty).count());
        var schoolRows=new net.minecraft.nbt.NbtList();
        var focus=com.arcanaworld.equipment.ArcaneFocusContent.snapshot(player);
        for(var entry:new TreeMap<>(s.state.schools()).entrySet()){
            var row=new NbtCompound();var school=MagicSchool.byId(entry.getKey());var progress=entry.getValue();var passive=s.state.magic().passive(school);
            row.putString("id",entry.getKey());row.putInt("elemental_realm",progress.elementalRealm());row.putInt("mastery_level",progress.mastery().mastery().level());
            row.putLong("mastery_exp",progress.mastery().mastery().experienceMilli());
            row.putLong("mastery_threshold",com.arcanaworld.progression.SchoolMastery.thresholdMilli(progress.mastery().mastery().level()));
            row.putLong("elemental_exp",progress.elementalExperienceMilli());row.putBoolean("stance_alternate",passive.alternate());
            row.putInt("passive_charge",school==MagicSchool.LIGHTNING?passive.charge()/25:passive.charge());row.putLong("passive_cooldown",Math.max(0,passive.cooldownEnd()-now));
            row.putLong("stance_cooldown",Math.max(0,passive.stanceCooldownEnd()-now));
            row.putString("passive_id",SkillResources.fullCatalog().schools().get(school).passiveId());
            row.putString("passive_type",school.passiveType().name());
            row.putInt("entropy_cycle",passive.entropyCycle());
            var skillRows=new net.minecraft.nbt.NbtList();
            for(var spec:SkillResources.fullCatalog().schools().get(school).skills()){
                var skillRow=new NbtCompound();skillRow.putString("id",spec.id());skillRow.putInt("slot",spec.slot());
                skillRow.putBoolean("unlocked",spec.available(s.state.coreRealm(),progress.elementalRealm()));
                var prog=SkillResources.program(spec.id());
                skillRow.putBoolean("ultimate",spec.ultimate());
                skillRow.putString("shape",prog.shape());
                skillRow.putDouble("range",prog.value("range"));
                skillRow.putDouble("damage",prog.value("damage")*(1+progress.mastery().mastery().damageBonus()));
                skillRow.putDouble("base_damage",prog.value("damage"));
                skillRow.putDouble("width",prog.optional("width",0));
                skillRow.putDouble("height",prog.optional("height",0));
                skillRow.putDouble("length",prog.optional("length",0));
                skillRow.putDouble("radius",prog.optional("radius",0));
                skillRow.putDouble("angle",prog.optional("angle",0));
                skillRow.putInt("max_targets",prog.targets());
                skillRow.putInt("duration",(int)prog.optional("duration",0));
                skillRow.putDouble("dps",prog.optional("dps",0));
                var burst=com.arcanaworld.presentation.SkillDamagePreview.followup(prog.shape(),prog.optional("secondary",0),
                    (int)prog.optional("secondary_delay",0),(int)prog.optional("duration",0));
                if(burst.delayTicks()>0){
                    skillRow.putDouble("burst_damage",burst.baseDamage()*(1+progress.mastery().mastery().damageBonus()));
                    skillRow.putInt("burst_delay",burst.delayTicks());
                }
                skillRow.putInt("windup",spec.castTicks());
                skillRow.putLong("cooldown_total",spec.cooldownTicks());
                skillRow.putInt("mana_cost",SpellRuntime.manaCost(spec,SkillResources.program(spec.id()),progress.mastery().mastery(),focus));
                skillRow.putLong("cooldown",Math.max(0,s.state.cooldowns().getOrDefault(spec.id(),0L)-now));skillRows.add(skillRow);
            }
            row.put("skills",skillRows);schoolRows.add(row);
        }
        com.arcanaworld.progression.CultivationRuntime.sync(player,s.state,delta,schoolRows);
        delta.put("schools",schoolRows);
        delta.putDouble("mana",s.state.mana());delta.putInt("max_mana",PlayerArcana.maximumMana(s.state.coreRealm()));delta.putString("result",s.result);delta.putLong("failure_tick",s.lastFailure);
        delta.putLong("cooldown",Math.max(0,s.state.cooldowns().getOrDefault("arcanaworld:fire_spark_slash",0L)-now));
        var supplemental=YinYangRuntime.snapshot(s.state,now);
        if(!supplemental.isEmpty())delta.put("yin_yang",supplemental);
        delta.putLong("startup",Math.max(YinYangRuntime.startup(player,now),
            Math.max(SpellRuntime.startup(player,now),s.pending==null?0:Math.max(0,s.pending.releaseAt-now))));
        int yinSlot=YinYangRuntime.slot(player);
        delta.putInt("casting_slot",yinSlot>0?yinSlot:SpellRuntime.castingSlot(player));
        delta.putInt("cast_feedback_slot",s.castFeedbackSlot);
        delta.putString("cast_feedback",s.castFeedbackResult);
        delta.putLong("cast_feedback_seq",s.castFeedbackSequence);
        if(!s.state.activeSchool().isEmpty()){
            var active=s.state.schools().get(s.state.activeSchool());var mastery=active.mastery().mastery();
            delta.putInt("mastery_level",mastery.level());delta.putLong("mastery_exp",mastery.experienceMilli());
            delta.putLong("mastery_threshold",com.arcanaworld.progression.SchoolMastery.thresholdMilli(mastery.level()));
            delta.putInt("elemental_realm",active.elementalRealm());
        }
        if(s.state.activeSchool().equals("arcanaworld:fire")) {
            delta.putBoolean("damage_known",true);
            var skill=effective(s);var mastery=skill.mastery();delta.putInt("mastery_level",mastery.level());delta.putLong("mastery_exp",mastery.experienceMilli());
            delta.putLong("mastery_threshold",com.arcanaworld.progression.SchoolMastery.thresholdMilli(mastery.level()));
            delta.putInt("mana_cost",skill.manaCost());delta.putDouble("damage",skill.damage());delta.putInt("core_realm",s.state.coreRealm());
            delta.putInt("elemental_realm",s.state.schools().get("arcanaworld:fire").elementalRealm());
        }
        var changed=new NbtCompound();
        for(String key:delta.getKeys())if(s.lastSent==null||!Objects.equals(delta.get(key),s.lastSent.get(key)))changed.put(key,delta.get(key).copy());
        if(changed.isEmpty()&&now-s.lastSync<20)return;
        s.lastSent=delta.copy();changed.putLong("server_tick",now);
        ServerPlayNetworking.send(player,new PlayerSyncPayload(changed));s.lastSync=now;
    }
}
