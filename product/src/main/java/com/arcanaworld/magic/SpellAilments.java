package com.arcanaworld.magic;

import com.arcanaworld.combat.SpellDamage;
import com.arcanaworld.player.ArcanaServer;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;

/** One target-wide biological poison slot. Vanilla Poison suppresses its damage without pausing it. */
public final class SpellAilments {
    private static final long PULSE_TICKS=20;
    private static final String SAVE_KEY="arcanaworld:affinity_poison";
    // Persistent names and types are unchanged, including ownership for damage and Mastery attribution.
    record Poison(UUID owner,UUID cast,String skill,double dps,long until,long next){
        Poison{
            Objects.requireNonNull(owner);Objects.requireNonNull(cast);Objects.requireNonNull(skill);
            if(!Double.isFinite(dps)||dps<=0||until<0||next<0)throw new IllegalArgumentException("Invalid affinity poison");
        }
        boolean due(long now){return now>=next&&now<=until;}
        boolean canDamage(long now,boolean vanillaPoison){return due(now)&&!vanillaPoison;}
        Poison afterPulse(long now){return new Poison(owner,cast,skill,dps,until,Math.addExact(now,PULSE_TICKS));}
    }
    private static final Map<LivingEntity,Poison> POISON=new WeakHashMap<>();
    private static final Gson JSON=new Gson();
    private SpellAilments(){}

    static Poison arbitrate(Poison old,UUID owner,UUID cast,String skill,double dps,long now,int ticks){
        if(now<0||ticks<=0||!Double.isFinite(dps)||dps<=0)throw new IllegalArgumentException("Invalid affinity poison lease");
        long end=Math.addExact(now,ticks);
        // A new lease at the deadline starts a fresh cadence. An untouched lease may still
        // land a scheduled final pulse exactly at its deadline.
        if(old==null||now>=old.until)return new Poison(owner,cast,skill,dps,end,Math.addExact(now,PULSE_TICKS));
        // Never lengthen or reattribute an existing stronger slot. Equal potency must
        // offer a longer lease to take over; it cannot steal credit from the old tail.
        if(dps<old.dps||dps==old.dps&&end<=old.until)return old;
        return new Poison(owner,cast,skill,dps,end,old.next);
    }
    public static void poison(SpellCast c,LivingEntity target,double dps,int ticks){
        if(!target.isAlive()||!SpellCombat.biological(target))return;
        long now=c.world.getServer().getOverworld().getTime();
        POISON.compute(target,(entity,old)->arbitrate(old,c.owner.getUuid(),c.id,c.spec.id(),dps,now,ticks));
    }
    public static void tick(){
        for(var entry:new ArrayList<>(POISON.entrySet())){
            var target=entry.getKey();var poison=entry.getValue();
            if(target==null||poison==null)continue;
            if(target.isRemoved()||!target.isAlive()||!(target.getWorld() instanceof ServerWorld world)){
                POISON.remove(target,poison);continue;
            }
            long now=world.getServer().getOverworld().getTime();
            if(poison.canDamage(now,target.hasStatusEffect(StatusEffects.POISON))){
                var owner=world.getServer().getPlayerManager().getPlayer(poison.owner);
                if(ArcanaServer.periodicDamage(target,
                        new SpellDamage(world,poison.cast,MagicSchool.POISON,poison.owner,owner,owner,0,false),(float)poison.dps))
                    SpellProgress.confirm(world.getServer(),poison.owner,poison.cast,poison.skill,target,false);
            }
            // Conditional writes don't overwrite a new slot installed during a damage callback.
            // A suppressed pulse still advances; it cannot burst after vanilla Poison ends.
            if(now>=poison.until)POISON.remove(target,poison);
            else if(poison.due(now))POISON.replace(target,poison,poison.afterPulse(now));
        }
    }
    public static void read(LivingEntity entity,NbtCompound nbt){
        if(entity.getWorld() instanceof ServerWorld&&nbt.contains(SAVE_KEY)){
            var poison=JSON.fromJson(nbt.getString(SAVE_KEY),Poison.class);
            if(poison!=null)POISON.put(entity,poison);
        }
    }
    public static void write(LivingEntity entity,NbtCompound nbt){
        var poison=POISON.get(entity);
        if(poison!=null)nbt.putString(SAVE_KEY,JSON.toJson(poison));
    }
    public static void clear(){POISON.clear();}
}
