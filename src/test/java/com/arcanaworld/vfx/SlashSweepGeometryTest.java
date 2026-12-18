package com.arcanaworld.vfx;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SlashSweepGeometryTest {
    @Test void everyBladeVertexStaysInAuthoritativeVolumeThroughoutItsLifetime(){
        for(double age=0;age<=8;age+=.25)for(int i=0;i<=100;i++)for(double width:new double[]{.12,.22}){
            var section=SlashSweepGeometry.section(i/100.0,age,width);
            for(var point:new SlashSweepGeometry.Point[]{section.outer(),section.inner()}){
                assertTrue(Math.abs(point.lateral())<=.75&&Math.abs(point.vertical())<=.75);
                assertTrue(point.forward()>=0&&point.forward()<=4);
            }
        }
    }
    @Test void mainSilhouetteIsAContinuousWideCrescentRatherThanShortTrailFragments(){
        double minX=1,maxX=-1,minY=1,maxY=-1;
        for(int i=0;i<=100;i++){var point=SlashSweepGeometry.section(i/100.0,2,.22).outer();minX=Math.min(minX,point.lateral());maxX=Math.max(maxX,point.lateral());minY=Math.min(minY,point.vertical());maxY=Math.max(maxY,point.vertical());}
        assertTrue(maxX-minX>1&&maxY-minY>1);
        assertEquals(1,SlashSweepGeometry.head(1));assertEquals(0,SlashSweepGeometry.tail(3.5));
        var band=SlashSweepGeometry.section(.5,2,.22);assertTrue(Math.hypot(band.outer().lateral()-band.inner().lateral(),band.outer().vertical()-band.inner().vertical())>.4);
    }
    @Test void bladeMovesForwardAndRotatesWhileTaperedTipsRemainConnected(){
        var a=SlashSweepGeometry.section(.5,0,.22).outer();var b=SlashSweepGeometry.section(.5,4,.22).outer();
        assertTrue(b.forward()-a.forward()>1);
        assertTrue(Math.hypot(a.lateral()-b.lateral(),a.vertical()-b.vertical())>.3);
        for(double p:new double[]{0,1}){var tip=SlashSweepGeometry.section(p,2,.22);assertEquals(tip.outer().lateral(),tip.inner().lateral(),1e-8);assertEquals(tip.outer().vertical(),tip.inner().vertical(),1e-8);}
    }
    @Test void aftermathFadesAndDoesNotLeaveAStationaryStamp(){assertEquals(0,SlashSweepGeometry.opacity(8));assertTrue(SlashSweepGeometry.opacity(5)<SlashSweepGeometry.opacity(3));}
}
