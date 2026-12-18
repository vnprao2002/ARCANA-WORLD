package com.arcanaworld.magic;

import com.arcanaworld.player.PlayerStateStore;
import com.arcanaworld.data.PassiveParameters;
import com.arcanaworld.registry.ArcanaStatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import java.util.*;

/** Four representative effects, not all seventeen passive implementations. Server-thread only. */
public final class PassiveService implements PassiveLifecycle {
    private static final Identifier GRAVITY_SPEED=Identifier.of("arcanaworld","passive_gravity_speed");
    private static final Identifier ICE_CHILL=Identifier.of("arcanaworld","passive_ice_chill");
    private record TimedEffect(UUID owner,LivingEntity target,long end,long nextDamage) {}
    private record Credit(CastService runtime,CastService.Identity cast) {}
    public record Trace(UUID player,String boundary,long tick) {}
    private final MinecraftServer server;
    private final PlayerStateStore store;
    private final Map<UUID,String> active=new HashMap<>();
    private final Map<UUID,TimedEffect> burns=new HashMap<>(),chills=new HashMap<>();
    private final Set<Credit> credited=new HashSet<>();
    private final Deque<Trace> trace=new ArrayDeque<>();
    public PassiveService(MinecraftServer server,PlayerStateStore store){this.server=server;this.store=store;}
    private void note(UUID id,String boundary){if(trace.size()==512)trace.removeFirst();trace.addLast(new Trace(id,boundary,store.clock()));}
    public List<Trace> trace(UUID id){return trace.stream().filter(t->t.player().equals(id)).toList();}
    @Override public void activate(ServerPlayerEntity p){removeOwned(p);store.resetPassiveState(p.getUuid());active.put(p.getUuid(),store.view(p.getUuid()).activeSchool());applyStance(p);note(p.getUuid(),"ACTIVATE");}
    @Override public void suspend(ServerPlayerEntity p){removeOwned(p);store.resetPassiveState(p.getUuid());active.remove(p.getUuid());note(p.getUuid(),"SUSPEND");}
    @Override public void resume(ServerPlayerEntity p){removeOwned(p);active.put(p.getUuid(),store.view(p.getUuid()).activeSchool());applyStance(p);note(p.getUuid(),"RESUME");}
    @Override public void reset(ServerPlayerEntity p,ResetReason reason){removeOwned(p);if(reason==ResetReason.DEATH)store.resetPassiveState(p.getUuid());active.remove(p.getUuid());note(p.getUuid(),"RESET_"+reason);}
    public void switchSchool(ServerPlayerEntity p,String school){if(!store.view(p.getUuid()).awakened().contains(school))throw new IllegalArgumentException("School not awakened");suspend(p);store.switchSchool(p.getUuid(),school);activate(p);}
    public boolean toggle(ServerPlayerEntity p,boolean hardCc,boolean casting){
        if(!p.isAlive()||!store.toggle(p.getUuid(),hardCc||p.hasStatusEffect(ArcanaStatusEffects.FREEZE),casting))return false;
        applyStance(p);note(p.getUuid(),"STANCE");return true;
    }
    private boolean selected(ServerPlayerEntity p,String school){return p.isAlive()&&school.equals(active.get(p.getUuid()))&&school.equals(store.view(p.getUuid()).activeSchool());}
    private void applyStance(ServerPlayerEntity p){
        var attribute=p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);if(attribute==null)return;
        attribute.removeModifier(GRAVITY_SPEED);
        if(selected(p,"arcanaworld:gravity"))attribute.addTemporaryModifier(new EntityAttributeModifier(GRAVITY_SPEED,
            store.view(p.getUuid()).stance()?PassiveParameters.current().gravity().orbitSpeed():PassiveParameters.current().gravity().anchorSpeed(),EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    public double knockback(ServerPlayerEntity p,double strength){return selected(p,"arcanaworld:gravity")&&!store.view(p.getUuid()).stance()?strength*PassiveParameters.current().gravity().knockbackMultiplier():strength;}
    public boolean eligible(ServerPlayerEntity p,LivingEntity target){
        if(target==p||!target.isAlive()||target.isInvulnerable()||target.isTeammate(p))return false;
        String id=Registries.ENTITY_TYPE.getId(target.getType()).getPath();if(id.equals("spirit_training_dummy"))return false;
        return !(target instanceof ServerPlayerEntity other)||server.isPvpEnabled()&&p.shouldDamagePlayer(other);
    }
    private boolean hostile(ServerPlayerEntity p,LivingEntity target){
        return target instanceof net.minecraft.entity.mob.HostileEntity||target instanceof ServerPlayerEntity
            ||target instanceof net.minecraft.entity.mob.MobEntity mob&&mob.getTarget()==p;
    }
    /** Called by a real execution handler; damage and eligibility precede passive effects. */
    public boolean skillDamage(CastService runtime,CastService.Identity cast,LivingEntity target,float damage){
        if(!Float.isFinite(damage)||damage<=0)return false;
        var context=runtime.hitContext(cast);if(context.isEmpty())return false;
        var hit=context.get();var player=server.getPlayerManager().getPlayer(hit.player());
        if(player==null||player.getServerWorld()!=target.getWorld()||!eligible(player,target))return false;
        float applied=target instanceof com.arcanaworld.combat.ElementalDamageTarget elemental?elemental.elementalDamage(hit.skill().school(),damage):damage;
        if(!target.damage(player.getDamageSources().indirectMagic(player,player),applied))return false;
        store.combat(player.getUuid());
        if(hit.skill().school().equals("arcanaworld:fire")&&selected(player,"arcanaworld:fire"))burn(player,target);
        if(hit.skill().school().equals("arcanaworld:lightning")&&selected(player,"arcanaworld:lightning")&&hostile(player,target)&&credited.add(new Credit(runtime,cast))){
            store.charge(player.getUuid(),true,hit.skill().tier()==4);
            String passive="arcanaworld:lightning_voltage_reservoir";
            var voltage=PassiveParameters.current().lightning();
            if(store.view(player.getUuid()).charge()>=voltage.capacity()&&store.ready(player.getUuid(),passive)&&store.consumeCharge(player.getUuid(),voltage.capacity())){
                store.cooldown(player.getUuid(),passive,voltage.cooldownTicks());
                player.getServerWorld().getEntitiesByClass(LivingEntity.class,target.getBoundingBox().expand(voltage.radius()),t->eligible(player,t)&&hostile(player,t)&&t.squaredDistanceTo(target)<=voltage.radius()*voltage.radius())
                    .stream().sorted(Comparator.comparingDouble(t->t.squaredDistanceTo(target))).limit(voltage.targets())
                    .forEach(t->t.damage(player.getDamageSources().lightningBolt(),(float)voltage.damage()));
                note(player.getUuid(),"VOLTAGE_TRIGGER");
            }
        }
        note(player.getUuid(),"SKILL_HIT");return true;
    }
    private void burn(ServerPlayerEntity p,LivingEntity target){
        var stronger=target.getStatusEffect(ArcanaStatusEffects.BURN);if(stronger!=null&&stronger.getAmplifier()>0)return;
        var previous=burns.get(target.getUuid());long next=previous==null?store.clock()+20:previous.nextDamage();
        int duration=PassiveParameters.current().fire().durationTicks();burns.put(target.getUuid(),new TimedEffect(p.getUuid(),target,store.clock()+duration,next));
        target.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.BURN,duration,0,false,false,true));
    }
    /** Melee-only Ice reaction. Damage callbacks never feed Type D charge. */
    public void afterDamage(ServerPlayerEntity victim,DamageSource source,boolean damaged){
        if(!damaged||!selected(victim,"arcanaworld:ice")||!(source.getAttacker() instanceof LivingEntity attacker)
            ||source.getSource()!=attacker||!eligible(victim,attacker))return;
        if(!source.isOf(net.minecraft.entity.damage.DamageTypes.MOB_ATTACK)&&!source.isOf(net.minecraft.entity.damage.DamageTypes.PLAYER_ATTACK)
            &&!source.isOf(net.minecraft.entity.damage.DamageTypes.MOB_ATTACK_NO_AGGRO)&&!source.isOf(net.minecraft.entity.damage.DamageTypes.STING))return;
        var attribute=attacker.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);if(attribute==null)return;
        var ice=PassiveParameters.current().ice();if(!store.trigger(victim.getUuid(),"arcanaworld:ice_frost_reaction",ice.cooldownTicks(),true))return;
        attribute.removeModifier(ICE_CHILL);attribute.addTemporaryModifier(new EntityAttributeModifier(ICE_CHILL,-ice.slowFraction(),EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        chills.put(attacker.getUuid(),new TimedEffect(victim.getUuid(),attacker,store.clock()+ice.durationTicks(),0));note(victim.getUuid(),"ICE_REACTION");
    }
    private void removeOwned(ServerPlayerEntity p){
        var attribute=p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);if(attribute!=null)attribute.removeModifier(GRAVITY_SPEED);
        for(var e:List.copyOf(burns.values()))if(e.owner().equals(p.getUuid())){removeBurn(e.target());burns.remove(e.target().getUuid());}
        for(var e:List.copyOf(chills.values()))if(e.owner().equals(p.getUuid())){removeChill(e.target());chills.remove(e.target().getUuid());}
        // Reload/resume may occur while a released cast still owns children. Keep its credit tombstone.
        credited.removeIf(c->c.runtime().hitContext(c.cast()).isEmpty());
    }
    private void removeBurn(LivingEntity target){var effect=target.getStatusEffect(ArcanaStatusEffects.BURN);if(effect!=null&&effect.getAmplifier()==0)target.removeStatusEffect(ArcanaStatusEffects.BURN);}
    private void removeChill(LivingEntity target){var attribute=target.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);if(attribute!=null)attribute.removeModifier(ICE_CHILL);}
    @Override public void tick(){
        for(var entry:List.copyOf(burns.entrySet())){var effect=entry.getValue();var target=effect.target();
            var stronger=target.getStatusEffect(ArcanaStatusEffects.BURN);
            if(stronger!=null&&stronger.getAmplifier()>0){burns.remove(entry.getKey());continue;}
            if(!target.isAlive()||target.isRemoved()||store.clock()>effect.end()){removeBurn(target);burns.remove(entry.getKey());continue;}
            if(store.clock()>=effect.nextDamage()){
                var owner=server.getPlayerManager().getPlayer(effect.owner());
                if(owner==null){removeBurn(target);burns.remove(entry.getKey());continue;}
                // Preserve ON_FIRE mitigation/tags while retaining the real caster for reward/PvP attribution.
                var source=new DamageSource(target.getDamageSources().onFire().getTypeRegistryEntry(),null,owner);
                target.damage(source,(float)PassiveParameters.current().fire().damagePerSecond());
                burns.put(entry.getKey(),new TimedEffect(effect.owner(),target,effect.end(),effect.nextDamage()+20));
            }
        }
        for(var entry:List.copyOf(chills.entrySet()))if(!entry.getValue().target().isAlive()||entry.getValue().target().isRemoved()||store.clock()>=entry.getValue().end()){
            removeChill(entry.getValue().target());chills.remove(entry.getKey());}
        credited.removeIf(c->c.runtime().hitContext(c.cast()).isEmpty());
    }
}
