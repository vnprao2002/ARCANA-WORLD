package com.arcanaworld.progression;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.entities.*;
import com.arcanaworld.magic.*;
import com.arcanaworld.player.*;
import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import static net.minecraft.server.command.CommandManager.literal;

/** Owns the bounded, opt-in survival progression path; client displays state, never awards it. */
public final class CultivationRuntime {
    public static final String PLAYTEST_FLAG="arcanaworld.progressionPlaytest";
    private static final String MARKER="arcanaworld-progression-test-v1\n";
    private static final Identifier PILL=Identifier.of("arcanaworld","meridian_opening_pill");
    private static final Identifier TEST_CRYSTAL=Identifier.ofVanilla("amethyst_shard");
    private static final Map<UUID,Dialogue> DIALOGUES=new HashMap<>();
    private static final Map<UUID,Meditation> SEATED=new HashMap<>();
    private static MinecraftServer readyServer;
    private record Dialogue(UUID official,net.minecraft.registry.RegistryKey<World> world,long expires){}
    private record Meditation(net.minecraft.registry.RegistryKey<World> world,BlockPos mat,Vec3d start,long startedAt,
                              CultivationCrafting.IncenseSearch incense){}
    private CultivationRuntime(){}

    public static void register(){
        ServerLifecycleEvents.SERVER_STARTED.register(CultivationRuntime::openTestWorld);
        ServerLifecycleEvents.SERVER_STOPPED.register(s->{readyServer=null;DIALOGUES.clear();SEATED.clear();});
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->forget(handler.player.getUuid()));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player,origin,where)->forget(player.getUuid()));
        ServerTickEvents.END_SERVER_TICK.register(CultivationRuntime::tick);
        CommandRegistrationCallback.EVENT.register((dispatcher,access,environment)->dispatcher.register(literal("arcana_progress")
            .then(literal("awaken").executes(ctx->awaken(ctx.getSource().getPlayerOrThrow())))
            .then(literal("core").executes(ctx->core(ctx.getSource().getPlayerOrThrow())))
            .then(literal("element").executes(ctx->element(ctx.getSource().getPlayerOrThrow())))));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{
            if(entity instanceof ServerPlayerEntity p){forget(p.getUuid());return;}
            if(source.getAttacker() instanceof ServerPlayerEntity p&&ready(p.getServer())&&eligibleMob(p,entity)){
                boolean activePlay=!SEATED.containsKey(p.getUuid())&&!ArcanaServer.isProcessingPeriodicDamage();
                ArcanaServer.update(p,s->ProgressionPlaytest.awardHostileKill(s,activePlay));
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity,source,amount)->{
            if(amount>0){
                if(entity instanceof ServerPlayerEntity p)cancelMeditation(p);
                if(source.getAttacker() instanceof ServerPlayerEntity p)cancelMeditation(p);
            }
            return true;
        });
    }
    private static void openTestWorld(MinecraftServer server){
        readyServer=null;
        if(!Boolean.getBoolean(PLAYTEST_FLAG))return;
        var root=server.getSavePath(WorldSavePath.ROOT);
        var dir=root.resolve("arcanaworld");
        var marker=dir.resolve("progression-playtest.txt");
        try{
            if(Files.exists(marker)){
                if(Files.size(marker)>128||!Files.readString(marker,StandardCharsets.UTF_8).equals(MARKER))
                    throw new IOException("Unknown progression playtest marker");
            }else{
                if(hasAny(root.resolve("playerdata"),"*.dat")||hasAny(dir.resolve("players"),"*.json")){
                    ArcanaWorld.LOGGER.warn("Cultivation playtest refused: start with a fresh world (no existing player profiles)");
                    return;
                }
                Files.createDirectories(dir);
                Files.writeString(marker,MARKER,StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
            }
            readyServer=server;
        }catch(IOException error){ArcanaWorld.LOGGER.error("Cannot activate cultivation playtest; world data preserved",error);}
    }
    private static boolean hasAny(Path dir,String glob)throws IOException{
        if(!Files.isDirectory(dir))return false;
        try(var entries=Files.newDirectoryStream(dir,glob)){return entries.iterator().hasNext();}
    }
    public static boolean ready(MinecraftServer server){return server!=null&&readyServer==server;}
    private static long now(ServerPlayerEntity p){return p.getServer().getOverworld().getTime();}
    private static boolean live(ServerPlayerEntity p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&ArcanaServer.storageAvailable(p);}
    private static boolean idle(PlayerArcana state,long time){return time-state.lastCombatTick()>=160&&!state.fixture();}
    private static boolean eligibleMob(ServerPlayerEntity player,LivingEntity victim){
        return player.isAlive()&&!player.isSpectator()&&!player.isCreative()&&victim instanceof HostileEntity&&!SpellProgress.dummy(victim)
            &&!victim.isTeammate(player)&&!(victim instanceof CausticSpiderEntity spider&&spider.trainingOwner()!=null);
    }
    public static boolean isElementTarget(ServerPlayerEntity player,LivingEntity target){
        return ready(player.getServer())&&eligibleMob(player,target);
    }
    public static PlayerArcana awardElement(PlayerArcana state,String school){
        return ProgressionPlaytest.awardElementalHit(state,school);
    }

    public static void officialOpened(ServerPlayerEntity player,ArcanaNpcEntity npc){
        if(ready(player.getServer())&&live(player))DIALOGUES.put(player.getUuid(),new Dialogue(npc.getUuid(),npc.getWorld().getRegistryKey(),now(player)+600));
    }
    private static boolean hasOfficial(ServerPlayerEntity p){
        var dialog=DIALOGUES.get(p.getUuid());
        if(dialog==null||now(p)>=dialog.expires||!dialog.world.equals(p.getWorld().getRegistryKey()))return false;
        var entity=p.getServerWorld().getEntity(dialog.official);
        return entity instanceof ArcanaNpcEntity&&entity.isAlive()&&p.canSee(entity)
            &&entity.getBoundingBox().squaredMagnitude(p.getEyePos())<=36;
    }
    private static int awaken(ServerPlayerEntity p){
        if(!ready(p.getServer()))return tell(p,"test_off",false);
        if(!live(p)||!hasOfficial(p))return tell(p,"need_official",false);
        var s=ArcanaServer.stateOf(p);
        if(s.fixture()||!s.schools().isEmpty())return tell(p,"already_awakened",false);
        if(!idle(s,now(p))||ArcanaServer.isCasting(p))return tell(p,"busy",false);
        var selected=ProgressionPlaytest.schools(p.getServerWorld().getSeed(),p.getUuid());
        if(!ArcanaServer.update(p,state->state.awaken(selected)))return tell(p,"save_failed",false);
        ArcanaServer.syncProgression(p);
        return tell(p,"awakened",true);
    }
    private static int core(ServerPlayerEntity p){
        if(!ready(p.getServer()))return tell(p,"test_off",false);
        if(!live(p)||ArcanaServer.isCasting(p))return tell(p,"busy",false);
        var state=ArcanaServer.stateOf(p);
        if(state.coreRealm()!=1||state.schools().isEmpty()||!idle(state,now(p)))return tell(p,"core_locked",false);
        if(state.coreExperienceMilli()<CultivationRules.coreThresholdMilli(1))return tell(p,"need_xp",false);
        var step=new CultivationCatalystTransaction.Step(null,1,2);
        // Use a real carried pill first. Otherwise the test official supplies a sealed, immediately used dose.
        // Since rank and deduction are one aggregate write, the official route can never mint or duplicate an item.
        if(has(p,PILL))return consume(p,PILL,step,"core_advanced");
        if(!hasOfficial(p))return tell(p,"need_official",false);
        return apply(p,step)?finish(p,"core_advanced"):tell(p,"save_failed",false);
    }
    private static int element(ServerPlayerEntity p){
        if(!ready(p.getServer()))return tell(p,"test_off",false);
        if(!live(p)||ArcanaServer.isCasting(p))return tell(p,"busy",false);
        var state=ArcanaServer.stateOf(p);var selected=state.schools().get(state.activeSchool());
        if(selected==null||selected.elementalRealm()!=1||!idle(state,now(p)))return tell(p,"element_locked",false);
        if(selected.elementalExperienceMilli()<ProgressionPlaytest.elementalThreshold(1,state.schools().size()))return tell(p,"need_xp",false);
        if(!has(p,TEST_CRYSTAL))return tell(p,"need_crystal",false);
        return consume(p,TEST_CRYSTAL,new CultivationCatalystTransaction.Step(state.activeSchool(),1,2),"element_advanced");
    }
    private static boolean has(ServerPlayerEntity p,Identifier item){
        for(int i=0;i<p.getInventory().main.size();i++){
            var stack=p.getInventory().main.get(i);
            if(!stack.isEmpty()&&net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).equals(item))return true;
        }
        return false;
    }
    private static int consume(ServerPlayerEntity p,Identifier item,CultivationCatalystTransaction.Step step,String success){
        return switch(CultivationCatalystTransaction.execute(p,item,1,step,record->apply(p,record))){
            case COMMITTED->finish(p,success);
            case INSUFFICIENT->tell(p,"need_crystal",false);
            case NONE,ABORTED->tell(p,"save_failed",false);
            case FAILED->{ArcanaServer.blockCultivationAndDisconnect(p);yield 0;}
        };
    }
    private static boolean apply(ServerPlayerEntity p,CultivationCatalystTransaction.Step step){
        var previous=ArcanaServer.stateOf(p);
        var update=previous.advanceCultivation(step.schoolId(),step.beforeRank(),step.afterRank());
        return update.isPresent()&&ArcanaServer.update(p,old->old.equals(previous)?update.orElseThrow():old)
            &&ArcanaServer.stateOf(p).equals(update.orElseThrow());
    }
    /** Called on a native-loaded JOIN even if the current launch does not enable new test actions. */
    public static boolean recover(ServerPlayerEntity p){
        return CultivationCatalystTransaction.recover(p,record->apply(p,record))!=CultivationCatalystTransaction.Result.FAILED;
    }
    private static int finish(ServerPlayerEntity p,String key){ArcanaServer.syncProgression(p);return tell(p,key,true);}
    private static int tell(ServerPlayerEntity p,String key,boolean ok){p.sendMessage(Text.translatable("progression.arcanaworld."+key),true);return ok?1:0;}

    public static void meditate(ServerPlayerEntity p,BlockPos mat){
        if(!ready(p.getServer())){tell(p,"test_off",false);return;}
        if(SEATED.remove(p.getUuid())!=null){tell(p,"meditation_end",true);return;}
        var state=ArcanaServer.stateOf(p);
        if(!live(p)||state.schools().isEmpty()||!idle(state,now(p))||ArcanaServer.isCasting(p)||!withinMat(p,mat)){
            tell(p,"busy",false);return;
        }
        var session=new Meditation(p.getWorld().getRegistryKey(),mat.toImmutable(),p.getPos(),now(p),new CultivationCrafting.IncenseSearch());
        SEATED.put(p.getUuid(),session);
        tell(p,state.meditationTicks()>=CultivationAuraRules.END_BONUS_TICKS?"meditation_exhausted":"meditation_start",true);
        ArcanaServer.syncProgression(p);
    }
    private static boolean withinMat(ServerPlayerEntity p,BlockPos pos){
        var world=p.getServerWorld();
        return world.isChunkLoaded(pos)&&world.getBlockState(pos).isOf(CultivationContent.CULTIVATION_MEDITATION_MAT)
            &&p.getPos().squaredDistanceTo(Vec3d.ofCenter(pos))<=3.0*3.0;
    }
    private static boolean seated(ServerPlayerEntity p,Meditation m){
        return m!=null&&live(p)&&m.world.equals(p.getWorld().getRegistryKey())&&p.getPos().squaredDistanceTo(m.start)<=.15*.15
            &&!p.isSneaking()&&!p.hasVehicle()&&p.currentScreenHandler==p.playerScreenHandler&&withinMat(p,m.mat);
    }
    public static void cancelMeditation(ServerPlayerEntity p){
        if(SEATED.remove(p.getUuid())!=null)tell(p,"meditation_end",true);
    }
    public record MeditationTick(PlayerArcana state,double regenMultiplier){}
    /** Called once per server tick, in the aggregate's normal Mana update. Never advances offline. */
    public static MeditationTick tickMeditation(ServerPlayerEntity p,PlayerArcana state,long time){
        var phase=SEATED.get(p.getUuid());
        if(phase==null)return new MeditationTick(state,1);
        if(!ready(p.getServer())||!idle(state,time)||!seated(p,phase)){
            cancelMeditation(p);return new MeditationTick(state,1);
        }
        int elapsed=state.meditationTicks();
        if(time<=phase.startedAt||elapsed>=CultivationAuraRules.END_BONUS_TICKS)return new MeditationTick(state,1);
        double regen=CultivationAuraRules.regenerationMultiplier(true,phase.incense.active(p.getServerWorld(),phase.mat,time),elapsed);
        var advanced=ProgressionPlaytest.meditationTick(state);
        if(advanced.meditationTicks()==CultivationAuraRules.END_BONUS_TICKS)tell(p,"meditation_exhausted",true);
        return new MeditationTick(advanced,regen);
    }
    private static void tick(MinecraftServer server){
        long time=server.getOverworld().getTime();
        if(ready(server)&&time%20==0)DIALOGUES.values().removeIf(d->time>=d.expires);
    }
    private static void forget(UUID id){DIALOGUES.remove(id);SEATED.remove(id);}

    public static void sync(ServerPlayerEntity p,PlayerArcana state,NbtCompound tag,NbtList schools){
        boolean enabled=ready(p.getServer());
        long threshold=state.coreRealm()<CultivationRules.CORE_MAX_LEVEL?CultivationRules.coreThresholdMilli(state.coreRealm()):0;
        tag.putLong("core_xp_milli",state.coreExperienceMilli());tag.putLong("core_xp_threshold_milli",threshold);
        boolean fresh=!state.fixture()&&state.schools().isEmpty();
        tag.putBoolean("awaken_available",enabled&&fresh&&hasOfficial(p)&&idle(state,now(p)));
        tag.putString("awaken_reason",!enabled?"test_off":!fresh?"already_awakened":!hasOfficial(p)?"need_official":"busy");
        boolean coreStep=state.coreRealm()==1;
        boolean coreReady=enabled&&coreStep&&!state.schools().isEmpty()
            &&state.coreExperienceMilli()>=threshold&&idle(state,now(p));
        boolean atOfficial=enabled&&hasOfficial(p);
        boolean pill=enabled&&coreStep&&has(p,PILL);
        boolean coreAvailable=coreReady&&(pill||atOfficial);
        tag.putBoolean("core_breakthrough_available",coreAvailable);
        tag.putBoolean("core_official_ready",coreReady&&atOfficial);
        tag.putBoolean("progression_playtest",enabled);
        if(enabled&&coreStep)tag.putString("core_breakthrough_item",PILL.toString());
        tag.put("breakthrough_ui",breakthroughUi(BreakthroughSummary.describe(state.coreRealm(),CultivationRules.CORE_MAX_LEVEL,
            enabled,coreStep,!state.schools().isEmpty(),state.coreExperienceMilli(),threshold,pill,atOfficial,coreAvailable),
            enabled&&coreStep,pill,atOfficial));
        tag.putBoolean("meditation_active",SEATED.containsKey(p.getUuid()));
        boolean crystal=enabled&&has(p,TEST_CRYSTAL);
        for(var value:schools){
            var row=(NbtCompound)value;var school=state.schools().get(row.getString("id"));
            if(school==null)continue;
            long need=school.elementalRealm()<CultivationRules.ELEMENTAL_MAX_STAGE
                ?ProgressionPlaytest.elementalThreshold(school.elementalRealm(),state.schools().size()):0;
            row.putLong("elem_xp_threshold_milli",need);
            boolean elementStep=school.elementalRealm()==1;
            boolean elementAvailable=enabled&&elementStep&&school.elementalExperienceMilli()>=need
                &&idle(state,now(p))&&crystal;
            row.putBoolean("elem_breakthrough_available",elementAvailable);
            if(enabled&&elementStep)row.putString("elem_breakthrough_item",TEST_CRYSTAL.toString());
            row.put("breakthrough_ui",breakthroughUi(BreakthroughSummary.describe(school.elementalRealm(),CultivationRules.ELEMENTAL_MAX_STAGE,
                enabled,elementStep,true,school.elementalExperienceMilli(),need,crystal,false,elementAvailable),
                enabled&&elementStep,crystal,false));
        }
    }

    private static NbtCompound breakthroughUi(BreakthroughSummary summary,boolean supported,boolean catalyst,boolean official){
        var ui=new NbtCompound();
        ui.putInt("current",summary.current());
        ui.putInt("next",summary.next());
        ui.putString("state",summary.state().name());
        if(supported){
            ui.putInt("catalyst_count",1);
            ui.putBoolean("has_catalyst",catalyst);
            ui.putBoolean("official_here",official);
        }
        return ui;
    }
}
