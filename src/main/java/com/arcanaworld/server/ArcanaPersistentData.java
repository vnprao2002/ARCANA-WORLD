package com.arcanaworld.server;

import com.arcanaworld.skill.SkillLoadout;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * World-level persistent storage for player Skill Loadouts, Mana, Heat, and Cultivation progression.
 * Ensures skill selections survive reconnecting, respawning, screen changes, and server/game restarts.
 */
public final class ArcanaPersistentData extends PersistentState {
    private static final String DATA_KEY = "arcanaworld_players";

    public static final class SavedPlayerRecord {
        public int mana = 100;
        public int maxMana = 100;
        public int heat = 0;
        public int waterFlow = 0;
        public int realmIndex = 0;
        public float cultivationProgress = 0.0f;
        public String activeSchool = "";
        public List<String> loadoutIds = new SkillLoadout().toIdList();

        // Phase 2 Awakening, Organization, Soulbound ID, and Professions
        public boolean awakeningRolled = false;
        public List<String> awakenedSchools = new ArrayList<>();
        public boolean diagnosed = false;
        public String narrativeHint = "";
        public String registeredOrganization = "";
        public String registrationDate = "";
        public boolean idCardIssued = false;
        public String idCardSerial = "";
        public Map<String, Integer> professionLevels = new HashMap<>();
        public Map<String, Long> professionExp = new HashMap<>();
    }

    private final Map<UUID, SavedPlayerRecord> records = new HashMap<>();

    public static final Type<ArcanaPersistentData> TYPE = new Type<>(
            ArcanaPersistentData::new,
            ArcanaPersistentData::fromNbt,
            null
    );

    public static ArcanaPersistentData get(MinecraftServer server) {
        ServerWorld overworld = server.getWorld(World.OVERWORLD);
        if (overworld == null) {
            overworld = server.getOverworld();
        }
        PersistentStateManager manager = overworld.getPersistentStateManager();
        return manager.getOrCreate(TYPE, DATA_KEY);
    }

    public SavedPlayerRecord getOrCreateRecord(UUID playerUuid) {
        return records.computeIfAbsent(playerUuid, ignored -> new SavedPlayerRecord());
    }

    public void putRecord(UUID playerUuid, SavedPlayerRecord record) {
        records.put(playerUuid, record);
        markDirty();
    }

    public static ArcanaPersistentData fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        ArcanaPersistentData data = new ArcanaPersistentData();
        NbtCompound playersTag = nbt.getCompound("players");
        for (String uuidKey : playersTag.getKeys()) {
            try {
                UUID uuid = UUID.fromString(uuidKey);
                NbtCompound entry = playersTag.getCompound(uuidKey);
                SavedPlayerRecord rec = new SavedPlayerRecord();
                rec.maxMana = Math.max(1, entry.getInt("maxMana"));
                rec.mana = Math.max(0, Math.min(rec.maxMana, entry.getInt("mana")));
                rec.heat = Math.max(0, Math.min(100, entry.getInt("heat")));
                rec.waterFlow = Math.max(0, Math.min(100, entry.getInt("waterFlow")));
                rec.realmIndex = Math.max(0, Math.min(7, entry.getInt("realmIndex")));
                rec.cultivationProgress = Math.max(0.0f, Math.min(1.0f, entry.getFloat("cultivationProgress")));
                if (entry.contains("activeSchool", NbtElement.STRING_TYPE)) {
                    rec.activeSchool = entry.getString("activeSchool");
                }

                if (entry.contains("loadout", NbtElement.LIST_TYPE)) {
                    NbtList list = entry.getList("loadout", NbtElement.STRING_TYPE);
                    List<String> loadedIds = new ArrayList<>(SkillLoadout.SLOT_COUNT);
                    for (int i = 0; i < list.size() && i < SkillLoadout.SLOT_COUNT; i++) {
                        loadedIds.add(list.getString(i));
                    }
                    SkillLoadout validated = new SkillLoadout();
                    validated.loadFromIdList(loadedIds);
                    rec.loadoutIds = validated.toIdList();
                }

                if (entry.contains("awakeningRolled", NbtElement.BYTE_TYPE)) {
                    rec.awakeningRolled = entry.getBoolean("awakeningRolled");
                }
                if (entry.contains("awakenedSchools", NbtElement.LIST_TYPE)) {
                    NbtList list = entry.getList("awakenedSchools", NbtElement.STRING_TYPE);
                    rec.awakenedSchools = new ArrayList<>();
                    for (int i = 0; i < list.size(); i++) {
                        rec.awakenedSchools.add(list.getString(i));
                    }
                }
                if (entry.contains("diagnosed", NbtElement.BYTE_TYPE)) {
                    rec.diagnosed = entry.getBoolean("diagnosed");
                }
                if (entry.contains("narrativeHint", NbtElement.STRING_TYPE)) {
                    rec.narrativeHint = entry.getString("narrativeHint");
                }
                if (entry.contains("registeredOrganization", NbtElement.STRING_TYPE)) {
                    rec.registeredOrganization = entry.getString("registeredOrganization");
                }
                if (entry.contains("registrationDate", NbtElement.STRING_TYPE)) {
                    rec.registrationDate = entry.getString("registrationDate");
                }
                if (entry.contains("idCardIssued", NbtElement.BYTE_TYPE)) {
                    rec.idCardIssued = entry.getBoolean("idCardIssued");
                }
                if (entry.contains("idCardSerial", NbtElement.STRING_TYPE)) {
                    rec.idCardSerial = entry.getString("idCardSerial");
                }
                if (entry.contains("professionLevels", NbtElement.COMPOUND_TYPE)) {
                    NbtCompound profTag = entry.getCompound("professionLevels");
                    rec.professionLevels = new HashMap<>();
                    for (String k : profTag.getKeys()) {
                        rec.professionLevels.put(k, profTag.getInt(k));
                    }
                }
                if (entry.contains("professionExp", NbtElement.COMPOUND_TYPE)) {
                    NbtCompound expTag = entry.getCompound("professionExp");
                    rec.professionExp = new HashMap<>();
                    for (String k : expTag.getKeys()) {
                        rec.professionExp.put(k, expTag.getLong(k));
                    }
                }

                data.records.put(uuid, rec);
            } catch (IllegalArgumentException ignored) {
                // Safely skip malformed UUID entries
            }
        }
        return data;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound playersTag = new NbtCompound();
        for (Map.Entry<UUID, SavedPlayerRecord> entry : records.entrySet()) {
            SavedPlayerRecord rec = entry.getValue();
            NbtCompound pTag = new NbtCompound();
            pTag.putInt("mana", rec.mana);
            pTag.putInt("maxMana", rec.maxMana);
            pTag.putInt("heat", rec.heat);
            pTag.putInt("waterFlow", rec.waterFlow);
            pTag.putInt("realmIndex", rec.realmIndex);
            pTag.putFloat("cultivationProgress", rec.cultivationProgress);
            if (rec.activeSchool != null && !rec.activeSchool.isEmpty()) {
                pTag.putString("activeSchool", rec.activeSchool);
            }

            NbtList loadoutList = new NbtList();
            List<String> ids = rec.loadoutIds != null ? rec.loadoutIds : new SkillLoadout().toIdList();
            for (String idStr : ids) {
                loadoutList.add(NbtString.of(idStr == null ? "" : idStr));
            }
            pTag.put("loadout", loadoutList);

            pTag.putBoolean("awakeningRolled", rec.awakeningRolled);
            NbtList awakenedList = new NbtList();
            if (rec.awakenedSchools != null) {
                for (String s : rec.awakenedSchools) {
                    awakenedList.add(NbtString.of(s));
                }
            }
            pTag.put("awakenedSchools", awakenedList);
            pTag.putBoolean("diagnosed", rec.diagnosed);
            if (rec.narrativeHint != null && !rec.narrativeHint.isEmpty()) {
                pTag.putString("narrativeHint", rec.narrativeHint);
            }
            if (rec.registeredOrganization != null && !rec.registeredOrganization.isEmpty()) {
                pTag.putString("registeredOrganization", rec.registeredOrganization);
            }
            if (rec.registrationDate != null && !rec.registrationDate.isEmpty()) {
                pTag.putString("registrationDate", rec.registrationDate);
            }
            pTag.putBoolean("idCardIssued", rec.idCardIssued);
            if (rec.idCardSerial != null && !rec.idCardSerial.isEmpty()) {
                pTag.putString("idCardSerial", rec.idCardSerial);
            }
            if (rec.professionLevels != null && !rec.professionLevels.isEmpty()) {
                NbtCompound profTag = new NbtCompound();
                for (Map.Entry<String, Integer> e : rec.professionLevels.entrySet()) {
                    profTag.putInt(e.getKey(), e.getValue());
                }
                pTag.put("professionLevels", profTag);
            }
            if (rec.professionExp != null && !rec.professionExp.isEmpty()) {
                NbtCompound expTag = new NbtCompound();
                for (Map.Entry<String, Long> e : rec.professionExp.entrySet()) {
                    expTag.putLong(e.getKey(), e.getValue());
                }
                pTag.put("professionExp", expTag);
            }

            playersTag.put(entry.getKey().toString(), pTag);
        }
        nbt.put("players", playersTag);
        return nbt;
    }
}
