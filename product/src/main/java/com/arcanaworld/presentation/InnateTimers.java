package com.arcanaworld.presentation;

/** Interprets the two existing server countdowns without merging distinct gates. */
public record InnateTimers(Manual manual,long primaryTicks,boolean separateProc,long procTicks) {
    public enum Manual { NONE, SWITCH, ACTIVATE }
    public static InnateTimers from(String school,String passiveType,long passiveTicks,long stanceTicks){
        long passive=Math.max(0,passiveTicks),stance=Math.max(0,stanceTicks);
        if("arcanaworld:sound".equals(school))return new InnateTimers(Manual.ACTIVATE,passive,false,0);
        if("arcanaworld:shadow".equals(school))return new InnateTimers(Manual.SWITCH,stance,true,passive);
        if("STANCE".equals(passiveType))return new InnateTimers(Manual.SWITCH,stance,false,0);
        return new InnateTimers(Manual.NONE,passive,false,0);
    }
    public static String compactSeconds(long ticks){
        return ticks<=0?"+":Long.toString(1+(ticks-1)/20);
    }
}
