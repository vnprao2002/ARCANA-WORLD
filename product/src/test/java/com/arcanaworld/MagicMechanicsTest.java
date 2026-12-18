package com.arcanaworld;

import com.arcanaworld.combat.*;
import com.arcanaworld.magic.*;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Group mechanics coverage prepared for the full validation campaign; not per-skill acceptance. */
class MagicMechanicsTest {
    private MagicCatalog catalog(){
        var stream=getClass().getResourceAsStream("/data/arcanaworld/magic/catalog.json");assertNotNull(stream);
        return MagicCatalog.parse(JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject());
    }
    @Test void everySchoolHasDistinctSkillsAndBothUnlockGates(){
        var catalog=catalog();assertEquals(68,catalog.skills().size());assertEquals(17,catalog.schools().size());
        for(var school:MagicSchool.values())for(int slot=1;slot<=4;slot++){
            var skill=catalog.slot(school,slot);assertEquals(slot,skill.slot());
            assertTrue(skill.available(Math.min(slot,3),slot));
            if(slot>1){assertFalse(skill.available(6,slot-1));assertFalse(skill.available(Math.min(slot,3)-1,4));}
        }
    }
    @Test void skyfallEarlyInterruptPreservesExactHalfManaAndIsOnceOnly(){
        var spell=catalog().skill("arcanaworld:lightning_thunder_lance");
        var cast=new CastLifecycle(UUID.randomUUID(),spell,CastLifecycle.Mode.SKYFALL,185,100,1100);
        var result=cast.interrupt(CastLifecycle.Cause.HARD_CC,105);
        assertEquals(92.5,result.manaRefund());assertEquals(430,result.cooldownEnd());
        assertEquals(0,cast.interrupt(CastLifecycle.Cause.HARD_CC,106).manaRefund());assertFalse(cast.release(200));
    }
    @Test void bossControlUsesFile08RatherThanConflictingShortMatrix(){
        var one=BossControl.fresh().apply(10,50,BossControl.Rank.WORLD_BOSS,false);assertEquals(30,one.durationTicks());
        var two=one.state().apply(20,50,BossControl.Rank.WORLD_BOSS,false);assertEquals(15,two.durationTicks());
        var three=two.state().apply(30,50,BossControl.Rank.WORLD_BOSS,false);assertEquals(0,three.durationTicks());assertEquals(230,three.state().immuneUntil());
    }
    @Test void competingReactionsShareOneTargetLock(){
        var ledger=new StatusLedger();ledger.apply(StatusKey.WET,0,80,0,null,"environment",BossControl.Rank.ORDINARY,false,false);
        assertTrue(ElementalReactions.onHit(ledger,new ElementalReactions.Incoming(MagicSchool.LIGHTNING,8,false,false,false,false),10).isPresent());
        ledger.apply(StatusKey.WET,10,80,0,null,"environment",BossControl.Rank.ORDINARY,false,false);
        assertTrue(ElementalReactions.onHit(ledger,new ElementalReactions.Incoming(MagicSchool.ICE,8,false,false,false,false),10).isEmpty());
        assertTrue(ledger.has(StatusKey.WET,10));
    }
    @Test void fractionalDotTailAndRefreshCannotStack(){
        var ledger=new StatusLedger();ledger.apply(StatusKey.BLEEDING,0,70,1,null,"spell",BossControl.Rank.ORDINARY,false,false);
        double total=0;for(int tick=1;tick<=70;tick++)total+=ledger.tick(tick,false,false,false).stream().mapToDouble(StatusLedger.Pulse::amount).sum();
        assertEquals(3.5,total,1e-9);
        ledger.apply(StatusKey.BURN,100,40,2,null,"strong",BossControl.Rank.ORDINARY,false,false);
        ledger.apply(StatusKey.BURN,105,40,1,null,"weak",BossControl.Rank.ORDINARY,false,false);
        assertEquals(2,ledger.get(StatusKey.BURN,106).potency());assertEquals(1,ledger.snapshot().effects().size());
    }
    @Test void weakerFireProcPreservesTheStrongerBurnOwnerAndDeadline(){
        var ledger=new StatusLedger();var owner=UUID.randomUUID();var cast=UUID.randomUUID();
        ledger.applySpell(StatusKey.BURN,100,100,3.5,owner,"meteor",cast,BossControl.Rank.ORDINARY,false,false);
        assertEquals(80,ledger.applySpell(StatusKey.BURN,120,40,1,UUID.randomUUID(),"ember",UUID.randomUUID(),BossControl.Rank.ORDINARY,false,false));
        var burn=ledger.get(StatusKey.BURN,120);
        assertEquals(200,burn.expiresAt());assertEquals(3.5,burn.potency());
        assertEquals(owner,burn.owner());assertEquals(cast,burn.cast());assertEquals(120,burn.nextPulse());
    }
    @Test void shieldAmplificationCannotMultiplyHealthDamage(){
        var result=DamageBudget.shield(10,12,1.5);assertEquals(12,result.shieldSpent());assertEquals(2,result.healthDamage());
        assertEquals(10,DamageBudget.shield(10,0,1.5).healthDamage());
    }
    @Test void scheduledHitsAllowSeparateShardsButNotDuplicateImpactCallbacks(){
        var ledger=new CastHitLedger(UUID.randomUUID(),2,2,2);var target=UUID.randomUUID();
        assertTrue(ledger.claim(0,target));assertFalse(ledger.claim(0,target));
        assertTrue(ledger.claim(1,target));assertTrue(ledger.claim(2,target));
        assertTrue(ledger.claim(0,UUID.randomUUID()));assertFalse(ledger.claim(0,UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,()->ledger.claim(3,target));
    }
    @Test void temporalSlowDoesNotPermanentlyHalveProjectileSpeed(){
        var flight=ProjectileFlight.straight(ProjectileFlight.Vector.ZERO,new ProjectileFlight.Vector(1,0,0),10,1);
        assertEquals(.5,flight.advance((x,z)->true,true).orElseThrow().end().x(),1e-9);
        assertEquals(1.5,flight.advance((x,z)->true,false).orElseThrow().end().x(),1e-9);
        assertTrue(flight.gravitationalCrossing(UUID.randomUUID(),new ProjectileFlight.Vector(4,0,0)));
        assertFalse(flight.gravitationalCrossing(UUID.randomUUID(),new ProjectileFlight.Vector(4,0,0)));
    }
    @Test void projectileNeverCrossesAnUnloadedIntermediateChunk(){
        var flight=ProjectileFlight.straight(new ProjectileFlight.Vector(15.5,1,0),new ProjectileFlight.Vector(1,0,0),10,1);
        assertTrue(flight.advance((x,z)->x==0,false).isEmpty());assertTrue(flight.snapshot().ended());
    }
    @Test void damageEchoSettlesEarlyOnceWithoutRecursion(){
        var echo=new DamageEcho(new DamageEcho.Snapshot(UUID.randomUUID(),UUID.randomUUID(),80,12,.25,24,DamageEcho.Ceiling.TOTAL,0,false));
        echo.damageReceived(100,false);echo.damageReceived(100,true);
        assertEquals(24,echo.detonate(20,true).orElseThrow());assertTrue(echo.detonate(80,false).isEmpty());
    }
    @Test void bloodTetherDeliversItsExactFractionalTailOnce(){
        double total=0;var pulseAges=new ArrayList<Integer>();
        for(int tick=0;tick<=90;tick++){
            int pulse=TimedDamage.pulseTicks(tick,70);
            if(pulse>0){pulseAges.add(tick);total+=3*pulse/20.0;}
        }
        assertEquals(List.of(20,40,60,70),pulseAges);
        assertEquals(10.5,total,1e-9);
        assertEquals(0,TimedDamage.pulseTicks(101,100));
    }
    @Test void chronoRefundUsesDifferentOrdinarySlotsAndIgnoresUltimateAndMiss() {
        var one=catalog().skill("arcanaworld:chrono_velocity_arrow");
        var two=catalog().skill("arcanaworld:chrono_deceleration_zone");
        var three=catalog().skill("arcanaworld:chrono_paradox_reversal");
        var ultimate=catalog().skill("arcanaworld:chrono_absolute_stasis");
        var state=PassiveState.fresh();
        assertEquals(0,PassiveRules.chronoCast(state,one,false,10,20).state().charge());
        state=PassiveRules.chronoCast(state,one,true,20,20).state();
        assertEquals(1,state.charge());
        assertEquals(state,PassiveRules.chronoCast(state,one,true,30,20).state());
        state=PassiveRules.chronoCast(state,two,true,40,200).state();
        assertEquals(2,state.charge());
        var ult=PassiveRules.chronoCast(state,ultimate,true,60,1500);
        assertEquals(state,ult.state());
        assertTrue(ult.effects().isEmpty());
        var refund=PassiveRules.chronoCast(state,three,true,70,three.cooldownTicks());
        assertEquals(0,refund.state().charge());
        assertEquals(370,refund.state().cooldownEnd());
        assertEquals(List.of(new PassiveRules.CooldownRefund(Math.min(40,three.cooldownTicks()/10))),refund.effects());
        assertEquals(refund.state(),PassiveRules.chronoCast(refund.state(),one,true,369,20).state());
    }
    @Test void epidemicUsesPostApplicationHealthAndCannotDetonateAfterExpiry(){
        var mark=new EpidemicMark(35,7.5,40);
        assertEquals(EpidemicMark.State.ACTIVE,mark.evaluate(10,35,true,true));
        assertEquals(EpidemicMark.State.ACTIVE,mark.evaluate(39,27.51,true,true));
        assertEquals(EpidemicMark.State.DETONATE,mark.evaluate(40,27.5,true,true));
        assertEquals(EpidemicMark.State.REMOVE,mark.evaluate(41,0,true,false));
        assertEquals(EpidemicMark.State.REMOVE,mark.evaluate(39,0,false,false));
    }
    @Test void fireCanTriggerWildfireFromBrambleContactWithoutRoot(){
        var ledger=new StatusLedger();
        var fire=new ElementalReactions.Incoming(MagicSchool.FIRE,8,false,true,false,false);
        var bloom=ElementalReactions.onHit(ledger,fire,10).orElseThrow();
        assertEquals(ElementalReactions.Kind.WILDFIRE_BLOOM,bloom.kind());
        assertEquals(5,bloom.secondary().getFirst().maxTargets());
        assertTrue(ElementalReactions.onHit(ledger,fire,11).isEmpty());
    }
    @Test void swordStormSpendsItsSecondaryBudgetAcrossThreePulses(){
        double total=0;var pulses=new ArrayList<Integer>();
        for(int age=0;age<=65;age++){
            int ticks=TimedDamage.pulseTicks(age,60,20);
            if(ticks>0){pulses.add(age);total+=11*ticks/60.0;}
        }
        assertEquals(List.of(20,40,60),pulses);
        assertEquals(11,total,1e-9);
    }
    @Test void dragonRushEjectsFromEitherSideOfItsCorridor(){
        assertEquals(1.75,SweepMotion.lateralEjection(1,4.5,1),1e-9);
        assertEquals(-1.75,SweepMotion.lateralEjection(-1,4.5,1),1e-9);
        assertEquals(2.75,SweepMotion.lateralEjection(0,4.5,1),1e-9);
        assertEquals(0,SweepMotion.lateralEjection(3,4.5,1),1e-9);
    }
    @Test void lightRescueUsesExactHealthCooldownAndRejectsBypass(){
        var fresh=PassiveState.fresh();
        assertTrue(PassiveRules.fatalLight(MagicSchool.LIGHT,fresh,1500,50,true,true).effects().isEmpty());
        assertTrue(PassiveRules.fatalLight(MagicSchool.LIGHT,fresh,1500,50,false,false).effects().isEmpty());
        assertTrue(PassiveRules.fatalLight(MagicSchool.FIRE,fresh,1500,50,true,false).effects().isEmpty());
        var result=PassiveRules.fatalLight(MagicSchool.LIGHT,fresh,1500,50,true,false);
        assertEquals(List.of(new PassiveRules.Rescue(5,200)),result.effects());
        assertEquals(19500,result.state().cooldownEnd());
        assertTrue(PassiveRules.fatalLight(MagicSchool.LIGHT,result.state(),19499,50,true,false).effects().isEmpty());
    }
    @Test void explicitDevelopmentFixturesUnlockAllFourSlotsAcrossAllSeventeenSchools(){
        var catalog=catalog();
        for(var school:MagicSchool.values()){
            var fixture=com.arcanaworld.player.PlayerArcana.fullSkillFixture(school);
            assertTrue(fixture.fixture());assertEquals(school.id(),fixture.activeSchool());
            var progress=fixture.schools().get(school.id());
            for(int slot=1;slot<=4;slot++)assertTrue(catalog.slot(school,slot).available(fixture.coreRealm(),progress.elementalRealm()));
        }
    }
}
