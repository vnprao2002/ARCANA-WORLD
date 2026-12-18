package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import com.arcanaworld.equipment.ArcaneFocusContent;
import com.arcanaworld.equipment.ArcaneFocusRules;
import com.arcanaworld.network.*;
import com.arcanaworld.player.*;
import com.arcanaworld.progression.SchoolMastery;
import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;

/** Complete-catalog admission and lifecycle; actual per-ID behavior is in SpellShapes. */
public final class SpellRuntime {
    private static final Map<UUID,SpellCast> PENDING=new HashMap<>();
    private static final Map<UUID,Deque<Long>> INTENTS=new HashMap<>();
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
        if(!ArcanaServer.storageAvailable(player)||!player.isAlive()||player.isSpectator()||EntityCombatStatuses.hardControlled(player)
                ||intent.slot()<0||intent.slot()>3||!Double.isFinite(aim.lengthSquared())||aim.lengthSquared()==0){ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_INTENT");return;}
        var state=ArcanaServer.stateOf(player);if(state.activeSchool().isEmpty()){ArcanaServer.castFeedback(player,intent.slot()+1,"LOCKED_SCHOOL");return;}
        var spec=SkillResources.fullCatalog().slot(MagicSchool.byId(state.activeSchool()),intent.slot()+1);var progress=state.schools().get(spec.school().id());
        if(progress==null||!spec.available(state.coreRealm(),progress.elementalRealm())){ArcanaServer.castFeedback(player,intent.slot()+1,"LOCKED_SKILL");return;}
        if(isCasting(player)){ArcanaServer.castFeedback(player,intent.slot()+1,"ALREADY_CASTING");return;}
        var program=SkillResources.program(spec.id());
        if((program.shape().equals("DASH")||program.shape().equals("BLINK")||program.shape().equals("SWAP"))&&EntityCombatStatuses.has(player,StatusKey.GROUNDED)){ArcanaServer.castFeedback(player,intent.slot()+1,"GROUNDED");return;}
        if(program.shape().equals("DASH")&&EntityCombatStatuses.has(player,StatusKey.ROOTED)){ArcanaServer.castFeedback(player,intent.slot()+1,"ROOTED");return;}
        if(now<state.cooldowns().getOrDefault(spec.id(),0L)){ArcanaServer.castFeedback(player,intent.slot()+1,"COOLDOWN");return;}
        // Hold a single item snapshot across debit, timed release, and all of this cast's projectiles.
        var focus=ArcaneFocusContent.snapshot(player);
        int cost=manaCost(spec,program,progress.mastery().mastery(),focus);
        if(state.mana()<cost){ArcanaServer.castFeedback(player,intent.slot()+1,"CAST_FAILED_INSUFFICIENT_MANA");return;}
        Vec3d point;
        if(intent.target().isPresent()){
            var target=intent.target().get();if(!player.getServerWorld().isChunkLoaded(target)||player.squaredDistanceTo(Vec3d.ofCenter(target))>Math.pow(program.value("range")+1.5,2)){ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;}
            point=Vec3d.ofCenter(target);
        }else point=targetPoint(player,program.value("range"));
        var cast=new SpellCast(player,spec,program,aim,point,cost,spec.cooldownTicks(),now,focus);
        if(program.id().equals("arcanaworld:fire_meteor_cataclysm")||spec.school()==MagicSchool.LIGHTNING&&(spec.slot()==2||spec.slot()==4)
                ||spec.school()==MagicSchool.WIND&&spec.slot()==4)
            cast.point=SpellShapes.ground(cast,point);
        if(spec.school()==MagicSchool.WATER&&spec.slot()==3&&!SpellShapes.canStartWaterWave(cast)){
            ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;
        }
        if(spec.school()==MagicSchool.EARTH&&spec.slot()==3&&!TerrainSpells.canAnchor(cast)){
            ArcanaServer.castFeedback(player,intent.slot()+1,"INVALID_TARGET");return;
        }
        var cds=new HashMap<>(state.cooldowns());cds.put(spec.id(),cast.lifecycle.readyAt());
        if(!ArcanaServer.update(player,s->s.with(s.mana()-cost,cds,s.schools(),s.lastCombatTick(),spec.manaCost()>=30?now+40:s.regenBlockedUntil())))return;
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
                case 2->SpellShapes.ground(cast,player.getPos().add(net.minecraft.util.math.Vec3d.fromPolar(0,player.getYaw()).multiply(program.value("range"))));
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
        c.origin=c.program.shape().equals("BOX")?c.owner.getBoundingBox().getCenter():c.owner.getEyePos();c.direction=c.owner.getRotationVec(1).normalize();
        if(c.program.shape().equals("BOX"))c.direction=Vec3d.fromPolar(0,c.owner.getYaw());
        if(c.owner.squaredDistanceTo(c.point)>Math.pow(c.program.value("range")+1.5,2)&&!c.program.shape().startsWith("SELF")){
            c.lifecycle.finishEmission();SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);
            ArcanaServer.castFeedback(c.owner,c.spec.slot(),"INVALID_TARGET");return;
        }
        if(c.spec.school()==MagicSchool.FIRE&&c.spec.slot()==1)c.owner.swingHand(net.minecraft.util.Hand.MAIN_HAND,true);
        SpellShapes.execute(c);if(c.lifecycle.mode()!=CastLifecycle.Mode.SEQUENTIAL)c.lifecycle.finishEmission();
        ArcanaServer.castFeedback(c.owner,c.spec.slot(),"CAST_RELEASED");
    }
    public static boolean interrupt(LivingEntity actor,CastLifecycle.Cause cause){
        if(!(actor instanceof ServerPlayerEntity player))return false;var c=PENDING.get(player.getUuid());if(c==null)return false;
        var outcome=c.lifecycle.interrupt(cause,now(player));
        if(outcome.cancelled()){
            ArcanaServer.update(player,s->{var cds=new HashMap<>(s.cooldowns());cds.put(c.spec.id(),outcome.cooldownEnd());
                return s.with(Math.min(PlayerArcana.maximumMana(s.coreRealm()),s.mana()+outcome.manaRefund()),cds,s.schools(),s.lastCombatTick(),s.regenBlockedUntil());});
            SpellVisuals.main(c,SpellVisualPayload.END,c.point,0);PENDING.remove(player.getUuid());ArcanaServer.castFeedback(player,c.spec.slot(),"INTERRUPTED");
        }
        return outcome.cancelled();
    }
    public static Vec3d targetPoint(ServerPlayerEntity player,double range){
        var world=player.getServerWorld();var start=player.getEyePos();var direction=player.getRotationVec(1);double loaded=0;
        for(double d=0;d<=range;d+=.5){if(!world.isChunkLoaded(BlockPos.ofFloored(start.add(direction.multiply(d)))))break;loaded=d;}
        var end=start.add(direction.multiply(loaded));var block=world.raycast(new RaycastContext(start,end,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,player));
        if(block.getType()!=HitResult.Type.MISS)end=block.getPos();final Vec3d endpoint=end;
        return world.getEntitiesByClass(LivingEntity.class,new Box(start,end).expand(.2),e->e!=player&&e.isAlive()&&!e.isSpectator())
            .stream().map(e->e.getBoundingBox().expand(.2).raycast(start,endpoint)).flatMap(Optional::stream)
            .min(Comparator.comparingDouble(start::squaredDistanceTo)).orElse(end);
    }
    public static void register(){
        PayloadTypeRegistry.playS2C().register(SpellVisualPayload.ID,SpellVisualPayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            long time=server.getOverworld().getTime();for(var c:new ArrayList<>(PENDING.values())){
                if(!c.ownerPresent()){interrupt(c.owner,!c.owner.isAlive()?CastLifecycle.Cause.DEATH:CastLifecycle.Cause.DIMENSION);continue;}
                if(!ArcanaServer.storageAvailable(c.owner)){PENDING.remove(c.owner.getUuid());continue;}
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
        ServerLifecycleEvents.SERVER_STOPPED.register(server->{PENDING.clear();INTENTS.clear();SpellFields.clear();SpellLinks.clear();SpellAilments.clear();AdvancedSpellPresentation.clear();});
        TemporaryConstructs.register();
        SpellLinks.register();
    }
}
