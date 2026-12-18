package com.arcanaworld;

import com.arcanaworld.presentation.AdvancedSpellSounds;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AllSchoolPresentationTest {
    private com.google.gson.JsonObject read(String name) throws Exception {
        var in=getClass().getResourceAsStream(name);assertNotNull(in,name);
        try(var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
    @Test void allFortyNewSpellCuesAreRegisteredAndPackaged() throws Exception {
        var sounds=read("/assets/arcanaworld/sounds.json");
        assertEquals(40,AdvancedSpellSounds.ids().size());
        for(var id:AdvancedSpellSounds.ids()){
            var event="skill.authored."+id;
            assertTrue(sounds.has(event),event);
            assertNotNull(getClass().getResource("/assets/arcanaworld/sounds/magic/authored/"+id+".ogg"),id);
        }
    }
    @Test void allSeventeenInnatesHaveLocalizedGameplayDescriptionsAndStableIds() throws Exception {
        var catalog=read("/data/arcanaworld/magic/catalog.json");
        var en=read("/assets/arcanaworld/lang/en_us.json");var vi=read("/assets/arcanaworld/lang/vi_vn.json");
        var passives=new HashSet<String>();
        for(var row:catalog.getAsJsonArray("schools")){
            var id=row.getAsJsonObject().get("passive_id").getAsString();
            assertTrue(passives.add(id));
            var key="passive."+id.replace(':','.');
            for(var lang:new com.google.gson.JsonObject[]{en,vi}){
                assertTrue(lang.has(key),key);
                assertTrue(lang.has(key+".details"),key);
            }
        }
        assertEquals(17,passives.size());
    }
}
