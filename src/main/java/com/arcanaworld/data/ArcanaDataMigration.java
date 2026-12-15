package com.arcanaworld.data;

import com.arcanaworld.util.ThrottledLogger;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Data migration compatibility registry and isolated NBT migration engine.
 * Implements an independent monotonic schema versioning strategy (SCHEMA_VERSION = 2).
 * Designed for isolated testing on synthetic fixtures and copies only.
 * Production save files are NOT automatically migrated in Phase 1.
 */
public final class ArcanaDataMigration {
    private static final Logger LOGGER = LoggerFactory.getLogger("arcanaworld-migration");

    /** Independent schema version (monotonic integer, decoupled from mod version string) */
    public static final int SCHEMA_VERSION = 2;

    public enum LegacyType {
        MAGIC_SCHOOL,
        BLOCK,
        ITEM
    }

    public record LegacyAlias(String oldId, String newId, LegacyType type) {
    }

    /**
     * Candidate legacy ID aliases verified against historical Java source code.
     * Note: Inactive by default in production saves per project owner instructions.
     */
    public static final List<LegacyAlias> CANDIDATE_ALIASES = List.of(
            new LegacyAlias("space", "spatial", LegacyType.MAGIC_SCHOOL),
            new LegacyAlias("ancestral_blood", "blood", LegacyType.MAGIC_SCHOOL),
            new LegacyAlias("arcana_induction_smelter", "induction_smelter", LegacyType.BLOCK),
            new LegacyAlias("hydraulic_crystal_densifier", "hydraulic_densifier", LegacyType.BLOCK),
            new LegacyAlias("mana_pylon_node", "mana_pylon", LegacyType.BLOCK)
    );

    private static final Map<String, String> SCHOOL_ALIASES = new HashMap<>();
    private static final Map<String, String> BLOCK_ALIASES = new HashMap<>();

    static {
        for (LegacyAlias alias : CANDIDATE_ALIASES) {
            if (alias.type() == LegacyType.MAGIC_SCHOOL) {
                SCHOOL_ALIASES.put(alias.oldId(), alias.newId());
            } else if (alias.type() == LegacyType.BLOCK) {
                BLOCK_ALIASES.put(alias.oldId(), alias.newId());
            }
        }
    }

    private ArcanaDataMigration() {
    }

    public static List<LegacyAlias> getCandidateAliases() {
        return CANDIDATE_ALIASES;
    }

    /**
     * Performs isolated, non-destructive migration on a copy of NbtCompound.
     * Guaranteed to be idempotent: running migration repeatedly produces identical results.
     * Preserves ALL original fields at root so legacy readers never break.
     * Unrecognized fields are also tracked in "legacy_unrecognized_data" without overwriting existing entries.
     *
     * @param sourceNbt the source NBT compound (unmodified)
     * @param applyCandidateAliases whether to apply candidate alias renaming in this isolated test
     * @return migrated NBT compound with SCHEMA_VERSION = 2
     */
    public static NbtCompound migrateIsolated(NbtCompound sourceNbt, boolean applyCandidateAliases) {
        if (sourceNbt == null) {
            NbtCompound empty = new NbtCompound();
            empty.putInt("schema_version", SCHEMA_VERSION);
            return empty;
        }

        NbtCompound migrated = sourceNbt.copy();

        // 1. Check existing schema version safely (handles missing, int, or malformed tags)
        int currentVersion = 1; // Implicit version 1 for unversioned prototype saves
        if (migrated.contains("schema_version")) {
            try {
                if (migrated.contains("schema_version", NbtElement.INT_TYPE) ||
                    migrated.contains("schema_version", NbtElement.NUMBER_TYPE)) {
                    currentVersion = migrated.getInt("schema_version");
                } else {
                    // Malformed schema_version tag (e.g. String or List): keep safe fallback to v1
                    ThrottledLogger.warn(LOGGER, "ARC-ERR-MIG-002",
                            "Malformed schema_version tag encountered; falling back to schema version 1");
                    currentVersion = 1;
                }
            } catch (Exception e) {
                currentVersion = 1;
            }
        }

        if (currentVersion == SCHEMA_VERSION) {
            // Already at current schema: No-op (idempotent)
            return migrated;
        }

        if (currentVersion > SCHEMA_VERSION) {
            // Data from future version: do not downgrade or modify
            ThrottledLogger.warn(LOGGER, "ARC-ERR-MIG-001",
                    "NBT data has schema_version {} newer than current {}; preserving without downgrade",
                    currentVersion, SCHEMA_VERSION);
            return migrated;
        }

        // 2. Perform Non-Destructive Migration from Schema 1 -> Schema 2
        // Known root keys in Arcana World
        Set<String> knownKeys = Set.of(
                "schema_version", "players", "mana", "max_mana", "heat", "waterFlow",
                "realmIndex", "cultivationProgress", "loadout", "unlockedSkills", "activeSkills",
                "legacy_unrecognized_data"
        );

        // Track unrecognized keys in a dedicated compound without deleting them from root
        NbtCompound unrecognizedContainer;
        if (migrated.contains("legacy_unrecognized_data", NbtElement.COMPOUND_TYPE)) {
            unrecognizedContainer = migrated.getCompound("legacy_unrecognized_data");
        } else {
            unrecognizedContainer = new NbtCompound();
        }

        for (String key : sourceNbt.getKeys()) {
            if (!knownKeys.contains(key)) {
                // Safely copy to tracking container without overwriting preexisting keys unless absent
                if (!unrecognizedContainer.contains(key)) {
                    unrecognizedContainer.put(key, sourceNbt.get(key).copy());
                }
                // CRUCIAL: Do NOT remove key from migrated root!
                // Keeping keys at root guarantees legacy readers and external mod hooks continue to function.
            }
        }

        if (!unrecognizedContainer.isEmpty()) {
            migrated.put("legacy_unrecognized_data", unrecognizedContainer);
        }

        // 3. Conditionally apply candidate aliases (in isolated test runs)
        if (applyCandidateAliases) {
            applySchoolAliases(migrated);
        }

        // 4. Stamp target schema version
        migrated.putInt("schema_version", SCHEMA_VERSION);
        return migrated;
    }

    private static void applySchoolAliases(NbtCompound nbt) {
        if (nbt.contains("activeSkills", NbtElement.COMPOUND_TYPE)) {
            NbtCompound skills = nbt.getCompound("activeSkills");
            for (String key : new ArrayList<>(skills.getKeys())) {
                String val = skills.getString(key);
                if (SCHOOL_ALIASES.containsKey(val)) {
                    skills.putString(key, SCHOOL_ALIASES.get(val));
                }
            }
        }
    }
}
