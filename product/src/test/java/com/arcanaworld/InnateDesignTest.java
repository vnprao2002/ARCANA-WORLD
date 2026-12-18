package com.arcanaworld;

import com.arcanaworld.magic.*;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InnateDesignTest {
    @Test void waterHasNoTidalProcAndNoOtherSchoolGetsBurnImmunity() {
        var wet = new PassiveRules.Target(UUID.randomUUID(),true,true,false,false,false,true,true,false);
        var spell = new SpellSpec("arcanaworld:water_jet_needle",MagicSchool.WATER,1,0,18,40,
            List.of(CastArchetype.numbered(1)),"Tiễn","role","shape","damage","behavior");
        var outcome=PassiveRules.onConfirmedHit(MagicSchool.WATER,PassiveState.fresh(),spell,List.of(wet),100,20,20,true);
        assertEquals(List.of(),outcome.effects());
        assertEquals(PassiveState.fresh(),outcome.state());
        assertEquals(MagicSchool.PassiveType.ALWAYS,MagicSchool.WATER.passiveType());
        for(var school:MagicSchool.values())assertEquals(school==MagicSchool.WATER,PassiveRules.blocksBurn(school));
    }
    @Test void frostRequiresMeleeAndRefusesDuringInternalCooldown() {
        var attacker=UUID.randomUUID();
        var initial=PassiveState.fresh();
        assertTrue(PassiveRules.onEnemyDamage(MagicSchool.ICE,initial,10,20,16,20,0,false,false,attacker).effects().isEmpty());
        var result=PassiveRules.onEnemyDamage(MagicSchool.ICE,initial,10,20,16,20,0,false,true,attacker);
        assertEquals(List.of(new PassiveRules.Slow(attacker,.15,30)),result.effects());
        assertEquals(190,result.state().cooldownEnd());
        assertTrue(PassiveRules.onEnemyDamage(MagicSchool.ICE,result.state(),189,16,14,20,0,false,true,attacker).effects().isEmpty());
    }
    @Test void barkTriggersAtInclusiveEntryButNotWhenAlreadyLowOrLethal() {
        var initial=PassiveState.fresh();
        var id=UUID.randomUUID();
        var result=PassiveRules.onEnemyDamage(MagicSchool.PLANT,initial,100,8,7,20,0,false,true,id);
        assertEquals(List.of(new PassiveRules.Shield(1.2,80)),result.effects());
        assertEquals(900,result.state().cooldownEnd());
        assertTrue(PassiveRules.onEnemyDamage(MagicSchool.PLANT,initial,100,7,6,20,0,false,true,id).effects().isEmpty());
        assertTrue(PassiveRules.onEnemyDamage(MagicSchool.PLANT,initial,100,8,0,20,0,false,true,id).effects().isEmpty());
        assertTrue(PassiveRules.onEnemyDamage(MagicSchool.PLANT,result.state().death(),899,8,6,20,0,false,true,id).effects().isEmpty());
    }
}
