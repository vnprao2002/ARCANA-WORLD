package com.arcanaworld;

import com.arcanaworld.magic.CastArchetype;
import com.arcanaworld.magic.CastLifecycle;
import com.arcanaworld.magic.MagicSchool;
import com.arcanaworld.magic.SpellSpec;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CastStorageCancellationTest {
    private static final CastLifecycle.Cause LOSS=CastLifecycle.Cause.STORAGE_UNAVAILABLE;

    private static CastLifecycle cast(CastLifecycle.Mode mode){
        var spec=new SpellSpec("arcanaworld:fire_test",MagicSchool.FIRE,4,24,100,200,
            List.of(CastArchetype.values()[0]),"test","test","test","test","test");
        return new CastLifecycle(UUID.randomUUID(),spec,mode,100,100,200);
    }

    @Test void storageLossDuringSkyfallWindupDoesNotBorrowItsOrdinaryInterruptRefund(){
        var cast=cast(CastLifecycle.Mode.SKYFALL);
        var result=cast.interrupt(LOSS,104);
        assertTrue(result.cancelled());
        assertTrue(result.cancelUnfired());
        assertFalse(result.discardOwnedEffects());
        assertEquals(0,result.manaRefund());
        assertEquals(300,result.cooldownEnd());
        assertEquals(300,cast.readyAt());
        assertEquals(CastLifecycle.Phase.CANCELLED,cast.phase());
        assertFalse(cast.release(124));
        assertFalse(cast.interrupt(LOSS,125).cancelled());
    }

    @Test void storageLossStopsUnfiredSequenceButDoesNotUndoItsFirstRelease(){
        var cast=cast(CastLifecycle.Mode.SEQUENTIAL);
        assertTrue(cast.release(124));
        assertTrue(cast.nextEmission(124,4));
        var result=cast.interrupt(LOSS,125);
        assertTrue(result.cancelled());
        assertTrue(result.cancelUnfired());
        assertFalse(result.discardOwnedEffects());
        assertEquals(0,result.manaRefund());
        assertEquals(300,result.cooldownEnd());
        assertFalse(cast.nextEmission(126,4));
    }

    @Test void storageLossDoesNotShortenAnInstantCastCooldownOrRewindACompletedCast(){
        var instant=cast(CastLifecycle.Mode.INSTANT);
        var blocked=instant.interrupt(LOSS,107);
        assertEquals(300,blocked.cooldownEnd());
        assertEquals(0,blocked.manaRefund());
        var complete=cast(CastLifecycle.Mode.ZONE);
        assertTrue(complete.release(124));complete.finishEmission();
        var done=complete.interrupt(LOSS,125);
        assertFalse(done.cancelled());
        assertFalse(done.discardOwnedEffects());
        assertEquals(300,done.cooldownEnd());
        assertEquals(CastLifecycle.Phase.COMPLETE,complete.phase());
    }

    @Test void normalEarlyHardControlKeepsItsExistingRefundAndReducedCooldown(){
        var cast=cast(CastLifecycle.Mode.SKYFALL);
        var early=cast.interrupt(CastLifecycle.Cause.HARD_CC,104);
        assertTrue(early.cancelled());
        assertEquals(50,early.manaRefund());
        assertEquals(160,early.cooldownEnd());
    }
}
