package com.arcanaworld;

import com.arcanaworld.combat.TerrainMotion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TerrainMotionTest {
    @Test void dashOnlyContinuesAfterActualMovementAndNeverExtendsOnCollision(){
        var zero=TerrainMotion.dash(10,.5,0);
        assertFalse(zero.moved());assertFalse(zero.continueAfterContact());assertEquals(10,zero.remaining());
        var wall=TerrainMotion.dash(10,.5,.18);
        assertTrue(wall.moved());assertFalse(wall.continueAfterContact());
        assertEquals(9.82,wall.remaining(),1e-8);
        assertFalse(TerrainMotion.dash(10,.5,4).moved());  // external teleport, not a dash contact
        double travel=10;
        for(int i=0;i<20;i++)travel=TerrainMotion.dash(travel,.5,.5).remaining();
        assertEquals(0,travel);
    }
    @Test void spikeSegmentsAreAdjacentAndClipTheLastFractionalBlock(){
        double ending=0;
        for(int i=0;i<16;i++){
            var slice=TerrainMotion.earthSlice(i,15.35);
            assertEquals(ending,slice.start(),1e-9);
            assertTrue(slice.length()<=1);
            ending=slice.end();
        }
        assertEquals(15.35,ending,1e-9);
        assertEquals(0,TerrainMotion.earthSlice(16,15.35).length(),1e-9);
    }
    @Test void allFourPhasesCompleteOneSharedOrbitWithoutDrift(){
        for(int n=0;n<4;n++){
            var first=TerrainMotion.child(n,4,0,80,3);
            var end=TerrainMotion.child(n,4,80,80,3);
            var next=TerrainMotion.child((n+1)%4,4,0,80,3);
            var quarter=TerrainMotion.child(n,4,20,80,3);
            assertEquals(3,Math.hypot(first.x(),first.z()),1e-9);
            assertEquals(first.x(),end.x(),1e-9);assertEquals(first.z(),end.z(),1e-9);
            assertEquals(next.x(),quarter.x(),1e-9);assertEquals(next.z(),quarter.z(),1e-9);
        }
    }
}
