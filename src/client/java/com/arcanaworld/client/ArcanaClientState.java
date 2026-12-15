package com.arcanaworld.client;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.network.ArcanaStatePayload;
import com.arcanaworld.network.CultivationActionPayload;
import com.arcanaworld.network.SelectActiveSchoolC2SPayload;
import com.arcanaworld.network.SyncProgressionS2CPayload;
import com.arcanaworld.network.UpdateLoadoutPayload;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillLoadout;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Client-side mirror of player Mana, Heat, Cultivation, Skill Loadout, and Active Buffs.
 * Synchronized from the server via {@link ArcanaStatePayload}, and persisted both on the
 * server (world NBT) and locally in {@code config/arcanaworld_loadout.txt} as a fallback.
 */
public final class ArcanaClientState {
    private static final ArcanaClientState INSTANCE = new ArcanaClientState();

    private final SkillLoadout loadout = new SkillLoadout();
    private int mana = 100;
    private int maxMana = 100;
    private int heat;
    private int waterFlow;
    private int heatIdleTicks;
    /** Server-synchronised cultivation fields; defaults are the initial realm. */
    private int realmIndex;
    private float cultivationProgress;
    private long clientTick;
    private final Map<net.minecraft.util.Identifier, Integer> cooldowns = new HashMap<>();
    private final Set<String> activeBuffIds = new LinkedHashSet<>();
    private boolean localFileLoaded = false;

    // Progression & School Selection (Phase 2 Vertical Slice)
    private int coreRealm = 1;
    private double coreRealmProgress = 0.0;
    private String activeSchool = "";
    private final List<String> awakenedSchools = new ArrayList<>();
    private final Map<String, Integer> schoolMastery = new HashMap<>();
    private final Map<String, Integer> elementalRealms = new HashMap<>();
    private int progressionCooldownRemaining = 0;
    private String progressionStatusMessage = "";
    private boolean registered = false;
    private boolean diagnosed = false;
    private String registeredOrganization = "";

    // OPT-P2 Combat HUD State (Low-Mana Flash, Combat Timer, Dynamic Cast Bar)
    private int lowManaFlashTicks = 0;
    private int combatTicksRemaining = 0;
    private ArcanaSkill activeCastSkill = null;
    private int activeCastTicksElapsed = 0;
    private int activeCastTicksTotal = 0;

    private ArcanaClientState() {
    }

    public static ArcanaClientState get() {
        return INSTANCE;
    }

    public SkillLoadout loadout() {
        ensureLocalFallbackLoaded();
        return loadout;
    }

    public Set<String> activeBuffIds() {
        return Collections.unmodifiableSet(activeBuffIds);
    }

    public boolean hasActiveBuff(String idPath) {
        return activeBuffIds.contains(idPath);
    }

    public void applyServerSync(ArcanaStatePayload payload) {
        setManaAndHeat(payload.mana(), payload.maxMana(), payload.heat());
        this.waterFlow = Math.max(0, Math.min(100, payload.waterFlow()));
        setCultivation(payload.realmIndex(), payload.cultivationProgress());
        if (payload.loadoutIds() != null && !payload.loadoutIds().isEmpty()) {
            loadout.loadFromIdList(payload.loadoutIds());
            saveLocalFallback();
        }
        activeBuffIds.clear();
        if (payload.activeBuffIds() != null) {
            for (String b : payload.activeBuffIds()) {
                if (b != null && !b.isBlank()) {
                    activeBuffIds.add(b);
                }
            }
        }
        if (payload.resetCooldowns()) {
            clearCooldowns();
        }
    }

    /**
     * Assigns a skill to a slot, persists locally, and sends {@link UpdateLoadoutPayload}
     * to the server so the authoritative server state is immediately updated.
     */
    public boolean assignAndSync(int slot, ArcanaSkill skill) {
        ensureLocalFallbackLoaded();
        boolean ok = loadout.assign(slot, skill);
        if (ok) {
            saveLocalFallback();
            sendLoadoutToServer();
        }
        return ok;
    }

    public void clearSlotAndSync(int slot) {
        ensureLocalFallbackLoaded();
        loadout.clear(slot);
        saveLocalFallback();
        sendLoadoutToServer();
    }

    public void sendLoadoutToServer() {
        if (ClientPlayNetworking.canSend(UpdateLoadoutPayload.ID)) {
            ClientPlayNetworking.send(new UpdateLoadoutPayload(loadout.toIdList()));
        }
    }

    private void ensureLocalFallbackLoaded() {
        if (localFileLoaded) {
            return;
        }
        localFileLoaded = true;
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null || client.runDirectory == null) {
                return;
            }
            Path path = client.runDirectory.toPath().resolve("config").resolve("arcanaworld_loadout.txt");
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
                if (!lines.isEmpty()) {
                    loadout.loadFromIdList(lines);
                }
            }
        } catch (IOException ignored) {
        }
    }

    private void saveLocalFallback() {
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null || client.runDirectory == null) {
                return;
            }
            Path dir = client.runDirectory.toPath().resolve("config");
            Files.createDirectories(dir);
            Path path = dir.resolve("arcanaworld_loadout.txt");
            Files.write(path, loadout.toIdList(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public int mana() {
        return mana;
    }

    public int maxMana() {
        return maxMana;
    }

    public int heat() {
        return heat;
    }

    public int waterFlow() {
        return waterFlow;
    }

    public int realmIndex() {
        return realmIndex;
    }

    public float cultivationProgress() {
        return cultivationProgress;
    }

    public void setCultivation(int realmIndex, float progress) {
        this.realmIndex = Math.max(0, Math.min(7, realmIndex));
        this.cultivationProgress = Math.max(0.0f, Math.min(1.0f, progress));
    }

    public boolean canBreakthrough() {
        return cultivationProgress >= 1.0f && realmIndex < 7;
    }

    public boolean canMeditate() {
        return cultivationProgress < 1.0f && mana >= 20;
    }

    public void requestMeditate() {
        if (ClientPlayNetworking.canSend(CultivationActionPayload.ID)) {
            ClientPlayNetworking.send(new CultivationActionPayload("meditate"));
        }
    }

    public void requestBreakthrough() {
        if (ClientPlayNetworking.canSend(CultivationActionPayload.ID)) {
            ClientPlayNetworking.send(new CultivationActionPayload("breakthrough"));
        }
    }

    public void setMana(int mana, int maxMana) {
        this.maxMana = Math.max(1, maxMana);
        this.mana = Math.max(0, Math.min(mana, this.maxMana));
    }

    public void setManaAndHeat(int mana, int maxMana, int heat) {
        setMana(mana, maxMana);
        this.heat = Math.max(0, Math.min(100, heat));
    }

    public void clearCooldowns() {
        cooldowns.clear();
    }

    public void tick() {
        clientTick++;
        if (lowManaFlashTicks > 0) {
            lowManaFlashTicks--;
        }
        if (combatTicksRemaining > 0) {
            combatTicksRemaining--;
        }
        if (activeCastSkill != null) {
            activeCastTicksElapsed++;
            if (activeCastTicksElapsed >= activeCastTicksTotal) {
                activeCastSkill = null;
                activeCastTicksElapsed = 0;
                activeCastTicksTotal = 0;
            }
        }
        if (clientTick % 1200 == 0 && mana < maxMana) {
            mana = Math.min(maxMana, mana + Math.max(1, Math.round(maxMana * 0.01f)));
        }
        if (heat > 0) {
            heatIdleTicks++;
            if (heatIdleTicks >= 100 && heatIdleTicks % 20 == 0) {
                heat = Math.max(0, heat - 1);
            }
        }

        Iterator<Map.Entry<net.minecraft.util.Identifier, Integer>> iterator = cooldowns.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<net.minecraft.util.Identifier, Integer> entry = iterator.next();
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }
    }

    public boolean canPay(ArcanaSkill skill) {
        return mana >= skill.manaCost();
    }

    public void consume(ArcanaSkill skill) {
        mana = Math.max(0, mana - skill.manaCost());
        consumeHeat(skill);
    }

    public void consumeHeat(ArcanaSkill skill) {
        if (skill.isFire()) {
            heat = Math.max(0, heat - skill.heatCost());
            heat = Math.min(100, heat + skill.heatGain());
            heatIdleTicks = 0;
        }
    }

    public boolean isOnCooldown(ArcanaSkill skill) {
        return cooldownRemaining(skill) > 0;
    }

    public int cooldownRemaining(ArcanaSkill skill) {
        return cooldowns.getOrDefault(skill.id(), 0);
    }

    public void startCooldown(ArcanaSkill skill) {
        cooldowns.put(skill.id(), Math.max(0, skill.cooldownTicks()));
    }

    public void triggerLowManaFlash() {
        this.lowManaFlashTicks = 8; // 0.4s at 20 TPS
    }

    public int lowManaFlashTicks() {
        return lowManaFlashTicks;
    }

    public void triggerCombatState() {
        this.combatTicksRemaining = 160; // 8.0s at 20 TPS
    }

    public boolean isInCombat() {
        return combatTicksRemaining > 0;
    }

    public int combatSecondsRemaining() {
        return (combatTicksRemaining + 19) / 20;
    }

    public void startCastBar(ArcanaSkill skill) {
        if (skill == null || skill.castTimeTicks() <= 0) {
            cancelCastBar();
            return;
        }
        this.activeCastSkill = skill;
        this.activeCastTicksElapsed = 0;
        this.activeCastTicksTotal = skill.castTimeTicks();
    }

    public void cancelCastBar() {
        this.activeCastSkill = null;
        this.activeCastTicksElapsed = 0;
        this.activeCastTicksTotal = 0;
    }

    public boolean isCasting() {
        return activeCastSkill != null && activeCastTicksTotal > 0;
    }

    public ArcanaSkill activeCastSkill() {
        return activeCastSkill;
    }

    public float castProgress() {
        if (!isCasting()) {
            return 0.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, (float) activeCastTicksElapsed / (float) activeCastTicksTotal));
    }

    public float castRemainingSeconds() {
        if (!isCasting()) {
            return 0.0f;
        }
        return Math.max(0, activeCastTicksTotal - activeCastTicksElapsed) / 20.0f;
    }

    // --- Progression & School Selection APIs ---

    public int getCoreRealm() {
        return coreRealm;
    }

    public double getCoreRealmProgress() {
        return coreRealmProgress;
    }

    public String getActiveSchool() {
        return activeSchool;
    }

    public List<String> getAwakenedSchools() {
        return Collections.unmodifiableList(awakenedSchools);
    }

    public Map<String, Integer> getSchoolMastery() {
        return Collections.unmodifiableMap(schoolMastery);
    }

    public Map<String, Integer> getElementalRealms() {
        return Collections.unmodifiableMap(elementalRealms);
    }

    public int getProgressionCooldownRemaining() {
        return progressionCooldownRemaining;
    }

    public String getProgressionStatusMessage() {
        return progressionStatusMessage;
    }

    public boolean isRegistered() {
        return registered;
    }

    public boolean isDiagnosed() {
        return diagnosed;
    }

    public String getRegisteredOrganization() {
        return registeredOrganization;
    }

    public void applyProgressionSync(SyncProgressionS2CPayload payload) {
        if (payload == null) {
            return;
        }
        this.coreRealm = payload.coreRealm();
        this.coreRealmProgress = payload.coreRealmProgress();
        this.activeSchool = payload.activeSchool() == null ? "" : payload.activeSchool();
        this.awakenedSchools.clear();
        if (payload.awakenedSchools() != null) {
            this.awakenedSchools.addAll(payload.awakenedSchools());
        }
        this.schoolMastery.clear();
        if (payload.schoolMastery() != null) {
            this.schoolMastery.putAll(payload.schoolMastery());
        }
        this.elementalRealms.clear();
        if (payload.elementalRealms() != null) {
            this.elementalRealms.putAll(payload.elementalRealms());
        }
        this.progressionCooldownRemaining = payload.cooldownRemainingTicks();
        this.progressionStatusMessage = payload.message() == null ? "" : payload.message();
        this.registered = payload.isRegistered();
        this.diagnosed = payload.isDiagnosed();
        this.registeredOrganization = payload.registeredOrganization() == null ? "" : payload.registeredOrganization();
    }

    public void requestSelectActiveSchool(String schoolId) {
        if (schoolId == null || schoolId.isBlank()) {
            return;
        }
        ClientPlayNetworking.send(new SelectActiveSchoolC2SPayload(Identifier.of(ArcanaWorld.MOD_ID, schoolId)));
    }

    public void resetOnDisconnect() {
        this.coreRealm = 1;
        this.coreRealmProgress = 0.0;
        this.activeSchool = "";
        this.awakenedSchools.clear();
        this.schoolMastery.clear();
        this.elementalRealms.clear();
        this.progressionCooldownRemaining = 0;
        this.progressionStatusMessage = "";
        this.registered = false;
        this.diagnosed = false;
        this.registeredOrganization = "";
        this.mana = 100;
        this.maxMana = 100;
        this.heat = 0;
        this.waterFlow = 0;
        this.cooldowns.clear();
        this.activeBuffIds.clear();
    }
}
