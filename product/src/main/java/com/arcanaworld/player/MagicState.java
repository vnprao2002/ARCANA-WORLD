package com.arcanaworld.player;

import com.arcanaworld.magic.*;
import java.util.*;

/** Aggregate-owned passive ICDs/stance/charge and school-switch deadline; no second player store. */
public record MagicState(long schoolSwitchReadyAt,Map<MagicSchool,PassiveState> passives,long rescueUntil){
    public MagicState{
        if(schoolSwitchReadyAt<0||rescueUntil<0)throw new IllegalArgumentException("Invalid switch cooldown");passives=Map.copyOf(passives);
        passives.forEach((school,state)->{
            int cap=school==MagicSchool.LIGHTNING?100:(school==MagicSchool.CHRONO||school==MagicSchool.CHAOS?3:0);
            if(state.charge()>cap||(state.alternate()&&school.passiveType()!=MagicSchool.PassiveType.STANCE))throw new IllegalArgumentException("Invalid passive state for "+school);
        });
    }
    public static MagicState fresh(){return new MagicState(0,Map.of(),0);}
    public PassiveState passive(MagicSchool school){return passives.getOrDefault(school,PassiveState.fresh());}
    public MagicState with(MagicSchool school,PassiveState state){var next=new EnumMap<MagicSchool,PassiveState>(MagicSchool.class);next.putAll(passives);next.put(school,state);return new MagicState(schoolSwitchReadyAt,next,rescueUntil);}
    public MagicState withRescue(long deadline){return new MagicState(schoolSwitchReadyAt,passives,deadline);}
    public MagicState switchSchool(MagicSchool previous,long now){
        if(now<schoolSwitchReadyAt)throw new IllegalStateException("School switch cooldown");
        var old=passive(previous).resetStance();
        if(previous.passiveType()==MagicSchool.PassiveType.ACCUMULATION&&old.outOfCombatSince()<0)
            old=new PassiveState(old.cooldownEnd(),old.stanceCooldownEnd(),old.alternate(),old.charge(),now,old.lastDecay(),old.entropyCycle());
        var next=with(previous,old);return new MagicState(Math.addExact(now,10),next.passives,rescueUntil);
    }
    public MagicState death(){var next=new EnumMap<MagicSchool,PassiveState>(MagicSchool.class);passives.forEach((school,state)->next.put(school,state.death()));return new MagicState(schoolSwitchReadyAt,next,rescueUntil);}
}
