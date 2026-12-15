package com.arcanaworld.magic;

import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Authoritative Canonical Registry for the 17 Magic Schools (TASK-P3-01, Section 2 & 8).
 *
 * Each school defines:
 * - ID (lowercase standard string)
 * - Display Name Key
 * - Passive Architecture Type (A, B, C, or D)
 * - Natural Tier (1, 2, or 3)
 * - Primary Element Group
 */
public final class MagicSchoolRegistry {

    public enum PassiveArchitecture {
        TYPE_A_STATE_SHIFT,
        TYPE_B_MANUAL_STANCE,
        TYPE_C_TRIGGERED_DEFENSIVE,
        TYPE_D_ACCUMULATED_CHARGE
    }

    public record SchoolDefinition(
            String id,
            String translationKey,
            PassiveArchitecture passiveType,
            int naturalTier,
            String elementCategory,
            Identifier iconLocation
    ) {
    }

    private static final Map<String, SchoolDefinition> SCHOOLS = new LinkedHashMap<>();

    static {
        // 1. Fire (Hỏa) - Type A
        register("fire", "school.arcanaworld.fire", PassiveArchitecture.TYPE_A_STATE_SHIFT, 1, "elemental");
        // 2. Water (Thủy) - Type D (Flow)
        register("water", "school.arcanaworld.water", PassiveArchitecture.TYPE_D_ACCUMULATED_CHARGE, 1, "elemental");
        // 3. Earth (Thổ) - Type C
        register("earth", "school.arcanaworld.earth", PassiveArchitecture.TYPE_C_TRIGGERED_DEFENSIVE, 1, "elemental");
        // 4. Wind (Phong) - Type A
        register("wind", "school.arcanaworld.wind", PassiveArchitecture.TYPE_A_STATE_SHIFT, 1, "elemental");
        // 5. Plant (Mộc) - Type C (Living Bark)
        register("plant", "school.arcanaworld.plant", PassiveArchitecture.TYPE_C_TRIGGERED_DEFENSIVE, 1, "nature");
        // 6. Lightning (Lôi) - Type D (Voltage)
        register("lightning", "school.arcanaworld.lightning", PassiveArchitecture.TYPE_D_ACCUMULATED_CHARGE, 2, "elemental");
        // 7. Ice (Băng) - Type D (Frostbite)
        register("ice", "school.arcanaworld.ice", PassiveArchitecture.TYPE_D_ACCUMULATED_CHARGE, 2, "elemental");
        // 8. Metal (Kim) - Type B (Guard / Piercing Stance)
        register("metal", "school.arcanaworld.metal", PassiveArchitecture.TYPE_B_MANUAL_STANCE, 2, "matter");
        // 9. Poison (Độc) - Type A
        register("poison", "school.arcanaworld.poison", PassiveArchitecture.TYPE_A_STATE_SHIFT, 2, "nature");
        // 10. Light (Quang) - Type C (Last Bastion)
        register("light", "school.arcanaworld.light", PassiveArchitecture.TYPE_C_TRIGGERED_DEFENSIVE, 2, "celestial");
        // 11. Shadow (Ám) - Type B (Veil / Ambush Stance)
        register("shadow", "school.arcanaworld.shadow", PassiveArchitecture.TYPE_B_MANUAL_STANCE, 2, "celestial");
        // 12. Sound (Âm Thanh) - Type B (Resonance / Silence Stance)
        register("sound", "school.arcanaworld.sound", PassiveArchitecture.TYPE_B_MANUAL_STANCE, 2, "matter");
        // 13. Blood (Huyết) - Type C (Sanguine Instinct)
        register("blood", "school.arcanaworld.blood", PassiveArchitecture.TYPE_C_TRIGGERED_DEFENSIVE, 2, "vital");
        // 14. Gravity (Trọng Lực) - Type B (Attraction / Repulsion Stance)
        register("gravity", "school.arcanaworld.gravity", PassiveArchitecture.TYPE_B_MANUAL_STANCE, 3, "cosmic");
        // 15. Spatial (Không Gian) - Type A (Void Resonance)
        register("spatial", "school.arcanaworld.spatial", PassiveArchitecture.TYPE_A_STATE_SHIFT, 3, "cosmic");
        // 16. Chrono (Thời Gian) - Type D (Temporal Charges)
        register("chrono", "school.arcanaworld.chrono", PassiveArchitecture.TYPE_D_ACCUMULATED_CHARGE, 3, "cosmic");
        // 17. Chaos (Hỗn Mang) - Type D (Entropy Cycle)
        register("chaos", "school.arcanaworld.chaos", PassiveArchitecture.TYPE_D_ACCUMULATED_CHARGE, 3, "cosmic");
    }

    private static void register(String id, String translationKey, PassiveArchitecture type, int naturalTier, String category) {
        Identifier icon = Identifier.of("arcanaworld", "textures/gui/progression/schools/" + id + ".png");
        SCHOOLS.put(id, new SchoolDefinition(id, translationKey, type, naturalTier, category, icon));
    }

    public static boolean isValidSchool(String schoolId) {
        if (schoolId == null) {
            return false;
        }
        return SCHOOLS.containsKey(schoolId.toLowerCase(java.util.Locale.ROOT));
    }

    public static SchoolDefinition get(String schoolId) {
        if (schoolId == null) {
            return null;
        }
        return SCHOOLS.get(schoolId.toLowerCase(java.util.Locale.ROOT));
    }

    public static Set<String> getAllSchoolIds() {
        return Collections.unmodifiableSet(SCHOOLS.keySet());
    }

    public static Map<String, SchoolDefinition> getAllSchools() {
        return Collections.unmodifiableMap(SCHOOLS);
    }
}
