package com.arcanaworld.data;

import com.arcanaworld.skill.SkillDefinition;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.sound.ArcanaSoundEvents;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaDataLoadersTest {

    @Test
    void testParseValidJson() {
        String json = "{\"skill_id\": \"fire_blast\", \"mana_cost\": 25, \"cooldown_ticks\": 40}";
        JsonObject obj = ArcanaDataLoaders.parseJsonSafely(json, "test_valid");

        assertNotNull(obj);
        assertEquals("fire_blast", obj.get("skill_id").getAsString());
        assertEquals(25, obj.get("mana_cost").getAsInt());
        assertEquals(40, obj.get("cooldown_ticks").getAsInt());
    }

    @Test
    void testParseInvalidJsonReturnsNullWithoutThrowing() {
        String malformedJson = "{ unquoted_key: missing_bracket, ";

        JsonObject obj = assertDoesNotThrow(() -> ArcanaDataLoaders.parseJsonSafely(malformedJson, "test_invalid"));
        assertNull(obj);
    }

    @Test
    void testAll68CanonicalSkillJsonsParseAndMatchRegistry() throws IOException {
        Path skillsRoot = Paths.get("src/main/resources/data/arcanaworld/skills");
        assertTrue(Files.isDirectory(skillsRoot), "Canonical skills data directory must exist");

        List<Path> jsonFiles;
        try (Stream<Path> walk = Files.walk(skillsRoot)) {
            jsonFiles = walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json")).toList();
        }
        assertEquals(68, jsonFiles.size(), "Must have exactly 68 canonical skill JSON files");

        Map<Identifier, SkillDefinition> loaded = new LinkedHashMap<>();
        for (Path file : jsonFiles) {
            String raw = Files.readString(file);
            JsonObject obj = ArcanaDataLoaders.parseJsonSafely(raw, file.toString());
            assertNotNull(obj, "Skill JSON must parse cleanly: " + file);

            SkillDefinition def = assertDoesNotThrow(() -> SkillDefinition.fromJson(obj),
                    "SkillDefinition.fromJson failed for: " + file);
            assertNotNull(SkillRegistry.get(def.skillId()),
                    "Skill ID in JSON must exist in SkillRegistry: " + def.skillId());
            assertNotNull(def.presentation(), "Presentation metadata should be populated");
            loaded.put(def.skillId(), def);
        }

        assertEquals(68, loaded.size(), "All 68 skill IDs must be unique");

        SkillRegistry.applyLoadedDefinitions(loaded);
        assertEquals(68, SkillRegistry.allDefinitions().size());
        assertNotNull(SkillRegistry.getDefinition(Identifier.of("arcanaworld", "fire_meteor_cataclysm")));
        assertEquals(4, SkillRegistry.getDefinition(Identifier.of("arcanaworld", "gravity_event_horizon")).tier());
    }

    @Test
    void testSkillDefinitionClampsToGlobalCaps() {
        SkillDefinition raw = new SkillDefinition(
                Identifier.of("arcanaworld", "test_skill"),
                Identifier.of("arcanaworld", "fire"),
                4, 4, "ULTIMATE", "BURST", "SKYFALL", "GROUND_TARGET",
                999, 0.1, 250, 120.0, 500.0, 64,
                "CANCEL_ON_HARD_CC", "FINAL",
                SkillDefinition.Presentation.defaultFor("fire", "test_skill", true)
        );
        SkillDefinition clamped = raw.clampToCaps();
        assertEquals(250, clamped.manaCost());
        assertEquals(0.5, clamped.cooldownSeconds(), 1e-6);
        assertEquals(100, clamped.castTicks());
        assertEquals(64.0, clamped.rangeMeters(), 1e-6);
        assertEquals(100.0, clamped.baseDamage(), 1e-6);
        assertEquals(16, clamped.maxTargets());
    }

    @Test
    void testFourStageSfxEventsAndSoundsJsonCoverage() throws IOException {
        assertEquals(68, ArcanaSoundEvents.allSkillStageEvents().size(),
                "17 schools x 4 stages must register 68 SoundEvents");

        Path soundsFile = Paths.get("src/main/resources/assets/arcanaworld/sounds.json");
        assertTrue(Files.exists(soundsFile), "assets/arcanaworld/sounds.json must exist");
        JsonObject soundsJson = JsonParser.parseString(Files.readString(soundsFile)).getAsJsonObject();

        for (String key : ArcanaSoundEvents.allSkillStageEvents().keySet()) {
            assertTrue(soundsJson.has(key), "sounds.json missing skill stage entry: " + key);
        }
        assertTrue(soundsJson.has("ui.mana_depleted"));
        assertTrue(soundsJson.has("ui.wheel_select"));
        assertTrue(soundsJson.has("ui.cast_interrupt"));
        assertTrue(soundsJson.has("boss.telegraph_warn"));
        assertTrue(soundsJson.has("boss.heavy_impact"));
    }

    @Test
    void testSoundsJsonUsesValidMinecraft1211SoundEvents() throws Exception {
        java.util.Set<String> vanillaSoundFieldNames = new java.util.HashSet<>();
        for (java.lang.reflect.Field field : net.minecraft.sound.SoundEvents.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                vanillaSoundFieldNames.add(field.getName());
            }
        }
        assertFalse(vanillaSoundFieldNames.isEmpty(), "Must inspect vanilla 1.21.1 SoundEvents fields");

        Path soundsFile = Paths.get("src/main/resources/assets/arcanaworld/sounds.json");
        JsonObject soundsJson = JsonParser.parseString(Files.readString(soundsFile)).getAsJsonObject();
        assertEquals(73, soundsJson.size(), "sounds.json must contain all 73 registered events");

        for (String eventKey : soundsJson.keySet()) {
            var arr = soundsJson.getAsJsonObject(eventKey).getAsJsonArray("sounds");
            assertNotNull(arr, "Missing sounds array for " + eventKey);
            assertFalse(arr.isEmpty(), "Empty sounds array for " + eventKey);
            for (var el : arr) {
                JsonObject sObj = el.getAsJsonObject();
                assertEquals("event", sObj.get("type").getAsString(),
                        "sounds.json entry must use type=event: " + eventKey);
                String targetId = sObj.get("name").getAsString();
                assertTrue(targetId.startsWith("minecraft:"),
                        "Expected minecraft: SoundEvent ID in " + eventKey + ", got " + targetId);
                String expectedField = targetId.substring("minecraft:".length())
                        .replace('.', '_')
                        .toUpperCase(java.util.Locale.ROOT);
                assertTrue(vanillaSoundFieldNames.contains(expectedField),
                        "Invalid Minecraft 1.21.1 SoundEvent ID '" + targetId + "' (no SoundEvents." + expectedField + ") in " + eventKey);
            }
        }
    }

    @Test
    void testLocalizationParityBetweenEnUsAndViVn() throws IOException {
        Path enPath = Paths.get("src/main/resources/assets/arcanaworld/lang/en_us.json");
        Path viPath = Paths.get("src/main/resources/assets/arcanaworld/lang/vi_vn.json");
        JsonObject en = JsonParser.parseString(Files.readString(enPath)).getAsJsonObject();
        JsonObject vi = JsonParser.parseString(Files.readString(viPath)).getAsJsonObject();

        assertEquals(en.keySet(), vi.keySet(), "en_us.json and vi_vn.json must have identical key sets");
        for (String required : List.of(
                "key.arcanaworld.radial_school_wheel",
                "hud.arcanaworld.school_none",
                "hud.arcanaworld.status_ooc",
                "hud.arcanaworld.status_combat",
                "hud.arcanaworld.slot_weapon",
                "hud.arcanaworld.slot_locked",
                "gui.arcanaworld.radial_wheel.title",
                "gui.arcanaworld.radial_wheel.center_default",
                "gui.arcanaworld.radial_wheel.empty"
        )) {
            assertTrue(en.has(required) && !en.get(required).getAsString().isBlank(), "Missing EN key: " + required);
            assertTrue(vi.has(required) && !vi.get(required).getAsString().isBlank(), "Missing VI key: " + required);
        }
    }

    @Test
    void testAll17CanonicalSchoolTranslationsExistAndNoDuplicates() throws IOException {
        Path enPath = Paths.get("src/main/resources/assets/arcanaworld/lang/en_us.json");
        Path viPath = Paths.get("src/main/resources/assets/arcanaworld/lang/vi_vn.json");

        Map<String, String> en = readLangFileRejectingDuplicates(enPath);
        Map<String, String> vi = readLangFileRejectingDuplicates(viPath);

        assertEquals(en.keySet(), vi.keySet(), "en_us.json and vi_vn.json must maintain exact key parity");

        java.util.Set<String> canonicalSchools = com.arcanaworld.magic.MagicSchoolRegistry.getAllSchoolIds();
        assertEquals(17, canonicalSchools.size(), "Authoritative MagicSchoolRegistry must contain 17 canonical schools");

        for (String schoolId : canonicalSchools) {
            String key = "arcanaworld.school." + schoolId;
            assertTrue(en.containsKey(key), "en_us.json missing canonical school translation key: " + key);
            assertTrue(vi.containsKey(key), "vi_vn.json missing canonical school translation key: " + key);
            assertFalse(en.get(key).isBlank(), "en_us.json has blank translation for: " + key);
            assertFalse(vi.get(key).isBlank(), "vi_vn.json has blank translation for: " + key);
        }
    }

    private static Map<String, String> readLangFileRejectingDuplicates(Path path) throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        try (com.google.gson.stream.JsonReader reader = new com.google.gson.stream.JsonReader(Files.newBufferedReader(path))) {
            reader.beginObject();
            while (reader.hasNext()) {
                String key = reader.nextName();
                String value = reader.nextString();
                assertFalse(map.containsKey(key), "Duplicate translation key '" + key + "' in " + path);
                map.put(key, value);
            }
            reader.endObject();
        }
        return map;
    }
}
