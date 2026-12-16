package com.arcanaworld.vfx;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SlashSweepGeometryTest {
    @Test void bladeAndOuterFlameStayInsideTheAuthoritativeFootprint(){
        for(int i=0;i<=100;i++){
            var point=SlashSweepGeometry.point(i/100.0);
            double basisLength=Math.sqrt(.57*.57+.82*.82+.15*.15);
            assertTrue(Math.abs(point.lateral())+.22*.57/basisLength<=.75);
            assertTrue(Math.abs(point.vertical())+.22*.82/basisLength<=.75);
            assertTrue(point.forward()>=0&&point.forward()+.22*.15/basisLength<=4);
        }
    }
    @Test void theTipTraversesWorldSpaceInsteadOfScalingAStationaryPicture(){
        var start=SlashSweepGeometry.point(0);var middle=SlashSweepGeometry.point(.5);var end=SlashSweepGeometry.point(1);
        assertTrue(end.lateral()-start.lateral()>1);
        assertTrue(start.vertical()-end.vertical()>.8);
        assertTrue(middle.forward()-start.forward()>2);
        assertTrue(SlashSweepGeometry.head(2)>SlashSweepGeometry.head(0));
    }
    @Test void trailingSegmentShrinksAndExpiresRatherThanLeavingAFullStamp(){
        for(double age=0;age<=8;age+=.25){assertTrue(SlashSweepGeometry.tail(age)<=SlashSweepGeometry.head(age));assertTrue(SlashSweepGeometry.opacity(age)>=0);}
        assertEquals(SlashSweepGeometry.head(8),SlashSweepGeometry.tail(8));
        assertEquals(0,SlashSweepGeometry.opacity(8));
    }
}
