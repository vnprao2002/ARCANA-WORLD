package com.arcanaworld.progression;

import org.junit.jupiter.api.Test;
import static com.arcanaworld.progression.BreakthroughSummary.State.*;
import static org.junit.jupiter.api.Assertions.*;

class BreakthroughSummaryTest {
    @Test void distinguishesCapFromLaterRankAndFromAnInactiveTestWorld(){
        var max=BreakthroughSummary.describe(6,6,false,false,true,0,0,false,false,false);
        assertEquals(MAX_RANK,max.state());
        assertEquals(6,max.current());
        assertEquals(0,max.next());
        var later=BreakthroughSummary.describe(2,6,true,false,true,1000,2000,false,false,false);
        assertEquals(LATER_RANK,later.state());
        assertEquals(3,later.next());
        assertEquals(TEST_OFF,BreakthroughSummary.describe(1,4,false,true,true,800,800,true,false,false).state());
        assertEquals(DATA_UNAVAILABLE,BreakthroughSummary.describe(0,4,true,true,true,0,10,false,false,false).state());
    }

    @Test void rendersAwakeningXpAndCatalystSeparately(){
        assertEquals(NEED_AWAKENING,BreakthroughSummary.describe(1,6,true,true,false,0,1000,false,false,false).state());
        assertEquals(NEED_XP,BreakthroughSummary.describe(1,6,true,true,true,999,1000,true,true,false).state());
        assertEquals(NEED_CATALYST,BreakthroughSummary.describe(1,4,true,true,true,800,800,false,false,false).state());
    }

    @Test void acceptsTheRegistrarAsAnAlternativeWithoutMakingTheClientAuthorizeAnything(){
        var rite=BreakthroughSummary.describe(1,6,true,true,true,1000,1000,false,true,true);
        assertEquals(READY,rite.state());
        assertEquals(2,rite.next());
        assertEquals(WAIT_CONDITIONS,BreakthroughSummary.describe(1,6,true,true,true,1000,1000,false,true,false).state());
        assertEquals(READY,BreakthroughSummary.describe(1,4,true,true,true,800,800,true,false,true).state());
    }
}
