package com.arcanaworld;

import com.arcanaworld.magic.SkillCatalog;
import com.arcanaworld.magic.SkillDefinition;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SkillCatalogTest {
    static JsonObject json() {
        try (var stream = SkillCatalogTest.class.getResourceAsStream("/data/arcanaworld/skills/fire_spark_slash.json")) {
            if (stream == null) throw new IllegalStateException("Missing canonical fixture resource");
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException error) { throw new RuntimeException(error); }
    }
    static SkillDefinition fixture() { return SkillDefinition.parse("fire_spark_slash.json", json()); }

    @Test void invalidReloadPreservesLastValidSnapshotAndReportsFileAndField() {
        var catalog = new SkillCatalog();
        catalog.reload(Map.of("fire_spark_slash.json", json()));
        var original = catalog.get("arcanaworld:fire_spark_slash");
        JsonObject invalid = json(); invalid.addProperty("school_id", "arcanaworld:unknown");
        var error = assertThrows(IllegalArgumentException.class,
                () -> catalog.reload(Map.of("bad.json", invalid)));
        assertTrue(error.getMessage().contains("bad.json: school_id"));
        assertSame(original, catalog.get("arcanaworld:fire_spark_slash"));
        assertThrows(IllegalArgumentException.class, () -> catalog.reload(Map.of()));
        assertSame(original, catalog.get("arcanaworld:fire_spark_slash"));
    }

    @Test void duplicateIdentityFailsRatherThanOverwriting() {
        var catalog = new SkillCatalog();
        var error = assertThrows(IllegalArgumentException.class,
                () -> catalog.reload(Map.of("a.json", json(), "b.json", json())));
        assertTrue(error.getMessage().contains("skill_id: duplicate"));
    }

    @Test void unitMismatchStringNumbersAndInvalidGeometryFailClosed() {
        JsonObject seconds = json(); seconds.addProperty("cooldown_seconds", 1.2);
        assertThrows(IllegalArgumentException.class, () -> SkillDefinition.parse("seconds.json", seconds));
        JsonObject text = json(); text.addProperty("mana_cost", "14");
        assertThrows(IllegalArgumentException.class, () -> SkillDefinition.parse("text.json", text));
        JsonObject fraction = json(); fraction.addProperty("cast_ticks", 4.5);
        assertThrows(IllegalArgumentException.class, () -> SkillDefinition.parse("fraction.json", fraction));
        JsonObject box = json(); box.getAsJsonObject("hitbox_dimensions").addProperty("width", 0);
        assertThrows(IllegalArgumentException.class, () -> SkillDefinition.parse("box.json", box));
    }
}
