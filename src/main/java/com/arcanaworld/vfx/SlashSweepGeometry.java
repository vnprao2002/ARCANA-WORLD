package com.arcanaworld.vfx;

/** World-local blade trajectory in the canonical 1.5 x 1.5 x 4 slash volume. No camera inputs. */
public final class SlashSweepGeometry {
    public record Point(double lateral,double vertical,double forward) {}
    private static double unit(double value){return Math.max(0,Math.min(1,value));}
    public static Point point(double progress){
        double p=unit(progress),smooth=p*p*(3-2*p);
        return new Point(-.62+1.24*smooth,.35-.9*smooth,.75+2.75*Math.sin(Math.PI*smooth));
    }
    public static double head(double age){return unit((age+1)/4);}
    public static double tail(double age){double head=head(age);return Math.max(0,head-.35*(1-unit((age-4)/4)));}
    public static double opacity(double age){return age<0?0:1-unit((age-4)/4);}
    private SlashSweepGeometry(){}
}
