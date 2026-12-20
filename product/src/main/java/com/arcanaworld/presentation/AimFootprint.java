package com.arcanaworld.presentation;

import java.util.ArrayList;
import java.util.List;

/** Advisory, ground-plane targeting marks; no combat collision or packet data is produced here. */
public final class AimFootprint {
    public record Point(double forward,double right){}
    public record Mark(Point from,Point to){}
    private AimFootprint(){}

    public static boolean sameSchool(String spellId,String schoolId){
        if(schoolId==null||schoolId.isBlank()||spellId==null)return false;
        String qualified=schoolId.indexOf(':')>=0?schoolId:"arcanaworld:"+schoolId;
        return qualified.startsWith("arcanaworld:")&&spellId.startsWith(qualified+"_");
    }

    /** The server's HEXAGON is fixed to the world axes; cones and rectangles retain aim heading. */
    public static boolean worldAligned(String shape){return "HEXAGON".equals(shape);}

    public static List<Mark> outline(String shape,double radius,double width,double length){
        if("GRID".equals(shape)||"RECTANGLE_ZONE".equals(shape)){
            if(width<=0||length<=0)return List.of();
            double x=length*.5,z=width*.5;
            return dashed(List.of(new Point(-x,-z),new Point(x,-z),new Point(x,z),new Point(-x,z)));
        }
        if(radius<=0)return List.of();
        int sides="HEXAGON".equals(shape)?6:24;
        var points=new ArrayList<Point>(sides);
        for(int i=0;i<sides;i++){
            double a=Math.TAU*i/sides+("HEXAGON".equals(shape)?Math.PI/6:0);
            points.add(new Point(radius*Math.cos(a),radius*Math.sin(a)));
        }
        return dashed(points);
    }

    private static List<Mark> dashed(List<Point> polygon){
        var out=new ArrayList<Mark>();
        for(int i=0;i<polygon.size();i++){
            var a=polygon.get(i);var b=polygon.get((i+1)%polygon.size());
            int markerCount=Math.clamp((int)Math.ceil(Math.hypot(b.forward-a.forward,b.right-a.right)/1.25),1,12);
            for(int j=0;j<markerCount;j++){
                double from=(j+.12)/markerCount,to=(j+.79)/markerCount;
                out.add(new Mark(lerp(a,b,from),lerp(a,b,to)));
            }
        }
        return List.copyOf(out);
    }

    private static Point lerp(Point a,Point b,double t){
        return new Point(a.forward+(b.forward-a.forward)*t,a.right+(b.right-a.right)*t);
    }
}
