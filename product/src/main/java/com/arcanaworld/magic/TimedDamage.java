package com.arcanaworld.magic;

/** Whole-second pulses plus the documented fractional tail. No damage after expiry. */
public final class TimedDamage {
    private TimedDamage(){}
    public static int pulseTicks(int age,int duration){
        return pulseTicks(age,duration,20);
    }
    public static int pulseTicks(int age,int duration,int spacing){
        if(spacing<=0)throw new IllegalArgumentException("Positive pulse spacing required");
        if(age<=0||age>duration)return 0;
        int remainder=age%spacing;
        if(remainder==0)return spacing;
        return age==duration?remainder:0;
    }
}
