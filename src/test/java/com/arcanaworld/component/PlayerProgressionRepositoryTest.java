package com.arcanaworld.component;

import com.arcanaworld.server.ArcanaPersistentData;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlayerProgressionRepositoryTest {

    @Test
    void testAllEightLegacyRealmIndices() {
        // Test all 8 legacy realmIndex values (0 through 7)
        int[][] expectedMappings = {
                {0, 1}, // realmIndex 0 -> Core Realm 1
                {1, 1}, // realmIndex 1 -> Core Realm 1
                {2, 1}, // realmIndex 2 -> Core Realm 1
                {3, 2}, // realmIndex 3 -> Core Realm 2
                {4, 2}, // realmIndex 4 -> Core Realm 2
                {5, 2}, // realmIndex 5 -> Core Realm 2
                {6, 2}, // realmIndex 6 -> Core Realm 2
                {7, 3}  // realmIndex 7 -> Core Realm 3
        };

        for (int[] mapping : expectedMappings) {
            int legacyIndex = mapping[0];
            int expectedCoreRealm = mapping[1];

            ArcanaPersistentData.SavedPlayerRecord record = new ArcanaPersistentData.SavedPlayerRecord();
            record.realmIndex = legacyIndex;
            record.cultivationProgress = 0.5f;

            PlayerProgressionRepository.LegacyPlayerSnapshot snapshot =
                    PlayerProgressionRepository.createSnapshotFromRecord(UUID.randomUUID(), record);

            assertNotNull(snapshot);
            assertEquals(expectedCoreRealm, snapshot.getCoreRealm(),
                    "Legacy realmIndex " + legacyIndex + " should map to Core Realm " + expectedCoreRealm);
            assertEquals(legacyIndex, snapshot.getLegacyRealmIndex(),
                    "Raw legacy realmIndex must be preserved exactly in unmapped state");
        }
    }

    @Test
    void testPreservationOfUnmappedLegacyData() {
        ArcanaPersistentData.SavedPlayerRecord record = new ArcanaPersistentData.SavedPlayerRecord();
        record.mana = 230;
        record.maxMana = 350;
        record.heat = 75;
        record.waterFlow = 42;
        record.realmIndex = 5;
        record.cultivationProgress = 0.8f;
        record.loadoutIds = List.of("arcanaworld:fireball", "arcanaworld:water_bolt", "", "", "");

        UUID playerId = UUID.randomUUID();
        PlayerProgressionRepository.LegacyPlayerSnapshot snapshot =
                PlayerProgressionRepository.createSnapshotFromRecord(playerId, record);

        assertNotNull(snapshot);
        assertEquals(playerId, snapshot.playerUuid());
        assertEquals(230, snapshot.getLegacyMana());
        assertEquals(350, snapshot.getLegacyMaxMana());
        assertEquals(75, snapshot.getLegacyHeat());
        assertEquals(42, snapshot.getLegacyWaterFlow());
        assertEquals(5, snapshot.getLegacyRealmIndex());

        // Also check unmappedLegacy container directly
        PlayerProgressionData.LegacyUnmappedState unmapped = snapshot.unmappedLegacy();
        assertNotNull(unmapped);
        assertEquals(230, unmapped.legacyMana());
        assertEquals(350, unmapped.legacyMaxMana());
        assertEquals(75, unmapped.legacyHeat());
        assertEquals(42, unmapped.legacyWaterFlow());
        assertEquals(5, unmapped.legacyRealmIndex());
        assertEquals(0.8f, unmapped.legacyCultivationProgress(), 0.001f);
    }

    @Test
    void testZeroAwakenedSchoolsState() {
        ArcanaPersistentData.SavedPlayerRecord emptyRecord = new ArcanaPersistentData.SavedPlayerRecord();
        emptyRecord.loadoutIds = Collections.emptyList(); // No skills assigned

        UUID playerId = UUID.randomUUID();
        PlayerProgressionRepository.LegacyPlayerSnapshot snapshot =
                PlayerProgressionRepository.createSnapshotFromRecord(playerId, emptyRecord);

        assertNotNull(snapshot);
        PlayerProgressionData data = snapshot.progression();
        assertEquals(0, data.getAwakenedSchools().size(), "Empty legacy loadout should result in 0 awakened schools");
        assertNull(data.getActiveSchool(), "Active school must be null when 0 schools are awakened");
    }

    @Test
    void testMultiplePlayersDataIsolation() {
        ArcanaPersistentData.SavedPlayerRecord recordA = new ArcanaPersistentData.SavedPlayerRecord();
        recordA.realmIndex = 1;
        recordA.heat = 90;

        ArcanaPersistentData.SavedPlayerRecord recordB = new ArcanaPersistentData.SavedPlayerRecord();
        recordB.realmIndex = 7;
        recordB.heat = 10;

        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();

        PlayerProgressionRepository.LegacyPlayerSnapshot snapA =
                PlayerProgressionRepository.createSnapshotFromRecord(playerA, recordA);
        PlayerProgressionRepository.LegacyPlayerSnapshot snapB =
                PlayerProgressionRepository.createSnapshotFromRecord(playerB, recordB);

        assertEquals(1, snapA.getCoreRealm());
        assertEquals(90, snapA.getLegacyHeat());

        assertEquals(3, snapB.getCoreRealm());
        assertEquals(10, snapB.getLegacyHeat());

        assertNotEquals(snapA.playerUuid(), snapB.playerUuid());
    }

    @Test
    void testReadOnlySnapshotConsistency() {
        ArcanaPersistentData.SavedPlayerRecord record = new ArcanaPersistentData.SavedPlayerRecord();
        record.realmIndex = 2;
        record.heat = 50;

        UUID playerId = UUID.randomUUID();
        PlayerProgressionRepository.LegacyPlayerSnapshot snapshot =
                PlayerProgressionRepository.createSnapshotFromRecord(playerId, record);

        // Mutate the progression data inside snapshot
        snapshot.progression().setCoreRealm(6);
        snapshot.progression().setPermanentBonusMana(100);

        // Source record must remain completely unaffected
        assertEquals(2, record.realmIndex);
        assertEquals(50, record.heat);
    }

    @Test
    void testFieldClassifications() {
        Map<String, PlayerProgressionRepository.FieldClassification> classifications =
                PlayerProgressionRepository.getFieldClassifications();

        assertNotNull(classifications);
        assertEquals(PlayerProgressionRepository.FieldClassification.DIRECTLY_MAPPED,
                classifications.get("loadoutIds"));
        assertEquals(PlayerProgressionRepository.FieldClassification.DERIVED,
                classifications.get("realmIndex"));
        assertEquals(PlayerProgressionRepository.FieldClassification.DERIVED,
                classifications.get("cultivationProgress"));
        assertEquals(PlayerProgressionRepository.FieldClassification.PRESERVED_LEGACY_ONLY,
                classifications.get("heat"));
        assertEquals(PlayerProgressionRepository.FieldClassification.PRESERVED_LEGACY_ONLY,
                classifications.get("waterFlow"));
        assertEquals(PlayerProgressionRepository.FieldClassification.SEPARATE_RUNTIME_SYSTEM,
                classifications.get("mana"));
        assertEquals(PlayerProgressionRepository.FieldClassification.SEPARATE_RUNTIME_SYSTEM,
                classifications.get("maxMana"));
    }
}
