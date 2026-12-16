package com.arcanaworld.vfx;

/** World-local tapered flame blade inside the canonical1.5x1.5x4 volume; no camera inputs. */
public final class SlashSweepGeometry {
    public record Point(double lateral,double vertical,double forward) {}
    public record Section(Point outer,Point inner) {}
    private static double unit(double value){return Math.max(0,Math.min(1,value));}
    private static double smooth(double value){double x=unit(value);return x*x*(3-2*x);}
    public static Section section(double progress,double age,double halfWidth){
        double p=unit(progress),turn=smooth(age/4),taper=Math.pow(Math.max(0,Math.sin(Math.PI*p)),.7);
        double angle=Math.toRadians(145-190*p-35*turn);
        double radius=.70-.025*(.5+.5*Math.sin(p*37+Math.floor(age/2)*2))*taper;
        double inner=Math.max(0,radius-2*Math.max(0,Math.min(.22,halfWidth))*taper);
        double depth=.9+2.6*turn+.12*Math.sin(Math.PI*p);
        return new Section(new Point(radius*Math.cos(angle),radius*Math.sin(angle),depth),new Point(inner*Math.cos(angle),inner*Math.sin(angle),depth));
    }
    public static Point point(double progress){return section(progress,0,.22).outer();}
    /** Reveal the coherent blade quickly; do not replace it with a short travelling trail window. */
    public static double head(double age){return unit((age+.25)/1.25);}
    public static double tail(double age){return 0;}
    public static double opacity(double age){return age<0?0:1-unit((age-3)/5);}
    private SlashSweepGeometry(){}
}
