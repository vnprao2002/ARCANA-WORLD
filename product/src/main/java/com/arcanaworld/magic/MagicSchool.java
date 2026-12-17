package com.arcanaworld.magic;

import java.util.Arrays;
import java.util.Locale;

/** File03 school identity is independent of progression stage and Mastery level. */
public enum MagicSchool {
    FIRE(1,PassiveType.ALWAYS), WATER(1,PassiveType.CONDITIONAL), EARTH(1,PassiveType.CONDITIONAL),
    WIND(1,PassiveType.ALWAYS), PLANT(1,PassiveType.CONDITIONAL),
    LIGHTNING(2,PassiveType.ACCUMULATION), ICE(2,PassiveType.CONDITIONAL), METAL(2,PassiveType.STANCE),
    POISON(2,PassiveType.ALWAYS), LIGHT(2,PassiveType.CONDITIONAL),
    SHADOW(3,PassiveType.STANCE), SOUND(3,PassiveType.STANCE), BLOOD(3,PassiveType.CONDITIONAL), GRAVITY(3,PassiveType.STANCE),
    SPATIAL(4,PassiveType.ALWAYS), CHRONO(4,PassiveType.ACCUMULATION), CHAOS(4,PassiveType.ACCUMULATION);
    public enum PassiveType { ALWAYS, STANCE, CONDITIONAL, ACCUMULATION }
    private final int tier;
    private final PassiveType passive;
    MagicSchool(int tier,PassiveType passive){this.tier=tier;this.passive=passive;}
    public int tier(){return tier;}
    public PassiveType passiveType(){return passive;}
    public String id(){return "arcanaworld:"+name().toLowerCase(Locale.ROOT);}
    public static MagicSchool byId(String id){return Arrays.stream(values()).filter(s->s.id().equals(id)).findFirst()
        .orElseThrow(()->new IllegalArgumentException("Unknown school: "+id));}
}
