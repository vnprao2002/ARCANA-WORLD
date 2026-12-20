package com.arcanaworld.presentation;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SurfaceMapBufferTest {
    @Test void keepsOldOriginAndPixelsUntilWholeNewSweepFinishesWhileMoving() {
        var m=new SurfaceMapBuffer();
        var count=new AtomicInteger();
        for(int i=0;i<6;i++){
            m.sample(0,0,i,(x,z)->{count.incrementAndGet();return color(x,z);});
            assertEquals((i+1)*96,count.get());
            assertEquals(i==5,m.ready());
        }
        assertEquals(color(69,69),m.colorAt(23,23));
        for(int i=0;i<5;i++){
            m.sample(3+i*3,3+i*3,6+i,(x,z)->{count.incrementAndGet();return color(x,z);});
            assertEquals(0,m.originX());
            assertEquals(0,m.originZ());
            assertEquals(color(0,0),m.colorAt(0,0));
            assertEquals(color(69,69),m.colorAt(23,23));
        }
        m.sample(18,18,11,(x,z)->{count.incrementAndGet();return color(x,z);});
        assertEquals(1152,count.get());
        assertEquals(3,m.originX());
        assertEquals(3,m.originZ());
        assertEquals(color(3,3),m.colorAt(0,0));
        assertEquals(color(72,72),m.colorAt(23,23));
    }

    @Test void resetHidesOldWorldAndDiscardsPartialSweep() {
        var m=new SurfaceMapBuffer();
        for(int t=0;t<6;t++)m.sample(-3,-3,t,SurfaceMapBufferTest::color);
        m.sample(3,9,6,SurfaceMapBufferTest::color);
        m.clear();
        assertFalse(m.ready());assertEquals(SurfaceMapBuffer.UNKNOWN,m.colorAt(0,0));
        for(int t=0;t<6;t++){
            m.sample(-300,0,t,(x,z)->x==-300?SurfaceMapBuffer.UNKNOWN:color(x,z));
            assertEquals(t==5,m.ready());
        }
        assertEquals(-300,m.originX());
        assertEquals(SurfaceMapBuffer.UNKNOWN,m.colorAt(0,0));
        assertEquals(color(-297,0),m.colorAt(1,0));
    }

    @Test void idleMapRetainsExistingRefreshInterval() {
        var m=new SurfaceMapBuffer();
        for(int t=0;t<6;t++)m.sample(0,0,t,SurfaceMapBufferTest::color);
        m.sample(0,0,14,(x,z)->{throw new AssertionError("premature refresh");});
        var count=new AtomicInteger();
        m.sample(0,0,15,(x,z)->count.incrementAndGet());
        assertEquals(96,count.get());
        assertEquals(color(0,0),m.colorAt(0,0));
    }

    private static int color(int x,int z){return 100000+100*x+z;}
}
