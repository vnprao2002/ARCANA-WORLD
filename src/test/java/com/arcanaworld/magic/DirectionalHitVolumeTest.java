package com.arcanaworld.magic;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DirectionalHitVolumeTest {
    @Test void forwardRangeWidthAndHeightAreIndependent(){
        var v=new DirectionalHitVolume(0,0,0,0,0,1,1.5,1.5,4);
        assertTrue(v.intersects(-.2,-.2,3.9,.2,.2,4.1));
        assertFalse(v.intersects(-.2,-.2,4.01,.2,.2,4.5));
        assertFalse(v.intersects(.76,-.2,1,1,.2,2));
        assertFalse(v.intersects(-.2,.76,1,.2,1,2));
        assertFalse(v.intersects(-.2,-.2,-1,.2,.2,-.01));
    }
    @Test void rotatedVolumeRejectsBroadphaseCorner(){
        var v=new DirectionalHitVolume(0,0,0,1,0,1,1.5,1.5,4);
        assertTrue(v.intersects(1.8,-.1,1.8,2.2,.1,2.2));
        assertFalse(v.intersects(2.7,-.1,.1,3,.1,.4));
    }
    @Test void verticalAndScaledAimHaveStableGeometry(){
        var v=new DirectionalHitVolume(0,0,0,0,9,0,1.5,1.5,4);
        assertTrue(v.intersects(-.1,2,-.1,.1,3,.1));
        assertFalse(v.intersects(-.1,4.1,-.1,.1,5,.1));
        assertThrows(IllegalArgumentException.class,()->new DirectionalHitVolume(0,0,0,0,0,0,1,1,1));
        assertThrows(IllegalArgumentException.class,()->new DirectionalHitVolume(0,0,0,1,0,0,-1,1,1));
    }
}
