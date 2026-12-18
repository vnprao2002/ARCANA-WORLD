package com.arcanaworld;

import com.arcanaworld.magic.*;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActiveSkillCoverageTest {
    private SpellProgram program(String path){
        var resource=getClass().getResourceAsStream("/data/arcanaworld/spell_programs/"+path+".json");
        assertNotNull(resource,path);
        try(var reader=new InputStreamReader(resource,StandardCharsets.UTF_8)){
            return SpellProgram.parse(JsonParser.parseReader(reader).getAsJsonObject());
        }catch(java.io.IOException e){throw new AssertionError(e);}
    }
    @Test void allSixtyEightCatalogSkillsHaveOneMatchingNonEmptyProgramAndIcon(){
        var resource=getClass().getResourceAsStream("/data/arcanaworld/magic/catalog.json");
        assertNotNull(resource);
        var catalog=MagicCatalog.parse(JsonParser.parseReader(new InputStreamReader(resource,StandardCharsets.UTF_8)).getAsJsonObject());
        assertEquals(68,catalog.skills().size());
        for(var skill:catalog.skills().values()){
            var path=skill.id().substring("arcanaworld:".length());
            var data=program(path);
            assertEquals(skill.id(),data.id());
            assertTrue(data.value("range")>0||data.shape().startsWith("SELF"),skill.id());
            assertTrue(data.targets()<=16,skill.id());
            assertNotNull(getClass().getResource("/assets/arcanaworld/textures/gui/skills/"+path+".png"),path);
        }
    }
    @Test void newWaterAndIceRoutesRetainTheirPaperTimingAndGeometry(){
        var needle=program("water_jet_needle");
        assertEquals("RAY_SEQUENCE",needle.shape());
        assertEquals(3,needle.ticks("shots"));
        assertEquals(2,needle.ticks("spacing"));
        assertEquals(2,needle.targets());
        var wave=program("water_tidal_wave");
        assertEquals(6,wave.value("width"));
        assertEquals(16,wave.value("length"));
        assertTrue(wave.has("cleanse_burn"));
        var prison=program("water_bubble_prison");
        assertEquals(1,prison.targets());
        assertEquals(50,prison.ticks("suspend_ticks"));
        assertEquals(.4,prison.value("boss_slow"));
        var maelstrom=program("water_leviathan_maelstrom");
        assertEquals(80,maelstrom.ticks("duration"));
        assertEquals(12,maelstrom.value("radius"));
        var nova=program("ice_blizzard_nova");
        assertEquals(12,nova.ticks("visual_shards"));
        var zero=program("ice_absolute_zero");
        assertEquals(40,zero.ticks("secondary_delay"));
        assertEquals(24,zero.value("secondary"));
    }
    @Test void lightningFallAndChainUseExplicitServerData(){
        var lance=program("lightning_thunder_lance");
        assertEquals("SKYFALL",lance.shape());
        assertTrue(lance.value("fall_height")>0);
        assertEquals(44,lance.value("damage"));
        assertEquals(10,lance.value("radius"));
        assertEquals(36,lance.ticks("stun_ticks"));
        var jolt=program("lightning_jolt");
        assertEquals(3,jolt.targets());
        assertEquals(.75,jolt.value("bounce_multiplier"));
    }
    @Test void allNewPositionalSoundAssetsArePackaged(){
        for(String file:List.of("water/needle","water/prison","water/wave","water/leviathan","ice/flurry","ice/wall",
            "ice/nova","ice/zero","ice/shatter","lightning/jolt","lightning/step","lightning/pylon","lightning/thunder","earth/pebble","earth/wall","earth/spikes","earth/fracture",
            "wind/razor","wind/dash","wind/typhoon","wind/tempest","plant/dart","plant/root","plant/bramble","plant/grove","plant/life"))
            assertNotNull(getClass().getResource("/assets/arcanaworld/sounds/magic/"+file+".ogg"),file);
    }
}
