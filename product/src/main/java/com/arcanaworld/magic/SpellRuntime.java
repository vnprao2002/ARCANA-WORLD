package com.arcanaworld.magic;

import com.arcanaworld.equipment.ArcaneFocusContent;
import com.arcanaworld.equipment.ArcaneFocusRules;
import com.arcanaworld.progression.SchoolMastery;

import com.arcanaworld.combat.*;
import com.arcanaworld.network.*;
import com.arcanaworld.player.*;
import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;

/** Complete-catalog admission and lifecycle; actual per-ID behavior is in SpellShapes. */
public final class SpellRuntime {
    private static final Map<UUID,SpellCast> PENDING=new HashMap<>();
    private static final Map<UUID,Deque<Long>> INTENTS=new HashMap<>();
    private record LockedAim(SpellAim.Mode mode,LivingEntity unit,long beforeRegen){}
    private static final Map<SpellCast,LockedAim> LOCKED=new IdentityHashMap<>();
    private SpellRuntime(){}
    public static boolean isCasting(ServerPlayerEntity player){var c=PENDING.get(player.getUuid());return c!=null&&(c.lifecycle.phase()==CastLifecycle.Phase.STARTUP||c.lifecycle.phase()==CastLifecycle.Phase.EMITTING);}
    public static long startup(ServerPlayerEntity player,long now){var c=PENDING.get(player.getUuid());return c==null?0:Math.max(0,c.lifecycle.releaseAt()-now);}
    public static int castingSlot(ServerPlayerEntity player){
        var c=PENDING.get(player.getUuid());return c!=null&&isCasting(player)?c.spec.slot():0;
    }
    private static long now(ServerPlayerEntity player){return player.getServer().getOverworld().getTime();}
    public static void cast(ServerPlayerEntity player,CastIntentPayload intent){
        long now=now(player);var requests=INTENTS.computeIfAbsent(player.getUuid(),k->new ArrayDeque<>());
        while(!requests.isEmpty()&&requests.peekFirst()<=now-20)requests.removeFirst();
        if(requests.size()>=10){ArcanaServer.castFeedback(player,intent.slot()+1,"RATE_LIMIT");return;}requests.addLast(now);
        var aim=intent.aim();
        if(!ArcanaServer.storageAvailable(player)){
            if(!cancelForUnavailableStorage(player))ArcanaServer.castFeedback(player,intent.slot()+1,"STORAGE_ERROR");
            return;
        }
        if(!player.isAlive()||player.isSpectator()||EntityCombatStatuses.hardControlled(player)
                ||intent.slot()<0||intent.slot()>3||!SpellAim.validDirection(aim)||intent.target().isPresent()){ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_INTENT");return;}
        var state=ArcanaServer.stateOf(player);if(state.activeSchool().isEmpty()){ArcanaServer.castFeedback(player,intent.slot()+1,"LOCKED_SCHOOL");return;}
        var spec=SkillResources.fullCatalog().slot(MagicSchool.byId(state.activeSchool()),intent.slot()+1);var progress=state.schools().get(spec.school().id());
        if(progress==null||!spec.available(state.coreRealm(),progress.elementalRealm())){ArcanaServer.castFeedback(player,intent.slot()+1,"LOCKED_SKILL");return;}
        if(isCasting(player)){ArcanaServer.castFeedback(player,intent.slot()+1,"ALREADY_CASTING");return;}
        var program=SkillResources.program(spec.id());
        if((program.shape().equals("DASH")||program.shape().equals("BLINK")||program.shape().equals("SWAP"))&&EntityCombatStatuses.has(player,StatusKey.GROUNDED)){ArcanaServer.castFeedback(player,intent.slot()+1,"GROUNDED");return;}
        if(program.shape().equals("DASH")&&EntityCombatStatuses.has(player,StatusKey.ROOTED)){ArcanaServer.castFeedback(player,intent.slot()+1,"ROOTED");return;}
        if(now<state.cooldowns().getOrDefault(spec.id(),0L)){ArcanaServer.castFeedback(player,intent.slot()+1,"COOLDOWN");return;}
        // Hold one server-side item snapshot for the debit and all projectiles in this cast.
        var focus=ArcaneFocusContent.snapshot(player);
        int cost=manaCost(spec,program,progress.mastery().mastery(),focus);
        if(state.mana()<cost){ArcanaServer.castFeedback(player,intent.slot()+1,"CAST_FAILED_INSUFFICIENT_MANA");return;}
        var mode=SpellAim.mode(program.shape());
        var nativeAim=player.getRotationVec(1);
        boolean locks=mode==SpellAim.Mode.ENTITY||mode==SpellAim.Mode.POINT||mode==SpellAim.Mode.GROUND;
        if(locks&&!SpellAim.angularAgreement(nativeAim,aim)){
            ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;
        }
        var acceptedDirection=locks?aim.normalize():nativeAim;
        var pick=SpellAim.select(player,program,acceptedDirection);
        if(!pick.valid()){
            ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;
        }
        var cast=new SpellCast(player,spec,program,acceptedDirection,pick.point(),cost,spec.cooldownTicks(),now,focus);
        if(pick.entity()!=null&&!SpellCombat.valid(cast,pick.entity())){
            ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;
        }
        if(spec.school()==MagicSchool.WATER&&spec.slot()==3&&!SpellShapes.canStartWaterWave(cast)){
            ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;
        }
        if(spec.school()==MagicSchool.EARTH&&spec.slot()==3&&!TerrainSpells.canAnchor(cast)){
            ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;
        }
        var cds=new HashMap<>(state.cooldowns());cds.put(spec.id(),cast.lifecycle.readyAt());
        if(!ArcanaServer.update(player,s->s.with(s.mana()-cost,cds,s.schools(),s.lastCombatTick(),spec.manaCost()>=30?now+40:s.regenBlockedUntil()))){
            ArcanaServer.castFeedback(player,spec.slot(),"STORAGE_ERROR");
            return;
        }
        LOCKED.put(cast,new LockedAim(mode,pick.entity(),state.regenBlockedUntil()));
        PENDING.put(player.getUuid(),cast);ArcanaServer.castFeedback(player,intent.slot()+1,"CAST_STARTED");
        if(cast.lifecycle.mode()==CastLifecycle.Mode.SKYFALL)SpellVisuals.main(cast,SpellVisualPayload.TELEGRAPH,cast.point,spec.castTicks());
        else if(spec.school()==MagicSchool.FIRE&&spec.slot()!=1&&spec.castTicks()>0){
            var origin=program.shape().equals("SPHERE")?cast.point:player.getEyePos();
            SpellVisuals.main(cast,SpellVisualPayload.TELEGRAPH,origin,spec.castTicks());
        }else if(spec.school()==MagicSchool.WATER&&spec.castTicks()>0){
            // The wave gathers at the caster; the Maelstrom marks its real cylinder.
            var origin=switch(spec.slot()){
                case 2,4->cast.point;
                default->player.getEyePos().add(player.getRotationVec(1).multiply(.65)).add(0,-.22,0);
            };
            SpellVisuals.main(cast,SpellVisualPayload.TELEGRAPH,origin,spec.castTicks());
        }else if(spec.school()==MagicSchool.ICE&&spec.castTicks()>0){
            var origin=switch(spec.slot()){
                case 2->cast.point;
                case 3->cast.point;
                case 4->player.getBoundingBox().getCenter();
                default->player.getEyePos().add(player.getRotationVec(1).multiply(.61)).add(0,-.25,0);
            };
            SpellVisuals.main(cast,SpellVisualPayload.TELEGRAPH,origin,spec.castTicks());
        }
        if(spec.school()==MagicSchool.LIGHTNING&&spec.castTicks()>0&&cast.lifecycle.mode()!=CastLifecycle.Mode.SKYFALL){
            var origin=spec.slot()==2?cast.point:player.getEyePos().add(player.getRotationVec(1).multiply(.65)).add(0,-.19,0);
            SpellVisuals.main(cast,SpellVisualPayload.TELEGRAPH,origin,spec.castTicks());
        }
        if(spec.castTicks()>0&&TerrainSpells.usesTerrainArt(spec.school()))
            SpellVisuals.main(cast,SpellVisualPayload.TELEGRAPH,TerrainSpells.windupPoint(cast),spec.castTicks());
        if(spec.castTicks()>0&&AdvancedSpellPresentation.owns(cast)&&cast.lifecycle.mode()!=CastLifecycle.Mode.SKYFALL)
            AdvancedSpellPresentation.frame(cast,SpellVisualPayload.TELEGRAPH,AdvancedSpellPresentation.origin(cast,true),spec.castTicks());
        if(spec.castTicks()==0)release(cast,now);
    }
    public static void soundBarrierMitigated(LivingEntity target,net.minecraft.entity.damage.DamageSource source){
        AdvancedSpellPresentation.domeMitigated(target,source);
    }
    /** Shared by authoritative admission and the advertised HUD cost. */
    public static int manaCost(SpellSpec spec,SpellProgram program,SchoolMastery mastery,ArcaneFocusRules.CastFocus focus){
        return focus.manaCost(spec.manaCost(),mastery.manaReduction()
            +PassiveRules.spatialManaReduction(spec.school(),teleportsCaster(program)));
    }
    public static boolean teleportsCaster(SpellProgram program){
        return program.shape().equals("SWAP")||program.shape().equals("BLINK");
    }
    private static void release(SpellCast c,long now){
        if(!c.lifecycle.release(now))return;
        var lock=LOCKED.remove(c);
        if(lock==null)throw new IllegalStateException("Missing authoritative aim");
        c.origin=c.program.shape().equals("BOX")?c.owner.getBoundingBox().getCenter():c.owner.getEyePos();
        // Locked placement includes the heading, so rotating during windup cannot turn the previewed rectangle.
        if(lock.mode()!=SpellAim.Mode.POINT&&lock.mode()!=SpellAim.Mode.GROUND&&lock.mode()!=SpellAim.Mode.ENTITY)
            c.direction=c.owner.getRotationVec(1).normalize();
        if(c.program.shape().equals("BOX")||c.program.shape().equals("CONE")||c.program.shape().equals("SELF_CONE"))
            c.direction=SpellAim.horizontal(c.owner,c.direction);
        if(lock.mode()==SpellAim.Mode.POINT||lock.mode()==SpellAim.Mode.GROUND){
            if(!SpellAim.lockedPointValid(c.owner,c.program,c.point)){blocked(c,lock);return;}
        }else if(lock.mode()==SpellAim.Mode.ENTITY){
            var unit=lock.unit();
            if(!SpellAim.entityPlacement(c.owner,c.program,unit)||!SpellCombat.valid(c,unit)){blocked(c,lock);return;}
            c.point=unit.getBoundingBox().getCenter();
            var bearing=c.point.subtract(c.origin);
            if(SpellAim.validDirection(bearing))c.direction=bearing.normalize();
        }else if(lock.mode()==SpellAim.Mode.WALL){
            var after=SpellAim.select(c.owner,c.program,c.direction);
            if(!after.valid()){blocked(c,lock);return;}
            c.point=after.point();
        }
        if((c.spec.school()==MagicSchool.WATER&&c.spec.slot()==3&&!SpellShapes.canStartWaterWave(c))
            ||(c.spec.school()==MagicSchool.EARTH&&c.spec.slot()==3&&!TerrainSpells.canAnchor(c))){blocked(c,lock);return;}
        if(c.spec.school()==MagicSchool.FIRE&&c.spec.slot()==1)c.owner.swingHand(net.minecraft.util.Hand.MAIN_HAND,true);
        boolean executed=SpellShapes.execute(c,lock.unit());
        if(!ArcanaServer.storageAvailable(c.owner)){cancelForUnavailableStorage(c.owner);return;}
        if(!executed){blocked(c,lock);return;}
        if(c.lifecycle.mode()!=CastLifecycle.Mode.SEQUENTIAL)c.lifecycle.finishEmission();
        ArcanaServer.castFeedback(c.owner,c.spec.slot(),"CAST_RELEASED");
    }

    // No release and no world effect: cancel this cast's reservation, but keep normal interruption/miss policies.
    private static void blocked(SpellCast c,LockedAim lock){
        if(!ArcanaServer.update(c.owner,s->{
            if(s.cooldowns().getOrDefault(c.spec.id(),0L)!=c.lifecycle.readyAt())return s;
            var cds=new HashMap<>(s.cooldowns());cds.remove(c.spec.id());
            long regen=restoreAimRegen(c.spec.manaCost(),c.start,s.regenBlockedUntil(),lock.beforeRegen());
            return s.with(Math.min(PlayerArcana.maximumMana(s.coreRealm()),s.mana()+c.paidMana),cds,s.schools(),s.lastCombatTick(),regen);
        })){cancelForUnavailableStorage(c.owner);return;}
        c.lifecycle.finishEmission();
        SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);
        ArcanaServer.castFeedback(c.owner,c.spec.slot(),"INVALID_TARGET");
    }
    static long restoreAimRegen(int catalogCost,long started,long current,long previous){
        return catalogCost>=30&&current==started+40?previous:current;
    }

    /** Close a paid reservation's ephemeral lifecycle, without attempting to rewrite durable state. */
    public static boolean cancelForUnavailableStorage(ServerPlayerEntity player){
        if(ArcanaServer.storageAvailable(player))return false;
        var cast=PENDING.remove(player.getUuid());
        int yinSlot=com.arcanaworld.magic.yinyang.YinYangRuntime.discardForUnavailableStorage(player);
        if(cast==null&&yinSlot==0)return false;
        if(cast!=null){
            LOCKED.remove(cast);
            cast.lifecycle.interrupt(CastLifecycle.Cause.STORAGE_UNAVAILABLE,now(player));
            SpellVisuals.main(cast,SpellVisualPayload.END,cast.point,0);
        }
        ArcanaServer.castFeedback(player,cast==null?yinSlot:cast.spec.slot(),"STORAGE_ERROR");
        ArcanaServer.syncProgression(player);
        return true;
    }

    public static boolean interrupt(LivingEntity actor,CastLifecycle.Cause cause){
        if(!(actor instanceof ServerPlayerEntity player))return false;
        if(!ArcanaServer.storageAvailable(player))return cancelForUnavailableStorage(player);
        var c=PENDING.get(player.getUuid());if(c==null)return com.arcanaworld.magic.yinyang.YinYangRuntime.interrupt(player);
        var outcome=c.lifecycle.interrupt(cause,now(player));
        if(outcome.cancelled()){
            LOCKED.remove(c);
            boolean saved=ArcanaServer.update(player,s->{var cds=new HashMap<>(s.cooldowns());cds.put(c.spec.id(),outcome.cooldownEnd());
                return s.with(Math.min(PlayerArcana.maximumMana(s.coreRealm()),s.mana()+outcome.manaRefund()),cds,s.schools(),s.lastCombatTick(),s.regenBlockedUntil());});
            if(!saved)return cancelForUnavailableStorage(player);
            SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);PENDING.remove(player.getUuid());ArcanaServer.castFeedback(player,c.spec.slot(),"INTERRUPTED");
        }
        return outcome.cancelled();
    }
    public static Vec3d targetPoint(ServerPlayerEntity player,double range){
        return sightPoint(player,range);
    }
    public static Vec3d sightPoint(net.minecraft.entity.player.PlayerEntity player,double range){
        return SpellAim.blockSight(player,player.getEyePos(),player.getRotationVec(1),range);
    }
    public static void register(){
        PayloadTypeRegistry.playS2C().register(SpellVisualPayload.ID,SpellVisualPayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            long time=server.getOverworld().getTime();for(var c:new ArrayList<>(PENDING.values())){
                if(!ArcanaServer.storageAvailable(c.owner)){cancelForUnavailableStorage(c.owner);continue;}
                if(!c.ownerPresent()){interrupt(c.owner,!c.owner.isAlive()?CastLifecycle.Cause.DEATH:CastLifecycle.Cause.DIMENSION);continue;}
                if(EntityCombatStatuses.hardControlled(c.owner)){interrupt(c.owner,CastLifecycle.Cause.HARD_CC);continue;}
                if(c.lifecycle.phase()==CastLifecycle.Phase.STARTUP&&time>=c.lifecycle.releaseAt())release(c,time);
                if(c.lifecycle.phase()==CastLifecycle.Phase.COMPLETE||c.lifecycle.phase()==CastLifecycle.Phase.CANCELLED)PENDING.remove(c.owner.getUuid());
            }
            SpellTasks.tick();SpellFields.nativeProjectiles();SpellAilments.tick();SpellLinks.tick();
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{interrupt(entity,CastLifecycle.Cause.DEATH);if(entity instanceof ServerPlayerEntity p)SpellTasks.cleanup(p.getUuid());});
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->{interrupt(handler.player,CastLifecycle.Cause.DISCONNECT);SpellTasks.cleanup(handler.player.getUuid());INTENTS.remove(handler.player.getUuid());TemporaryConstructs.restoreOwner(handler.player.getUuid());});
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player,origin,destination)->{interrupt(player,CastLifecycle.Cause.DIMENSION);SpellTasks.cleanup(player.getUuid());TemporaryConstructs.restoreOwner(player.getUuid());});
        ServerLifecycleEvents.SERVER_STOPPING.register(server->{SpellTasks.stop();TemporaryConstructs.restoreLoaded();});
        ServerLifecycleEvents.SERVER_STOPPED.register(server->{PENDING.clear();LOCKED.clear();INTENTS.clear();SpellFields.clear();SpellLinks.clear();SpellAilments.clear();AdvancedSpellPresentation.clear();});
        TemporaryConstructs.register();
        SpellLinks.register();
    }
}
