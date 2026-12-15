package com.arcanaworld.skill;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * Registers the 68 canonical active skills for all 17 magic schools
 * (Fire, Water, Earth, Wind, Plant, Lightning, Ice, Metal, Poison, Light, Shadow,
 * Sound, Blood, Gravity, Spatial, Chrono, Chaos) strictly matching
 * 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md.
 *
 * Each school receives:
 * - Skill 1 (Slot 0, Tier 1): Fast primary skill
 * - Skill 2 (Slot 1, Tier 2): Mobility / Control / Utility skill
 * - Skill 3 (Slot 2, Tier 3): Burst / Zone / Multi-Point skill
 * - Skill 4 (Slot 3, Tier 4, category="ultimate_cinematic"): Signature Cinematic Ultimate
 *
 * Tier 4 (not 6) is the documented ultimate tier and the value enforced by
 * {@link com.arcanaworld.component.DualGateValidator} for Slot 3.
 */
public final class CanonicalSchoolSkills {

    private CanonicalSchoolSkills() {}

    public static void registerAll(Map<Identifier, ArcanaSkill> skills, Map<Identifier, SkillTuning> tuning) {
        // 1. FIRE (Hỏa) — 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md §5, group 1
        reg(skills, tuning, "fire", "fire_spark_slash", "slash", 1, 0, 14, 24, 4, 4f, 1.5f, 8.0f, 3, "fire_spark_slash");
        reg(skills, tuning, "fire", "fire_thermal_vortex", "area_pull", 2, 1, 42, 160, 10, 8f, 5.0f, 12.0f, 8, "fire_thermal_vortex");
        reg(skills, tuning, "fire", "fire_serpent_surge", "burst_aoe", 3, 2, 70, 280, 8, 22f, 4.0f, 21.0f, 8, "fire_serpent_surge");
        reg(skills, tuning, "fire", "fire_meteor_cataclysm", "ultimate_cinematic", 4, 3, 170, 1100, 30, 30f, 10.0f, 38.0f, 16, "fire_meteor_cataclysm");

        // 2. WATER (Thủy)
        reg(skills, tuning, "water", "water_jet_needle", "sequential_ray", 1, 0, 12, 20, 2, 20f, 0.3f, 7.8f, 6, "water_jet_needle");
        reg(skills, tuning, "water", "water_bubble_prison", "single_cc", 2, 1, 48, 200, 6, 12f, 1.5f, 7.0f, 1, "water_bubble_prison");
        reg(skills, tuning, "water", "water_tidal_wave", "line_push", 3, 2, 68, 300, 12, 16f, 6.0f, 15.0f, 10, "water_tidal_wave");
        reg(skills, tuning, "water", "water_leviathan_maelstrom", "ultimate_cinematic", 4, 3, 180, 1200, 25, 24f, 12.0f, 34.0f, 16, "water_leviathan_maelstrom");

        // 3. EARTH (Thổ)
        reg(skills, tuning, "earth", "earth_pebble_burst", "ground_eruption", 1, 0, 15, 26, 5, 14f, 1.5f, 8.5f, 2, "earth_burst");
        reg(skills, tuning, "earth", "earth_bulwark_wall", "terrain_wall", 2, 1, 40, 240, 4, 4f, 5.0f, 0.0f, 6, "earth_wall");
        reg(skills, tuning, "earth", "earth_spike_line", "line_knockup", 3, 2, 65, 280, 8, 15f, 2.5f, 17.5f, 8, "earth_line");
        reg(skills, tuning, "earth", "earth_continental_fracture", "ultimate_cinematic", 4, 3, 185, 1300, 20, 14f, 14.0f, 38.0f, 16, "earth_ult");

        // 4. WIND (Phong)
        reg(skills, tuning, "wind", "wind_razor_blade", "rapid_slash", 1, 0, 10, 16, 2, 18f, 1.8f, 6.5f, 3, "wind_slash");
        reg(skills, tuning, "wind", "wind_slipstream_dash", "mobility_dash", 2, 1, 28, 120, 0, 10f, 2.0f, 5.0f, 4, "wind_dash");
        reg(skills, tuning, "wind", "wind_typhoon_vortex", "recursive_aoe", 3, 2, 60, 260, 6, 16f, 4.0f, 16.0f, 10, "wind_vortex");
        reg(skills, tuning, "wind", "wind_vacuum_tempest", "ultimate_cinematic", 4, 3, 170, 1000, 18, 12f, 12.0f, 40.0f, 16, "wind_ult");

        // 5. PLANT (Mộc)
        reg(skills, tuning, "plant", "plant_thorn_dart", "poke_sustain", 1, 0, 14, 24, 3, 16f, 1.2f, 7.0f, 1, "plant_dart");
        reg(skills, tuning, "plant", "plant_grasping_roots", "multi_root", 2, 1, 38, 180, 5, 12f, 3.5f, 6.5f, 4, "plant_root");
        reg(skills, tuning, "plant", "plant_bramble_patch", "hazard_zone", 3, 2, 65, 260, 8, 14f, 4.5f, 18.0f, 10, "plant_zone");
        reg(skills, tuning, "plant", "plant_primeval_grove", "ultimate_cinematic", 4, 3, 180, 1200, 22, 14f, 14.0f, 28.0f, 16, "plant_ult");

        // 6. LIGHTNING (Lôi)
        reg(skills, tuning, "lightning", "lightning_jolt", "chain_burst", 1, 0, 16, 20, 2, 18f, 5.0f, 8.0f, 3, "lightning_chain");
        reg(skills, tuning, "lightning", "lightning_flash_step", "blink_mobility", 2, 1, 38, 140, 0, 11f, 2.5f, 7.5f, 4, "lightning_blink");
        reg(skills, tuning, "lightning", "lightning_pylon_array", "arena_cage", 3, 2, 72, 300, 8, 14f, 6.0f, 20.0f, 8, "lightning_cage");
        reg(skills, tuning, "lightning", "lightning_thunder_lance", "ultimate_cinematic", 4, 3, 185, 1100, 24, 28f, 10.0f, 44.0f, 16, "lightning_ult");

        // 7. ICE (Băng)
        reg(skills, tuning, "ice", "ice_shard_flurry", "multi_shard", 1, 0, 15, 24, 4, 18f, 1.5f, 8.4f, 3, "ice_shards");
        reg(skills, tuning, "ice", "ice_glacial_wall", "frost_barrier", 2, 1, 42, 200, 5, 4f, 5.0f, 6.0f, 5, "ice_wall");
        reg(skills, tuning, "ice", "ice_blizzard_nova", "suspended_aoe", 3, 2, 75, 320, 10, 16f, 5.0f, 19.0f, 8, "ice_nova");
        reg(skills, tuning, "ice", "ice_absolute_zero", "ultimate_cinematic", 4, 3, 190, 1200, 25, 12f, 12.0f, 42.0f, 16, "ice_ult");

        // 8. METAL (Kim)
        reg(skills, tuning, "metal", "metal_shrapnel_needle", "armor_pierce", 1, 0, 15, 22, 3, 20f, 1.2f, 8.5f, 2, "metal_needle");
        reg(skills, tuning, "metal", "metal_magnetic_grasp", "pull_bind", 2, 1, 40, 160, 6, 10f, 4.0f, 7.0f, 5, "metal_pull");
        reg(skills, tuning, "metal", "metal_sword_storm", "blade_storm", 3, 2, 72, 300, 8, 16f, 4.5f, 21.0f, 10, "metal_storm");
        reg(skills, tuning, "metal", "metal_colossus_aegis", "ultimate_cinematic", 4, 3, 180, 1100, 20, 10f, 10.0f, 40.0f, 16, "metal_ult");

        // 9. POISON (Độc)
        reg(skills, tuning, "poison", "poison_acid_spit", "acid_glob", 1, 0, 14, 20, 3, 16f, 1.5f, 7.5f, 3, "poison_spit");
        reg(skills, tuning, "poison", "poison_miasma_veil", "smoke_blind", 2, 1, 42, 180, 6, 12f, 4.5f, 12.0f, 8, "poison_veil");
        reg(skills, tuning, "poison", "poison_epidemic_burst", "chain_contagion", 3, 2, 70, 280, 8, 15f, 5.0f, 21.0f, 6, "poison_burst");
        reg(skills, tuning, "poison", "poison_plague_deluge", "ultimate_cinematic", 4, 3, 185, 1100, 24, 24f, 10.0f, 42.5f, 16, "poison_ult");

        // 10. LIGHT (Quang)
        reg(skills, tuning, "light", "light_beam_lance", "piercing_beam", 1, 0, 15, 20, 2, 24f, 1.2f, 8.0f, 4, "light_beam");
        reg(skills, tuning, "light", "light_purifying_bloom", "cleanse_heal", 2, 1, 48, 180, 6, 6f, 6.0f, 0.0f, 6, "light_heal");
        reg(skills, tuning, "light", "light_solar_flare", "blind_burst", 3, 2, 72, 300, 10, 16f, 5.0f, 18.5f, 10, "light_flare");
        reg(skills, tuning, "light", "light_divine_retribution", "ultimate_cinematic", 4, 3, 190, 1200, 24, 25f, 8.0f, 38.0f, 16, "light_ult");

        // 11. SHADOW (Ám)
        reg(skills, tuning, "shadow", "shadow_dagger_strike", "shadow_spike", 1, 0, 16, 20, 2, 15f, 1.5f, 8.5f, 2, "shadow_spike");
        reg(skills, tuning, "shadow", "shadow_grave_grasp", "area_root", 2, 1, 45, 180, 6, 12f, 4.0f, 7.5f, 6, "shadow_root");
        reg(skills, tuning, "shadow", "shadow_mirage_slash", "multi_clone", 3, 2, 78, 320, 8, 14f, 4.5f, 21.0f, 6, "shadow_mirage");
        reg(skills, tuning, "shadow", "shadow_eclipse_annihilation", "ultimate_cinematic", 4, 3, 195, 1300, 20, 14f, 14.0f, 44.0f, 16, "shadow_ult");

        // 12. SOUND (Âm Thanh)
        reg(skills, tuning, "sound", "sound_ripple_dart", "cone_interrupt", 1, 0, 15, 18, 2, 12f, 3.0f, 7.8f, 4, "sound_cone");
        reg(skills, tuning, "sound", "sound_barrier_wall", "projectile_dampen", 2, 1, 42, 160, 4, 3.5f, 3.5f, 6.0f, 6, "sound_dome");
        reg(skills, tuning, "sound", "sound_resonance_shatter", "frequency_burst", 3, 2, 75, 300, 8, 16f, 5.0f, 19.5f, 8, "sound_shatter");
        reg(skills, tuning, "sound", "sound_cacophony_ruin", "ultimate_cinematic", 4, 3, 190, 1200, 22, 14f, 14.0f, 42.0f, 16, "sound_ult");

        // 13. BLOOD (Huyết)
        reg(skills, tuning, "blood", "blood_spike_lance", "piercing_lance", 1, 0, 16, 22, 4, 18f, 1.4f, 8.5f, 2, "blood_lance");
        reg(skills, tuning, "blood", "blood_tether_curse", "tether_link", 2, 1, 48, 240, 6, 12f, 2.0f, 10.5f, 1, "blood_tether");
        reg(skills, tuning, "blood", "blood_boiling_surge", "snare_eruption", 3, 2, 76, 320, 10, 14f, 5.0f, 19.0f, 8, "blood_surge");
        reg(skills, tuning, "blood", "blood_crimson_dragon", "ultimate_cinematic", 4, 3, 195, 1300, 24, 24f, 4.5f, 42.0f, 16, "blood_ult");

        // 14. GRAVITY (Trọng Lực)
        reg(skills, tuning, "gravity", "gravity_pulse_blast", "repulse_wave", 1, 0, 16, 24, 3, 8f, 4.0f, 8.2f, 5, "gravity_pulse");
        reg(skills, tuning, "gravity", "gravity_zero_field", "levitation_zone", 2, 1, 50, 220, 6, 14f, 5.0f, 7.0f, 8, "gravity_zero");
        reg(skills, tuning, "gravity", "gravity_singularity_pull", "black_hole_pull", 3, 2, 82, 340, 10, 18f, 6.0f, 20.0f, 12, "gravity_pull");
        reg(skills, tuning, "gravity", "gravity_event_horizon", "ultimate_cinematic", 4, 3, 200, 1400, 26, 24f, 12.0f, 44.0f, 16, "gravity_ult");

        // 15. SPATIAL (Không Gian)
        reg(skills, tuning, "spatial", "spatial_rift_blade", "pierce_slash", 1, 0, 18, 24, 3, 16f, 2.5f, 9.2f, 3, "spatial_slash");
        reg(skills, tuning, "spatial", "spatial_swap_matrix", "position_swap", 2, 1, 48, 180, 4, 20f, 2.5f, 10.0f, 2, "spatial_swap");
        reg(skills, tuning, "spatial", "spatial_gate_barrage", "portal_barrage", 3, 2, 85, 360, 10, 20f, 5.0f, 22.4f, 8, "spatial_barrage");
        reg(skills, tuning, "spatial", "spatial_reality_severance", "ultimate_cinematic", 4, 3, 210, 1500, 28, 22f, 8.0f, 46.0f, 16, "spatial_ult");

        // 16. CHRONO (Thời Gian)
        reg(skills, tuning, "chrono", "chrono_velocity_arrow", "delayed_snipe", 1, 0, 16, 20, 6, 26f, 1.0f, 9.0f, 2, "chrono_snipe");
        reg(skills, tuning, "chrono", "chrono_deceleration_zone", "slow_field", 2, 1, 50, 200, 6, 14f, 6.0f, 6.0f, 10, "chrono_slow");
        reg(skills, tuning, "chrono", "chrono_paradox_reversal", "echo_burst", 3, 2, 85, 360, 8, 16f, 5.0f, 20.0f, 6, "chrono_paradox");
        reg(skills, tuning, "chrono", "chrono_absolute_stasis", "ultimate_cinematic", 4, 3, 215, 1500, 30, 15f, 15.0f, 42.0f, 16, "chrono_ult");

        // 17. CHAOS (Hỗn Mang)
        reg(skills, tuning, "chaos", "chaos_entropy_bolt", "morphing_bolt", 1, 0, 18, 22, 4, 20f, 1.5f, 9.5f, 3, "chaos_bolt");
        reg(skills, tuning, "chaos", "chaos_rift_trap", "anomaly_trap", 2, 1, 52, 200, 8, 14f, 4.0f, 11.0f, 6, "chaos_trap");
        reg(skills, tuning, "chaos", "chaos_entropy_nova", "cluster_nova", 3, 2, 88, 360, 12, 18f, 6.0f, 22.0f, 12, "chaos_nova");
        reg(skills, tuning, "chaos", "chaos_genesis_collapse", "ultimate_cinematic", 4, 3, 220, 1500, 35, 26f, 14.0f, 48.0f, 16, "chaos_ult");
    }

    private static void reg(Map<Identifier, ArcanaSkill> skills, Map<Identifier, SkillTuning> tuning,
                            String school, String path, String category, int tier, int defaultSlot,
                            int manaCost, int cooldownTicks, int castTimeTicks,
                            float castRange, float radius, float baseDamage, int maxTargets, String vfxProfile) {
        Identifier id = Identifier.of(ArcanaWorld.MOD_ID, path);
        boolean isUltimate = "ultimate_cinematic".equals(category);
        String rarity = isUltimate ? "mythic" : (tier >= 3 ? "rare" : "common");
        ArcanaSkill skill = new ArcanaSkill(
                id,
                Identifier.of(ArcanaWorld.MOD_ID, school),
                category,
                tier,
                rarity,
                Text.translatable("arcanaworld.skill." + path),
                Text.translatable("arcanaworld.skill." + path + ".description"),
                defaultSlot,
                true,
                manaCost,
                cooldownTicks,
                "universal_" + category,
                castTimeTicks,
                tier,
                0,
                0,
                0,
                0,
                maxTargets
        );
        skills.put(id, skill);
        SkillRegistry.indexCanonicalSkill(skill);
        tuning.put(id, new SkillTuning(
                castRange,
                1.6f,
                castRange,
                radius,
                radius,
                Math.max(2.0f, radius * 0.5f),
                isUltimate ? 70 : 25,
                baseDamage,
                vfxProfile,
                manaCost,
                cooldownTicks,
                castTimeTicks
        ));
    }
}
