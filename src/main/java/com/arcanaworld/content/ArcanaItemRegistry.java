package com.arcanaworld.content;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catalog-backed item registration. Only entries with an approved 2D PNG asset
 * are registered here; 3D summon models and unverified catalog placeholders are
 * deliberately kept out of gameplay until their behavior and model contracts exist.
 */
public final class ArcanaItemRegistry {
    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    private static boolean initialized;

    private ArcanaItemRegistry() {}

    public static void registerAll() {
        if (initialized) return;
        initialized = true;
        register("astral_taming_tether");
        register("beast_capsule_storage");
        register("armored_beast_barding");
        register("thunder_beast_horn_enhancer");
        register("shadow_stalker_pelt_dye");
        register("beast_revival_draught");
        register("venom_fang_capsule");
        register("healing_totem_collar");
        register("beast_whistle_caller");
        register("chaos_mutation_serum");
        register("hunter_tactical_radio");
        register("hunter_restraint_net_launcher");
        register("hunter_standard_riot_shield");
        register("hunter_emergency_beacon");
        register("hunter_officer_saber");
        register("faceless_shadow_mask");
        register("security_jammer_device");
        register("veil_shadow_trenchcoat");
        register("arcane_scent_masking_spray");
        register("underground_blood_contract");
        register("neural_control_implant");
        register("genetic_overdrive_stimulant");
        register("biohazard_containment_suit");
        register("syndicate_experimental_rail_pistol");
        register("mutated_tissue_sample_jar");
        register("anomaly_tier_scanner");
        register("black_market_smuggler_coin");
        register("arcane_purity_balance");
        register("forged_travel_visa");
        register("ember_pickaxe");
        register("terran_shovel");
        register("botanical_axe");
        register("abyssal_fishing_rod");
        register("spatial_excavator_pickaxe");
        register("gale_tether_grappling_hook");
        register("portable_arcane_crafting_station");
        register("hydro_hoe_auto_irrigate");
        register("flame_cauterizing_lighter");
        register("seismic_ore_locator_hammer");
        register("reinforced_mineral_backpack");
        register("diving_rebreather_helmet");
        register("lumberjack_saw_mill_blade");
        register("flamebound_sword");
        register("darkflame_blade");
        register("tidal_edge");
        register("lightning_lance");
        register("shadow_stiletto");
        register("terran_sledgehammer");
        register("gale_chakram");
        register("botanical_thorn_whip");
        register("cryo_scythe");
        register("sound_resonance_tuning_blade");
        register("radiant_smite_mace");
        register("chaos_reaper_greatsword");
        register("spatial_severance_katana");
        register("necromantic_bone_staff");
        register("plasma_energy_revolver");
        register("toxic_needle_blowpipe");
        register("gale_boots");
        register("hazmat_mask");
        register("chaos_helmet");
        register("chaos_chestplate");
        register("chaos_leggings");
        register("chaos_boots");
        register("hunter_tactical_vest");
        register("flame_guard_greaves");
        register("terran_heavy_bulwark_armor");
        register("sound_dampening_boots");
        register("aquatic_scuba_wetsuit");
        register("night_stalker_cowl");
        register("hyper_adrenaline_shot");
        register("anti_freeze_thaw_brew");
        register("anti_venom_broad_spectrum");
        register("golden_apple_juice_infusion");
        register("berserker_combat_stim");
        register("oxygen_bubble_gum");
        register("glow_spore_ration_pack");
        register("mutated_purple_carrot");
        register("meridian_nourishing_broth");
        register("purifying_holy_water_flask");
        register("volt_accumulator_ring");
        register("tranquil_water_pendant");
        register("hunter_badge_rank_d");
        register("hunter_badge_rank_c");
        register("hunter_badge_rank_b");
        register("hunter_badge_rank_a");
        register("hunter_badge_rank_s");
        register("black_market_decryptor");
        register("phoenix_rebirth_feather_charm");
        register("gravity_stabilizer_ankle_ring");
        register("spell_vamp_blood_ruby_ring");
        register("prismatic_elemental_lens");
        register("mana_sponge_talisman");
        register("chrono_pocket_watch");
        register("ancient_mold_exosuit");
        register("rune_gale_swiftness");
        register("security_keycard_lvl1");
        register("security_keycard_lvl2");
        // Five primary elemental ore drops. Source art is converted from the supplied catalog JPEGs.
        register("raw_ember");
        register("raw_aquamarine");
        register("raw_terran");
        register("raw_verdant");
        register("raw_gale_quartz");

        // Soulbound Organization Identification Card (Phase 2 Vertical Slice)
        registerItem("arcana_id_card", new com.arcanaworld.item.ArcanaIdCardItem(new Item.Settings()));
    }

    private static void registerItem(String path, Item item) {
        Identifier id = Identifier.of("arcanaworld", path);
        ITEMS.put(path, Registry.register(Registries.ITEM, id, item));
    }

    private static void register(String path) {
        registerItem(path, new Item(new Item.Settings().maxCount(64)));
    }

    public static Item get(String path) {
        return ITEMS.get(path);
    }

    /** Ordered catalog entries for the Arcana World Creative inventory tab. */
    public static List<Item> items() {
        return List.copyOf(ITEMS.values());
    }

    /**
     * Active verified items authorized for player-facing creative inventory.
     * Obsolete prototype items remain registered for save compatibility but are hidden from display.
     */
    public static List<Item> activeItems() {
        List<Item> active = new java.util.ArrayList<>();
        Item idCard = ITEMS.get("arcana_id_card");
        if (idCard != null) active.add(idCard);
        String[] rawOres = {"raw_ember", "raw_aquamarine", "raw_terran", "raw_verdant", "raw_gale_quartz"};
        for (String r : rawOres) {
            Item item = ITEMS.get(r);
            if (item != null) active.add(item);
        }
        return List.copyOf(active);
    }
}
