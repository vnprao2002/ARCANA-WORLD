package com.arcanaworld.magic;

import com.arcanaworld.combat.SpellDamage;
import com.arcanaworld.player.ArcanaServer;
import com.google.gson.Gson;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;

/** One refreshable biological-poison slot; native poison remains a separate Vanilla mechanic. */
public final class SpellAilments {
    private record Poison(UUID owner,UUID cast,String skill,double dps,long until,long next){}
    private static final Map<LivingEntity,Poison> POISON=new WeakHashMap<>();
    private static final Gson JSON=new Gson();
    private SpellAilments(){}
    public static void poison(SpellCast c,LivingEntity target,double dps,int ticks){
        if(!SpellCombat.biological(target))return;long now=c.world.getServer().getOverworld().getTime();var old=POISON.get(target);
        POISON.put(target,new Poison(old!=null&&old.dps>dps?old.owner:c.owner.getUuid(),old!=null&&old.dps>dps?old.cast:c.id,
            c.spec.id(),Math.max(dps,old==null?0:old.dps),now+ticks,old==null?now+20:old.next));
    }
    public static void tick(){for(var entry:new ArrayList<>(POISON.entrySet())){
        var target=entry.getKey();var poison=entry.getValue();long now=target.getServer().getOverworld().getTime();
        if(target.isRemoved()||!target.isAlive()||now>poison.until){POISON.remove(target);continue;}
        if(now>=poison.next){
            // Do not stack the lighter affinity DoT onto stronger native poison.
            if(!target.hasStatusEffect(StatusEffects.POISON)){
                var world=(ServerWorld)target.getWorld();var owner=world.getServer().getPlayerManager().getPlayer(poison.owner);
                if(ArcanaServer.periodicDamage(target,new SpellDamage(world,poison.cast,MagicSchool.POISON,poison.owner,owner,owner,0,false),(float)poison.dps))
                    SpellProgress.confirm(world.getServer(),poison.owner,poison.cast,poison.skill,target,false);
            }
            POISON.put(target,new Poison(poison.owner,poison.cast,poison.skill,poison.dps,poison.until,now+20));
        }
    }}
    public static void read(LivingEntity entity,NbtCompound nbt){if(entity.getWorld() instanceof ServerWorld&&nbt.contains("arcanaworld:affinity_poison"))POISON.put(entity,JSON.fromJson(nbt.getString("arcanaworld:affinity_poison"),Poison.class));}
    public static void write(LivingEntity entity,NbtCompound nbt){if(POISON.containsKey(entity))nbt.putString("arcanaworld:affinity_poison",JSON.toJson(POISON.get(entity)));}
    public static void clear(){POISON.clear();}
}
