package com.arcanaworld.combat;

import com.arcanaworld.entities.ArcanaNpcEntity;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ServiceNpcTargetingTest {
    private interface Candidate {
        int x();
        UUID id();
    }
    private record Registrar(int x,UUID id) implements Candidate, NoncombatServiceNpc {}
    private record Mob(int x,UUID id) implements Candidate {}
    private static final Registrar OFFICIAL=new Registrar(2,new UUID(0,1));
    private static final Mob HOSTILE=new Mob(4,new UUID(0,2));

    @Test void actualRegistrationTypeUsesTheNoncombatServiceRole(){
        assertTrue(NoncombatServiceNpc.class.isAssignableFrom(ArcanaNpcEntity.class));
    }

    @Test void lunarRaySkipsTheOfficialButStillRespectsATerrainClippedSegment(){
        List<Candidate> candidates=List.of(OFFICIAL,HOSTILE);
        // Test the selector with distances already clipped by the caller's terrain trace.
        assertEquals(HOSTILE,SkillTargets.firstRayContact(candidates,e->{
            assertNotEquals(OFFICIAL,e,"service NPC must be skipped before the contact calculation");
            return Optional.of((double)e.x());
        },Candidate::id).orElseThrow());
        assertTrue(SkillTargets.firstRayContact(candidates,e->e.x()<3?Optional.of((double)e.x()):Optional.empty(),
            Candidate::id).isEmpty());
    }

    @Test void closerOfficialDoesNotOccupyTheLastFieldSlotOrReceiveEffects(){
        var farther=new Mob(5,new UUID(0,3));
        List<Candidate> candidates=List.of(farther,OFFICIAL,HOSTILE);
        assertEquals(List.of(HOSTILE),SkillTargets.nearest(candidates,1,Comparator.comparingInt(Candidate::x)));
        assertEquals(List.of(HOSTILE,farther),SkillTargets.nearest(candidates,3,Comparator.comparingInt(Candidate::x)));
    }
}
