package com.arcanaworld.presentation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GrimoireIndexTest {
    @Test void standardSpreadShowsAll17ChaptersWithoutPaging(){
        assertTrue(GrimoireIndex.spread(408,189,17));
        var g=GrimoireIndex.fit(384,189,17,true);
        assertEquals(2,g.columns());assertEquals(1,g.pages());
        assertTrue(g.pageSize()>=17);
        assertTrue(2+(g.rows()-1)*GrimoireIndex.STEP+17<=189);
    }
    @Test void crampedContentsPaginatesWithoutLosingLastChapter(){
        assertFalse(GrimoireIndex.spread(354,143,17));
        var g=GrimoireIndex.fit(153,64,17,false);
        assertEquals(2,g.columns());assertEquals(3,g.rows());assertEquals(3,g.pages());
        assertEquals(12,g.start(g.pageFor(16)));
        assertTrue(g.pageFor(16)<g.pages());
        assertTrue(2+(g.rows()-1)*GrimoireIndex.STEP+17<=64);
    }
    @Test void gridStillWorksInASingleColumn(){
        var g=GrimoireIndex.fit(99,51,17,false);
        assertEquals(1,g.columns());assertEquals(2,g.rows());
        for(int i=0;i<17;i++){
            int page=g.pageFor(i);
            assertTrue(g.start(page)<=i&&i<g.start(page)+g.pageSize());
        }
    }
}
