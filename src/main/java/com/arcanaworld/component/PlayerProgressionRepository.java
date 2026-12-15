package com.arcanaworld.component;

import com.arcanaworld.server.ArcanaPersistentData;
import net.minecraft.server.MinecraftServer;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Read-only transitional adapter/repository for Player Progression Data (TASK-P2-01B).
 *
 * Provides safe, isolated snapshots of player progression derived from legacy ArcanaPersistentData.
 * Guarantees:
 * - Read-only: strictly zero writes to PersistentState or disk.
 * - Legacy storage remains the single authoritative source of persistence.
 * - Zero side effects on running gameplay state or network packet handlers.
 * - Full preservation of unmapped legacy fields (heat, waterFlow, raw realmIndex).
 */
public final class PlayerProgressionRepository {

    public enum FieldClassification {
        DIRECTLY_MAPPED,
        DERIVED,
        PRESERVED_LEGACY_ONLY,
        SEPARATE_RUNTIME_SYSTEM
    }

    private static final Map<String, FieldClassification> FIELD_CLASSIFICATIONS;

    static {
        Map<String, FieldClassification> map = new LinkedHashMap<>();
        map.put("loadoutIds", FieldClassification.DIRECTLY_MAPPED);
        map.put("realmIndex", FieldClassification.DERIVED);
        map.put("cultivationProgress", FieldClassification.DERIVED);
        map.put("heat", FieldClassification.PRESERVED_LEGACY_ONLY);
        map.put("waterFlow", FieldClassification.PRESERVED_LEGACY_ONLY);
        map.put("mana", FieldClassification.SEPARATE_RUNTIME_SYSTEM);
        map.put("maxMana", FieldClassification.SEPARATE_RUNTIME_SYSTEM);
        FIELD_CLASSIFICATIONS = Collections.unmodifiableMap(map);
    }

    private PlayerProgressionRepository() {
    }

    public static Map<String, FieldClassification> getFieldClassifications() {
        return FIELD_CLASSIFICATIONS;
    }

    /**
     * Creates an isolated read-only snapshot for a player from the active server persistent data.
     * Does NOT mark persistent data dirty or write to disk.
     */
    public static LegacyPlayerSnapshot getSnapshot(UUID playerUuid, MinecraftServer server) {
        if (playerUuid == null || server == null) {
            return null;
        }
        ArcanaPersistentData data = ArcanaPersistentData.get(server);
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(playerUuid);
        return createSnapshotFromRecord(playerUuid, record);
    }

    /**
     * Creates an isolated snapshot from a SavedPlayerRecord directly (used in tests and runtime queries).
     */
    public static LegacyPlayerSnapshot createSnapshotFromRecord(UUID playerUuid, ArcanaPersistentData.SavedPlayerRecord record) {
        if (playerUuid == null || record == null) {
            return null;
        }
        PlayerProgressionData progression = PlayerProgressionData.fromLegacyRecord(record);
        PlayerProgressionData.LegacyUnmappedState unmapped = progression.getLegacyUnmappedState();
        return new LegacyPlayerSnapshot(playerUuid, progression, unmapped);
    }

    /**
     * Immutable snapshot capturing both the modern 3-axis progression view and raw legacy fields.
     */
    public record LegacyPlayerSnapshot(
            UUID playerUuid,
            PlayerProgressionData progression,
            PlayerProgressionData.LegacyUnmappedState unmappedLegacy
    ) {
        public int getCoreRealm() {
            return progression != null ? progression.getCoreRealm() : 1;
        }

        public double getCoreRealmProgress() {
            return progression != null ? progression.getCoreRealmProgress() : 0.0;
        }

        public int getLegacyRealmIndex() {
            return unmappedLegacy != null ? unmappedLegacy.legacyRealmIndex() : 0;
        }

        public int getLegacyHeat() {
            return unmappedLegacy != null ? unmappedLegacy.legacyHeat() : 0;
        }

        public int getLegacyWaterFlow() {
            return unmappedLegacy != null ? unmappedLegacy.legacyWaterFlow() : 0;
        }

        public int getLegacyMana() {
            return unmappedLegacy != null ? unmappedLegacy.legacyMana() : 100;
        }

        public int getLegacyMaxMana() {
            return unmappedLegacy != null ? unmappedLegacy.legacyMaxMana() : 100;
        }
    }
}
