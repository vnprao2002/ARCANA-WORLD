package com.arcanaworld.component;

import com.arcanaworld.server.ArcanaPersistentData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.*;

/**
 * Server-authoritative player progression data model for Arcana World (Phase 2 - TASK-P2-01A, P2-01B, P2-01C).
 * Encapsulates the 3 independent progression axes:
 * 1. Core Realm (1..6) & Progress (0.0..100.0%)
 * 2. Per-school Elemental Realm (1..4)
 * 3. Per-school Mastery (1..1000) & Specialization Branches (at Lv 250, 500, 750)
 *
 * Enforces canonical 17-school validation, max 5 awakened schools, active school selection,
 * Dual-Gate loadout validation, Bounded Mastery Scaling (+20% dmg / -20% cost),
 * strict prohibition on reducing passive ICD (IMP-005), and full preservation of unmapped legacy data.
 */
public final class PlayerProgressionData {

    public static final int SCHEMA_VERSION = 2;
    public static final int MAX_AWAKENED_SCHOOLS = 5;

    public static final String[] CORE_REALM_NAMES = {
            "Khai Mạch (Acclimation)",
            "Ngưng Ấn (Condensation)",
            "Lập Văn (Inscription)",
            "Dựng Vực (Domain)",
            "Thiên Biến (Metamorphosis)",
            "Pháp Tắc (Law Realization)"
    };
    public static final int MIN_CORE_REALM = 1;
    public static final int MAX_CORE_REALM = 6;
    public static final int MIN_ELEMENTAL_REALM = 1;
    public static final int MAX_ELEMENTAL_REALM = 4;
    public static final int MIN_MASTERY = 1;
    public static final int MAX_MASTERY = 1000;
    public static final int MAX_PERMANENT_BONUS_MANA = 200;

    /**
     * Specialization branches available at Mastery milestones Lv 250, 500, 750
     * Sourced from 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md Section 3.2.
     * STRICT PROHIBITION (IMP-005): None of these branches are permitted to reduce Passive ICD.
     */
    public enum MasterySpecialization {
        OFFENSIVE,
        MANA_EFFICIENCY,
        CONTROL,
        UTILITY
    }

    public static final int MILESTONE_250 = 250;
    public static final int MILESTONE_500 = 500;
    public static final int MILESTONE_750 = 750;
    public static final List<Integer> MASTERY_MILESTONES = List.of(MILESTONE_250, MILESTONE_500, MILESTONE_750);

    /**
     * The official 17 canonical magic schools from 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md.
     */
    public static final Set<String> CANONICAL_SCHOOLS = Set.of(
            "fire", "water", "earth", "wind", "plant", "lightning", "ice", "metal",
            "poison", "light", "shadow", "sound", "blood", "gravity", "spatial", "chrono", "chaos"
    );

    // --- Axis 1: Core Realm Progression ---
    private int coreRealm = MIN_CORE_REALM;
    private double coreRealmProgress = 0.0;
    private int permanentBonusMana = 0; // Sourced from Section 4.1A: permanent food mana bonus capped at +200

    // --- Multi-School & Active School State ---
    private final Set<String> awakenedSchools = new LinkedHashSet<>();
    private String activeSchool = null;

    // --- Axis 2: Elemental Realm Progression (per school) ---
    private final Map<String, Integer> elementalRealms = new HashMap<>();

    // --- Axis 3: School Mastery Progression (per school) ---
    private final Map<String, Integer> schoolMastery = new HashMap<>();

    // --- Axis 3: School Specializations (per school: milestone 250/500/750 -> branch) ---
    private final Map<String, Map<Integer, MasterySpecialization>> schoolSpecializations = new HashMap<>();

    // --- Dual-Gate Loadout State (5 slots) ---
    private final String[] loadout = new String[DualGateValidator.TOTAL_SLOTS];

    // --- Unmapped Legacy Data Container (Preserves legacy fields that have no 1:1 modern representation) ---
    private LegacyUnmappedState legacyUnmappedState = null;

    // --- Unrecognized NBT Container (Preserves arbitrary third-party or future mod NBT) ---
    private NbtCompound unrecognizedNbt = new NbtCompound();

    public PlayerProgressionData() {
    }

    public PlayerProgressionData(PlayerProgressionData other) {
        if (other != null) {
            this.coreRealm = other.coreRealm;
            this.coreRealmProgress = other.coreRealmProgress;
            this.permanentBonusMana = other.permanentBonusMana;
            this.awakenedSchools.addAll(other.awakenedSchools);
            this.activeSchool = other.activeSchool;
            this.elementalRealms.putAll(other.elementalRealms);
            this.schoolMastery.putAll(other.schoolMastery);
            for (Map.Entry<String, Map<Integer, MasterySpecialization>> entry : other.schoolSpecializations.entrySet()) {
                this.schoolSpecializations.put(entry.getKey(), new HashMap<>(entry.getValue()));
            }
            System.arraycopy(other.loadout, 0, this.loadout, 0, DualGateValidator.TOTAL_SLOTS);
            this.legacyUnmappedState = other.legacyUnmappedState;
            this.unrecognizedNbt = other.unrecognizedNbt.copy();
        }
    }

    public int getCoreRealm() {
        return coreRealm;
    }

    public void setCoreRealm(int realm) {
        this.coreRealm = Math.max(MIN_CORE_REALM, Math.min(MAX_CORE_REALM, realm));
    }

    public double getCoreRealmProgress() {
        return coreRealmProgress;
    }

    public void setCoreRealmProgress(double progress) {
        this.coreRealmProgress = Math.max(0.0, Math.min(100.0, progress));
    }

    public int getPermanentBonusMana() {
        return permanentBonusMana;
    }

    public void setPermanentBonusMana(int bonus) {
        this.permanentBonusMana = Math.max(0, Math.min(MAX_PERMANENT_BONUS_MANA, bonus));
    }

    public Set<String> getAwakenedSchools() {
        return Collections.unmodifiableSet(awakenedSchools);
    }

    public String getActiveSchool() {
        return activeSchool;
    }

    /**
     * Sets the active school. The school must already be awakened, or null to clear.
     */
    public boolean setActiveSchool(String schoolId) {
        if (schoolId == null) {
            this.activeSchool = null;
            return true;
        }
        if (awakenedSchools.contains(schoolId)) {
            this.activeSchool = schoolId;
            return true;
        }
        return false;
    }

    /**
     * Awakens a new school. Enforces canonical check and MAX_AWAKENED_SCHOOLS limit.
     */
    public boolean awakenSchool(String schoolId) {
        if (schoolId == null || !CANONICAL_SCHOOLS.contains(schoolId)) {
            return false;
        }
        if (awakenedSchools.contains(schoolId)) {
            return true; // Already awakened
        }
        if (awakenedSchools.size() >= MAX_AWAKENED_SCHOOLS) {
            return false; // School limit reached
        }

        awakenedSchools.add(schoolId);
        elementalRealms.putIfAbsent(schoolId, MIN_ELEMENTAL_REALM);
        schoolMastery.putIfAbsent(schoolId, MIN_MASTERY);

        if (activeSchool == null) {
            activeSchool = schoolId;
        }
        return true;
    }

    public int getElementalRealm(String schoolId) {
        return elementalRealms.getOrDefault(schoolId, 0);
    }

    public Map<String, Integer> getElementalRealms() {
        return Collections.unmodifiableMap(elementalRealms);
    }

    public boolean setElementalRealm(String schoolId, int realmTier) {
        if (!awakenedSchools.contains(schoolId)) {
            return false;
        }
        int clamped = Math.max(MIN_ELEMENTAL_REALM, Math.min(MAX_ELEMENTAL_REALM, realmTier));
        elementalRealms.put(schoolId, clamped);
        return true;
    }

    public int getSchoolMastery(String schoolId) {
        return schoolMastery.getOrDefault(schoolId, 0);
    }

    public Map<String, Integer> getSchoolMastery() {
        return Collections.unmodifiableMap(schoolMastery);
    }

    public boolean addMasteryExp(String schoolId, int expToAdd) {
        if (!awakenedSchools.contains(schoolId) || expToAdd <= 0) {
            return false;
        }
        int current = schoolMastery.getOrDefault(schoolId, MIN_MASTERY);
        int next = Math.min(MAX_MASTERY, current + expToAdd);
        schoolMastery.put(schoolId, next);
        return true;
    }

    public void setSchoolMastery(String schoolId, int masteryLevel) {
        if (awakenedSchools.contains(schoolId)) {
            int clamped = Math.max(MIN_MASTERY, Math.min(MAX_MASTERY, masteryLevel));
            schoolMastery.put(schoolId, clamped);
        }
    }

    // --- Specialization Branches (TASK-P2-01C) ---

    /**
     * Checks if a player is eligible to unlock/choose a specialization branch at a given milestone.
     */
    public boolean canUnlockSpecialization(String schoolId, int milestone, MasterySpecialization branch) {
        if (schoolId == null || branch == null) {
            return false;
        }
        if (!awakenedSchools.contains(schoolId)) {
            return false;
        }
        if (!MASTERY_MILESTONES.contains(milestone)) {
            return false;
        }
        return getSchoolMastery(schoolId) >= milestone;
    }

    /**
     * Unlocks/assigns a specialization branch for a milestone (250, 500, or 750).
     */
    public boolean chooseSpecialization(String schoolId, int milestone, MasterySpecialization branch) {
        if (!canUnlockSpecialization(schoolId, milestone, branch)) {
            return false;
        }
        schoolSpecializations.computeIfAbsent(schoolId, k -> new HashMap<>()).put(milestone, branch);
        return true;
    }

    /**
     * Returns the chosen specialization for a specific milestone of a school.
     */
    public MasterySpecialization getSpecialization(String schoolId, int milestone) {
        Map<Integer, MasterySpecialization> map = schoolSpecializations.get(schoolId);
        return map != null ? map.get(milestone) : null;
    }

    /**
     * Returns an unmodifiable map of milestone -> chosen branch for a school.
     */
    public Map<Integer, MasterySpecialization> getSpecializations(String schoolId) {
        Map<Integer, MasterySpecialization> map = schoolSpecializations.get(schoolId);
        return map != null ? Collections.unmodifiableMap(map) : Collections.emptyMap();
    }

    /**
     * Respecs chosen specializations for a school without losing Mastery level.
     * Corresponds to 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md Section 3.4.
     */
    public boolean respecSpecializations(String schoolId) {
        if (!awakenedSchools.contains(schoolId)) {
            return false;
        }
        schoolSpecializations.remove(schoolId);
        return true;
    }

    // --- Bounded Mastery Scaling Query Helpers ---

    /**
     * Calculates the bounded mastery damage bonus (up to +20% / 0.20 at Lv 1000).
     */
    public static double getMasteryDamageBonus(int masteryLevel) {
        int clamped = Math.max(MIN_MASTERY, Math.min(MAX_MASTERY, masteryLevel));
        return Math.min(0.20, (clamped - 1.0) / 999.0 * 0.20);
    }

    /**
     * Calculates the bounded mastery mana cost reduction (up to -20% / 0.20 at Lv 1000).
     */
    public static double getMasteryCostReduction(int masteryLevel) {
        int clamped = Math.max(MIN_MASTERY, Math.min(MAX_MASTERY, masteryLevel));
        return Math.min(0.20, (clamped - 1.0) / 999.0 * 0.20);
    }

    // --- Loadout Management ---

    public String getLoadoutSlot(int slot) {
        if (slot >= 0 && slot < DualGateValidator.TOTAL_SLOTS) {
            return loadout[slot];
        }
        return null;
    }

    public boolean setLoadoutSlot(int slot, String skillId, String skillSchool, int skillTier, boolean isWeaponSkill) {
        return setLoadoutSlot(slot, skillId, skillSchool, skillTier, isWeaponSkill, true);
    }

    public boolean setLoadoutSlot(int slot, String skillId, String skillSchool, int skillTier, boolean isWeaponSkill, boolean strictSlotTierBinding) {
        if (skillId == null) {
            if (slot >= 0 && slot < DualGateValidator.TOTAL_SLOTS) {
                loadout[slot] = null;
                return true;
            }
            return false;
        }

        int elementalTier = getElementalRealm(skillSchool);
        boolean allowed = DualGateValidator.canAssignSkill(slot, coreRealm, activeSchool, skillSchool,
                skillTier, isWeaponSkill, elementalTier, strictSlotTierBinding);

        if (allowed) {
            loadout[slot] = skillId;
            return true;
        }
        return false;
    }

    public void clearLoadoutSlot(int slot) {
        if (slot >= 0 && slot < DualGateValidator.TOTAL_SLOTS) {
            loadout[slot] = null;
        }
    }

    public String[] getLoadoutSnapshot() {
        return Arrays.copyOf(loadout, DualGateValidator.TOTAL_SLOTS);
    }

    public LegacyUnmappedState getLegacyUnmappedState() {
        return legacyUnmappedState;
    }

    public void setLegacyUnmappedState(LegacyUnmappedState state) {
        this.legacyUnmappedState = state;
    }

    public NbtCompound getUnrecognizedNbt() {
        return unrecognizedNbt.copy();
    }

    // --- Legacy Realm Mapping Strategy ---

    public static int mapLegacyRealmIndexToCoreRealm(int realmIndex) {
        if (realmIndex <= 2) return 1;
        if (realmIndex <= 6) return 2;
        return 3;
    }

    public static double mapLegacyRealmProgress(int realmIndex, float progress) {
        float baseProgress = Math.max(0.0f, Math.min(1.0f, progress));
        return switch (realmIndex) {
            case 0 -> (0.0 / 3.0 + baseProgress / 3.0) * 100.0;
            case 1 -> (1.0 / 3.0 + baseProgress / 3.0) * 100.0;
            case 2 -> (2.0 / 3.0 + baseProgress / 3.0) * 100.0;
            case 3 -> (0.0 / 4.0 + baseProgress / 4.0) * 100.0;
            case 4 -> (1.0 / 4.0 + baseProgress / 4.0) * 100.0;
            case 5 -> (2.0 / 4.0 + baseProgress / 4.0) * 100.0;
            case 6 -> (3.0 / 4.0 + baseProgress / 4.0) * 100.0;
            case 7 -> baseProgress * 100.0;
            default -> baseProgress * 100.0;
        };
    }

    // --- NBT Serialization / Deserialization ---

    public NbtCompound toNbt() {
        NbtCompound nbt = unrecognizedNbt.copy();
        nbt.putInt("schema_version", SCHEMA_VERSION);
        nbt.putInt("core_realm", coreRealm);
        nbt.putDouble("core_realm_progress", coreRealmProgress);
        nbt.putInt("permanent_bonus_mana", permanentBonusMana);

        NbtList awakenedList = new NbtList();
        for (String school : awakenedSchools) {
            awakenedList.add(NbtString.of(school));
        }
        nbt.put("awakened_schools", awakenedList);

        if (activeSchool != null) {
            nbt.putString("active_school", activeSchool);
        }

        NbtCompound elemTag = new NbtCompound();
        for (Map.Entry<String, Integer> entry : elementalRealms.entrySet()) {
            elemTag.putInt(entry.getKey(), entry.getValue());
        }
        nbt.put("elemental_realms", elemTag);

        NbtCompound masteryTag = new NbtCompound();
        for (Map.Entry<String, Integer> entry : schoolMastery.entrySet()) {
            masteryTag.putInt(entry.getKey(), entry.getValue());
        }
        nbt.put("school_mastery", masteryTag);

        // School Specializations
        NbtCompound specsTag = new NbtCompound();
        for (Map.Entry<String, Map<Integer, MasterySpecialization>> entry : schoolSpecializations.entrySet()) {
            NbtCompound schoolSpecs = new NbtCompound();
            for (Map.Entry<Integer, MasterySpecialization> specEntry : entry.getValue().entrySet()) {
                schoolSpecs.putString(String.valueOf(specEntry.getKey()), specEntry.getValue().name());
            }
            specsTag.put(entry.getKey(), schoolSpecs);
        }
        nbt.put("school_specializations", specsTag);

        NbtList loadoutList = new NbtList();
        for (int i = 0; i < DualGateValidator.TOTAL_SLOTS; i++) {
            loadoutList.add(NbtString.of(loadout[i] != null ? loadout[i] : ""));
        }
        nbt.put("loadout", loadoutList);

        if (legacyUnmappedState != null) {
            nbt.put("legacy_unmapped_state", legacyUnmappedState.toNbt());
        }

        return nbt;
    }

    public static PlayerProgressionData fromNbt(NbtCompound nbt) {
        PlayerProgressionData data = new PlayerProgressionData();
        if (nbt == null) {
            return data;
        }

        Set<String> knownKeys = Set.of(
                "schema_version", "core_realm", "core_realm_progress", "permanent_bonus_mana",
                "awakened_schools", "active_school", "elemental_realms", "school_mastery",
                "school_specializations", "loadout", "legacy_unmapped_state"
        );

        // Preserve unknown NBT fields safely
        for (String key : nbt.getKeys()) {
            if (!knownKeys.contains(key)) {
                data.unrecognizedNbt.put(key, nbt.get(key).copy());
            }
        }

        if (nbt.contains("core_realm", NbtElement.INT_TYPE)) {
            data.setCoreRealm(nbt.getInt("core_realm"));
        }
        if (nbt.contains("core_realm_progress", NbtElement.DOUBLE_TYPE)) {
            data.setCoreRealmProgress(nbt.getDouble("core_realm_progress"));
        } else if (nbt.contains("core_realm_progress", NbtElement.FLOAT_TYPE)) {
            data.setCoreRealmProgress(nbt.getFloat("core_realm_progress"));
        }
        if (nbt.contains("permanent_bonus_mana", NbtElement.INT_TYPE)) {
            data.setPermanentBonusMana(nbt.getInt("permanent_bonus_mana"));
        }

        if (nbt.contains("awakened_schools", NbtElement.LIST_TYPE)) {
            NbtList list = nbt.getList("awakened_schools", NbtElement.STRING_TYPE);
            for (int i = 0; i < list.size(); i++) {
                data.awakenSchool(list.getString(i));
            }
        }

        if (nbt.contains("active_school", NbtElement.STRING_TYPE)) {
            String active = nbt.getString("active_school");
            data.setActiveSchool(active);
        }

        if (nbt.contains("elemental_realms", NbtElement.COMPOUND_TYPE)) {
            NbtCompound elemTag = nbt.getCompound("elemental_realms");
            for (String key : elemTag.getKeys()) {
                if (data.awakenedSchools.contains(key)) {
                    data.setElementalRealm(key, elemTag.getInt(key));
                }
            }
        }

        if (nbt.contains("school_mastery", NbtElement.COMPOUND_TYPE)) {
            NbtCompound masteryTag = nbt.getCompound("school_mastery");
            for (String key : masteryTag.getKeys()) {
                if (data.awakenedSchools.contains(key)) {
                    data.setSchoolMastery(key, masteryTag.getInt(key));
                }
            }
        }

        if (nbt.contains("school_specializations", NbtElement.COMPOUND_TYPE)) {
            NbtCompound specsTag = nbt.getCompound("school_specializations");
            for (String school : specsTag.getKeys()) {
                if (data.awakenedSchools.contains(school)) {
                    NbtCompound schoolSpecs = specsTag.getCompound(school);
                    for (String milestoneKey : schoolSpecs.getKeys()) {
                        try {
                            int milestone = Integer.parseInt(milestoneKey);
                            String branchName = schoolSpecs.getString(milestoneKey);
                            MasterySpecialization branch = MasterySpecialization.valueOf(branchName);
                            if (MASTERY_MILESTONES.contains(milestone)) {
                                data.schoolSpecializations.computeIfAbsent(school, k -> new HashMap<>())
                                        .put(milestone, branch);
                            }
                        } catch (Exception ignored) {
                            // Safe fallback: malformed branch string safely ignored
                        }
                    }
                }
            }
        }

        if (nbt.contains("loadout", NbtElement.LIST_TYPE)) {
            NbtList loadoutList = nbt.getList("loadout", NbtElement.STRING_TYPE);
            for (int i = 0; i < Math.min(loadoutList.size(), DualGateValidator.TOTAL_SLOTS); i++) {
                String val = loadoutList.getString(i);
                data.loadout[i] = val.isEmpty() ? null : val;
            }
        }

        if (nbt.contains("legacy_unmapped_state", NbtElement.COMPOUND_TYPE)) {
            data.legacyUnmappedState = LegacyUnmappedState.fromNbt(nbt.getCompound("legacy_unmapped_state"));
        }

        return data;
    }

    public static PlayerProgressionData fromLegacyRecord(ArcanaPersistentData.SavedPlayerRecord legacy) {
        PlayerProgressionData data = new PlayerProgressionData();
        if (legacy == null) {
            return data;
        }

        data.legacyUnmappedState = new LegacyUnmappedState(
                legacy.mana,
                legacy.maxMana,
                legacy.heat,
                legacy.waterFlow,
                legacy.realmIndex,
                legacy.cultivationProgress,
                legacy.loadoutIds != null ? List.copyOf(legacy.loadoutIds) : Collections.emptyList()
        );

        int mappedCoreRealm = mapLegacyRealmIndexToCoreRealm(legacy.realmIndex);
        data.setCoreRealm(mappedCoreRealm);
        data.setCoreRealmProgress(mapLegacyRealmProgress(legacy.realmIndex, legacy.cultivationProgress));

        boolean schoolAwakened = false;
        if (legacy.loadoutIds != null) {
            for (String id : legacy.loadoutIds) {
                if (id != null && !id.isEmpty()) {
                    if (id.contains("fire") || id.equals("arcanaworld:fireball")) {
                        data.awakenSchool("fire");
                        schoolAwakened = true;
                    } else if (id.contains("water") || id.equals("arcanaworld:water_bolt")) {
                        data.awakenSchool("water");
                        schoolAwakened = true;
                    } else if (id.contains("earth") || id.contains("stone") || id.equals("arcanaworld:stone_spike")) {
                        data.awakenSchool("earth");
                        schoolAwakened = true;
                    }
                }
            }
        }

        if (legacy.awakenedSchools != null) {
            for (String school : legacy.awakenedSchools) {
                if (CANONICAL_SCHOOLS.contains(school)) {
                    data.awakenSchool(school);
                    schoolAwakened = true;
                }
            }
        }

        if (legacy.activeSchool != null && !legacy.activeSchool.isEmpty()) {
            if (CANONICAL_SCHOOLS.contains(legacy.activeSchool)) {
                data.awakenSchool(legacy.activeSchool);
                data.setActiveSchool(legacy.activeSchool);
                schoolAwakened = true;
            }
        }

        if (!schoolAwakened) {
            data.activeSchool = null;
        }

        if (legacy.loadoutIds != null) {
            for (int i = 0; i < Math.min(legacy.loadoutIds.size(), DualGateValidator.TOTAL_SLOTS); i++) {
                String id = legacy.loadoutIds.get(i);
                data.loadout[i] = (id != null && !id.isEmpty()) ? id : null;
            }
        }

        return data;
    }

    public record LegacyUnmappedState(
            int legacyMana,
            int legacyMaxMana,
            int legacyHeat,
            int legacyWaterFlow,
            int legacyRealmIndex,
            float legacyCultivationProgress,
            List<String> legacyLoadoutIds
    ) {
        public NbtCompound toNbt() {
            NbtCompound tag = new NbtCompound();
            tag.putInt("legacy_mana", legacyMana);
            tag.putInt("legacy_max_mana", legacyMaxMana);
            tag.putInt("legacy_heat", legacyHeat);
            tag.putInt("legacy_water_flow", legacyWaterFlow);
            tag.putInt("legacy_realm_index", legacyRealmIndex);
            tag.putFloat("legacy_cultivation_progress", legacyCultivationProgress);

            NbtList list = new NbtList();
            for (String s : legacyLoadoutIds) {
                list.add(NbtString.of(s != null ? s : ""));
            }
            tag.put("legacy_loadout_ids", list);
            return tag;
        }

        public static LegacyUnmappedState fromNbt(NbtCompound tag) {
            if (tag == null) return null;
            int mana = tag.getInt("legacy_mana");
            int maxMana = tag.getInt("legacy_max_mana");
            int heat = tag.getInt("legacy_heat");
            int waterFlow = tag.getInt("legacy_water_flow");
            int realm = tag.getInt("legacy_realm_index");
            float progress = tag.getFloat("legacy_cultivation_progress");

            List<String> loadout = new ArrayList<>();
            if (tag.contains("legacy_loadout_ids", NbtElement.LIST_TYPE)) {
                NbtList list = tag.getList("legacy_loadout_ids", NbtElement.STRING_TYPE);
                for (int i = 0; i < list.size(); i++) {
                    loadout.add(list.getString(i));
                }
            }
            return new LegacyUnmappedState(mana, maxMana, heat, waterFlow, realm, progress, List.copyOf(loadout));
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerProgressionData that = (PlayerProgressionData) o;
        return coreRealm == that.coreRealm &&
                Double.compare(that.coreRealmProgress, coreRealmProgress) == 0 &&
                permanentBonusMana == that.permanentBonusMana &&
                Objects.equals(awakenedSchools, that.awakenedSchools) &&
                Objects.equals(activeSchool, that.activeSchool) &&
                Objects.equals(elementalRealms, that.elementalRealms) &&
                Objects.equals(schoolMastery, that.schoolMastery) &&
                Objects.equals(schoolSpecializations, that.schoolSpecializations) &&
                Arrays.equals(loadout, that.loadout) &&
                Objects.equals(legacyUnmappedState, that.legacyUnmappedState);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(coreRealm, coreRealmProgress, permanentBonusMana, awakenedSchools, activeSchool,
                elementalRealms, schoolMastery, schoolSpecializations, legacyUnmappedState);
        result = 31 * result + Arrays.hashCode(loadout);
        return result;
    }
}
