package com.arcanaworld.magic;

import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reload builds a complete candidate before publishing; failure leaves the last valid catalog. */
public final class SkillCatalog {
    private volatile Map<String, SkillDefinition> definitions = Map.of();

    public synchronized void reload(Map<String, JsonObject> files) {
        Map<String, SkillDefinition> next = new LinkedHashMap<>();
        for (var entry : files.entrySet()) {
            SkillDefinition skill = SkillDefinition.parse(entry.getKey(), entry.getValue());
            if (next.putIfAbsent(skill.id(), skill) != null)
                throw new IllegalArgumentException(entry.getKey() + ": skill_id: duplicate " + skill.id());
        }
        if (!next.containsKey("arcanaworld:fire_spark_slash"))
            throw new IllegalArgumentException("skills/fire_spark_slash.json: skill_id: required fixture missing");
        definitions = Map.copyOf(next);
    }

    public SkillDefinition get(String id) {
        SkillDefinition skill = definitions.get(id);
        if (skill == null) throw new IllegalStateException("Skill not loaded: " + id);
        return skill;
    }
}
