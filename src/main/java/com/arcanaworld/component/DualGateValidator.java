package com.arcanaworld.component;

import java.util.Objects;

/**
 * Validates the Dual-Gate Skill Unlock rules defined in Section 3.1 & 3.2 of 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md.
 *
 * Rules:
 * - Total 5 slots: 4 spell slots for the active school + 1 exclusive weapon skill slot.
 * - Gate 1 (Core Realm):
 *   - Slot 0 (Spell 1): Core Realm >= 1
 *   - Slot 1 (Spell 2): Core Realm >= 2
 *   - Slot 2 (Spell 3): Core Realm >= 3
 *   - Slot 3 (Spell 4 / Ultimate): Core Realm >= 3 (1 single ultimate slot)
 *   - Slot 4 (Weapon Skill): Core Realm >= 4
 * - Gate 2 (Elemental Realm of Active School):
 *   - Spell Tier 1 requires Elemental Realm >= 1
 *   - Spell Tier 2 requires Elemental Realm >= 2
 *   - Spell Tier 3 requires Elemental Realm >= 3
 *   - Spell Tier 4 (Ultimate) requires Elemental Realm >= 4
 */
public final class DualGateValidator {

    public static final int TOTAL_SLOTS = 5;
    public static final int SPELL_SLOT_COUNT = 4;
    public static final int ULTIMATE_SLOT = 3;
    public static final int WEAPON_SKILL_SLOT = 4;

    private DualGateValidator() {
    }

    /**
     * Checks if a slot index is unlocked by the player's Core Realm.
     */
    public static boolean isSlotUnlockedByCoreRealm(int slot, int coreRealm) {
        if (slot < 0 || slot >= TOTAL_SLOTS) {
            return false;
        }
        return switch (slot) {
            case 0 -> coreRealm >= 1;
            case 1 -> coreRealm >= 2;
            case 2, 3 -> coreRealm >= 3;
            case 4 -> coreRealm >= 4;
            default -> false;
        };
    }

    /**
     * Checks if the player meets the Elemental Realm requirement to use a skill of the given tier.
     */
    public static boolean isElementalTierUnlocked(int skillTier, int elementalRealmOfSkillSchool) {
        if (skillTier < 1 || skillTier > 4) {
            return false;
        }
        return elementalRealmOfSkillSchool >= skillTier;
    }

    /**
     * Validates whether a skill can be assigned into a slot under Dual-Gate rules.
     * Supports both Strict Slot-to-Tier binding and Flexible Loadout mode.
     *
     * @param slot slot index (0..4)
     * @param coreRealm player's core realm (1..6)
     * @param activeSchool player's currently active school (must match skill school for spell slots)
     * @param skillSchool school of the skill being assigned
     * @param skillTier tier of the skill (1..4)
     * @param isWeaponSkill whether the skill is a weapon skill
     * @param elementalRealmOfSkillSchool player's elemental realm in that school (1..4)
     * @param strictSlotTierBinding if true, Slot N must hold Tier N+1; if false, any unlocked normal tier (1..3) can go in slots 0..2
     * @return true if the assignment satisfies all Dual-Gate conditions
     */
    public static boolean canAssignSkill(int slot,
                                        int coreRealm,
                                        String activeSchool,
                                        String skillSchool,
                                        int skillTier,
                                        boolean isWeaponSkill,
                                        int elementalRealmOfSkillSchool,
                                        boolean strictSlotTierBinding) {
        if (!isSlotUnlockedByCoreRealm(slot, coreRealm)) {
            return false;
        }

        // Weapon skill slot (Slot 4)
        if (slot == WEAPON_SKILL_SLOT) {
            return isWeaponSkill && coreRealm >= 4;
        }

        // Spell slots (Slots 0..3) cannot hold weapon skills
        if (isWeaponSkill) {
            return false;
        }

        // Must match active school
        if (activeSchool == null || !Objects.equals(activeSchool, skillSchool)) {
            return false;
        }

        // Gate 2: Player must have reached the elemental realm tier required by the skill
        if (!isElementalTierUnlocked(skillTier, elementalRealmOfSkillSchool)) {
            return false;
        }

        // Slot 3 is strictly reserved for Ultimate (Tier 4)
        if (slot == ULTIMATE_SLOT) {
            return skillTier == 4;
        }

        // Slots 0..2 are regular spell slots (Tiers 1..3)
        if (skillTier == 4) {
            return false; // Ultimate cannot be placed in normal slots
        }

        if (strictSlotTierBinding) {
            // Strict 1-to-1 slot binding: Slot 0 -> Tier 1, Slot 1 -> Tier 2, Slot 2 -> Tier 3
            int requiredTier = slot + 1;
            return skillTier == requiredTier;
        } else {
            // Flexible binding: any unlocked regular skill tier (1..3) can be assigned to unlocked normal slots
            return skillTier >= 1 && skillTier <= 3;
        }
    }

    /**
     * Overload defaulting to strict slot-tier binding as defined in Section 3.2.
     */
    public static boolean canAssignSkill(int slot,
                                        int coreRealm,
                                        String activeSchool,
                                        String skillSchool,
                                        int skillTier,
                                        boolean isWeaponSkill,
                                        int elementalRealmOfSkillSchool) {
        return canAssignSkill(slot, coreRealm, activeSchool, skillSchool, skillTier, isWeaponSkill, elementalRealmOfSkillSchool, true);
    }
}
