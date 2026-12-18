package com.arcanaworld.infusion;
import com.arcanaworld.data.ContentCatalog;
import com.arcanaworld.player.PlayerStateStore;
import com.arcanaworld.combat.RescuePolicy;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class LastStandTest {
    @Test void exactThresholdRequiresAliveDownwardCrossingAndEquipment() {
        assertTrue(LastStand.crossed(4,3,20));
        assertFalse(LastStand.crossed(5,4,20));
        assertFalse(LastStand.crossed(3,2,20));
        assertFalse(LastStand.crossed(20,0,20));
        assertFalse(LastStand.crossed(3,6,20));
        assertFalse(LastStand.crossed(4,Double.NaN,20));
        assertFalse(LastStand.trigger(new PlayerStateStore(),UUID.randomUUID(),20,3,20,false));
    }
    @Test void absorbsOnceExpiresAndCannotRefreshDuringIcd() {
        var s=new PlayerStateStore();var id=UUID.randomUUID();
        assertTrue(LastStand.trigger(s,id,4,3,20,true));assertEquals(3,s.lastStandShield(id));
        assertEquals(0,s.absorbLastStand(id,2));assertEquals(1,s.lastStandShield(id));
        assertFalse(LastStand.trigger(s,id,4,3,20,true));assertEquals(1,s.lastStandShield(id));
        assertEquals(4,s.absorbLastStand(id,5));assertEquals(0,s.lastStandShield(id));
        for(int i=0;i<80;i++)s.tick(List.of());assertEquals(0,s.lastStandShield(id));
        assertFalse(LastStand.trigger(s,id,4,3,20,true));
        for(int i=80;i<3600;i++)s.tick(List.of());assertTrue(LastStand.trigger(s,id,4,3,20,true));
    }
    @Test void persistenceAndDeathDoNotResetIcdOrShareRescueGrace() {
        var s=new PlayerStateStore();var id=UUID.randomUUID();LastStand.trigger(s,id,4,3,20,true);
        var restored=PlayerStateStore.load(s.save());assertEquals(3,restored.lastStandShield(id));
        assertFalse(restored.ready(id,LastStand.ICD));assertTrue(restored.ready(id,"rescue:grace"));
        assertEquals(RescuePolicy.Source.PHOENIX,RescuePolicy.resolve(restored,id,3,100,false,true,true));
        restored.death(id,new ContentCatalog.Snapshot(1,ContentCatalog.schools(),Map.of()));assertEquals(0,restored.lastStandShield(id));
        assertFalse(restored.ready(id,LastStand.ICD));
    }
    @Test void expiredShieldCannotAbsorbAfterRestart() {
        var s=new PlayerStateStore();var id=UUID.randomUUID();LastStand.trigger(s,id,4,3,20,true);
        for(int i=0;i<80;i++)s.tick(List.of());var restored=PlayerStateStore.load(s.save());
        assertEquals(2,restored.absorbLastStand(id,2));assertFalse(restored.ready(id,LastStand.ICD));
    }
    @Test void typedInfusionRejectsDuplicatesAndOversizedLists() {
        assertThrows(IllegalArgumentException.class,()->new InfusionComponents.Applied(List.of("arcanaworld:last_stand","arcanaworld:last_stand")));
        assertThrows(IllegalArgumentException.class,()->new InfusionComponents.Applied(List.of("a","b","c","d")));
        assertThrows(UnsupportedOperationException.class,()->new InfusionComponents.Applied(List.of("arcanaworld:last_stand")).ids().clear());
    }
}
