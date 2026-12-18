package com.arcanaworld;

import com.arcanaworld.magic.*;
import com.arcanaworld.progression.SchoolMastery;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

final class InnateReducerCompletionTest {
    private static final UUID ONE=new UUID(0,1), TWO=new UUID(0,2), THREE=new UUID(0,3);
    private static PassiveRules.Target target(UUID id,boolean dummy) {
        return new PassiveRules.Target(id,true,true,false,dummy,false,false,true,false);
    }
    private static SpellSpec spell(MagicSchool school,int slot,int cd) {
        return new SpellSpec(school.id()+"_test",school,slot,0,0,cd,
            List.of(CastArchetype.values()[0]),"x","x","x","x","x");
    }
    private static PassiveRules.Outcome hit(MagicSchool school,PassiveState state,long now,boolean first) {
        return PassiveRules.onConfirmedHit(school,state,spell(school,1,20),
            List.of(target(ONE,true),target(TWO,false),target(THREE,false)),now,30,100,first);
    }

    @Test void fireOnlyLandsOnPrimaryEligibleDirectHitOnce() {
        var s=PassiveState.fresh();
        assertEquals(List.of(),hit(MagicSchool.FIRE,s,1,false).effects());
        assertEquals(List.of(new PassiveRules.Burn(TWO,1,40)),hit(MagicSchool.FIRE,s,1,true).effects());
    }

    @Test void poisonUsesDifferentCastsAndExactWindows() {
        var first=PassiveRules.poisonHit(PassiveRules.PoisonMemory.fresh(),ONE,0);
        assertTrue(first.marked());assertFalse(first.dot());
        assertFalse(PassiveRules.poisonHit(first.state(),ONE,79).dot());
        var second=PassiveRules.poisonHit(first.state(),TWO,79);
        assertTrue(second.dot());assertEquals(179,second.state().cooldownEnd());
        assertFalse(PassiveRules.poisonHit(second.state(),THREE,178).marked());
        assertTrue(PassiveRules.poisonHit(second.state(),THREE,179).marked());
        assertFalse(PassiveRules.poisonHit(first.state(),TWO,80).dot());
    }

    @Test void lightningTakesFourDistinctCastsAndCannotChargeDuringCooldown() {
        var s=PassiveState.fresh();
        for(int n=1;n<=3;n++){
            var hit=hit(MagicSchool.LIGHTNING,s,n,true);
            assertEquals(n*25,hit.state().charge());assertTrue(hit.effects().isEmpty());
            s=hit.state();
        }
        assertEquals(s,hit(MagicSchool.LIGHTNING,s,4,false).state());
        var arc=hit(MagicSchool.LIGHTNING,s,4,true);
        assertEquals(List.of(new PassiveRules.DamageArc(TWO,3,4,2)),arc.effects());
        assertEquals(244,arc.state().cooldownEnd());
        assertEquals(0,hit(MagicSchool.LIGHTNING,arc.state(),243,true).state().charge());
        assertEquals(25,hit(MagicSchool.LIGHTNING,arc.state(),244,true).state().charge());
    }

    @Test void unrelatedCombatCannotRefreshDecayAndDecayDoesNotApplyTwice() {
        var s=hit(MagicSchool.LIGHTNING,PassiveState.fresh(),17,true).state();
        s=hit(MagicSchool.LIGHTNING,s,20,true).state();
        assertEquals(50,PassiveRules.decay(MagicSchool.LIGHTNING,s,159,true,0).charge());
        var once=PassiveRules.decay(MagicSchool.LIGHTNING,s,160,true,0);
        assertEquals(25,once.charge());
        assertEquals(once,PassiveRules.decay(MagicSchool.LIGHTNING,once,160,true,0));
        assertEquals(0,PassiveRules.decay(MagicSchool.LIGHTNING,once,180,true,0).charge());
        var chaos=hit(MagicSchool.CHAOS,PassiveState.fresh(),20,true).state();
        assertEquals(1,PassiveRules.decay(MagicSchool.CHAOS,chaos,139,true,0).charge());
        assertEquals(0,PassiveRules.decay(MagicSchool.CHAOS,chaos,140,true,0).charge());
    }

    @Test void chaosHasOneOutcomeInExactOrderAndPersistsItsNextFace() {
        List<PassiveRules.Effect> expected=List.of(new PassiveRules.DamageArc(TWO,3,2.5,2),
            new PassiveRules.Push(TWO,1.25),new PassiveRules.Shield(5,50));
        var state=PassiveState.fresh();long start=0;
        for(var effect:expected){
            var first=hit(MagicSchool.CHAOS,state,start,true);
            assertTrue(first.effects().isEmpty());
            var second=hit(MagicSchool.CHAOS,first.state(),start+1,true);
            var third=hit(MagicSchool.CHAOS,second.state(),start+2,true);
            assertEquals(List.of(effect),third.effects());
            assertEquals(0,third.state().charge());
            assertEquals(start+322,third.state().cooldownEnd());
            state=third.state().death();start=state.cooldownEnd();
        }
        assertEquals(0,state.entropyCycle());
    }

    @Test void bloodChecksInclusiveThresholdAndConsumesOnlyOnActualHealing() {
        var s=PassiveState.fresh();
        var onThreshold=hit(MagicSchool.BLOOD,s,5,true);
        assertEquals(List.of(new PassiveRules.Heal(2)),onThreshold.effects());
        assertEquals(s,onThreshold.state());
        assertEquals(s,PassiveRules.confirmBloodHeal(s,5,30,30));
        var confirmed=PassiveRules.confirmBloodHeal(s,5,30,32);
        assertEquals(405,confirmed.cooldownEnd());
        var small=PassiveRules.onConfirmedHit(MagicSchool.BLOOD,s,spell(MagicSchool.BLOOD,1,20),
            List.of(target(TWO,false)),5,3,10,true);
        assertEquals(List.of(new PassiveRules.Heal(.5)),small.effects());
        assertTrue(PassiveRules.onConfirmedHit(MagicSchool.BLOOD,s,spell(MagicSchool.BLOOD,1,20),
            List.of(target(TWO,false)),5,30.01,100,true).effects().isEmpty());
    }

    @Test void braceCanOnlyMitigateOnceAfterThirtyGroundedTicks() {
        var s=PassiveState.fresh();
        assertTrue(PassiveRules.earthBrace(s,10,29,true).effects().isEmpty());
        assertTrue(PassiveRules.earthBrace(s,10,30,false).effects().isEmpty());
        var first=PassiveRules.earthBrace(s,10,30,true);
        assertEquals(List.of(new PassiveRules.Reduction(.15,0),new PassiveRules.KnockbackReduction(.30,0)),first.effects());
        assertEquals(250,first.state().cooldownEnd());
        assertTrue(PassiveRules.earthBrace(first.state(),10,31,true).effects().isEmpty());
    }

    @Test void stancesAndAirSteeringCannotGrantLegacyDefense() {
        var s=PassiveState.fresh();var mastery=new SchoolMastery(MagicSchool.SOUND.id(),1,0,Map.of());
        assertTrue(PassiveRules.toggle(MagicSchool.SOUND,s,mastery,0,true,false,false).isEmpty());
        assertEquals(1,PassiveRules.modifiers(MagicSchool.SOUND,s).soundControlMultiplier());
        assertEquals(0,PassiveRules.modifiers(MagicSchool.SOUND,s).echoRadius());
        var alt=new PassiveState(0,0,true,0,-1,0,0);
        assertEquals(.06,PassiveRules.modifiers(MagicSchool.METAL,alt).armorPenetration());
        assertEquals(.08,PassiveRules.movementBonus(MagicSchool.GRAVITY,alt,true));
        assertEquals(0,PassiveRules.movementBonus(MagicSchool.GRAVITY,alt,false));
        assertEquals(1,PassiveRules.modifiers(MagicSchool.WIND,s).fallDamageMultiplier());
        var steered=PassiveRules.steerAir(1,0,1,.1);
        assertTrue(steered.z()>.1);
        assertEquals(Math.hypot(1,.1),Math.hypot(steered.x(),steered.z()),1e-10);
        assertEquals(new PassiveRules.Horizontal(1,0),PassiveRules.steerAir(1,0,1,0));
    }

    @Test void ambushCappedAndCooldownSurvivesModeReset() {
        var alt=new PassiveState(0,0,true,0,-1,0,0);
        assertEquals(3,PassiveRules.ambushBonus(alt,5,true,70));
        assertEquals(0,PassiveRules.ambushBonus(alt,5,false,70));
        var committed=PassiveRules.confirmAmbush(alt,5);
        assertEquals(245,committed.cooldownEnd());
        assertEquals(245,committed.resetStance().cooldownEnd());
        assertEquals(0,PassiveRules.ambushBonus(committed,244,true,70));
        assertEquals(2,PassiveRules.ambushBonus(committed,245,true,20));
    }

    @Test void chronoExpiresWithoutSpamAndReadsLegacyStateSafely() {
        var one=spell(MagicSchool.CHRONO,1,20);var two=spell(MagicSchool.CHRONO,2,200);
        var initial=PassiveRules.chronoCast(PassiveState.fresh(),one,true,10,20).state();
        var spam=PassiveRules.chronoCast(initial,one,true,169,20).state();
        assertEquals(initial,spam);
        var past=PassiveRules.chronoCast(initial,two,true,170,200).state();
        assertEquals(1,past.charge());
        var legacy=new PassiveState(0,0,false,3,-1,1620,0);
        assertEquals(1,PassiveRules.chronoCast(legacy,two,true,100,200).state().charge());
        var charged=PassiveRules.chronoCast(initial,two,true,11,200).state();
        assertEquals(2,PassiveRules.decay(MagicSchool.CHRONO,charged,170,true,0).charge());
        assertEquals(0,PassiveRules.decay(MagicSchool.CHRONO,charged,171,true,0).charge());
    }
}
