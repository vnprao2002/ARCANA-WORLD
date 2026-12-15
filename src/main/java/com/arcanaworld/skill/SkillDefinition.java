package com.arcanaworld.skill;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.Identifier;

import java.util.Set;

/**
 * Data-driven definition for an Arcana World canonical skill, matching
 * {@code docs/schemas/skill.schema.json} with optional client presentation metadata.
 */
public record SkillDefinition(
        Identifier skillId,
        Identifier schoolId,
        int tier,
        int slotIndex,
        String primaryRole,
        String secondaryRole,
        String castType,
        String targetType,
        int manaCost,
        double cooldownSeconds,
        int castTicks,
        double rangeMeters,
        double baseDamage,
        int maxTargets,
        String interruptRule,
        String parameterStatus,
        Presentation presentation
) {
    public static final Set<String> VALID_ROLES = Set.of(
            "SINGLE_TARGET_CADENCE", "BURST", "SUSTAIN", "MOBILITY",
            "CONTROL", "DEFENSE_BARRIER", "UTILITY", "SUMMON_ZONE", "ULTIMATE"
    );

    public static final Set<String> VALID_CAST_TYPES = Set.of(
            "INSTANT", "ENVIRONMENTAL", "SEQUENTIAL", "SUMMONING", "SKYFALL",
            "GROUND_ERUPTION", "ORGANIC", "CHAIN", "MULTI_POINT", "EMERGENCE",
            "TRANSFORMATION", "SUSPENSION", "INVISIBLE", "CONSTELLATION", "RECURSIVE"
    );

    public static final Set<String> VALID_TARGET_TYPES = Set.of(
            "SELF", "SINGLE_RAY", "PROJECTILE", "CONE",
            "LINE_BOX", "SPHERE_AOE", "CYLINDER_ZONE", "GROUND_TARGET"
    );

    public static final Set<String> VALID_INTERRUPT_RULES = Set.of(
            "NONE", "CANCEL_ON_HARD_CC", "CANCEL_ON_DAMAGE_OR_CC"
    );

    public static final Set<String> VALID_PARAMETER_STATUS = Set.of(
            "FINAL", "STARTING_VALUE", "TBD"
    );

    /**
     * Optional client presentation metadata (cast pose, telegraph decal, VFX & 4-stage SFX IDs).
     */
    public record Presentation(
            String castPose,
            String telegraphDecal,
            String vfxId,
            String windupSfx,
            String castSfx,
            String travelSfx,
            String impactSfx
    ) {
        public static Presentation defaultFor(String school, String skillPath, boolean isUltimate) {
            return new Presentation(
                    isUltimate ? "TWO_HAND_SKYWARD_CHANNEL" : "ONE_HAND_CAST",
                    isUltimate ? "ULTIMATE_RING" : "NONE",
                    "arcanaworld:" + skillPath,
                    "arcanaworld:skill." + school + ".windup",
                    "arcanaworld:skill." + school + ".cast",
                    "arcanaworld:skill." + school + ".travel",
                    "arcanaworld:skill." + school + ".impact"
            );
        }
    }

    /**
     * Parses a {@link SkillDefinition} from JSON and clamps numeric fields to SSOT Global Caps.
     * Throws {@link IllegalArgumentException} if required schema fields are missing or invalid.
     */
    public static SkillDefinition fromJson(JsonObject json) {
        if (json == null) {
            throw new IllegalArgumentException("Skill JSON cannot be null");
        }
        Identifier skillId = Identifier.of(requireString(json, "skill_id"));
        Identifier schoolId = Identifier.of(requireString(json, "school_id"));
        int tier = requireInt(json, "tier");
        int slotIndex = requireInt(json, "slot_index");
        String primaryRole = requireString(json, "primary_role");
        String secondaryRole = json.has("secondary_role") && !json.get("secondary_role").isJsonNull()
                ? json.get("secondary_role").getAsString() : null;
        String castType = requireString(json, "cast_type");
        String targetType = requireString(json, "target_type");
        int manaCost = requireInt(json, "mana_cost");
        double cooldownSeconds = requireDouble(json, "cooldown_seconds");
        int castTicks = requireInt(json, "cast_ticks");
        double rangeMeters = requireDouble(json, "range_meters");
        double baseDamage = requireDouble(json, "base_damage");
        int maxTargets = requireInt(json, "max_targets");
        String interruptRule = json.has("interrupt_rule") && !json.get("interrupt_rule").isJsonNull()
                ? json.get("interrupt_rule").getAsString() : "CANCEL_ON_HARD_CC";
        String parameterStatus = requireString(json, "parameter_status");

        if (tier < 1 || tier > 4) {
            throw new IllegalArgumentException("tier out of range 1..4: " + tier);
        }
        if (slotIndex < 1 || slotIndex > 4) {
            throw new IllegalArgumentException("slot_index out of range 1..4: " + slotIndex);
        }
        if (!VALID_ROLES.contains(primaryRole)) {
            throw new IllegalArgumentException("Invalid primary_role: " + primaryRole);
        }
        if (!VALID_CAST_TYPES.contains(castType)) {
            throw new IllegalArgumentException("Invalid cast_type: " + castType);
        }
        if (!VALID_TARGET_TYPES.contains(targetType)) {
            throw new IllegalArgumentException("Invalid target_type: " + targetType);
        }
        if (!VALID_INTERRUPT_RULES.contains(interruptRule)) {
            throw new IllegalArgumentException("Invalid interrupt_rule: " + interruptRule);
        }
        if (!VALID_PARAMETER_STATUS.contains(parameterStatus)) {
            throw new IllegalArgumentException("Invalid parameter_status: " + parameterStatus);
        }

        Presentation presentation = parsePresentation(json, schoolId.getPath(), skillId.getPath(), tier == 4);
        return new SkillDefinition(
                skillId, schoolId, tier, slotIndex, primaryRole, secondaryRole,
                castType, targetType, manaCost, cooldownSeconds, castTicks,
                rangeMeters, baseDamage, maxTargets, interruptRule, parameterStatus,
                presentation
        ).clampToCaps();
    }

    /**
     * Enforces SSOT schema & server safety bounds on numeric values.
     */
    public SkillDefinition clampToCaps() {
        int clampedMana = Math.max(0, Math.min(250, manaCost));
        double clampedCd = Math.max(0.5, Math.min(120.0, cooldownSeconds));
        int clampedCast = Math.max(0, Math.min(100, castTicks));
        double clampedRange = Math.max(0.0, Math.min(64.0, rangeMeters));
        double clampedDmg = Math.max(0.0, Math.min(100.0, baseDamage));
        int clampedTargets = Math.max(1, Math.min(16, maxTargets));
        return new SkillDefinition(
                skillId, schoolId, tier, slotIndex, primaryRole, secondaryRole,
                castType, targetType, clampedMana, clampedCd, clampedCast,
                clampedRange, clampedDmg, clampedTargets, interruptRule, parameterStatus,
                presentation
        );
    }

    public int cooldownTicks() {
        return Math.max(10, (int) Math.round(cooldownSeconds * 20.0));
    }

    private static Presentation parsePresentation(JsonObject root, String school, String path, boolean isUlt) {
        Presentation def = Presentation.defaultFor(school, path, isUlt);
        if (!root.has("presentation") || !root.get("presentation").isJsonObject()) {
            return def;
        }
        JsonObject p = root.getAsJsonObject("presentation");
        String pose = optString(p, "cast_pose", def.castPose());
        String decal = optString(p, "telegraph_decal", def.telegraphDecal());
        String vfxId = optString(p, "vfx_id", def.vfxId());
        String windup = def.windupSfx();
        String cast = def.castSfx();
        String travel = def.travelSfx();
        String impact = def.impactSfx();
        if (p.has("sfx_profile") && p.get("sfx_profile").isJsonObject()) {
            JsonObject sfx = p.getAsJsonObject("sfx_profile");
            windup = optString(sfx, "windup", windup);
            cast = optString(sfx, "cast", cast);
            travel = optString(sfx, "travel", travel);
            impact = optString(sfx, "impact", impact);
        }
        return new Presentation(pose, decal, vfxId, windup, cast, travel, impact);
    }

    private static String requireString(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            throw new IllegalArgumentException("Missing string field: " + key);
        }
        return el.getAsString();
    }

    private static int requireInt(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            throw new IllegalArgumentException("Missing integer field: " + key);
        }
        return el.getAsInt();
    }

    private static double requireDouble(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            throw new IllegalArgumentException("Missing number field: " + key);
        }
        return el.getAsDouble();
    }

    private static String optString(JsonObject obj, String key, String fallback) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return fallback;
        }
        return el.getAsString();
    }
}
