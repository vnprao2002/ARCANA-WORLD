package com.arcanaworld.magic.yinyang;

import com.arcanaworld.combat.*;
import com.arcanaworld.magic.*;
import com.arcanaworld.network.YinYangCastPayload;
import com.arcanaworld.player.ArcanaServer;
import com.arcanaworld.player.PlayerArcana;
import java.util.*;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.nbt.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;

import static com.arcanaworld.magic.yinyang.YinYangRules.*;

/** Opt-in supplemental school. All damage, targeting, clocks and form selection are server-owned. */
public final class YinYangRuntime {
    private record Cast(UUID id,ServerPlayerEntity player,ServerWorld world,Commitment plan,Vec3d point,Vec3d aim,Vec3d flat,
                        long revision,long oldDeadline,long oldRegen){}
    private static final class Zone{
        final Cast cast;
        final long started;
        final FieldAdmission<UUID> veilRecipients;
        Map<UUID,LivingEntity> leased=Map.of();
        Zone(Cast cast,long now){
            this.cast=cast;this.started=now;
            this.veilRecipients=cast.plan.spec().shape()==Shape.PATCH?new FieldAdmission<>(cast.plan.spec().cap()):null;
        }
        void remove(){leased.values().forEach(e->CombatConditions.removeFromCast(e,cast.id,CombatConditions.Kind.SLOW));leased=Map.of();}
    }
    private static final Map<UUID,Cast> PENDING=new HashMap<>();
    private static final List<Zone> ZONES=new ArrayList<>();
    private static final Map<UUID,Deque<Long>> REQUESTS=new HashMap<>();
    private static final Identifier DAMAGE=Identifier.of("arcanaworld","yin_yang_magic");
    private YinYangRuntime(){}
    public static boolean enabled(){return Boolean.getBoolean("arcanaworld.developmentFixtures")&&Boolean.getBoolean("arcanaworld.yinYangTest");}
    private static long now(ServerPlayerEntity p){return p.getServer().getOverworld().getTime();}
    public static int slot(ServerPlayerEntity p){var c=PENDING.get(p.getUuid());return c==null?0:c.plan.spec().slot();}
    public static long startup(ServerPlayerEntity p,long now){var c=PENDING.get(p.getUuid());return c==null?0:Math.max(0,c.plan.releaseAt()-now);}
    private static YinYangProfile profile(PlayerArcana state){return enabled()&&state.fixture()?state.magic().yinYang():null;}
    public static boolean active(PlayerArcana state){return profile(state)!=null;}
    private static Context context(ServerPlayerEntity p){
        return new Context(true,p.isAlive(),p.isSpectator(),ArcanaServer.isCasting(p),EntityCombatStatuses.hardControlled(p));
    }
    private static boolean admitRequest(ServerPlayerEntity p,long tick){
        var queue=REQUESTS.computeIfAbsent(p.getUuid(),k->new ArrayDeque<>());
        while(!queue.isEmpty()&&queue.peekFirst()<=tick-20)queue.removeFirst();
        if(queue.size()>=8)return false;
        queue.addLast(tick);return true;
    }
    public static void register(){
        PayloadTypeRegistry.playC2S().register(YinYangCastPayload.ID,YinYangCastPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(YinYangCastPayload.ID,(p,ctx)->ctx.server().execute(()->cast(ctx.player(),p)));
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(!enabled())return;
            long tick=server.getOverworld().getTime();
            for(var c:List.copyOf(PENDING.values())){
                if(!ArcanaServer.storageAvailable(c.player)){
                    SpellRuntime.cancelForUnavailableStorage(c.player);
                    continue;
                }
                if(!present(c)){clear(c.player);continue;}
                if(EntityCombatStatuses.hardControlled(c.player)){interrupt(c.player);continue;}
                if(tick>=c.plan.releaseAt()){PENDING.remove(c.player.getUuid());release(c,tick);}
                else if((tick-c.plan.startedAt())%4==0)glimmer(c);
            }
            for(var z:List.copyOf(ZONES)){
                if(!present(z.cast)||!zone(z,tick)){z.remove();ZONES.remove(z);}
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((h,s)->{clear(h.player);REQUESTS.remove(h.player.getUuid());});
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((p,a,b)->clear(p));
        ServerLifecycleEvents.SERVER_STOPPING.register(s->{PENDING.clear();ZONES.forEach(Zone::remove);ZONES.clear();REQUESTS.clear();});
    }
    public static void clear(ServerPlayerEntity p){
        PENDING.remove(p.getUuid());
        clearZones(p.getUuid());
    }
    public static int discardForUnavailableStorage(ServerPlayerEntity p){
        var cast=PENDING.remove(p.getUuid());
        clearZones(p.getUuid());
        return cast==null?0:cast.plan.spec().slot();
    }
    private static void clearZones(UUID owner){
        ZONES.removeIf(z->{if(!z.cast.player.getUuid().equals(owner))return false;z.remove();return true;});
    }
    public static boolean interrupt(ServerPlayerEntity p){
        if(PENDING.remove(p.getUuid())==null)return false;
        ArcanaServer.castFeedback(p,0,"INTERRUPTED");return true;
    }
    private static boolean present(Cast c){
        return c.player.isAlive()&&c.player.getServerWorld()==c.world&&c.world.getServer().getPlayerManager().getPlayer(c.player.getUuid())==c.player
            &&ArcanaServer.storageAvailable(c.player)&&active(ArcanaServer.stateOf(c.player));
    }
    public static void toggle(ServerPlayerEntity p){
        var state=ArcanaServer.stateOf(p);var profile=profile(state);
        if(profile==null||!ArcanaServer.storageAvailable(p))return;
        var shift=YinYangRules.toggle(profile.state(),context(p),now(p));
        if(!shift.accepted()){ArcanaServer.castFeedback(p,0,denial(shift.denial()));return;}
        if(ArcanaServer.update(p,s->s.withMagic(s.magic().withYinYang(profile.shift(shift.state()))))){
            var w=p.getServerWorld();
            w.playSound(null,p.getBlockPos(),SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,SoundCategory.PLAYERS,.65f,
                shift.state().form()==Form.YIN?.8f:1.22f);
            puff(w,p.getPos().add(0,.7,0),shift.state().form(),6);
            ArcanaServer.syncProgression(p);
        }
    }
    private static void cast(ServerPlayerEntity p,YinYangCastPayload packet){
        if(!enabled()||p.getServer().getPlayerManager().getPlayer(p.getUuid())!=p||!ArcanaServer.storageAvailable(p))return;
        var state=ArcanaServer.stateOf(p);var pr=profile(state);long tick=now(p);
        if(pr==null||!admitRequest(p,tick))return;
        int slot=packet.slot();
        if(slot<1||slot>4||!SpellAim.validDirection(packet.aim()))return;
        if(!pr.accepts(packet.revision())){ArcanaServer.castFeedback(p,slot,"INVALID_INTENT");return;}
        var spec=skill(pr.state().form(),slot);
        var aim=packet.aim().normalize();
        if(!SpellAim.angularAgreement(p.getRotationVec(1),aim)){ArcanaServer.castFeedback(p,slot,"INVALID_TARGET");return;}
        var placement=YinYangAim.placed(spec)?SpellAim.select(p,YinYangAim.program(spec),aim):null;
        boolean allowed=(placement==null||placement.valid()&&YinYangAim.zoneAvailable(p.getServerWorld(),placement.point(),spec))&&(!mobility(spec)||canMove(p));
        var next=admit(pr.state(),context(p),spec.form(),slot,tick,state.coreRealm(),4,allowed,state.mana(),spec.mana());
        if(!next.accepted()){ArcanaServer.castFeedback(p,slot,denial(next.denial()));return;}
        // Vertical aim has no horizontal heading; sample the server yaw once for this cast.
        var flat=SpellAim.horizontal(p,aim);
        com.arcanaworld.progression.CultivationRuntime.cancelMeditation(p);
        if(!ArcanaServer.update(p,s->s.with(s.mana()-spec.mana(),s.cooldowns(),s.schools(),s.lastCombatTick(),
                Math.max(s.regenBlockedUntil(),tick+40)).withMagic(s.magic().withYinYang(pr.cast(next.state())))))return;
        var c=new Cast(UUID.randomUUID(),p,p.getServerWorld(),next.commitment(),placement==null?null:placement.point(),aim,flat,pr.revision(),
                pr.state().slotReadyAt(slot),state.regenBlockedUntil());
        PENDING.put(p.getUuid(),c);glimmer(c);
        ArcanaServer.castFeedback(p,slot,"CAST_STARTED");ArcanaServer.syncProgression(p);
    }
    private static String denial(Denial d){
        return switch(d){case NO_MANA->"CAST_FAILED_INSUFFICIENT_MANA";case COOLDOWN->"COOLDOWN";case BUSY->"ALREADY_CASTING";
            case LOCKED->"LOCKED_SKILL";case INVALID_TARGET->"INVALID_TARGET";default->"INVALID_INTENT";};
    }
    private static boolean mobility(Skill s){return s.shape()==Shape.RETREAT||s.shape()==Shape.ADVANCE;}
    private static boolean canMove(ServerPlayerEntity p){
        return p.isOnGround()&&!p.hasVehicle()&&!p.hasPassengers()&&!p.isFallFlying()
            &&!EntityCombatStatuses.has(p,StatusKey.ROOTED)&&!EntityCombatStatuses.has(p,StatusKey.GROUNDED);
    }
    private static void release(Cast c,long tick){
        var s=c.plan.spec();var p=c.player;
        if((c.point!=null&&(!SpellAim.lockedPointValid(p,YinYangAim.program(s),c.point)||!YinYangAim.zoneAvailable(c.world,c.point,s)))||mobility(s)&&!canMove(p)){
            refund(c);return;
        }
        var flat=c.flat;
        switch(s.shape()){
            case RAY,CLEAVE -> lineHit(c,s.shape()==Shape.RAY?c.aim:flat);
            case PATCH,WELL -> {ZONES.add(new Zone(c,tick));outline(c);}
            case RETREAT,ADVANCE -> {if(!dash(c,s.shape()==Shape.RETREAT?flat.negate():flat)){refund(c);return;}}
            case CONE,BURST_CONE -> cone(c,flat);
        }
        if(!ArcanaServer.storageAvailable(p)){
            discardForUnavailableStorage(p);
            ArcanaServer.castFeedback(p,s.slot(),"STORAGE_ERROR");ArcanaServer.syncProgression(p);
            return;
        }
        c.world.playSound(null,p.getBlockPos(),s.form()==Form.YIN?SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK:SoundEvents.ENTITY_BLAZE_SHOOT,
            SoundCategory.PLAYERS,.7f,s.ultimate()?.75f:1.13f);
        ArcanaServer.castFeedback(p,s.slot(),"CAST_RELEASED");ArcanaServer.syncProgression(p);
    }
    private static void refund(Cast c){
        var p=c.player;
        boolean saved=ArcanaServer.update(p,state->{
            var q=profile(state);
            if(q==null||!q.accepts(c.revision)||q.state().slotReadyAt(c.plan.spec().slot())!=c.plan.readyAt())return state;
            long regen=state.regenBlockedUntil()==c.plan.startedAt()+40?c.oldRegen:state.regenBlockedUntil();
            return state.with(Math.min(PlayerArcana.maximumMana(state.coreRealm()),state.mana()+c.plan.manaCost()),state.cooldowns(),
                state.schools(),state.lastCombatTick(),regen).withMagic(state.magic().withYinYang(q.restoreSlot(c.plan.spec().slot(),c.plan.readyAt(),c.oldDeadline)));
        });
        ArcanaServer.castFeedback(p,c.plan.spec().slot(),saved?"INVALID_TARGET":"STORAGE_ERROR");ArcanaServer.syncProgression(p);
    }
    private static boolean eligible(Cast c,LivingEntity e){
        var p=c.player;
        if(e==p||!e.isAlive()||e.isSpectator()||e.isInvulnerable()||e.isTeammate(p)||e.getWorld()!=c.world||!NoncombatServiceNpc.canTarget(e))return false;
        if(e instanceof TameableEntity pet&&p.getUuid().equals(pet.getOwnerUuid()))return false;
        if(e instanceof com.arcanaworld.entities.CausticSpiderEntity spider&&spider.trainingOwner()!=null)return false;
        return !(e instanceof ServerPlayerEntity other)||p.shouldDamagePlayer(other);
    }
    private static boolean hit(Cast c,LivingEntity e){
        if(!eligible(c,e))return false;
        var type=c.world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(net.minecraft.registry.RegistryKey.of(RegistryKeys.DAMAGE_TYPE,DAMAGE));
        var source=new OwnedMagicDamage(type,c.player,c.player.getUuid());
        float before=e.getHealth();
        boolean done=e.damage(source,(float)(c.plan.spec().damage()*(e instanceof ServerPlayerEntity?.65:1)));
        if(done)puff(c.world,e.getBoundingBox().getCenter(),c.plan.spec().form(),5);
        return done&&e.getHealth()<before;
    }
    private static void lineHit(Cast c,Vec3d look){
        var spec=c.plan.spec();var from=c.player.getEyePos().add(0,spec.shape()==Shape.CLEAVE?-.39:0,0);
        var to=SpellAim.blockSight(c.player,from,look,spec.range());double r=spec.width()*.5;
        var targets=c.world.getEntitiesByClass(LivingEntity.class,new Box(from,to).expand(r),e->eligible(c,e)&&c.player.canSee(e));
        SkillTargets.firstRayContact(targets,e->{
            var bounds=e.getBoundingBox().expand(r);
            return (bounds.contains(from)?Optional.of(from):bounds.raycast(from,to)).map(from::squaredDistanceTo);
        },LivingEntity::getUuid)
            .ifPresent(e->{if(hit(c,e)&&spec.shape()==Shape.RAY)
                CombatConditions.apply(e,c.id,CombatConditions.Kind.SLOW,.20,16);});
        trail(c,from,to,spec.shape()==Shape.RAY?17:24);
    }
    private static void cone(Cast c,Vec3d f){
        var s=c.plan.spec();var from=c.player.getBoundingBox().getCenter();
        for(var e:SkillTargets.cone(c.world,from,f,s.range(),s.angle(),2.5,s.cap(),t->eligible(c,t)&&c.player.canSee(t))){
            if(hit(c,e)&&s.shape()==Shape.CONE&&!(e instanceof BossControlTarget)){
                var aim=e.getPos().subtract(c.player.getPos()).multiply(1,0,1).normalize();
                nudge(c.world,e,aim,1.2);
            }
        }
        int n=s.ultimate()?6:4;
        for(int ray=0;ray<=n;ray++){
            double a=Math.toRadians(s.angle()*(ray/(double)n-.5));
            var axis=f.rotateY((float)a);
            trail(c,from,SpellAim.blockSight(c.player,from,axis,s.range()),s.ultimate()?6:4);
        }
    }
    private static void nudge(ServerWorld world,LivingEntity e,Vec3d axis,double limit){
        if(axis.horizontalLengthSquared()<1e-6)return;
        double remaining=limit;
        for(int i=0;i<4&&remaining>.001;i++){
            var step=axis.multiply(Math.min(.3,remaining));
            if(!loaded(world,e.getBoundingBox().offset(step)))break;
            var old=e.getPos();
            e.move(MovementType.SELF,step);
            double actual=e.getPos().subtract(old).dotProduct(axis);
            if(actual<.001)break;
            remaining-=actual;e.velocityModified=true;
        }
    }
    private static boolean dash(Cast c,Vec3d f){
        var p=c.player;var from=p.getPos();var s=c.plan.spec();var hits=new LinkedHashSet<LivingEntity>();
        for(int i=0;i<(int)Math.ceil(s.range()/.25);i++){
            var step=f.multiply(Math.min(.25,s.range()-i*.25));var old=p.getPos();
            var box=p.getBoundingBox().offset(step);
            if(!loaded(c.world,box)||!c.world.isSpaceEmpty(p,box))break;
            // Do not cross a ledge into open air or turn a movement skill into a teleport.
            if(!c.world.getBlockCollisions(p,box.offset(0,-.31,0)).iterator().hasNext())break;
            p.move(MovementType.SELF,step);
            var travel=p.getPos().subtract(old);if(travel.dotProduct(f)<.015)break;
            if(s.shape()==Shape.ADVANCE&&hits.size()<s.cap()){
                var rear=old.add(0,p.getHeight()*.5,0);
                var shape=new OrientedBox(rear.x,rear.y,rear.z,f.x,f.z,s.width(),2.5,travel.length());
                hits.addAll(SkillTargets.oriented(c.world,shape,s.cap()-hits.size(),e->eligible(c,e)&&!hits.contains(e)&&p.canSee(e)));
            }
        }
        var to=p.getPos();
        if(from.squaredDistanceTo(to)<.0001)return false;
        p.velocityModified=true;
        trail(c,from.add(0,.38,0),to.add(0,.38,0),19);
        hits.forEach(e->hit(c,e));return true;
    }
    private static boolean loaded(ServerWorld w,Box b){
        for(double x:new double[]{b.minX,b.maxX})for(double z:new double[]{b.minZ,b.maxZ}){
            var bottom=BlockPos.ofFloored(x,b.minY,z);
            if(!w.isChunkLoaded(bottom)||!w.getWorldBorder().contains(bottom)||!w.isInBuildLimit(bottom)
                ||!w.isInBuildLimit(BlockPos.ofFloored(x,b.maxY,z)))return false;
        }
        return true;
    }
    private static boolean zone(Zone z,long tick){
        var c=z.cast;var s=c.plan.spec();boolean well=s.shape()==Shape.WELL;
        long age=tick-z.started;int lifetime=well?30:40;
        if(age>lifetime||!YinYangAim.zoneAvailable(c.world,c.point,s))return false;
        Predicate<LivingEntity> allowed=e->eligible(c,e)&&clearFrom(c,e);
        List<LivingEntity> targets;
        if(well)targets=SkillTargets.cylinder(c.world,c.point,wellRadius(s),2.5,s.cap(),allowed);
        else{
            var f=c.flat;var rear=c.point.subtract(f.multiply(1.5)).add(0,1.25,0);
            var shape=new OrientedBox(rear.x,rear.y,rear.z,f.x,f.z,s.width(),2.5,3);
            // Exclude new candidates before the sorted scan cap when every lifetime slot is reserved.
            targets=SkillTargets.oriented(c.world,shape,s.cap(),allowed.and(e->z.veilRecipients.canConsider(e.getUuid())));
        }
        if(age>=lifetime){
            if(well){targets.forEach(e->hit(c,e));outline(c);puff(c.world,c.point.add(0,.38,0),Form.YIN,12);}
            return false;
        }
        var inside=new HashMap<UUID,LivingEntity>();
        for(var e:targets){
            if(!well){
                var entry=z.veilRecipients.enter(e.getUuid());
                if(entry==FieldAdmission.Entry.REJECTED)continue;
                if(entry==FieldAdmission.Entry.FIRST)hit(c,e);
            }
            inside.put(e.getUuid(),e);
            if(!(e instanceof BossControlTarget)){
                CombatConditions.apply(e,c.id,CombatConditions.Kind.SLOW,well?.20:.15,2);
                if(well){
                    var delta=c.point.subtract(e.getPos()).multiply(1,0,1);
                    if(delta.horizontalLengthSquared()>.08){
                        e.move(MovementType.SELF,delta.normalize().multiply(.09));e.velocityModified=true;
                    }
                }
            }
        }
        z.leased.forEach((id,e)->{if(!inside.containsKey(id))CombatConditions.removeFromCast(e,c.id,CombatConditions.Kind.SLOW);});
        z.leased=inside;
        if(age%7==0)outline(c);
        return true;
    }
    private static boolean clearFrom(Cast c,LivingEntity e){
        var start=c.point.add(0,.28,0);var target=e.getBoundingBox().getCenter();var d=target.subtract(start);
        return d.lengthSquared()<.02||SpellAim.blockSight(c.player,start,d,d.length()).squaredDistanceTo(target)<.025;
    }
    private static void glimmer(Cast c){
        var f=c.flat;var side=new Vec3d(-f.z,0,f.x);
        var at=c.player.getEyePos().add(f.multiply(.55)).add(side.multiply(.28)).add(0,-.32,0);
        puff(c.world,at,c.plan.spec().form(),2);
        if(c.point!=null)outline(c);
        else if(c.plan.spec().shape()==Shape.BURST_CONE){
            var s=c.plan.spec();var from=c.player.getBoundingBox().getCenter().add(0,-.55,0);
            for(int i:new int[]{-1,1}){
                var axis=f.rotateY((float)Math.toRadians(i*s.angle()/2));
                trail(c,from,SpellAim.blockSight(c.player,from,axis,s.range()),6);
            }
        }
    }
    private static double wellRadius(Skill s){return s.width()/2;}
    private static void outline(Cast c){
        var s=c.plan.spec();var center=c.point.add(0,.12,0);
        if(s.shape()==Shape.WELL){
            // Keep the hazard edge at the same radius as target selection through the final pulse.
            double radius=wellRadius(s);
            for(int i=0;i<20;i++){
                double a=i*Math.TAU/20;var at=center.add(Math.cos(a)*radius,0,Math.sin(a)*radius);
                mark(c,at);
            }
        }else{
            var f=c.flat;var side=new Vec3d(-f.z,0,f.x).multiply(s.width()/2);
            for(int i:new int[]{-1,1}){
                var edge=center.add(side.multiply(i));trail(c,edge.add(f.multiply(-1.5)),edge.add(f.multiply(1.5)),7);
            }
            for(int i:new int[]{-1,1}){
                var edge=center.add(f.multiply(i*1.5));trail(c,edge.subtract(side),edge.add(side),7);
            }
        }
    }
    private static void trail(Cast c,Vec3d a,Vec3d b,int n){for(int i=0;i<=n;i++)mark(c,a.lerp(b,i/(double)n));}
    private static void mark(Cast c,Vec3d v){
        if(c.world.isChunkLoaded(BlockPos.ofFloored(v)))c.world.spawnParticles(c.plan.spec().form()==Form.YIN?ParticleTypes.END_ROD:ParticleTypes.ELECTRIC_SPARK,v.x,v.y,v.z,1,0,0,0,0);
    }
    private static void puff(ServerWorld w,Vec3d v,Form form,int count){
        w.spawnParticles(form==Form.YIN?ParticleTypes.WITCH:ParticleTypes.FLAME,v.x,v.y,v.z,count,.11,.13,.11,.016);
    }
    public static NbtCompound snapshot(PlayerArcana state,long tick){
        var q=profile(state);var row=new NbtCompound();if(q==null)return row;
        row.putString("id",ID);row.putLong("revision",q.revision());row.putBoolean("stance_alternate",q.state().form()==Form.YANG);
        row.putLong("stance_cooldown",Math.max(0,q.state().toggleReadyAt()-tick));
        var out=new NbtList();
        for(var s:skills(q.state().form())){
            var item=new NbtCompound();item.putString("id",s.id());item.putInt("slot",s.slot());
            item.putBoolean("ultimate",s.ultimate());item.putBoolean("unlocked",s.available(state.coreRealm(),4));
            item.putInt("windup",s.windup());item.putInt("mana_cost",s.mana());
            item.putLong("cooldown",Math.max(0,q.state().slotReadyAt(s.slot())-tick));item.putLong("cooldown_total",s.cooldown());
            out.add(item);
        }
        row.put("skills",out);return row;
    }
}
