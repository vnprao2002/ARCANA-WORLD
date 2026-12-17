package com.arcanaworld.magic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Set;

/** Typed runtime contract for the implemented slash executor; values come from File03 §3.4. */
public record SkillDefinition(String id, String school, int castTicks, int manaCost, int cooldownTicks,
        double range, double width, double height, double length, double damage, int maxTargets,
        double pveMultiplier, double pvpMultiplier, int burnTicks, double burnDps, String damageType,
        String vfx, String sound, double masteryDamageMaxBonus, double masteryManaMaxReduction) {
    private static final Set<String> SCHOOLS = Set.of("fire", "water", "earth", "wind", "plant",
            "lightning", "ice", "metal", "poison", "light", "shadow", "sound", "blood", "gravity",
            "spatial", "chrono", "chaos");

    public static SkillDefinition parse(String file, JsonObject json) {
        try {
            fields(json, "skill_id", "school_id", "tier", "slot_index", "primary_role", "secondary_role",
                    "cast_type", "target_type", "range_meters", "hitbox_dimensions", "cast_ticks",
                    "mana_cost", "cooldown_ticks", "base_damage", "damage_type", "max_targets",
                    "status_effects", "interrupt_rule", "pve_pvp_modifier", "scaling", "vfx_sfx", "parameter_status");
            String id = identity(json, "skill_id");
            String school = identity(json, "school_id");
            if (!SCHOOLS.contains(school.substring("arcanaworld:".length()))) fail("school_id", "unknown school");
            integer(json, "tier", 1, 4); integer(json, "slot_index", 1, 4);
            require(json, "primary_role", "SINGLE_TARGET_CADENCE");
            require(json, "secondary_role", "UTILITY");
            require(json, "cast_type", "INSTANT_SLASH");
            require(json, "target_type", "ORIENTED_BOX");
            require(json, "parameter_status", "STARTING_VALUE");
            require(json, "interrupt_rule", "CANCEL_ON_HARD_CC_OR_DEATH_BEFORE_IMPACT_TICK");
            JsonObject box = object(json, "hitbox_dimensions");
            fields(box, "width", "height", "length");
            double range = number(json, "range_meters", true);
            double width = number(box, "width", true), height = number(box, "height", true);
            double length = number(box, "length", true);
            if (length > range) fail("hitbox_dimensions.length", "exceeds range_meters");
            JsonObject pvp = object(json, "pve_pvp_modifier");
            fields(pvp, "pve_multiplier", "pvp_multiplier");
            JsonObject scaling = object(json, "scaling");
            fields(scaling, "mastery_damage_max_bonus", "mastery_mana_max_reduction", "global_mana_reduction_hard_cap");
            double masteryDamage = fraction(scaling, "mastery_damage_max_bonus");
            double masteryMana = fraction(scaling, "mastery_mana_max_reduction");
            if (masteryDamage > .20 || masteryMana > .20) fail("scaling", "Mastery hard cap is20%");
            if (fraction(scaling, "global_mana_reduction_hard_cap") != .40)
                fail("scaling.global_mana_reduction_hard_cap", "must retain global40% cap");
            if (!json.get("status_effects").isJsonArray() || json.getAsJsonArray("status_effects").size() != 1)
                fail("status_effects", "slash executor requires exactly one Burn definition");
            if (!json.getAsJsonArray("status_effects").get(0).isJsonObject()) fail("status_effects[0]", "expected object");
            JsonObject burn = json.getAsJsonArray("status_effects").get(0).getAsJsonObject();
            fields(burn, "effect_id", "duration_ticks", "dps", "stacking_rule");
            require(burn, "effect_id", "arcanaworld:burn");
            require(burn, "stacking_rule", "REFRESH_DURATION_KEEP_HIGHEST_POTENCY");
            JsonObject fx = object(json, "vfx_sfx"); fields(fx, "client_vfx_id", "sound_event");
            return new SkillDefinition(id, school, integer(json, "cast_ticks", 0, Integer.MAX_VALUE),
                    integer(json, "mana_cost", 0, Integer.MAX_VALUE),
                    integer(json, "cooldown_ticks", 1, Integer.MAX_VALUE), range, width, height, length,
                    number(json, "base_damage", false), integer(json, "max_targets", 1, 16),
                    fraction(pvp, "pve_multiplier"), fraction(pvp, "pvp_multiplier"),
                    integer(burn, "duration_ticks", 1, Integer.MAX_VALUE), number(burn, "dps", false),
                    identity(json, "damage_type"), identity(fx, "client_vfx_id"), identity(fx, "sound_event"),
                    masteryDamage, masteryMana);
        } catch (RuntimeException error) {
            throw new IllegalArgumentException(file + ": " + error.getMessage(), error);
        }
    }

    private static void fail(String field, String message) { throw new IllegalArgumentException(field + ": " + message); }
    private static void fields(JsonObject json, String... names) {
        Set<String> allowed = Set.of(names);
        for (String name : names) if (!json.has(name) || json.get(name).isJsonNull()) fail(name, "required");
        for (String key : json.keySet()) if (!allowed.contains(key)) fail(key, "unknown field/unit");
    }
    private static String string(JsonObject json, String key) {
        JsonElement value = json.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) fail(key, "expected string");
        return value.getAsString();
    }
    private static String identity(JsonObject json, String key) {
        String value = string(json, key);
        if (!value.matches("arcanaworld:[a-z0-9_./-]+")) fail(key, "invalid namespaced identity");
        return value;
    }
    private static void require(JsonObject json, String key, String expected) {
        if (!string(json, key).equals(expected)) fail(key, "unsupported by slash executor; expected " + expected);
    }
    private static JsonObject object(JsonObject json, String key) {
        if (!json.has(key) || !json.get(key).isJsonObject()) fail(key, "expected object");
        return json.getAsJsonObject(key);
    }
    private static double number(JsonObject json, String key, boolean positive) {
        JsonElement value = json.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) fail(key, "expected number");
        double result = value.getAsDouble();
        if (!Double.isFinite(result) || result < 0 || (positive && result == 0)) fail(key, "invalid nonnegative/positive number");
        return result;
    }
    private static int integer(JsonObject json, String key, int min, int max) {
        double value = number(json, key, false);
        if (value != Math.rint(value) || value < min || value > max) fail(key, "expected integer in range");
        return (int) value;
    }
    private static double fraction(JsonObject json, String key) {
        double value = number(json, key, false);
        if (value > 1) fail(key, "expected fraction, not percentage");
        return value;
    }
}
