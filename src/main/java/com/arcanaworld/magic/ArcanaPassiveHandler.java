package com.arcanaworld.magic;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Event-Driven Passive Lifecycle & Type B Manual Stance Manager (TASK-P3-02, IMP-001..005).
 *
 * Manages:
 * - Type B Manual Stances with exact canonical cooldowns:
 *   - metal: Guard <-> Piercing Stance (CD 6.0s = 120 ticks)
 *   - sound: Echo <-> Disrupt Stance (CD 6.0s = 120 ticks)
 *   - gravity: Anchor <-> Orbit Stance (CD 7.0s = 140 ticks)
 *   - shadow: Veil <-> Ambush Stance (CD 8.0s = 160 ticks)
 * - Type D Accumulated Charges (Voltage, Temporal Charge, Entropy) reset on death/school switch.
 * - Strictly obeys IMP-005: Mastery Utility Lv 750 reduces Type B Stance CD by 1.0s (20 ticks),
 *   NEVER reduces Type C/D Passive ICDs.
 */
public final class ArcanaPassiveHandler {

    public static final class PassiveRuntimeState {
        public String activeSchool = "";
        public boolean alternateStanceActive = false; // false = default stance (Guard/Echo/Anchor/Veil)
        public long lastStanceToggleTick = -1000L;
        public int accumulatedCharges = 0; // Type D stacks (Voltage / Temporal / Entropy)
        public long lastChargeActionTick = 0L;
    }

    private static final Map<UUID, PassiveRuntimeState> STATES = new ConcurrentHashMap<>();

    private ArcanaPassiveHandler() {}

    public static PassiveRuntimeState getState(UUID playerUuid) {
        return STATES.computeIfAbsent(playerUuid, k -> new PassiveRuntimeState());
    }

    /** Lifecycle Step 1: Activate passive when player switches active school. */
    public static void activate(UUID playerUuid, String schoolId) {
        PassiveRuntimeState st = getState(playerUuid);
        st.activeSchool = schoolId == null ? "" : schoolId.toLowerCase(java.util.Locale.ROOT);
        st.alternateStanceActive = false;
        st.accumulatedCharges = 0;
    }

    /** Lifecycle Step 2: Reset temporary Type B/D runtime state on player death (Section 6.3). */
    public static void resetOnDeath(UUID playerUuid) {
        PassiveRuntimeState st = getState(playerUuid);
        st.alternateStanceActive = false;
        st.accumulatedCharges = 0;
    }

    /** Returns canonical Type B Stance toggle cooldown in ticks (reduced by 20 ticks if Utility Lv 750 unlocked). */
    public static int getTypeBStanceCooldownTicks(String schoolId, boolean hasUtilityLv750) {
        if (schoolId == null) return 0;
        int base = switch (schoolId.toLowerCase(java.util.Locale.ROOT)) {
            case "metal", "sound" -> 120; // 6.0s
            case "gravity" -> 140;        // 7.0s
            case "shadow" -> 160;         // 8.0s
            default -> 0;
        };
        if (base <= 0) return 0;
        return hasUtilityLv750 ? Math.max(20, base - 20) : base;
    }

    /** Attempts to toggle Type B Manual Stance. Returns true if toggled, false if on cooldown or not a Type B school. */
    public static boolean tryToggleStance(UUID playerUuid, String activeSchool, long currentTick, boolean hasUtilityLv750) {
        MagicSchoolRegistry.SchoolDefinition def = MagicSchoolRegistry.get(activeSchool);
        if (def == null || def.passiveType() != MagicSchoolRegistry.PassiveArchitecture.TYPE_B_MANUAL_STANCE) {
            return false;
        }
        PassiveRuntimeState st = getState(playerUuid);
        int cd = getTypeBStanceCooldownTicks(activeSchool, hasUtilityLv750);
        if ((currentTick - st.lastStanceToggleTick) < cd) {
            return false;
        }
        st.activeSchool = activeSchool.toLowerCase(java.util.Locale.ROOT);
        st.alternateStanceActive = !st.alternateStanceActive;
        st.lastStanceToggleTick = currentTick;
        return true;
    }

    public static String getCurrentStanceName(UUID playerUuid, String activeSchool) {
        if (activeSchool == null) return "";
        boolean alt = getState(playerUuid).alternateStanceActive;
        return switch (activeSchool.toLowerCase(java.util.Locale.ROOT)) {
            case "metal" -> alt ? "Piercing Stance" : "Guard Stance";
            case "sound" -> alt ? "Disrupt Stance" : "Echo Stance";
            case "gravity" -> alt ? "Orbit Stance" : "Anchor Stance";
            case "shadow" -> alt ? "Ambush Stance" : "Veil Stance";
            default -> "";
        };
    }

    public static void clear(UUID playerUuid) {
        if (playerUuid != null) {
            STATES.remove(playerUuid);
        }
    }

    public static void clearAll() {
        STATES.clear();
    }
}
