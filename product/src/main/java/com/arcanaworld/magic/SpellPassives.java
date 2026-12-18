package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import com.arcanaworld.player.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** Event adapter for all four passive architectures; clients receive presentation state only. */
public final class SpellPassives {
    private static final Identifier MOVE=Identifier.of("arcanaworld","passive_move");
    private record Footing(net.minecraft.util.math.Vec3d point,long since){}
    private static final Map<ServerPlayerEntity,Footing> FOOTING=new WeakHashMap<>();
    private static final Map<LivingEntity,Set<DamageSource>> BRACE=new WeakHashMap<>();
    private record PoisonKey(UUID source,UUID victim){}
    private static final Map<PoisonKey,PassiveRules.PoisonMemory> MARKS=new LinkedHashMap<>();
    private static final Identifier ECHO_PULSE=Identifier.of("arcanaworld","sound_innate_echo");
    private static final Map<ServerPlayerEntity,Long> LAST_STEAM=new WeakHashMap<>();
    private static final Map<UUID,String> CLIENT_SCHOOL=new HashMap<>();
    private static final Map<UUID,Boolean> CLIENT_ALTERNATE=new HashMap<>();
    private static final Map<ServerPlayerEntity,String> LAST_MODIFIERS=new WeakHashMap<>();
    private SpellPassives(){}
    public static void clientView(UUID player,String school,boolean alternate){CLIENT_SCHOOL.put(player,school);CLIENT_ALTERNATE.put(player,alternate);}
    public static void clearClient(){CLIENT_SCHOOL.clear();CLIENT_ALTERNATE.clear();}
    private static String active(LivingEntity entity){return entity instanceof ServerPlayerEntity p?ArcanaServer.stateOf(p).activeSchool():CLIENT_SCHOOL.getOrDefault(entity.getUuid(),"");}
    private static boolean alternate(LivingEntity entity){return entity instanceof ServerPlayerEntity p?ArcanaServer.stateOf(p).magic().passive(MagicSchool.byId(active(p))).alternate():CLIENT_ALTERNATE.getOrDefault(entity.getUuid(),false);}
    public static UUID innateKey(ServerPlayerEntity player,MagicSchool school){return UUID.nameUUIDFromBytes((player.getUuid()+":passive:"+school.id()).getBytes(StandardCharsets.UTF_8));}
    private static long now(ServerPlayerEntity p){return p.getServer().getOverworld().getTime();}
    public static boolean blocksBurn(LivingEntity entity){
        return entity instanceof ServerPlayerEntity p&&ArcanaServer.hasLoadedSchool(p,MagicSchool.WATER)
            &&PassiveRules.blocksBurn(MagicSchool.WATER);
    }
    public static void waterSteam(ServerPlayerEntity player){
        if(player.isRemoved()||!player.isAlive())return;
        long tick=now(player);
        if(tick<LAST_STEAM.getOrDefault(player,Long.MIN_VALUE))return;
        LAST_STEAM.put(player,tick+40);
        var world=player.getServerWorld();
        world.spawnParticles(net.minecraft.particle.ParticleTypes.SPLASH,player.getX(),player.getBodyY(.40),player.getZ(),
            6,.24,.23,.24,.01);
        world.playSound(null,player.getX(),player.getY(),player.getZ(),net.minecraft.sound.SoundEvents.BLOCK_FIRE_EXTINGUISH,
            net.minecraft.sound.SoundCategory.PLAYERS,.16f,1.35f);
    }
    public static void clearExistingBurn(ServerPlayerEntity player){
        if(!blocksBurn(player))return;
        boolean removed=EntityCombatStatuses.clearBurn(player);
        if(player.getFireTicks()>0){player.extinguish();removed=true;}
        if(removed)waterSteam(player);
    }
    public static void onSchoolChanged(ServerPlayerEntity player,String previous){
        for(var school:new MagicSchool[]{MagicSchool.PLANT,MagicSchool.CHAOS})
            if(previous.equals(school.id()))CombatConditions.removeFromCast(player,innateKey(player,school),CombatConditions.Kind.SHIELD);
        FOOTING.remove(player);
        MARKS.entrySet().removeIf(e->e.getKey().source.equals(player.getUuid())&&e.getValue().cooldownEnd()<=now(player));
        refresh(player);clearExistingBurn(player);
    }
    public static float fallDamage(LivingEntity target,DamageSource source,float amount){
        if(!source.isOf(DamageTypes.FALL)||!(target instanceof ServerPlayerEntity p))return amount;
        var s=ArcanaServer.stateOf(p);return (float)(amount*(s.coreRealm()>=4?.85:1));
    }
    public static void steerAir(LivingEntity target,net.minecraft.util.math.Vec3d before){
        if(!(target instanceof net.minecraft.entity.player.PlayerEntity p)||!active(target).equals(MagicSchool.WIND.id())
                ||target.isOnGround()||target.isTouchingWater()||target.isInLava()||target.isFallFlying()
                ||target.isClimbing()||target.hasVehicle()||p.getAbilities().flying||target.hurtTime>0||p.isSpectator()
                ||TerrainSpells.isDashing(p.getUuid())||EntityCombatStatuses.hardControlled(target))return;
        var vanilla=target.getVelocity();
        var steered=PassiveRules.steerAir(before.x,before.z,vanilla.x,vanilla.z);
        if(steered.x()!=vanilla.x||steered.z()!=vanilla.z)target.setVelocity(steered.x(),vanilla.y,steered.z());
    }
    public static double detection(LivingEntity target,Entity observer,double original){
        if(!(target instanceof ServerPlayerEntity p)||!active(p).equals(MagicSchool.SHADOW.id())||alternate(p))return original;
        if(now(p)-ArcanaServer.stateOf(p).lastCombatTick()<160)return original;
        return original*.80;
    }
    public static double physicalResistance(LivingEntity target,DamageSource source){
        if(!(target instanceof ServerPlayerEntity p)||!active(p).equals(MagicSchool.METAL.id())||alternate(p))return 0;
        boolean physical=source instanceof SpellDamage spell?(spell.school()==MagicSchool.METAL||spell.school()==MagicSchool.EARTH):
            source.isOf(DamageTypes.PLAYER_ATTACK)||source.isOf(DamageTypes.MOB_ATTACK)||source.isOf(DamageTypes.MOB_ATTACK_NO_AGGRO)||source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_PROJECTILE);
        return physical?.08:0;
    }
    public static double braceReduction(LivingEntity target,DamageSource source,float damage){
        if(!(target instanceof ServerPlayerEntity p)||!active(p).equals(MagicSchool.EARTH.id())||!enemy(p,source)
                ||ArcanaServer.isProcessingPeriodicDamage()||source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_RESISTANCE))return 0;
        var footing=FOOTING.get(p);
        if(footing==null||!p.isOnGround()||p.getPos().squaredDistanceTo(footing.point)>.07*.07
                ||damage<=p.getAbsorptionAmount()+CombatConditions.amount(p,CombatConditions.Kind.SHIELD))return 0;
        var state=ArcanaServer.stateOf(p);long time=now(p);
        var result=PassiveRules.earthBrace(state.magic().passive(MagicSchool.EARTH),time,time-footing.since,true);
        if(result.effects().isEmpty()||!ArcanaServer.update(p,s->s.withMagic(s.magic().with(MagicSchool.EARTH,result.state()))))return 0;
        BRACE.computeIfAbsent(p,k->Collections.newSetFromMap(new IdentityHashMap<>())).add(source);
        p.getServerWorld().spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK,
            net.minecraft.block.Blocks.STONE.getDefaultState()),p.getX(),p.getY()+.09,p.getZ(),5,.23,.05,.23,.02);
        return .15;
    }
    public static void finishDamage(LivingEntity target,DamageSource source){
        var set=BRACE.get(target);if(set!=null){set.remove(source);if(set.isEmpty())BRACE.remove(target);}
    }
    public static double enemyKnockback(LivingEntity target,DamageSource source,double amount){
        if(!(target instanceof ServerPlayerEntity p)||!enemy(p,source))return amount;
        var braces=BRACE.get(target);
        if(braces!=null&&braces.contains(source))return amount*.70;
        return active(p).equals(MagicSchool.GRAVITY.id())&&!alternate(p)?amount*.70:amount;
    }
    public enum FatalInterception { PASS, RESCUED, LOCKED_OUT }
    /** Native pre-Totem hook. Persist the ICD and shared lockout before setting HP. */
    public static FatalInterception tryLightRescue(ServerPlayerEntity player,DamageSource source){
        if(player.getHealth()>0||player.isSpectator()||source.isOf(DamageTypes.OUT_OF_WORLD)
                ||source.isOf(DamageTypes.GENERIC_KILL)||source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY))
            return FatalInterception.PASS;
        var state=ArcanaServer.stateOf(player);long now=now(player);
        if(now<state.magic().rescueUntil())return FatalInterception.LOCKED_OUT;
        if(!state.activeSchool().equals(MagicSchool.LIGHT.id()))return FatalInterception.PASS;
        var outcome=PassiveRules.fatalLight(MagicSchool.LIGHT,state.magic().passive(MagicSchool.LIGHT),now,
            player.getMaxHealth(),enemy(player,source),false);
        for(var effect:outcome.effects())if(effect instanceof PassiveRules.Rescue rescue){
            if(!ArcanaServer.update(player,s->s.withMagic(s.magic().with(MagicSchool.LIGHT,outcome.state())
                .withRescue(now+rescue.graceTicks()))))return FatalInterception.PASS;
            player.setHealth((float)rescue.retainedHealth());
            player.getServerWorld().spawnParticles(net.minecraft.particle.ParticleTypes.END_ROD,
                player.getX(),player.getBodyY(.54),player.getZ(),10,.31,.38,.31,.045);
            return FatalInterception.RESCUED;
        }
        return FatalInterception.PASS;
    }
    public static void afterEnemyDamage(ServerPlayerEntity p,DamageSource source,float before,float after){
        if(after>=before||ArcanaServer.isProcessingPeriodicDamage()||!enemy(p,source)||active(p).isEmpty())return;var school=MagicSchool.byId(active(p));if(school==MagicSchool.EARTH)return;
        var state=ArcanaServer.stateOf(p);if(school==MagicSchool.PLANT&&state.magic().rescueUntil()-200==now(p))return;
        boolean melee=source.isOf(DamageTypes.PLAYER_ATTACK)||source.isOf(DamageTypes.MOB_ATTACK)||source.isOf(DamageTypes.MOB_ATTACK_NO_AGGRO);
        var attacker=(LivingEntity)source.getAttacker();
        melee=melee&&attacker.isAlive()&&p.squaredDistanceTo(attacker)<=9
            &&attacker.canHaveStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ControlEffects.entry(StatusKey.CHILL),30));
        var result=PassiveRules.onEnemyDamage(school,state.magic().passive(school),now(p),before,after,p.getMaxHealth(),0,false,melee,attacker.getUuid());
        if(result.effects().isEmpty()||!ArcanaServer.update(p,s->s.withMagic(s.magic().with(school,result.state()))))return;
        for(var effect:result.effects()){
            if(effect instanceof PassiveRules.Shield shield){
                CombatConditions.apply(p,innateKey(p,school),CombatConditions.Kind.SHIELD,shield.hp(),shield.ticks());
                p.getServerWorld().spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK,net.minecraft.block.Blocks.OAK_LOG.getDefaultState()),
                    p.getX(),p.getBodyY(.48),p.getZ(),6,.22,.25,.22,.01);
            }
            if(effect instanceof PassiveRules.Slow slow&&EntityCombatStatuses.apply(attacker,StatusKey.CHILL,slow.ticks(),slow.fraction(),p.getUuid(),"arcanaworld:ice_frost_reaction",false)>0)
                p.getServerWorld().spawnParticles(net.minecraft.particle.ParticleTypes.SNOWFLAKE,attacker.getX(),attacker.getY()+.17,attacker.getZ(),6,.27,.04,.27,.01);
        }
    }
    private static boolean enemy(ServerPlayerEntity p,DamageSource source){
        return source.getAttacker() instanceof LivingEntity attacker&&attacker!=p&&!attacker.isTeammate(p)&&!SpellProgress.dummy(attacker);
    }
    public static void refresh(ServerPlayerEntity p){
        String selected=active(p);String signature=selected+(selected.isEmpty()?"":alternate(p))+":"+p.isOnGround();
        if(signature.equals(LAST_MODIFIERS.get(p)))return;LAST_MODIFIERS.put(p,signature);
        double move=0;
        if(!selected.isEmpty()){
            var school=MagicSchool.byId(selected);
            move=PassiveRules.movementBonus(school,ArcanaServer.stateOf(p).magic().passive(school),p.isOnGround());
        }
        set(p,EntityAttributes.GENERIC_MOVEMENT_SPEED,MOVE,move);
    }
    private static void set(ServerPlayerEntity p,net.minecraft.registry.entry.RegistryEntry<EntityAttribute> attribute,Identifier id,double amount){
        var instance=p.getAttributeInstance(attribute);if(instance==null)return;instance.removeModifier(id);
        if(amount!=0)instance.addTemporaryModifier(new EntityAttributeModifier(id,amount,EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    static void poisonHit(SpellCast c,LivingEntity target,long time){
        var key=new PoisonKey(c.owner.getUuid(),target.getUuid());
        var result=PassiveRules.poisonHit(MARKS.getOrDefault(key,PassiveRules.PoisonMemory.fresh()),c.id,time);
        if(MARKS.size()>=2048&&!MARKS.containsKey(key))MARKS.remove(MARKS.keySet().iterator().next());
        MARKS.put(key,result.state());
        if(result.dot())SpellAilments.poison(c,target,.5,60);
        if(result.marked()||result.dot())c.world.spawnParticles(net.minecraft.particle.ParticleTypes.WITCH,
            target.getX(),target.getBodyY(.27),target.getZ(),result.dot()?5:2,.10,.12,.10,.01);
    }
    public static void echoPulse(ServerPlayerEntity player){
        var world=player.getServerWorld();var origin=player.getEyePos();
        var facing=net.minecraft.util.math.Vec3d.fromPolar(0,player.getYaw());
        var box=new net.minecraft.util.math.Box(origin,origin).expand(12);
        var targets=world.getEntitiesByClass(LivingEntity.class,box,e->e!=player&&e.isAlive()&&!e.isSpectator()
            &&!e.isInvisible()&&!e.isTeammate(player)&&SpellProgress.hostile(e)
            &&(!(e instanceof ServerPlayerEntity enemy)||player.shouldDamagePlayer(enemy))
            &&e.getVelocity().horizontalLengthSquared()>.0004&&player.canSee(e)).stream().filter(e->{
                var d=e.getBoundingBox().getCenter().subtract(origin);
                var horizontal=new net.minecraft.util.math.Vec3d(d.x,0,d.z).normalize();
                return d.lengthSquared()<=144&&horizontal.dotProduct(facing)>=Math.cos(Math.toRadians(50));
            }).sorted(Comparator.comparingDouble(e->e.squaredDistanceTo(player))).limit(3).toList();
        if(!net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player,com.arcanaworld.network.SpellVisualPayload.ID))return;
        UUID pulse=UUID.randomUUID();var dimension=world.getRegistryKey().getValue();
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,new com.arcanaworld.network.SpellVisualPayload(
            pulse,pulse,player.getUuid(),ECHO_PULSE,dimension,com.arcanaworld.network.SpellVisualPayload.RELEASE,origin,facing,
            new net.minecraft.util.math.Vec3d(12,0,12),8));
        for(var entity:targets)net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,new com.arcanaworld.network.SpellVisualPayload(
            pulse,UUID.randomUUID(),player.getUuid(),ECHO_PULSE,dimension,com.arcanaworld.network.SpellVisualPayload.RELEASE,entity.getBoundingBox().getCenter(),
            net.minecraft.util.math.Vec3d.ZERO,new net.minecraft.util.math.Vec3d(.5,.38,0),25));
    }
    public static void register(){
        ServerTickEvents.END_SERVER_TICK.register(server->{
            long now=server.getOverworld().getTime();
            if(now%20==0)MARKS.values().removeIf(entry->entry.expiresAt()<=now&&entry.cooldownEnd()<=now);
            for(var player:server.getPlayerManager().getPlayerList()){
                var pos=player.getPos();var under=BlockPos.ofFloored(pos).down();
                if(active(player).equals(MagicSchool.EARTH.id())&&player.isOnGround()
                        &&player.getWorld().getBlockState(under).isSolidBlock(player.getWorld(),under)){
                    var old=FOOTING.get(player);
                    if(old==null||pos.squaredDistanceTo(old.point)>.07*.07)FOOTING.put(player,new Footing(pos,now));
                }else FOOTING.remove(player);
                clearExistingBurn(player);refresh(player);var state=ArcanaServer.stateOf(player);
                if(now%20==0)for(var entry:state.magic().passives().entrySet())if(entry.getKey().passiveType()==MagicSchool.PassiveType.ACCUMULATION){
                    var decayed=PassiveRules.decay(entry.getKey(),entry.getValue(),now,false,now);
                    if(!decayed.equals(entry.getValue()))ArcanaServer.update(player,s->s.withMagic(s.magic().with(entry.getKey(),decayed)));
                }
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{
            if(entity instanceof ServerPlayerEntity player){
                FOOTING.remove(player);LAST_MODIFIERS.remove(player);
                MARKS.entrySet().removeIf(e->e.getKey().source.equals(player.getUuid())&&e.getValue().cooldownEnd()<=now(player));
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server->{FOOTING.clear();BRACE.clear();LAST_MODIFIERS.clear();MARKS.clear();LAST_STEAM.clear();});
    }
}
