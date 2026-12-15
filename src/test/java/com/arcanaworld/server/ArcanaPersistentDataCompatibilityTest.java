package com.arcanaworld.server;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaPersistentDataCompatibilityTest {

    @Test
    void testLegacyFixtureRoundTripPreservesAllFieldsWithoutActiveSchool() {
        // Construct legacy NBT fixture (Schema V1 / Phase 0 format without activeSchool)
        NbtCompound root = new NbtCompound();
        NbtCompound players = new NbtCompound();
        UUID playerUuid = UUID.randomUUID();

        NbtCompound playerEntry = new NbtCompound();
        playerEntry.putInt("mana", 75);
        playerEntry.putInt("maxMana", 150);
        playerEntry.putInt("heat", 35);
        playerEntry.putInt("waterFlow", 10);
        playerEntry.putInt("realmIndex", 2);
        playerEntry.putFloat("cultivationProgress", 0.65f);

        NbtList loadoutList = new NbtList();
        loadoutList.add(NbtString.of("arcanaworld:fire_bolt"));
        loadoutList.add(NbtString.of("arcanaworld:ember_needle"));
        loadoutList.add(NbtString.of(""));
        playerEntry.put("loadout", loadoutList);

        players.put(playerUuid.toString(), playerEntry);
        root.put("players", players);

        // Deserialise through ArcanaPersistentData.fromNbt
        ArcanaPersistentData data = ArcanaPersistentData.fromNbt(root, null);
        assertNotNull(data);

        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(playerUuid);
        assertNotNull(record);
        assertEquals(75, record.mana);
        assertEquals(150, record.maxMana);
        assertEquals(35, record.heat);
        assertEquals(10, record.waterFlow);
        assertEquals(2, record.realmIndex);
        assertEquals(0.65f, record.cultivationProgress, 0.001f);
        assertEquals("", record.activeSchool, "Legacy save without activeSchool must default to empty string");
        assertEquals("arcanaworld:fire_bolt", record.loadoutIds.get(0));

        // Re-serialise back to NBT
        NbtCompound written = data.writeNbt(new NbtCompound(), null);
        NbtCompound writtenPlayers = written.getCompound("players");
        NbtCompound writtenEntry = writtenPlayers.getCompound(playerUuid.toString());

        // Confirm legacy fields are fully preserved
        assertEquals(75, writtenEntry.getInt("mana"));
        assertEquals(150, writtenEntry.getInt("maxMana"));
        assertEquals(35, writtenEntry.getInt("heat"));
        assertEquals(2, writtenEntry.getInt("realmIndex"));
        assertFalse(writtenEntry.contains("activeSchool"), "Empty activeSchool must not pollute NBT");
    }

    @Test
    void testModernFixtureRoundTripPreservesActiveSchool() {
        NbtCompound root = new NbtCompound();
        NbtCompound players = new NbtCompound();
        UUID playerUuid = UUID.randomUUID();

        NbtCompound playerEntry = new NbtCompound();
        playerEntry.putInt("mana", 100);
        playerEntry.putInt("maxMana", 200);
        playerEntry.putInt("heat", 0);
        playerEntry.putInt("waterFlow", 0);
        playerEntry.putInt("realmIndex", 1);
        playerEntry.putFloat("cultivationProgress", 0.25f);
        playerEntry.putString("activeSchool", "fire");

        players.put(playerUuid.toString(), playerEntry);
        root.put("players", players);

        ArcanaPersistentData data = ArcanaPersistentData.fromNbt(root, null);
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(playerUuid);
        assertEquals("fire", record.activeSchool);

        // Re-serialise
        NbtCompound written = data.writeNbt(new NbtCompound(), null);
        NbtCompound writtenEntry = written.getCompound("players").getCompound(playerUuid.toString());
        assertEquals("fire", writtenEntry.getString("activeSchool"));
    }

    @Test
    void testMalformedUuidGracefullyIgnored() {
        NbtCompound root = new NbtCompound();
        NbtCompound players = new NbtCompound();
        players.put("not-a-valid-uuid-string", new NbtCompound());
        root.put("players", players);

        ArcanaPersistentData data = ArcanaPersistentData.fromNbt(root, null);
        assertNotNull(data);
    }
}
