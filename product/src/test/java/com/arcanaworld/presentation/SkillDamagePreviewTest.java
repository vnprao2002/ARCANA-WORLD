package com.arcanaworld.presentation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SkillDamagePreviewTest {
    @Test void thermalVortexUsesItsPeriodicRateInsteadOfZeroDirectDamage(){
        var p=new SkillDamagePreview(0,0,4,60,0,0);
        assertEquals(SkillDamagePreview.Kind.PERIODIC,p.headline());
        assertEquals(4,p.baseDps());
        assertEquals(60,p.durationTicks());
    }

    @Test void delayedOnlyAndHybridHitsStayDistinct(){
        assertEquals(SkillDamagePreview.Kind.DELAYED,new SkillDamagePreview(0,0,0,60,42,60).headline());
        assertEquals(SkillDamagePreview.Kind.HIT,new SkillDamagePreview(18,18,0,0,24,40).headline());
        assertEquals(SkillDamagePreview.Kind.NONE,new SkillDamagePreview(0,0,0,0,0,0).headline());
    }

    @Test void onlyKnownDiscretePhasesAreReportedAsDelayed(){
        assertEquals(new SkillDamagePreview.Followup(24,40),SkillDamagePreview.followup("SELF_SHATTER",24,40,0));
        assertEquals(new SkillDamagePreview.Followup(42,60),SkillDamagePreview.followup("STASIS",42,0,60));
        assertEquals(new SkillDamagePreview.Followup(30,50),SkillDamagePreview.followup("HORIZON",30,50,50));
        assertEquals(SkillDamagePreview.Followup.NONE,SkillDamagePreview.followup("BLADE_STORM",11,20,60));
        assertEquals(SkillDamagePreview.Followup.NONE,SkillDamagePreview.followup("HORIZON",30,0,80));
    }
}
