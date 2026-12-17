package com.arcanaworld;

import com.arcanaworld.player.PlayerArcana;
import com.arcanaworld.persistence.PlayerArcanaStore;
import com.arcanaworld.progression.MasteryAwards;
import java.nio.file.*;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class PlayerArcanaStoreTest {
    @TempDir Path directory;
    @Test void absentProfileDoesNotGrantFireOrCreateAFile() throws Exception {
        Path file=directory.resolve("player.json");
        var state=new PlayerArcanaStore(file).load();
        assertTrue(state.schools().isEmpty());assertEquals("",state.activeSchool());assertFalse(state.fixture());
        assertFalse(Files.exists(file));
    }
    @Test void aggregateReopenKeepsManaCooldownMasteryReceiptsAndSeparateElementalExperience() throws Exception {
        var initial=PlayerArcana.fireFixture(1,500,100);
        var original=initial.schools().get("arcanaworld:fire");var awards=new MasteryAwards(original.mastery());UUID cast=UUID.randomUUID();
        awards.confirm(cast,"arcanaworld:fire",MasteryAwards.Source.HOSTILE_HIT,true,100,false);
        var next=initial.with(86,Map.of("arcanaworld:fire_spark_slash",124L),
                Map.of("arcanaworld:fire",new PlayerArcana.School(1,0,awards.snapshot())),100,0);
        var store=new PlayerArcanaStore(directory.resolve("player.json"));store.save(next);
        var reopened=new PlayerArcanaStore(directory.resolve("player.json")).load();assertEquals(next,reopened);
        assertEquals(0,reopened.schools().get("arcanaworld:fire").elementalExperienceMilli());
        assertEquals(0,new MasteryAwards(reopened.schools().get("arcanaworld:fire").mastery())
                .confirm(cast,"arcanaworld:fire",MasteryAwards.Source.HOSTILE_HIT,true,101,false));
    }
    @Test void corruptInputFailsWithoutResetOrOverwrite() throws Exception {
        Path file=directory.resolve("bad.json");Files.writeString(file,"torn");
        assertThrows(IOException.class,()->new PlayerArcanaStore(file).load());assertEquals("torn",Files.readString(file));
    }
    @Test void coreRegenCombatAndDelayBoundariesAreIndependentOfMastery() {
        var fixture=PlayerArcana.fireFixture(1,1000,100);
        var combat=fixture.with(50,Map.of(),fixture.schools(),0,0);
        assertEquals(.5/20,combat.regeneration(159));assertEquals(1.5/20,combat.regeneration(160));
        var delayed=combat.with(50,Map.of(),combat.schools(),0,40);
        assertEquals(0,delayed.regeneration(39));assertEquals(.5/20,delayed.regeneration(40));
        assertEquals(100,PlayerArcana.maximumMana(combat.coreRealm()));
        assertThrows(IllegalArgumentException.class,()->fixture.with(Double.NaN,Map.of(),fixture.schools(),0,0));
    }
}
