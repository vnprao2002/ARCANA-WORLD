package com.arcanaworld.combat;

import com.arcanaworld.magic.MagicSchool;
import com.google.gson.Gson;
import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

/** Native entity adapter for the shared status ledger. Only active ledgers incur tick work. */
public final class EntityCombatStatuses {
    private record Saved(StatusLedger.Snapshot statuses,long healingPenaltyUntil,double healingPenalty){
        Saved{if(statuses==null||healingPenaltyUntil<0||!Double.isFinite(healingPenalty)||healingPenalty<0||healingPenalty>1)throw new IllegalArgumentException("Invalid combat status save");}
    }
    private static final Map<LivingEntity,StatusLedger> ACTIVE=new WeakHashMap<>();
    private static final Map<LivingEntity,Saved> HEALING=new WeakHashMap<>();
    private static final Map<LivingEntity,Set<UUID>> GRAVITY_ZONES=new WeakHashMap<>();
    private static final Gson JSON=new Gson();
    private EntityCombatStatuses(){}
    private static long clock(LivingEntity entity){return entity.getServer().getOverworld().getTime();}
    public static StatusLedger ledger(LivingEntity entity){
        if(!(entity.getWorld() instanceof ServerWorld)||!entity.getServer().isOnThread())throw new IllegalStateException("Server thread required");
        return ACTIVE.computeIfAbsent(entity,key->new StatusLedger());
    }
    public static boolean has(LivingEntity entity,StatusKey key){return entity.hasStatusEffect(ControlEffects.entry(key));}
    public static void syncRootDuration(LivingEntity entity){
        var type=ControlEffects.entry(StatusKey.ROOTED);var nativeRoot=entity.getStatusEffect(type);
        if(nativeRoot==null)return;
        long now=clock(entity);var reduced=ledger(entity).get(StatusKey.ROOTED,now);
        int ticks=reduced==null?0:(int)Math.min(Integer.MAX_VALUE,reduced.expiresAt()-now);
        if(ticks>=nativeRoot.getDuration())return;
        entity.removeStatusEffect(type);
        if(ticks>0)entity.addStatusEffect(new StatusEffectInstance(type,ticks,nativeRoot.getAmplifier(),false,false,true));
    }
    public static boolean hardControlled(LivingEntity entity){return has(entity,StatusKey.FREEZE)||has(entity,StatusKey.ELECTROCUTED)||CombatConditions.hardControl(entity);}
    public static void gravityZone(LivingEntity entity,UUID cast,boolean present){
        if(present){GRAVITY_ZONES.computeIfAbsent(entity,key->new HashSet<>()).add(cast);return;}
        var zones=GRAVITY_ZONES.get(entity);
        if(zones!=null&&zones.remove(cast)&&zones.isEmpty())GRAVITY_ZONES.remove(entity);
    }
    public static void removeFromCast(LivingEntity entity,StatusKey key,UUID cast){
        var active=ACTIVE.get(entity);if(active==null)return;
        var effect=active.snapshot().effects().get(key);
        if(effect!=null&&cast.equals(effect.cast())){
            active.remove(key);
            entity.removeStatusEffect(ControlEffects.entry(key));
        }
    }
    public static boolean clearBurn(LivingEntity entity){
        var ledger=ACTIVE.get(entity);
        boolean present=ledger!=null&&ledger.snapshot().effects().containsKey(StatusKey.BURN);
        if(present)ledger.remove(StatusKey.BURN);
        return entity.removeStatusEffect(ControlEffects.entry(StatusKey.BURN))||present;
    }
    public static int apply(LivingEntity entity,StatusKey key,int ticks,double potency,UUID owner,String skill,boolean bloodImmune){
        return applySpell(entity,key,ticks,potency,owner,skill,null,bloodImmune);
    }
    public static int applySpell(LivingEntity entity,StatusKey key,int ticks,double potency,UUID owner,String skill,UUID cast,boolean bloodImmune){
        if(!(entity.getWorld() instanceof ServerWorld)||!entity.isAlive())return 0;
        if(key==StatusKey.BURN&&com.arcanaworld.magic.SpellPassives.blocksBurn(entity)){
            com.arcanaworld.magic.SpellPassives.waterSteam((net.minecraft.server.network.ServerPlayerEntity)entity);
            return 0;
        }
        var rank=entity instanceof BossControlTarget boss?boss.controlRank():BossControl.Rank.ORDINARY;
        boolean phase=entity instanceof BossControlTarget boss&&boss.controlPhaseTransition();
        var statuses=ledger(entity);int actual=statuses.applySpell(key,clock(entity),ticks,potency,owner,skill,cast,rank,phase,bloodImmune);
        if(actual==0)return 0;
        if(key==StatusKey.WET)entity.removeStatusEffect(ControlEffects.entry(StatusKey.BURN));
        if(key==StatusKey.BURN){entity.removeStatusEffect(ControlEffects.entry(StatusKey.WET));entity.removeStatusEffect(ControlEffects.entry(StatusKey.CHILL));}
        if(key==StatusKey.FREEZE&&rank==BossControl.Rank.WORLD_BOSS){
            statuses.remove(StatusKey.FREEZE);key=StatusKey.CHILL;potency=.40;
            statuses.apply(key,clock(entity),actual,potency,owner,skill,BossControl.Rank.ORDINARY,false,false);
        }
        var effective=statuses.get(key,clock(entity));double strength=effective==null?potency:effective.potency();
        int amplifier=key==StatusKey.CHILL||key==StatusKey.TEMPORAL_SLOW||key==StatusKey.ACID_CORROSION?Math.max(0,(int)Math.round(strength*100)-1):0;
        entity.addStatusEffect(new StatusEffectInstance(ControlEffects.entry(key),actual,amplifier,false,false,true));
        return actual;
    }
    public static void healingPenalty(LivingEntity entity,double reduction,int ticks){
        if(!Double.isFinite(reduction)||reduction<0||reduction>1||ticks<0)throw new IllegalArgumentException("Invalid healing reduction");
        var old=HEALING.get(entity);HEALING.put(entity,new Saved(ledger(entity).snapshot(),clock(entity)+ticks,Math.max(reduction,old==null?0:old.healingPenalty)));
    }
    public static float healingAmount(LivingEntity entity,float amount){
        if(entity.getWorld().isClient)return amount;var penalty=HEALING.get(entity);
        return penalty!=null&&clock(entity)<penalty.healingPenaltyUntil?(float)(amount*(1-penalty.healingPenalty)):amount;
    }
    public static void write(LivingEntity entity,NbtCompound nbt){
        var statuses=ACTIVE.get(entity);var penalty=HEALING.get(entity);
        if(statuses!=null||penalty!=null)nbt.putString("arcanaworld:combat_status",JSON.toJson(new Saved(statuses==null?new StatusLedger().snapshot():statuses.snapshot(),
            penalty==null?0:penalty.healingPenaltyUntil,penalty==null?0:penalty.healingPenalty)));
    }
    public static void read(LivingEntity entity,NbtCompound nbt){
        if(!(entity.getWorld() instanceof ServerWorld)||!nbt.contains("arcanaworld:combat_status"))return;
        var saved=JSON.fromJson(nbt.getString("arcanaworld:combat_status"),Saved.class);
        if(saved==null)throw new IllegalArgumentException("Invalid combat status data; refusing an ICD reset");
        ACTIVE.put(entity,new StatusLedger(saved.statuses));if(saved.healingPenaltyUntil>clock(entity))HEALING.put(entity,saved);
    }
    public static void register(){
        ServerTickEvents.END_SERVER_TICK.register(server->{
            // Damage may kill an entity and invoke another status callback, so iterate a stable snapshot.
            for(var entry:new ArrayList<>(ACTIVE.entrySet())){
                var entity=entry.getKey();var statuses=entry.getValue();
                if(entity.isRemoved()||!entity.isAlive()){ACTIVE.remove(entity);HEALING.remove(entity);GRAVITY_ZONES.remove(entity);continue;}
                long now=clock(entity);
                if(com.arcanaworld.magic.SpellPassives.blocksBurn(entity))clearBurn(entity);
                var managed=Set.copyOf(statuses.snapshot().effects().keySet());
                for(var key:StatusKey.values()){
                    var effect=statuses.get(key,now);
                    if(effect!=null&&!entity.hasStatusEffect(ControlEffects.entry(key)))statuses.remove(key);
                }
                for(var pulse:statuses.tick(now,entity.getHealth()>=entity.getMaxHealth(),entity.isTouchingWater()||has(entity,StatusKey.WET),GRAVITY_ZONES.containsKey(entity))){
                    var school=pulse.status()==StatusKey.BURN?MagicSchool.FIRE:MagicSchool.BLOOD;
                    var world=(ServerWorld)entity.getWorld();
                    var type=RegistryKey.of(RegistryKeys.DAMAGE_TYPE,Identifier.of("arcanaworld",school.name().toLowerCase(Locale.ROOT)+"_magic"));
                    var attacker=pulse.owner()==null?null:server.getPlayerManager().getPlayer(pulse.owner());
                    net.minecraft.entity.damage.DamageSource source=pulse.cast()==null?new OwnedMagicDamage(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(type),attacker,pulse.owner()):
                        new SpellDamage(world,pulse.cast(),school,pulse.owner(),attacker,attacker,0,false);
                    if(com.arcanaworld.player.ArcanaServer.periodicDamage(entity,source,(float)pulse.amount())&&pulse.cast()!=null)
                        com.arcanaworld.magic.SpellProgress.confirm(world.getServer(),pulse.owner(),pulse.cast(),pulse.skill(),entity,false);
                }
                for(var key:managed)if(!statuses.has(key,now))entity.removeStatusEffect(ControlEffects.entry(key));
                var saved=statuses.snapshot();
                if(saved.effects().isEmpty()&&now>=saved.reactionReadyAt()&&now>=Math.max(saved.bossControl().windowEnd(),saved.bossControl().resetAt()))ACTIVE.remove(entity);
            }
            HEALING.entrySet().removeIf(entry->entry.getKey().isRemoved()||clock(entry.getKey())>=entry.getValue().healingPenaltyUntil);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server->{ACTIVE.clear();HEALING.clear();GRAVITY_ZONES.clear();});
    }
}
