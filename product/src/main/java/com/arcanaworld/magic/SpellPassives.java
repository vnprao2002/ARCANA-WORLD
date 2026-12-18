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
    private static final Identifier MOVE=Identifier.of("arcanaworld","passive_move"),KNOCKBACK=Identifier.of("arcanaworld","passive_knockback");
    private static final Map<UUID,Long> GROUND_SINCE=new HashMap<>();
    private static final Map<ServerPlayerEntity,Long> LAST_STEAM=new WeakHashMap<>();
    private static final Map<UUID,String> CLIENT_SCHOOL=new HashMap<>();
    private static final Map<UUID,Boolean> CLIENT_ALTERNATE=new HashMap<>();
    private static final Map<UUID,int[]> ECHO_TARGETS=new HashMap<>();
    private static final Map<UUID,String> LAST_MODIFIERS=new HashMap<>();
    private SpellPassives(){}
    public static void clientView(UUID player,String school,boolean alternate){CLIENT_SCHOOL.put(player,school);CLIENT_ALTERNATE.put(player,alternate);}
    public static void clearClient(){CLIENT_SCHOOL.clear();CLIENT_ALTERNATE.clear();}
    private static String active(LivingEntity entity){return entity instanceof ServerPlayerEntity p?ArcanaServer.stateOf(p).activeSchool():CLIENT_SCHOOL.getOrDefault(entity.getUuid(),"");}
    private static boolean alternate(LivingEntity entity){return entity instanceof ServerPlayerEntity p?ArcanaServer.stateOf(p).magic().passive(MagicSchool.byId(active(p))).alternate():CLIENT_ALTERNATE.getOrDefault(entity.getUuid(),false);}
    private static UUID key(ServerPlayerEntity player,MagicSchool school){return UUID.nameUUIDFromBytes((player.getUuid()+":passive:"+school.id()).getBytes(StandardCharsets.UTF_8));}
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
        if(previous.equals(MagicSchool.PLANT.id()))
            CombatConditions.removeFromCast(player,key(player,MagicSchool.PLANT),CombatConditions.Kind.SHIELD);
        clearExistingBurn(player);
    }
    public static float fallDamage(LivingEntity target,DamageSource source,float amount){
        if(!source.isOf(DamageTypes.FALL)||!(target instanceof ServerPlayerEntity p))return amount;
        var s=ArcanaServer.stateOf(p);return (float)(amount*(1-Math.min(.75,(s.coreRealm()>=4?.15:0)+(active(p).equals(MagicSchool.WIND.id())?.15:0))));
    }
    public static float airControl(LivingEntity target,float speed){
        if(target.isOnGround()||target.isTouchingWater()||target.isInLava())return speed;
        String school=active(target);return school.equals(MagicSchool.WIND.id())?speed*1.15f:school.equals(MagicSchool.GRAVITY.id())&&alternate(target)?speed*1.08f:speed;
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
    public static void beforeEnemyDamage(LivingEntity target,DamageSource source){
        if(!(target instanceof ServerPlayerEntity p)||!active(p).equals(MagicSchool.EARTH.id())||!enemy(p,source))return;
        var s=ArcanaServer.stateOf(p);var passive=s.magic().passive(MagicSchool.EARTH);long now=now(p);
        if(now<passive.cooldownEnd()||now-GROUND_SINCE.getOrDefault(p.getUuid(),now)<30||CombatConditions.has(p,CombatConditions.Kind.SHIELD)
                ||CombatConditions.amount(p,CombatConditions.Kind.RESISTANCE)>0||CombatConditions.amount(p,CombatConditions.Kind.PROJECTILE_RESISTANCE)>0)return;
        if(ArcanaServer.update(p,state->state.withMagic(state.magic().with(MagicSchool.EARTH,passive.cooldown(now+280))))){
            CombatConditions.apply(p,key(p,MagicSchool.EARTH),CombatConditions.Kind.RESISTANCE,.12,50);
            CombatConditions.apply(p,key(p,MagicSchool.EARTH),CombatConditions.Kind.KNOCKBACK,.30,50);
        }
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
                CombatConditions.apply(p,key(p,school),CombatConditions.Kind.SHIELD,shield.hp(),shield.ticks());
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
        String active=active(p);String signature=active+(active.isEmpty()?"":alternate(p));if(signature.equals(LAST_MODIFIERS.get(p.getUuid())))return;LAST_MODIFIERS.put(p.getUuid(),signature);
        double move=0,knockback=0;if(!active.isEmpty()){
            var school=MagicSchool.byId(active);var mods=PassiveRules.modifiers(school,ArcanaServer.stateOf(p).magic().passive(school));move=mods.moveSpeedBonus();knockback=mods.knockbackResistance();
        }
        set(p,EntityAttributes.GENERIC_MOVEMENT_SPEED,MOVE,move);set(p,EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE,KNOCKBACK,knockback);
    }
    private static void set(ServerPlayerEntity p,net.minecraft.registry.entry.RegistryEntry<EntityAttribute> attribute,Identifier id,double amount){
        var instance=p.getAttributeInstance(attribute);if(instance==null)return;instance.removeModifier(id);
        if(amount!=0)instance.addTemporaryModifier(new EntityAttributeModifier(id,amount,EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    public static int[] echoTargets(ServerPlayerEntity player){return ECHO_TARGETS.getOrDefault(player.getUuid(),new int[0]);}
    public static void register(){
        ServerTickEvents.END_SERVER_TICK.register(server->{long now=server.getOverworld().getTime();for(var player:server.getPlayerManager().getPlayerList()){
            if(player.isOnGround()&&player.getWorld().getBlockState(BlockPos.ofFloored(player.getPos()).down()).isSolidBlock(player.getWorld(),BlockPos.ofFloored(player.getPos()).down()))GROUND_SINCE.putIfAbsent(player.getUuid(),now);
            else GROUND_SINCE.remove(player.getUuid());clearExistingBurn(player);refresh(player);var state=ArcanaServer.stateOf(player);
            if(now%20==0)for(var entry:state.magic().passives().entrySet())if(entry.getKey().passiveType()==MagicSchool.PassiveType.ACCUMULATION){
                boolean combat=state.activeSchool().equals(entry.getKey().id())&&now-state.lastCombatTick()<160;
                long since=Math.max(0,Math.min(now,state.lastCombatTick()+160));var decayed=PassiveRules.decay(entry.getKey(),entry.getValue(),now,combat,since);
                if(!decayed.equals(entry.getValue()))ArcanaServer.update(player,s->s.withMagic(s.magic().with(entry.getKey(),decayed)));
            }
            if(now%10==0&&state.activeSchool().equals(MagicSchool.SOUND.id())&&!state.magic().passive(MagicSchool.SOUND).alternate()){
                double range=12*(1+.08*state.schools().get(MagicSchool.SOUND.id()).mastery().mastery().choices().values().stream().filter(b->b==com.arcanaworld.progression.SchoolMastery.Branch.UTILITY).count());
                ECHO_TARGETS.put(player.getUuid(),SkillTargets.sphere(player.getServerWorld(),player.getPos(),range,16,e->e!=player&&!e.isTeammate(player)&&e.getVelocity().horizontalLengthSquared()>.0001).stream().mapToInt(Entity::getId).toArray());
            }else if(!state.activeSchool().equals(MagicSchool.SOUND.id())||state.magic().passive(MagicSchool.SOUND).alternate())ECHO_TARGETS.remove(player.getUuid());
        }});
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{
            if(!(source.getAttacker() instanceof ServerPlayerEntity p)||!source.isOf(DamageTypes.PLAYER_ATTACK)||taken<=0||!active(p).equals(MagicSchool.BLOOD.id())||!SpellProgress.hostile(entity)||entity.isTeammate(p))return;
            var state=ArcanaServer.stateOf(p);var passive=state.magic().passive(MagicSchool.BLOOD);
            if(p.getHealth()<p.getMaxHealth()*.30&&now(p)>=passive.cooldownEnd()&&ArcanaServer.update(p,s->s.withMagic(s.magic().with(MagicSchool.BLOOD,passive.cooldown(now(p)+400)))))p.heal(2);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server->{GROUND_SINCE.clear();LAST_MODIFIERS.clear();ECHO_TARGETS.clear();LAST_STEAM.clear();});
    }
}
