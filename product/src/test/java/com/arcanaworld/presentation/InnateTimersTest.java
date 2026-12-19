package com.arcanaworld.presentation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.arcanaworld.presentation.InnateTimers.Manual.*;

class InnateTimersTest {
    @Test void shadowShowsBothTimersEvenWhenOnlyOneIsRunning(){
        assertEquals(new InnateTimers(SWITCH,0,true,221),InnateTimers.from("arcanaworld:shadow","STANCE",221,0));
        assertEquals(new InnateTimers(SWITCH,101,true,0),InnateTimers.from("arcanaworld:shadow","STANCE",0,101));
        assertEquals(new InnateTimers(SWITCH,99,true,222),InnateTimers.from("arcanaworld:shadow","STANCE",222,99));
        assertEquals(new InnateTimers(SWITCH,0,true,0),InnateTimers.from("arcanaworld:shadow","STANCE",0,0));
    }
    @Test void soundShowsOnlyItsManualActivationTimer(){
        assertEquals(new InnateTimers(ACTIVATE,119,false,0),InnateTimers.from("arcanaworld:sound","STANCE",119,999));
        assertEquals(new InnateTimers(ACTIVATE,0,false,0),InnateTimers.from("arcanaworld:sound","STANCE",0,100));
    }
    @Test void otherStancesAndAutomaticPassivesRetainTheirDistinctSources(){
        assertEquals(new InnateTimers(SWITCH,99,false,0),InnateTimers.from("arcanaworld:metal","STANCE",200,99));
        assertEquals(new InnateTimers(NONE,200,false,0),InnateTimers.from("arcanaworld:light","CONDITIONAL",200,99));
        assertEquals(new InnateTimers(NONE,0,false,0),InnateTimers.from("arcanaworld:wind","ALWAYS",-11,-7));
    }
    @Test void compressedHudReadoutCannotRoundPositiveCooldownToReady(){
        assertEquals("+",InnateTimers.compactSeconds(0));assertEquals("1",InnateTimers.compactSeconds(1));
        assertEquals("1",InnateTimers.compactSeconds(20));assertEquals("2",InnateTimers.compactSeconds(21));
    }
}
