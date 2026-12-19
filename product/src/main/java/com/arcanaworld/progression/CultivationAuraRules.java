package com.arcanaworld.progression;

/** File06: four blocks in 3D, one incense bonus, fixed five-minute burn and meditation anti-AFK. */
public final class CultivationAuraRules {
    public static final int RANGE=4, BURN_TICKS=6_000, THROTTLE_TICKS=6_000, END_BONUS_TICKS=12_000;
    private CultivationAuraRules(){}

    public static boolean withinRange(int dx,int dy,int dz){
        return Math.abs((long)dx)<=RANGE&&Math.abs((long)dy)<=RANGE&&Math.abs((long)dz)<=RANGE
            &&dx*dx+dy*dy+dz*dz<=RANGE*RANGE;
    }
    public static boolean burning(long endTick,long now){
        return endTick>0&&now>=0&&now<endTick;
    }
    public static double regenerationMultiplier(boolean activeMeditation,boolean hasIncense,long elapsed){
        if(!activeMeditation||elapsed<0||elapsed>=END_BONUS_TICKS)return 1;
        double scale=elapsed<THROTTLE_TICKS?1:.5;
        // One optional incense is a boolean, not a counter. Cap the total bonus at +150%.
        return 1+Math.min(1.5,(1+(hasIncense?.5:0))*scale);
    }
}
