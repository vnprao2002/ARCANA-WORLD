package com.arcanaworld.profession;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Authoritative, non-magical player profession progression data (SSOT 09_PROFESSIONS_AND_SKILL_TREES.md).
 *
 * MANDATORY OWNER RULE:
 * Professions are completely independent of magical awakening, elemental realms, and guild registration.
 * A non-awakened, unregistered player can freely progress through and master all 4 professions up to Lv 100.
 */
public final class PlayerProfessionData {

    public static final String BLACKSMITH = "arcane_blacksmith";
    public static final String ALCHEMIST = "apothecary_alchemist";
    public static final String ENGINEER = "magitech_engineer";
    public static final String RIFT_STALKER = "rift_stalker";

    public static final Set<String> CANONICAL_PROFESSIONS = Set.of(
            BLACKSMITH, ALCHEMIST, ENGINEER, RIFT_STALKER
    );

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 100;

    public static final int TIER_1_APPRENTICE_MAX = 30;
    public static final int TIER_2_JOURNEYMAN_MAX = 70;

    private final Map<String, Integer> levels = new HashMap<>();
    private final Map<String, Long> exp = new HashMap<>();

    public PlayerProfessionData() {
        for (String prof : CANONICAL_PROFESSIONS) {
            levels.put(prof, 1);
            exp.put(prof, 0L);
        }
    }

    /**
     * Required EXP to advance from level L to L+1:
     * EXP_next(L) = floor(50 + 15 * L + 1.2 * L^2)
     */
    public static long getRequiredExpForNextLevel(int currentLevel) {
        if (currentLevel < 1) return 66L;
        if (currentLevel >= MAX_LEVEL) return 0L;
        return (long) Math.floor(50.0 + 15.0 * currentLevel + 1.2 * currentLevel * currentLevel);
    }

    public static int calculateTier(int level) {
        if (level <= TIER_1_APPRENTICE_MAX) return 1;
        if (level <= TIER_2_JOURNEYMAN_MAX) return 2;
        return 3;
    }

    public static String getTierDisplayName(int tier) {
        return switch (tier) {
            case 1 -> "Tập Sự (Apprentice)";
            case 2 -> "Lành Nghề (Journeyman)";
            default -> "Đại Sư (Master)";
        };
    }

    public int getLevel(String profession) {
        return levels.getOrDefault(profession, 1);
    }

    public long getExp(String profession) {
        return exp.getOrDefault(profession, 0L);
    }

    public int getTier(String profession) {
        return calculateTier(getLevel(profession));
    }

    public boolean setLevel(String profession, int level) {
        if (!CANONICAL_PROFESSIONS.contains(profession)) return false;
        int clamped = Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
        levels.put(profession, clamped);
        return true;
    }

    public boolean addExp(String profession, long amount) {
        if (!CANONICAL_PROFESSIONS.contains(profession) || amount <= 0) return false;
        int currentLevel = getLevel(profession);
        if (currentLevel >= MAX_LEVEL) return false;

        long currentExp = getExp(profession) + amount;
        while (currentLevel < MAX_LEVEL) {
            long req = getRequiredExpForNextLevel(currentLevel);
            if (currentExp >= req) {
                currentExp -= req;
                currentLevel++;
            } else {
                break;
            }
        }

        levels.put(profession, currentLevel);
        exp.put(profession, currentLevel >= MAX_LEVEL ? 0L : currentExp);
        return true;
    }

    public Map<String, Integer> getAllLevels() {
        return Collections.unmodifiableMap(levels);
    }

    public Map<String, Long> getAllExp() {
        return Collections.unmodifiableMap(exp);
    }

    public void load(Map<String, Integer> loadedLevels, Map<String, Long> loadedExp) {
        if (loadedLevels != null) {
            for (Map.Entry<String, Integer> e : loadedLevels.entrySet()) {
                if (CANONICAL_PROFESSIONS.contains(e.getKey())) {
                    levels.put(e.getKey(), Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, e.getValue())));
                }
            }
        }
        if (loadedExp != null) {
            for (Map.Entry<String, Long> e : loadedExp.entrySet()) {
                if (CANONICAL_PROFESSIONS.contains(e.getKey())) {
                    exp.put(e.getKey(), Math.max(0L, e.getValue()));
                }
            }
        }
    }
}
