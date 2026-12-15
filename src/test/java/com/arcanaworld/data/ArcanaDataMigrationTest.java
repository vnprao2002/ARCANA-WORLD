package com.arcanaworld.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaDataMigrationTest {

    @Test
    void testLegacySaveWithoutSchemaMigratesToVersion2() {
        NbtCompound legacyNbt = new NbtCompound();
        legacyNbt.putInt("mana", 150);
        legacyNbt.putInt("max_mana", 300);
        legacyNbt.putInt("realmIndex", 2);

        assertFalse(legacyNbt.contains("schema_version"));

        NbtCompound migrated = ArcanaDataMigration.migrateIsolated(legacyNbt, false);

        assertTrue(migrated.contains("schema_version"));
        assertEquals(ArcanaDataMigration.SCHEMA_VERSION, migrated.getInt("schema_version"));
        assertEquals(150, migrated.getInt("mana"));
        assertEquals(300, migrated.getInt("max_mana"));
        assertEquals(2, migrated.getInt("realmIndex"));
    }

    @Test
    void testMigrationIsIdempotent() {
        NbtCompound legacyNbt = new NbtCompound();
        legacyNbt.putInt("mana", 200);
        legacyNbt.putInt("realmIndex", 1);

        NbtCompound firstPass = ArcanaDataMigration.migrateIsolated(legacyNbt, false);
        NbtCompound secondPass = ArcanaDataMigration.migrateIsolated(firstPass, false);

        assertEquals(firstPass, secondPass);
        assertEquals(ArcanaDataMigration.SCHEMA_VERSION, secondPass.getInt("schema_version"));
    }

    @Test
    void testPreservesRootKeysForLegacyReaders() {
        NbtCompound nbtWithUnknownData = new NbtCompound();
        nbtWithUnknownData.putInt("mana", 100);
        nbtWithUnknownData.putString("custom_mod_x_tag", "secret_value_123");
        nbtWithUnknownData.putDouble("legacy_deprecated_stat", 99.5);

        NbtCompound migrated = ArcanaDataMigration.migrateIsolated(nbtWithUnknownData, false);

        assertEquals(ArcanaDataMigration.SCHEMA_VERSION, migrated.getInt("schema_version"));
        assertEquals(100, migrated.getInt("mana"));

        // Crucial requirement: original keys MUST remain at root for legacy readers!
        assertTrue(migrated.contains("custom_mod_x_tag"));
        assertEquals("secret_value_123", migrated.getString("custom_mod_x_tag"));
        assertTrue(migrated.contains("legacy_deprecated_stat"));
        assertEquals(99.5, migrated.getDouble("legacy_deprecated_stat"));

        // And tracked in legacy_unrecognized_data
        assertTrue(migrated.contains("legacy_unrecognized_data"));
        NbtCompound unrecognized = migrated.getCompound("legacy_unrecognized_data");
        assertEquals("secret_value_123", unrecognized.getString("custom_mod_x_tag"));
        assertEquals(99.5, unrecognized.getDouble("legacy_deprecated_stat"));
    }

    @Test
    void testPreservesExistingLegacyUnrecognizedDataWithoutOverwriting() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("mana", 100);

        // Pre-existing legacy_unrecognized_data compound
        NbtCompound existing = new NbtCompound();
        existing.putString("pre_existing_key", "original_value");
        nbt.put("legacy_unrecognized_data", existing);

        // Add another unknown key at root
        nbt.putString("new_unknown_key", "new_value");

        NbtCompound migrated = ArcanaDataMigration.migrateIsolated(nbt, false);

        NbtCompound tracked = migrated.getCompound("legacy_unrecognized_data");
        assertEquals("original_value", tracked.getString("pre_existing_key"), "Pre-existing keys must be preserved");
        assertEquals("new_value", tracked.getString("new_unknown_key"), "New unknown keys must be merged");
    }

    @Test
    void testNestedCompoundsAndListsPreservedExactTypes() {
        NbtCompound nbt = new NbtCompound();

        // Nested compound
        NbtCompound nested = new NbtCompound();
        nested.putString("sub_item", "crystal_shard");
        nested.putInt("quantity", 64);
        nbt.put("custom_container", nested);

        // Nested list
        NbtList list = new NbtList();
        list.add(NbtString.of("alpha"));
        list.add(NbtString.of("beta"));
        nbt.put("custom_list", list);

        NbtCompound migrated = ArcanaDataMigration.migrateIsolated(nbt, false);

        assertTrue(migrated.contains("custom_container"));
        NbtCompound retrievedNested = migrated.getCompound("custom_container");
        assertEquals("crystal_shard", retrievedNested.getString("sub_item"));
        assertEquals(64, retrievedNested.getInt("quantity"));

        assertTrue(migrated.contains("custom_list"));
        NbtList retrievedList = migrated.getList("custom_list", net.minecraft.nbt.NbtElement.STRING_TYPE);
        assertEquals(2, retrievedList.size());
        assertEquals("alpha", retrievedList.getString(0));
        assertEquals("beta", retrievedList.getString(1));
    }

    @Test
    void testMalformedSchemaVersionHandledSafely() {
        NbtCompound malformedNbt = new NbtCompound();
        // schema_version as String instead of int
        malformedNbt.putString("schema_version", "invalid_string_version");
        malformedNbt.putInt("mana", 120);

        // Should not throw ClassCastException; falls back to treating as legacy v1 and stamps int schema_version = 2
        NbtCompound migrated = assertDoesNotThrow(() -> ArcanaDataMigration.migrateIsolated(malformedNbt, false));
        assertNotNull(migrated);
        assertEquals(ArcanaDataMigration.SCHEMA_VERSION, migrated.getInt("schema_version"));
        assertEquals(120, migrated.getInt("mana"));
    }

    @Test
    void testFutureSchemaVersionPreservedWithoutDowngrade() {
        NbtCompound futureNbt = new NbtCompound();
        futureNbt.putInt("schema_version", 5);
        futureNbt.putString("future_feature_flag", "enabled");

        NbtCompound migrated = ArcanaDataMigration.migrateIsolated(futureNbt, false);

        assertEquals(5, migrated.getInt("schema_version"));
        assertEquals("enabled", migrated.getString("future_feature_flag"));
    }

    @Test
    void testCandidateAliasesInIsolatedMode() {
        NbtCompound nbt = new NbtCompound();
        NbtCompound activeSkills = new NbtCompound();
        activeSkills.putString("slot_0", "space");
        activeSkills.putString("slot_1", "ancestral_blood");
        nbt.put("activeSkills", activeSkills);

        NbtCompound migrated = ArcanaDataMigration.migrateIsolated(nbt, true);

        NbtCompound migratedSkills = migrated.getCompound("activeSkills");
        assertEquals("spatial", migratedSkills.getString("slot_0"));
        assertEquals("blood", migratedSkills.getString("slot_1"));
    }
}
