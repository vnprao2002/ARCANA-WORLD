package com.arcanaworld.server;

import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaPersistentDataSoulboundTest {

    @Test
    void testSoulboundAndAwakeningFieldsRoundTrip() {
        ArcanaPersistentData data = new ArcanaPersistentData();
        UUID playerUuid = UUID.randomUUID();

        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(playerUuid);
        record.awakeningRolled = true;
        record.awakenedSchools = List.of("fire", "lightning");
        record.diagnosed = true;
        record.narrativeHint = "A sudden static prickle raises the hair on your arms.";
        record.registeredOrganization = "hunter_association";
        record.registrationDate = "2026-11-18";
        record.idCardIssued = true;
        record.idCardSerial = "AW-7742-TES";
        record.professionLevels = Map.of("arcane_blacksmith", 35, "magitech_engineer", 12);
        record.professionExp = Map.of("arcane_blacksmith", 420L, "magitech_engineer", 50L);

        data.putRecord(playerUuid, record);

        // Serialize to NBT
        NbtCompound nbt = data.writeNbt(new NbtCompound(), null);

        // Deserialize from NBT
        ArcanaPersistentData deserialized = ArcanaPersistentData.fromNbt(nbt, null);
        ArcanaPersistentData.SavedPlayerRecord loaded = deserialized.getOrCreateRecord(playerUuid);

        assertNotNull(loaded);
        assertTrue(loaded.awakeningRolled);
        assertEquals(2, loaded.awakenedSchools.size());
        assertTrue(loaded.awakenedSchools.contains("fire"));
        assertTrue(loaded.awakenedSchools.contains("lightning"));
        assertTrue(loaded.diagnosed);
        assertEquals("A sudden static prickle raises the hair on your arms.", loaded.narrativeHint);
        assertEquals("hunter_association", loaded.registeredOrganization);
        assertEquals("2026-11-18", loaded.registrationDate);
        assertTrue(loaded.idCardIssued);
        assertEquals("AW-7742-TES", loaded.idCardSerial);
        assertEquals(35, loaded.professionLevels.get("arcane_blacksmith"));
        assertEquals(12, loaded.professionLevels.get("magitech_engineer"));
        assertEquals(420L, loaded.professionExp.get("arcane_blacksmith"));
        assertEquals(50L, loaded.professionExp.get("magitech_engineer"));
    }

    @Test
    void testDefaultValuesForUninitializedPlayer() {
        ArcanaPersistentData data = new ArcanaPersistentData();
        UUID playerUuid = UUID.randomUUID();
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(playerUuid);

        assertFalse(record.awakeningRolled);
        assertTrue(record.awakenedSchools.isEmpty());
        assertFalse(record.diagnosed);
        assertEquals("", record.narrativeHint);
        assertEquals("", record.registeredOrganization);
        assertFalse(record.idCardIssued);
        assertEquals("", record.idCardSerial);
        assertTrue(record.professionLevels.isEmpty());
        assertTrue(record.professionExp.isEmpty());
    }
}
