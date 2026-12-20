package com.arcanaworld.presentation;

/** Display-only values from an authoritative skill row. These are not target-specific damage predictions. */
public record SkillDamagePreview(double hit,double baseHit,double baseDps,int durationTicks,double burst,int burstDelayTicks) {
    public record Followup(double baseDamage,int delayTicks) {
        public static final Followup NONE=new Followup(0,0);
    }
    public enum Kind { HIT, PERIODIC, DELAYED, NONE }

    public Kind headline(){
        if(hit>0)return Kind.HIT;
        if(baseDps>0)return Kind.PERIODIC;
        if(burst>0&&burstDelayTicks>0)return Kind.DELAYED;
        return Kind.NONE;
    }

    /** Only list discrete, timed second hits confirmed in SpellShapes. Not every secondary is a hit. */
    public static Followup followup(String shape,double secondary,int secondaryDelay,int duration){
        int delay=switch(shape){
            case "SELF_SHATTER","HORIZON"->secondaryDelay;
            case "STASIS"->duration;
            default->0;
        };
        return Double.isFinite(secondary)&&secondary>0&&delay>0?new Followup(secondary,delay):Followup.NONE;
    }
}
