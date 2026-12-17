package com.arcanaworld;
import com.arcanaworld.magic.CastState;
import com.arcanaworld.magic.SkillDefinition;
import com.arcanaworld.magic.EffectiveSkill;
import com.arcanaworld.progression.SchoolMastery;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CastStateTest {
    private final EffectiveSkill skill = EffectiveSkill.resolve(SkillCatalogTest.fixture(),
            new SchoolMastery("arcanaworld:fire", 1, 0, java.util.Map.of()), 0);
    @Test void insufficientManaDoesNotMutateOrEmit() {
        var state = new CastState(10);
        assertEquals(CastState.Result.INSUFFICIENT_MANA, state.begin(skill, 0));
        assertEquals(10, state.mana()); assertEquals(0, state.readyAt());
        assertFalse(state.takeImpact(4));
    }
    @Test void emitsOnceAfterFourTicksAndKeepsCooldown() {
        var state = new CastState(100);
        assertEquals(CastState.Result.STARTED, state.begin(skill,20));
        assertEquals(86,state.mana()); assertFalse(state.takeImpact(23));
        assertTrue(state.takeImpact(24)); assertFalse(state.takeImpact(24));
        assertEquals(CastState.Result.COOLDOWN,state.begin(skill,43));
        assertEquals(CastState.Result.STARTED,state.begin(skill,44));
        state.cancel(); assertFalse(state.takeImpact(48));
    }
    @Test void hardCcCancelsBeforeImpactAndAppliesInstantInterruptCooldown() {
        var state = new CastState(100);
        state.begin(skill, 20);
        state.interrupt(23);
        assertFalse(state.takeImpact(24));
        assertEquals(53, state.readyAt());
        assertEquals(CastState.Result.COOLDOWN, state.begin(skill, 52));
        assertEquals(86, state.mana());
    }
}
