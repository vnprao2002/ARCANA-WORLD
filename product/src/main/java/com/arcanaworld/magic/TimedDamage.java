package com.arcanaworld.magic;

/** Whole-second pulses plus the documented fractional tail. No damage after expiry. */
public final class TimedDamage {
    private TimedDamage(){}
    public static int pulseTicks(int age,int duration){
        if(age<=0||age>duration)return 0;
        int remainder=age%20;
        if(remainder==0)return 20;
        return age==duration?remainder:0;
    }
}
