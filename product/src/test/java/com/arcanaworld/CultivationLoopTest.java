package com.arcanaworld;

import com.arcanaworld.magic.*;
import com.arcanaworld.persistence.PlayerArcanaStore;
import com.arcanaworld.player.PlayerArcana;
import com.arcanaworld.progression.*;
import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CultivationLoopTest {
    @TempDir Path scratch;
    @Test void serverRiteToBothGatesSurvivesSaveAndDoesNotReroll() throws Exception {
        var list=ProgressionPlaytest.schools(431L,new UUID(1,3));
        assertEquals(list,ProgressionPlaytest.schools(431L,new UUID(1,3)));
        var s=PlayerArcana.unregistered().awaken(list);
        assertFalse(s.fixture());
        assertEquals(1,s.coreRealm());
        assertEquals(list.getFirst().id(),s.activeSchool());
        assertEquals(list.size(),s.schools().size());
        final var awakened=s;
        assertThrows(IllegalStateException.class,()->awakened.awaken(List.of(MagicSchool.FIRE)));
        assertThrows(IllegalStateException.class,()->PlayerArcana.fireFixture(2,1,100).awaken(List.of(MagicSchool.WATER)));

        var key=s.activeSchool();
        for(int i=0;i<52;i++)s=s.awardCore(ProgressionPlaytest.KILL_CORE_MILLI,CultivationRules.Source.HOSTILE_KILL);
        assertEquals(1_000_000,s.coreExperienceMilli());
        long need=ProgressionPlaytest.elementalThreshold(1,list.size());
        for(int i=0;i<130;i++)s=ProgressionPlaytest.awardElementalHit(s,key);
        assertEquals(need,s.schools().get(key).elementalExperienceMilli());

        var spell=catalog().slot(MagicSchool.byId(key),2);
        assertFalse(spell.available(s.coreRealm(),s.schools().get(key).elementalRealm()));
        var elemental=s.advanceCultivation(key,1,2).orElseThrow();
        assertFalse(spell.available(elemental.coreRealm(),elemental.schools().get(key).elementalRealm()));
        assertFalse(spell.available(2,s.schools().get(key).elementalRealm()));
        var advanced=elemental.advanceCultivation(null,1,2).orElseThrow();
        assertEquals(250,PlayerArcana.maximumMana(advanced.coreRealm()));
        assertTrue(spell.available(advanced.coreRealm(),advanced.schools().get(key).elementalRealm()));
        assertEquals(0,advanced.coreExperienceMilli());
        assertEquals(0,advanced.schools().get(key).elementalExperienceMilli());

        var store=new PlayerArcanaStore(scratch.resolve("player.json"));
        store.save(advanced);var restored=store.load();
        assertEquals(advanced,restored);
        assertEquals(restored,restored.advanceCultivation(key,1,2).orElseThrow());
        assertEquals(restored,restored.advanceCultivation(null,1,2).orElseThrow());
    }

    @Test void priorSnapshotsMigrateAndOnlyUnfinishedXpIsLost() throws Exception {
        var state=PlayerArcana.unregistered().awaken(List.of(MagicSchool.ICE,MagicSchool.POISON));
        var old=new Gson().toJsonTree(state).getAsJsonObject();
        old.remove("coreExperienceMilli");
        old.remove("meditationTicks");
        var envelope=new JsonObject();
        envelope.addProperty("sha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
            .digest(old.toString().getBytes(StandardCharsets.UTF_8))));
        envelope.add("data",old);
        var file=scratch.resolve("old.json");
        Files.writeString(file,envelope.toString());
        assertEquals(state,new PlayerArcanaStore(file).load());

        state=state.awardCore(100_000,CultivationRules.Source.HOSTILE_KILL);
        state=state.awardElement("arcanaworld:ice",80_000,1_200_000,CultivationRules.Source.SAME_SCHOOL_CAST);
        var deceased=state.cultivationDeath(false);
        assertEquals(90_000,deceased.coreExperienceMilli());
        assertEquals(76_000,deceased.schools().get("arcanaworld:ice").elementalExperienceMilli());
        assertEquals(state.schools().get("arcanaworld:ice").mastery(),deceased.schools().get("arcanaworld:ice").mastery());
        assertEquals(state,state.cultivationDeath(true));
    }

    @Test void ratesAndMeditationLimitsMatchPlaytest(){
        assertEquals(20_000,ProgressionPlaytest.HIT_ELEMENT_MILLI);
        assertEquals(0,ProgressionPlaytest.meditationAward(599));
        assertEquals(20_000,ProgressionPlaytest.meditationAward(600));
        assertEquals(20_000,ProgressionPlaytest.meditationAward(6_000));
        assertEquals(10_000,ProgressionPlaytest.meditationAward(6_600));
        assertEquals(10_000,ProgressionPlaytest.meditationAward(12_000));
        assertEquals(0,ProgressionPlaytest.meditationAward(12_600));
    }
    @Test void wildNatureRewardIsChosenOnceAndPersists() throws Exception {
        var id=new UUID(7,8);
        String plant=MagicSchool.PLANT.id(), poison=MagicSchool.POISON.id();
        var original=PlayerArcana.unregistered().awaken(List.of(MagicSchool.PLANT,MagicSchool.POISON));
        var pending=original.receiveNature(id);
        assertEquals("",pending.natureReceipts().get(id));
        assertEquals(original.schools(),pending.schools());
        assertThrows(IllegalStateException.class,()->pending.redeemNature(id,MagicSchool.FIRE.id()));
        for(String school:List.of(plant,poison)){
            var claimed=pending.redeemNature(id,school);
            assertEquals(25_000,claimed.schools().get(school).elementalExperienceMilli());
            assertEquals(0,claimed.schools().get(school.equals(plant)?poison:plant).elementalExperienceMilli());
            assertEquals(original.training(),claimed.training());
            var store=new PlayerArcanaStore(scratch.resolve("nature-"+school.split(":")[1]+".json"));
            store.save(claimed);
            var restored=store.load();
            assertEquals(claimed,restored);
            assertThrows(IllegalStateException.class,()->restored.redeemNature(id,school));
            assertEquals(restored,restored.receiveNature(id));
        }
    }

    @Test void wildNatureRewardRetainsUnassignedAndAutoCreditsOnlyEligibleSchool(){
        var id=new UUID(7,9);
        var unawakened=PlayerArcana.unregistered().receiveNature(id);
        assertEquals("",unawakened.natureReceipts().get(id));
        assertEquals("",unawakened.awaken(List.of(MagicSchool.FIRE)).natureReceipts().get(id));
        for(var school:List.of(MagicSchool.PLANT,MagicSchool.POISON)){
            var automatic=PlayerArcana.unregistered().awaken(List.of(MagicSchool.FIRE,school)).receiveNature(id);
            assertEquals(school.id(),automatic.natureReceipts().get(id));
            assertEquals(25_000,automatic.schools().get(school.id()).elementalExperienceMilli());
            assertEquals(0,automatic.schools().get(MagicSchool.FIRE.id()).elementalExperienceMilli());
            assertEquals(25_000,unawakened.awaken(List.of(school)).schools().get(school.id()).elementalExperienceMilli());
        }
    }

    private MagicCatalog catalog(){
        var in=getClass().getResourceAsStream("/data/arcanaworld/magic/catalog.json");
        assertNotNull(in);
        return MagicCatalog.parse(JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject());
    }
}
