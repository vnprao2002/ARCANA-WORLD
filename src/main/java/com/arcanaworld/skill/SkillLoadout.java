package com.arcanaworld.skill;

import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Five-slot skill loadout with validation, replacement, and serialization helpers
 * for persistent server-side player data and network synchronization.
 *
 * Implements the Dual-Gate Loadout SSOT architecture:
 * - Slot 0: Base Arcana (Tier 1 regular skill)
 * - Slot 1: Secondary Arcana (Tier 2 regular skill)
 * - Slot 2: Advanced Arcana (Tier 3 regular skill)
 * - Slot 3: Ultimate Technique (Tier 4 / Ultimate skill only)
 * - Slot 4: Weapon Arcana (Weapon imbue/skill)
 */
public final class SkillLoadout {
    public static final int SLOT_COUNT = 5;
    /** Backwards-compatible alias for 5-slot Dual-Gate progression. */
    public static final int UNLOCKED_SLOT_COUNT = 5;
    private final ArcanaSkill[] slots = new ArcanaSkill[SLOT_COUNT];

    public SkillLoadout() {
        Arrays.fill(slots, null);
    }

    public ArcanaSkill get(int slot) {
        checkSlot(slot);
        return slots[slot];
    }

    public static boolean isUltimateSkill(ArcanaSkill skill) {
        if (skill == null) return false;
        // Category is the authoritative ultimate marker: canonical ultimates use Tier 4,
        // while legacy Fire/Water ultimates retained Tier 6 for save compatibility.
        return skill.category() != null && skill.category().startsWith("ultimate");
    }

    public static boolean isWeaponSkill(ArcanaSkill skill) {
        if (skill == null) return false;
        String cat = skill.category();
        return cat != null && (cat.contains("weapon") || cat.contains("sweep"));
    }

    public boolean assign(int slot, ArcanaSkill skill) {
        checkSlot(slot);
        if (skill != null && !skill.unlocked()) {
            return false;
        }
        if (skill != null) {
            // Slot 3 is strictly reserved for Ultimate skills
            if (slot == 3 && !isUltimateSkill(skill)) {
                return false;
            }
            // Slots 0..2 are regular spell slots (cannot hold Ultimate skills)
            if (slot < 3 && isUltimateSkill(skill)) {
                return false;
            }
            for (int index = 0; index < slots.length; index++) {
                if (index != slot && skill.equals(slots[index])) {
                    return false;
                }
            }
        }
        slots[slot] = skill;
        return true;
    }

    public void clear(int slot) {
        assign(slot, null);
    }

    public ArcanaSkill[] snapshot() {
        return Arrays.copyOf(slots, slots.length);
    }

    /** Serializes the 5 slots into string IDs (empty string for null slots). */
    public List<String> toIdList() {
        List<String> list = new ArrayList<>(SLOT_COUNT);
        for (ArcanaSkill skill : slots) {
            list.add(skill == null ? "" : skill.id().toString());
        }
        return list;
    }

    /**
     * Safely restores slots from saved or network-received string IDs.
     * Invalid, missing, locked, or duplicate skill IDs are safely ignored/cleared
     * without corrupting other valid slots.
     */
    public void loadFromIdList(List<String> ids) {
        if (ids == null) {
            return;
        }
        Arrays.fill(slots, null);
        Set<Identifier> seen = new HashSet<>();
        int limit = Math.min(SLOT_COUNT, ids.size());
        for (int i = 0; i < limit; i++) {
            String raw = ids.get(i);
            if (raw == null || raw.isBlank()) {
                slots[i] = null;
                continue;
            }
            Identifier id = Identifier.tryParse(raw.trim());
            if (id == null) {
                continue;
            }
            ArcanaSkill skill = SkillRegistry.get(id);
            if (skill != null && skill.unlocked() && seen.add(skill.id())) {
                // Enforce slot-type restrictions on load
                if (i == 3 && !isUltimateSkill(skill)) {
                    slots[i] = null;
                } else if (i < 3 && isUltimateSkill(skill)) {
                    slots[i] = null;
                } else {
                    slots[i] = skill;
                }
            }
        }
    }

    /**
     * Automatically equips canonical skills for the active school into eligible Dual-Gate slots
     * based on the player's Core Realm and the active school's Elemental Tier.
     */
    public void populateForActiveSchool(String activeSchool, int coreRealm, int elementalTier) {
        if (activeSchool == null || activeSchool.isBlank()) {
            Arrays.fill(slots, null);
            return;
        }
        String clean = activeSchool.toLowerCase(Locale.ROOT).trim();
        Arrays.fill(slots, null);

        // Slot 0 (Base Arcana): Core Realm >= 1, Elemental Tier >= 1
        if (coreRealm >= 1 && elementalTier >= 1) {
            slots[0] = getCanonicalSkill(clean, 1);
        }
        // Slot 1 (Secondary Arcana): Core Realm >= 2, Elemental Tier >= 2
        if (coreRealm >= 2 && elementalTier >= 2) {
            slots[1] = getCanonicalSkill(clean, 2);
        }
        // Slot 2 (Advanced Arcana): Core Realm >= 3, Elemental Tier >= 3
        if (coreRealm >= 3 && elementalTier >= 3) {
            slots[2] = getCanonicalSkill(clean, 3);
        }
        // Slot 3 (Ultimate Technique): Core Realm >= 3, Elemental Tier >= 4
        if (coreRealm >= 3 && elementalTier >= 4) {
            slots[3] = getCanonicalSkill(clean, 4);
        }
        // Slot 4 (Weapon Arcana): Core Realm >= 4, Elemental Tier >= 1
        if (coreRealm >= 4 && elementalTier >= 1) {
            slots[4] = getCanonicalWeaponSkill(clean);
        }
    }

    /**
     * Returns the canonical skill for one of the 17 schools and documented tier (1..4).
     * Tier 4 is the Ultimate Technique. Resolution is registry-driven, so every school
     * (Fire and Water included) equips the exact IDs from the SSOT catalog.
     */
    public static ArcanaSkill getCanonicalSkill(String school, int tier) {
        if (school == null) {
            return null;
        }
        return SkillRegistry.canonicalSkill(school, tier);
    }

    public static ArcanaSkill getCanonicalWeaponSkill(String school) {
        if ("fire".equals(school)) {
            return SkillRegistry.THERMAL_EDGE;
        } else if ("water".equals(school)) {
            return SkillRegistry.AQUA_WHIP;
        }
        return null;
    }

    private static void checkSlot(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            throw new IndexOutOfBoundsException("Skill slot must be 0..4: " + slot);
        }
    }
}
