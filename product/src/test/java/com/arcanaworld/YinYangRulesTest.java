package com.arcanaworld;

import com.arcanaworld.magic.yinyang.YinYangRules;
import org.junit.jupiter.api.Test;
import static com.arcanaworld.magic.yinyang.YinYangRules.*;
import static org.junit.jupiter.api.Assertions.*;

final class YinYangRulesTest {
    private static final Context ACTIVE=new Context(true,true,false,false,false);
    @Test void ultimateIsOneDeadlineAcrossBothFormsAndSurvivesFormReset(){
        var first=admit(State.fresh(),ACTIVE,Form.YIN,4,100,6,4,true,800,165);
        assertTrue(first.accepted());assertEquals(1200,first.state().slotReadyAt(4));
        var yang=toggle(first.state(),ACTIVE,140).state();
        assertEquals(Form.YANG,yang.form());
        assertEquals(Denial.COOLDOWN,admit(yang,ACTIVE,Form.YANG,4,1199,6,4,true,800,165).denial());
        assertTrue(admit(yang,ACTIVE,Form.YANG,4,1200,6,4,true,800,165).accepted());
        assertEquals(1200,yang.resetForm().slotReadyAt(4));
        assertEquals(Form.YIN,first.commitment().spec().form());
    }
    @Test void togglingCannotBypassCastOrHardControlAndPersistsCooldown(){
        var busy=new Context(true,true,false,true,false);
        var cc=new Context(true,true,false,false,true);
        var state=toggle(State.fresh(),ACTIVE,21).state();
        assertEquals(Denial.BUSY,toggle(state,busy,40).denial());
        assertEquals(Denial.HARD_CONTROLLED,toggle(state,cc,40).denial());
        assertEquals(Denial.COOLDOWN,toggle(state.resetForm(),ACTIVE,180).denial());
        assertTrue(toggle(state.resetForm(),ACTIVE,181).accepted());
    }
    @Test void failedAdmissionsCannotMutateState(){
        var state=State.fresh();
        var stale=admit(state,ACTIVE,Form.YANG,1,0,6,4,true,800,16);
        assertEquals(Denial.STALE_FORM,stale.denial());assertSame(state,stale.state());assertNull(stale.commitment());
        assertEquals(Denial.LOCKED,admit(state,ACTIVE,Form.YIN,2,0,6,1,true,800,44).denial());
        assertEquals(Denial.INVALID_TARGET,admit(state,ACTIVE,Form.YIN,3,0,6,4,false,800,70).denial());
        assertEquals(Denial.NO_MANA,admit(state,ACTIVE,Form.YIN,3,0,6,4,true,69,70).denial());
    }
    @Test void skillIdsAreDistinctButBudgetAndCanonicalProgressionGateAreSlotShared(){
        var ids=new java.util.HashSet<String>();
        for(int slot=1;slot<=4;slot++){
            var yin=YinYangRules.skill(Form.YIN,slot);var yang=YinYangRules.skill(Form.YANG,slot);
            assertTrue(ids.add(yin.id()));assertTrue(ids.add(yang.id()));
            assertNotEquals(yin.shape(),yang.shape());
            assertEquals(yin.mana(),yang.mana());assertEquals(yin.cooldown(),yang.cooldown());
            assertTrue(yin.available(Math.min(slot,3),slot));assertTrue(yang.available(Math.min(slot,3),slot));
            assertFalse(yin.available(7,slot));assertFalse(yang.available(6,5));
        }
        assertEquals(8,ids.size());assertEquals("arcanaworld:yin_yang_ultimate",deadlineKey(4));
    }
}
