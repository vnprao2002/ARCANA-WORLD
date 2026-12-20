package com.arcanaworld;

import com.arcanaworld.magic.MagicSchool;
import com.arcanaworld.persistence.PlayerArcanaStore;
import com.arcanaworld.player.PlayerArcana;
import com.arcanaworld.progression.CultivationAuraRules;
import com.arcanaworld.progression.CultivationRules;
import com.arcanaworld.progression.ProgressionPlaytest;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class MeditationAllowanceTest {
    @TempDir Path scratch;

    private static PlayerArcana player(){
        return PlayerArcana.unregistered().awaken(List.of(MagicSchool.ICE,MagicSchool.WATER));
    }
    private static PlayerArcana sit(PlayerArcana state,int ticks){
        for(int i=0;i<ticks;i++)state=ProgressionPlaytest.meditationTick(state);
        return state;
    }

    @Test void seatedBudgetSurvivesInterruptedSessionsAndBoundsBothAwards(){
        var firstMat=sit(player(),5800);
        var rested=firstMat.with(70,firstMat.cooldowns(),firstMat.schools(),-160,0);
        assertEquals(5800,rested.meditationTicks());
        assertEquals(180_000,rested.coreExperienceMilli());
        assertEquals(2.5,CultivationAuraRules.regenerationMultiplier(true,true,rested.meditationTicks()));

        var secondMat=sit(rested,200);
        assertEquals(200_000,secondMat.coreExperienceMilli());
        assertEquals(1.75,CultivationAuraRules.regenerationMultiplier(true,true,secondMat.meditationTicks()));
        assertEquals(1.5,CultivationAuraRules.regenerationMultiplier(true,false,secondMat.meditationTicks()));

        var exhausted=sit(secondMat,6000);
        assertEquals(300_000,exhausted.coreExperienceMilli());
        assertEquals(1.0,CultivationAuraRules.regenerationMultiplier(true,true,exhausted.meditationTicks()));
        assertSame(exhausted,sit(exhausted,600));
    }

    @Test void reconnectKeepsHalfMinuteBoundaryAndOnlyActiveKillRestoresAllowance() throws Exception {
        var store=new PlayerArcanaStore(scratch.resolve("meditating.json"));
        store.save(sit(player(),6599));
        var restored=store.load();
        assertEquals(6599,restored.meditationTicks());
        var pulse=sit(restored,1);
        assertEquals(restored.coreExperienceMilli()+10_000,pulse.coreExperienceMilli());

        var periodic=ProgressionPlaytest.awardHostileKill(pulse,false);
        assertEquals(pulse.meditationTicks(),periodic.meditationTicks());
        assertEquals(pulse.coreExperienceMilli()+20_000,periodic.coreExperienceMilli());
        var atCap=periodic.awardCore(1_000_000,CultivationRules.Source.HOSTILE_KILL);
        var refreshed=ProgressionPlaytest.awardHostileKill(atCap,true);
        assertEquals(0,refreshed.meditationTicks());
        assertEquals(atCap.coreExperienceMilli(),refreshed.coreExperienceMilli());
        assertEquals(2.0,CultivationAuraRules.regenerationMultiplier(true,false,refreshed.meditationTicks()));
    }

    @Test void deathSchoolSwitchAndBreakthroughDoNotResetAllowance(){
        var used=sit(player(),450);
        assertEquals(450,used.cultivationDeath(false).meditationTicks());
        assertEquals(450,used.selectSchool(MagicSchool.WATER.id(),20).meditationTicks());
        assertEquals(450,used.advanceCultivation(null,1,2).orElseThrow().meditationTicks());
        assertEquals(0,sit(PlayerArcana.fullSkillFixture(MagicSchool.ICE),600).meditationTicks());
    }
}
