package com.arcanaworld.skill;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Static content registry for the foundation skill catalog.
 *
 * <p>The fire entries mirror the design catalog. Unlock/progression fields are
 * present now so the server can validate them later; the foundation keeps them
 * visible and usable while the player progression save is still being built.</p>
 */
public final class SkillRegistry {
    private static final Map<Identifier, ArcanaSkill> SKILLS = new LinkedHashMap<>();
    private static final Map<Identifier, SkillTuning> TUNING = new LinkedHashMap<>();
    /** Canonical 68-skill index keyed by {@code "school:tier"} (tier 1..4). */
    private static final Map<String, ArcanaSkill> CANONICAL_BY_SCHOOL_TIER = new LinkedHashMap<>();
    private static final java.util.concurrent.atomic.AtomicReference<Map<Identifier, SkillDefinition>> LOADED_DEFINITIONS =
            new java.util.concurrent.atomic.AtomicReference<>(Collections.emptyMap());

    public static final ArcanaSkill FIRE_BOLT = fire(
            "fire_bolt", "projectile", 1, "common", "arcanaworld.skill.fire_bolt", 0,
            9, 32, 4, "fire_projectile_single", 8, 0, 0, 1
    );
    /** Compatibility alias for the original foundation field. */
    public static final ArcanaSkill FIREBALL = FIRE_BOLT;

    public static final ArcanaSkill EMBER_NEEDLE = fire(
            "ember_needle", "precision_projectile", 1, "common", "arcanaworld.skill.ember_needle", -1,
            8, 26, 5, "fire_projectile_precision", 6, 0, 0, 1
    );
    public static final ArcanaSkill EMBER_STEP = fire(
            "ember_step", "mobility", 1, "common", "arcanaworld.skill.ember_step", -1,
            12, 100, 2, "fire_dash_contact", 0, 0, 0, 1
    );
    public static final ArcanaSkill FLAME_BREATH = fire(
            "flame_breath", "cone_channel", 1, "common", "arcanaworld.skill.flame_breath", -1,
            16, 100, 7, "fire_cone_channel", 12, 0, 0, 6
    );

    public static final ArcanaSkill BLAZING_BURST = fire(
            "blazing_burst", "area", 2, "common", "arcanaworld.skill.blazing_burst", -1,
            24, 140, 9, "fire_aoe_instant", 0, 0, 0, 8
    );
    public static final ArcanaSkill FLAME_GUARD = fire(
            "flame_guard", "defense", 2, "common", "arcanaworld.skill.flame_guard", -1,
            22, FireBalance.BUFF_COOLDOWN_TICKS, 5, "fire_guard_reflect", 0, 0, 0, 1
    );
    public static final ArcanaSkill THERMAL_EDGE = fire(
            "thermal_edge", "weapon_buff", 2, "common", "arcanaworld.skill.thermal_edge", -1,
            18, FireBalance.BUFF_COOLDOWN_TICKS, 5, "fire_weapon_buff", 0, 0, 0, 1
    );
    public static final ArcanaSkill EMBER_VOLLEY = fire(
            "ember_volley", "volley", 2, "common", "arcanaworld.skill.ember_volley", -1,
            21, 140, 7, "fire_projectile_volley", 0, 0, 0, 3
    );

    public static final ArcanaSkill INFERNO_IMPACT = fire(
            "inferno_impact", "area", 3, "common", "arcanaworld.skill.inferno_impact", -1,
            34, 200, 13, "fire_aoe_telegraph", 0, 0, 0, 10
    );
    public static final ArcanaSkill EMBER_SNARE = fire(
            "ember_snare", "trap", 3, "common", "arcanaworld.skill.ember_snare", -1,
            27, 240, 10, "fire_trap_area", 0, 0, 0, 6
    );
    public static final ArcanaSkill MOLTEN_CORE = fire(
            "molten_core", "mark", 3, "common", "arcanaworld.skill.molten_core", -1,
            26, 180, 7, "fire_mark_detonate", 15, 0, 0, 1
    );
    public static final ArcanaSkill CINDER_REVERSAL = fire(
            "cinder_reversal", "counter", 3, "common", "arcanaworld.skill.cinder_reversal", -1,
            29, 260, 5, "fire_counter_burst", 0, 0, 0, 8
    );

    public static final ArcanaSkill FLAME_DOMAIN = fire(
            "flame_domain", "area", 4, "common", "arcanaworld.skill.flame_domain", -1,
            46, 380, 16, "fire_area_tick", 0, 0, 0, 12
    );
    public static final ArcanaSkill FLAME_SERPENT = fire(
            "flame_serpent", "line_projectile", 4, "common", "arcanaworld.skill.flame_serpent", -1,
            44, 320, 13, "fire_line_projectile", 0, 0, 0, 8
    );
    public static final ArcanaSkill FALLING_EMBER = fire(
            "falling_ember", "delayed_area", 4, "common", "arcanaworld.skill.falling_ember", -1,
            52, 440, 20, "fire_delayed_ground_impact", 0, 0, 0, 10
    );
    public static final ArcanaSkill FIREWALL = fire(
            "firewall", "barrier", 4, "common", "arcanaworld.skill.firewall", -1,
            42, 420, 15, "fire_barrier_crossing", 0, 0, 0, 12
    );

    public static final ArcanaSkill BLAZING_AFTERIMAGE = fire(
            "blazing_afterimage", "mobility_burst", 5, "common", "arcanaworld.skill.blazing_afterimage", -1,
            48, 340, 7, "fire_dash_delayed_burst", 0, 0, 0, 8
    );
    public static final ArcanaSkill INFERNAL_RING = fire(
            "infernal_ring", "ring_area", 5, "common", "arcanaworld.skill.infernal_ring", -1,
            62, 500, 20, "fire_ring_tick", 0, 0, 0, 12
    );
    public static final ArcanaSkill INFERNO_MANTLE = fire(
            "inferno_mantle", "defense", 5, "common", "arcanaworld.skill.inferno_mantle", -1,
            56, FireBalance.BUFF_COOLDOWN_TICKS, 12, "fire_guard_reflect", 0, 0, 0, 1
    );
    public static final ArcanaSkill THERMAL_OVERLOAD = fire(
            "thermal_overload", "heat_burst", 5, "common", "arcanaworld.skill.thermal_overload", -1,
            50, 460, 10, "fire_heat_burst", 0, 50, 0, 10
    );

    public static final ArcanaSkill SOLAR_CORE = fire(
            "solar_core", "ultimate_area", 6, "common", "arcanaworld.skill.solar_core", -1,
            220, 2000, 100, "fire_delayed_area_tick", 0, 0, 0, 20
    );
    public static final ArcanaSkill INFERNAL_PRISON = fire(
            "infernal_prison", "ultimate_ring", 6, "common", "arcanaworld.skill.infernal_prison", -1,
            240, 2200, 100, "fire_ring_tick_boss_scaled", 0, 0, 0, 20
    );
    public static final ArcanaSkill FINAL_EMBER = fire(
            "final_ember", "ultimate_burst", 6, "common", "arcanaworld.skill.final_ember", -1,
            280, 2400, 100, "fire_delayed_burst_heat_cost", 0, 70, 50, 12
    );
    public static final ArcanaSkill LAW_OF_FLAME = fire(
            "law_of_flame", "ultimate_state", 6, "common", "arcanaworld.skill.law_of_flame", -1,
            260, 2800, 100, "fire_heat_control_release", 0, 0, 100, FireBalance.LAW_OF_FLAME_MAX_TARGETS
    );

    /*
     * One compact source for the values consumed by the server hit logic,
     * generated VFX and the client detail panel.  Damage values are hearts;
     * ranges and dimensions are blocks.  The skill catalog remains the source
     * for mana, cooldown, cast time and progression requirements.
     */
    static {
        // Baseline values exactly as documented. Area/width rebalance is applied in tune()
        // through FireBalance; damage rebalance is applied once per hit in FireSkillEngine.
        tune(FIRE_BOLT, 16, 1.6f, 16, 0, 0, 0, 2.5f, "fire_bolt");
        tune(EMBER_NEEDLE, 20, 2.5f, 20, 0, 0, 0, 2.0f, "ember_needle");
        tune(EMBER_STEP, 4, 0, 4, 1.1f, 0, 10, 0.5f, "ember_step");
        tune(FLAME_BREATH, 4, 0, 4, 3, 3, 18, 0.75f, "flame_breath");
        tune(BLAZING_BURST, 4, 0, 4, 2, 0, 0, 3.0f, "blazing_burst");
        tune(FLAME_GUARD, 0, 0, 0, 1.8f, 2, FireBalance.BUFF_DURATION_TICKS, 0.75f, "flame_guard");
        tune(THERMAL_EDGE, 0, 0, 0, 1.4f, 1.6f, FireBalance.BUFF_DURATION_TICKS, 0, "thermal_edge");
        tune(EMBER_VOLLEY, 14, 2.1f, 14, 0, 0, 0, 1.25f, "ember_volley");
        tune(INFERNO_IMPACT, 4, 0, 4, 2.5f, 0, 0, 4.0f, "inferno_impact");
        tune(EMBER_SNARE, 12, 0, 12, 1.5f, 0.15f, 160, 1.0f, "ember_snare");
        tune(MOLTEN_CORE, 12, 1.4f, 12, 0, 0, 0, 1.5f, "molten_core");
        tune(CINDER_REVERSAL, 0, 0, 0, 2, 1.5f, 25, 2.5f, "cinder_reversal");
        tune(FLAME_DOMAIN, 12, 0, 12, 3, 0.1f, 80, 1.0f, "flame_domain");
        tune(FLAME_SERPENT, 12, 1.2f, 12, 2, 1.5f, 0, 4.5f, "flame_serpent");
        tune(FALLING_EMBER, 14, 0, 14, 2.25f, 0, 20, 5.5f, "falling_ember");
        tune(FIREWALL, 6, 0, 6, 0, 6, 100, 1.0f, "firewall");
        tune(BLAZING_AFTERIMAGE, 6, 0, 6, 1.5f, 0, 14, 2.0f, "blazing_afterimage");
        tune(INFERNAL_RING, 6, 0, 0, 4, 0.15f, 60, 2.0f, "infernal_ring");
        tune(INFERNO_MANTLE, 0, 0, 0, 2.2f, 1.8f, FireBalance.BUFF_DURATION_TICKS, 1.0f, "inferno_mantle");
        tune(THERMAL_OVERLOAD, 6, 0, 0, 3, 0.4f, 0, 4.0f, "thermal_overload");
        tune(SOLAR_CORE, 16, 0, 16, 5, 0.4f, 100, 7.0f, "solar_core");
        tune(INFERNAL_PRISON, 12, 0, 12, 5, 0.15f, 80, 2.0f, "infernal_prison");
        tune(FINAL_EMBER, 16, 0, 16, 4, 0.25f, 0, 12.0f, "final_ember");
        tune(LAW_OF_FLAME, 6, 0, 6, 6, 0.2f, 100, 10.0f, "law_of_flame");
    }

    /** Compatibility alias retained for older loadouts and commands. */
    public static final ArcanaSkill WATER_JET = water("water_jet", "precision_projectile", 1, 8, 100,
            "water_projectile_pierce", 8, 4, "common", 6);
    public static final ArcanaSkill WATER_BOLT = WATER_JET;
    public static final ArcanaSkill RIPPLE_STRIDE = water("ripple_stride", "mobility", 1, 11, 90,
            "water_dash_slipstream", 2, 0, "common", 1);
    public static final ArcanaSkill AQUA_WHIP = water("aqua_whip", "directional_sweep", 1, 14, 80,
            "water_whip_sweep", 4, 0, "common", 8);
    public static final ArcanaSkill PURIFYING_MIST = water("purifying_mist", "self_area_utility", 1, 15, 160,
            "water_purify_aura", 4, 0, "common", 3);
    public static final ArcanaSkill HYDRO_SPHERE = water("hydro_sphere", "arced_projectile", 1, 12, 50,
            "water_projectile_splash", 5, 0, "common", 6);
    public static final ArcanaSkill TORRENT_BLADE = water("torrent_blade", "piercing_wave", 2, 22, 120,
            "water_crescent_wave", 6, 0, "common", 10);
    public static final ArcanaSkill WATER_MIRROR = water("water_mirror", "shield_deflect", 2, 24, 240,
            "water_mirror_barrier", 5, 0, "common", 1);
    public static final ArcanaSkill GEYSER_BURST = water("geyser_burst", "ground_target_airborne", 2, 28, 160,
            "water_geyser_knockup", 8, 0, "common", 8);
    public static final ArcanaSkill TIDE_SURGE = water("tide_surge", "cone_wave", 2, 20, 140,
            "water_cone_push", 6, 0, "common", 10);
    public static final ArcanaSkill WHIRLPOOL_TRAP = water("whirlpool_trap", "ground_trap_pull", 3, 36, 240,
            "water_whirlpool_zone", 10, 0, "common", 10);
    public static final ArcanaSkill HYDRO_SNARE = water("hydro_snare", "targeted_root", 3, 32, 200,
            "water_snare_crush", 8, 0, "common", 1);
    public static final ArcanaSkill LIQUID_ARMOR = water("liquid_armor", "body_buff", 3, 45, 1800,
            "water_liquid_mantle", 10, 0, "common", 1);
    public static final ArcanaSkill REVERSAL_CURRENT = water("reversal_current", "counter_burst", 3, 35, 240,
            "water_counter_current", 4, 0, "common", 10);
    public static final ArcanaSkill AQUA_DOMAIN = water("aqua_domain", "persistent_domain", 4, 65, 420,
            "water_domain_aura", 16, 0, "common", 12);
    public static final ArcanaSkill WATER_DRAGON_COIL = water("water_dragon_coil", "line_pierce_serpent", 4, 58, 340,
            "water_dragon_trajectory", 14, 0, "common", 12);
    public static final ArcanaSkill CASCADE_DELUGE = water("cascade_deluge", "sky_delayed_aoe", 4, 68, 460,
            "water_sky_cascade", 18, 0, "common", 10);
    public static final ArcanaSkill VAPOR_WALL = water("vapor_wall", "wall_barrier", 4, 55, 380,
            "water_barrier_wall", 12, 0, "common", 12);
    public static final ArcanaSkill FLUID_AFTERIMAGE = water("fluid_afterimage", "mobility_decoy", 5, 60, 320,
            "water_decoy_dash", 5, 0, "common", 8);
    public static final ArcanaSkill ABYSSAL_RING = water("abyssal_ring", "expanding_ring_crush", 5, 75, 480,
            "water_ring_pressure", 14, 0, "common", 12);
    public static final ArcanaSkill TORRENTIAL_OVERLOAD = water("torrential_overload", "resource_burst_nuke", 5, 85, 520,
            "water_flow_detonate", 12, 0, "common", 14);
    public static final ArcanaSkill OCEAN_HEART = water("ocean_heart", "ultimate_sanctuary", 6, 230, 2000,
            "water_ocean_heart", 80, 0, "epic", 20);
    public static final ArcanaSkill ABYSSAL_MAELSTROM = water("abyssal_maelstrom", "ultimate_vortex_cage", 6, 250, 2200,
            "water_maelstrom_cage", 90, 0, "epic", 18);
    public static final ArcanaSkill DELUGE_CATACLYSM = water("deluge_cataclysm", "ultimate_tsunami_cleave", 6, 270, 2400,
            "water_cataclysm_tsunami", 90, 0, "epic", 24);
    public static final ArcanaSkill LAW_OF_WATER = water("law_of_water", "ultimate_state_law", 6, 280, 2800,
            "water_law_primordial_sea", 100, 0, "epic", 64);
    public static final ArcanaSkill STONE_SPIKE = register(
            "stone_spike", "earth", "heavy_projectile", 1, "common", "arcanaworld.skill.stone_spike",
            "arcanaworld.skill.stone_spike.description", 2, 25, 60,
            "earth_projectile", 0, 1, 0, 0, 0, 0, 1
    );

    static {
        tune(WATER_JET, 32, 1.8f, 32, 0, 0.55f, 0, 3.0f, "water_jet");
        tune(RIPPLE_STRIDE, 6, 0, 6, 1.0f, 0, 10, 2.0f, "ripple_stride");
        tune(AQUA_WHIP, 7, 0, 7, 2.5f, 2.0f, 0, 3.2f, "aqua_whip");
        tune(PURIFYING_MIST, 0, 0, 0, 3.5f, 0, 100, 0, "purifying_mist");
        tune(HYDRO_SPHERE, 24, 1.25f, 24, 3.0f, 0, 0, 3.5f, "hydro_sphere");
        tune(TORRENT_BLADE, 18, 1.5f, 18, 3.0f, 2.0f, 0, 5.0f, "torrent_blade");
        tune(WATER_MIRROR, 0, 0, 0, 2.0f, 0, 120, 0, "water_mirror");
        tune(GEYSER_BURST, 24, 0, 24, 2.8f, 1.2f, 0, 5.5f, "geyser_burst");
        tune(TIDE_SURGE, 14, 0, 14, 4.5f, 3.0f, 0, 4.0f, "tide_surge");
        tune(WHIRLPOOL_TRAP, 20, 0, 20, 4.5f, 0, 120, 5.0f, "whirlpool_trap");
        tune(HYDRO_SNARE, 18, 1.2f, 18, 1.0f, 0, 80, 5.5f, "hydro_snare");
        tune(LIQUID_ARMOR, 0, 0, 0, 1.5f, 0, 240, 0, "liquid_armor");
        tune(REVERSAL_CURRENT, 16, 0, 16, 3.5f, 0, 25, 6.0f, "reversal_current");
        tune(AQUA_DOMAIN, 28, 0, 28, 7.5f, 0, 160, 8.0f, "aqua_domain");
        tune(WATER_DRAGON_COIL, 32, 1.0f, 32, 2.0f, 2.5f, 0, 8.0f, "water_dragon_coil");
        tune(CASCADE_DELUGE, 32, 0, 32, 5.5f, 0, 20, 9.0f, "cascade_deluge");
        tune(VAPOR_WALL, 20, 0, 20, 1.0f, 3.5f, 120, 5.5f, "vapor_wall");
        tune(FLUID_AFTERIMAGE, 14, 0, 14, 2.0f, 0, 20, 7.0f, "fluid_afterimage");
        tune(ABYSSAL_RING, 20, 0, 20, 10.0f, 0, 60, 10.0f, "abyssal_ring");
        tune(TORRENTIAL_OVERLOAD, 20, 0, 20, 5.0f, 0, 0, 12.0f, "torrential_overload");
        tune(OCEAN_HEART, 28, 0, 28, 12.0f, 0, 200, 12.0f, "ocean_heart");
        tune(ABYSSAL_MAELSTROM, 30, 0, 30, 11.0f, 0, 180, 16.0f, "abyssal_maelstrom");
        tune(DELUGE_CATACLYSM, 40, 0, 40, 14.0f, 4.0f, 100, 18.0f, "deluge_cataclysm");
        tune(LAW_OF_WATER, 64, 0, 64, 32.0f, 0, 200, 24.0f, "law_of_water");
        // Legacy foundation skills have no authored tuning baseline; keep IDs and costs.
        tune(STONE_SPIKE, 24, 0, 0, 2.0f, 1.5f, 20, 4.0f, "stone_spike");
        // Register all 68 canonical skills across the 17 schools (03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md)
        CanonicalSchoolSkills.registerAll(SKILLS, TUNING);
    }

    private SkillRegistry() {
    }

    private static ArcanaSkill fire(String path, String category, int tier, String rarity, String translationPath,
                                    int defaultSlot, int manaCost, int cooldownTicks, int castTimeTicks,
                                    String behaviorKey, int heatGain, int heatCost, int minimumHeat, int maxTargets) {
        return register(
                path, "fire", category, tier, rarity, translationPath,
                translationPath + ".description", defaultSlot, manaCost, cooldownTicks,
                behaviorKey, castTimeTicks, tier, requiredMastery(tier), heatGain, heatCost, minimumHeat, maxTargets
        );
    }

    private static ArcanaSkill water(String path, String category, int tier, int manaCost, int cooldownTicks,
                                     String behaviorKey, int castTimeTicks, int defaultSlot, String rarity,
                                     int maxTargets) {
        return register(path, "water", category, tier, rarity, "arcanaworld.skill." + path,
                "arcanaworld.skill." + path + ".description", defaultSlot, manaCost, cooldownTicks,
                behaviorKey, castTimeTicks, tier, requiredMastery(tier), 0, 0, 0, maxTargets);
    }

    private static int requiredMastery(int tier) {
        return switch (tier) {
            case 1 -> 0;
            case 2 -> 15;
            case 3 -> 30;
            case 4 -> 50;
            case 5 -> 75;
            case 6 -> 100;
            default -> 0;
        };
    }

    private static ArcanaSkill register(String path, String schoolPath, String category, int tier, String rarity,
                                        String translationKey, String descriptionKey, int defaultSlot, int manaCost,
                                        int cooldownTicks, String behaviorKey, int castTimeTicks, int requiredRealm,
                                        int requiredSchoolMastery, int heatGain, int heatCost, int minimumHeat,
                                        int maxTargets) {
        Identifier id = Identifier.of(ArcanaWorld.MOD_ID, path);
        ArcanaSkill skill = new ArcanaSkill(
                id,
                Identifier.of(ArcanaWorld.MOD_ID, schoolPath),
                category,
                tier,
                rarity,
                Text.translatable(translationKey),
                Text.translatable(descriptionKey),
                defaultSlot,
                true,
                manaCost,
                cooldownTicks,
                behaviorKey,
                castTimeTicks,
                requiredRealm,
                requiredSchoolMastery,
                heatGain,
                heatCost,
                minimumHeat,
                maxTargets
        );
        SKILLS.put(id, skill);
        return skill;
    }

    /** Indexes a canonical skill so loadouts can resolve {@code school + tier} without ID hardcoding. */
    static void indexCanonicalSkill(ArcanaSkill skill) {
        if (skill == null) {
            return;
        }
        CANONICAL_BY_SCHOOL_TIER.put(canonicalKey(skill.schoolId().getPath(), skill.tier()), skill);
    }

    /**
     * Returns the canonical skill for a school and documented tier (1..4), or {@code null}.
     * Tier 4 is always the school's Ultimate Technique.
     */
    public static ArcanaSkill canonicalSkill(String school, int tier) {
        if (school == null) {
            return null;
        }
        return CANONICAL_BY_SCHOOL_TIER.get(canonicalKey(school.toLowerCase(java.util.Locale.ROOT).trim(), tier));
    }

    private static String canonicalKey(String school, int tier) {
        return school + ":" + tier;
    }

    public static ArcanaSkill get(Identifier id) {
        ArcanaSkill skill = SKILLS.get(id);
        if (skill == null && id != null && "water_bolt".equals(id.getPath())
                && ArcanaWorld.MOD_ID.equals(id.getNamespace())) {
            return WATER_JET;
        }
        return skill;
    }

    public static List<ArcanaSkill> all() {
        return Collections.unmodifiableList(new ArrayList<>(SKILLS.values()));
    }

    public static SkillTuning tuning(ArcanaSkill skill) {
        return TUNING.getOrDefault(skill.id(), SkillTuning.none(skill.behaviorKey()));
    }

    /** Atomically replaces data-driven {@link SkillDefinition} entries on server start / {@code /reload}. */
    public static void applyLoadedDefinitions(Map<Identifier, SkillDefinition> definitions) {
        if (definitions == null || definitions.isEmpty()) {
            LOADED_DEFINITIONS.set(Collections.emptyMap());
            return;
        }
        LOADED_DEFINITIONS.set(Collections.unmodifiableMap(new LinkedHashMap<>(definitions)));
    }

    /** Returns the data-driven {@link SkillDefinition} for {@code id}, or {@code null} if not loaded. */
    public static SkillDefinition getDefinition(Identifier id) {
        if (id == null) {
            return null;
        }
        return LOADED_DEFINITIONS.get().get(id);
    }

    public static Map<Identifier, SkillDefinition> allDefinitions() {
        return LOADED_DEFINITIONS.get();
    }

    private static void tune(ArcanaSkill skill, float castRange, float projectileSpeed,
                             float projectileRange, float radius, float width, int durationTicks,
                             float damageHearts, String vfxProfile) {
        float height = switch (vfxProfile) {
            case "flame_breath", "firewall" -> 2.0f;
            default -> width;
        };
        String path = skill.id().getPath();
        if (skill.isFire()) {
            castRange = FireBalance.scaledCastRange(path, castRange);
            projectileRange *= FireBalance.tierRange(skill.tier());
            radius = FireBalance.scaledRadius(path, radius);
            width = FireBalance.scaledWidth(path, width);
        }
        TUNING.put(skill.id(), new SkillTuning(castRange, projectileSpeed, projectileRange,
                radius, width, height, durationTicks, damageHearts, vfxProfile,
                skill.manaCost(), skill.cooldownTicks(), skill.castTimeTicks()));
    }
}
