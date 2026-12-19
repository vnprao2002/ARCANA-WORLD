package com.arcanaworld.progression;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class CultivationCraftingTest {
    @Test void incenseUsesACappedNonstackingBonusAndOnlyWhileMeditating(){
        assertEquals(1,CultivationAuraRules.regenerationMultiplier(false,true,100));
        assertEquals(2,CultivationAuraRules.regenerationMultiplier(true,false,100));
        assertEquals(2.5,CultivationAuraRules.regenerationMultiplier(true,true,5_999));
        assertEquals(1.75,CultivationAuraRules.regenerationMultiplier(true,true,6_000));
        assertEquals(1,CultivationAuraRules.regenerationMultiplier(true,true,12_000));
    }

    @Test void burnDeadlineAndRangeAreServerTickBoundaries(){
        assertEquals(6_000,CultivationAuraRules.BURN_TICKS);
        assertFalse(CultivationAuraRules.burning(0,0));
        assertTrue(CultivationAuraRules.burning(6_200,6_199));
        assertFalse(CultivationAuraRules.burning(6_200,6_200));
        assertTrue(CultivationAuraRules.withinRange(4,0,0));
        assertTrue(CultivationAuraRules.withinRange(-2,2,2));
        assertFalse(CultivationAuraRules.withinRange(3,3,0));
        assertFalse(CultivationAuraRules.withinRange(Integer.MIN_VALUE,0,0));
    }

    private void expectRecipe(String name,List<String> itemIds,List<String> tagIds){
        var path="/data/arcanaworld/recipe/"+name+".json";
        var resource=getClass().getResourceAsStream(path);
        assertNotNull(resource);
        var recipe=JsonParser.parseReader(new InputStreamReader(resource,StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals("minecraft:crafting_shapeless",recipe.get("type").getAsString());
        assertEquals("arcanaworld:"+name,recipe.getAsJsonObject("result").get("id").getAsString());
        assertEquals(1,recipe.getAsJsonObject("result").get("count").getAsInt());
        var entries=recipe.getAsJsonArray("ingredients").asList();
        assertEquals(itemIds,entries.stream().filter(x->x.getAsJsonObject().has("item")).map(x->x.getAsJsonObject().get("item").getAsString()).toList());
        assertEquals(tagIds,entries.stream().filter(x->x.getAsJsonObject().has("tag")).map(x->x.getAsJsonObject().get("tag").getAsString()).toList());
        assertEquals(itemIds.size()+tagIds.size(),entries.size());
    }

    @Test void canonicalRecipesCannotConsumeTheirOwnOutputsOrAnUnavailableMachine(){
        expectRecipe("cultivation_meditation_mat",List.of("minecraft:white_wool","minecraft:white_wool",
            "minecraft:white_wool","minecraft:white_wool","arcanaworld:raw_verdant","arcanaworld:raw_verdant",
            "arcanaworld:raw_aquamarine"),List.of());
        expectRecipe("qi_gathering_incense",List.of("arcanaworld:raw_verdant","minecraft:charcoal"),List.of("minecraft:planks","minecraft:planks"));
    }
}
