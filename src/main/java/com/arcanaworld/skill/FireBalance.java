package com.arcanaworld.skill;

import java.util.HashMap;
import java.util.Map;

/**
 * Central balance overlay for the 24 Fire skills.
 *
 * <p>{@link SkillRegistry} keeps the <b>baseline</b> values from
 * {@code docs/ArcanaWorld_Fire_Skills_v2_Animation_VFX.md}. This class layers
 * the requested global rebalance on top of them so the design baseline stays
 * readable and every multiplier lives in exactly one place:</p>
 *
 * <ul>
 *   <li><b>Damage</b> – applied exactly once, inside
 *   {@code FireSkillEngine.applyHit}, to every direct Fire hit (projectile,
 *   AoE, pulse, reflect, trail, wave). Burn DoT is a shared tier-based status
 *   and is <i>not</i> multiplied, so it can never be scaled twice.</li>
 *   <li><b>Area</b> – applied once when the tuning table is built. For circular
 *   and square areas the radius is multiplied by {@link #AREA_RADIUS_SCALE}
 *   (√3 ≈ 1.732 → ≥3× affected area). Cones/walls scale two dimensions by the
 *   same factor, which also yields ≥3× area.</li>
 * </ul>
 */
public final class FireBalance {
    /** Radius multiplier giving ~5× affected area (2.25² = 5.0625) for grand, impactful AoE skills. */
    public static final float AREA_RADIUS_SCALE = 2.25f;

    /** Law of Flame release wave radius: 32 blocks → 64-block (4 chunk) diameter. */
    public static final float LAW_OF_FLAME_RADIUS = 32.0f;
    /** Law of Flame wave target cap (baseline maxTargets 16 is too low for a 64-block field). */
    public static final int LAW_OF_FLAME_MAX_TARGETS = 64;

    /** Buff & Defensive skills duration (1 minute = 1200 ticks) and cooldown (1m30s = 1800 ticks). */
    public static final int BUFF_DURATION_TICKS = 1200;
    public static final int BUFF_COOLDOWN_TICKS = 1800;

    /** Falling Ember terrain destruction (server config switch). */
    public static boolean fallingEmberDestroysTerrain = true;
    public static final float FALLING_EMBER_CRATER_RADIUS = 2.5f;
    public static final int FALLING_EMBER_MAX_BLOCKS = 40;

    /** Firewall thickness (blocks) baseline 1.5 → scaled. */
    public static final float FIREWALL_BASE_HALF_THICKNESS = 0.75f;

    private static final Map<String, Entry> ENTRIES = new HashMap<>();

    static {
        //            id                    damage  area?  role
        put("fire_bolt",          1.8f, false);  // quick projectile
        put("ember_needle",       2.0f, false);  // precision single target
        put("ember_step",         1.5f, false);  // mobility (contact/trail)
        put("flame_breath",       1.8f, true);   // short cone channel
        put("blazing_burst",      2.0f, true);   // instant AoE
        put("flame_guard",        1.6f, false);  // reflect only
        put("thermal_edge",       1.6f, false);  // buff + reflect/slash scaling
        put("ember_volley",       1.8f, false);  // 3 quick bolts (multiplier per bolt, once)
        put("inferno_impact",     2.2f, true);   // telegraphed heavy AoE
        put("ember_snare",        2.0f, true);   // trap
        put("molten_core",        2.2f, false);  // strong single target + detonation
        put("cinder_reversal",    2.2f, true);   // counter burst
        put("flame_domain",       2.0f, true);   // DoT zone
        put("flame_serpent",      2.3f, false);  // piercing line (width scaled separately)
        put("falling_ember",      2.4f, true);   // meteor
        put("firewall",           2.0f, true);   // barrier
        put("blazing_afterimage", 2.0f, true);   // dash + delayed burst
        put("infernal_ring",      2.2f, true);   // ring zone
        put("inferno_mantle",     1.8f, false);  // reflect only
        put("thermal_overload",   2.3f, true);   // heat burst
        put("solar_core",         2.7f, true);   // ultimate zone
        put("infernal_prison",    2.6f, true);   // ultimate ring
        put("final_ember",        2.8f, true);   // ultimate burst
        put("law_of_flame",       3.0f, false);  // ultimate wave (radius overridden to 32)
    }

    private FireBalance() {
    }

    private static void put(String id, float damage, boolean scalesArea) {
        ENTRIES.put(id, new Entry(damage, scalesArea));
    }

    public static float damageMultiplier(ArcanaSkill skill) {
        if (skill == null) {
            return 1.0f;
        }
        return tierDamage(skill.tier());
    }

    public static float tierDamage(int tier) {
        return switch (tier) {
            case 1 -> 1.5f;
            case 2 -> 1.8f;
            case 3 -> 2.1f;
            case 4 -> 2.4f;
            case 5 -> 2.7f;
            default -> 3.0f;
        };
    }

    public static float tierRange(int tier) {
        return switch (tier) {
            case 1 -> 2.0f;
            case 2 -> 2.5f;
            case 3 -> 3.0f;
            case 4 -> 3.5f;
            case 5 -> 4.0f;
            default -> 5.0f;
        };
    }

    private static int tier(String path) {
        return switch (path) {
            case "fire_bolt", "ember_needle", "ember_step", "flame_breath" -> 1;
            case "blazing_burst", "flame_guard", "thermal_edge", "ember_volley" -> 2;
            case "inferno_impact", "ember_snare", "molten_core", "cinder_reversal" -> 3;
            case "flame_domain", "flame_serpent", "falling_ember", "firewall" -> 4;
            case "blazing_afterimage", "infernal_ring", "inferno_mantle", "thermal_overload" -> 5;
            default -> 6;
        };
    }

    /** Radius after the area rebalance (baseline radius in, effective radius out). */
    public static float scaledRadius(String path, float baseRadius) {
        if ("law_of_flame".equals(path)) {
            return baseRadius * tierRange(6);
        }
        Entry entry = ENTRIES.get(path);
        return entry != null && entry.scalesArea ? baseRadius * tierRange(tier(path)) : baseRadius;
    }

    /** Width after rebalance: cones/walls/serpent line widen; buffs/shields keep their width. */
    public static float scaledWidth(String path, float baseWidth) {
        return switch (path) {
            case "flame_breath", "firewall", "flame_serpent" -> baseWidth * tierRange(tier(path));
            default -> baseWidth;
        };
    }

    /** Cone length: Flame Breath scales length and width (1.75 × 1.75 ≈ 3.06× area). */
    public static float scaledCastRange(String path, float baseRange) {
        return baseRange * tierRange(tier(path));
    }

    public static float firewallHalfThickness() {
        return FIREWALL_BASE_HALF_THICKNESS * AREA_RADIUS_SCALE;
    }

    private record Entry(float damage, boolean scalesArea) {
    }
}
