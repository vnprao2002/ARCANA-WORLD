package com.arcanaworld.progression;

import com.arcanaworld.magic.MagicSchool;
import com.arcanaworld.player.PlayerArcana;
import java.util.*;

/** Owner-approved December 18 test rules. None is an implicit production default. */
public final class ProgressionPlaytest {
    private ProgressionPlaytest(){}
    public static final long KILL_CORE_MILLI=20_000, HIT_ELEMENT_MILLI=20_000, MEDITATION_HALF_MINUTE_MILLI=20_000;
    public static final int MEDITATION_PERIOD=600;
    private static final AwakeningRules.Config AWAKENING=rules();
    private static AwakeningRules.Config rules(){
        var schools=new EnumMap<MagicSchool,Long>(MagicSchool.class);
        // Per-tier totals are 4200,1200,480,120; equal per school within each tier.
        for(var school:MagicSchool.values())schools.put(school,switch(school.tier()){
            case 1->840L;case 2->240L;case 3->120L;case 4->40L;default->throw new IllegalArgumentException("Unknown school tier");
        });
        return new AwakeningRules.Config(schools,Map.of(1,964L,2,20L,3,10L,4,5L,5,1L));
    }
    public static List<MagicSchool> schools(long worldSeed,UUID player){
        // Tied to the world and account, so disconnecting before reading the result is not a reroll.
        long seed=worldSeed^player.getMostSignificantBits()^Long.rotateLeft(player.getLeastSignificantBits(),27)^0xa08f39ceb90782d1L;
        return AwakeningRules.draw(AWAKENING,new java.util.SplittableRandom(seed));
    }
    public static long elementalThreshold(int rank,int schools){
        if(schools<1||schools>5)throw new IllegalArgumentException("Invalid awakened school count");
        // File 02 locks 1/1.5; the decision log's temporary linear table is playtest-only.
        return CultivationRules.elementalThresholdMilli(rank,1+.5*(schools-1),1);
    }
    /** Called after the authoritative cast adapter qualifies a unique hit. */
    public static PlayerArcana awardElementalHit(PlayerArcana state,String school){
        var track=state.schools().get(school);
        if(track==null||track.elementalRealm()>=4||state.fixture())return state;
        return state.awardElement(school,HIT_ELEMENT_MILLI,
            elementalThreshold(track.elementalRealm(),state.schools().size()),CultivationRules.Source.SAME_SCHOOL_CAST);
    }
    /** Seated time and any award travel together in the normal player aggregate. */
    public static PlayerArcana meditationTick(PlayerArcana state){
        if(state.fixture()||state.schools().isEmpty()||state.meditationTicks()>=CultivationAuraRules.END_BONUS_TICKS)return state;
        int elapsed=state.meditationTicks()+1;
        long award=meditationAward(elapsed);
        var advanced=state.withMeditationTicks(elapsed);
        return award==0?advanced:advanced.awardCore(award,CultivationRules.Source.MEDITATION);
    }
    /** The event adapter qualifies the kill; a passive/periodic kill can keep its existing XP without a reset. */
    public static PlayerArcana awardHostileKill(PlayerArcana state,boolean activePlay){
        var awarded=state.awardCore(KILL_CORE_MILLI,CultivationRules.Source.HOSTILE_KILL);
        return activePlay&&!state.fixture()&&!state.schools().isEmpty()?awarded.withMeditationTicks(0):awarded;
    }
    public static long meditationAward(long running){
        if(running<=0||running%MEDITATION_PERIOD!=0||running>CultivationAuraRules.END_BONUS_TICKS)return 0;
        return running<=CultivationAuraRules.THROTTLE_TICKS?MEDITATION_HALF_MINUTE_MILLI:MEDITATION_HALF_MINUTE_MILLI/2;
    }
}
