package com.arcanaworld.combat;

/** Spatial schedules used by the authoritative terrain executors. Units are Minecraft blocks. */
public final class TerrainMotion {
    private static final double EPS=.015;
    private TerrainMotion(){}
    public record DashStep(double remaining,boolean moved,boolean continueAfterContact){}
    public record EarthSlice(double start,double end){ public double length(){return end-start;} }
    public record Point(double x,double z){}

    /** The real movement can be shorter than the requested slice because of block collision. */
    public static DashStep dash(double remaining,double requested,double travelled){
        if(!Double.isFinite(remaining)||!Double.isFinite(requested)||!Double.isFinite(travelled)
                ||remaining<0||requested<0||travelled<0||requested>remaining+1e-7)throw new IllegalArgumentException("dash displacement");
        if(travelled<EPS||travelled>requested+.085)return new DashStep(remaining,false,false);
        double left=Math.max(0,remaining-travelled);
        return new DashStep(left,true,travelled>=requested-.025&&left>EPS);
    }

    public static EarthSlice earthSlice(int step,double range){
        if(step<0||!Double.isFinite(range)||range<=0)throw new IllegalArgumentException("spike line");
        return new EarthSlice(Math.min(step,range),Math.min((long)step+1,range));
    }

    /** Each child makes one circuit for the duration of the parent cast. */
    public static Point child(int index,int count,int age,int duration,double radius){
        if(index<0||index>=count||age<0||age>duration||duration<=0||!Double.isFinite(radius)||radius<0)
            throw new IllegalArgumentException("vortex motion");
        double angle=(age/(double)duration+index/(double)count)*Math.TAU;
        return new Point(Math.cos(angle)*radius,Math.sin(angle)*radius);
    }
}
