package com.arcanaworld.combat;

/** Lateral displacement needed to clear a corridor, measured from the cast's center line. */
public final class SweepMotion {
    private SweepMotion(){}
    public static double lateralEjection(double offset,double corridorWidth,double targetWidth){
        if(!Double.isFinite(offset)||!Double.isFinite(corridorWidth)||!Double.isFinite(targetWidth)||corridorWidth<=0||targetWidth<=0)
            throw new IllegalArgumentException("Invalid swept corridor");
        return (offset<0?-1:1)*Math.max(0,(corridorWidth+targetWidth)/2-Math.abs(offset));
    }
}
