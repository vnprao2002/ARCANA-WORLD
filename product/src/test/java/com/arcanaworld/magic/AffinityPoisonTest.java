package com.arcanaworld.magic;

import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AffinityPoisonTest {
    private static final UUID FIRST=UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SECOND=UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID CAST_A=UUID.fromString("00000000-0000-0000-0000-000000000011");
    private static final UUID CAST_B=UUID.fromString("00000000-0000-0000-0000-000000000012");
    private static final String SKILL_A="arcanaworld:poison_acid_spit";
    private static final String SKILL_B="arcanaworld:poison_miasma_veil";

    @Test void weakerCastCannotExtendOrStealTheLiveStrongerSlot(){
        var old=SpellAilments.arbitrate(null,FIRST,CAST_A,SKILL_A,2,100,60);
        var weaker=SpellAilments.arbitrate(old,SECOND,CAST_B,SKILL_B,.5,134,120);
        assertSame(old,weaker);
        assertEquals(160,weaker.until());
        assertEquals(120,weaker.next());
        assertEquals(FIRST,weaker.owner());
        assertEquals(CAST_A,weaker.cast());
        assertEquals(SKILL_A,weaker.skill());
    }

    @Test void strongerOrLongerEqualCastPreservesCadenceButOwnsOnlyItsOwnLease(){
        var old=SpellAilments.arbitrate(null,FIRST,CAST_A,SKILL_A,.5,100,60);
        assertSame(old,SpellAilments.arbitrate(old,SECOND,CAST_B,SKILL_B,.5,110,25));
        var equal=SpellAilments.arbitrate(old,SECOND,CAST_B,SKILL_B,.5,110,60);
        assertEquals(170,equal.until());
        assertEquals(120,equal.next());
        assertEquals(SECOND,equal.owner());
        var stronger=SpellAilments.arbitrate(old,SECOND,CAST_B,SKILL_B,1,110,30);
        assertEquals(140,stronger.until());
        assertEquals(120,stronger.next());
        assertEquals(CAST_B,stronger.cast());
        assertEquals(SKILL_B,stronger.skill());
    }

    @Test void aNewCastAtOrAfterDeadlineStartsFreshForNewCaster(){
        var old=SpellAilments.arbitrate(null,FIRST,CAST_A,SKILL_A,2,100,60);
        assertTrue(old.due(160)); // The untouched slot can still deliver its last scheduled pulse.
        assertFalse(old.due(161));
        var fresh=SpellAilments.arbitrate(old,SECOND,CAST_B,SKILL_B,.5,160,60);
        assertEquals(SECOND,fresh.owner());assertEquals(CAST_B,fresh.cast());assertEquals(.5,fresh.dps());
        assertEquals(180,fresh.next());assertEquals(220,fresh.until());
        assertFalse(fresh.due(160));
        assertEquals(230,SpellAilments.arbitrate(old,SECOND,CAST_B,SKILL_B,.5,210,60).next());
    }

    @Test void vanillaPoisonSuppressesDamageWithoutBankingADelayedPulse(){
        var old=SpellAilments.arbitrate(null,FIRST,CAST_A,SKILL_A,.5,100,60);
        assertTrue(old.due(120));
        assertFalse(old.canDamage(120,true));
        var after=old.afterPulse(120);
        assertEquals(140,after.next());
        assertFalse(after.canDamage(121,false));
        assertTrue(after.canDamage(140,false));
    }

    @Test void poisonSlotStillRoundTripsTheExistingNbtJsonFields(){
        var old=SpellAilments.arbitrate(null,FIRST,CAST_A,SKILL_A,.5,100,60);
        var gson=new Gson();
        String raw=gson.toJson(old);
        assertEquals(Set.of("owner","cast","skill","dps","until","next"),JsonParser.parseString(raw).getAsJsonObject().keySet());
        assertEquals(old,gson.fromJson(raw,SpellAilments.Poison.class));
    }
}
