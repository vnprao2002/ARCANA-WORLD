package com.arcanaworld.data;
import com.arcanaworld.magic.SkillContract;

import com.google.gson.*;
import java.util.*;

/** Immutable identity/tuning snapshot. Legacy geometry is deliberately not an execution contract. */
public final class ContentCatalog {
    public enum PassiveType { A, B, C, D }
    public record School(String id, String passiveId, PassiveType type) {}
    public record Skill(String id, String school, int tier, int mana, int cooldownTicks,
                        int windupTicks, double range, double damageHp, int maxTargets) {
        public SkillContract contract(){return SkillContract.legacyAudit(id,school,windupTicks);}
    }
    public record Snapshot(long revision, Map<String, School> schools, Map<String, Skill> skills) {
        public Snapshot { schools = Map.copyOf(schools); skills = Map.copyOf(skills); }
    }
    private static final Map<String, School> SCHOOLS;
    static {
        Map<String, School> schools = new LinkedHashMap<>();
        String[] entries = {"fire:fire_ember_affinity:A", "water:water_tidal_response:C", "earth:earth_stone_anchor:C",
            "wind:wind_lightness:A", "plant:plant_living_bark:C", "lightning:lightning_voltage_reservoir:D",
            "ice:ice_frost_reaction:C", "metal:metal_guard_assault:B", "poison:poison_toxic_affinity:A",
            "light:light_last_bastion:C", "shadow:shadow_veil_assault:B", "sound:sound_resonance_modes:B",
            "blood:blood_sanguine_instinct:C", "gravity:gravity_polarity:B", "spatial:spatial_stability:A",
            "chrono:chrono_temporal_rhythm:D", "chaos:chaos_entropy_cycle:D"};
        for (String entry : entries) {
            String[] p = entry.split(":");
            String id = "arcanaworld:" + p[0];
            schools.put(id, new School(id, "arcanaworld:" + p[1], PassiveType.valueOf(p[2])));
        }
        SCHOOLS = Map.copyOf(schools);
    }
    private volatile Snapshot current;
    private static final Map<String,String> EXPECTED=loadIdentities();
    public static Set<String> knownSkillIds(){return EXPECTED.keySet();}
    private static Map<String,String> loadIdentities(){
        try(var in=ContentCatalog.class.getResourceAsStream("/content_identities.json")){
            if(in==null)throw new IllegalStateException("Canonical identity manifest missing");
            JsonArray entries=JsonParser.parseReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
            Map<String,String> ids=new HashMap<>();for(JsonElement entry:entries){var j=entry.getAsJsonObject();if(ids.put(string(j,"id"),string(j,"school")+":"+integer(j,"tier",1,4))!=null)throw new IllegalStateException("Duplicate identity manifest entry");}
            if(ids.size()!=68)throw new IllegalStateException("Invalid identity manifest count");return Map.copyOf(ids);
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    public Snapshot current() {
        Snapshot result = current;
        if (result == null) throw new IllegalStateException("No valid content snapshot loaded");
        return result;
    }
    public static Map<String, School> schools() { return SCHOOLS; }
    /** All validation precedes the single publish. Duplicate IDs must be detected before map construction. */
    public synchronized Snapshot reload(Collection<JsonObject> definitions) {
        Map<String, Skill> skills = new LinkedHashMap<>();
        Set<String> slots = new HashSet<>();
        for (JsonObject json : definitions) {
            String id = string(json, "skill_id"), school = string(json, "school_id");
            if (!id.matches("arcanaworld:[a-z0-9_./-]+") || !SCHOOLS.containsKey(school))
                throw new IllegalArgumentException("Invalid skill/school: " + id + " / " + school);
            int tier = integer(json, "tier", 1, 4);
            if(!(school+":"+tier).equals(EXPECTED.get(id)))throw new IllegalArgumentException("Unknown/mismatched canonical identity: "+id);
            if (integer(json, "slot_index", 1, 4) != tier) throw new IllegalArgumentException("Slot/tier mismatch: " + id);
            if (!slots.add(school + ":" + tier)) throw new IllegalArgumentException("Duplicate school slot: " + id);
            double cooldown = number(json, "cooldown_seconds", 0, 120);
            JsonObject presentation = json.getAsJsonObject("presentation");
            if (presentation == null || !id.equals(string(presentation, "vfx_id")))
                throw new IllegalArgumentException("Missing/mismatched VFX reference: " + id);
            String status = string(json, "parameter_status");
            if (!Set.of("FINAL", "STARTING_VALUE", "TBD").contains(status)) throw new IllegalArgumentException("Invalid parameter status");
            for(String field:List.of("primary_role","cast_type","target_type","interrupt_rule"))string(json,field);
            Skill skill = new Skill(id, school, tier, integer(json, "mana_cost", 0, 250),
                (int)Math.round(cooldown * 20), integer(json, "cast_ticks", 0, 100),
                number(json, "range_meters", 0, 64), number(json, "base_damage", 0, 100),
                integer(json, "max_targets", 1, 16));
            if (skills.putIfAbsent(id, skill) != null) throw new IllegalArgumentException("Duplicate skill: " + id);
        }
        if (skills.size() != 68 || slots.size() != 68) throw new IllegalArgumentException("Expected 17 x 4 skills, got " + skills.size());
        Snapshot candidate = new Snapshot(current == null ? 1 : Math.addExact(current.revision(), 1), SCHOOLS, skills);
        current = candidate;
        return candidate;
    }
    public static String string(JsonObject json, String key) {
        JsonElement value = json.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString() || value.getAsString().isBlank())
            throw new IllegalArgumentException("Missing string " + key);
        return value.getAsString();
    }
    public static double number(JsonObject json, String key, double min, double max) {
        JsonElement value = json.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber())
            throw new IllegalArgumentException("Missing number " + key);
        double result = value.getAsDouble();
        if (!Double.isFinite(result) || result < min || result > max) throw new IllegalArgumentException("Out of bounds " + key);
        return result;
    }
    public static int integer(JsonObject json, String key, int min, int max) {
        double value = number(json, key, min, max);
        if (value != Math.rint(value)) throw new IllegalArgumentException("Not an integer: " + key);
        return (int)value;
    }
}
