package com.arcanaworld.worldgen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CultivationOreSourcesTest {
    private static final String ARCANA="arcanaworld:";
    private static final String DATA="/data/arcanaworld/";
    private static final String MIX="/data/minecraft/tags/block/";
    private static final String ASSETS="/assets/arcanaworld/";
    private static final List<String> ORES=List.of("aquamarine_ore","deepslate_aquamarine_ore","verdant_ore","deepslate_verdant_ore","ember_ore","deepslate_ember_ore");

    private JsonObject json(String path) throws IOException {
        try(var in=getClass().getResourceAsStream(path)){
            assertNotNull(in,path);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private List<String> tag(String path) throws IOException {
        // Tags merge across data packs; for minecraft namespace the SDK may put the vanilla
        // tag first on the raw test classpath. Verify the module's contribution explicitly.
        var resources=getClass().getClassLoader().getResources(path.substring(1));
        while(resources.hasMoreElements()){
            try(var in=resources.nextElement().openStream()){
                var source=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
                var values=source.getAsJsonArray("values").asList().stream()
                    .map(v->v.isJsonObject()?v.getAsJsonObject().get("id").getAsString():v.getAsString()).toList();
                if(!path.startsWith(MIX)||values.stream().anyMatch(v->v.startsWith(ARCANA))){
                    assertTrue(source.has("replace"),path);assertFalse(source.get("replace").getAsBoolean());
                    return values;
                }
            }
        }
        fail("Missing module tag contribution: "+path);return List.of();
    }

    @Test void everyIronTierBlockHasSilkAndFortuneBranchesWithDifferentOutputs() throws IOException {
        assertEquals(ORES.stream().map(ARCANA::concat).toList(),tag(MIX+"mineable/pickaxe.json"));
        assertEquals(ORES.stream().map(ARCANA::concat).toList(),tag(MIX+"needs_iron_tool.json"));
        for(var ore:ORES){
            var pool=json(DATA+"loot_table/blocks/"+ore+".json").getAsJsonArray("pools").get(0).getAsJsonObject();
            var drop=pool.getAsJsonArray("entries").get(0).getAsJsonObject();
            assertEquals("minecraft:alternatives",drop.get("type").getAsString());
            assertEquals(1,pool.get("rolls").getAsInt());
            var entries=drop.getAsJsonArray("children");
            var silk=entries.get(0).getAsJsonObject();
            assertEquals(ARCANA+ore,silk.get("name").getAsString());
            var enchantments=silk.getAsJsonArray("conditions").get(0).getAsJsonObject().getAsJsonObject("predicate")
                .getAsJsonObject("predicates").getAsJsonArray("minecraft:enchantments");
            assertEquals("minecraft:silk_touch",enchantments.get(0).getAsJsonObject().get("enchantments").getAsString());
            var raw=entries.get(1).getAsJsonObject();
            assertEquals(ARCANA+"raw_"+ore.replace("deepslate_","").replace("_ore",""),raw.get("name").getAsString());
            assertEquals("minecraft:fortune",raw.getAsJsonArray("functions").get(0).getAsJsonObject().get("enchantment").getAsString());
        }
    }

    @Test void bothFeatureFamiliesUseNativeStoneVariantsAndTheirCatalogHeightRanges() throws IOException {
        var family=List.of("aquamarine","verdant");
        for(var name:family){
            var conf=json(DATA+"worldgen/configured_feature/early_"+name+"_ore.json");
            assertEquals("minecraft:ore",conf.get("type").getAsString());
            var targets=conf.getAsJsonObject("config").getAsJsonArray("targets");
            assertEquals(2,targets.size());
            for(int i=0;i<targets.size();i++){
                var target=targets.get(i).getAsJsonObject();
                String prefix=i==0?"":"deepslate_";
                assertEquals(ARCANA+prefix+name+"_ore",target.getAsJsonObject("state").get("Name").getAsString());
                assertEquals(i==0?"minecraft:stone_ore_replaceables":"minecraft:deepslate_ore_replaceables",
                    target.getAsJsonObject("target").get("tag").getAsString());
            }
        }
        for(String id:List.of("ore_aquamarine_trench","ore_aquamarine_abyssal","ore_verdant_lush","ore_verdant_lush_dense","ore_verdant_marsh","ore_verdant_primeval")){
            boolean aqua=id.contains("aquamarine");
            var place=json(DATA+"worldgen/placed_feature/"+id+".json").getAsJsonArray("placement");
            assertEquals("minecraft:biome",place.get(3).getAsJsonObject().get("type").getAsString());
            var height=place.get(2).getAsJsonObject().getAsJsonObject("height");
            assertEquals(aqua?-64:-30,height.getAsJsonObject("min_inclusive").get("absolute").getAsInt());
            assertEquals(aqua?16:40,height.getAsJsonObject("max_inclusive").get("absolute").getAsInt());
        }
    }

    @Test void emberUsesSeparateDeepAndExposedVeins() throws IOException {
        int[][] cases={{7,6,-64,-16},{5,10,-16,40}};
        var ids=List.of("ore_ember_deep","ore_ember_barrens_exposed");
        for(int i=0;i<ids.size();i++){
            String id=ids.get(i);
            var def=json(DATA+"worldgen/configured_feature/"+id+".json").getAsJsonObject("config");
            assertEquals(cases[i][0],def.get("size").getAsInt());
            var targets=def.getAsJsonArray("targets");
            assertEquals(ARCANA+"ember_ore",targets.get(0).getAsJsonObject().getAsJsonObject("state").get("Name").getAsString());
            assertEquals(ARCANA+"deepslate_ember_ore",targets.get(1).getAsJsonObject().getAsJsonObject("state").get("Name").getAsString());
            var placed=json(DATA+"worldgen/placed_feature/"+id+".json");
            assertEquals(ARCANA+id,placed.get("feature").getAsString());
            var policies=placed.getAsJsonArray("placement");
            assertEquals(cases[i][1],policies.get(0).getAsJsonObject().get("count").getAsInt());
            var height=policies.get(2).getAsJsonObject().getAsJsonObject("height");
            assertEquals(cases[i][2],height.getAsJsonObject("min_inclusive").get("absolute").getAsInt());
            assertEquals(cases[i][3],height.getAsJsonObject("max_inclusive").get("absolute").getAsInt());
        }
        assertEquals(List.of("#minecraft:is_overworld"),tag(DATA+"tags/worldgen/biome/ore_ember_deep.json"));
        var optional=json(DATA+"tags/worldgen/biome/ore_ember_barrens_exposed.json")
            .getAsJsonArray("values").get(0).getAsJsonObject();
        assertEquals(ARCANA+"ashen_ember_barrens",optional.get("id").getAsString());
        assertFalse(optional.get("required").getAsBoolean());
        try(var texture=getClass().getResourceAsStream(ASSETS+"textures/item/raw_ember.png")){
            assertNotNull(texture);
            var image=ImageIO.read(texture);
            assertEquals(16,image.getWidth());assertEquals(16,image.getHeight());
        }
    }

    @Test void naturalHabitatUsesTheDocumentedVanillaBiomesAndOptionalCustomMarsh() throws IOException {
        assertEquals(List.of("minecraft:jungle","minecraft:sparse_jungle","minecraft:bamboo_jungle",
            "minecraft:swamp","minecraft:mangrove_swamp",ARCANA+"verdant_spore_marsh"),
            tag(DATA+"tags/worldgen/biome/natural_caustic_spider.json"));
        var marsh=json(DATA+"tags/worldgen/biome/natural_caustic_spider.json").getAsJsonArray("values").get(5).getAsJsonObject();
        assertFalse(marsh.get("required").getAsBoolean());
        assertTrue(tag(DATA+"tags/worldgen/biome/ore_aquamarine_trench.json").contains("minecraft:deep_ocean"));
        assertTrue(tag(DATA+"tags/worldgen/biome/ore_verdant_lush_dense.json").contains("minecraft:lush_caves"));
    }

    @Test void existingNaturalSpiderTableKeepsIndependentRollsAndCertainString() throws IOException {
        var pools=json(DATA+"loot_table/entities/caustic_spider.json").getAsJsonArray("pools");
        assertEquals(3,pools.size());
        var names=List.of(ARCANA+"raw_verdant",ARCANA+"caustic_mushroom_extract","minecraft:string");
        for(int i=0;i<3;i++){
            var pool=pools.get(i).getAsJsonObject();
            assertEquals(1,pool.get("rolls").getAsInt());
            assertEquals(names.get(i),pool.getAsJsonArray("entries").get(0).getAsJsonObject().get("name").getAsString());
            if(i<2){
                var conditions=pool.getAsJsonArray("conditions");
                assertEquals(1,conditions.size());
                assertEquals(i==0?.50:.35,conditions.get(0).getAsJsonObject().get("chance").getAsDouble(),1e-6);
            }else assertFalse(pool.has("conditions"));
        }
    }

    @Test void oreModelsAndNativeTexturesResolveToAllCanonicalBlocks() throws IOException {
        for(var ore:ORES){
            var block=json(ASSETS+"blockstates/"+ore+".json").getAsJsonObject("variants").getAsJsonObject("");
            assertEquals(ARCANA+"block/"+ore,block.get("model").getAsString());
            var blockModel=json(ASSETS+"models/block/"+ore+".json");
            assertEquals(ARCANA+"block/"+ore,blockModel.getAsJsonObject("textures").get("all").getAsString());
            assertEquals(ARCANA+"block/"+ore,json(ASSETS+"models/item/"+ore+".json").get("parent").getAsString());
            try(var texture=getClass().getResourceAsStream(ASSETS+"textures/block/"+ore+".png")){
                assertNotNull(texture);
                var image=ImageIO.read(texture);
                assertEquals(16,image.getWidth());assertEquals(16,image.getHeight());
            }
        }
    }
}
