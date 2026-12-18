package com.arcanaworld.magic;

import com.arcanaworld.player.*;
import com.arcanaworld.progression.MasteryAwards;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.registry.Registries;

/** Rewards are keyed by server cast, including persistent DoT after an entity reload. */
public final class SpellProgress {
    private SpellProgress(){}
    public static boolean dummy(LivingEntity target){return Registries.ENTITY_TYPE.getId(target.getType()).toString().equals("arcanaworld:spirit_training_dummy");}
    public static boolean hostile(LivingEntity target){return !dummy(target)&&(target instanceof HostileEntity||target instanceof ServerPlayerEntity);}
    public static void confirm(MinecraftServer server,UUID owner,UUID cast,String skill,LivingEntity target,boolean reaction){
        confirm(server,owner,cast,skill,target,reaction,false);
    }
    public static void confirm(MinecraftServer server,UUID owner,UUID cast,String skill,LivingEntity target,boolean reaction,boolean elementalHit){
        if(owner==null||cast==null||target.isInvulnerable())return;
        boolean training=dummy(target);if(!training&&!hostile(target))return;
        var spec=SkillResources.fullCatalog().skill(skill);
        try{ArcanaServer.updateOffline(server,owner,state->{
            if(elementalHit)state=com.arcanaworld.progression.CultivationRuntime.awardElement(state,spec.school().id());
            var original=state.schools().get(spec.school().id());if(original==null)return state;
            var awards=new MasteryAwards(original.mastery());
            var source=training?MasteryAwards.Source.DUMMY:reaction?MasteryAwards.Source.ELEMENTAL_REACTION:MasteryAwards.Source.HOSTILE_HIT;
            if(awards.confirm(cast,spec.school().id(),source,true,server.getOverworld().getTime(),false)==0)return state;
            var schools=new HashMap<>(state.schools());schools.put(spec.school().id(),new PlayerArcana.School(original.elementalRealm(),original.elementalExperienceMilli(),awards.snapshot()));
            return state.with(state.mana(),state.cooldowns(),schools,state.lastCombatTick(),state.regenBlockedUntil());
        });}catch(java.io.IOException error){com.arcanaworld.ArcanaWorld.LOGGER.error("Mastery settlement blocked; no client reward accepted",error);}
    }
}
