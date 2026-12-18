package com.arcanaworld.combat;

import com.google.gson.Gson;
import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

/** Timed behavior conditions which are not invented additions to the canonical11 potion IDs. */
public final class CombatConditions {
    public enum Kind{SLOW,STUN,STASIS,SUSPEND,MAGNETIC,VISION,ACCURACY,RESISTANCE,PROJECTILE_RESISTANCE,KNOCKBACK,SHIELD,MASTERY_GAIN}
    public record Buff(UUID cast,Kind kind,double amount,long until){
        public Buff{if(cast==null||kind==null||!Double.isFinite(amount)||amount<0||until<0)throw new IllegalArgumentException("Invalid condition");}
    }
    private static final Map<LivingEntity,List<Buff>> ACTIVE=new WeakHashMap<>();
    private static final Identifier SLOW=Identifier.of("arcanaworld","spell_slow"),VISION=Identifier.of("arcanaworld","spell_vision"),KNOCKBACK=Identifier.of("arcanaworld","spell_knockback");
    private static final Gson JSON=new Gson();
    private CombatConditions(){}
    private static long now(LivingEntity entity){return entity.getServer().getOverworld().getTime();}
    public static void apply(LivingEntity entity,UUID cast,Kind kind,double amount,int ticks){
        if(!(entity.getWorld() instanceof ServerWorld)||!entity.isAlive()||ticks<=0)return;
        if(kind==Kind.STUN||kind==Kind.STASIS||kind==Kind.SUSPEND){
            var rank=entity instanceof BossControlTarget boss?boss.controlRank():BossControl.Rank.ORDINARY;
            var ledger=EntityCombatStatuses.ledger(entity);var snapshot=ledger.snapshot();
            var result=snapshot.bossControl().apply(now(entity),ticks,rank,entity instanceof BossControlTarget boss&&boss.controlPhaseTransition());
            ledger.restore(new StatusLedger.Snapshot(snapshot.effects(),snapshot.reactionReadyAt(),result.state()));ticks=result.durationTicks();if(ticks==0)return;
        }
        var list=ACTIVE.computeIfAbsent(entity,k->new ArrayList<>());list.removeIf(b->b.cast.equals(cast)&&b.kind==kind);
        list.add(new Buff(cast,kind,amount,now(entity)+ticks));refresh(entity);
    }
    public static double amount(LivingEntity entity,Kind kind){
        if(entity.getWorld().isClient)return 0;long time=now(entity);
        return ACTIVE.getOrDefault(entity,List.of()).stream().filter(b->b.kind==kind&&b.until>time).mapToDouble(Buff::amount).max().orElse(0);
    }
    public static boolean has(LivingEntity entity,Kind kind){return !entity.getWorld().isClient&&ACTIVE.getOrDefault(entity,List.of()).stream().anyMatch(b->b.kind==kind&&b.until>now(entity));}
    public static int remainingFromCast(LivingEntity entity,UUID cast,Kind kind){
        if(entity.getWorld().isClient)return 0;
        long time=now(entity);
        return (int)ACTIVE.getOrDefault(entity,List.of()).stream().filter(b->b.kind==kind&&b.cast.equals(cast)&&b.until>time)
            .mapToLong(b->Math.min(Integer.MAX_VALUE,b.until-time)).max().orElse(0);
    }
    public static boolean hardControl(LivingEntity entity){return has(entity,Kind.STUN)||has(entity,Kind.STASIS);}
    public static float shield(LivingEntity entity,float amount,net.minecraft.entity.damage.DamageSource source){
        if(entity.getWorld().isClient||amount<=0)return amount;
        var list=ACTIVE.get(entity);if(list==null)return amount;double remaining=amount;long time=now(entity);
        for(int i=0;i<list.size()&&remaining>0;i++){
            var buff=list.get(i);if(buff.kind!=Kind.SHIELD||buff.until<=time)continue;
            double multiplier=source instanceof SpellDamage spell?spell.absorptionMultiplier():1;
            var budget=DamageBudget.shield(remaining,buff.amount,multiplier);remaining=budget.healthDamage();list.set(i,new Buff(buff.cast,buff.kind,buff.amount-budget.shieldSpent(),buff.until));
        }
        return (float)remaining;
    }
    public static void remove(LivingEntity entity,Kind kind){var list=ACTIVE.get(entity);if(list!=null){list.removeIf(b->b.kind==kind);refresh(entity);}}
    public static void removeFromCast(LivingEntity entity,UUID cast,Kind kind){
        var list=ACTIVE.get(entity);
        if(list!=null&&list.removeIf(buff->buff.cast.equals(cast)&&buff.kind==kind))refresh(entity);
    }
    public static void removeCast(LivingEntity entity,UUID cast){var list=ACTIVE.get(entity);if(list!=null){list.removeIf(b->b.cast.equals(cast));refresh(entity);}}
    private static void attribute(LivingEntity entity,net.minecraft.registry.entry.RegistryEntry<EntityAttribute> type,Identifier id,double value){
        var attribute=entity.getAttributeInstance(type);if(attribute==null)return;attribute.removeModifier(id);
        if(value!=0)attribute.addTemporaryModifier(new EntityAttributeModifier(id,value,EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    private static void refresh(LivingEntity entity){
        double slow=hardControl(entity)?1:Math.min(1,amount(entity,Kind.SLOW));
        attribute(entity,EntityAttributes.GENERIC_MOVEMENT_SPEED,SLOW,-slow);
        attribute(entity,EntityAttributes.GENERIC_FOLLOW_RANGE,VISION,-Math.min(1,amount(entity,Kind.VISION)));
        attribute(entity,EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE,KNOCKBACK,Math.min(1,amount(entity,Kind.KNOCKBACK)));
    }
    public static void read(LivingEntity entity,NbtCompound nbt){
        if(entity.getWorld() instanceof ServerWorld&&nbt.contains("arcanaworld:spell_conditions")){
            var values=JSON.fromJson(nbt.getString("arcanaworld:spell_conditions"),Buff[].class);
            ACTIVE.put(entity,new ArrayList<>(List.of(values)));refresh(entity);
        }
    }
    public static void write(LivingEntity entity,NbtCompound nbt){var values=ACTIVE.get(entity);if(values!=null)nbt.putString("arcanaworld:spell_conditions",JSON.toJson(values));}
    public static void register(){
        ServerTickEvents.END_SERVER_TICK.register(server->{for(var entry:new ArrayList<>(ACTIVE.entrySet())){
            var entity=entry.getKey();var list=entry.getValue();if(entity.isRemoved()||!entity.isAlive()){ACTIVE.remove(entity);continue;}
            boolean changed=list.removeIf(b->b.until<=now(entity)||(b.kind==Kind.SHIELD&&b.amount<=0));
            if(has(entity,Kind.SUSPEND)||has(entity,Kind.STASIS))entity.setVelocity(entity.getVelocity().x,0,entity.getVelocity().z);
            if(changed)refresh(entity);if(list.isEmpty())ACTIVE.remove(entity);
        }});
        ServerLifecycleEvents.SERVER_STOPPED.register(server->ACTIVE.clear());
    }
}
